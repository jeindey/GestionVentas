package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.remote.api.MindicadorApiService
import com.casosemestral.gestionventas.data.remote.dto.MindicadorResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

// Pruebas SOLO del repositorio de la API externa (Retrofit mockeado)
class IndicadoresRepositoryTest {

    private val api: MindicadorApiService = mockk()
    private val repository = IndicadoresRepository(api)

    @Test
    fun `respuesta 200 debe retornar success con los datos`() = runTest {
        coEvery { api.getIndicadores() } returns Response.success(MindicadorResponseDto(version = "1.7.0"))

        val result = repository.obtenerIndicadores()

        assertTrue(result.isSuccess)
        assertEquals("1.7.0", result.getOrNull()?.version)
    }

    @Test
    fun `respuesta HTTP con error debe retornar failure`() = runTest {
        coEvery { api.getIndicadores() } returns Response.error(503, "".toResponseBody(null))

        assertTrue(repository.obtenerIndicadores().isFailure)
    }

    @Test
    fun `excepcion de red debe capturarse y retornar failure`() = runTest {
        coEvery { api.getIndicadores() } throws IOException("Sin internet")

        val result = repository.obtenerIndicadores()

        assertTrue(result.isFailure)
        assertEquals("Sin internet", result.exceptionOrNull()?.message)
    }
}
