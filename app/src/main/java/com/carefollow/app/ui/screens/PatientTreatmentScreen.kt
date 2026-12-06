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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun PatientTreatmentScreen(
    state: CareFollowUiState,
    onOpenPreviousReport: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showProspectus by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = "Expediente #${state.selectedPatient.historyCode}")
                Text("Sincronizado con AWS", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            }
            Text("Mi Tratamiento", style = MaterialTheme.typography.headlineLarge, color = Primary)
            Text(
                text = "Pauta farmacológica, objetivos y citas con el ${state.doctorName} para ${state.patientName} (${state.patientAge} años).",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }

        // Banner Pauta Médica Oficial
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Primary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("PAUTA MÉDICA OFICIAL", style = MaterialTheme.typography.labelMedium, color = Primary)
                    Text(
                        text = "Establecida por Endocrinología. Cualquier ajuste de dosis o medicamento debe ser realizado directamente por tu médico tratante.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }

        // Medicamentos Activos
        val activeDrugs = state.prescribedDrugs.filter { it.active }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pauta Farmacológica", style = MaterialTheme.typography.headlineSmall, color = Primary)
            StatusPill(text = "${activeDrugs.size} Activos")
        }

        activeDrugs.forEach { drug ->
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text("${drug.name} ${drug.dosageMg} mg", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text(drug.drugClass, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                    StatusPill(text = "En curso")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Posología: 1 comprimido ${drug.frequencyPerDay}x al día (${drug.meals.joinToString(", ")})", style = MaterialTheme.typography.bodySmall, color = OnSurface)
                        Text("Pauta clínica: ${drug.instruction}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(drug.nextDoseLabel, style = MaterialTheme.typography.labelSmall, color = Secondary)
            }
        }

        FilledTonalButton(
            onClick = { showProspectus = true },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = Secondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Prospectos y recomendaciones de uso seguro")
        }

        // Metas Terapéuticas Acordadas
        Text("Metas Terapéuticas Acordadas", style = MaterialTheme.typography.headlineSmall, color = Primary)
        state.therapeuticGoals.forEach { goal ->
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(goal.title, style = MaterialTheme.typography.headlineSmall, color = Primary)
                    StatusPill(text = goal.tag)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(goal.targetLabel, style = MaterialTheme.typography.bodyLarge, color = Primary)
                Text(goal.subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }

        // Nota del Endocrino
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Text(state.doctorName, style = MaterialTheme.typography.labelLarge, color = Primary)
            Text("Especialista en Endocrinología y Nutrición", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLowest) {
                Text(
                    text = "\"${state.doctorNoteToPatient}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = OnSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Próxima Cita
        CareFollowCard {
            Text("CITA PRESENCIAL CONFIRMADA", style = MaterialTheme.typography.labelSmall, color = Secondary)
            Text("${state.selectedPatient.nextAppointmentLabel} · 10:30 hrs (${state.selectedPatient.nextAppointmentCountdown})", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Centro Médico San Rafael · Consulta 402", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onShowMessage("Cita agregada a la agenda (${state.selectedPatient.nextAppointmentLabel}, 10:30)") },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Secondary)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir a mi calendario")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = { onShowMessage("Solicitud enviada a la secretaría del Dr. Arrieta") },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.EditCalendar, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Solicitar reprogramación")
            }
        }

        // Última consulta
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Última Consulta: 15 de Julio de 2023", style = MaterialTheme.typography.labelLarge, color = Primary)
                    Text("Revisión semestral y ajuste de Empagliflozina.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                IconButton(onClick = onOpenPreviousReport) {
                    Icon(Icons.Default.Download, contentDescription = "Ver informe", tint = Primary)
                }
            }
        }

        // Urgencias 112
        CareFollowCard(containerColor = ErrorContainer.copy(alpha = 0.7f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Emergency, contentDescription = null, tint = ErrorColor)
                Column {
                    Text("Recordatorio de Urgencia Vital", style = MaterialTheme.typography.labelLarge, color = OnErrorContainer)
                    Text(
                        text = "En caso de mareo severo, desorientación o glucemia capilar < 55 mg/dL persistente, llama de inmediato al 112.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnErrorContainer
                    )
                }
            }
        }
    }

    if (showProspectus) {
        AlertDialog(
            onDismissRequest = { showProspectus = false },
            title = { Text("Información de Uso Seguro (AEMPS)") },
            text = {
                Text("Metformina 850 mg: tomar con comida para optimizar tolerancia digestiva.\nEmpagliflozina 10 mg: tomar por la mañana acompañado de hidratación adecuada.")
            },
            confirmButton = {
                TextButton(onClick = { showProspectus = false }) { Text("Cerrar") }
            }
        )
    }
}
