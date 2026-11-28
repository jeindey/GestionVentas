package com.casosemestral.gestionventas.data.repository

import com.casosemestral.gestionventas.data.remote.RetrofitClient
import com.casosemestral.gestionventas.data.remote.api.MindicadorApiService
import com.casosemestral.gestionventas.data.remote.dto.MindicadorResponseDto

// Repositorio encargado de obtener los datos de red y retornar un Result explícito
class IndicadoresRepository(
    private val api: MindicadorApiService = RetrofitClient.mindicadorApi
) {

    suspend fun obtenerIndicadores(): Result<MindicadorResponseDto> {
        return try {
            val response = api.getIndicadores()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception("Error HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}