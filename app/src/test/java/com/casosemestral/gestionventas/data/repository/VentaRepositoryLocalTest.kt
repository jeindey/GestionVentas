package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.ui.venta.ESTADO_BORRADOR
import com.casosemestral.gestionventas.ui.venta.ESTADO_VALIDADA
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Pruebas SOLO de la persistencia local (Room) del repositorio.
// La API se simula caída para comprobar que Room funciona como respaldo offline.
class VentaRepositoryLocalTest {

    private val dao: VentaDao = mockk(relaxed = true)
    private val api: VentaApiService = mockk()
    private val repository = VentaRepository(dao = dao, api = api)

    private val venta = VentaEntity(
        id = 1,
        tipoServicio = "Convenio Salud",
        fechaOperacion = "10/03/2025",
        cliente = "Cliente Ficticio",
        monto = 150000.0,
        codigoAutorizacion = "AUT999",
        observaciones = "",
        respaldoUri = null,
        estado = ESTADO_BORRADOR
    )

    @Test
    fun `obtenerVentas debe retornar el flujo de Room`() = runTest {
        coEvery { dao.obtenerVentas() } returns flowOf(listOf(venta))

        val resultado = repository.obtenerVentas().first()

        assertEquals("AUT999", resultado[0].codigoAutorizacion)
    }

    @Test
    fun `insertarVenta sin servidor debe conservar la venta local con el id generado`() = runTest {
        coEvery { dao.insertarVenta(any()) } returns 7L
        coEvery { api.crearVenta(any()) } throws IOException("Servidor apagado")

        val result = repository.insertarVenta(venta.copy(id = 0))

        assertTrue(result.isSuccess)
        assertEquals(7, result.getOrNull()?.id)
        coVerify(exactly = 1) { dao.insertarVenta(any()) }
    }

    @Test
    fun `actualizarVenta sin servidor debe actualizar Room igualmente`() = runTest {
        coEvery { api.actualizarVenta(any(), any()) } throws IOException()

        val result = repository.actualizarVenta(venta)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { dao.actualizarVenta(venta) }
    }

    @Test
    fun `eliminarVenta sin servidor debe eliminar de Room igualmente`() = runTest {
        coEvery { api.eliminarVenta(any()) } throws IOException()

        val result = repository.eliminarVenta(venta)

        assertTrue(result.getOrNull() == true)
        coVerify(exactly = 1) { dao.eliminarVenta(venta) }
    }

    @Test
    fun `cambiarEstado sin servidor debe dejar el nuevo estado en Room`() = runTest {
        coEvery { dao.obtenerVentaPorId(1) } returns venta
        coEvery { api.cambiarEstado(any(), any()) } throws IOException()

        val result = repository.cambiarEstado(1, ESTADO_VALIDADA)

        assertEquals(ESTADO_VALIDADA, result.getOrNull()?.estado)
        coVerify(exactly = 1) { dao.actualizarVenta(match { it.estado == ESTADO_VALIDADA }) }
    }

    @Test
    fun `cambiarEstado de una venta inexistente debe retornar failure`() = runTest {
        coEvery { dao.obtenerVentaPorId(50) } returns null

        assertTrue(repository.cambiarEstado(50, ESTADO_VALIDADA).isFailure)
    }

    @Test
    fun `existeCodigo y busquedas deben delegar en el DAO`() = runTest {
        coEvery { dao.existeCodigo("AUT999") } returns 1
        coEvery { dao.existeCodigo("NUEVO") } returns 0
        coEvery { dao.obtenerVentaPorId(1) } returns venta
        coEvery { dao.obtenerVentaPorCodigo("NADA") } returns null

        assertTrue(repository.existeCodigo("AUT999"))
        assertFalse(repository.existeCodigo("NUEVO"))
        assertEquals(venta, repository.obtenerVentaPorId(1))
        assertNull(repository.obtenerVentaPorCodigo("NADA"))
    }
}
