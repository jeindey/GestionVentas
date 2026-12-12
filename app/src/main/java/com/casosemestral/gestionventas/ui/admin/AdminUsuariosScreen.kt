package com.casosemestral.gestionventas.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.casosemestral.gestionventas.data.local.UsuarioEntity
import com.casosemestral.gestionventas.data.local.rolUsuario
import com.casosemestral.gestionventas.ui.login.RolUsuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsuariosScreen(
    usuarioSesion: String,
    viewModel: AdminUsuariosViewModel,
    onVolverClick: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(usuarioSesion) {
        viewModel.establecerUsuarioSesion(usuarioSesion)
    }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    estado.usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelarEliminar() },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar la cuenta \"${usuario.usuario}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmarEliminar() }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelarEliminar() }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrar usuarios") },
                navigationIcon = { TextButton(onClick = onVolverClick) { Text("Menú") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(estado.usuarios, key = { it.usuario }) { usuario ->
                UsuarioCard(
                    usuario = usuario,
                    esSesionActual = usuario.usuario == estado.usuarioSesion,
                    onCambiarRol = { rol -> viewModel.cambiarRol(usuario.usuario, rol) },
                    onEliminar = { viewModel.solicitarEliminar(usuario) },
                    modifier = Modifier.animateItem() // animación al agregar/eliminar/reordenar
                )
            }
        }
    }
}

@Composable
private fun UsuarioCard(
    usuario: UsuarioEntity,
    esSesionActual: Boolean,
    onCambiarRol: (RolUsuario) -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = usuario.nombre + if (esSesionActual) " (usted)" else "",
                style = MaterialTheme.typography.titleMedium
            )
            Text("Usuario: ${usuario.usuario}", style = MaterialTheme.typography.bodySmall)
            Text("Correo: ${usuario.correo}", style = MaterialTheme.typography.bodySmall)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Box {
                    OutlinedButton(onClick = { menuAbierto = true }, enabled = !esSesionActual) {
                        Text(usuario.rolUsuario().etiqueta)
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        RolUsuario.entries.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(rol.etiqueta) },
                                onClick = {
                                    menuAbierto = false
                                    onCambiarRol(rol)
                                }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onEliminar,
                    enabled = !esSesionActual,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}
