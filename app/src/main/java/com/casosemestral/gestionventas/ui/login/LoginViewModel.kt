package com.casosemestral.gestionventas.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.local.AppDatabase
import com.casosemestral.gestionventas.data.local.rolUsuario
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Las cuentas ahora se leen desde Room (UsuarioRepository) para permitir registro,
// recuperación de clave y modificación de perfil
class LoginViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: UsuarioRepository = UsuarioRepository(
        AppDatabase.getDatabase(app).usuarioDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        // Inserta las cuentas ficticias la primera vez que se abre la app
        viewModelScope.launch {
            try {
                repository.crearUsuariosIniciales()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = "No se pudieron cargar los usuarios de prueba") }
            }
        }
    }

    fun onUsuarioChange(valor: String) {
        _uiState.update {
            it.copy(usuario = valor, usuarioError = null, errorGeneral = null)
        }
    }

    fun onClaveChange(valor: String) {
        _uiState.update {
            it.copy(clave = valor, claveError = null, errorGeneral = null)
        }
    }

    fun validarFormulario(): Boolean {
        val estado = _uiState.value
        val usuarioError = if (estado.usuario.isBlank()) "Usuario obligatorio" else null
        val claveError = if (estado.clave.isBlank()) "Clave obligatoria" else null

        _uiState.update {
            it.copy(usuarioError = usuarioError, claveError = claveError)
        }
        return usuarioError == null && claveError == null
    }

    fun iniciarSesion() {
        if (!validarFormulario()) return

        val estado = _uiState.value
        viewModelScope.launch {
            val cuenta = try {
                repository.autenticar(estado.usuario, estado.clave)
            } catch (e: Exception) {
                null
            }

            if (cuenta != null) {
                _uiState.update {
                    it.copy(
                        autenticado = true,
                        nombreUsuario = cuenta.nombre,
                        rol = cuenta.rolUsuario(),
                        usuarioId = cuenta.usuario,
                        errorGeneral = null
                    )
                }
            } else {
                _uiState.update { it.copy(errorGeneral = "Usuario o clave incorrectos") }
            }
        }
    }

    // Se llama desde Perfil para que el menú muestre el nombre actualizado
    fun actualizarNombreSesion(nombre: String) {
        _uiState.update { it.copy(nombreUsuario = nombre) }
    }

    fun consumirAutenticacion() {
        _uiState.update { it.copy(autenticado = false, clave = "") }
    }

    fun cerrarSesion() {
        _uiState.value = LoginUiState()
    }
}
