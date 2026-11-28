package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.data.remote.dto.VentaApiDto
import com.casosemestral.gestionventas.ui.venta.ESTADO_BORRADOR
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class VentaRepositoryTest {

    private lateinit var dao: VentaDao
    private lateinit var api: VentaApiService
    private lateinit var repository: VentaRepository

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        repository = VentaRepository(dao, api)
    }

    @Test
    fun `insertarVenta guarda en Room y sincroniza con backend conservando id local`() = runTest {
        val nuevaVenta = VentaEntity(
            id = 0,
            tipoServicio = "Convenio Dental",
            fechaOperacion = "28/11/2026",
            cliente = "Cliente Ficticio",
            monto = 35000.0,
            codigoAutorizacion = "AUT-500",
            observaciones = "Observación prueba",
            respaldoUri = null,
            estado = ESTADO_BORRADOR
        )

        coEvery { dao.insertarVenta(any()) } returns 7L
        coEvery { api.crearVenta(any()) } returns Response.success(
            VentaApiDto(
                id = 99,
                tipoServicio = "Convenio Dental",
                fechaOperacion = "28/11/2026",
                cliente = "Cliente Ficticio",
                monto = 35000.0,
                codigoAutorizacion = "AUT-500",
                observaciones = "Observación prueba",
                respaldoUri = null,
                estado = ESTADO_BORRADOR
            )
        )

        val resultado = repository.insertarVenta(nuevaVenta)

        assertTrue(resultado.isSuccess)
        assertEquals(7, resultado.getOrNull()?.id)
        coVerify(exactly = 1) { dao.actualizarVenta(match { it.id == 7 }) }
    }

    @Test
    fun `sincronizarConServidor retorna failure si el servidor falla`() = runTest {
        coEvery { api.obtenerVentas() } throws RuntimeException("Sin conexión al microservicio")

        val resultado = repository.sincronizarConServidor()

        assertTrue(resultado.isFailure)
    }

    @Test
    fun `actualizarVenta actualiza en Room y sincroniza con el microservicio`() = runTest {
        val ventaEditada = VentaEntity(
            id = 7,
            tipoServicio = "Convenio Dental",
            fechaOperacion = "28/11/2026",
            cliente = "Cliente Actualizado",
            monto = 45000.0,
            codigoAutorizacion = "AUT-500",
            observaciones = "Editada",
            respaldoUri = null,
            estado = ESTADO_BORRADOR
        )
        coEvery { api.actualizarVenta(eq(7), any()) } returns Response.success(
            VentaApiDto(
                id = 7,
                tipoServicio = "Convenio Dental",
                fechaOperacion = "28/11/2026",
                cliente = "Cliente Actualizado",
                monto = 45000.0,
                codigoAutorizacion = "AUT-500",
                observaciones = "Editada",
                respaldoUri = null,
                estado = ESTADO_BORRADOR
            )
        )

        val resultado = repository.actualizarVenta(ventaEditada)

        assertTrue(resultado.isSuccess)
        coVerify(exactly = 2) { dao.actualizarVenta(ventaEditada) }
    }

    @Test
    fun `eliminarVenta elimina en Room y notifica al microservicio`() = runTest {
        val ventaAEliminar = VentaEntity(
            id = 8,
            tipoServicio = "Automotriz",
            fechaOperacion = "28/11/2026",
            cliente = "Cliente Borrar",
            monto = 15000.0,
            codigoAutorizacion = "DEL-08",
            observaciones = "",
            respaldoUri = null,
            estado = ESTADO_BORRADOR
        )
        coEvery { api.eliminarVenta(8) } returns Response.success(Unit)

        val resultado = repository.eliminarVenta(ventaAEliminar)

        assertTrue(resultado.isSuccess)
        coVerify(exactly = 1) { dao.eliminarVenta(ventaAEliminar) }
    }

    @Test
    fun `cambiarEstado actualiza estado en Room y llama a PATCH del microservicio`() = runTest {
        val ventaExistente = VentaEntity(
            id = 10,
            tipoServicio = "Servicio Prueba",
            fechaOperacion = "28/11/2026",
            cliente = "Cliente Prueba",
            monto = 50000.0,
            codigoAutorizacion = "AUT-10",
            observaciones = "",
            respaldoUri = null,
            estado = "Pendiente de revisión"
        )
        coEvery { dao.obtenerVentaPorId(10) } returns ventaExistente
        coEvery { api.cambiarEstado(eq(10), any()) } returns Response.success(mockk())

        val resultado = repository.cambiarEstado(10, "Validada", null)

        assertTrue(resultado.isSuccess)
        coVerify(exactly = 1) { dao.actualizarVenta(any()) }
    }

    @Test
    fun `sincronizarConServidor retorna success y guarda ventas remotas en Room`() = runTest {
        val remotas = listOf(
            VentaApiDto(
                id = 1,
                tipoServicio = "Servicio Remoto",
                fechaOperacion = "28/11/2026",
                cliente = "Cliente Remoto",
                monto = 60000.0,
                codigoAutorizacion = "REM-01",
                observaciones = "",
                respaldoUri = null,
                estado = "Pendiente de revisión"
            )
        )
        coEvery { api.obtenerVentas() } returns Response.success(remotas)

        val resultado = repository.sincronizarConServidor()

        assertTrue(resultado.isSuccess)
        coVerify(atLeast = 1) { dao.insertarVentas(any()) }
    }

    @Test
    fun `obtenerVentaPorCodigo retorna la venta encontrada en DAO`() = runTest {
        val esperada = VentaEntity(
            id = 4,
            tipoServicio = "Convenio Dental",
            fechaOperacion = "28/11/2026",
            cliente = "Cliente Ficticio",
            monto = 28000.0,
            codigoAutorizacion = "COD-400",
            observaciones = "",
            respaldoUri = null,
            estado = ESTADO_BORRADOR
        )
        coEvery { dao.obtenerVentaPorCodigo("COD-400") } returns esperada

        val obtenida = repository.obtenerVentaPorCodigo("COD-400")

        assertEquals(esperada, obtenida)
    }
}