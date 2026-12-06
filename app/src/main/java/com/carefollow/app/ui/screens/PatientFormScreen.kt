package com.carefollow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.PatientRecord
import com.carefollow.app.network.PacienteFormRequest
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*

/**
 * Formulario básico de curso inicial de Android para:
 * - Registrar un nuevo paciente en AWS DynamoDB (POST /pacientes)
 * - Editar los datos de un paciente existente (PUT /pacientes/{pacienteId})
 */
@Composable
fun PatientFormScreen(
    existingPatient: PatientRecord? = null,
    onSave: (PacienteFormRequest) -> Unit,
    onCancel: () -> Unit
) {
    val isEditing = existingPatient != null && existingPatient.id.isNotBlank()

    var nombre by remember(existingPatient?.id) { mutableStateOf(existingPatient?.name ?: "") }
    var edadText by remember(existingPatient?.id) {
        mutableStateOf(if (isEditing && (existingPatient?.age ?: 0) > 0) existingPatient!!.age.toString() else "")
    }
    var codigoHistoria by remember(existingPatient?.id) { mutableStateOf(existingPatient?.historyCode ?: "") }
    var diagnostico by remember(existingPatient?.id) { mutableStateOf(existingPatient?.diagnosisSummary ?: "DM2") }
    var estado by remember(existingPatient?.id) {
        mutableStateOf(existingPatient?.statusLabel?.ifBlank { "Estable · En meta" } ?: "Estable · En meta")
    }
    var metaAguaText by remember(existingPatient?.id) {
        mutableStateOf((existingPatient?.metaAgua ?: 8).toString())
    }
    var metaKmText by remember(existingPatient?.id) {
        mutableStateOf((existingPatient?.metaCaminataKm ?: 5.0).toString())
    }
    var hbA1c by remember(existingPatient?.id) { mutableStateOf(existingPatient?.hbA1c?.ifBlank { "6.8%" } ?: "6.8%") }
    var egfrText by remember(existingPatient?.id) {
        mutableStateOf(if (isEditing && (existingPatient?.eGFR ?: 0) > 0) existingPatient!!.eGFR.toString() else "80")
    }
    var proximaCita by remember(existingPatient?.id) {
        mutableStateOf(existingPatient?.nextAppointmentLabel?.ifBlank { "15 Dic" } ?: "15 Dic")
    }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showConfirmSaveDialog by remember { mutableStateOf(false) }

    val estadosDisponibles = listOf(
        "Estable · En meta",
        "Revisar adherencia",
        "Sin actividad reciente"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StatusPill(
                text = if (isEditing) "Edición de ficha · AWS DynamoDB" else "Nuevo registro · AWS DynamoDB",
                icon = if (isEditing) Icons.Default.Edit else Icons.Default.PersonAdd
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isEditing) "Editar Datos del Paciente" else "Registrar Nuevo Paciente",
                style = MaterialTheme.typography.headlineLarge,
                color = Primary
            )
            Text(
                text = if (isEditing) {
                    "Actualiza los datos clínicos y metas diarias. Los cambios se guardarán directamente en AWS."
                } else {
                    "Completa el formulario para agregar un nuevo paciente a la base de datos de CareFollow en AWS."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }

        if (validationError != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ErrorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorColor)
                    Text(
                        text = validationError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorColor
                    )
                }
            }
        }

        // Tarjeta 1: Datos Personales y Clínicos
        CareFollowCard {
            Text("Datos del Paciente", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    validationError = null
                },
                label = { Text("Nombre completo *") },
                placeholder = { Text("Ej. Ana Torres") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Secondary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = edadText,
                    onValueChange = {
                        edadText = it.filter { ch -> ch.isDigit() }
                        validationError = null
                    },
                    label = { Text("Edad *") },
                    placeholder = { Text("Ej. 55") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = codigoHistoria,
                    onValueChange = { codigoHistoria = it },
                    label = { Text("Historia Clínica") },
                    placeholder = { Text("Ej. HC-9501") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = diagnostico,
                onValueChange = { diagnostico = it },
                label = { Text("Diagnóstico *") },
                placeholder = { Text("Ej. DM2 (3 años evol.)") },
                leadingIcon = { Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Secondary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Estado de seguimiento", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                estadosDisponibles.forEach { opcion ->
                    val selected = estado == opcion
                    Surface(
                        onClick = { estado = opcion },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SecondaryContainer else SurfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = opcion,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) OnSecondaryContainer else OnSurface
                            )
                            if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Tarjeta 2: Metas Diarias y Control Clínico
        CareFollowCard {
            Text("Metas Diarias y Laboratorio", style = MaterialTheme.typography.headlineSmall, color = Primary)
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = metaAguaText,
                    onValueChange = { metaAguaText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Meta agua (vasos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = metaKmText,
                    onValueChange = { metaKmText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Meta caminata (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hbA1c,
                    onValueChange = { hbA1c = it },
                    label = { Text("HbA1c") },
                    placeholder = { Text("6.8%") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = egfrText,
                    onValueChange = { egfrText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("eGFR (mL/min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = proximaCita,
                onValueChange = { proximaCita = it },
                label = { Text("Próxima consulta") },
                placeholder = { Text("Ej. 15 Dic") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Secondary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Botones de acción
        Button(
            onClick = {
                val edadNum = edadText.toIntOrNull()
                when {
                    nombre.isBlank() -> validationError = "Ingresa el nombre completo del paciente."
                    edadNum == null || edadNum !in 1..120 -> validationError = "Ingresa una edad válida (entre 1 y 120)."
                    diagnostico.isBlank() -> validationError = "Ingresa el diagnóstico del paciente."
                    else -> {
                        validationError = null
                        showConfirmSaveDialog = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(if (isEditing) Icons.Default.Save else Icons.Default.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEditing) "Guardar Cambios en AWS" else "Registrar Paciente en AWS",
                style = MaterialTheme.typography.labelLarge
            )
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Cancelar", color = Primary)
        }
    }

    if (showConfirmSaveDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmSaveDialog = false },
            title = { Text(if (isEditing) "¿Guardar cambios?" else "¿Registrar nuevo paciente?") },
            text = {
                Text(
                    if (isEditing) {
                        "Se actualizarán los datos de $nombre en la base de datos de AWS."
                    } else {
                        "Se creará la ficha de $nombre en AWS DynamoDB."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSaveDialog = false
                        onSave(
                            PacienteFormRequest(
                                nombre = nombre.trim(),
                                edad = edadText.toIntOrNull() ?: 40,
                                codigoHistoria = codigoHistoria.trim().ifBlank { "HC-${(1000..9999).random()}" },
                                diagnostico = diagnostico.trim(),
                                estado = estado,
                                metaAgua = (metaAguaText.toIntOrNull() ?: 8).coerceIn(1, 16),
                                metaCaminataKm = (metaKmText.toDoubleOrNull() ?: 5.0).coerceIn(0.5, 30.0),
                                hbA1c = hbA1c.trim().ifBlank { "6.8%" },
                                eGFR = egfrText.toIntOrNull() ?: 80,
                                proximaCita = proximaCita.trim().ifBlank { "Próximo mes" }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSaveDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
