package com.casosemestral.gestionventas.ui.registro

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

class RegistroViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: UsuarioRepository = UsuarioRepository(
        AppDatabase.getDatabase(app).usuarioDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null, errorGeneral = null) }
    fun onUsuarioChange(v: String) = _uiState.update { it.copy(usuario = v, usuarioError = null, errorGeneral = null) }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, errorGeneral = null) }
    fun onClaveChange(v: String) = _uiState.update { it.copy(clave = v, claveError = null) }
    fun onConfirmarChange(v: String) = _uiState.update { it.copy(confirmarClave = v, confirmarError = null) }

    fun validarFormulario(): Boolean {
        val s = _uiState.value
        val nombreError = UsuarioValidador.validarNombre(s.nombre)
        val usuarioError = UsuarioValidador.validarUsuario(s.usuario)
        val correoError = UsuarioValidador.validarCorreo(s.correo)
        val claveError = UsuarioValidador.validarClave(s.clave)
        val confirmarError = UsuarioValidador.validarConfirmacion(s.clave, s.confirmarClave)

        _uiState.update {
            it.copy(
                nombreError = nombreError,
                usuarioError = usuarioError,
                correoError = correoError,
                claveError = claveError,
                confirmarError = confirmarError
            )
        }
        return listOf(nombreError, usuarioError, correoError, claveError, confirmarError).all { it == null }
    }

    fun registrar() {
        if (!validarFormulario()) return
        val s = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            repository.registrar(s.nombre, s.usuario, s.correo, s.clave).fold(
                onSuccess = { _uiState.update { it.copy(cargando = false, registrado = true) } },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(cargando = false, errorGeneral = e.message ?: "No se pudo crear la cuenta")
                    }
                }
            )
        }
    }

    fun reiniciar() {
        _uiState.value = RegistroUiState()
    }
}
