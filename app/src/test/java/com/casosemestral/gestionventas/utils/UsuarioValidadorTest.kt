package com.casosemestral.gestionventas.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas SOLO de las reglas de validación de los formularios de usuario
class UsuarioValidadorTest {

    @Test
    fun `nombre vacio o muy corto debe ser invalido`() {
        assertEquals("Nombre obligatorio", UsuarioValidador.validarNombre(""))
        assertEquals("Mínimo 3 caracteres", UsuarioValidador.validarNombre("Al"))
        assertNull(UsuarioValidador.validarNombre("Ana Pérez"))
    }

    @Test
    fun `usuario debe tener 4 a 20 caracteres validos`() {
        assertEquals("Usuario obligatorio", UsuarioValidador.validarUsuario(" "))
        assertEquals("Use 4 a 20 letras, números o _", UsuarioValidador.validarUsuario("ab"))
        assertEquals("Use 4 a 20 letras, números o _", UsuarioValidador.validarUsuario("ana perez"))
        assertNull(UsuarioValidador.validarUsuario("ana_perez1"))
    }

    @Test
    fun `correo debe tener formato valido`() {
        assertEquals("Correo obligatorio", UsuarioValidador.validarCorreo(""))
        assertEquals("Correo inválido (ej: nombre@dominio.cl)", UsuarioValidador.validarCorreo("ana@correo"))
        assertNull(UsuarioValidador.validarCorreo("ana@correo.cl"))
    }

    @Test
    fun `clave debe tener minimo 6 caracteres con letras y numeros`() {
        assertEquals("Clave obligatoria", UsuarioValidador.validarClave(""))
        assertEquals("Mínimo 6 caracteres", UsuarioValidador.validarClave("a1"))
        assertEquals("Debe tener letras y números", UsuarioValidador.validarClave("abcdefg"))
        assertEquals("Debe tener letras y números", UsuarioValidador.validarClave("1234567"))
        assertNull(UsuarioValidador.validarClave("clave123"))
    }

    @Test
    fun `confirmacion debe coincidir con la clave`() {
        assertEquals("Confirme la clave", UsuarioValidador.validarConfirmacion("clave123", ""))
        assertEquals("Las claves no coinciden", UsuarioValidador.validarConfirmacion("clave123", "clave124"))
        assertNull(UsuarioValidador.validarConfirmacion("clave123", "clave123"))
    }
}
