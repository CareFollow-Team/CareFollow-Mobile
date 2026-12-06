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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.ReminderSettings
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun NotificationsPrivacyScreen(
    state: CareFollowUiState,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onOpenDownloadCopy: () -> Unit,
    onSaveSettings: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val settings = state.reminderSettings
    var editingSlot by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Patient Profile & E2EE Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PrimaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.selectedPatient.initials, style = MaterialTheme.typography.headlineSmall, color = OnSecondaryContainer)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.patientName, style = MaterialTheme.typography.headlineSmall, color = OnPrimary)
                    Text("${state.patientAge} años · ${state.selectedPatient.historyCode} · DM2", style = MaterialTheme.typography.bodySmall, color = PrimaryFixedDim)
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusPill(
                        text = "Cifrado TLS 1.3 · E2EE",
                        backgroundColor = Secondary.copy(alpha = 0.25f),
                        contentColor = SecondaryFixed,
                        icon = Icons.Default.Lock
                    )
                }
            }
        }

        // Medication Reminders
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Recordatorios de Medicación", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text("Avisos sonoros y vibración suave en cada toma", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Switch(
                    checked = settings.masterMedicationEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(masterMedicationEnabled = enabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Secondary)
                )
            }

            if (settings.masterMedicationEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLow,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { editingSlot = "breakfast" }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Desayuno", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(settings.breakfastTime, style = MaterialTheme.typography.headlineSmall, color = Primary)
                                Icon(Icons.Default.Edit, contentDescription = "Editar hora", tint = Secondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLow,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { editingSlot = "dinner" }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Cena", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(settings.dinnerTime, style = MaterialTheme.typography.headlineSmall, color = Primary)
                                Icon(Icons.Default.Edit, contentDescription = "Editar hora", tint = Secondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Clinical & Wellness Alerts
        CareFollowCard {
            Text("Alertas Clínicas y Bienestar", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(10.dp))

            SettingsToggleRow(
                title = "Control glucemia posprandial",
                subtitle = "Recordatorio automático 2h después de comer",
                checked = settings.postprandialGlucoseEnabled,
                onCheckedChange = { valChecked -> onUpdateSettings { it.copy(postprandialGlucoseEnabled = valChecked) } }
            )
            HorizontalDivider(color = OutlineVariant.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingsToggleRow(
                title = "Pausa de hidratación",
                subtitle = settings.hydrationIntervalLabel,
                checked = settings.hydrationEnabled,
                onCheckedChange = { valChecked -> onUpdateSettings { it.copy(hydrationEnabled = valChecked) } }
            )
            HorizontalDivider(color = OutlineVariant.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingsToggleRow(
                title = "Silencio nocturno (22:30 – 07:00)",
                subtitle = "Suspende avisos de rutina durante el descanso",
                checked = settings.nightDndEnabled,
                onCheckedChange = { valChecked -> onUpdateSettings { it.copy(nightDndEnabled = valChecked) } }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TertiaryFixed,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.NotificationImportant, contentDescription = null, tint = OnTertiaryFixedVariant)
                    Text(
                        text = "Excepción de seguridad: Las alertas de hipoglucemia severa (< 55 mg/dL) siempre omiten el modo silencio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnTertiaryFixed
                    )
                }
            }
        }

        // Privacy, RGPD & Data Portability
        CareFollowCard {
            Text("Privacidad y Control RGPD", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(10.dp))

            SettingsToggleRow(
                title = "Compartir registros en tiempo real",
                subtitle = "Sincronización directa con ${state.doctorName}",
                checked = settings.shareRealtimeWithDoctor,
                onCheckedChange = { valChecked -> onUpdateSettings { it.copy(shareRealtimeWithDoctor = valChecked) } }
            )
            HorizontalDivider(color = OutlineVariant.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingsToggleRow(
                title = "Desbloqueo biométrico",
                subtitle = "Huella dactilar o Face ID para informes cifrados",
                checked = settings.biometricUnlockEnabled,
                onCheckedChange = { valChecked -> onUpdateSettings { it.copy(biometricUnlockEnabled = valChecked) } }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auditoría de Accesos", style = MaterialTheme.typography.labelLarge, color = Primary)
                        Text("Última lectura: ${state.doctorName} · Hoy 09:14", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Secondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onOpenDownloadCopy,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SecondaryContainer.copy(alpha = 0.65f),
                    contentColor = OnSecondaryContainer
                )
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Descargar copia completa de mis datos clínicos (JSON/PDF)", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Emergency Contact
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Contacto de Emergencia", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${settings.emergencyContactName} (${settings.emergencyContactRelation})", style = MaterialTheme.typography.labelLarge, color = OnSurface)
                    Text(settings.emergencyContactPhone, style = MaterialTheme.typography.bodySmall, color = Secondary)
                }
                IconButton(onClick = { onShowMessage("Llamada de prueba simulada a ${settings.emergencyContactName}") }) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = "Llamar", tint = Secondary)
                }
            }
        }

        Button(
            onClick = onSaveSettings,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar Ajustes")
        }
    }

    if (editingSlot != null) {
        val options = if (editingSlot == "breakfast") {
            listOf("07:30 AM", "08:00 AM", "08:15 AM", "08:45 AM", "09:00 AM")
        } else {
            listOf("19:30 PM", "20:00 PM", "20:30 PM", "21:00 PM", "21:30 PM")
        }
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            title = { Text(if (editingSlot == "breakfast") "Horario de Desayuno" else "Horario de Cena") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { time ->
                        FilledTonalButton(
                            onClick = {
                                if (editingSlot == "breakfast") {
                                    onUpdateSettings { it.copy(breakfastTime = time) }
                                } else {
                                    onUpdateSettings { it.copy(dinnerTime = time) }
                                }
                                editingSlot = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(time)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingSlot = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Primary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Secondary)
        )
    }
}
