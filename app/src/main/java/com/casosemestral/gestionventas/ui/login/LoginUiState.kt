package com.casosemestral.gestionventas.ui.login

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val usuarioError: String? = null,
    val claveError: String? = null,
    val errorGeneral: String? = null,
    val nombreUsuario: String = "",
    val rol: RolUsuario = RolUsuario.VENDEDOR,
    val autenticado: Boolean = false,
    val usuarioId: String = "" // usuario de la sesión activa (para perfil y administración)
)
