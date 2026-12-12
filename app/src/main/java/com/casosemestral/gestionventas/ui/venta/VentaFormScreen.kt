package com.casosemestral.gestionventas.ui.venta

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentaFormScreen(
    uiState: VentaUiState,
    viewModel: VentaViewModel,
    onGuardarClick: () -> Unit,
    onEscanearQrClick: () -> Unit,
    onVolverClick: () -> Unit
) {
    LaunchedEffect(uiState.guardadoExitosamente) {
        if (uiState.guardadoExitosamente) {
            onGuardarClick()
            viewModel.limpiarGuardadoExitoso()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.ventaSeleccionadaId == null) "Nueva venta"
                        else "Editar venta"
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onVolverClick) { Text("Volver") }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            // Si la venta está en estado Observada, mostrar alerta al vendedor
            if (uiState.estado == ESTADO_OBSERVADA && uiState.observaciones.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Venta Observada por Supervisor:",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = uiState.observaciones,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE65100)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.tipoServicio,
                onValueChange = viewModel::actualizarTipoServicio,
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.tipoServicioError != null,
                label = { Text("Tipo de convenio o servicio") },
                supportingText = { Text(uiState.tipoServicioError ?: "") }
            )

            OutlinedTextField(
                value = uiState.fechaOperacion,
                onValueChange = viewModel::actualizarFecha,
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fechaError != null,
                label = { Text("Fecha de operación (dd/MM/aaaa)") },
                supportingText = { Text(uiState.fechaError ?: "") }
            )

            OutlinedTextField(
                value = uiState.cliente,
                onValueChange = viewModel::actualizarCliente,
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.clienteError != null,
                label = { Text("Cliente (ficticio)") },
                supportingText = { Text(uiState.clienteError ?: "") }
            )

            OutlinedTextField(
                value = uiState.monto,
                onValueChange = viewModel::actualizarMonto,
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.montoError != null,
                label = { Text("Monto") },
                supportingText = { Text(uiState.montoError ?: "") }
            )

            OutlinedTextField(
                value = uiState.codigoAutorizacion,
                onValueChange = viewModel::actualizarCodigo,
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.codigoError != null,
                label = { Text("Código de autorización") },
                supportingText = { Text(uiState.codigoError ?: "") }
            )

            OutlinedButton(
                onClick = onEscanearQrClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Escanear QR del código de autorización")
            }

            if (uiState.respaldoUri != null) {
                Text(
                    text = "Respaldo adjunto → ${uiState.respaldoUri}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Recurso nativo 2: Galería (Photo Picker) para adjuntar la foto de la boleta/vale.
            // El Photo Picker no requiere permiso de almacenamiento (permiso mínimo).
            val context = LocalContext.current
            val galeriaLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    try {
                        // Mantiene el acceso a la imagen después de reiniciar la app
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (e: SecurityException) {
                        // Si el proveedor no permite acceso persistente, se usa solo en esta sesión
                    }
                    viewModel.onComprobanteSeleccionado(uri.toString())
                }
            }

            OutlinedButton(
                onClick = {
                    galeriaLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Adjuntar foto del comprobante (galería)")
            }

            ComprobantePreview(uri = uiState.respaldoUri)

            OutlinedTextField(
                value = uiState.observaciones,
                onValueChange = viewModel::actualizarObservaciones,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Observaciones del vendedor") }
            )

            Text(
                text = "Estado actual: ${uiState.estado}",
                style = MaterialTheme.typography.labelLarge
            )

            uiState.errorGeneral?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.guardarVenta() },
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Guardar Borrador")
                }

                Button(
                    onClick = { viewModel.enviarRevision() },
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Enviar a revisión")
                }
            }
        }
    }
}