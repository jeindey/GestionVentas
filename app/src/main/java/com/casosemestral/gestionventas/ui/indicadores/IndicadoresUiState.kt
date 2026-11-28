package com.casosemestral.gestionventas.ui.indicadores

// Estado de UI para la visualización de los indicadores económicos en tiempo real
data class IndicadoresUiState(
    val cargando: Boolean = false,
    val ufValor: String? = null,
    val dolarValor: String? = null,
    val euroValor: String? = null,
    val fechaActualizacion: String? = null,
    val error: String? = null
)