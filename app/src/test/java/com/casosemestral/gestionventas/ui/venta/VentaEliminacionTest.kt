package com.casosemestral.gestionventas.ui.venta

import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas SOLO de la eliminación de ventas
class VentaEliminacionTest : BaseVentaViewModelTest() {

    @Test
    fun `solicitarEliminar y cancelarEliminar deben abrir y cerrar la confirmacion`() {
        val venta = crearVenta(id = 3)

        viewModel.solicitarEliminar(venta)
        assertEquals(3, viewModel.uiState.value.ventaAEliminar?.id)

        viewModel.cancelarEliminar()
        assertNull(viewModel.uiState.value.ventaAEliminar)
    }

    @Test
    fun `confirmarEliminar debe eliminar una venta editable`() = runTest {
        val venta = crearVenta(id = 3, estado = ESTADO_BORRADOR)
        coEvery { repository.obtenerVentaPorId(3) } returns venta
        coEvery { repository.eliminarVenta(venta) } returns Result.success(true)

        viewModel.solicitarEliminar(venta)
        viewModel.confirmarEliminar()

        coVerify(exactly = 1) { repository.eliminarVenta(venta) }
        assertNull(viewModel.uiState.value.ventaAEliminar)
    }

    @Test
    fun `confirmarEliminar NO debe eliminar una venta Validada`() = runTest {
        val venta = crearVenta(id = 4, estado = ESTADO_VALIDADA)
        coEvery { repository.obtenerVentaPorId(4) } returns venta

        viewModel.solicitarEliminar(venta)
        viewModel.confirmarEliminar()

        coVerify(exactly = 0) { repository.eliminarVenta(any()) }
    }
}
