package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity

const val ESTADO_BORRADOR = "Borrador"
const val ESTADO_PENDIENTE = "Pendiente de revisión"
const val ESTADO_VALIDADA = "Validada"
const val ESTADO_OBSERVADA = "Observada"
const val ESTADO_RECHAZADA = "Rechazada"

// Regla del negocio: una venta solo se puede modificar si NO está Validada ni Rechazada
fun VentaEntity.esEditable(): Boolean = estado != ESTADO_VALIDADA && estado != ESTADO_RECHAZADA