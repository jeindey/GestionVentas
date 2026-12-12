package com.casosemestral.gestionventas.ui.perfil

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.casosemestral.gestionventas.ui.componentes.CampoTexto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    usuarioSesion: String,
    viewModel: PerfilViewModel,
    onPerfilGuardado: (String) -> Unit,
    onVolverClick: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(usuarioSesion) {
        viewModel.cargarPerfil(usuarioSesion)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = { TextButton(onClick = onVolverClick) { Text("Volver") } }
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
            Text("Usuario: ${estado.usuario}", style = MaterialTheme.typography.titleMedium)
            Text("Rol: ${estado.rol.etiqueta}", style = MaterialTheme.typography.bodyMedium)

            CampoTexto(estado.nombre, viewModel::onNombreChange, "Nombre completo", estado.nombreError)
            CampoTexto(
                estado.correo, viewModel::onCorreoChange, "Correo", estado.correoError,
                teclado = KeyboardType.Email
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Cambiar clave (opcional)", style = MaterialTheme.typography.labelLarge)

            CampoTexto(estado.claveNueva, viewModel::onClaveNuevaChange, "Nueva clave", estado.claveNuevaError, esClave = true)
            CampoTexto(
                estado.confirmarClave, viewModel::onConfirmarChange, "Confirmar nueva clave",
                estado.confirmarError, esClave = true
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            CampoTexto(
                estado.claveActual, viewModel::onClaveActualChange, "Clave actual (para confirmar)",
                estado.claveActualError, esClave = true
            )

            estado.errorGeneral?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            // Mensaje de éxito animado
            AnimatedVisibility(visible = estado.mensajeExito != null, enter = fadeIn(), exit = fadeOut()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Text(
                        text = estado.mensajeExito ?: "",
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { viewModel.guardar(onPerfilGuardado) },
                enabled = !estado.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.guardando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Guardar cambios")
            }
        }
    }
}
