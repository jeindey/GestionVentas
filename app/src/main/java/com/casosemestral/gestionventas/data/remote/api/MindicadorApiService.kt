package com.casosemestral.gestionventas.data.remote.api

import com.casosemestral.gestionventas.data.remote.dto.MindicadorResponseDto
import retrofit2.Response
import retrofit2.http.GET

// Interfaz Retrofit para el consumo de indicadores económicos públicos (mindicador.cl)
interface MindicadorApiService {

    @GET("api")
    suspend fun getIndicadores(): Response<MindicadorResponseDto>
}