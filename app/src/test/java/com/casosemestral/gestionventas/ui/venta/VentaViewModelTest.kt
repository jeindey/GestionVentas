package com.casosemestral.gestionventas.ui.venta

import android.app.Application
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.repository.VentaRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VentaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val repository: VentaRepository = mockk(relaxed = true)
    private val ventasFlow = MutableStateFlow<List<VentaEntity>>(emptyList())
    private lateinit var viewModel: VentaViewModel

    @Before
    fun setup() {
        coEvery { repository.obtenerVentas() } returns ventasFlow
        viewModel = VentaViewModel(application, repository)
    }

    @Test
    fun `validarFormulario debe retornar false y establecer errores si los campos estan vacios`() {
        val esValido = viewModel.validarFormulario()

        assertFalse(esValido)
        val state = viewModel.uiState.value
        assertNotNull(state.tipoServicioError)
        assertNotNull(state.fechaError)
        assertNotNull(state.clienteError)
        assertNotNull(state.montoError)
        assertNotNull(state.codigoError)
    }

    @Test
    fun `validarFormulario debe fallar si la fecha tiene un formato invalido o no existe`() {
        viewModel.actualizarTipoServicio("Servicio TI")
        viewModel.actualizarFecha("31/02/2025")
        viewModel.actualizarCliente("Cliente Test")
        viewModel.actualizarMonto("1000")
        viewModel.actualizarCodigo("COD123")

        val esValido = viewModel.validarFormulario()

        assertFalse(esValido)
        assertEquals("Formato inválido (use dd/MM/aaaa)", viewModel.uiState.value.fechaError)
    }

    @Test
    fun `validarFormulario debe fallar si el monto es menor o igual a 0`() {
        viewModel.actualizarTipoServicio("Servicio TI")
        viewModel.actualizarFecha("15/03/2025")
        viewModel.actualizarCliente("Cliente Test")
        viewModel.actualizarMonto("-500")
        viewModel.actualizarCodigo("COD123")

        val esValido = viewModel.validarFormulario()

        assertFalse(esValido)
        assertEquals("El monto debe ser mayor que 0", viewModel.uiState.value.montoError)
    }

    @Test
    fun `validarFormulario debe retornar true cuando todos los campos son correctos`() {
        viewModel.actualizarTipoServicio("Servicio TI")
        viewModel.actualizarFecha("15/03/2025")
        viewModel.actualizarCliente("Cliente Test")
        viewModel.actualizarMonto("5000.5")
        viewModel.actualizarCodigo("COD123")

        val esValido = viewModel.validarFormulario()

        assertTrue(esValido)
        assertNull(viewModel.uiState.value.tipoServicioError)
        assertNull(viewModel.uiState.value.fechaError)
        assertNull(viewModel.uiState.value.clienteError)
        assertNull(viewModel.uiState.value.montoError)
        assertNull(viewModel.uiState.value.codigoError)
    }

    @Test
    fun `onQrDetectado debe actualizar el codigo de autorizacion y adjuntar respaldo URI`() {
        viewModel.onQrDetectado("QR_AUT_777")

        val state = viewModel.uiState.value
        assertEquals("QR_AUT_777", state.codigoAutorizacion)
        assertEquals("QR: QR_AUT_777", state.respaldoUri)
    }

    @Test
    fun `actualizarObservaciones actualiza el campo observaciones en UiState`() {
        viewModel.actualizarObservaciones("Detalle de respaldo")

        assertEquals("Detalle de respaldo", viewModel.uiState.value.observaciones)
    }

    @Test
    fun `solicitarObservar establece ventaAObservar y limpia texto de observacion`() {
        val venta = VentaEntity(
            id = 6,
            tipoServicio = "Servicio Dental",
            fechaOperacion = "14/11/2026",
            cliente = "Cliente Observar",
            monto = 32000.0,
            codigoAutorizacion = "OBS-06",
            observaciones = "",
            respaldoUri = null,
            estado = ESTADO_PENDIENTE
        )

        viewModel.solicitarObservar(venta)

        assertEquals(venta, viewModel.uiState.value.ventaAObservar)
        assertEquals("", viewModel.uiState.value.textoObservacionDialog)
    }

    @Test
    fun `guardarVenta debe llamar al repositorio cuando el formulario es valido`() = runTest {
        viewModel.actualizarTipoServicio("Servicio Cloud")
        viewModel.actualizarFecha("20/03/2025")
        viewModel.actualizarCliente("Empresa X")
        viewModel.actualizarMonto("250000")
        viewModel.actualizarCodigo("AUT-CLOUD")

        coEvery { repository.obtenerVentaPorCodigo("AUT-CLOUD") } returns null
        coEvery { repository.insertarVenta(any()) } returns Result.success(mockk())

        viewModel.guardarVenta()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.insertarVenta(any()) }
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `guardarVenta debe bloquear codigo de autorizacion duplicado`() = runTest {
        viewModel.actualizarTipoServicio("Servicio Cloud")
        viewModel.actualizarFecha("20/03/2025")
        viewModel.actualizarCliente("Empresa X")
        viewModel.actualizarMonto("250000")
        viewModel.actualizarCodigo("dup-01")

        coEvery { repository.obtenerVentaPorCodigo("DUP-01") } returns VentaEntity(
            id = 2,
            tipoServicio = "Servicio Cloud",
            fechaOperacion = "20/03/2025",
            cliente = "Empresa Y",
            monto = 100000.0,
            codigoAutorizacion = "DUP-01",
            observaciones = "",
            respaldoUri = null,
            estado = ESTADO_PENDIENTE
        )

        viewModel.guardarVenta()
        advanceUntilIdle()

        assertEquals("Código ya registrado", viewModel.uiState.value.codigoError)
        assertFalse(viewModel.uiState.value.guardadoExitosamente)
        coVerify(exactly = 0) { repository.insertarVenta(any()) }
    }

    @Test
    fun `enviarRevision con datos validos envia venta en estado Pendiente de revision`() = runTest {
        viewModel.actualizarTipoServicio("Convenio Dental")
        viewModel.actualizarFecha("28/11/2026")
        viewModel.actualizarCliente("Cliente Ficticio")
        viewModel.actualizarMonto("42000")
        viewModel.actualizarCodigo("REV-888")

        coEvery { repository.obtenerVentaPorCodigo("REV-888") } returns null
        coEvery { repository.insertarVenta(any()) } returns Result.success(mockk())

        viewModel.enviarRevision()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.insertarVenta(match {
                it.codigoAutorizacion == "REV-888" &&
                        it.estado == ESTADO_PENDIENTE
            })
        }
        assertNull(viewModel.uiState.value.errorGeneral)
    }

    @Test
    fun `cargarVentaParaEditar no carga venta cuando no es editable como Validada`() = runTest {
        val ventaValidada = VentaEntity(
            id = 9,
            tipoServicio = "Servicio Dental",
            fechaOperacion = "10/11/2026",
            cliente = "Cliente Validado",
            monto = 30000.0,
            codigoAutorizacion = "VAL-09",
            observaciones = "Aprobada",
            respaldoUri = null,
            estado = ESTADO_VALIDADA
        )
        ventasFlow.value = listOf(ventaValidada)
        coEvery { repository.obtenerVentaPorId(9) } returns ventaValidada
        advanceUntilIdle()

        viewModel.cargarVentaParaEditar(9)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.ventaSeleccionadaId)
        assertNotNull(viewModel.uiState.value.errorGeneral)
    }

    @Test
    fun `cargarVentaParaEditar carga datos cuando la venta es editable como Borrador`() = runTest {
        val borrador = VentaEntity(
            id = 3,
            tipoServicio = "Automotriz",
            fechaOperacion = "12/11/2026",
            cliente = "Cliente Borrador",
            monto = 19000.0,
            codigoAutorizacion = "BOR-03",
            observaciones = "Pendiente de completar",
            respaldoUri = null,
            estado = ESTADO_BORRADOR
        )
        ventasFlow.value = listOf(borrador)
        coEvery { repository.obtenerVentaPorId(3) } returns borrador
        advanceUntilIdle()

        viewModel.cargarVentaParaEditar(3)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.ventaSeleccionadaId)
        assertEquals("Automotriz", state.tipoServicio)
        assertEquals("BOR-03", state.codigoAutorizacion)
    }

    @Test
    fun `validarVenta de supervisor debe invocar cambiarEstado en el repositorio`() = runTest {
        viewModel.validarVenta(10)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.cambiarEstado(10, ESTADO_VALIDADA, null) }
    }

    @Test
    fun `rechazarVenta de supervisor debe invocar cambiarEstado con Rechazada`() = runTest {
        viewModel.rechazarVenta(10)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.cambiarEstado(10, ESTADO_RECHAZADA, null) }
    }

    @Test
    fun `confirmarObservar debe invocar cambiarEstado con estado Observada y motivo`() = runTest {
        val ventaPrueba = VentaEntity(
            id = 5,
            tipoServicio = "Limpieza",
            fechaOperacion = "12/03/2025",
            cliente = "Edificio Central",
            monto = 80000.0,
            codigoAutorizacion = "COD5",
            observaciones = "",
            respaldoUri = null,
            estado = ESTADO_PENDIENTE
        )
        viewModel.solicitarObservar(ventaPrueba)
        viewModel.actualizarTextoObservacionDialog("Falta firma en documento de respaldo")

        viewModel.confirmarObservar()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.cambiarEstado(5, ESTADO_OBSERVADA, "Falta firma en documento de respaldo")
        }
        assertNull(viewModel.uiState.value.ventaAObservar)
    }

    @Test
    fun `actualizarFiltroEstado debe actualizar el estado en UiState`() {
        viewModel.actualizarFiltroEstado(ESTADO_VALIDADA)

        assertEquals(ESTADO_VALIDADA, viewModel.uiState.value.filtroEstado)
    }

    @Test
    fun `actualizarRolActual debe cambiar el rol en UiState`() {
        viewModel.actualizarRolActual(RolUsuario.SUPERVISOR)

        assertEquals(RolUsuario.SUPERVISOR, viewModel.uiState.value.rolActual)
    }
}

