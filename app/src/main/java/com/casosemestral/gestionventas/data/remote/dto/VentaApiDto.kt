package com.casosemestral.gestionventas.data.remote.dto

import com.casosemestral.gestionventas.data.local.VentaEntity
import com.google.gson.annotations.SerializedName

// DTO para serialización/deserialización REST contra el microservicio Spring Boot
data class VentaApiDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("tipoServicio") val tipoServicio: String,
    @SerializedName("fechaOperacion") val fechaOperacion: String,
    @SerializedName("cliente") val cliente: String,
    @SerializedName("monto") val monto: Double,
    @SerializedName("codigoAutorizacion") val codigoAutorizacion: String,
    @SerializedName("observaciones") val observaciones: String? = null,
    @SerializedName("respaldoUri") val respaldoUri: String? = null,
    @SerializedName("estado") val estado: String
)

// DTO para la actualización de estado y validación/observaciones en Spring Boot
data class CambioEstadoDto(
    @SerializedName("nuevoEstado") val nuevoEstado: String,
    @SerializedName("observaciones") val observaciones: String? = null
)

// Funciones de mapeo bidireccionales entre Room (VentaEntity) y Spring Boot API (VentaApiDto)
fun VentaEntity.toDto(): VentaApiDto = VentaApiDto(
    id = if (id == 0) null else id,
    tipoServicio = tipoServicio,
    fechaOperacion = fechaOperacion,
    cliente = cliente,
    monto = monto,
    codigoAutorizacion = codigoAutorizacion,
    observaciones = observaciones,
    respaldoUri = respaldoUri,
    estado = estado
)

fun VentaApiDto.toEntity(): VentaEntity = VentaEntity(
    id = id ?: 0,
    tipoServicio = tipoServicio,
    fechaOperacion = fechaOperacion,
    cliente = cliente,
    monto = monto,
    codigoAutorizacion = codigoAutorizacion,
    observaciones = observaciones ?: "",
    respaldoUri = respaldoUri,
    estado = estado
)