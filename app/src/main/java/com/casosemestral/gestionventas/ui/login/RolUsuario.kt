package com.casosemestral.gestionventas.ui.login

// Enum con los 4 roles del sistema y sus privilegios diferenciados
enum class RolUsuario(val etiqueta: String) {
    VENDEDOR("Vendedor"),                                   // Registra, edita y envía ventas a revisión
    SUPERVISOR("Supervisor / Encargado de digitación"),     // Revisa, valida, observa y rechaza ventas
    ADMINISTRADOR("Administrador"),                         // Valida ventas y administra usuarios y roles
    AUDITOR("Auditor (solo lectura)");                      // Consulta ventas sin poder modificarlas

    val puedeRegistrarVentas: Boolean
        get() = this == VENDEDOR

    val puedeValidarVentas: Boolean
        get() = this == SUPERVISOR || this == ADMINISTRADOR

    val puedeAdministrarUsuarios: Boolean
        get() = this == ADMINISTRADOR
}
