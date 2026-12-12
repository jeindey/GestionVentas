package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.data.remote.dto.toDto
import com.casosemestral.gestionventas.ui.venta.ESTADO_BORRADOR
import com.casosemestral.gestionventas.ui.venta.ESTADO_VALIDADA
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

// Pruebas SOLO de la comunicación con el microservicio Spring Boot (Retrofit mockeado)
class VentaRepositoryRemotoTest {

    private val dao: VentaDao = mockk(relaxed = true)
    private val api: VentaApiService = mockk()
    private val repository = VentaRepository(dao = dao, api = api)

    private val venta = VentaEntity(
        id = 1,
        tipoServicio = "Convenio Automotriz",
        fechaOperacion = "10/03/2025",
        cliente = "Cliente Ficticio",
        monto = 150000.0,
        codigoAutorizacion = "AUT999",
        observaciones = "",
        respaldoUri = null,
        estado = ESTADO_BORRADOR
    )

    @Test
    fun `sincronizar debe descargar ventas del microservicio y guardarlas en Room`() = runTest {
        coEvery { api.obtenerVentas() } returns Response.success(listOf(venta.toDto()))

        val result = repository.sincronizarConServidor()

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        coVerify(exactly = 1) { dao.insertarVentas(any()) }
    }

    @Test
    fun `sincronizar con error HTTP debe retornar failure sin tocar Room`() = runTest {
        coEvery { api.obtenerVentas() } returns Response.error(500, "".toResponseBody(null))

        assertTrue(repository.sincronizarConServidor().isFailure)
        coVerify(exactly = 0) { dao.insertarVentas(any()) }
    }

    @Test
    fun `sincronizar sin conexion debe capturar la excepcion`() = runTest {
        coEvery { api.obtenerVentas() } throws IOException("Timeout")

        assertTrue(repository.sincronizarConServidor().isFailure)
    }

    @Test
    fun `insertarVenta debe enviar la venta al microservicio (POST)`() = runTest {
        coEvery { dao.insertarVenta(any()) } returns 1L
        coEvery { api.crearVenta(any()) } returns Response.success(venta.toDto())

        val result = repository.insertarVenta(venta)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { api.crearVenta(any()) }
        coVerify(exactly = 1) { dao.actualizarVenta(any()) } // se guarda la respuesta del servidor
    }

    @Test
    fun `insertarVenta con rechazo del servidor debe conservar la venta local`() = runTest {
        coEvery { dao.insertarVenta(any()) } returns 1L
        coEvery { api.crearVenta(any()) } returns Response.error(409, "".toResponseBody(null))

        val result = repository.insertarVenta(venta)

        assertEquals(venta, result.getOrNull())
    }

    @Test
    fun `actualizarVenta debe enviar PUT al microservicio`() = runTest {
        coEvery { api.actualizarVenta(1, any()) } returns Response.success(venta.toDto())

        val result = repository.actualizarVenta(venta)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { api.actualizarVenta(1, any()) }
    }

    @Test
    fun `eliminarVenta debe enviar DELETE al microservicio`() = runTest {
        coEvery { api.eliminarVenta(1) } returns Response.success(Unit)

        repository.eliminarVenta(venta)

        coVerify(exactly = 1) { api.eliminarVenta(1) }
    }

    @Test
    fun `cambiarEstado debe actualizar Room y notificar al microservicio (PATCH)`() = runTest {
        coEvery { dao.obtenerVentaPorId(1) } returns venta
        val dtoValidado = venta.copy(estado = ESTADO_VALIDADA).toDto()
        coEvery { api.cambiarEstado(eq(1), any()) } returns Response.success(dtoValidado)

        val result = repository.cambiarEstado(1, ESTADO_VALIDADA)

        assertEquals(ESTADO_VALIDADA, result.getOrNull()?.estado)
        coVerify(exactly = 2) { dao.actualizarVenta(any()) } // local + respuesta del servidor
    }
}
