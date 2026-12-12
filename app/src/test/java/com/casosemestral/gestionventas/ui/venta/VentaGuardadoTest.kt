package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas SOLO del guardado, envío a revisión y edición de ventas
class VentaGuardadoTest : BaseVentaViewModelTest() {

    @Test
    fun `guardarVenta valida debe insertar en el repositorio como Borrador`() = runTest {
        llenarFormularioValido("aut-cloud")
        val ventaGuardada = slot<VentaEntity>()
        coEvery { repository.obtenerVentaPorCodigo("AUT-CLOUD") } returns null
        coEvery { repository.insertarVenta(capture(ventaGuardada)) } returns Result.success(crearVenta())

        viewModel.guardarVenta()

        coVerify(exactly = 1) { repository.insertarVenta(any()) }
        assertEquals("AUT-CLOUD", ventaGuardada.captured.codigoAutorizacion) // código normalizado
        assertEquals(ESTADO_BORRADOR, ventaGuardada.captured.estado)
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `enviarRevision debe guardar la venta con estado Pendiente de revision`() = runTest {
        llenarFormularioValido()
        val ventaGuardada = slot<VentaEntity>()
        coEvery { repository.obtenerVentaPorCodigo(any()) } returns null
        coEvery { repository.insertarVenta(capture(ventaGuardada)) } returns Result.success(crearVenta())

        viewModel.enviarRevision()

        assertEquals(ESTADO_PENDIENTE, ventaGuardada.captured.estado)
    }

    @Test
    fun `guardarVenta con formulario invalido NO debe llamar al repositorio`() = runTest {
        viewModel.guardarVenta()

        coVerify(exactly = 0) { repository.insertarVenta(any()) }
        assertFalse(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `guardarVenta con codigo duplicado debe marcar error y no insertar`() = runTest {
        llenarFormularioValido("AUT1")
        coEvery { repository.obtenerVentaPorCodigo("AUT1") } returns crearVenta(id = 99, codigo = "AUT1")

        viewModel.guardarVenta()

        assertEquals("Código ya registrado", viewModel.uiState.value.codigoError)
        assertFalse(viewModel.uiState.value.guardando)
        coVerify(exactly = 0) { repository.insertarVenta(any()) }
    }

    @Test
    fun `cargarVentaParaEditar debe llenar el formulario con la venta`() = runTest {
        coEvery { repository.obtenerVentaPorId(1) } returns crearVenta(id = 1, codigo = "AUT1")

        viewModel.cargarVentaParaEditar(1)

        val state = viewModel.uiState.value
        assertEquals(1, state.ventaSeleccionadaId)
        assertEquals("AUT1", state.codigoAutorizacion)
        assertEquals("Cliente Prueba", state.cliente)
    }

    @Test
    fun `cargarVentaParaEditar de venta Validada debe mostrar error y no cargarla`() = runTest {
        coEvery { repository.obtenerVentaPorId(2) } returns crearVenta(id = 2, estado = ESTADO_VALIDADA)

        viewModel.cargarVentaParaEditar(2)

        assertEquals(
            "Una venta validada o rechazada no se puede modificar",
            viewModel.uiState.value.errorGeneral
        )
        assertNull(viewModel.uiState.value.ventaSeleccionadaId)
    }

    @Test
    fun `guardar una venta en edicion debe actualizarla en vez de insertarla`() = runTest {
        val original = crearVenta(id = 1, codigo = "AUT1")
        coEvery { repository.obtenerVentaPorId(1) } returns original
        coEvery { repository.obtenerVentaPorCodigo("AUT1") } returns original
        coEvery { repository.actualizarVenta(any()) } returns Result.success(original)

        viewModel.cargarVentaParaEditar(1)
        viewModel.actualizarCliente("Cliente Editado")
        viewModel.guardarVenta()

        coVerify(exactly = 1) { repository.actualizarVenta(match { it.cliente == "Cliente Editado" }) }
        coVerify(exactly = 0) { repository.insertarVenta(any()) }
    }

    @Test
    fun `limpiarGuardadoExitoso debe reiniciar la bandera de guardado`() = runTest {
        llenarFormularioValido()
        coEvery { repository.obtenerVentaPorCodigo(any()) } returns null
        coEvery { repository.insertarVenta(any()) } returns Result.success(crearVenta())
        viewModel.guardarVenta()

        viewModel.limpiarGuardadoExitoso()

        assertFalse(viewModel.uiState.value.guardadoExitosamente)
    }
}
