package com.casosemestral.gestionventas.ui.venta

import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas SOLO de la sincronización con el microservicio Spring Boot
class VentaSincronizacionTest : BaseVentaViewModelTest() {

    @Test
    fun `sincronizacion exitosa debe informar cuantas ventas se descargaron`() = runTest {
        coEvery { repository.sincronizarConServidor() } returns
                Result.success(listOf(crearVenta(id = 1), crearVenta(id = 2, codigo = "AUT2")))

        viewModel.sincronizarConServidor()

        val state = viewModel.uiState.value
        assertFalse(state.sincronizando)
        assertEquals("Sincronizado con servidor (2 ventas)", state.mensajeSync)
    }

    @Test
    fun `sincronizacion fallida debe informar modo offline`() = runTest {
        coEvery { repository.sincronizarConServidor() } returns
                Result.failure(Exception("Servidor caído"))

        viewModel.sincronizarConServidor()

        assertEquals(
            "Modo Offline: datos respaldados localmente en Room",
            viewModel.uiState.value.mensajeSync
        )
    }

    @Test
    fun `limpiarMensajeSync debe borrar el mensaje`() = runTest {
        coEvery { repository.sincronizarConServidor() } returns Result.success(emptyList())
        viewModel.sincronizarConServidor()

        viewModel.limpiarMensajeSync()

        assertNull(viewModel.uiState.value.mensajeSync)
    }
}
