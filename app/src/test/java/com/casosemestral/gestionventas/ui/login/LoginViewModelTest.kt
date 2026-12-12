package com.casosemestral.gestionventas.ui.login

import android.app.Application
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO del inicio de sesión y la asignación de rol
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val repository: UsuarioRepository = mockk(relaxed = true)
    private lateinit var viewModel: LoginViewModel

    private fun cuenta(usuario: String, nombre: String, rol: RolUsuario) =
        UsuarioEntity(usuario, "hash", nombre, "$usuario@gestionventas.cl", rol.name)

    @Before
    fun setup() {
        coEvery { repository.autenticar(any(), any()) } returns null
        viewModel = LoginViewModel(application, repository)
    }

    @Test
    fun `al iniciar debe crear los usuarios de prueba`() {
        coVerify(exactly = 1) { repository.crearUsuariosIniciales() }
    }

    @Test
    fun `campos vacios deben marcar error y no autenticar`() {
        viewModel.iniciarSesion()

        val state = viewModel.uiState.value
        assertEquals("Usuario obligatorio", state.usuarioError)
        assertEquals("Clave obligatoria", state.claveError)
        assertFalse(state.autenticado)
        coVerify(exactly = 0) { repository.autenticar(any(), any()) }
    }

    @Test
    fun `credenciales de vendedor deben autenticar con rol VENDEDOR`() {
        coEvery { repository.autenticar("vendedor1", "ven123") } returns
                cuenta("vendedor1", "Vendedor Uno", RolUsuario.VENDEDOR)
        viewModel.onUsuarioChange("vendedor1")
        viewModel.onClaveChange("ven123")

        viewModel.iniciarSesion()

        val state = viewModel.uiState.value
        assertTrue(state.autenticado)
        assertEquals(RolUsuario.VENDEDOR, state.rol)
        assertEquals("Vendedor Uno", state.nombreUsuario)
        assertEquals("vendedor1", state.usuarioId)
    }

    @Test
    fun `credenciales de administrador deben autenticar con rol ADMINISTRADOR`() {
        coEvery { repository.autenticar("admin", "admin123") } returns
                cuenta("admin", "Administrador General", RolUsuario.ADMINISTRADOR)
        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("admin123")

        viewModel.iniciarSesion()

        assertEquals(RolUsuario.ADMINISTRADOR, viewModel.uiState.value.rol)
    }

    @Test
    fun `clave incorrecta debe mostrar error general`() {
        viewModel.onUsuarioChange("vendedor1")
        viewModel.onClaveChange("incorrecta")

        viewModel.iniciarSesion()

        assertEquals("Usuario o clave incorrectos", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.autenticado)
    }

    @Test
    fun `escribir de nuevo debe limpiar los errores`() {
        viewModel.iniciarSesion()
        assertNotNull(viewModel.uiState.value.usuarioError)

        viewModel.onUsuarioChange("v")
        viewModel.onClaveChange("c")

        assertNull(viewModel.uiState.value.usuarioError)
        assertNull(viewModel.uiState.value.claveError)
    }

    @Test
    fun `actualizarNombreSesion debe cambiar el nombre mostrado`() {
        viewModel.actualizarNombreSesion("Nombre Nuevo")

        assertEquals("Nombre Nuevo", viewModel.uiState.value.nombreUsuario)
    }

    @Test
    fun `consumirAutenticacion y cerrarSesion deben limpiar la sesion`() {
        coEvery { repository.autenticar(any(), any()) } returns
                cuenta("supervisor", "Supervisor", RolUsuario.SUPERVISOR)
        viewModel.onUsuarioChange("supervisor")
        viewModel.onClaveChange("super123")
        viewModel.iniciarSesion()

        viewModel.consumirAutenticacion()
        assertFalse(viewModel.uiState.value.autenticado)
        assertEquals("", viewModel.uiState.value.clave)

        viewModel.cerrarSesion()
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }
}
