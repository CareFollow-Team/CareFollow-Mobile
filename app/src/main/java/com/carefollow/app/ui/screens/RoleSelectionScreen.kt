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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carefollow.app.model.PatientRecord
import com.carefollow.app.ui.components.CareFollowCard
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionScreen(
    patients: List<PatientRecord>,
    selectedPatientId: String,
    onSelectPatient: (String) -> Unit,
    onRegisterNewPatient: () -> Unit,
    onSelectDoctor: () -> Unit,
    onOpenAccessibilityHelp: () -> Unit
) {
    var showInfoDialog by remember { mutableStateOf<String?>(null) }
    var patientDropdownExpanded by remember { mutableStateOf(false) }
    val currentPatient = patients.firstOrNull { it.id == selectedPatientId } ?: patients.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Branding Header
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceContainerLow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "CareFollow Logo",
                tint = Secondary,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "CareFollow",
            style = MaterialTheme.typography.headlineLarge,
            color = Primary
        )
        Text(
            text = "Seguimiento clínico y bienestar en diabetes tipo 2",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Welcome Dignity Card
        CareFollowCard(containerColor = SurfaceContainerLow) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = OnSecondaryContainer
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ESPACIO COMPARTIDO",
                        style = MaterialTheme.typography.labelMedium,
                        color = Secondary
                    )
                    Text(
                        text = "Tu espacio seguro entre consultas médicas para registrar hábitos, medicación y acompañar tu salud junto a tu equipo médico.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Option 1: Paciente (Selector desplegable con todos los pacientes de AWS)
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(SecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = OnSecondaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Soy Paciente",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = if (patients.isEmpty()) "Cargando desde AWS..." else "${patients.size} pacientes en AWS",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
                StatusPill(text = "Seguimiento activo")
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Elige tu nombre en la lista para abrir automáticamente tus registros de agua, caminata, medicación y glucemia.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Select desplegable de pacientes (al seleccionar ingresa automáticamente)
            ExposedDropdownMenuBox(
                expanded = patientDropdownExpanded,
                onExpandedChange = {
                    if (patients.isNotEmpty()) {
                        patientDropdownExpanded = !patientDropdownExpanded
                    }
                }
            ) {
                OutlinedTextField(
                    value = currentPatient?.let { "${it.name} · ${it.historyCode}" }
                        ?: "Sin pacientes registrados aún",
                    onValueChange = {},
                    readOnly = true,
                    enabled = patients.isNotEmpty(),
                    label = { Text("Seleccionar paciente para ingresar") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            tint = Secondary
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = patientDropdownExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = patients.isNotEmpty())
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = patientDropdownExpanded,
                    onDismissRequest = { patientDropdownExpanded = false }
                ) {
                    patients.forEach { patient ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = "${patient.name} (${patient.age} años)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "${patient.historyCode} · ${patient.statusLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = patient.initials,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSecondaryContainer
                                    )
                                }
                            },
                            onClick = {
                                patientDropdownExpanded = false
                                onSelectPatient(patient.id)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = "Agua",
                    backgroundColor = SurfaceContainer,
                    contentColor = OnSurface,
                    icon = Icons.Default.WaterDrop
                )
                StatusPill(
                    text = "Paseo",
                    backgroundColor = SurfaceContainer,
                    contentColor = OnSurface,
                    icon = Icons.Default.DirectionsWalk
                )
                StatusPill(
                    text = "Medicación",
                    backgroundColor = SurfaceContainer,
                    contentColor = OnSurface,
                    icon = Icons.Default.Medication
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    currentPatient?.let { onSelectPatient(it.id) }
                },
                enabled = currentPatient != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Secondary,
                    contentColor = OnSecondary
                )
            ) {
                Text(
                    text = "Entrar como ${currentPatient?.name?.substringBefore(" ") ?: "Paciente"}",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRegisterNewPatient,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = Secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Registrar nuevo paciente",
                    style = MaterialTheme.typography.labelLarge,
                    color = Secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Option 2: Médico / Profesional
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(PrimaryFixed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = OnPrimaryFixed,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Soy Médico / Profesional",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurface
                        )
                        Text(
                            text = "Dr. Carlos Arrieta · Endocrinología",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    text = "Portal clínico",
                    backgroundColor = SurfaceContainerHighest,
                    contentColor = OnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Revisar adherencia, tendencias y preparar consultas de seguimiento presencial o remoto.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSelectDoctor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryContainer,
                    contentColor = OnPrimary
                )
            ) {
                Text(
                    text = "Acceder como Médico",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.MedicalServices, contentDescription = null)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Disclaimer
        CareFollowCard(containerColor = SurfaceContainer) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Outline,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Herramienta de registro y acompañamiento mutuo. No sustituye la atención de urgencia ni realiza diagnósticos automáticos. En caso de emergencia, llame al 112.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onOpenAccessibilityHelp) {
                Text("Accesibilidad visual", color = OnSurfaceVariant)
            }
            Text("·", color = OutlineVariant)
            TextButton(onClick = { showInfoDialog = "Soporte CareFollow: +34 912 345 678 · Atención L-V 08:00 a 20:00." }) {
                Text("Ayuda y contacto", color = OnSurfaceVariant)
            }
        }
    }

    if (showInfoDialog != null) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = null }) {
                    Text("Entendido")
                }
            },
            title = { Text("Ayuda y Contacto") },
            text = { Text(showInfoDialog ?: "") }
        )
    }
}
