package com.casosemestral.gestionventas.data.repository

// Jerarquía de excepciones del módulo de usuarios.
// Herencia: todas extienden de UsuarioException (y esta de Exception).
// Polimorfismo: cada subclase entrega su propio mensaje, que la interfaz muestra al usuario.
sealed class UsuarioException(mensaje: String) : Exception(mensaje) {
    class UsuarioYaExiste : UsuarioException("El nombre de usuario ya está registrado")
    class CorreoYaRegistrado : UsuarioException("El correo ya está registrado")
    class DatosNoCoinciden : UsuarioException("El usuario y el correo no coinciden")
    class ClaveActualIncorrecta : UsuarioException("La clave actual es incorrecta")
    class UsuarioNoEncontrado : UsuarioException("Usuario no encontrado")
}
