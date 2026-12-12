package com.casosemestral.gestionventas.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

// Campo de formulario reutilizable con retroalimentación visual:
// ícono ⚠ y mensaje animado si hay error, ícono ✓ si el campo tiene un valor sin error
@Composable
fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier,
    esClave: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (esClave) KeyboardType.Password else teclado
        ),
        trailingIcon = {
            if (error != null) {
                Text("⚠", color = MaterialTheme.colorScheme.error)
            } else if (valor.isNotBlank()) {
                Text("✓", color = Color(0xFF2E7D32))
            }
        },
        supportingText = {
            AnimatedVisibility(visible = error != null) {
                Text(error ?: "")
            }
        }
    )
}
