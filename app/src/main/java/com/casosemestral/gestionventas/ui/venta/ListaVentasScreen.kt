package com.casosemestral.gestionventas.ui.venta

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.ui.login.RolUsuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaVentasScreen(
    uiState: VentaUiState,
    onBuscarChange: (String) -> Unit,
    onFiltroEstadoChange: (String) -> Unit,
    onSincronizarClick: () -> Unit,
    onNuevaVentaClick: () -> Unit,
    onEditarVentaClick: (Int) -> Unit,
    onEliminarClick: (VentaEntity) -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCancelarEliminar: () -> Unit,
    onValidarClick: (Int) -> Unit,
    onRechazarClick: (Int) -> Unit,
    onSolicitarObservar: (VentaEntity) -> Unit,
    onTextoObservacionChange: (String) -> Unit,
    onConfirmarObservar: () -> Unit,
    onCancelarObservar: () -> Unit,
    onVolverClick: () -> Unit
) {
    // Diálogo de eliminación
    uiState.ventaAEliminar?.let { venta ->
        AlertDialog(
            onDismissRequest = onCancelarEliminar,
            title = { Text("Eliminar venta") },
            text = { Text("¿Eliminar la venta ${venta.codigoAutorizacion}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = onConfirmarEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarEliminar) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de observación (Supervisor)
    uiState.ventaAObservar?.let { venta ->
        AlertDialog(
            onDismissRequest = onCancelarObservar,
            title = { Text("Observar Venta ${venta.codigoAutorizacion}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Indique el motivo de observación para corrección del vendedor:")
                    OutlinedTextField(
                        value = uiState.textoObservacionDialog,
                        onValueChange = onTextoObservacionChange,
                        label = { Text("Observaciones / Correcciones") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = onConfirmarObservar) {
                    Text("Guardar Observación")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarObservar) {
                    Text("Cancelar")
                }
            }
        )
    }

    val ventasMostradas = uiState.ventasFiltradas
    val opcionesFiltro = listOf("TODOS", ESTADO_BORRADOR, ESTADO_PENDIENTE, ESTADO_VALIDADA, ESTADO_OBSERVADA, ESTADO_RECHAZADA)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Gestión de Ventas")
                        Text(
                            text = "Rol: ${uiState.rolActual.etiqueta}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onVolverClick) { Text("Menú") }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Botones superiores: Nueva Venta (Vendedor) y Sincronizar Backend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.rolActual == RolUsuario.VENDEDOR) {
                    Button(
                        onClick = onNuevaVentaClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Nueva Venta")
                    }
                }

                OutlinedButton(
                    onClick = onSincronizarClick,
                    enabled = !uiState.sincronizando,
                    modifier = Modifier.weight(1f)
                ) {
                    if (uiState.sincronizando) {
                        CircularProgressIndicator(modifier = Modifier.padding(2.dp))
                    } else {
                        Text("Sincronizar API")
                    }
                }
            }

            // Banner de estado de sincronización
            uiState.mensajeSync?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Campo de búsqueda
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBuscarChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar por código, cliente o servicio") },
                singleLine = true
            )

            // Chips de filtro por estado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesFiltro.forEach { estadoItem ->
                    FilterChip(
                        selected = uiState.filtroEstado == estadoItem,
                        onClick = { onFiltroEstadoChange(estadoItem) },
                        label = { Text(estadoItem) }
                    )
                }
            }

            Text(
                text = "Total ventas mostradas: ${ventasMostradas.size}",
                style = MaterialTheme.typography.labelLarge
            )

            if (ventasMostradas.isEmpty()) {
                Text(
                    text = "No se encontraron ventas para el filtro seleccionado",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ventasMostradas, key = { it.id }) { venta ->
                        VentaCard(
                            venta = venta,
                            rolActual = uiState.rolActual,
                            onEditarClick = { onEditarVentaClick(venta.id) },
                            onEliminarClick = { onEliminarClick(venta) },
                            onValidarClick = { onValidarClick(venta.id) },
                            onRechazarClick = { onRechazarClick(venta.id) },
                            onObservarClick = { onSolicitarObservar(venta) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VentaCard(
    venta: VentaEntity,
    rolActual: RolUsuario,
    onEditarClick: () -> Unit,
    onEliminarClick: () -> Unit,
    onValidarClick: () -> Unit,
    onRechazarClick: () -> Unit,
    onObservarClick: () -> Unit
) {
    val colorEstado = when (venta.estado) {
        ESTADO_VALIDADA -> Color(0xFF2E7D32)
        ESTADO_OBSERVADA -> Color(0xFFE65100)
        ESTADO_RECHAZADA -> Color(0xFFC62828)
        ESTADO_PENDIENTE -> Color(0xFF1565C0)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Código: ${venta.codigoAutorizacion}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = venta.estado,
                    color = colorEstado,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text("Servicio: ${venta.tipoServicio}")
            Text("Cliente: ${venta.cliente}")
            Text("Fecha: ${venta.fechaOperacion}")
            Text("Monto: \$${venta.monto}")

            if (venta.observaciones.isNotBlank()) {
                Text(
                    text = "Observación auditoría: ${venta.observaciones}",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (venta.respaldoUri != null) {
                Text(
                    text = "Respaldo: ${venta.respaldoUri}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Acciones por Rol
            if (rolActual == RolUsuario.VENDEDOR) {
                if (venta.esEditable()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Button(onClick = onEditarClick) {
                            Text("Editar")
                        }
                        OutlinedButton(
                            onClick = onEliminarClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Eliminar")
                        }
                    }
                } else {
                    Text(
                        text = "Venta ${venta.estado.lowercase()}: protegida contra edición",
                        color = MaterialTheme.colorScheme.outline,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            } else if (rolActual.puedeValidarVentas) {
                // Acciones de revisión / aprobación para el Supervisor
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    if (venta.estado != ESTADO_VALIDADA) {
                        Button(
                            onClick = onValidarClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("Validar")
                        }
                    }

                    if (venta.estado != ESTADO_OBSERVADA && venta.estado != ESTADO_VALIDADA) {
                        OutlinedButton(onClick = onObservarClick) {
                            Text("Observar")
                        }
                    }

                    if (venta.estado != ESTADO_RECHAZADA && venta.estado != ESTADO_VALIDADA) {
                        OutlinedButton(
                            onClick = onRechazarClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Rechazar")
                        }
                    }
                }
            }
            if (rolActual == RolUsuario.AUDITOR) {
                Text(
                    text = "Modo auditoría: solo lectura",
                    color = MaterialTheme.colorScheme.outline,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}