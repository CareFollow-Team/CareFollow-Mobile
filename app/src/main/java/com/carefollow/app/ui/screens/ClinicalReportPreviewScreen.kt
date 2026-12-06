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
import com.carefollow.app.ui.components.GlucoseLineChartCanvas
import com.carefollow.app.ui.components.StatusPill
import com.carefollow.app.ui.theme.*
import com.carefollow.app.viewmodel.CareFollowUiState

@Composable
fun ClinicalReportPreviewScreen(
    state: CareFollowUiState,
    onOpenSecureDownload: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var currentPage by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pagination & Meta Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("25 Sep — 24 Oct 2023 (30 días)", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            Surface(shape = CircleShape, color = SurfaceContainerHigh) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                    IconButton(onClick = { currentPage = 1 }, enabled = currentPage == 2, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Página anterior")
                    }
                    Text("Pág. $currentPage de 2", style = MaterialTheme.typography.labelSmall, color = OnSurface)
                    IconButton(onClick = { currentPage = 2 }, enabled = currentPage == 1, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Página siguiente")
                    }
                }
            }
        }

        if (currentPage == 1) {
            // Page 1: Official Clinical Evolution Sheet
            CareFollowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CareFollow Health", style = MaterialTheme.typography.headlineSmall, color = Primary)
                        Text("H. U. San Rafael · Endocrinología", style = MaterialTheme.typography.labelSmall, color = Secondary)
                    }
                    StatusPill(text = "Validez Oficial")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("INFORME DE EVOLUCIÓN CLÍNICA Y CONTROL AMBULATORIO", style = MaterialTheme.typography.labelLarge, color = Primary)
                        Text("Doc: CF-2023-8420-OCT · Emisión: 24 Oct 2023", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Paciente", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text(state.patientName, style = MaterialTheme.typography.labelLarge, color = Primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Historia Clínica", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        Text("${state.selectedPatient.historyCode} · ${state.patientAge}a", style = MaterialTheme.typography.labelLarge, color = Primary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Adherencia Pauta", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text("${state.selectedPatient.adherencePercent}%", style = MaterialTheme.typography.headlineLarge, color = Primary)
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = SurfaceContainerLow, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Glucemia Media", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text("114 mg/dL", style = MaterialTheme.typography.headlineLarge, color = Primary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("Perfil Glucémico de Control", style = MaterialTheme.typography.headlineSmall, color = Primary)
                Spacer(modifier = Modifier.height(6.dp))
                GlucoseLineChartCanvas(
                    fastingValues = listOf(104, 118, 112, 125, 108),
                    postprandialValues = listOf(130, 136, 128, 138, 124),
                    labels = listOf("Lun", "Mar", "Mié", "Jue", "Vie")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Firma Digital Validada · ${state.doctorName} · Col. 28084512", style = MaterialTheme.typography.labelSmall, color = Secondary)
            }
        } else {
            // Page 2: Detailed Annexes
            CareFollowCard {
                Text("CareFollow Health · Hoja de Anexos", style = MaterialTheme.typography.headlineSmall, color = Primary)
                Text("Registro Detallado por Tomas Horarias", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                state.glucoseHistory.forEach { reading ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(reading.timestampLabel, style = MaterialTheme.typography.labelLarge, color = Primary)
                                Text(reading.contextLabel, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                            Text("${reading.valueMgDl} mg/dL", style = MaterialTheme.typography.headlineSmall, color = Secondary)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onOpenSecureDownload,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Secondary)
        ) {
            Icon(Icons.Default.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Descargar Informe Completo en PDF (1.4 MB)")
        }

        FilledTonalButton(
            onClick = { onShowMessage("Copia enviada a la bandeja médica del ${state.doctorName}") },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.ForwardToInbox, contentDescription = null, tint = Secondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Enviar copia al ${state.doctorName}")
        }
    }
}
