package com.casosemestral.gestionventas.ui.perfil

import com.casosemestral.gestionventas.ui.login.RolUsuario

data class PerfilUiState(
    val usuario: String = "",
    val rol: RolUsuario = RolUsuario.VENDEDOR,
    val nombre: String = "",
    val correo: String = "",
    val claveActual: String = "",
    val claveNueva: String = "",
    val confirmarClave: String = "",
    val nombreError: String? = null,
    val correoError: String? = null,
    val claveActualError: String? = null,
    val claveNuevaError: String? = null,
    val confirmarError: String? = null,
    val errorGeneral: String? = null,
    val mensajeExito: String? = null,
    val guardando: Boolean = false
)
