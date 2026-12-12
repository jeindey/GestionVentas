package com.casosemestral.gestionventas.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.casosemestral.gestionventas.ui.indicadores.IndicadoresCard
import com.casosemestral.gestionventas.ui.indicadores.IndicadoresUiState
import com.casosemestral.gestionventas.ui.login.RolUsuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    nombreUsuario: String,
    indicadoresUiState: IndicadoresUiState = IndicadoresUiState(),
    onRefrescarIndicadores: () -> Unit = {},
    onRegistroVentasClick: () -> Unit,
    onCerrarSesionClick: () -> Unit,
    rol: RolUsuario = RolUsuario.VENDEDOR,
    onPerfilClick: () -> Unit = {},
    onAdminUsuariosClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Menú principal") })
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Bienvenido(a), $nombreUsuario",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Rol: ${rol.etiqueta}",
                style = MaterialTheme.typography.bodyMedium
            )

            IndicadoresCard(
                uiState = indicadoresUiState,
                onRefrescarClick = onRefrescarIndicadores
            )

            Button(
                onClick = onRegistroVentasClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registro de ventas")
            }

            OutlinedButton(
                onClick = onPerfilClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mi perfil")
            }

            // Opción exclusiva del rol Administrador
            if (rol.puedeAdministrarUsuarios) {
                OutlinedButton(
                    onClick = onAdminUsuariosClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Administrar usuarios")
                }
            }

            OutlinedButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}