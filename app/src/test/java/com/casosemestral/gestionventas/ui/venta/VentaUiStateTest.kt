package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity
import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas SOLO de la propiedad calculada ventasFiltradas (sin ViewModel ni mocks)
class VentaUiStateTest {

    private fun venta(id: Int, codigo: String, cliente: String, estado: String) = VentaEntity(
        id = id,
        tipoServicio = "Convenio Veterinario",
        fechaOperacion = "10/03/2025",
        cliente = cliente,
        monto = 1000.0,
        codigoAutorizacion = codigo,
        observaciones = "",
        respaldoUri = null,
        estado = estado
    )

    private val ventas = listOf(
        venta(1, "AUT1", "Ana Pérez", ESTADO_BORRADOR),
        venta(2, "AUT2", "Luis Soto", ESTADO_VALIDADA),
        venta(3, "XYZ9", "Ana Gómez", ESTADO_VALIDADA)
    )

    @Test
    fun `filtro TODOS sin busqueda debe mostrar todas las ventas`() {
        assertEquals(3, VentaUiState(ventas = ventas).ventasFiltradas.size)
    }

    @Test
    fun `busqueda por cliente no distingue mayusculas`() {
        val state = VentaUiState(ventas = ventas, busqueda = "ana")
        assertEquals(2, state.ventasFiltradas.size)
    }

    @Test
    fun `busqueda por tipo de servicio debe encontrar coincidencias`() {
        val state = VentaUiState(ventas = ventas, busqueda = "veterinario")
        assertEquals(3, state.ventasFiltradas.size)
    }

    @Test
    fun `busqueda y estado combinados deben aplicarse juntos`() {
        val state = VentaUiState(ventas = ventas, busqueda = "ana", filtroEstado = ESTADO_VALIDADA)
        assertEquals(1, state.ventasFiltradas.size)
        assertEquals("XYZ9", state.ventasFiltradas[0].codigoAutorizacion)
    }
}
