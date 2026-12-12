package com.casosemestral.gestionventas.ui.registro

data class RegistroUiState(
    val nombre: String = "",
    val usuario: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val nombreError: String? = null,
    val usuarioError: String? = null,
    val correoError: String? = null,
    val claveError: String? = null,
    val confirmarError: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val registrado: Boolean = false
)
