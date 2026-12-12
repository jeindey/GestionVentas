package com.casosemestral.gestionventas.ui.venta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas SOLO de las validaciones del formulario de venta
class VentaValidacionFormularioTest : BaseVentaViewModelTest() {

    @Test
    fun `campos vacios deben retornar false y marcar error en cada campo`() {
        val esValido = viewModel.validarFormulario()

        assertFalse(esValido)
        val state = viewModel.uiState.value
        assertNotNull(state.tipoServicioError)
        assertEquals("Fecha obligatoria", state.fechaError)
        assertNotNull(state.clienteError)
        assertEquals("Monto obligatorio", state.montoError)
        assertNotNull(state.codigoError)
    }

    @Test
    fun `fecha inexistente debe marcar formato invalido`() {
        llenarFormularioValido()
        viewModel.actualizarFecha("31/02/2025")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Formato inválido (use dd/MM/aaaa)", viewModel.uiState.value.fechaError)
    }

    @Test
    fun `monto no numerico debe marcar error`() {
        llenarFormularioValido()
        viewModel.actualizarMonto("abc")

        assertFalse(viewModel.validarFormulario())
        assertEquals("El monto debe ser numérico", viewModel.uiState.value.montoError)
    }

    @Test
    fun `monto menor o igual a 0 debe marcar error`() {
        llenarFormularioValido()
        viewModel.actualizarMonto("-500")

        assertFalse(viewModel.validarFormulario())
        assertEquals("El monto debe ser mayor que 0", viewModel.uiState.value.montoError)
    }

    @Test
    fun `monto con coma decimal debe ser aceptado`() {
        llenarFormularioValido()
        viewModel.actualizarMonto("5000,5")

        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.uiState.value.montoError)
    }

    @Test
    fun `formulario correcto debe retornar true sin errores`() {
        llenarFormularioValido()

        assertTrue(viewModel.validarFormulario())
        val state = viewModel.uiState.value
        assertNull(state.tipoServicioError)
        assertNull(state.fechaError)
        assertNull(state.clienteError)
        assertNull(state.montoError)
        assertNull(state.codigoError)
    }

    @Test
    fun `al escribir en un campo se limpia su error`() {
        viewModel.validarFormulario()
        viewModel.actualizarCliente("Nuevo cliente")
        viewModel.actualizarObservaciones("Sin comentarios")

        assertNull(viewModel.uiState.value.clienteError)
        assertEquals("Sin comentarios", viewModel.uiState.value.observaciones)
    }
}
