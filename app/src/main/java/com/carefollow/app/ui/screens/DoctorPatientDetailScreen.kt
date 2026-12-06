package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.DoseStatus
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.GlucoseLineChartCanvas
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState
import java.util.Locale

@Composable
fun DoctorPatientDetailScreen(
    state: CareFollowUiState,
    onBackToPatients: () -> Unit,
    onEditPatient: (String) -> Unit,
    onDeletePatient: (String) -> Unit,
    onSelectPeriod: (String) -> Unit,
    onSaveNote: (String) -> Unit,
    onUpdateGoal: (String, String) -> Unit,
    onOpenReportPreview: () -> Unit,
    onOpenAdjustMedication: () -> Unit
) {
    val patient = state.selectedPatient
    var noteDraft by remember { mutableStateOf("") }
    var editingGoalId by remember { mutableStateOf<String?>(null) }
    var editingGoalText by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val waterLiters = String.format(Locale.US, "%.1f", state.waterGlasses * 0.25)
    val waterTargetLiters = String.format(Locale.US, "%.1f", state.waterTargetGlasses * 0.25)
    val walkKmStr = String.format(Locale.US, "%.1f", state.walkDistanceKm)
    val walkTargetStr = String.format(Locale.US, "%.1f", state.walkTargetKm)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sub-header contextual
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToPatients) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pacientes", color = Primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onEditPatient(patient.id) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar datos del paciente", tint = Primary)
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar paciente", tint = ErrorColor)
                }
                IconButton(onClick = onOpenReportPreview) {
                    Icon(Icons.Default.Download, contentDescription = "Descargar reporte PDF", tint = Secondary)
                }
            }
        }

        // Identificación del paciente
        CareFollowCard {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(patient.initials, style = MaterialTheme.typography.headlineMedium, color = OnSecondaryContainer)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(patient.name, style = MaterialTheme.typography.headlineMedium, color = Primary)
                    StatusPill(text = patient.statusLabel)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${patient.age} años · ${patient.historyCode} · ${patient.diagnosisSummary}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ESQUEMA TERAPÉUTICO ACTUAL", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    val activeSummary = state.prescribedDrugs.filter { it.active }
                        .joinToString(" + ") { "${it.name} ${it.dosageMg}mg" }
                        .ifBlank { "Sin medicación registrada" }
                    Text(activeSummary, style = MaterialTheme.typography.bodySmall, color = Primary)
                    Text("Próxima cita presencial: ${patient.nextAppointmentLabel} (${patient.nextAppointmentCountdown})", style = MaterialTheme.typography.labelSmall, color = Secondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onEditPatient(patient.id) },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Editar datos", color = Primary, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Eliminar", color = ErrorColor, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Selector temporal
        Surface(shape = RoundedCornerShape(14.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("7 días", "30 días").forEach { period ->
                    val active = state.doctorDetailPeriod == period
                    Surface(
                        onClick = { onSelectPeriod(period) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) SurfaceContainerLowest else SurfaceContainerLow,
                        shadowElevation = if (active) 1.dp else 0.dp,
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(period, style = MaterialTheme.typography.labelMedium, color = if (active) Primary else OnSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Resumen Clínico 2x2 (datos dinámicos desde AWS)
        val takenDosesCount = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
        val totalDosesCount = state.dailyDoses.size
        val liveAdherencePercent = if (totalDosesCount > 0) (takenDosesCount * 100 / totalDosesCount) else patient.adherencePercent

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailStatCard("Adherencia", "$liveAdherencePercent%", if (totalDosesCount > 0) "$takenDosesCount/$totalDosesCount tomas hoy" else "Objetivo: ≥85%", Modifier.weight(1f))
                DetailStatCard("Hidratación", "$waterLiters L/día", "${state.waterGlasses}/${state.waterTargetGlasses} vasos ($waterTargetLiters L)", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailStatCard("Caminata", "$walkKmStr km/día", "Objetivo: $walkTargetStr km/día", Modifier.weight(1f))
                DetailStatCard("Ejercicio hoy", "${state.walkMinutes} min", "HbA1c: ${patient.hbA1c}", Modifier.weight(1f))
            }
        }

        // Seguimiento Diario del Paciente (Avances en vivo desde AWS)
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("REGISTRO DIARIO EN AWS", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    Text("Avances del Paciente Hoy", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                StatusPill(
                    text = if (totalDosesCount > 0) "$takenDosesCount/$totalDosesCount tomas" else "Sin pauta",
                    backgroundColor = if (totalDosesCount > 0 && takenDosesCount == totalDosesCount) SecondaryContainer else TertiaryFixed,
                    contentColor = if (totalDosesCount > 0 && takenDosesCount == totalDosesCount) OnSecondaryContainer else OnTertiaryFixed
                )
            }
            if (patient.lastActivityLabel.isNotBlank() || patient.lastActivityDetail.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SecondaryContainer.copy(alpha = 0.25f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Última sincronización: ${patient.lastActivityLabel.ifBlank { "Actualizado" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Primary
                        )
                        if (patient.lastActivityDetail.isNotBlank()) {
                            Text(patient.lastActivityDetail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Medicación prescrita (estado hoy)", style = MaterialTheme.typography.labelLarge, color = Primary)
            Spacer(modifier = Modifier.height(6.dp))
            if (state.dailyDoses.isEmpty()) {
                Text(
                    text = "No hay medicamentos activos asignados. Usa 'Ajustar Pauta Farmacológica' para prescribir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.dailyDoses.forEach { dose ->
                        val bg = when (dose.status) {
                            DoseStatus.TAKEN -> SecondaryContainer
                            DoseStatus.OMITTED -> ErrorContainer
                            DoseStatus.PENDING -> TertiaryFixed
                        }
                        val fg = when (dose.status) {
                            DoseStatus.TAKEN -> OnSecondaryContainer
                            DoseStatus.OMITTED -> ErrorColor
                            DoseStatus.PENDING -> OnTertiaryFixed
                        }
                        val label = when (dose.status) {
                            DoseStatus.TAKEN -> "Tomada ✓"
                            DoseStatus.OMITTED -> "Omitida"
                            DoseStatus.PENDING -> "Pendiente"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dose.name, style = MaterialTheme.typography.labelLarge, color = Primary)
                                    Text(dose.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                                    if (dose.status == DoseStatus.OMITTED && !dose.omitReason.isNullOrBlank()) {
                                        Text(
                                            text = "Motivo de omisión: ${dose.omitReason}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ErrorColor
                                        )
                                    }
                                }
                                StatusPill(text = label, backgroundColor = bg, contentColor = fg)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SurfaceContainer)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Actividades físicas registradas hoy", style = MaterialTheme.typography.labelLarge, color = Primary)
            Spacer(modifier = Modifier.height(6.dp))
            if (state.activitySessions.isEmpty()) {
                Text("Sin sesiones de actividad registradas hoy.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.activitySessions.forEach { session ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceContainerLow)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(session.title, style = MaterialTheme.typography.bodySmall, color = Primary)
                            val detail = if (session.distanceKm != null && session.distanceKm > 0.0) {
                                "${session.durationMinutes} min · ${session.distanceKm} km"
                            } else {
                                "${session.durationMinutes} min"
                            }
                            Text(detail, style = MaterialTheme.typography.labelMedium, color = Secondary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SurfaceContainer)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Últimas glucemias reportadas", style = MaterialTheme.typography.labelLarge, color = Primary)
            Spacer(modifier = Modifier.height(6.dp))
            if (state.glucoseHistory.isEmpty()) {
                Text("Sin lecturas de glucemia registradas en AWS.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.glucoseHistory.take(4).forEach { reading ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceContainerLow)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(reading.contextLabel, style = MaterialTheme.typography.bodySmall, color = Primary)
                                Text(reading.timestampLabel, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                            Text(
                                text = "${reading.valueMgDl} mg/dL",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (reading.valueMgDl in 70..130) Secondary else ErrorColor
                            )
                        }
                    }
                }
            }
        }

        // Curva de Glucemia Capilar
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Evolución de Glucemia Capilar", style = MaterialTheme.typography.headlineSmall, color = Primary)
                StatusPill(text = "mg/dL", backgroundColor = SurfaceContainer, contentColor = OnSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (state.glucoseHistory.isEmpty()) {
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Este paciente aún no ha registrado lecturas de glucemia capilar en AWS DynamoDB.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                val chronological = state.glucoseHistory.reversed()
                val glucoseValues = chronological.map { it.valueMgDl }
                val fastingChart = if (glucoseValues.size >= 2) glucoseValues else listOf(glucoseValues.first(), glucoseValues.first())
                val postChart = chronological.map { reading ->
                    if (reading.contextLabel.contains("Despu", ignoreCase = true) ||
                        reading.contextLabel.contains("Post", ignoreCase = true)
                    ) reading.valueMgDl else null
                }.let { list -> if (list.size >= 2) list else listOf(null, list.first()) }
                val labelsChart = if (glucoseValues.size >= 2) {
                    chronological.map { it.timestampLabel.take(5) }
                } else {
                    listOf("Base", chronological.first().timestampLabel.take(5))
                }
                GlucoseLineChartCanvas(
                    fastingValues = fastingChart,
                    postprandialValues = postChart,
                    labels = labelsChart
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Lecturas registradas en AWS DynamoDB: ${state.glucoseHistory.size} · Última: ${state.glucoseHistory.first().valueMgDl} mg/dL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Notas Clínicas y Evolución
        CareFollowCard {
            Text("Notas Clínicas y Evolución", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (state.doctorNoteToPatient.isNotBlank()) "\"${state.doctorNoteToPatient}\"" else "Sin observaciones médicas registradas aún.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text("Añadir nueva indicación o pauta para ${patient.name}") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    onSaveNote(noteDraft)
                    noteDraft = ""
                },
                modifier = Modifier.align(Alignment.End).height(46.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Secondary)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Guardar Observación")
            }
        }

        // Metas Terapéuticas Compartidas
        CareFollowCard {
            Text("Metas Terapéuticas Compartidas", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(8.dp))
            state.therapeuticGoals.take(3).forEach { goal ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(goal.title, style = MaterialTheme.typography.labelLarge, color = Primary)
                        Text(goal.targetLabel, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                    TextButton(onClick = {
                        editingGoalId = goal.id
                        editingGoalText = goal.targetLabel
                    }) {
                        Text("Editar", color = Secondary)
                    }
                }
                HorizontalDivider(color = SurfaceContainer)
            }
        }

        // CTAs de pie de página
        Button(
            onClick = onOpenReportPreview,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Preparar Ficha de Consulta (${patient.nextAppointmentLabel})", style = MaterialTheme.typography.labelLarge)
        }

        FilledTonalButton(
            onClick = onOpenAdjustMedication,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = Primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ajustar Pauta Farmacológica", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (editingGoalId != null) {
        AlertDialog(
            onDismissRequest = { editingGoalId = null },
            title = { Text("Editar Meta Terapéutica") },
            text = {
                OutlinedTextField(
                    value = editingGoalText,
                    onValueChange = { editingGoalText = it },
                    label = { Text("Objetivo acordado") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateGoal(editingGoalId!!, editingGoalText)
                    editingGoalId = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editingGoalId = null }) { Text("Cancelar") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("¿Eliminar paciente?") },
            text = {
                Text("¿Seguro que deseas eliminar a ${patient.name} (${patient.historyCode}) y todos sus datos de AWS DynamoDB?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeletePatient(patient.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DetailStatCard(title: String, value: String, target: String, modifier: Modifier = Modifier) {
    CareFollowCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Primary)
        Text(target, style = MaterialTheme.typography.labelSmall, color = Secondary)
    }
}
