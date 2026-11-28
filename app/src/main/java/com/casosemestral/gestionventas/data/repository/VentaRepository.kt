package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.RetrofitClient
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.data.remote.dto.CambioEstadoDto
import com.casosemestral.gestionventas.data.remote.dto.toDto
import com.casosemestral.gestionventas.data.remote.dto.toEntity
import kotlinx.coroutines.flow.Flow

class VentaRepository(
    private val dao: VentaDao,
    private val api: VentaApiService = RetrofitClient.ventaApi
) {

    // Fuente de verdad local (Room) para alimentar la UI en tiempo real
    fun obtenerVentas(): Flow<List<VentaEntity>> = dao.obtenerVentas()

    // Sincroniza obteniendo las ventas del microservicio Spring Boot e insertándolas/actualizándolas en Room
    suspend fun sincronizarConServidor(): Result<List<VentaEntity>> {
        return try {
            val response = api.obtenerVentas()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val entidades = body.map { it.toEntity() }
                dao.insertarVentas(entidades)
                Result.success(entidades)
            } else {
                Result.failure(Exception("Error al sincronizar desde servidor: HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            // Si el servidor Spring Boot está inactivo o sin red, se mantiene el estado local de Room sin crash
            Result.failure(e)
        }
    }

    suspend fun insertarVenta(venta: VentaEntity): Result<VentaEntity> {
        // 1. Guardar primero en Room localmente
        val idGenerado = dao.insertarVenta(venta).toInt()
        val ventaLocal = if (venta.id == 0) venta.copy(id = idGenerado) else venta

        // 2. Intentar enviar a Spring Boot microservicio
        return try {
            val response = api.crearVenta(ventaLocal.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val ventaRemota = body.toEntity()
                dao.actualizarVenta(ventaRemota)
                Result.success(ventaRemota)
            } else {
                Result.success(ventaLocal) // Se conserva respaldo local
            }
        } catch (e: Exception) {
            Result.success(ventaLocal) // Se conserva respaldo local sin lanzar excepción
        }
    }

    suspend fun actualizarVenta(venta: VentaEntity): Result<VentaEntity> {
        dao.actualizarVenta(venta)
        return try {
            val response = api.actualizarVenta(venta.id, venta.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val remota = body.toEntity()
                dao.actualizarVenta(remota)
                Result.success(remota)
            } else {
                Result.success(venta)
            }
        } catch (e: Exception) {
            Result.success(venta)
        }
    }

    suspend fun eliminarVenta(venta: VentaEntity): Result<Boolean> {
        dao.eliminarVenta(venta)
        return try {
            api.eliminarVenta(venta.id)
            Result.success(true)
        } catch (e: Exception) {
            Result.success(true) // Eliminación local confirmada
        }
    }

    // Cambiar estado / Validar / Observar venta (trazabilidad y revisión)
    suspend fun cambiarEstado(
        id: Int,
        nuevoEstado: String,
        observaciones: String? = null
    ): Result<VentaEntity> {
        val actual = dao.obtenerVentaPorId(id) ?: return Result.failure(Exception("Venta no encontrada"))
        val actualizada = actual.copy(
            estado = nuevoEstado,
            observaciones = observaciones ?: actual.observaciones
        )
        dao.actualizarVenta(actualizada)

        return try {
            val response = api.cambiarEstado(id, CambioEstadoDto(nuevoEstado, observaciones))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val remota = body.toEntity()
                dao.actualizarVenta(remota)
                Result.success(remota)
            } else {
                Result.success(actualizada)
            }
        } catch (e: Exception) {
            Result.success(actualizada)
        }
    }

    suspend fun existeCodigo(codigo: String): Boolean {
        return dao.existeCodigo(codigo) > 0
    }

    suspend fun obtenerVentaPorId(id: Int): VentaEntity? {
        return dao.obtenerVentaPorId(id)
    }

    suspend fun obtenerVentaPorCodigo(codigo: String): VentaEntity? {
        return dao.obtenerVentaPorCodigo(codigo)
    }
}