package com.casosemestral.gestionventas.data.remote.dto

import com.google.gson.annotations.SerializedName

// DTO para representar el valor individual de un indicador (UF, Dólar, Euro, etc.)
data class IndicadorValorDto(
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("unidad_medida") val unidadMedida: String = "",
    @SerializedName("fecha") val fecha: String = "",
    @SerializedName("valor") val valor: Double = 0.0
)

// DTO para mapear la respuesta JSON principal de https://mindicador.cl/api
data class MindicadorResponseDto(
    @SerializedName("version") val version: String? = null,
    @SerializedName("autor") val autor: String? = null,
    @SerializedName("fecha") val fecha: String? = null,
    @SerializedName("uf") val uf: IndicadorValorDto? = null,
    @SerializedName("dolar") val dolar: IndicadorValorDto? = null,
    @SerializedName("euro") val euro: IndicadorValorDto? = null
)