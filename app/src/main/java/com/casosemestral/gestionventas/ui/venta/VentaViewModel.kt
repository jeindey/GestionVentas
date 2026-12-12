package com.casosemestral.gestionventas.ui.venta

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.local.AppDatabase
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.repository.VentaRepository
import com.casosemestral.gestionventas.ui.login.RolUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

// ViewModel -> Repository -> DAO/Retrofit -> Room / Spring Boot
class VentaViewModel @JvmOverloads constructor(
    app: Application,
    private val repository: VentaRepository = VentaRepository(
        AppDatabase.getDatabase(app).ventaDao()
    )
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(VentaUiState())
    val uiState: StateFlow<VentaUiState> = _uiState.asStateFlow()

    private val formatoFecha = DateTimeFormatter
        .ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    private fun fechaValida(texto: String): Boolean {
        return try {
            LocalDate.parse(texto, formatoFecha)
            true
        } catch (e: DateTimeParseException) {
            false
        }
    }

    init {
        cargarVentas()
    }

    // ---------- Roles y Filtros ----------

    fun actualizarRolActual(rol: RolUsuario) {
        _uiState.update { it.copy(rolActual = rol) }
    }

    fun actualizarFiltroEstado(filtro: String) {
        _uiState.update { it.copy(filtroEstado = filtro) }
    }

    // ---------- Eventos del formulario ----------

    fun actualizarTipoServicio(valor: String) {
        _uiState.update { it.copy(tipoServicio = valor, tipoServicioError = null) }
    }

    fun actualizarFecha(valor: String) {
        _uiState.update { it.copy(fechaOperacion = valor, fechaError = null) }
    }

    fun actualizarCliente(valor: String) {
        _uiState.update { it.copy(cliente = valor, clienteError = null) }
    }

    fun actualizarMonto(valor: String) {
        _uiState.update { it.copy(monto = valor, montoError = null) }
    }

    fun actualizarCodigo(valor: String) {
        _uiState.update { it.copy(codigoAutorizacion = valor, codigoError = null) }
    }

    fun actualizarObservaciones(valor: String) {
        _uiState.update { it.copy(observaciones = valor) }
    }

    fun actualizarBusqueda(valor: String) {
        _uiState.update { it.copy(busqueda = valor) }
    }

    fun onQrDetectado(contenido: String) {
        val codigo = contenido.trim()
        _uiState.update {
            it.copy(
                codigoAutorizacion = codigo,
                codigoError = null,
                respaldoUri = "QR: $codigo"
            )
        }
    }

    // ---------- Recurso nativo 2: Galería (foto del comprobante) ----------

    fun onComprobanteSeleccionado(uri: String) {
        _uiState.update { it.copy(respaldoUri = uri) }
    }

    // ---------- Validaciones ----------

    fun validarFormulario(): Boolean {
        val actual = _uiState.value
        val monto = actual.monto.trim().replace(',', '.').toDoubleOrNull()

        val tipoError =
            if (actual.tipoServicio.isBlank()) "Debe indicar el tipo de convenio o servicio" else null

        val fechaError = when {
            actual.fechaOperacion.isBlank() -> "Fecha obligatoria"
            !fechaValida(actual.fechaOperacion.trim()) -> "Formato inválido (use dd/MM/aaaa)"
            else -> null
        }

        val clienteError =
            if (actual.cliente.isBlank()) "Cliente obligatorio" else null

        val montoError = when {
            actual.monto.isBlank() -> "Monto obligatorio"
            monto == null || monto.isNaN() || monto.isInfinite() -> "El monto debe ser numérico"
            monto <= 0 -> "El monto debe ser mayor que 0"
            else -> null
        }

        val codigoError =
            if (actual.codigoAutorizacion.isBlank()) "Código obligatorio" else null

        _uiState.update {
            it.copy(
                tipoServicioError = tipoError,
                fechaError = fechaError,
                clienteError = clienteError,
                montoError = montoError,
                codigoError = codigoError
            )
        }

        return listOf(tipoError, fechaError, clienteError, montoError, codigoError)
            .all { it == null }
    }

    // ---------- Lista y Sincronización ----------

    private fun cargarVentas() {
        viewModelScope.launch {
            repository.obtenerVentas().collect { lista ->
                _uiState.update { it.copy(ventas = lista) }
            }
        }
    }

    fun sincronizarConServidor() {
        viewModelScope.launch {
            _uiState.update { it.copy(sincronizando = true, mensajeSync = null) }
            repository.sincronizarConServidor().fold(
                onSuccess = { lista ->
                    _uiState.update {
                        it.copy(
                            sincronizando = false,
                            mensajeSync = "Sincronizado con servidor (${lista.size} ventas)"
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            sincronizando = false,
                            mensajeSync = "Modo Offline: datos respaldados localmente en Room"
                        )
                    }
                }
            )
        }
    }

    fun limpiarMensajeSync() {
        _uiState.update { it.copy(mensajeSync = null) }
    }

    fun iniciarNuevaVenta() {
        _uiState.update {
            VentaUiState(
                ventas = it.ventas,
                busqueda = it.busqueda,
                filtroEstado = it.filtroEstado,
                rolActual = it.rolActual
            )
        }
    }

    fun cargarVentaParaEditar(id: Int) {
        iniciarNuevaVenta()
        viewModelScope.launch {
            val venta = repository.obtenerVentaPorId(id) ?: return@launch

            if (!venta.esEditable()) {
                _uiState.update {
                    it.copy(errorGeneral = "Una venta validada o rechazada no se puede modificar")
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    ventaSeleccionadaId = venta.id,
                    tipoServicio = venta.tipoServicio,
                    fechaOperacion = venta.fechaOperacion,
                    cliente = venta.cliente,
                    monto = venta.monto.toString(),
                    codigoAutorizacion = venta.codigoAutorizacion,
                    observaciones = venta.observaciones,
                    respaldoUri = venta.respaldoUri,
                    estado = venta.estado
                )
            }
        }
    }

    // ---------- Guardado ----------

    fun guardarVenta() {
        guardar(_uiState.value.estado)
    }

    fun enviarRevision() {
        guardar(ESTADO_PENDIENTE)
    }

    private fun guardar(estadoFinal: String) {
        if (!validarFormulario()) return

        val actual = _uiState.value
        val idEditando = actual.ventaSeleccionadaId
        val codigoNormalizado = actual.codigoAutorizacion.trim().uppercase()

        val venta = VentaEntity(
            id = idEditando ?: 0,
            tipoServicio = actual.tipoServicio.trim(),
            fechaOperacion = actual.fechaOperacion.trim(),
            cliente = actual.cliente.trim(),
            monto = actual.monto.trim().replace(',', '.').toDouble(),
            codigoAutorizacion = codigoNormalizado,
            observaciones = actual.observaciones.trim(),
            respaldoUri = actual.respaldoUri,
            estado = estadoFinal
        )

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGeneral = null) }

            val ventaConMismoCodigo = repository.obtenerVentaPorCodigo(codigoNormalizado)
            if (ventaConMismoCodigo != null && ventaConMismoCodigo.id != idEditando) {
                _uiState.update {
                    it.copy(codigoError = "Código ya registrado", guardando = false)
                }
                return@launch
            }

            if (idEditando != null) {
                val original = repository.obtenerVentaPorId(idEditando)
                if (original != null && !original.esEditable()) {
                    _uiState.update {
                        it.copy(
                            errorGeneral = "Una venta validada o rechazada no se puede modificar",
                            guardando = false
                        )
                    }
                    return@launch
                }
                repository.actualizarVenta(venta)
            } else {
                repository.insertarVenta(venta)
            }

            _uiState.update {
                VentaUiState(
                    ventas = it.ventas,
                    busqueda = it.busqueda,
                    filtroEstado = it.filtroEstado,
                    rolActual = it.rolActual,
                    guardadoExitosamente = true
                )
            }
        }
    }

    // ---------- Acciones de Supervisor / Validador ----------

    fun validarVenta(id: Int) {
        viewModelScope.launch {
            repository.cambiarEstado(id, ESTADO_VALIDADA)
        }
    }

    fun rechazarVenta(id: Int) {
        viewModelScope.launch {
            repository.cambiarEstado(id, ESTADO_RECHAZADA)
        }
    }

    fun solicitarObservar(venta: VentaEntity) {
        _uiState.update {
            it.copy(
                ventaAObservar = venta,
                textoObservacionDialog = venta.observaciones
            )
        }
    }

    fun actualizarTextoObservacionDialog(texto: String) {
        _uiState.update { it.copy(textoObservacionDialog = texto) }
    }

    fun cancelarObservar() {
        _uiState.update { it.copy(ventaAObservar = null, textoObservacionDialog = "") }
    }

    fun confirmarObservar() {
        val venta = _uiState.value.ventaAObservar ?: return
        val observacion = _uiState.value.textoObservacionDialog.trim()

        viewModelScope.launch {
            repository.cambiarEstado(
                id = venta.id,
                nuevoEstado = ESTADO_OBSERVADA,
                observaciones = if (observacion.isNotBlank()) observacion else "Requiere corrección de datos"
            )
            _uiState.update { it.copy(ventaAObservar = null, textoObservacionDialog = "") }
        }
    }

    // ---------- ELIMINAR ----------

    fun solicitarEliminar(venta: VentaEntity) {
        _uiState.update { it.copy(ventaAEliminar = venta) }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(ventaAEliminar = null) }
    }

    fun confirmarEliminar() {
        val venta = _uiState.value.ventaAEliminar ?: return

        viewModelScope.launch {
            val actual = repository.obtenerVentaPorId(venta.id)
            if (actual != null && actual.esEditable()) {
                repository.eliminarVenta(actual)
            }
            _uiState.update { it.copy(ventaAEliminar = null) }
        }
    }

    fun limpiarGuardadoExitoso() {
        _uiState.update { it.copy(guardadoExitosamente = false) }
    }
}