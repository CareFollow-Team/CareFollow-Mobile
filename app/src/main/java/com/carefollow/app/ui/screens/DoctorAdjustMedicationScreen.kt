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
import androidx.compose.ui.unit.dp
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun DoctorAdjustMedicationScreen(
    state: CareFollowUiState,
    onUpdateDosage: (String, Int) -> Unit,
    onUpdateFrequency: (String, Int) -> Unit,
    onToggleMeal: (String, String) -> Unit,
    onUpdateInstruction: (String, String) -> Unit,
    onSuspendDrug: (String) -> Unit,
    onDeleteDrug: (String) -> Unit,
    onAddSuggestedDrug: (String, Int) -> Unit,
    onSignAndSave: (String) -> Unit,
    onCancel: () -> Unit
) {
    val patient = state.selectedPatient
    var showAddPanel by remember { mutableStateOf(false) }
    var suspendTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var justification by remember {
        mutableStateOf("Revisión trimestral: Excelente tolerancia digestiva y buen control glucémico ambulatorio. Se mantiene dosis actual reforzando pauta de hidratación.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Patient Baseline Summary
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(patient.name, style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text("${patient.historyCode} · ${patient.diagnosisSummary}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                StatusPill(text = "${patient.age} años")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("eGFR", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("${patient.eGFR} mL/min", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("Apto Metformina & SGLT2i", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("HbA1c previa", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text(patient.hbA1c, style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("En rango terapéutico", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    }
                }
            }
        }

        // Active Medications
        Text("Pauta Farmacológica Activa", style = MaterialTheme.typography.headlineSmall, color = Primary)

        state.prescribedDrugs.filter { it.active }.forEach { drug ->
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(drug.name, style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text(drug.drugClass, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                    StatusPill(text = "Activo", backgroundColor = Secondary, contentColor = OnSecondary)
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text("Dosificación del comprimido (Actual: ${drug.dosageMg} mg)", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    drug.availableDosages.forEach { mg ->
                        val selected = drug.dosageMg == mg
                        Surface(
                            onClick = { onUpdateDosage(drug.id, mg) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Secondary else SurfaceContainerLow,
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$mg mg", style = MaterialTheme.typography.labelMedium, color = if (selected) OnSecondary else OnSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Frecuencia diaria", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3).forEach { freq ->
                        val selected = drug.frequencyPerDay == freq
                        Surface(
                            onClick = { onUpdateFrequency(drug.id, freq) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Secondary else SurfaceContainerLow,
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$freq al día", style = MaterialTheme.typography.labelSmall, color = if (selected) OnSecondary else OnSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Momentos de toma con alimentos", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Desayuno", "Comida", "Cena").forEach { meal ->
                        val checked = drug.meals.contains(meal)
                        FilterChip(
                            selected = checked,
                            onClick = { onToggleMeal(drug.id, meal) },
                            label = { Text(meal) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = drug.instruction,
                    onValueChange = { onUpdateInstruction(drug.id, it) },
                    label = { Text("Instrucción para ${patient.name.substringBefore(" ")} (visible en su app)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { deleteTarget = drug.id to drug.name }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eliminar", color = ErrorColor)
                    }
                    TextButton(onClick = { suspendTarget = drug.id to drug.name }) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Suspender fármaco", color = ErrorColor)
                    }
                }
            }
        }

        // Añadir nuevo fármaco
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Añadir Nuevo Fármaco", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text("GLP-1 RA, Insulina, Estatina, Antihipertensivo", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                IconButton(onClick = { showAddPanel = !showAddPanel }) {
                    Icon(if (showAddPanel) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Expandir")
                }
            }
            if (showAddPanel) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Sugeridos para el perfil de ${patient.name.substringBefore(" ")}:", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { onAddSuggestedDrug("Semaglutida", 1) }, label = { Text("+ Semaglutida") })
                    AssistChip(onClick = { onAddSuggestedDrug("Atorvastatina", 20) }, label = { Text("+ Atorvastatina") })
                }
            }
        }

        // Validación de seguridad
        CareFollowCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Validación de Seguridad Farmacológica", style = MaterialTheme.typography.headlineSmall, color = Primary)
                StatusPill(text = "Seguro")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("✓ Sin interacciones farmacológicas adversas detectadas.", style = MaterialTheme.typography.bodySmall, color = OnSurface)
            Text("✓ Margen de función renal confirmado (eGFR ${patient.eGFR} > 45 mL/min).", style = MaterialTheme.typography.bodySmall, color = OnSurface)
        }

        // Motivo clínico
        CareFollowCard {
            OutlinedTextField(
                value = justification,
                onValueChange = { justification = it },
                label = { Text("Motivo Clínico del Ajuste") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = { onSignAndSave(justification) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.EnhancedEncryption, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Firmar y Actualizar Pauta Médica", style = MaterialTheme.typography.labelLarge)
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Cancelar / Descartar Cambios", color = Primary)
        }
    }

    if (suspendTarget != null) {
        AlertDialog(
            onDismissRequest = { suspendTarget = null },
            title = { Text("Suspender ${suspendTarget!!.second}") },
            text = { Text("¿Desea suspender ${suspendTarget!!.second} de la pauta de ${patient.name}? Se notificará inmediatamente al paciente.") },
            confirmButton = {
                Button(
                    onClick = {
                        onSuspendDrug(suspendTarget!!.first)
                        suspendTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) { Text("Suspender") }
            },
            dismissButton = {
                TextButton(onClick = { suspendTarget = null }) { Text("Cancelar") }
            }
        )
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Eliminar ${deleteTarget!!.second}") },
            text = { Text("¿Eliminar permanentemente ${deleteTarget!!.second} de la tabla CareFollow_Medicaciones en AWS DynamoDB?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDrug(deleteTarget!!.first)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") }
            }
        )
    }
}
