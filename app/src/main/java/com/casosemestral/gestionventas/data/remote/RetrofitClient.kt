package com.casosemestral.gestionventas.data.remote

import com.casosemestral.gestionventas.data.remote.api.MindicadorApiService
import com.casosemestral.gestionventas.data.remote.api.VentaApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Singleton para proveer las instancias de Retrofit y OkHttpClient con soporte de Logs
object RetrofitClient {

    private const val BASE_URL_INDICADORES = "https://www.mindicador.cl"
    // 10.0.2.2 es la IP del host vista desde el emulador Android para conectar con Spring Boot en localhost:8080
    private const val BASE_URL_SPRINGBOOT = "http://10.0.2.2:8080/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Cliente para la API pública de indicadores
    val mindicadorApi: MindicadorApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_INDICADORES)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MindicadorApiService::class.java)
    }

    // Cliente para el Microservicio Spring Boot de Ventas
    val ventaApi: VentaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_SPRINGBOOT)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VentaApiService::class.java)
    }
}