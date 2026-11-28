package com.casosemestral.gestionventas.ui.venta

import android.app.Application
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.repository.VentaRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class VentaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val repository: VentaRepository = mockk(relaxed = true)
    private lateinit var viewModel: VentaViewModel

    @Before
    fun setup() {
        coEvery { repository.obtenerVentas() } returns flowOf(emptyList())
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
        viewModel.actualizarFecha("31/02/2025") // Fecha inexistente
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
    fun `guardarVenta debe llamar al repositorio cuando el formulario es valido`() = runTest {
        viewModel.actualizarTipoServicio("Servicio Cloud")
        viewModel.actualizarFecha("20/03/2025")
        viewModel.actualizarCliente("Empresa X")
        viewModel.actualizarMonto("250000")
        viewModel.actualizarCodigo("AUT-CLOUD")

        coEvery { repository.obtenerVentaPorCodigo("AUT-CLOUD") } returns null
        coEvery { repository.insertarVenta(any()) } returns Result.success(mockk())

        viewModel.guardarVenta()

        coVerify(exactly = 1) { repository.insertarVenta(any()) }
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `validarVenta de supervisor debe invocar cambiarEstado en el repositorio`() = runTest {
        viewModel.validarVenta(10)

        coVerify(exactly = 1) { repository.cambiarEstado(10, ESTADO_VALIDADA, null) }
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