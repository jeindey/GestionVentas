package com.casosemestral.gestionventas.ui.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas SOLO de los privilegios de cada uno de los 4 roles
class RolUsuarioTest {

    @Test
    fun `el sistema debe tener 4 roles`() {
        assertEquals(4, RolUsuario.entries.size)
    }

    @Test
    fun `solo el vendedor puede registrar ventas`() {
        assertTrue(RolUsuario.VENDEDOR.puedeRegistrarVentas)
        assertFalse(RolUsuario.SUPERVISOR.puedeRegistrarVentas)
        assertFalse(RolUsuario.ADMINISTRADOR.puedeRegistrarVentas)
        assertFalse(RolUsuario.AUDITOR.puedeRegistrarVentas)
    }

    @Test
    fun `supervisor y administrador pueden validar ventas`() {
        assertTrue(RolUsuario.SUPERVISOR.puedeValidarVentas)
        assertTrue(RolUsuario.ADMINISTRADOR.puedeValidarVentas)
        assertFalse(RolUsuario.VENDEDOR.puedeValidarVentas)
        assertFalse(RolUsuario.AUDITOR.puedeValidarVentas)
    }

    @Test
    fun `solo el administrador puede administrar usuarios`() {
        assertTrue(RolUsuario.ADMINISTRADOR.puedeAdministrarUsuarios)
        RolUsuario.entries.filter { it != RolUsuario.ADMINISTRADOR }.forEach {
            assertFalse(it.puedeAdministrarUsuarios)
        }
    }

    @Test
    fun `el auditor no tiene ningun privilegio de modificacion`() {
        val auditor = RolUsuario.AUDITOR
        assertFalse(auditor.puedeRegistrarVentas || auditor.puedeValidarVentas || auditor.puedeAdministrarUsuarios)
    }
}
