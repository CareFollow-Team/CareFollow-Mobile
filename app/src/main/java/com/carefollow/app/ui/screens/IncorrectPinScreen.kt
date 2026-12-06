package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.PinDotsRow
import com.carefollow.app.ui.components.TactileNumericKeypad
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun IncorrectPinScreen(
    state: CareFollowUiState,
    onRetryVerifyPin: (String) -> Boolean,
    onPinSuccess: () -> Unit,
    onBiometricUnlock: () -> Unit,
    onCancelToReport: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var retryPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // File Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Primary)
                Column {
                    val safeName = state.patientName.replace(" ", "").ifBlank { "Paciente" }
                    Text("CareFollow_${safeName}.zip", style = MaterialTheme.typography.labelLarge, color = Primary)
                    Text("Archivo clínico protegido", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }
        }

        // Error Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ErrorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text("PIN de seguridad incorrecto", style = MaterialTheme.typography.headlineSmall, color = OnErrorContainer)
                    Text(
                        text = "Te quedan ${state.pinAttemptsRemaining} de 3 intentos antes de bloquear temporalmente el archivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnErrorContainer
                    )
                }
            }
        }

        // Retry PIN Card
        CareFollowCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Vuelve a intentarlo o usa biometría",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                PinDotsRow(
                    enteredLength = retryPin.length,
                    isError = retryPin.isEmpty(),
                    isSuccess = false
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onBiometricUnlock()
                        onPinSuccess()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verificar con Huella o Face ID")
                }
            }
        }

        TactileNumericKeypad(
            onDigit = { digit ->
                if (retryPin.length < 6) {
                    val next = retryPin + digit
                    retryPin = next
                    if (next.length == 6) {
                        val valid = onRetryVerifyPin(next)
                        if (valid) {
                            onPinSuccess()
                        } else {
                            retryPin = ""
                            onShowMessage("PIN incorrecto. Prueba con 123456")
                        }
                    }
                }
            },
            onBackspace = {
                if (retryPin.isNotEmpty()) retryPin = retryPin.dropLast(1)
            },
            onHelp = {
                onShowMessage("PIN válido de prueba: 123456")
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = { onShowMessage("Código SMS enviado al +34 612 *** 678") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Recuperar por SMS")
            }
            FilledTonalButton(
                onClick = { onShowMessage("Ticket de soporte abierto para ${state.selectedPatient.historyCode}") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Soporte Clínico")
            }
        }

        TextButton(onClick = onCancelToReport) {
            Text("Cancelar y volver al informe", color = OnSurfaceVariant)
        }
    }
}
