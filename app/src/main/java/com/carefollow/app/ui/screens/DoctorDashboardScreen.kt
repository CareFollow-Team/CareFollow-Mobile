package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.PatientFilter
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState
import java.util.Locale

@Composable
fun DoctorDashboardScreen(
    state: CareFollowUiState,
    onReviewPatient: (String) -> Unit,
    onExploreAllPatients: () -> Unit,
    onAddPatient: () -> Unit,
    onOpenNewPrescription: () -> Unit,
    onOpenCohortReport: () -> Unit
) {
    val totalPatients = state.patients.size
    val activeCount = state.patients.count { it.filterTags.contains(PatientFilter.ACTIVE) }
    val reviewCount = state.patients.count { it.filterTags.contains(PatientFilter.REVIEW) || it.adherencePercent < 80 }
    val inactiveCount = state.patients.count { it.filterTags.contains(PatientFilter.INACTIVE) }
    val avgAdherence = if (totalPatients > 0) state.patients.map { it.adherencePercent }.average().toInt() else 0
    val avgWaterLiters = if (totalPatients > 0) state.patients.map { it.metaAgua * 0.25 }.average() else 0.0
    val avgWalkKm = if (totalPatients > 0) state.patients.map { it.metaCaminataKm }.average() else 0.0
    val allPatientsSorted = state.patients.sortedBy { it.adherencePercent }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header de contexto clínico
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SEGUIMIENTO EN TIEMPO REAL · AWS", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                StatusPill(
                    text = "Cohorte Activa T2D",
                    backgroundColor = SurfaceContainerHigh,
                    contentColor = Primary
                )
            }
            Text("Panel de Seguimiento Clínico", style = MaterialTheme.typography.headlineMedium, color = Primary)
            Text(
                text = "Monitoreo ambulatorio continuo y triaje proactivo de pacientes.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }

        // Grid 2x2 KPIs calculados desde AWS
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("$totalPatients", "Pacientes asignados", "En AWS", Secondary, SecondaryContainer.copy(alpha = 0.4f), Modifier.weight(1f))
                KpiCard("$activeCount", "Pacientes activos", if (totalPatients > 0) "${activeCount * 100 / totalPatients}% cohorte" else "0%", Secondary, SecondaryContainer.copy(alpha = 0.6f), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("$reviewCount", "Requieren seguimiento", "Triaje", OnTertiaryFixedVariant, TertiaryFixed.copy(alpha = 0.6f), Modifier.weight(1f))
                KpiCard("$inactiveCount", "Sin registros recientes", "Revisar", Primary, PrimaryFixed, Modifier.weight(1f))
            }
        }

        // Adherencia y Hábitos Comunitarios
        Text("Adherencia y Hábitos Comunitarios", style = MaterialTheme.typography.headlineSmall, color = Primary)
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Adherencia Farmacológica Global", style = MaterialTheme.typography.labelLarge, color = Primary)
                Text("$avgAdherence%", style = MaterialTheme.typography.headlineSmall, color = Secondary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (avgAdherence / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Secondary,
                trackColor = SurfaceContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Meta terapéutica: ≥ 85%", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                Text(
                    text = if (avgAdherence >= 85) "En rango objetivo" else "En seguimiento",
                    style = MaterialTheme.typography.labelSmall,
                    color = Secondary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Meta Hidratación", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("${String.format(Locale.US, "%.1f", avgWaterLiters)} L/día", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("Promedio de cohorte", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Meta Movilidad", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("${String.format(Locale.US, "%.1f", avgWalkKm)} km/día", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("Pauta aeróbica activa", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                }
            }
        }

        // Todos los pacientes registrados en AWS (ordenados por prioridad de seguimiento)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Seguimiento de Pacientes", style = MaterialTheme.typography.headlineSmall, color = Primary)
            StatusPill(text = "${allPatientsSorted.size} en AWS", backgroundColor = TertiaryFixed, contentColor = OnTertiaryFixed)
        }

        if (allPatientsSorted.isEmpty()) {
            CareFollowCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("No hay pacientes registrados en AWS", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                    Button(
                        onClick = onAddPatient,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Registrar primer paciente")
                    }
                }
            }
        } else {
            allPatientsSorted.forEach { patient ->
                CareFollowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(patient.initials, style = MaterialTheme.typography.labelLarge, color = OnPrimary)
                            }
                            Column {
                                Text(patient.name, style = MaterialTheme.typography.headlineSmall, color = Primary)
                                Text("${patient.age} años · ${patient.diagnosisSummary}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                        }
                        StatusPill(
                            text = patient.statusLabel,
                            backgroundColor = if (patient.adherencePercent < 80) TertiaryFixed else SecondaryContainer,
                            contentColor = if (patient.adherencePercent < 80) OnTertiaryFixed else OnSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceContainerLow)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Última glucemia", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text("${patient.latestGlucoseMgDl} mg/dL", style = MaterialTheme.typography.labelLarge, color = Primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Adherencia fármacos", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = "${patient.adherencePercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (patient.adherencePercent < 80) OnTertiaryFixedVariant else Secondary
                            )
                        }
                    }
                    if (patient.lastActivityLabel.isNotBlank() || patient.lastActivityDetail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SecondaryContainer.copy(alpha = 0.25f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Avance reciente: ${patient.lastActivityLabel.ifBlank { "Sincronizado" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Primary
                                )
                                if (patient.lastActivityDetail.isNotBlank()) {
                                    Text(
                                        text = patient.lastActivityDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (patient.triageAlert != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = TertiaryFixed.copy(alpha = 0.35f)) {
                            Text(
                                text = patient.triageAlert,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onReviewPatient(patient.id) },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer)
                    ) {
                        Text("Revisar paciente y avances")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Acciones Clínicas Rápidas
        Text("Acciones Clínicas Rápidas", style = MaterialTheme.typography.headlineSmall, color = Primary)
        Button(
            onClick = onExploreAllPatients,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.PersonSearch, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Explorar Lista Completa de Pacientes ($totalPatients)", style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = onAddPatient,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Registrar Nuevo Paciente en AWS", color = Primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CareFollowCard(modifier = Modifier.weight(1f)) {
                TextButton(onClick = onOpenNewPrescription, contentPadding = PaddingValues(0.dp)) {
                    Column {
                        Text("Nueva Pauta", style = MaterialTheme.typography.labelLarge, color = Primary)
                        Text("Ajustar dosis o meta", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                }
            }
            CareFollowCard(modifier = Modifier.weight(1f)) {
                TextButton(onClick = onOpenCohortReport, contentPadding = PaddingValues(0.dp)) {
                    Column {
                        Text("Informe Pre-consulta", style = MaterialTheme.typography.labelLarge, color = Primary)
                        Text("PDF semanal cohorte", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    value: String,
    label: String,
    badge: String,
    valueColor: Color,
    badgeBg: Color,
    modifier: Modifier = Modifier
) {
    CareFollowCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(text = badge, backgroundColor = badgeBg, contentColor = valueColor)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.headlineLarge, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
    }
}
