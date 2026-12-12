package com.casosemestral.gestionventas.ui.recuperar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.local.AppDatabase
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.utils.UsuarioValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarClaveViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: UsuarioRepository = UsuarioRepository(
        AppDatabase.getDatabase(app).usuarioDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(RecuperarClaveUiState())
    val uiState: StateFlow<RecuperarClaveUiState> = _uiState.asStateFlow()

    fun onUsuarioChange(v: String) = _uiState.update { it.copy(usuario = v, usuarioError = null, errorGeneral = null) }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, errorGeneral = null) }
    fun onClaveChange(v: String) = _uiState.update { it.copy(claveNueva = v, claveError = null) }
    fun onConfirmarChange(v: String) = _uiState.update { it.copy(confirmarClave = v, confirmarError = null) }

    fun validarFormulario(): Boolean {
        val s = _uiState.value
        val usuarioError = if (s.usuario.isBlank()) "Usuario obligatorio" else null
        val correoError = UsuarioValidador.validarCorreo(s.correo)
        val claveError = UsuarioValidador.validarClave(s.claveNueva)
        val confirmarError = UsuarioValidador.validarConfirmacion(s.claveNueva, s.confirmarClave)

        _uiState.update {
            it.copy(
                usuarioError = usuarioError,
                correoError = correoError,
                claveError = claveError,
                confirmarError = confirmarError
            )
        }
        return listOf(usuarioError, correoError, claveError, confirmarError).all { it == null }
    }

    fun recuperar() {
        if (!validarFormulario()) return
        val s = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            repository.recuperarClave(s.usuario, s.correo, s.claveNueva).fold(
                onSuccess = { _uiState.update { it.copy(cargando = false, claveCambiada = true) } },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(cargando = false, errorGeneral = e.message ?: "No se pudo cambiar la clave")
                    }
                }
            )
        }
    }

    fun reiniciar() {
        _uiState.value = RecuperarClaveUiState()
    }
}
