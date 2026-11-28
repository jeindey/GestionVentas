package com.casosemestral.gestionventas.ui.venta

import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.ui.login.RolUsuario

data class VentaUiState(

    // Formulario de ventas
    val tipoServicio: String = "",
    val fechaOperacion: String = "",
    val cliente: String = "",
    val monto: String = "",
    val codigoAutorizacion: String = "",
    val observaciones: String = "",
    val respaldoUri: String? = null,
    val estado: String = ESTADO_BORRADOR,

    // Errores por campo
    val tipoServicioError: String? = null,
    val fechaError: String? = null,
    val clienteError: String? = null,
    val montoError: String? = null,
    val codigoError: String? = null,
    val errorGeneral: String? = null,

    // Datos de la lista, roles y filtros
    val ventas: List<VentaEntity> = emptyList(),
    val busqueda: String = "",
    val filtroEstado: String = "TODOS",
    val rolActual: RolUsuario = RolUsuario.VENDEDOR,
    val ventaSeleccionadaId: Int? = null,

    // Diálogo de observaciones (Supervisor)
    val ventaAObservar: VentaEntity? = null,
    val textoObservacionDialog: String = "",

    val guardando: Boolean = false,
    val sincronizando: Boolean = false,
    val mensajeSync: String? = null,
    val ventaAEliminar: VentaEntity? = null,
    val guardadoExitosamente: Boolean = false
) {
    // Filtrado por búsqueda de texto y por estado en la UI
    val ventasFiltradas: List<VentaEntity>
        get() = ventas.filter { venta ->
            val coincideBusqueda = busqueda.isBlank() ||
                    venta.codigoAutorizacion.contains(busqueda.trim(), ignoreCase = true) ||
                    venta.cliente.contains(busqueda.trim(), ignoreCase = true) ||
                    venta.tipoServicio.contains(busqueda.trim(), ignoreCase = true)

            val coincideEstado = if (filtroEstado == "TODOS") true else venta.estado == filtroEstado

            coincideBusqueda && coincideEstado
        }
}