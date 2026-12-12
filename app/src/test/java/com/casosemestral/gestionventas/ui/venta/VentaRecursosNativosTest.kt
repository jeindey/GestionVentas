package com.casosemestral.gestionventas.ui.venta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas SOLO de la lógica conectada a recursos nativos (cámara/QR y galería)
class VentaRecursosNativosTest : BaseVentaViewModelTest() {

    @Test
    fun `onQrDetectado debe cargar el codigo y adjuntar respaldo`() {
        viewModel.onQrDetectado("QR_AUT_777")

        val state = viewModel.uiState.value
        assertEquals("QR_AUT_777", state.codigoAutorizacion)
        assertEquals("QR: QR_AUT_777", state.respaldoUri)
    }

    @Test
    fun `onQrDetectado debe quitar espacios y limpiar el error del codigo`() {
        viewModel.validarFormulario()
        viewModel.onQrDetectado("  AUT-55  ")

        assertEquals("AUT-55", viewModel.uiState.value.codigoAutorizacion)
        assertNull(viewModel.uiState.value.codigoError)
    }

    @Test
    fun `onComprobanteSeleccionado debe guardar la uri de la foto elegida en galeria`() {
        val uri = "content://media/picker/0/com.android.providers.media.photopicker/media/1000"

        viewModel.onComprobanteSeleccionado(uri)

        assertEquals(uri, viewModel.uiState.value.respaldoUri)
    }
}
