package com.casosemestral.gestionventas.ui.admin

import com.casosemestral.gestionventas.data.local.UsuarioEntity

data class AdminUsuariosUiState(
    val usuarios: List<UsuarioEntity> = emptyList(),
    val usuarioSesion: String = "",
    val usuarioAEliminar: UsuarioEntity? = null,
    val mensaje: String? = null
)
