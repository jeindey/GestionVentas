package com.casosemestral.gestionventas.utils

// Reglas de validación de los formularios de usuario (registro, recuperación y perfil).
// Están fuera de la UI para poder reutilizarlas y probarlas con pruebas unitarias.
object UsuarioValidador {

    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val regexUsuario = Regex("^[A-Za-z0-9_]{4,20}$")

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Nombre obligatorio"
        nombre.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    fun validarUsuario(usuario: String): String? = when {
        usuario.isBlank() -> "Usuario obligatorio"
        !regexUsuario.matches(usuario.trim()) -> "Use 4 a 20 letras, números o _"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Correo obligatorio"
        !regexCorreo.matches(correo.trim()) -> "Correo inválido (ej: nombre@dominio.cl)"
        else -> null
    }

    fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "Clave obligatoria"
        clave.length < 6 -> "Mínimo 6 caracteres"
        !clave.any { it.isLetter() } || !clave.any { it.isDigit() } -> "Debe tener letras y números"
        else -> null
    }

    fun validarConfirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Confirme la clave"
        clave != confirmacion -> "Las claves no coinciden"
        else -> null
    }
}
