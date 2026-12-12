package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.ui.login.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas SOLO de la lista reactiva, filtros, búsqueda y rol
class VentaListaFiltrosTest : BaseVentaViewModelTest() {

    // Polimorfismo: se redefine el método de la clase base para simular datos en Room
    override fun ventasIniciales(): List<VentaEntity> = listOf(
        crearVenta(id = 1, codigo = "AUT1", estado = ESTADO_BORRADOR),
        crearVenta(id = 2, codigo = "AUT2", estado = ESTADO_VALIDADA)
    )

    @Test
    fun `al iniciar el ViewModel debe cargar las ventas desde Room`() {
        assertEquals(2, viewModel.uiState.value.ventas.size)
    }

    @Test
    fun `actualizarFiltroEstado debe filtrar la lista por estado`() {
        viewModel.actualizarFiltroEstado(ESTADO_VALIDADA)

        val state = viewModel.uiState.value
        assertEquals(ESTADO_VALIDADA, state.filtroEstado)
        assertEquals(1, state.ventasFiltradas.size)
        assertEquals("AUT2", state.ventasFiltradas[0].codigoAutorizacion)
    }

    @Test
    fun `actualizarBusqueda debe filtrar la lista por codigo`() {
        viewModel.actualizarBusqueda("aut1")

        assertEquals(1, viewModel.uiState.value.ventasFiltradas.size)
    }

    @Test
    fun `actualizarRolActual debe cambiar el rol`() {
        viewModel.actualizarRolActual(RolUsuario.SUPERVISOR)

        assertEquals(RolUsuario.SUPERVISOR, viewModel.uiState.value.rolActual)
    }

    @Test
    fun `iniciarNuevaVenta debe limpiar el formulario pero conservar filtros y rol`() {
        viewModel.actualizarRolActual(RolUsuario.SUPERVISOR)
        viewModel.actualizarFiltroEstado(ESTADO_BORRADOR)
        viewModel.actualizarCliente("Dato antiguo")

        viewModel.iniciarNuevaVenta()

        val state = viewModel.uiState.value
        assertEquals("", state.cliente)
        assertEquals(ESTADO_BORRADOR, state.filtroEstado)
        assertEquals(RolUsuario.SUPERVISOR, state.rolActual)
        assertEquals(2, state.ventas.size)
    }
}
