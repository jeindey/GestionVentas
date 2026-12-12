package com.casosemestral.gestionventas.data.remote

import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.dto.VentaApiDto
import com.casosemestral.gestionventas.data.remote.dto.toDto
import com.casosemestral.gestionventas.data.remote.dto.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas SOLO de la conversión entre Room (VentaEntity) y la API (VentaApiDto)
class VentaMapperTest {

    @Test
    fun `toDto de una venta nueva debe enviar id null`() {
        val entidad = VentaEntity(
            id = 0, tipoServicio = "Dental", fechaOperacion = "10/03/2025",
            cliente = "Cliente", monto = 100.0, codigoAutorizacion = "A1",
            observaciones = "", respaldoUri = null, estado = "Borrador"
        )

        assertNull(entidad.toDto().id)
    }

    @Test
    fun `toEntity debe convertir observaciones null en texto vacio`() {
        val dto = VentaApiDto(
            id = 4, tipoServicio = "Dental", fechaOperacion = "10/03/2025",
            cliente = "Cliente", monto = 100.0, codigoAutorizacion = "A1",
            observaciones = null, estado = "Borrador"
        )

        val entidad = dto.toEntity()

        assertEquals(4, entidad.id)
        assertEquals("", entidad.observaciones)
    }
}
