package com.casosemestral.gestionventas.ui.admin

import android.app.Application
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas SOLO de la administración de usuarios (rol ADMINISTRADOR)
class AdminUsuariosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk(relaxed = true)
    private lateinit var viewModel: AdminUsuariosViewModel

    private val admin = UsuarioEntity("admin", "h", "Admin", "admin@correo.cl", RolUsuario.ADMINISTRADOR.name)
    private val luis = UsuarioEntity("luis", "h", "Luis", "luis@correo.cl", RolUsuario.VENDEDOR.name)

    @Before
    fun setup() {
        coEvery { repository.obtenerUsuarios() } returns flowOf(listOf(admin, luis))
        coEvery { repository.cambiarRol(any(), any()) } returns Result.success(Unit)
        coEvery { repository.eliminarUsuario(any()) } returns Result.success(Unit)
        viewModel = AdminUsuariosViewModel(mockk<Application>(relaxed = true), repository)
        viewModel.establecerUsuarioSesion("admin")
    }

    @Test
    fun `al iniciar debe cargar la lista de usuarios`() {
        assertEquals(2, viewModel.uiState.value.usuarios.size)
    }

    @Test
    fun `cambiarRol de otro usuario debe llamar al repositorio`() {
        viewModel.cambiarRol("luis", RolUsuario.AUDITOR)

        coVerify(exactly = 1) { repository.cambiarRol("luis", RolUsuario.AUDITOR) }
        assertEquals("Rol de luis actualizado a Auditor (solo lectura)", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `el administrador no puede cambiar su propio rol`() {
        viewModel.cambiarRol("admin", RolUsuario.VENDEDOR)

        coVerify(exactly = 0) { repository.cambiarRol(any(), any()) }
        assertEquals("No puede cambiar su propio rol", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminar otro usuario debe pedir confirmacion y luego eliminar`() {
        viewModel.solicitarEliminar(luis)
        assertEquals(luis, viewModel.uiState.value.usuarioAEliminar)

        viewModel.confirmarEliminar()

        coVerify(exactly = 1) { repository.eliminarUsuario("luis") }
        assertNull(viewModel.uiState.value.usuarioAEliminar)
    }

    @Test
    fun `el administrador no puede eliminar su propia cuenta`() {
        viewModel.solicitarEliminar(admin)

        assertNull(viewModel.uiState.value.usuarioAEliminar)
        assertEquals("No puede eliminar su propia cuenta", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cancelarEliminar y limpiarMensaje deben limpiar el estado`() {
        viewModel.solicitarEliminar(luis)
        viewModel.cancelarEliminar()
        viewModel.cambiarRol("admin", RolUsuario.VENDEDOR)
        viewModel.limpiarMensaje()

        assertNull(viewModel.uiState.value.usuarioAEliminar)
        assertNull(viewModel.uiState.value.mensaje)
    }
}
