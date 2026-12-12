package com.casosemestral.gestionventas.ui.perfil

import android.app.Application
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.repository.UsuarioException
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO de la modificación de perfil
class PerfilViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk(relaxed = true)
    private val viewModel = PerfilViewModel(mockk<Application>(relaxed = true), repository)

    private val ana = UsuarioEntity("ana", "hash", "Ana Pérez", "ana@correo.cl", RolUsuario.SUPERVISOR.name)

    @Before
    fun setup() {
        coEvery { repository.obtenerUsuario("ana") } returns ana
        viewModel.cargarPerfil("ana")
    }

    @Test
    fun `cargarPerfil debe mostrar los datos del usuario de la sesion`() {
        val s = viewModel.uiState.value
        assertEquals("Ana Pérez", s.nombre)
        assertEquals("ana@correo.cl", s.correo)
        assertEquals(RolUsuario.SUPERVISOR, s.rol)
    }

    @Test
    fun `cargarPerfil de usuario inexistente debe mostrar error`() {
        coEvery { repository.obtenerUsuario("nadie") } returns null
        viewModel.cargarPerfil("nadie")
        assertEquals("No se encontró el usuario de la sesión", viewModel.uiState.value.errorGeneral)
    }

    @Test
    fun `guardar sin clave actual debe marcar error y no llamar al repositorio`() {
        viewModel.guardar()

        assertEquals("Ingrese su clave actual para confirmar", viewModel.uiState.value.claveActualError)
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `clave nueva invalida debe marcar error`() {
        viewModel.onClaveActualChange("clave123")
        viewModel.onClaveNuevaChange("abc")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Mínimo 6 caracteres", viewModel.uiState.value.claveNuevaError)
    }

    @Test
    fun `guardar correcto debe mostrar exito y devolver el nombre nuevo`() {
        var nombreRecibido = ""
        coEvery { repository.actualizarPerfil("ana", "Ana María", "ana@correo.cl", "clave123", null) } returns
                Result.success(ana.copy(nombre = "Ana María"))
        viewModel.onNombreChange("Ana María")
        viewModel.onClaveActualChange("clave123")

        viewModel.guardar { nombreRecibido = it }

        assertEquals("Perfil actualizado correctamente", viewModel.uiState.value.mensajeExito)
        assertEquals("Ana María", nombreRecibido)
        assertEquals("", viewModel.uiState.value.claveActual) // se limpia por seguridad
    }

    @Test
    fun `clave actual incorrecta debe mostrar el mensaje de la excepcion`() {
        coEvery { repository.actualizarPerfil(any(), any(), any(), any(), any()) } returns
                Result.failure(UsuarioException.ClaveActualIncorrecta())
        viewModel.onClaveActualChange("mala123")

        viewModel.guardar()

        assertEquals("La clave actual es incorrecta", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.mensajeExito)
    }
}
