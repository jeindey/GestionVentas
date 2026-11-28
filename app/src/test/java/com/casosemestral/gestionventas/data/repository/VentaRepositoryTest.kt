package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.data.remote.dto.VentaApiDto
import com.casosemestral.gestionventas.data.remote.dto.toDto
import com.casosemestral.gestionventas.ui.venta.ESTADO_BORRADOR
import com.casosemestral.gestionventas.ui.venta.ESTADO_VALIDADA
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class VentaRepositoryTest {

    private val dao: VentaDao = mockk(relaxed = true)
    private val api: VentaApiService = mockk(relaxed = true)
    private lateinit var repository: VentaRepository

    private val ventaEjemplo = VentaEntity(
        id = 1,
        tipoServicio = "Convenio Salud",
        fechaOperacion = "10/03/2025",
        cliente = "Duoc UC",
        monto = 150000.0,
        codigoAutorizacion = "AUT999",
        observaciones = "",
        respaldoUri = null,
        estado = ESTADO_BORRADOR
    )

    @Before
    fun setup() {
        repository = VentaRepository(dao = dao, api = api)
    }

    @Test
    fun `obtenerVentas debe retornar el flujo proveniente de Room DAO`() = runTest {
        val lista = listOf(ventaEjemplo)
        coEvery { dao.obtenerVentas() } returns flowOf(lista)

        val resultado = repository.obtenerVentas().first()

        assertEquals(1, resultado.size)
        assertEquals("AUT999", resultado[0].codigoAutorizacion)
        coVerify(exactly = 1) { dao.obtenerVentas() }
    }

    @Test
    fun `sincronizarConServidor debe descargar ventas de la API e insertarlas en Room`() = runTest {
        val dtoList = listOf(ventaEjemplo.toDto())
        coEvery { api.obtenerVentas() } returns Response.success(dtoList)

        val result = repository.sincronizarConServidor()

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        coVerify(exactly = 1) { dao.insertarVentas(any()) }
    }

    @Test
    fun `sincronizarConServidor debe retornar error si la API responde con fallo HTTP`() = runTest {
        coEvery { api.obtenerVentas() } returns Response.error(500, mockk(relaxed = true))

        val result = repository.sincronizarConServidor()

        assertTrue(result.isFailure)
    }

    @Test
    fun `insertarVenta debe guardar localmente en Room primero`() = runTest {
        coEvery { dao.insertarVenta(any()) } returns 1L
        coEvery { api.crearVenta(any()) } returns Response.success(ventaEjemplo.toDto())

        val result = repository.insertarVenta(ventaEjemplo)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { dao.insertarVenta(ventaEjemplo) }
    }

    @Test
    fun `cambiarEstado debe actualizar Room local y notificar al microservicio Spring Boot`() = runTest {
        coEvery { dao.obtenerVentaPorId(1) } returns ventaEjemplo
        val dtoValidado = ventaEjemplo.copy(estado = ESTADO_VALIDADA).toDto()
        coEvery { api.cambiarEstado(eq(1), any()) } returns Response.success(dtoValidado)

        val result = repository.cambiarEstado(1, ESTADO_VALIDADA)

        assertTrue(result.isSuccess)
        assertEquals(ESTADO_VALIDADA, result.getOrNull()?.estado)
        coVerify(exactly = 2) { dao.actualizarVenta(any()) }
    }
}