package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.local.VentaDao
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.remote.RetrofitClient
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import com.casosemestral.gestionventas.data.remote.dto.CambioEstadoDto
import com.casosemestral.gestionventas.data.remote.dto.toDto
import com.casosemestral.gestionventas.data.remote.dto.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VentaRepository(
    private val dao: VentaDao,
    private val api: VentaApiService = RetrofitClient.ventaApi
) {

    fun obtenerVentas(): Flow<List<VentaEntity>> = dao.obtenerVentas()

    suspend fun sincronizarConServidor(): Result<List<VentaEntity>> = withContext(Dispatchers.IO) {
        return@withContext try {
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
            Result.failure(e)
        }
    }

    suspend fun insertarVenta(venta: VentaEntity): Result<VentaEntity> = withContext(Dispatchers.IO) {
        val idGenerado = dao.insertarVenta(venta.copy(id = 0)).toInt()
        val ventaLocal = venta.copy(id = idGenerado)

        return@withContext try {
            val response = api.crearVenta(ventaLocal.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val ventaRemotaConIdLocal = body.toEntity().copy(id = ventaLocal.id)
                dao.actualizarVenta(ventaRemotaConIdLocal)
                Result.success(ventaRemotaConIdLocal)
            } else {
                Result.success(ventaLocal)
            }
        } catch (_: Exception) {
            Result.success(ventaLocal)
        }
    }

    suspend fun actualizarVenta(venta: VentaEntity): Result<VentaEntity> = withContext(Dispatchers.IO) {
        dao.actualizarVenta(venta)
        return@withContext try {
            val response = api.actualizarVenta(venta.id, venta.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val remotaConIdLocal = body.toEntity().copy(id = venta.id)
                dao.actualizarVenta(remotaConIdLocal)
                Result.success(remotaConIdLocal)
            } else {
                Result.success(venta)
            }
        } catch (_: Exception) {
            Result.success(venta)
        }
    }

    suspend fun eliminarVenta(venta: VentaEntity): Result<Boolean> = withContext(Dispatchers.IO) {
        dao.eliminarVenta(venta)
        return@withContext try {
            api.eliminarVenta(venta.id)
            Result.success(true)
        } catch (_: Exception) {
            Result.success(true)
        }
    }

    suspend fun cambiarEstado(
        id: Int,
        nuevoEstado: String,
        observaciones: String? = null
    ): Result<VentaEntity> = withContext(Dispatchers.IO) {
        val actual = dao.obtenerVentaPorId(id)
            ?: return@withContext Result.failure(Exception("Venta no encontrada"))

        val actualizada = actual.copy(
            estado = nuevoEstado,
            observaciones = observaciones ?: actual.observaciones
        )
        dao.actualizarVenta(actualizada)

        return@withContext try {
            val response = api.cambiarEstado(id, CambioEstadoDto(nuevoEstado, observaciones))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val remotaConIdLocal = body.toEntity().copy(id = actual.id)
                dao.actualizarVenta(remotaConIdLocal)
                Result.success(remotaConIdLocal)
            } else {
                Result.success(actualizada)
            }
        } catch (_: Exception) {
            Result.success(actualizada)
        }
    }

    suspend fun existeCodigo(codigo: String): Boolean = withContext(Dispatchers.IO) {
        dao.existeCodigo(codigo.trim()) > 0
    }

    suspend fun obtenerVentaPorId(id: Int): VentaEntity? = withContext(Dispatchers.IO) {
        dao.obtenerVentaPorId(id)
    }

    suspend fun obtenerVentaPorCodigo(codigo: String): VentaEntity? = withContext(Dispatchers.IO) {
        dao.obtenerVentaPorCodigo(codigo.trim())
    }
}