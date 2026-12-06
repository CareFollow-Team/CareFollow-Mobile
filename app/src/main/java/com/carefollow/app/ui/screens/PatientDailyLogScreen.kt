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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.ActivityCategory
import com.carefollow.app.model.DoseStatus
import com.carefollow.app.model.GlucoseContext
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState
import java.util.Locale

@Composable
fun PatientDailyLogScreen(
    state: CareFollowUiState,
    onAddWater: () -> Unit,
    onRemoveWater: () -> Unit,
    onResetWater: () -> Unit,
    onConfirmDose: (String) -> Unit,
    onOmitDose: (String, String) -> Unit,
    onUndoDose: (String) -> Unit,
    onSelectActivityCategory: (ActivityCategory) -> Unit,
    onAddQuickActivity: (Int) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onClearActivities: () -> Unit,
    onSelectGlucoseContext: (GlucoseContext) -> Unit,
    onAdjustGlucose: (Int) -> Unit,
    onSaveGlucose: () -> Unit,
    onDeleteGlucose: (String) -> Unit,
    onClearGlucose: () -> Unit,
    onSyncDailyLog: () -> Unit
) {
    var omitDialogDoseId by remember { mutableStateOf<String?>(null) }
    var omitReason by remember { mutableStateOf("Olvido puntual / fuera de casa") }
    var confirmClearType by remember { mutableStateOf<String?>(null) }
    var pendingDeleteActivityId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteGlucoseId by remember { mutableStateOf<String?>(null) }

    val waterTargetSafe = state.waterTargetGlasses.coerceAtLeast(1)
    val waterTargetLiters = String.format(Locale.US, "%.1f", waterTargetSafe * 0.25)
    val walkTargetSafe = if (state.walkTargetKm > 0.0) state.walkTargetKm else 5.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CAREFOLLOW · REGISTRO DE SALUD", style = MaterialTheme.typography.labelSmall, color = Secondary)
                Text("Registro Diario", style = MaterialTheme.typography.headlineLarge, color = Primary)
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(text = "${state.patientName} (${state.patientAge} a)", icon = Icons.Default.Verified)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Conectado a AWS", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }

        // 4 Mini-indicadores
        CareFollowCard {
            val completedBlocks = listOf(
                state.waterGlasses > 0,
                state.walkMinutes > 0,
                state.dailyDoses.any { it.status == DoseStatus.TAKEN },
                state.glucoseHistory.isNotEmpty()
            ).count { it }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Resumen General de Hoy", style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                StatusPill(text = "$completedBlocks de 4 al día")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStatBox(
                    title = "Hidratación",
                    value = "${state.waterGlasses}/$waterTargetSafe vasos",
                    badge = "${((state.waterGlasses.toFloat() / waterTargetSafe) * 100).toInt()}%",
                    modifier = Modifier.weight(1f)
                )
                MiniStatBox(
                    title = "Actividad",
                    value = "${String.format(Locale.US, "%.1f", state.walkDistanceKm)} km · ${state.walkMinutes}m",
                    badge = "${((state.walkDistanceKm / walkTargetSafe) * 100).toInt().coerceAtMost(100)}%",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            val takenCount = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStatBox(
                    title = "Medicación",
                    value = "$takenCount/${state.dailyDoses.size} tomadas",
                    badge = "${(takenCount * 100 / state.dailyDoses.size.coerceAtLeast(1))}%",
                    modifier = Modifier.weight(1f)
                )
                val latestGl = state.glucoseHistory.firstOrNull()?.valueMgDl
                MiniStatBox(
                    title = "Última Glucosa",
                    value = if (latestGl != null) "$latestGl mg/dL" else "Sin datos",
                    badge = if (latestGl != null) "Registrada" else "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bloque Medicación
        CareFollowCard {
            val takenCount = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Medicación Prescrita", style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                    Text("Pauta fijada por el ${state.doctorName}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                StatusPill(
                    text = "$takenCount/${state.dailyDoses.size}",
                    backgroundColor = TertiaryFixed,
                    contentColor = OnTertiaryFixedVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.dailyDoses.forEach { dose ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (dose.status == DoseStatus.PENDING) SurfaceContainer else SurfaceContainerLow
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dose.name, style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                                    Text(dose.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                                }
                                when (dose.status) {
                                    DoseStatus.TAKEN -> StatusPill(text = "Tomada", icon = Icons.Default.CheckCircle)
                                    DoseStatus.PENDING -> StatusPill(text = "Pendiente", backgroundColor = TertiaryFixed, contentColor = OnTertiaryFixedVariant)
                                    DoseStatus.OMITTED -> StatusPill(text = "Omitida", backgroundColor = SurfaceContainerHigh, contentColor = Outline)
                                }
                            }
                            if (dose.status == DoseStatus.PENDING) {
                                Button(
                                    onClick = { onConfirmDose(dose.id) },
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                                ) {
                                    Icon(Icons.Default.DoneAll, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("✓ Marcar como Tomada", style = MaterialTheme.typography.labelLarge)
                                }
                                TextButton(
                                    onClick = { omitDialogDoseId = dose.id },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Omitir toma con motivo clínico", color = Outline)
                                }
                            } else {
                                TextButton(
                                    onClick = { onUndoDose(dose.id) },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.Undo, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Deshacer registro", color = ErrorColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bloque Hidratación
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Consumo de Agua", style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                    Text("Objetivo diario: $waterTargetLiters L fijado por endocrinólogo", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                StatusPill(text = "${((state.waterGlasses.toFloat() / waterTargetSafe) * 100).toInt()}%")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${state.waterGlasses}", style = MaterialTheme.typography.displayLarge, color = Primary)
                    Text("de $waterTargetSafe vasos", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceVariant)
                }
                Text(
                    text = "${String.format(Locale.US, "%.2f", state.waterGlasses * 0.25)} L / $waterTargetLiters L",
                    style = MaterialTheme.typography.labelLarge,
                    color = Secondary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(waterTargetSafe.coerceAtMost(10)) { idx ->
                    val filled = idx < state.waterGlasses
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (filled) Secondary else SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = null,
                            tint = if (filled) OnSecondary else Outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAddWater,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+1 vaso (250 ml)")
                }
                FilledTonalButton(
                    onClick = onRemoveWater,
                    enabled = state.waterGlasses > 0,
                    modifier = Modifier.height(52.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Quitar")
                }
            }
            if (state.waterGlasses > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { confirmClearType = "water" }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vaciar todos los vasos (0)", color = ErrorColor)
                    }
                }
            }
        }

        // Bloque Actividad Física
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Actividad Física", style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                    Text("Movilidad recomendada para control glucémico", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Text("${state.walkMinutes} min", style = MaterialTheme.typography.labelLarge, color = Secondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val categories = ActivityCategory.entries
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(2).forEach { cat ->
                        val active = state.selectedActivityCategory == cat
                        Surface(
                            onClick = { onSelectActivityCategory(cat) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) Primary else SurfaceContainer,
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) OnPrimary else OnSurface
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(2).forEach { cat ->
                        val active = state.selectedActivityCategory == cat
                        Surface(
                            onClick = { onSelectActivityCategory(cat) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) Primary else SurfaceContainer,
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) OnPrimary else OnSurface
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Añadir duración rápida:", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onAddQuickActivity(15) }, shape = CircleShape) { Text("+15 min") }
                    FilledTonalButton(onClick = { onAddQuickActivity(30) }, shape = CircleShape) { Text("+30 min") }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (state.activitySessions.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sesiones registradas hoy", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                    TextButton(onClick = { confirmClearType = "activities" }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vaciar todo", style = MaterialTheme.typography.labelSmall, color = ErrorColor)
                    }
                }
            }
            state.activitySessions.take(5).forEach { session ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.title, style = MaterialTheme.typography.bodySmall, color = OnSurface)
                            Text(
                                text = if (session.distanceKm != null) "${session.distanceKm} km (${session.durationMinutes} min)" else "${session.durationMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { pendingDeleteActivityId = session.id },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar actividad",
                                tint = ErrorColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bloque Glucemia Capilar
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Glucemia Capilar", style = MaterialTheme.typography.headlineSmall, color = OnSurface)
                    Text("Autocontrol glucémico ambulatorio", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                StatusPill(text = "Opcional", backgroundColor = SurfaceContainerHigh, contentColor = OnSurface)
            }
            Spacer(modifier = Modifier.height(12.dp))
            val contexts = GlucoseContext.entries
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                contexts.take(2).forEach { ctx ->
                    val selected = state.selectedGlucoseContext == ctx
                    Surface(
                        onClick = { onSelectGlucoseContext(ctx) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Primary else SurfaceContainer,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(ctx.label, style = MaterialTheme.typography.labelMedium, color = if (selected) OnPrimary else OnSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                contexts.drop(2).forEach { ctx ->
                    val selected = state.selectedGlucoseContext == ctx
                    Surface(
                        onClick = { onSelectGlucoseContext(ctx) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Primary else SurfaceContainer,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(ctx.label, style = MaterialTheme.typography.labelMedium, color = if (selected) OnPrimary else OnSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { onAdjustGlucose(-1) },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceContainerHigh,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("-", style = MaterialTheme.typography.headlineLarge, color = OnSurface)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${state.pendingGlucoseValue}", style = MaterialTheme.typography.headlineLarge, color = Primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("mg/dL", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                    }
                }
                Surface(
                    onClick = { onAdjustGlucose(1) },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceContainerHigh,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", style = MaterialTheme.typography.headlineLarge, color = OnSurface)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onSaveGlucose,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Guardar Registro de Glucemia")
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (state.glucoseHistory.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lecturas guardadas", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                    TextButton(onClick = { confirmClearType = "glucose" }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vaciar lecturas", style = MaterialTheme.typography.labelSmall, color = ErrorColor)
                    }
                }
            }
            state.glucoseHistory.take(5).forEach { reading ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${reading.timestampLabel} · ${reading.contextLabel}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            Text("${reading.valueMgDl} mg/dL", style = MaterialTheme.typography.labelLarge, color = Primary)
                        }
                        IconButton(
                            onClick = { pendingDeleteGlucoseId = reading.id },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar lectura de glucemia",
                                tint = ErrorColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Guardar y Sincronizar Todo
        Button(
            onClick = onSyncDailyLog,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Icon(Icons.Default.CloudDone, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar y Sincronizar Registro Diario", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (omitDialogDoseId != null) {
        AlertDialog(
            onDismissRequest = { omitDialogDoseId = null },
            title = { Text("Omitir toma con motivo clínico") },
            text = {
                OutlinedTextField(
                    value = omitReason,
                    onValueChange = { omitReason = it },
                    label = { Text("Motivo (ej. malestar o ayuno)") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onOmitDose(omitDialogDoseId!!, omitReason)
                    omitDialogDoseId = null
                }) {
                    Text("Registrar omisión")
                }
            },
            dismissButton = {
                TextButton(onClick = { omitDialogDoseId = null }) { Text("Cancelar") }
            }
        )
    }

    if (confirmClearType != null) {
        val (title, body) = when (confirmClearType) {
            "water" -> "¿Vaciar todos los vasos de agua?" to "Se reiniciará tu hidratación del día a 0 vasos en AWS DynamoDB."
            "activities" -> "¿Vaciar todas las actividades?" to "Se eliminarán las sesiones registradas hoy y los minutos/km volverán a 0 en AWS DynamoDB."
            else -> "¿Vaciar todas las glucemias?" to "Se eliminarán todas las lecturas de glucemia guardadas en AWS DynamoDB."
        }
        AlertDialog(
            onDismissRequest = { confirmClearType = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = {
                Button(
                    onClick = {
                        when (confirmClearType) {
                            "water" -> onResetWater()
                            "activities" -> onClearActivities()
                            "glucose" -> onClearGlucose()
                        }
                        confirmClearType = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, vaciar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearType = null }) { Text("Cancelar") }
            }
        )
    }

    if (pendingDeleteActivityId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteActivityId = null },
            title = { Text("¿Eliminar actividad?") },
            text = { Text("¿Seguro que deseas eliminar esta sesión de actividad física de AWS DynamoDB?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteActivity(pendingDeleteActivityId!!)
                        pendingDeleteActivityId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteActivityId = null }) { Text("Cancelar") }
            }
        )
    }

    if (pendingDeleteGlucoseId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteGlucoseId = null },
            title = { Text("¿Eliminar lectura de glucemia?") },
            text = { Text("¿Seguro que deseas borrar esta medición de glucemia de AWS DynamoDB?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGlucose(pendingDeleteGlucoseId!!)
                        pendingDeleteGlucoseId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteGlucoseId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MiniStatBox(
    title: String,
    value: String,
    badge: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                StatusPill(text = badge)
            }
            Text(value, style = MaterialTheme.typography.labelLarge, color = Primary)
        }
    }
}
