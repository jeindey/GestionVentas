package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoVentaTest {

    private fun crearVentaConEstado(estado: String): VentaEntity {
        return VentaEntity(
            id = 1,
            tipoServicio = "Servicio de Prueba",
            fechaOperacion = "15/03/2025",
            cliente = "Cliente Prueba",
            monto = 50000.0,
            codigoAutorizacion = "AUT123",
            observaciones = "",
            respaldoUri = null,
            estado = estado
        )
    }

    @Test
    fun `venta en estado Borrador debe ser editable`() {
        val venta = crearVentaConEstado(ESTADO_BORRADOR)
        assertTrue(venta.esEditable())
    }

    @Test
    fun `venta en estado Pendiente de revision debe ser editable`() {
        val venta = crearVentaConEstado(ESTADO_PENDIENTE)
        assertTrue(venta.esEditable())
    }

    @Test
    fun `venta en estado Observada debe ser editable para permitir correccion`() {
        val venta = crearVentaConEstado(ESTADO_OBSERVADA)
        assertTrue(venta.esEditable())
    }

    @Test
    fun `venta en estado Validada NO debe ser editable`() {
        val venta = crearVentaConEstado(ESTADO_VALIDADA)
        assertFalse(venta.esEditable())
    }

    @Test
    fun `venta en estado Rechazada NO debe ser editable`() {
        val venta = crearVentaConEstado(ESTADO_RECHAZADA)
        assertFalse(venta.esEditable())
    }
}