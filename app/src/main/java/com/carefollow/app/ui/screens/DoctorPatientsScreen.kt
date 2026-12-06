package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.PatientFilter
import com.carefollow.app.model.PatientRecord
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun DoctorPatientsScreen(
    state: CareFollowUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (PatientFilter) -> Unit,
    onToggleSort: () -> Unit,
    onAddPatient: () -> Unit,
    onEditPatient: (String) -> Unit,
    onDeletePatient: (String) -> Unit,
    onOpenPatientDetail: (String) -> Unit
) {
    var patientToDelete by remember { mutableStateOf<PatientRecord?>(null) }

    val query = state.patientSearchQuery.trim().lowercase()
    val filtered = state.patients
        .filter { p ->
            val matchesQuery = query.isEmpty() ||
                p.name.lowercase().contains(query) ||
                p.historyCode.lowercase().contains(query) ||
                p.diagnosisSummary.lowercase().contains(query)
            val matchesFilter = state.patientFilter == PatientFilter.ALL ||
                p.filterTags.contains(state.patientFilter)
            matchesQuery && matchesFilter
        }
        .let { list ->
            if (state.sortPatientsByName) list.sortedBy { it.name } else list
        }

    val totalCount = state.patients.size
    val activeCount = state.patients.count { it.filterTags.contains(PatientFilter.ACTIVE) }
    val reviewCount = state.patients.count { it.filterTags.contains(PatientFilter.REVIEW) }
    val inactiveCount = state.patients.count { it.filterTags.contains(PatientFilter.INACTIVE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Botón para registrar un nuevo paciente en AWS
        Button(
            onClick = onAddPatient,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Registrar nuevo paciente", style = MaterialTheme.typography.labelLarge)
        }

        // Search Bar
        OutlinedTextField(
            value = state.patientSearchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar por nombre, historia o diagnóstico...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Primary) },
            trailingIcon = {
                if (state.patientSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Cancel, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceContainerLowest,
                unfocusedContainerColor = SurfaceContainerLowest,
                focusedBorderColor = Primary,
                unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Filter Pills con conteo real de AWS
        val filters = listOf(
            PatientFilter.ALL to "Todos ($totalCount)",
            PatientFilter.ACTIVE to "Activos ($activeCount)",
            PatientFilter.REVIEW to "Requieren seguimiento ($reviewCount)",
            PatientFilter.INACTIVE to "Sin registros recientes ($inactiveCount)"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { (filter, label) ->
                val selected = state.patientFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Primary,
                        selectedLabelColor = OnPrimary,
                        containerColor = SurfaceContainerLowest
                    )
                )
            }
        }

        // Count & Sort row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mostrando ${filtered.size} de $totalCount pacientes en AWS",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant
            )
            TextButton(onClick = onToggleSort) {
                Text(
                    text = if (state.sortPatientsByName) "Nombre (A-Z)" else "Última actividad",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnPrimaryFixedVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }

        // Tarjetas
        if (filtered.isEmpty()) {
            CareFollowCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PersonSearch, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(36.dp))
                    Text("Sin coincidencias clínicas", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text(
                        text = if (totalCount == 0) "Todavía no hay pacientes guardados en AWS."
                        else "No se encontraron pacientes que coincidan con los criterios de búsqueda o filtro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (totalCount == 0) {
                                onAddPatient()
                            } else {
                                onSearchChange("")
                                onSelectFilter(PatientFilter.ALL)
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                    ) {
                        Text(if (totalCount == 0) "Registrar paciente" else "Restablecer búsqueda")
                    }
                }
            }
        } else {
            filtered.forEach { patient ->
                CareFollowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(patient.initials, style = MaterialTheme.typography.headlineSmall, color = OnPrimary)
                            }
                            Column {
                                Text(patient.name, style = MaterialTheme.typography.headlineSmall, color = Primary)
                                Text(
                                    text = "${patient.age} años · ${patient.diagnosisSummary} · ${patient.historyCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusPill(
                        text = patient.statusLabel,
                        backgroundColor = if (patient.adherencePercent < 80) TertiaryFixed else SecondaryContainer,
                        contentColor = if (patient.adherencePercent < 80) OnTertiaryFixed else OnSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Última actividad: ${patient.lastActivityLabel}", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                            Text(patient.lastActivityDetail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTile("Adherencia", "${patient.adherencePercent}%", Modifier.weight(1f))
                        MetricTile("Últ. Glucosa", "${patient.latestGlucoseMgDl} mg/dL", Modifier.weight(1f))
                        MetricTile("Próx. Cita", patient.nextAppointmentLabel, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onOpenPatientDetail(patient.id) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                    ) {
                        Text("Ver Ficha de Seguimiento", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onEditPatient(patient.id) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar", color = Primary, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { patientToDelete = patient },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Eliminar", color = ErrorColor, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    // Alerta básica de confirmación antes de eliminar paciente en AWS
    if (patientToDelete != null) {
        val target = patientToDelete!!
        AlertDialog(
            onDismissRequest = { patientToDelete = null },
            title = { Text("¿Eliminar paciente?") },
            text = {
                Text("¿Seguro que deseas eliminar a ${target.name} (${target.historyCode}) y todos sus registros de AWS DynamoDB? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePatient(target.id)
                        patientToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { patientToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun MetricTile(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(10.dp), color = SurfaceContainer) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, color = Primary)
        }
    }
}
