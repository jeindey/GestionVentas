package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.UsuarioDao
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.ui.login.RolUsuario
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

// Repositorio de usuarios: login, registro, recuperación de clave, perfil y administración.
// Fuente de datos: Room (tabla "usuarios").
class UsuarioRepository(
    private val dao: UsuarioDao
) {

    fun obtenerUsuarios(): Flow<List<UsuarioEntity>> = dao.obtenerTodos()

    suspend fun obtenerUsuario(usuario: String): UsuarioEntity? =
        dao.obtenerPorUsuario(normalizar(usuario))

    // Crea las cuentas ficticias solo la primera vez (tabla vacía)
    suspend fun crearUsuariosIniciales() {
        if (dao.contar() == 0) {
            usuariosIniciales().forEach { dao.insertar(it) }
        }
    }

    suspend fun autenticar(usuario: String, clave: String): UsuarioEntity? {
        val cuenta = dao.obtenerPorUsuario(normalizar(usuario)) ?: return null
        return if (cuenta.clave == encriptar(clave)) cuenta else null
    }

    // Toda cuenta nueva parte como VENDEDOR; solo el Administrador puede cambiar el rol
    suspend fun registrar(
        nombre: String,
        usuario: String,
        correo: String,
        clave: String
    ): Result<UsuarioEntity> {
        return try {
            val id = normalizar(usuario)
            if (dao.obtenerPorUsuario(id) != null) throw UsuarioException.UsuarioYaExiste()
            if (dao.contarPorCorreo(correo.trim()) > 0) throw UsuarioException.CorreoYaRegistrado()

            val nuevo = UsuarioEntity(
                usuario = id,
                clave = encriptar(clave),
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                rol = RolUsuario.VENDEDOR.name
            )
            dao.insertar(nuevo)
            Result.success(nuevo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Recuperación: si el usuario y el correo registrado coinciden, se define una clave nueva
    suspend fun recuperarClave(usuario: String, correo: String, claveNueva: String): Result<Unit> {
        return try {
            val cuenta = dao.obtenerPorUsuario(normalizar(usuario))
            if (cuenta == null || !cuenta.correo.equals(correo.trim(), ignoreCase = true)) {
                throw UsuarioException.DatosNoCoinciden()
            }
            dao.actualizar(cuenta.copy(clave = encriptar(claveNueva)))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Modificación de perfil: exige la clave actual; la clave nueva es opcional
    suspend fun actualizarPerfil(
        usuario: String,
        nombre: String,
        correo: String,
        claveActual: String,
        claveNueva: String?
    ): Result<UsuarioEntity> {
        return try {
            val cuenta = dao.obtenerPorUsuario(normalizar(usuario))
                ?: throw UsuarioException.UsuarioNoEncontrado()
            if (cuenta.clave != encriptar(claveActual)) throw UsuarioException.ClaveActualIncorrecta()

            val correoNuevo = correo.trim().lowercase()
            if (correoNuevo != cuenta.correo && dao.contarPorCorreo(correoNuevo) > 0) {
                throw UsuarioException.CorreoYaRegistrado()
            }

            val actualizado = cuenta.copy(
                nombre = nombre.trim(),
                correo = correoNuevo,
                clave = if (claveNueva.isNullOrBlank()) cuenta.clave else encriptar(claveNueva)
            )
            dao.actualizar(actualizado)
            Result.success(actualizado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cambiarRol(usuario: String, rol: RolUsuario): Result<Unit> {
        return try {
            val cuenta = dao.obtenerPorUsuario(normalizar(usuario))
                ?: throw UsuarioException.UsuarioNoEncontrado()
            dao.actualizar(cuenta.copy(rol = rol.name))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarUsuario(usuario: String): Result<Unit> {
        return try {
            val cuenta = dao.obtenerPorUsuario(normalizar(usuario))
                ?: throw UsuarioException.UsuarioNoEncontrado()
            dao.eliminar(cuenta)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {

        fun normalizar(usuario: String): String = usuario.trim().lowercase()

        // Hash SHA-256 en hexadecimal: la clave real nunca queda guardada en el dispositivo
        fun encriptar(texto: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(texto.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }

        // Cuentas FICTICIAS de prueba (una o más por rol)
        fun usuariosIniciales(): List<UsuarioEntity> = listOf(
            UsuarioEntity("vendedor1", encriptar("ven123"), "Vendedor Uno", "vendedor1@gestionventas.cl", RolUsuario.VENDEDOR.name),
            UsuarioEntity("vendedor2", encriptar("ven456"), "Vendedora Dos", "vendedor2@gestionventas.cl", RolUsuario.VENDEDOR.name),
            UsuarioEntity("supervisor", encriptar("super123"), "Supervisor de Ventas", "supervisor@gestionventas.cl", RolUsuario.SUPERVISOR.name),
            UsuarioEntity("validador", encriptar("val123"), "Validador Comercial", "validador@gestionventas.cl", RolUsuario.SUPERVISOR.name),
            UsuarioEntity("admin", encriptar("admin123"), "Administrador General", "admin@gestionventas.cl", RolUsuario.ADMINISTRADOR.name),
            UsuarioEntity("auditor", encriptar("audi123"), "Auditor Interno", "auditor@gestionventas.cl", RolUsuario.AUDITOR.name)
        )
    }
}
