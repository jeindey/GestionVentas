package com.casosemestral.gestionventas.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.local.AppDatabase
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Exclusivo del rol ADMINISTRADOR: ver usuarios, cambiar roles y eliminar cuentas
class AdminUsuariosViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: UsuarioRepository = UsuarioRepository(
        AppDatabase.getDatabase(app).usuarioDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(AdminUsuariosUiState())
    val uiState: StateFlow<AdminUsuariosUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.obtenerUsuarios().collect { lista ->
                _uiState.update { it.copy(usuarios = lista) }
            }
        }
    }

    fun establecerUsuarioSesion(usuario: String) {
        _uiState.update { it.copy(usuarioSesion = usuario) }
    }

    fun cambiarRol(usuario: String, rol: RolUsuario) {
        // Regla: el administrador no puede quitarse su propio rol
        if (usuario == _uiState.value.usuarioSesion) {
            _uiState.update { it.copy(mensaje = "No puede cambiar su propio rol") }
            return
        }
        viewModelScope.launch {
            repository.cambiarRol(usuario, rol).fold(
                onSuccess = { _uiState.update { it.copy(mensaje = "Rol de $usuario actualizado a ${rol.etiqueta}") } },
                onFailure = { e -> _uiState.update { it.copy(mensaje = e.message ?: "No se pudo cambiar el rol") } }
            )
        }
    }

    fun solicitarEliminar(usuario: UsuarioEntity) {
        if (usuario.usuario == _uiState.value.usuarioSesion) {
            _uiState.update { it.copy(mensaje = "No puede eliminar su propia cuenta") }
            return
        }
        _uiState.update { it.copy(usuarioAEliminar = usuario) }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(usuarioAEliminar = null) }
    }

    fun confirmarEliminar() {
        val usuario = _uiState.value.usuarioAEliminar ?: return
        viewModelScope.launch {
            repository.eliminarUsuario(usuario.usuario).fold(
                onSuccess = { _uiState.update { it.copy(usuarioAEliminar = null, mensaje = "Usuario ${usuario.usuario} eliminado") } },
                onFailure = { e -> _uiState.update { it.copy(usuarioAEliminar = null, mensaje = e.message ?: "No se pudo eliminar") } }
            )
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
