package com.casosemestral.gestionventas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.casosemestral.gestionventas.ui.login.RolUsuario

// Tabla local de usuarios (Room). La clave se guarda encriptada con SHA-256, nunca en texto plano.
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey
    val usuario: String,
    val clave: String,
    val nombre: String,
    val correo: String,
    val rol: String
)

// Convierte el texto guardado en Room al enum RolUsuario
fun UsuarioEntity.rolUsuario(): RolUsuario =
    RolUsuario.entries.firstOrNull { it.name == rol } ?: RolUsuario.VENDEDOR
