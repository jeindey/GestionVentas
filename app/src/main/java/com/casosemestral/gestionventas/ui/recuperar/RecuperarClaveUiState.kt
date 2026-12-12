package com.casosemestral.gestionventas.ui.recuperar

data class RecuperarClaveUiState(
    val usuario: String = "",
    val correo: String = "",
    val claveNueva: String = "",
    val confirmarClave: String = "",
    val usuarioError: String? = null,
    val correoError: String? = null,
    val claveError: String? = null,
    val confirmarError: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val claveCambiada: Boolean = false
)
