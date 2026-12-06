package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.DoseStatus
import com.carefollow.app.ui.components.*
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState
import java.util.Locale

@Composable
fun PatientHomeScreen(
    state: CareFollowUiState,
    onAddWater: () -> Unit,
    onRemoveWater: () -> Unit,
    onResetWater: () -> Unit,
    onConfirmDose: (String) -> Unit,
    onUndoDose: (String) -> Unit,
    onEditMyProfile: () -> Unit,
    onOpenDailyLog: () -> Unit,
    onOpenTreatment: () -> Unit,
    onOpenProgress: () -> Unit
) {
    var evolutionPeriod by remember { mutableStateOf("7d") }
    var showResetWaterDialog by remember { mutableStateOf(false) }

    val waterTargetGlassesSafe = state.waterTargetGlasses.coerceAtLeast(1)
    val waterTargetLiters = String.format(Locale.US, "%.1f", waterTargetGlassesSafe * 0.25)
    val walkTargetKmSafe = if (state.walkTargetKm > 0.0) state.walkTargetKm else 5.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Saludo y estado del plan
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = state.selectedPatient.statusLabel.ifBlank { "Seguimiento activo" })
                Text(
                    text = "Sincronizado con AWS",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
            val firstName = state.patientName.substringBefore(" ").ifBlank { "Paciente" }
            Text(
                text = "¡Buenos días, $firstName!",
                style = MaterialTheme.typography.headlineLarge,
                color = Primary
            )
            Text(
                text = "${state.selectedPatient.historyCode} · ${state.selectedPatient.diagnosisSummary}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            OutlinedButton(
                onClick = onEditMyProfile,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = Secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Editar mis datos",
                    style = MaterialTheme.typography.labelMedium,
                    color = Secondary
                )
            }
        }

        // Banner Próxima Cita Médica -> Mi Tratamiento
        CareFollowCard(
            containerColor = SurfaceContainerLow,
            modifier = Modifier.clickable(onClick = onOpenTreatment)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryFixed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = OnPrimaryFixed
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PRÓXIMA CONSULTA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Secondary
                        )
                        StatusPill(
                            text = state.selectedPatient.nextAppointmentCountdown,
                            backgroundColor = SurfaceContainerHigh,
                            contentColor = OnSurfaceVariant
                        )
                    }
                    Text(
                        text = state.doctorName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Primary
                    )
                    Text(
                        text = "${state.selectedPatient.nextAppointmentLabel}, 10:30 hrs · Consulta Regular",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver detalles de consulta",
                    tint = Primary
                )
            }
        }

        // Anillo de Progreso Diario
        CareFollowCard(containerColor = Primary) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProgressRingCanvas(
                    percent = state.dailyProgressPercent,
                    size = 92.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Objetivos de la mañana",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryFixed
                        )
                    }
                    Text(
                        text = "Has tomado tu medicación matutina y completado tu meta de hidratación inicial con éxito.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Acciones Frecuentes
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Acciones Frecuentes",
                    style = MaterialTheme.typography.labelLarge,
                    color = Primary
                )
                Text(
                    text = "Registro rápido",
                    style = MaterialTheme.typography.labelSmall,
                    color = Secondary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddWater,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.LocalDrink, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Agua")
                }
                FilledTonalButton(
                    onClick = onOpenDailyLog,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Bloodtype, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Glucosa")
                }
                FilledTonalButton(
                    onClick = onOpenDailyLog,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Caminata")
                }
                FilledTonalButton(
                    onClick = onOpenDailyLog,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("✓ Medicación")
                }
            }
        }

        // Métricas del Día
        Text(
            text = "Métricas del Día",
            style = MaterialTheme.typography.labelLarge,
            color = Primary
        )

        // 1. Hidratación
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = OnSecondaryContainer)
                    }
                    Column {
                        Text("HIDRATACIÓN", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("Consumo de Agua", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    }
                }
                StatusPill(text = "Meta ${waterTargetLiters}L")
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${state.waterGlasses}",
                            style = MaterialTheme.typography.displayLarge,
                            color = Primary
                        )
                        Text(
                            text = "/ $waterTargetGlassesSafe vasos",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    val liters = String.format(Locale.US, "%.1f", state.waterGlasses * 0.25)
                    val pct = ((state.waterGlasses.toFloat() / waterTargetGlassesSafe) * 100).toInt()
                    Text(
                        text = "${liters}L / ${waterTargetLiters}L completado ($pct%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Secondary
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onRemoveWater,
                        enabled = state.waterGlasses > 0,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Quitar 1 vaso")
                    }
                    Button(
                        onClick = onAddWater,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("1 vaso")
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (state.waterGlasses.toFloat() / waterTargetGlassesSafe).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = Secondary,
                trackColor = SurfaceContainer
            )
            if (state.waterGlasses > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showResetWaterDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint = ErrorColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vaciar vasos", style = MaterialTheme.typography.labelSmall, color = ErrorColor)
                    }
                }
            }
        }

        // 2. Caminata Continua
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = OnSecondaryContainer)
                    }
                    Column {
                        Text("MOVIMIENTO", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("Caminata Continua", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    }
                }
                StatusPill(
                    text = "${state.walkMinutes} min",
                    backgroundColor = SurfaceContainerHigh,
                    contentColor = Primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = String.format(Locale.US, "%.1f", state.walkDistanceKm),
                        style = MaterialTheme.typography.displayLarge,
                        color = Primary
                    )
                    Text(
                        text = "km",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text("Meta: ${String.format(Locale.US, "%.1f", walkTargetKmSafe)} km", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (state.walkDistanceKm / walkTargetKmSafe).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = Secondary,
                trackColor = SurfaceContainer
            )
        }

        // 3. Medicación Prescrita
        CareFollowCard {
            val takenCount = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TRATAMIENTO FARMACOLÓGICO", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    Text("Medicación Prescrita", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                StatusPill(text = "$takenCount de ${state.dailyDoses.size} tomas")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.dailyDoses.forEach { dose ->
                    val isTaken = dose.status == DoseStatus.TAKEN
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isTaken) SurfaceContainerLow else SurfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isTaken) Secondary else SurfaceContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isTaken) Icons.Default.Check else Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = if (isTaken) OnSecondary else OnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(dose.name, style = MaterialTheme.typography.labelMedium, color = Primary)
                                    Text(dose.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                                }
                            }
                            if (isTaken || dose.status == DoseStatus.OMITTED) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isTaken) "Tomada ✓" else "Omitida",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isTaken) Secondary else ErrorColor
                                    )
                                    IconButton(
                                        onClick = { onUndoDose(dose.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Undo,
                                            contentDescription = "Deshacer toma",
                                            tint = OnSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { onConfirmDose(dose.id) },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text("Confirmar", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sección Mi Evolución
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mi evolución", style = MaterialTheme.typography.labelLarge, color = Primary)
                    Text("Tendencias y metas de tu tratamiento", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SurfaceContainerHigh)
                        .padding(3.dp)
                ) {
                    listOf("7d" to "7 días", "30d" to "30 días").forEach { (key, label) ->
                        val active = evolutionPeriod == key
                        Surface(
                            onClick = { evolutionPeriod = key },
                            shape = CircleShape,
                            color = if (active) Primary else SurfaceContainerHigh
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) OnPrimary else OnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            CareFollowCard {
                Text("Glucosa Capilar (70 - 130 mg/dL)", style = MaterialTheme.typography.labelLarge, color = Primary)
                Spacer(modifier = Modifier.height(8.dp))
                val glucoseList = state.glucoseHistory.map { it.valueMgDl }.reversed()
                val fastingSeries = if (glucoseList.size >= 2) glucoseList else listOf(state.selectedPatient.latestGlucoseMgDl, state.selectedPatient.latestGlucoseMgDl)
                val chartLabels = if (glucoseList.size >= 2) state.glucoseHistory.map { it.timestampLabel.take(5) }.reversed() else listOf("Base", "Actual")
                GlucoseLineChartCanvas(
                    fastingValues = fastingSeries,
                    postprandialValues = fastingSeries.map { it + 18 },
                    labels = chartLabels
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onOpenProgress) {
                    Text("Ver gráficas completas en Progreso", color = Secondary)
                }
            }
        }

        // Nota Activa del Doctor
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("CA", style = MaterialTheme.typography.labelLarge, color = OnPrimary)
                }
                Column {
                    Text(state.doctorName, style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text("Endocrinólogo Tratante", style = MaterialTheme.typography.labelSmall, color = Secondary)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLowest) {
                Text(
                    text = if (state.doctorNoteToPatient.isNotBlank()) "\"${state.doctorNoteToPatient}\"" else "Aún no hay indicaciones nuevas del médico.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = OnSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(state.doctorNoteUpdatedLabel, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                TextButton(onClick = onOpenTreatment) {
                    Text("Ver historial de indicaciones", color = Secondary)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Secondary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (showResetWaterDialog) {
        AlertDialog(
            onDismissRequest = { showResetWaterDialog = false },
            title = { Text("¿Vaciar vasos de agua?") },
            text = { Text("El contador de hidratación de hoy volverá a 0 vasos en la app y en AWS DynamoDB.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetWater()
                        showResetWaterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Vaciar (0)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWaterDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
