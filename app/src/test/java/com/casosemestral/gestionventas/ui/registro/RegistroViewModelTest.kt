package com.casosemestral.gestionventas.ui.registro

import android.app.Application
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.repository.UsuarioException
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO del registro de usuarios
class RegistroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk(relaxed = true)
    private val viewModel = RegistroViewModel(mockk<Application>(relaxed = true), repository)

    private fun llenarFormulario() {
        viewModel.onNombreChange("Luis Soto")
        viewModel.onUsuarioChange("luis")
        viewModel.onCorreoChange("luis@correo.cl")
        viewModel.onClaveChange("clave123")
        viewModel.onConfirmarChange("clave123")
    }

    @Test
    fun `formulario vacio debe marcar errores y no registrar`() {
        viewModel.registrar()

        val s = viewModel.uiState.value
        assertNotNull(s.nombreError)
        assertNotNull(s.usuarioError)
        assertNotNull(s.correoError)
        assertNotNull(s.claveError)
        assertNotNull(s.confirmarError)
        coVerify(exactly = 0) { repository.registrar(any(), any(), any(), any()) }
    }

    @Test
    fun `claves distintas deben marcar error de confirmacion`() {
        llenarFormulario()
        viewModel.onConfirmarChange("otra123")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Las claves no coinciden", viewModel.uiState.value.confirmarError)
    }

    @Test
    fun `registro exitoso debe marcar registrado`() {
        llenarFormulario()
        coEvery { repository.registrar(any(), any(), any(), any()) } returns
                Result.success(UsuarioEntity("luis", "h", "Luis Soto", "luis@correo.cl", "VENDEDOR"))

        viewModel.registrar()

        assertTrue(viewModel.uiState.value.registrado)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `usuario existente debe mostrar el mensaje de la excepcion`() {
        llenarFormulario()
        coEvery { repository.registrar(any(), any(), any(), any()) } returns
                Result.failure(UsuarioException.UsuarioYaExiste())

        viewModel.registrar()

        assertEquals("El nombre de usuario ya está registrado", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.registrado)
    }

    @Test
    fun `reiniciar debe limpiar el formulario`() {
        llenarFormulario()
        viewModel.reiniciar()
        assertEquals(RegistroUiState(), viewModel.uiState.value)
    }
}
