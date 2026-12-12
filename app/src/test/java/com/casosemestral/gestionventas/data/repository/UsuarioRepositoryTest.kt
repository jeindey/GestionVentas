package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.UsuarioDao
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.ui.login.RolUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas SOLO del repositorio de usuarios (Room mockeado)
class UsuarioRepositoryTest {

    private val dao: UsuarioDao = mockk(relaxed = true)
    private val repository = UsuarioRepository(dao)

    private val ana = UsuarioEntity(
        usuario = "ana",
        clave = UsuarioRepository.encriptar("clave123"),
        nombre = "Ana Pérez",
        correo = "ana@correo.cl",
        rol = RolUsuario.VENDEDOR.name
    )

    @Test
    fun `encriptar no debe guardar la clave en texto plano y debe ser repetible`() {
        val hash = UsuarioRepository.encriptar("clave123")
        assertNotEquals("clave123", hash)
        assertEquals(64, hash.length) // SHA-256 en hexadecimal
        assertEquals(hash, UsuarioRepository.encriptar("clave123"))
    }

    @Test
    fun `crearUsuariosIniciales debe insertar las cuentas solo si la tabla esta vacia`() = runTest {
        coEvery { dao.contar() } returns 0
        repository.crearUsuariosIniciales()
        coVerify(exactly = UsuarioRepository.usuariosIniciales().size) { dao.insertar(any()) }
    }

    @Test
    fun `crearUsuariosIniciales no debe insertar si ya hay usuarios`() = runTest {
        coEvery { dao.contar() } returns 3
        repository.crearUsuariosIniciales()
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `los usuarios iniciales deben cubrir los 4 roles`() {
        val roles = UsuarioRepository.usuariosIniciales().map { it.rol }.toSet()
        assertEquals(RolUsuario.entries.map { it.name }.toSet(), roles)
    }

    @Test
    fun `autenticar debe aceptar clave correcta y rechazar incorrecta`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        assertNotNull(repository.autenticar("  ANA ", "clave123"))
        assertNull(repository.autenticar("ana", "otra456"))
    }

    @Test
    fun `autenticar usuario inexistente debe retornar null`() = runTest {
        coEvery { dao.obtenerPorUsuario(any()) } returns null
        assertNull(repository.autenticar("nadie", "clave123"))
    }

    @Test
    fun `registrar debe crear la cuenta como VENDEDOR con clave encriptada`() = runTest {
        coEvery { dao.obtenerPorUsuario("luis") } returns null
        coEvery { dao.contarPorCorreo(any()) } returns 0

        val result = repository.registrar("Luis Soto", "Luis", "Luis@Correo.cl", "clave123")

        val nuevo = result.getOrNull()!!
        assertEquals("luis", nuevo.usuario)
        assertEquals("luis@correo.cl", nuevo.correo)
        assertEquals(RolUsuario.VENDEDOR.name, nuevo.rol)
        assertNotEquals("clave123", nuevo.clave)
        coVerify(exactly = 1) { dao.insertar(nuevo) }
    }

    @Test
    fun `registrar con usuario existente debe fallar con UsuarioYaExiste`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.registrar("Ana", "ana", "otra@correo.cl", "clave123")

        assertTrue(result.exceptionOrNull() is UsuarioException.UsuarioYaExiste)
    }

    @Test
    fun `registrar con correo existente debe fallar con CorreoYaRegistrado`() = runTest {
        coEvery { dao.obtenerPorUsuario(any()) } returns null
        coEvery { dao.contarPorCorreo("ana@correo.cl") } returns 1

        val result = repository.registrar("Otra", "otra", "ana@correo.cl", "clave123")

        assertTrue(result.exceptionOrNull() is UsuarioException.CorreoYaRegistrado)
    }

    @Test
    fun `recuperarClave con datos correctos debe guardar la nueva clave encriptada`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.recuperarClave("ana", "ANA@correo.cl", "nueva456")

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) {
            dao.actualizar(match { it.clave == UsuarioRepository.encriptar("nueva456") })
        }
    }

    @Test
    fun `recuperarClave con correo distinto debe fallar con DatosNoCoinciden`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.recuperarClave("ana", "falso@correo.cl", "nueva456")

        assertTrue(result.exceptionOrNull() is UsuarioException.DatosNoCoinciden)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `actualizarPerfil con clave actual correcta debe guardar los cambios`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.actualizarPerfil("ana", "Ana María", "ana@correo.cl", "clave123", null)

        assertEquals("Ana María", result.getOrNull()?.nombre)
        assertEquals(ana.clave, result.getOrNull()?.clave) // sin clave nueva se mantiene la anterior
    }

    @Test
    fun `actualizarPerfil con clave actual incorrecta debe fallar`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.actualizarPerfil("ana", "Ana", "ana@correo.cl", "mala999", null)

        assertTrue(result.exceptionOrNull() is UsuarioException.ClaveActualIncorrecta)
    }

    @Test
    fun `actualizarPerfil con clave nueva debe reemplazarla`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        val result = repository.actualizarPerfil("ana", "Ana", "ana@correo.cl", "clave123", "nueva789")

        assertEquals(UsuarioRepository.encriptar("nueva789"), result.getOrNull()?.clave)
    }

    @Test
    fun `actualizarPerfil con correo de otro usuario debe fallar`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana
        coEvery { dao.contarPorCorreo("luis@correo.cl") } returns 1

        val result = repository.actualizarPerfil("ana", "Ana", "luis@correo.cl", "clave123", null)

        assertTrue(result.exceptionOrNull() is UsuarioException.CorreoYaRegistrado)
    }

    @Test
    fun `cambiarRol y eliminarUsuario deben actualizar Room`() = runTest {
        coEvery { dao.obtenerPorUsuario("ana") } returns ana

        assertTrue(repository.cambiarRol("ana", RolUsuario.AUDITOR).isSuccess)
        coVerify(exactly = 1) { dao.actualizar(match { it.rol == RolUsuario.AUDITOR.name }) }

        assertTrue(repository.eliminarUsuario("ana").isSuccess)
        coVerify(exactly = 1) { dao.eliminar(ana) }
    }

    @Test
    fun `cambiarRol de usuario inexistente debe fallar con UsuarioNoEncontrado`() = runTest {
        coEvery { dao.obtenerPorUsuario(any()) } returns null

        assertTrue(repository.cambiarRol("x", RolUsuario.AUDITOR).exceptionOrNull() is UsuarioException.UsuarioNoEncontrado)
        assertTrue(repository.eliminarUsuario("x").isFailure)
    }

    @Test
    fun `obtenerUsuarios debe retornar el flujo de Room`() = runTest {
        coEvery { dao.obtenerTodos() } returns flowOf(listOf(ana))
        assertEquals(1, repository.obtenerUsuarios().first().size)
    }
}
