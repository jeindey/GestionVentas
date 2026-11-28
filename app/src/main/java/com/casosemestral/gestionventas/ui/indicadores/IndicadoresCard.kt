package com.casosemestral.gestionventas.ui.indicadores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IndicadoresCard(
    uiState: IndicadoresUiState,
    onRefrescarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Indicadores Económicos (Chile)",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = onRefrescarClick,
                    enabled = !uiState.cargando
                ) {
                    Text("Actualizar")
                }
            }

            if (uiState.cargando) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    Text("Obteniendo indicadores en vivo...")
                }
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "UF", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.ufValor ?: "N/D",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Column {
                        Text(text = "USD", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.dolarValor ?: "N/D",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Column {
                        Text(text = "EUR", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.euroValor ?: "N/D",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                if (!uiState.fechaActualizacion.isNullOrBlank()) {
                    Text(
                        text = "Fecha: ${uiState.fechaActualizacion}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}