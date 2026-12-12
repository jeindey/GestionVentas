package com.casosemestral.gestionventas.ui.recuperar

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.casosemestral.gestionventas.ui.componentes.CampoTexto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarClaveScreen(
    viewModel: RecuperarClaveViewModel,
    onClaveCambiada: () -> Unit,
    onVolverClick: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(estado.claveCambiada) {
        if (estado.claveCambiada) {
            Toast.makeText(context, "Clave actualizada. Inicie sesión con su nueva clave", Toast.LENGTH_SHORT).show()
            viewModel.reiniciar()
            onClaveCambiada()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
            Text(
                text = "Ingrese su usuario y el correo registrado para definir una nueva clave.",
                style = MaterialTheme.typography.bodySmall
            )

            CampoTexto(estado.usuario, viewModel::onUsuarioChange, "Usuario", estado.usuarioError)
            CampoTexto(
                estado.correo, viewModel::onCorreoChange, "Correo registrado", estado.correoError,
                teclado = KeyboardType.Email
            )
            CampoTexto(estado.claveNueva, viewModel::onClaveChange, "Nueva clave", estado.claveError, esClave = true)
            CampoTexto(
                estado.confirmarClave, viewModel::onConfirmarChange, "Confirmar nueva clave",
                estado.confirmarError, esClave = true
            )

            estado.errorGeneral?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.recuperar() },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Cambiar clave")
            }
        }
    }
}
