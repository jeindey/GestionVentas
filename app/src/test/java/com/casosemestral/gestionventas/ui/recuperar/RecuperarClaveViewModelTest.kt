package com.casosemestral.gestionventas.ui.recuperar

import android.app.Application
import com.casosemestral.gestionventas.data.repository.UsuarioException
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO de la recuperación de contraseña
class RecuperarClaveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk(relaxed = true)
    private val viewModel = RecuperarClaveViewModel(mockk<Application>(relaxed = true), repository)

    private fun llenarFormulario() {
        viewModel.onUsuarioChange("ana")
        viewModel.onCorreoChange("ana@correo.cl")
        viewModel.onClaveChange("nueva456")
        viewModel.onConfirmarChange("nueva456")
    }

    @Test
    fun `formulario vacio debe marcar errores y no llamar al repositorio`() {
        viewModel.recuperar()

        val s = viewModel.uiState.value
        assertNotNull(s.usuarioError)
        assertNotNull(s.correoError)
        assertNotNull(s.claveError)
        coVerify(exactly = 0) { repository.recuperarClave(any(), any(), any()) }
    }

    @Test
    fun `datos correctos deben cambiar la clave`() {
        llenarFormulario()
        coEvery { repository.recuperarClave("ana", "ana@correo.cl", "nueva456") } returns Result.success(Unit)

        viewModel.recuperar()

        assertTrue(viewModel.uiState.value.claveCambiada)
    }

    @Test
    fun `usuario y correo que no coinciden deben mostrar error`() {
        llenarFormulario()
        coEvery { repository.recuperarClave(any(), any(), any()) } returns
                Result.failure(UsuarioException.DatosNoCoinciden())

        viewModel.recuperar()

        assertEquals("El usuario y el correo no coinciden", viewModel.uiState.value.errorGeneral)
    }

    @Test
    fun `reiniciar debe limpiar el estado`() {
        llenarFormulario()
        viewModel.reiniciar()
        assertEquals(RecuperarClaveUiState(), viewModel.uiState.value)
    }
}
