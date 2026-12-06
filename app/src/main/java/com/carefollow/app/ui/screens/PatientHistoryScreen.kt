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
fun PatientHistoryScreen(
    state: CareFollowUiState,
    onSelectDay: (String) -> Unit,
    onExportDayPdf: () -> Unit,
    onSaveRetrospectiveNote: (String, String) -> Unit,
    onDeleteRetrospectiveNote: (String) -> Unit
) {
    val selectedDay = state.selectedHistoryDay
    var showNoteDialog by remember { mutableStateOf(false) }
    var showDeleteNoteConfirm by remember { mutableStateOf(false) }
    var noteDraft by remember(selectedDay.id) { mutableStateOf(selectedDay.retrospectiveNote) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("REGISTRO PERSONAL · ${state.patientName.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Secondary)
            Text("Historial y Registros", style = MaterialTheme.typography.headlineLarge, color = Primary)
            Text(
                text = "Consulta día a día tus hábitos, medicación y lecturas de glucemia guardados en AWS.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }

        if (state.historyDays.isEmpty()) {
            CareFollowCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.EventNote, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(36.dp))
                    Text("Sin historial diario todavía", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    Text(
                        text = "Cuando existan registros diarios en AWS DynamoDB aparecerán en tu calendario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        } else {
            val currentIndex = state.historyDays.indexOfFirst { it.id == selectedDay.id }.coerceAtLeast(0)

            // Selector de semana
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val prev = (currentIndex - 1).coerceAtLeast(0)
                            onSelectDay(state.historyDays[prev].id)
                        }
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Día anterior", tint = Primary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.EventNote, contentDescription = null, tint = Secondary)
                        Text("Historial AWS", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        StatusPill(text = "${state.historyDays.size} días")
                    }
                    IconButton(
                        onClick = {
                            val next = (currentIndex + 1).coerceAtMost(state.historyDays.lastIndex)
                            onSelectDay(state.historyDays[next].id)
                        }
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Día siguiente", tint = Primary)
                    }
                }
            }

            // Tira interactiva de días
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.historyDays.forEach { day ->
                    val isSelected = day.id == selectedDay.id
                    Surface(
                        onClick = { if (!day.isFuture) onSelectDay(day.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected -> PrimaryContainer
                            day.isFuture -> SurfaceContainerLow.copy(alpha = 0.65f)
                            else -> SurfaceContainerLowest
                        },
                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                        modifier = Modifier.weight(1f).height(80.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = day.dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) PrimaryFixed else OnSurfaceVariant
                            )
                            Text(
                                text = day.dayNumber,
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (isSelected) OnPrimary else if (day.isFuture) Outline else Primary
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            day.isFuture -> OutlineVariant
                                            day.completedHabits == 4 -> if (isSelected) SecondaryFixed else Secondary
                                            else -> TertiaryFixedDim
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!day.isFuture) {
                                    Icon(
                                        imageVector = if (day.completedHabits == 4) Icons.Default.Check else Icons.Default.Remove,
                                        contentDescription = null,
                                        tint = if (isSelected) OnSecondaryFixed else OnSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Banner Resumen del Día Seleccionado
            val totalHabitsSafe = selectedDay.totalHabits.coerceAtLeast(1)
            CareFollowCard(containerColor = PrimaryContainer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = if (selectedDay.completedHabits == totalHabitsSafe) "Día Completo" else "Día Parcial",
                            backgroundColor = SecondaryFixed,
                            contentColor = OnSecondaryFixed
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(selectedDay.fullDateLabel, style = MaterialTheme.typography.labelSmall, color = PrimaryFixedDim)
                        Text(
                            text = "${selectedDay.completedHabits} de $totalHabitsSafe hábitos registrados",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OnPrimary.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${(selectedDay.completedHabits * 100 / totalHabitsSafe)}%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SecondaryFixed
                            )
                            Text("Éxito", style = MaterialTheme.typography.labelSmall, color = PrimaryFixed)
                        }
                    }
                }
            }

            // Glucemia del día
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Glucemia Capilar", style = MaterialTheme.typography.headlineSmall, color = Primary)
                    StatusPill(text = "Registrada", icon = Icons.Default.CheckCircle)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Ayunas", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text("${selectedDay.fastingGlucose} mg/dL", style = MaterialTheme.typography.headlineMedium, color = Primary)
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Post-Comida", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text("${selectedDay.postMealGlucose} mg/dL", style = MaterialTheme.typography.headlineMedium, color = Primary)
                        }
                    }
                }
                if (selectedDay.mealNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Menú reportado: ${selectedDay.mealNote}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }

            // Hidratación & Actividad
            CareFollowCard {
                Text("Hidratación y Actividad", style = MaterialTheme.typography.headlineSmall, color = Primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Agua: ${selectedDay.glassesTaken} de ${state.waterTargetGlasses} vasos (${selectedDay.glassesTaken * 0.25} L)", style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                Text("Caminata continua: ${selectedDay.walkKm} km · ${selectedDay.walkMinutes} min", style = MaterialTheme.typography.bodyMedium, color = OnSurface)
            }

            // Estado de Ánimo
            CareFollowCard {
                Text("Sensación y Estado de Ánimo", style = MaterialTheme.typography.headlineSmall, color = Primary)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (selectedDay.moodQuote.isNotBlank()) "\"${selectedDay.moodQuote}\"" else "Sin observación de estado de ánimo.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = OnSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                if (selectedDay.retrospectiveNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nota añadida: ${selectedDay.retrospectiveNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Secondary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showDeleteNoteConfirm = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar nota retrospectiva",
                                tint = ErrorColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Botones de acción
            Button(
                onClick = onExportDayPdf,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Secondary)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Exportar registro del día a PDF", style = MaterialTheme.typography.labelLarge)
            }

            FilledTonalButton(
                onClick = { showNoteDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.EditNote, contentDescription = null, tint = Secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Añadir nota retrospectiva sobre este día")
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Nota sobre ${selectedDay.fullDateLabel}") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Observación personal") },
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveRetrospectiveNote(selectedDay.id, noteDraft)
                    showNoteDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showDeleteNoteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteNoteConfirm = false },
            title = { Text("¿Eliminar nota retrospectiva?") },
            text = { Text("Se borrará tu observación personal de este día en AWS DynamoDB.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRetrospectiveNote(selectedDay.id)
                        showDeleteNoteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteNoteConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}
