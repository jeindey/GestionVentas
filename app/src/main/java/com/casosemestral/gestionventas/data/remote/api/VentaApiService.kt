package com.casosemestral.gestionventas.data.remote.api

import com.casosemestral.gestionventas.data.remote.dto.CambioEstadoDto
import com.casosemestral.gestionventas.data.remote.dto.VentaApiDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Interfaz Retrofit para el CRUD completo y trazabilidad de ventas en el microservicio Spring Boot
interface VentaApiService {

    @GET("api/ventas")
    suspend fun obtenerVentas(): Response<List<VentaApiDto>>

    @GET("api/ventas/{id}")
    suspend fun obtenerVentaPorId(@Path("id") id: Int): Response<VentaApiDto>

    @POST("api/ventas")
    suspend fun crearVenta(@Body venta: VentaApiDto): Response<VentaApiDto>

    @PUT("api/ventas/{id}")
    suspend fun actualizarVenta(
        @Path("id") id: Int,
        @Body venta: VentaApiDto
    ): Response<VentaApiDto>

    @DELETE("api/ventas/{id}")
    suspend fun eliminarVenta(@Path("id") id: Int): Response<Unit>

    @PATCH("api/ventas/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Int,
        @Body request: CambioEstadoDto
    ): Response<VentaApiDto>
}