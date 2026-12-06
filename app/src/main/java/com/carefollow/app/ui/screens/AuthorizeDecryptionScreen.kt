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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.PinDotsRow
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.components.TactileNumericKeypad
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun AuthorizeDecryptionScreen(
    state: CareFollowUiState,
    onVerifyPin: (String) -> Boolean,
    onPinFailed: () -> Unit,
    onBiometricUnlock: () -> Unit,
    onSimulateExpiredKey: () -> Unit,
    onBackToReport: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var enteredPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // File Manifest Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PrimaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = Secondary.copy(alpha = 0.25f)) {
                    Icon(
                        imageVector = Icons.Default.FolderZip,
                        contentDescription = null,
                        tint = SecondaryFixed,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    val safeName = state.patientName.replace(" ", "").ifBlank { "Paciente" }
                    Text("CareFollow_${safeName}.zip", style = MaterialTheme.typography.labelLarge, color = OnPrimary)
                    Text("4.6 MB · Cifrado AES-256 · PDF + FHIR + CSV", style = MaterialTheme.typography.bodySmall, color = PrimaryFixedDim)
                }
            }
        }

        if (state.decryptionUnlocked) {
            CareFollowCard(containerColor = SecondaryContainer.copy(alpha = 0.45f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Secondary)
                    Column {
                        Text("Archivo Clínico Desbloqueado", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("Puedes abrir tu copia cifrada usando la clave temporal.", style = MaterialTheme.typography.bodySmall, color = OnSecondaryContainer)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onBackToReport,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                ) {
                    Text("Volver al Informe Clínico")
                }
            }
        }

        // PIN Input Section
        CareFollowCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusPill(text = "Autorización de Descarga", icon = Icons.Default.Shield)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Introduce tu PIN personal de 6 dígitos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Prueba con 123456 para autorizar o cualquier otro código para ver el flujo de error.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                PinDotsRow(
                    enteredLength = enteredPin.length,
                    isSuccess = state.decryptionUnlocked
                )
                Spacer(modifier = Modifier.height(18.dp))

                FilledTonalButton(
                    onClick = onBiometricUnlock,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SecondaryContainer.copy(alpha = 0.65f),
                        contentColor = OnSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Usar Huella Dactilar o Face ID")
                }
            }
        }

        TactileNumericKeypad(
            onDigit = { digit ->
                if (enteredPin.length < 6) {
                    val nextPin = enteredPin + digit
                    enteredPin = nextPin
                    if (nextPin.length == 6) {
                        val valid = onVerifyPin(nextPin)
                        if (!valid) {
                            enteredPin = ""
                            onPinFailed()
                        }
                    }
                }
            },
            onBackspace = {
                if (enteredPin.isNotEmpty()) {
                    enteredPin = enteredPin.dropLast(1)
                }
            },
            onHelp = {
                onShowMessage("PIN válido de prueba: 123456 o 842012")
            }
        )

        // Copyable Temporary Password & 3-Step Guide
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CONTRASEÑA DEL ARCHIVO ZIP", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    Text(
                        text = state.temporaryExportPin,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
                        color = Primary
                    )
                }
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(state.temporaryExportPin))
                        onShowMessage("Clave ${state.temporaryExportPin} copiada")
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copiar")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("1. Descarga el paquete ZIP en tu dispositivo.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Text("2. Abre el archivo e introduce la clave copiada.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Text("3. La clave caduca automáticamente tras 48 horas.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }

        TextButton(onClick = onSimulateExpiredKey) {
            Text("Simular clave caducada (>48h)", color = ErrorColor)
        }
    }
}
