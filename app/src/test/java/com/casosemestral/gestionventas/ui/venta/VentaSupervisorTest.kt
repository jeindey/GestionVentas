package com.casosemestral.gestionventas.ui.venta

import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// Pruebas SOLO de las acciones del supervisor/validador (validar, rechazar, observar)
class VentaSupervisorTest : BaseVentaViewModelTest() {

    @Before
    fun setupSupervisor() {
        coEvery { repository.cambiarEstado(any(), any(), any()) } returns Result.success(crearVenta())
    }

    @Test
    fun `validarVenta debe cambiar el estado a Validada`() = runTest {
        viewModel.validarVenta(10)

        coVerify(exactly = 1) { repository.cambiarEstado(10, ESTADO_VALIDADA, null) }
    }

    @Test
    fun `rechazarVenta debe cambiar el estado a Rechazada`() = runTest {
        viewModel.rechazarVenta(11)

        coVerify(exactly = 1) { repository.cambiarEstado(11, ESTADO_RECHAZADA, null) }
    }

    @Test
    fun `confirmarObservar debe enviar estado Observada con el motivo escrito`() = runTest {
        viewModel.solicitarObservar(crearVenta(id = 5, estado = ESTADO_PENDIENTE))
        viewModel.actualizarTextoObservacionDialog("Falta firma en documento de respaldo")

        viewModel.confirmarObservar()

        coVerify(exactly = 1) {
            repository.cambiarEstado(5, ESTADO_OBSERVADA, "Falta firma en documento de respaldo")
        }
        assertNull(viewModel.uiState.value.ventaAObservar)
    }

    @Test
    fun `confirmarObservar sin texto debe usar un motivo por defecto`() = runTest {
        viewModel.solicitarObservar(crearVenta(id = 6, estado = ESTADO_PENDIENTE))
        viewModel.actualizarTextoObservacionDialog("   ")

        viewModel.confirmarObservar()

        coVerify(exactly = 1) {
            repository.cambiarEstado(6, ESTADO_OBSERVADA, "Requiere corrección de datos")
        }
    }

    @Test
    fun `cancelarObservar debe cerrar el dialogo sin cambiar el estado`() = runTest {
        viewModel.solicitarObservar(crearVenta(id = 7))
        assertEquals(7, viewModel.uiState.value.ventaAObservar?.id)

        viewModel.cancelarObservar()

        assertNull(viewModel.uiState.value.ventaAObservar)
        assertEquals("", viewModel.uiState.value.textoObservacionDialog)
        coVerify(exactly = 0) { repository.cambiarEstado(any(), any(), any()) }
    }
}
