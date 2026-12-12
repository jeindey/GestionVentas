package com.casosemestral.gestionventas.ui.indicadores

import com.casosemestral.gestionventas.data.remote.dto.IndicadorValorDto
import com.casosemestral.gestionventas.data.remote.dto.MindicadorResponseDto
import com.casosemestral.gestionventas.data.repository.IndicadoresRepository
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO del ViewModel de la API externa (mindicador.cl)
class IndicadoresViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: IndicadoresRepository = mockk()

    @Test
    fun `respuesta exitosa debe formatear los valores y quitar el cargando`() {
        coEvery { repository.obtenerIndicadores() } returns Result.success(
            MindicadorResponseDto(
                fecha = "2026-12-10T03:00:00.000Z",
                uf = IndicadorValorDto(codigo = "uf", valor = 38000.0),
                dolar = null,
                euro = IndicadorValorDto(codigo = "euro", valor = 1000.0)
            )
        )

        val viewModel = IndicadoresViewModel(repository)

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertTrue(state.ufValor!!.contains("38"))
        assertEquals("N/D", state.dolarValor) // indicador ausente
        assertEquals("2026-12-10", state.fechaActualizacion)
    }

    @Test
    fun `error de red debe mostrar mensaje de error`() {
        coEvery { repository.obtenerIndicadores() } returns
                Result.failure(Exception("Sin conexión"))

        val viewModel = IndicadoresViewModel(repository)

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("Sin conexión"))
    }
}
