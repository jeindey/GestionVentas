package com.casosemestral.gestionventas.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.local.AppDatabase
import com.casosemestral.gestionventas.data.local.rolUsuario
import com.casosemestral.gestionventas.data.repository.UsuarioRepository
import com.casosemestral.gestionventas.utils.UsuarioValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: UsuarioRepository = UsuarioRepository(
        AppDatabase.getDatabase(app).usuarioDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    fun cargarPerfil(usuario: String) {
        viewModelScope.launch {
            val cuenta = repository.obtenerUsuario(usuario)
            if (cuenta == null) {
                _uiState.update { it.copy(errorGeneral = "No se encontró el usuario de la sesión") }
                return@launch
            }
            _uiState.update {
                it.copy(
                    usuario = cuenta.usuario,
                    rol = cuenta.rolUsuario(),
                    nombre = cuenta.nombre,
                    correo = cuenta.correo
                )
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null, mensajeExito = null) }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, mensajeExito = null) }
    fun onClaveActualChange(v: String) = _uiState.update { it.copy(claveActual = v, claveActualError = null, errorGeneral = null) }
    fun onClaveNuevaChange(v: String) = _uiState.update { it.copy(claveNueva = v, claveNuevaError = null) }
    fun onConfirmarChange(v: String) = _uiState.update { it.copy(confirmarClave = v, confirmarError = null) }

    fun validarFormulario(): Boolean {
        val s = _uiState.value
        val nombreError = UsuarioValidador.validarNombre(s.nombre)
        val correoError = UsuarioValidador.validarCorreo(s.correo)
        val claveActualError = if (s.claveActual.isBlank()) "Ingrese su clave actual para confirmar" else null

        // La clave nueva es opcional: solo se valida si el usuario escribió algo
        val cambiaClave = s.claveNueva.isNotBlank() || s.confirmarClave.isNotBlank()
        val claveNuevaError = if (cambiaClave) UsuarioValidador.validarClave(s.claveNueva) else null
        val confirmarError = if (cambiaClave) UsuarioValidador.validarConfirmacion(s.claveNueva, s.confirmarClave) else null

        _uiState.update {
            it.copy(
                nombreError = nombreError,
                correoError = correoError,
                claveActualError = claveActualError,
                claveNuevaError = claveNuevaError,
                confirmarError = confirmarError
            )
        }
        return listOf(nombreError, correoError, claveActualError, claveNuevaError, confirmarError).all { it == null }
    }

    // onGuardado entrega el nombre nuevo para actualizar la sesión (menú)
    fun guardar(onGuardado: (String) -> Unit = {}) {
        if (!validarFormulario()) return
        val s = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGeneral = null, mensajeExito = null) }
            repository.actualizarPerfil(
                usuario = s.usuario,
                nombre = s.nombre,
                correo = s.correo,
                claveActual = s.claveActual,
                claveNueva = s.claveNueva.ifBlank { null }
            ).fold(
                onSuccess = { cuenta ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            nombre = cuenta.nombre,
                            correo = cuenta.correo,
                            claveActual = "",
                            claveNueva = "",
                            confirmarClave = "",
                            mensajeExito = "Perfil actualizado correctamente"
                        )
                    }
                    onGuardado(cuenta.nombre)
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(guardando = false, errorGeneral = e.message ?: "No se pudo actualizar el perfil")
                    }
                }
            )
        }
    }
}
