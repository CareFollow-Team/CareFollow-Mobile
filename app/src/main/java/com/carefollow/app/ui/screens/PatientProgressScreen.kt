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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.DoseStatus
import com.carefollow.app.ui.components.*
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState
import java.util.Locale

@Composable
fun PatientProgressScreen(
    state: CareFollowUiState,
    onBackToHome: () -> Unit,
    onSelectPeriod: (String) -> Unit,
    onDownloadWeeklyPdf: () -> Unit,
    onShareDigitalReport: () -> Unit
) {
    val firstName = state.patientName.substringBefore(" ").ifBlank { "Paciente" }
    val totalDoses = state.dailyDoses.size
    val takenDoses = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
    val omittedDoses = state.dailyDoses.count { it.status == DoseStatus.OMITTED }
    val medPercent = if (totalDoses > 0) (takenDoses * 100 / totalDoses) else state.selectedPatient.adherencePercent
    val dailyProgress = state.dailyProgressPercent

    // Datos reales de hidratación (historial pasado en AWS + vasos de hoy)
    val pastHistoryDays = state.historyDays.filter { !it.isFuture && !it.isToday }.takeLast(6)
    val hydrationGlasses = pastHistoryDays.map { it.glassesTaken } + state.waterGlasses
    val hydrationLiters = hydrationGlasses.map { it * 0.25f }
    val hydrationLabels = pastHistoryDays.map { it.dayShort.ifBlank { it.dayNumber.toString() } } + "Hoy"
    val avgGlasses = if (hydrationGlasses.isNotEmpty()) hydrationGlasses.average() else 0.0
    val targetLiters = (state.waterTargetGlasses * 0.25f).coerceAtLeast(0.5f)

    // Datos reales de glucemia desde AWS DynamoDB
    val glucoseChronological = state.glucoseHistory.reversed()
    val avgGlucose = if (glucoseChronological.isNotEmpty()) {
        glucoseChronological.map { it.valueMgDl }.average().toInt()
    } else 0
    val inRangeGlucose = glucoseChronological.count { it.valueMgDl in 70..130 }

    val nextAppointment = state.selectedPatient.nextAppointmentLabel.ifBlank { "Por definir" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Botón visible para regresar a la pantalla principal del paciente
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBackToHome,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver al Inicio",
                    tint = Primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Volver al Inicio",
                    style = MaterialTheme.typography.labelLarge,
                    color = Primary
                )
            }
            StatusPill(
                text = "Datos en vivo · AWS",
                backgroundColor = SecondaryContainer,
                contentColor = OnSecondaryContainer
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("PANEL CLÍNICO PERSONAL", style = MaterialTheme.typography.labelSmall, color = Secondary)
            Text("Mi Progreso", style = MaterialTheme.typography.headlineLarge, color = Primary)
            Text(
                text = "Evolución real de tus mediciones guardadas en AWS y acordadas con el ${state.doctorName}.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }

        // Segmented Control
        Surface(
            shape = CircleShape,
            color = SurfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("7 días", "30 días", "Mes actual").forEach { period ->
                    val active = state.progressPeriod == period
                    Surface(
                        onClick = { onSelectPeriod(period) },
                        shape = CircleShape,
                        color = if (active) SurfaceContainerLowest else SurfaceContainer,
                        shadowElevation = if (active) 1.dp else 0.dp,
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Primary else OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Banner Resumen Real del Día
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "Cumplimiento hoy: $dailyProgress%",
                    icon = Icons.Default.Verified,
                    backgroundColor = if (dailyProgress >= 75) SecondaryContainer else TertiaryFixed,
                    contentColor = if (dailyProgress >= 75) OnSecondaryContainer else OnTertiaryFixed
                )
                Text(state.progressPeriod, style = MaterialTheme.typography.labelSmall, color = Secondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when {
                    dailyProgress >= 80 -> "¡Excelente avance, $firstName!"
                    dailyProgress > 0 -> "Progreso en marcha, $firstName"
                    else -> "Registra tus hábitos de hoy, $firstName"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = Primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Medicación: $takenDoses/$totalDoses tomas · Agua: ${state.waterGlasses}/${state.waterTargetGlasses} vasos · Actividad: ${String.format(Locale.US, "%.1f", state.walkDistanceKm)}/${String.format(Locale.US, "%.1f", state.walkTargetKm)} km.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }

        // Card 1: Adherencia a Medicación (100% real desde AWS)
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TRATAMIENTO DIARIO", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    Text("Toma de Medicación", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (totalDoses > 0) "$medPercent%" else "--",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (medPercent >= 80) Secondary else Primary
                    )
                    Text(
                        text = if (totalDoses > 0) "$takenDoses de $totalDoses tomas hoy" else "Sin pauta activa",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (state.dailyDoses.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No tienes medicamentos registrados todavía. Cuando tu médico te asigne una pauta, aparecerá aquí tu cumplimiento diario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                LinearProgressIndicator(
                    progress = { (medPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                    color = Secondary,
                    trackColor = SurfaceContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.dailyDoses.forEach { dose ->
                        val pillBg = when (dose.status) {
                            DoseStatus.TAKEN -> SecondaryContainer
                            DoseStatus.OMITTED -> ErrorContainer
                            DoseStatus.PENDING -> TertiaryFixed
                        }
                        val pillFg = when (dose.status) {
                            DoseStatus.TAKEN -> OnSecondaryContainer
                            DoseStatus.OMITTED -> ErrorColor
                            DoseStatus.PENDING -> OnTertiaryFixed
                        }
                        val statusText = when (dose.status) {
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
                                            text = "Motivo: ${dose.omitReason}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ErrorColor
                                        )
                                    }
                                }
                                StatusPill(text = statusText, backgroundColor = pillBg, contentColor = pillFg)
                            }
                        }
                    }
                }
                if (omittedDoses > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$omittedDoses toma(s) omitida(s) registrada(s) hoy.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorColor
                    )
                }
            }
        }

        // Card 2: Hidratación Diaria (100% real desde AWS)
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("HIDRATACIÓN", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    Text("Vasos de Agua", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", avgGlasses)} vasos/día",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Primary
                    )
                    Text(
                        text = "Hoy: ${state.waterGlasses}/${state.waterTargetGlasses} vasos",
                        style = MaterialTheme.typography.labelSmall,
                        color = Secondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HydrationBarChartCanvas(
                litersPerDay = hydrationLiters,
                labels = hydrationLabels,
                targetLiters = targetLiters
            )
        }

        // Card 3: Actividad Física Real de Hoy
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MOVILIDAD DIARIA", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    Text("Actividad Física", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", state.walkDistanceKm)} km",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Primary
                    )
                    Text(
                        text = "Meta: ${String.format(Locale.US, "%.1f", state.walkTargetKm)} km · ${state.walkMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (state.walkDistanceKm.toFloat() / state.walkTargetKm.toFloat().coerceAtLeast(0.5f)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Primary,
                trackColor = SurfaceContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (state.activitySessions.isEmpty()) {
                    "Sin sesiones de actividad registradas hoy en AWS."
                } else {
                    "${state.activitySessions.size} sesión(es) registrada(s) hoy: " +
                        state.activitySessions.joinToString(", ") { "${it.title} (${it.durationMinutes} min)" }
                },
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }

        // Card 4: Glucemia Capilar (100% real desde AWS)
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("GLUCEMIA CAPILAR", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    Text("Rango en Sangre", style = MaterialTheme.typography.headlineSmall, color = Primary)
                }
                Text(
                    text = if (avgGlucose > 0) "$avgGlucose mg/dL" else "Sin lecturas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (glucoseChronological.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no tienes mediciones de glucemia registradas en AWS. Agrega una lectura desde la pestaña Registrar para visualizar tu gráfica.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                val values = glucoseChronological.map { it.valueMgDl }
                val chartValues = if (values.size >= 2) values else listOf(values.first(), values.first())
                val chartLabels = if (values.size >= 2) {
                    glucoseChronological.map { it.timestampLabel.take(6) }
                } else {
                    listOf("Inicio", glucoseChronological.first().timestampLabel.take(6))
                }
                val postValues = glucoseChronological.map { reading ->
                    if (reading.contextLabel.contains("Despu", ignoreCase = true) ||
                        reading.contextLabel.contains("Post", ignoreCase = true)
                    ) reading.valueMgDl else null
                }.let { list ->
                    if (list.size >= 2) list else listOf(null, list.first())
                }

                GlucoseLineChartCanvas(
                    fastingValues = chartValues,
                    postprandialValues = postValues,
                    labels = chartLabels
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "$inRangeGlucose de ${glucoseChronological.size} mediciones dentro de rango (70 - 130 mg/dL). Promedio real calculado desde AWS DynamoDB.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Card 5: Próxima consulta y Descarga PDF
        CareFollowCard(containerColor = PrimaryContainer) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PRÓXIMA CONSULTA", style = MaterialTheme.typography.labelSmall, color = SecondaryFixed)
                    Text(state.doctorName, style = MaterialTheme.typography.headlineSmall, color = OnPrimary)
                }
                StatusPill(
                    text = nextAppointment,
                    backgroundColor = OnPrimary.copy(alpha = 0.16f),
                    contentColor = OnPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tu registro real en AWS (medicación $medPercent%, ${state.waterGlasses} vasos de agua hoy y ${glucoseChronological.size} lecturas de glucemia) está listo para revisión médica.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnPrimary.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDownloadWeeklyPdf,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Secondary)
            ) {
                Icon(Icons.Default.DownloadForOffline, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Descargar informe semanal en PDF", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onShareDigitalReport,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = OnPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compartir reporte digital por mensaje", color = OnPrimary)
            }
        }
    }
}
