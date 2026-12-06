package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun DownloadDataCopyScreen(
    state: CareFollowUiState,
    onSelectRange: (String) -> Unit,
    onToggleEncryption: () -> Unit,
    onOpenAuthorizeDecryption: () -> Unit,
    onSimulateExpiredKey: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val ranges = listOf("Último mes", "Últimos 3 meses", "Todo el historial")
    var selectedFormats by remember { mutableStateOf(setOf("PDF", "JSON", "CSV")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // RGPD Art. 20 Portability Header
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PrimaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                StatusPill(
                    text = "Derecho de Portabilidad · RGPD Art. 20",
                    backgroundColor = Secondary.copy(alpha = 0.25f),
                    contentColor = SecondaryFixed,
                    icon = Icons.Default.VerifiedUser
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Copia Portátil de Historia Clínica",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Empaqueta tus registros glucémicos, adherencia terapéutica, notas del ${state.doctorName} y anexos en formatos abiertos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryFixedDim
                )
            }
        }

        // Date Range Selector
        CareFollowCard {
            Text("Periodo de Exportación", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ranges.forEach { range ->
                    val selected = state.exportDateRange == range
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectRange(range) },
                        label = { Text(range, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary,
                            selectedLabelColor = OnPrimary
                        )
                    )
                }
            }
        }

        // 3 Export Formats
        CareFollowCard {
            Text("Formatos Incluidos en el Paquete", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(10.dp))

            FormatOptionRow(
                code = "PDF",
                title = "Informe Clínico Firmado (.pdf)",
                subtitle = "1.4 MB · Gráficas, pautas y firma colegiada",
                selected = selectedFormats.contains("PDF"),
                onToggle = {
                    selectedFormats = if (selectedFormats.contains("PDF")) selectedFormats - "PDF" else selectedFormats + "PDF"
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            FormatOptionRow(
                code = "JSON",
                title = "Interoperabilidad FHIR HL7 (.json)",
                subtitle = "2.4 MB · Estándar médico estructurado",
                selected = selectedFormats.contains("JSON"),
                onToggle = {
                    selectedFormats = if (selectedFormats.contains("JSON")) selectedFormats - "JSON" else selectedFormats + "JSON"
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            FormatOptionRow(
                code = "CSV",
                title = "Series Glucémicas (.csv)",
                subtitle = "0.8 MB · Compatible con hojas de cálculo",
                selected = selectedFormats.contains("CSV"),
                onToggle = {
                    selectedFormats = if (selectedFormats.contains("CSV")) selectedFormats - "CSV" else selectedFormats + "CSV"
                }
            )
        }

        // AES-256 Encryption & Temporary Key
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Cifrado AES-256 del Archivo ZIP", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text("Protección obligatoria mediante clave temporal", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Switch(
                    checked = state.exportEncryptionEnabled,
                    onCheckedChange = { onToggleEncryption() },
                    colors = SwitchDefaults.colors(checkedTrackColor = Secondary)
                )
            }

            if (state.exportEncryptionEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("CLAVE TEMPORAL DEL PAQUETE", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = state.temporaryExportPin,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
                                color = Secondary
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(state.temporaryExportPin))
                                onShowMessage("Clave ${state.temporaryExportPin} copiada al portapapeles")
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar")
                        }
                    }
                }
            }
        }

        // Download History
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Text("Historial de Exportaciones", style = MaterialTheme.typography.labelLarge, color = Primary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("14 Sep 2023 · CareFollow_EM_20230914.zip · Descargado", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }

        // Primary CTA -> Authorize Decryption Screen
        Button(
            onClick = onOpenAuthorizeDecryption,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generar y Descargar Archivo Todo-en-Uno (ZIP - 4.6 MB)")
        }

        TextButton(
            onClick = onSimulateExpiredKey,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(Icons.Default.Schedule, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Probar flujo: Enlace de descarga caducado (>48h)", color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun FormatOptionRow(
    code: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SecondaryContainer.copy(alpha = 0.35f) else SurfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = PrimaryContainer) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Primary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = Secondary)
            )
        }
    }
}
