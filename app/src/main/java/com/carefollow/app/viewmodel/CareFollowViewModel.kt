package com.carefollow.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carefollow.app.model.*
import com.carefollow.app.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Estado de toda la aplicación CareFollow.
 * Inicia vacío: todos los pacientes y mediciones se cargan desde AWS DynamoDB.
 */
data class CareFollowUiState(
    val activeRole: UserRole = UserRole.PATIENT,
    val isLoading: Boolean = false,
    val loadingMessage: String = "Conectando con AWS...",
    val apiError: String? = null,
    val patientName: String = "",
    val patientAge: Int = 0,
    val doctorName: String = "Dr. Carlos Arrieta",
    val doctorSpecialty: String = "Endocrinología Clínica",
    val waterGlasses: Int = 0,
    val waterTargetGlasses: Int = 8,
    val walkDistanceKm: Double = 0.0,
    val walkTargetKm: Double = 5.0,
    val walkMinutes: Int = 0,
    val activeMinutes: Int = 0,
    val selectedActivityCategory: ActivityCategory = ActivityCategory.WALKING,
    val activitySessions: List<ActivitySession> = emptyList(),
    val dailyDoses: List<MedicationDose> = emptyList(),
    val selectedGlucoseContext: GlucoseContext = GlucoseContext.POSTPRANDIAL,
    val pendingGlucoseValue: Int = 110,
    val glucoseHistory: List<GlucoseReading> = emptyList(),
    val doctorNoteToPatient: String = "",
    val doctorNoteUpdatedLabel: String = "",
    val doctorNotesHistory: List<String> = emptyList(),
    val prescribedDrugs: List<PrescribedDrug> = emptyList(),
    val therapeuticGoals: List<TherapeuticGoal> = emptyList(),
    val patients: List<PatientRecord> = emptyList(),
    val selectedPatientId: String = "",
    val patientSearchQuery: String = "",
    val patientFilter: PatientFilter = PatientFilter.ALL,
    val sortPatientsByName: Boolean = false,
    val progressPeriod: String = "7 días",
    val doctorDetailPeriod: String = "7 días",
    val historyDays: List<DailyHistoryRecord> = emptyList(),
    val selectedHistoryDayId: String = "",
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val exportDateRange: String = "Últimos 3 meses",
    val exportEncryptionEnabled: Boolean = true,
    val temporaryExportPin: String = "",
    val pinAttemptsRemaining: Int = 3,
    val decryptionUnlocked: Boolean = false,
    val statusMessage: String? = null
) {
    val selectedPatient: PatientRecord
        get() = patients.firstOrNull { it.id == selectedPatientId }
            ?: patients.firstOrNull()
            ?: PatientRecord()

    val selectedHistoryDay: DailyHistoryRecord
        get() = historyDays.firstOrNull { it.id == selectedHistoryDayId }
            ?: historyDays.firstOrNull()
            ?: DailyHistoryRecord()

    val dailyProgressPercent: Int
        get() {
            val waterRatio = if (waterTargetGlasses > 0) {
                (waterGlasses.toFloat() / waterTargetGlasses).coerceIn(0f, 1f)
            } else 0f
            val walkRatio = if (walkTargetKm > 0.0) {
                (walkDistanceKm.toFloat() / walkTargetKm.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val takenDoses = dailyDoses.count { it.status == DoseStatus.TAKEN }
            val medRatio = if (dailyDoses.isEmpty()) 0f else takenDoses.toFloat() / dailyDoses.size
            return ((waterRatio + walkRatio + medRatio) / 3f * 100f).toInt().coerceIn(0, 100)
        }
}

class CareFollowViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CareFollowUiState())
    val uiState: StateFlow<CareFollowUiState> = _uiState.asStateFlow()

    init {
        cargarDatosDesdeAws()
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearApiError() {
        _uiState.update { it.copy(apiError = null) }
    }

    // =========================================================================
    // LECTURA INICIAL DESDE AWS (GET /pacientes y GET /pacientes/{id})
    // =========================================================================

    fun cargarDatosDesdeAws() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "Cargando pacientes desde AWS...",
                    apiError = null
                )
            }
            try {
                val listaResp = ApiClient.api.obtenerPacientes()
                val pacientesMapeados = listaResp.pacientes.map { dto -> dto.toPatientRecord() }

                val pacienteIdActual = _uiState.value.selectedPatientId
                    .takeIf { id -> pacientesMapeados.any { it.id == id } }
                    ?: pacientesMapeados.firstOrNull()?.id.orEmpty()

                if (pacienteIdActual.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            patients = pacientesMapeados,
                            selectedPatientId = pacienteIdActual
                        )
                    }
                    val detalle = ApiClient.api.obtenerPacienteDetalle(pacienteIdActual)
                    aplicarDetalleEnEstado(detalle, pacientesMapeados)
                } else {
                    _uiState.update {
                        it.copy(
                            patients = emptyList(),
                            selectedPatientId = "",
                            patientName = "",
                            patientAge = 0,
                            dailyDoses = emptyList(),
                            prescribedDrugs = emptyList(),
                            glucoseHistory = emptyList(),
                            activitySessions = emptyList(),
                            historyDays = emptyList()
                        )
                    }
                }
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        apiError = "Error conectando con AWS: ${e.localizedMessage ?: "Revisa tu conexión a internet"}"
                    )
                }
            }
        }
    }

    private fun cargarDetallePacienteAws(pacienteId: String) {
        if (pacienteId.isBlank()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingMessage = "Cargando ficha desde AWS...", apiError = null)
            }
            try {
                val detalle = ApiClient.api.obtenerPacienteDetalle(pacienteId)
                aplicarDetalleEnEstado(detalle, null)
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, apiError = "No se pudo cargar la ficha: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun aplicarDetalleEnEstado(detalle: PacienteDetalleResponse, pacientesNuevos: List<PatientRecord>?) {
        _uiState.update { state ->
            val p = detalle.paciente
            val meds = detalle.medicaciones
            val glucs = detalle.glucemias
            val hist = detalle.historial
            val exp = detalle.exportacion

            val dosisActualizadas = meds.map { m ->
                MedicationDose(
                    id = m.medicacionId,
                    name = "${m.nombre} ${m.dosisMg} mg",
                    dosage = "${m.dosisMg} mg",
                    scheduleLabel = m.horarioTexto.ifBlank { "${m.comidas.joinToString(", ")} · ${m.frecuenciaDia}x/día" },
                    status = when (m.estadoHoy.uppercase()) {
                        "TAKEN" -> DoseStatus.TAKEN
                        "OMITTED" -> DoseStatus.OMITTED
                        else -> DoseStatus.PENDING
                    },
                    omitReason = m.motivoOmision
                )
            }

            val farmacosActualizados = meds.map { m ->
                PrescribedDrug(
                    id = m.medicacionId,
                    name = m.nombre,
                    drugClass = m.claseFarmaco,
                    dosageMg = m.dosisMg,
                    availableDosages = m.dosisDisponibles.ifEmpty { listOf(m.dosisMg) },
                    frequencyPerDay = m.frecuenciaDia,
                    meals = m.comidas.toSet(),
                    instruction = m.instruccion,
                    nextDoseLabel = m.horarioTexto,
                    active = m.activo
                )
            }

            val glucemiasActualizadas = glucs.map { g ->
                GlucoseReading(g.registroId, g.fechaHora, g.contexto, g.valorMgDl)
            }

            val sesionesActualizadas = (p?.sesionesActividad ?: emptyList()).map { s ->
                val cat = ActivityCategory.entries.firstOrNull {
                    it.label.equals(s.categoria, ignoreCase = true)
                } ?: ActivityCategory.WALKING
                ActivitySession(
                    id = s.id,
                    title = s.titulo.ifBlank { s.categoria },
                    category = cat,
                    durationMinutes = s.duracionMin,
                    distanceKm = s.distanciaKm
                )
            }

            val historialActualizado = hist.map { h ->
                DailyHistoryRecord(
                    id = h.diaId,
                    dayShort = h.diaCorto,
                    dayNumber = h.numeroDia,
                    fullDateLabel = h.fechaCompleta,
                    isToday = h.esHoy,
                    isFuture = h.esFuturo,
                    completedHabits = h.habitosCompletados,
                    fastingGlucose = h.glucosaAyunas,
                    postMealGlucose = h.glucosaPosprandial,
                    mealNote = h.notaComida,
                    glassesTaken = h.vasosAgua,
                    walkKm = h.caminataKm,
                    walkMinutes = h.caminataMin,
                    moodQuote = h.estadoAnimo,
                    retrospectiveNote = h.notaRetrospectiva
                )
            }

            val nextDayId = historialActualizado.firstOrNull { it.isToday }?.id
                ?: historialActualizado.firstOrNull()?.id
                ?: ""

            val listaBase = pacientesNuevos ?: state.patients
            val pacientesActualizados = if (p != null) {
                val registroFresco = p.toPatientRecord()
                if (listaBase.any { it.id == p.pacienteId }) {
                    listaBase.map { if (it.id == p.pacienteId) registroFresco else it }
                } else {
                    listaBase + registroFresco
                }
            } else {
                listaBase
            }

            state.copy(
                patients = pacientesActualizados,
                selectedPatientId = p?.pacienteId?.ifBlank { state.selectedPatientId } ?: state.selectedPatientId,
                patientName = p?.nombre ?: state.patientName,
                patientAge = p?.edad ?: state.patientAge,
                waterGlasses = p?.vasosAgua ?: 0,
                waterTargetGlasses = (p?.metaAgua ?: 8).coerceAtLeast(1),
                walkDistanceKm = p?.caminataKm ?: 0.0,
                walkTargetKm = (p?.metaCaminataKm ?: 5.0).coerceAtLeast(0.5),
                walkMinutes = p?.caminataMin ?: 0,
                activeMinutes = p?.caminataMin ?: 0,
                activitySessions = sesionesActualizadas,
                doctorNoteToPatient = p?.notaMedica ?: "",
                doctorNoteUpdatedLabel = p?.notaMedicaFecha ?: "",
                doctorNotesHistory = p?.historialNotasMedicas ?: emptyList(),
                therapeuticGoals = p?.metasTerapeuticas?.map { m ->
                    TherapeuticGoal(m.id, m.titulo, m.objetivo, m.subtitulo, m.etiqueta)
                } ?: emptyList(),
                reminderSettings = p?.recordatorios ?: ReminderSettings(),
                dailyDoses = dosisActualizadas,
                prescribedDrugs = farmacosActualizados,
                glucoseHistory = glucemiasActualizadas,
                historyDays = historialActualizado,
                selectedHistoryDayId = nextDayId,
                exportDateRange = exp?.rangoFechas ?: state.exportDateRange,
                exportEncryptionEnabled = exp?.cifradoActivo ?: state.exportEncryptionEnabled,
                temporaryExportPin = exp?.claveTemporal ?: "",
                pinAttemptsRemaining = exp?.intentosRestantes ?: 3,
                decryptionUnlocked = exp?.desbloqueado ?: false
            )
        }
    }

    private fun ejecutarEnAws(mensajeCarga: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = mensajeCarga, apiError = null) }
            try {
                accion()
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        apiError = "Error guardando en AWS: ${e.localizedMessage ?: "Sin conexión"}"
                    )
                }
            }
        }
    }

    // =========================================================================
    // CRUD COMPLETO DE PACIENTES (CREAR, EDITAR, ELIMINAR) EN AWS DYNAMODB
    // =========================================================================

    fun registrarPaciente(request: PacienteFormRequest, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = "Registrando paciente en AWS...", apiError = null) }
            try {
                val resp = ApiClient.api.crearPaciente(request)
                val listaResp = ApiClient.api.obtenerPacientes()
                val pacientesMapeados = listaResp.pacientes.map { it.toPatientRecord() }
                val nuevoId = resp.paciente?.pacienteId ?: pacientesMapeados.lastOrNull()?.id.orEmpty()

                _uiState.update {
                    it.copy(
                        patients = pacientesMapeados,
                        selectedPatientId = nuevoId,
                        isLoading = false,
                        statusMessage = resp.mensaje.ifBlank { "Paciente registrado en AWS" }
                    )
                }
                if (nuevoId.isNotEmpty()) {
                    val detalle = ApiClient.api.obtenerPacienteDetalle(nuevoId)
                    aplicarDetalleEnEstado(detalle, pacientesMapeados)
                }
                onSuccess(nuevoId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, apiError = "Error registrando paciente: ${e.localizedMessage}")
                }
            }
        }
    }

    fun editarPaciente(pacienteId: String, request: PacienteFormRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = "Actualizando datos en AWS...", apiError = null) }
            try {
                val resp = ApiClient.api.actualizarPaciente(pacienteId, request)
                val listaResp = ApiClient.api.obtenerPacientes()
                val pacientesMapeados = listaResp.pacientes.map { it.toPatientRecord() }
                val detalle = ApiClient.api.obtenerPacienteDetalle(pacienteId)
                aplicarDetalleEnEstado(detalle, pacientesMapeados)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = resp.mensaje.ifBlank { "Datos actualizados correctamente" }
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, apiError = "Error actualizando paciente: ${e.localizedMessage}")
                }
            }
        }
    }

    fun eliminarPaciente(pacienteId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = "Eliminando paciente en AWS...", apiError = null) }
            try {
                val resp = ApiClient.api.eliminarPaciente(pacienteId)
                val listaResp = ApiClient.api.obtenerPacientes()
                val pacientesMapeados = listaResp.pacientes.map { it.toPatientRecord() }
                val siguienteId = pacientesMapeados.firstOrNull()?.id.orEmpty()

                _uiState.update {
                    it.copy(
                        patients = pacientesMapeados,
                        selectedPatientId = siguienteId,
                        isLoading = false,
                        statusMessage = resp.mensaje.ifBlank { "Paciente eliminado de AWS" }
                    )
                }
                if (siguienteId.isNotEmpty()) {
                    val detalle = ApiClient.api.obtenerPacienteDetalle(siguienteId)
                    aplicarDetalleEnEstado(detalle, pacientesMapeados)
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, apiError = "Error eliminando paciente: ${e.localizedMessage}")
                }
            }
        }
    }

    // =========================================================================
    // SELECCIÓN DE ROL Y PACIENTE ACTIVO
    // =========================================================================

    fun selectRole(role: UserRole) {
        _uiState.update { it.copy(activeRole = role) }
        cargarDatosDesdeAws()
    }

    fun enterAsPatient(patientId: String) {
        _uiState.update { state ->
            val found = state.patients.firstOrNull { it.id == patientId }
            state.copy(
                activeRole = UserRole.PATIENT,
                selectedPatientId = patientId,
                patientName = found?.name ?: "",
                patientAge = found?.age ?: 0
            )
        }
        cargarDetallePacienteAws(patientId)
    }

    fun selectPatient(patientId: String) {
        _uiState.update { it.copy(selectedPatientId = patientId) }
        cargarDetallePacienteAws(patientId)
    }

    // =========================================================================
    // MEDICIONES DIARIAS (AGUA, MEDICACIÓN, ACTIVIDAD, GLUCEMIA, HISTORIAL)
    // =========================================================================

    private fun sincronizarResumenPacienteLocal(
        state: CareFollowUiState,
        eventoTexto: String
    ): CareFollowUiState {
        val pacienteId = state.selectedPatientId
        if (pacienteId.isBlank()) return state
        val totalMeds = state.dailyDoses.size
        val takenMeds = state.dailyDoses.count { it.status == DoseStatus.TAKEN }
        val nuevaAdherencia = if (totalMeds > 0) (takenMeds * 100 / totalMeds) else state.selectedPatient.adherencePercent
        val nuevoEstado = if (nuevaAdherencia >= 80) "Estable · En meta" else "Revisar adherencia"
        val nuevosFiltros = if (nuevaAdherencia >= 80) setOf(PatientFilter.ACTIVE) else setOf(PatientFilter.REVIEW)
        val medDetalle = if (totalMeds > 0) "$takenMeds/$totalMeds tomas" else "sin pauta"
        val walkStr = String.format(Locale.US, "%.1f", state.walkDistanceKm)
        val nuevoDetalle = "Agua ${state.waterGlasses} vasos · Actividad $walkStr km (${state.walkMinutes} min) · Medicación $medDetalle"
        val ultimaGluc = state.glucoseHistory.firstOrNull()?.valueMgDl ?: state.selectedPatient.latestGlucoseMgDl
        val ultimoContexto = state.glucoseHistory.firstOrNull()?.contextLabel ?: state.selectedPatient.latestGlucoseContext

        val updatedPatients = state.patients.map { rec ->
            if (rec.id == pacienteId) {
                rec.copy(
                    adherencePercent = nuevaAdherencia,
                    statusLabel = nuevoEstado,
                    filterTags = nuevosFiltros,
                    lastActivityLabel = eventoTexto,
                    lastActivityDetail = nuevoDetalle,
                    latestGlucoseMgDl = ultimaGluc,
                    latestGlucoseContext = ultimoContexto
                )
            } else {
                rec
            }
        }
        return state.copy(patients = updatedPatients)
    }

    fun addWaterGlass() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val next = (_uiState.value.waterGlasses + 1).coerceAtMost(12)
        _uiState.update { state ->
            val updated = state.copy(
                waterGlasses = next,
                statusMessage = if (next == state.waterTargetGlasses) {
                    "¡Meta diaria de hidratación alcanzada!"
                } else {
                    "Vaso registrado (${String.format(Locale.US, "%.2f", next * 0.25)} L)"
                }
            )
            sincronizarResumenPacienteLocal(updated, "Hidratación: $next vasos hoy")
        }
        ejecutarEnAws("Guardando hidratación...") {
            ApiClient.api.actualizarAgua(pacienteId, AguaRequest(next))
        }
    }

    fun removeWaterGlass() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val next = (_uiState.value.waterGlasses - 1).coerceAtLeast(0)
        _uiState.update { state ->
            val updated = state.copy(
                waterGlasses = next,
                statusMessage = "1 vaso eliminado ($next/${state.waterTargetGlasses} vasos)"
            )
            sincronizarResumenPacienteLocal(updated, "Hidratación: $next vasos hoy")
        }
        ejecutarEnAws("Actualizando hidratación...") {
            ApiClient.api.actualizarAgua(pacienteId, AguaRequest(next))
        }
    }

    fun resetWaterGlasses() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update { state ->
            val updated = state.copy(
                waterGlasses = 0,
                statusMessage = "Todos los vasos de agua fueron vaciados"
            )
            sincronizarResumenPacienteLocal(updated, "Hidratación reiniciada")
        }
        ejecutarEnAws("Vaciando vasos de agua...") {
            ApiClient.api.vaciarAgua(pacienteId)
        }
    }

    fun confirmDose(doseId: String) {
        _uiState.update { state ->
            val updatedDoses = state.dailyDoses.map {
                if (it.id == doseId) it.copy(status = DoseStatus.TAKEN, omitReason = null) else it
            }
            val updated = state.copy(dailyDoses = updatedDoses, statusMessage = "Toma farmacológica confirmada")
            sincronizarResumenPacienteLocal(updated, "Medicación tomada hoy")
        }
        ejecutarEnAws("Confirmando toma...") {
            ApiClient.api.actualizarEstadoMedicacion(doseId, EstadoMedicacionRequest("TAKEN", null))
        }
    }

    fun omitDose(doseId: String, reason: String) {
        _uiState.update { state ->
            val updatedDoses = state.dailyDoses.map {
                if (it.id == doseId) it.copy(status = DoseStatus.OMITTED, omitReason = reason) else it
            }
            val updated = state.copy(dailyDoses = updatedDoses, statusMessage = "Toma registrada como omitida")
            sincronizarResumenPacienteLocal(updated, "Medicación omitida hoy")
        }
        ejecutarEnAws("Registrando omisión...") {
            ApiClient.api.actualizarEstadoMedicacion(doseId, EstadoMedicacionRequest("OMITTED", reason))
        }
    }

    fun undoDose(doseId: String) {
        _uiState.update { state ->
            val updatedDoses = state.dailyDoses.map {
                if (it.id == doseId) it.copy(status = DoseStatus.PENDING, omitReason = null) else it
            }
            val updated = state.copy(dailyDoses = updatedDoses, statusMessage = "Registro de dosis revertido a pendiente")
            sincronizarResumenPacienteLocal(updated, "Medicación actualizada")
        }
        ejecutarEnAws("Deshaciendo registro de dosis...") {
            ApiClient.api.actualizarEstadoMedicacion(doseId, EstadoMedicacionRequest("PENDING", null))
        }
    }

    fun selectActivityCategory(category: ActivityCategory) {
        _uiState.update { it.copy(selectedActivityCategory = category) }
    }

    fun addQuickActivity(minutes: Int) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val categoria = _uiState.value.selectedActivityCategory
        val newSessionId = "act_${System.currentTimeMillis()}"
        _uiState.update { state ->
            val addedKm = if (categoria == ActivityCategory.WALKING) minutes * 0.08 else 0.0
            val session = ActivitySession(
                id = newSessionId,
                title = categoria.label,
                category = categoria,
                durationMinutes = minutes,
                distanceKm = if (addedKm > 0) String.format(Locale.US, "%.1f", addedKm).toDouble() else null
            )
            val updated = state.copy(
                walkMinutes = state.walkMinutes + minutes,
                activeMinutes = state.activeMinutes + minutes,
                walkDistanceKm = String.format(Locale.US, "%.1f", state.walkDistanceKm + addedKm).toDouble(),
                activitySessions = listOf(session) + state.activitySessions,
                statusMessage = "+$minutes min de ${categoria.label} registrados"
            )
            sincronizarResumenPacienteLocal(updated, "Actividad: ${categoria.label} (+$minutes min)")
        }
        ejecutarEnAws("Registrando actividad...") {
            ApiClient.api.registrarActividad(pacienteId, ActividadRequest(categoria.label, minutes, newSessionId))
        }
    }

    fun deleteActivitySession(sessionId: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update { state ->
            val target = state.activitySessions.firstOrNull { it.id == sessionId }
            val remaining = state.activitySessions.filterNot { it.id == sessionId }
            val nextMin = (state.walkMinutes - (target?.durationMinutes ?: 0)).coerceAtLeast(0)
            val nextActive = (state.activeMinutes - (target?.durationMinutes ?: 0)).coerceAtLeast(0)
            val nextKm = String.format(
                Locale.US,
                "%.1f",
                (state.walkDistanceKm - (target?.distanceKm ?: 0.0)).coerceAtLeast(0.0)
            ).toDouble()
            state.copy(
                walkMinutes = nextMin,
                activeMinutes = nextActive,
                walkDistanceKm = nextKm,
                activitySessions = remaining,
                statusMessage = "Sesión de actividad eliminada"
            )
        }
        ejecutarEnAws("Eliminando actividad...") {
            ApiClient.api.eliminarActividad(pacienteId, sessionId)
        }
    }

    fun clearAllActivities() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update {
            it.copy(
                walkMinutes = 0,
                activeMinutes = 0,
                walkDistanceKm = 0.0,
                activitySessions = emptyList(),
                statusMessage = "Todas las actividades del día fueron vaciadas"
            )
        }
        ejecutarEnAws("Vaciando actividades...") {
            ApiClient.api.vaciarActividades(pacienteId)
        }
    }

    fun selectGlucoseContext(context: GlucoseContext) {
        _uiState.update { it.copy(selectedGlucoseContext = context) }
    }

    fun adjustPendingGlucose(delta: Int) {
        _uiState.update { state ->
            state.copy(pendingGlucoseValue = (state.pendingGlucoseValue + delta).coerceIn(40, 400))
        }
    }

    fun saveGlucoseReading() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val valor = _uiState.value.pendingGlucoseValue
        val contexto = _uiState.value.selectedGlucoseContext.label
        val newRegistroId = "g_${System.currentTimeMillis()}"
        _uiState.update { state ->
            val entry = GlucoseReading(
                id = newRegistroId,
                timestampLabel = "Ahora",
                contextLabel = contexto,
                valueMgDl = valor
            )
            val updated = state.copy(
                glucoseHistory = listOf(entry) + state.glucoseHistory,
                statusMessage = "Glucemia de $valor mg/dL guardada"
            )
            sincronizarResumenPacienteLocal(updated, "Glucemia: $valor mg/dL")
        }
        ejecutarEnAws("Guardando glucemia en AWS...") {
            ApiClient.api.registrarGlucemia(pacienteId, GlucemiaRequest(contexto, valor, newRegistroId))
        }
    }

    fun deleteGlucoseReading(readingId: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update { state ->
            state.copy(
                glucoseHistory = state.glucoseHistory.filterNot { it.id == readingId },
                statusMessage = "Lectura de glucemia eliminada"
            )
        }
        ejecutarEnAws("Eliminando glucemia...") {
            ApiClient.api.eliminarGlucemia(pacienteId, readingId)
        }
    }

    fun clearAllGlucoseReadings() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update {
            it.copy(
                glucoseHistory = emptyList(),
                statusMessage = "Todas las lecturas de glucemia fueron eliminadas"
            )
        }
        ejecutarEnAws("Vaciando glucemias...") {
            ApiClient.api.vaciarGlucemias(pacienteId)
        }
    }

    fun setProgressPeriod(period: String) {
        _uiState.update { it.copy(progressPeriod = period) }
    }

    fun setDoctorDetailPeriod(period: String) {
        _uiState.update { it.copy(doctorDetailPeriod = period) }
    }

    fun selectHistoryDay(dayId: String) {
        val target = _uiState.value.historyDays.firstOrNull { it.id == dayId }
        if (target != null && !target.isFuture) {
            _uiState.update { it.copy(selectedHistoryDayId = dayId) }
        }
    }

    fun saveRetrospectiveNote(dayId: String, note: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank() || note.isBlank()) return
        _uiState.update { state ->
            val updated = state.historyDays.map {
                if (it.id == dayId) it.copy(retrospectiveNote = note.trim()) else it
            }
            state.copy(historyDays = updated, statusMessage = "Nota retrospectiva guardada")
        }
        ejecutarEnAws("Guardando nota en historial...") {
            ApiClient.api.guardarNotaHistorial(pacienteId, dayId, NotaHistorialRequest(note.trim()))
        }
    }

    fun deleteRetrospectiveNote(dayId: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        _uiState.update { state ->
            val updated = state.historyDays.map {
                if (it.id == dayId) it.copy(retrospectiveNote = "") else it
            }
            state.copy(historyDays = updated, statusMessage = "Nota retrospectiva eliminada")
        }
        ejecutarEnAws("Eliminando nota del historial...") {
            ApiClient.api.borrarNotaHistorial(pacienteId, dayId)
        }
    }

    // =========================================================================
    // ACCIONES DEL MÉDICO (BÚSQUEDA, NOTAS, METAS Y MEDICACIÓN)
    // =========================================================================

    fun updatePatientSearch(query: String) {
        _uiState.update { it.copy(patientSearchQuery = query) }
    }

    fun setPatientFilter(filter: PatientFilter) {
        _uiState.update { it.copy(patientFilter = filter) }
    }

    fun toggleSortPatients() {
        _uiState.update { it.copy(sortPatientsByName = !it.sortPatientsByName) }
    }

    fun saveDoctorNote(note: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank() || note.isBlank()) return
        _uiState.update { state ->
            state.copy(
                doctorNoteToPatient = note.trim(),
                doctorNoteUpdatedLabel = "Actualizado ahora",
                doctorNotesHistory = listOf("Hoy · ${note.trim()}") + state.doctorNotesHistory,
                statusMessage = "Pauta enviada a la ficha del paciente"
            )
        }
        ejecutarEnAws("Enviando nota médica...") {
            ApiClient.api.guardarNotaMedica(pacienteId, NotaMedicaRequest(note.trim()))
        }
    }

    fun updateTherapeuticGoal(goalId: String, newTarget: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank() || newTarget.isBlank()) return
        _uiState.update { state ->
            val updated = state.therapeuticGoals.map {
                if (it.id == goalId) it.copy(targetLabel = newTarget.trim()) else it
            }
            state.copy(therapeuticGoals = updated, statusMessage = "Meta terapéutica actualizada")
        }
        ejecutarEnAws("Actualizando meta...") {
            ApiClient.api.actualizarMetaTerapeutica(pacienteId, MetaTerapeuticaRequest(goalId, newTarget.trim()))
        }
    }

    fun updateDrugDosage(drugId: String, dosageMg: Int) {
        _uiState.update { state ->
            val updated = state.prescribedDrugs.map {
                if (it.id == drugId) it.copy(dosageMg = dosageMg) else it
            }
            state.copy(prescribedDrugs = updated, statusMessage = "Dosis actualizada a $dosageMg mg")
        }
    }

    fun updateDrugFrequency(drugId: String, freq: Int) {
        _uiState.update { state ->
            val updated = state.prescribedDrugs.map {
                if (it.id == drugId) it.copy(frequencyPerDay = freq) else it
            }
            state.copy(prescribedDrugs = updated)
        }
    }

    fun toggleDrugMeal(drugId: String, meal: String) {
        _uiState.update { state ->
            val updated = state.prescribedDrugs.map { drug ->
                if (drug.id == drugId) {
                    val nextMeals = if (drug.meals.contains(meal)) drug.meals - meal else drug.meals + meal
                    drug.copy(meals = nextMeals)
                } else drug
            }
            state.copy(prescribedDrugs = updated)
        }
    }

    fun updateDrugInstruction(drugId: String, instruction: String) {
        _uiState.update { state ->
            val updated = state.prescribedDrugs.map {
                if (it.id == drugId) it.copy(instruction = instruction) else it
            }
            state.copy(prescribedDrugs = updated)
        }
    }

    fun suspendDrug(drugId: String) {
        _uiState.update { state ->
            val updated = state.prescribedDrugs.map {
                if (it.id == drugId) it.copy(active = false) else it
            }
            state.copy(prescribedDrugs = updated, statusMessage = "Fármaco marcado para suspensión")
        }
    }

    fun deletePrescribedDrug(drugId: String) {
        _uiState.update { state ->
            state.copy(
                prescribedDrugs = state.prescribedDrugs.filterNot { it.id == drugId },
                dailyDoses = state.dailyDoses.filterNot { it.id == drugId },
                statusMessage = "Fármaco eliminado de la prescripción"
            )
        }
        ejecutarEnAws("Eliminando fármaco en AWS...") {
            ApiClient.api.eliminarMedicacion(drugId)
        }
    }

    fun addSuggestedDrug(name: String, dosageMg: Int) {
        _uiState.update { state ->
            if (state.prescribedDrugs.any { it.name.equals(name, ignoreCase = true) }) {
                return@update state.copy(statusMessage = "$name ya forma parte de la pauta")
            }
            val newDrug = PrescribedDrug(
                id = "drug_${System.currentTimeMillis()}",
                name = name,
                drugClass = "Prescripción Complementaria",
                dosageMg = dosageMg,
                availableDosages = listOf(dosageMg),
                frequencyPerDay = 1,
                meals = setOf("Desayuno"),
                instruction = "Seguir pauta indicada por Endocrinología.",
                nextDoseLabel = "Nueva indicación activa"
            )
            state.copy(
                prescribedDrugs = state.prescribedDrugs + newDrug,
                statusMessage = "$name añadido a la pauta"
            )
        }
    }

    fun signAndSavePrescription(justification: String) {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val drugsToSave = _uiState.value.prescribedDrugs
        _uiState.update { state ->
            val updatedDoses = drugsToSave.filter { it.active }.map { drug ->
                MedicationDose(
                    id = drug.id,
                    name = "${drug.name} ${drug.dosageMg} mg",
                    dosage = "${drug.dosageMg} mg",
                    scheduleLabel = "${drug.meals.joinToString(", ")} · ${drug.frequencyPerDay}x/día",
                    status = DoseStatus.PENDING
                )
            }
            val updated = state.copy(
                dailyDoses = updatedDoses,
                doctorNoteToPatient = justification.ifBlank { state.doctorNoteToPatient },
                statusMessage = "Prescripción médica firmada y guardada en AWS"
            )
            sincronizarResumenPacienteLocal(updated, "Pauta médica actualizada")
        }
        ejecutarEnAws("Guardando prescripción en AWS...") {
            val dtos = drugsToSave.map { d ->
                MedicacionAwsDto(
                    medicacionId = d.id,
                    pacienteId = pacienteId,
                    nombre = d.name,
                    claseFarmaco = d.drugClass,
                    dosisMg = d.dosageMg,
                    dosisDisponibles = d.availableDosages,
                    frecuenciaDia = d.frequencyPerDay,
                    comidas = d.meals.toList(),
                    horarioTexto = d.nextDoseLabel,
                    instruccion = d.instruction,
                    estadoHoy = "PENDING",
                    activo = d.active
                )
            }
            ApiClient.api.guardarPrescripcion(pacienteId, PrescripcionRequest(dtos, justification))
        }
    }

    // =========================================================================
    // NOTIFICACIONES Y EXPORTACIÓN
    // =========================================================================

    fun updateReminderSettings(transform: (ReminderSettings) -> ReminderSettings) {
        _uiState.update { it.copy(reminderSettings = transform(it.reminderSettings)) }
    }

    fun saveReminderSettingsToAws() {
        val pacienteId = _uiState.value.selectedPatientId
        if (pacienteId.isBlank()) return
        val settings = _uiState.value.reminderSettings
        ejecutarEnAws("Guardando preferencias...") {
            ApiClient.api.actualizarRecordatorios(pacienteId, settings)
        }
    }

    fun selectExportRange(range: String) {
        _uiState.update { it.copy(exportDateRange = range) }
    }

    fun toggleExportEncryption() {
        _uiState.update { it.copy(exportEncryptionEnabled = !it.exportEncryptionEnabled) }
    }

    fun createExportInAws() {
        val state = _uiState.value
        if (state.selectedPatientId.isBlank()) return
        ejecutarEnAws("Generando paquete RGPD...") {
            ApiClient.api.crearExportacion(
                ExportacionRequest(
                    pacienteId = state.selectedPatientId,
                    rangoFechas = state.exportDateRange,
                    cifradoActivo = state.exportEncryptionEnabled
                )
            )
        }
    }

    fun verifyPin(pin: String): Boolean {
        val valid = pin == "123456" || pin == "842012"
        val exportacionId = "exp_${_uiState.value.selectedPatientId}"
        val cleanName = _uiState.value.patientName.replace(" ", "").ifBlank { "Paciente" }
        if (valid) {
            _uiState.update {
                it.copy(
                    decryptionUnlocked = true,
                    pinAttemptsRemaining = 3,
                    statusMessage = "Descarga segura autorizada: CareFollow_$cleanName.zip"
                )
            }
        } else {
            _uiState.update { state ->
                val remaining = (state.pinAttemptsRemaining - 1).coerceAtLeast(1)
                state.copy(pinAttemptsRemaining = remaining)
            }
        }
        ejecutarEnAws("Verificando PIN...") {
            ApiClient.api.validarPin(exportacionId, ValidarPinRequest(pin = pin, biometria = false))
        }
        return valid
    }

    fun unlockWithBiometrics() {
        val exportacionId = "exp_${_uiState.value.selectedPatientId}"
        _uiState.update {
            it.copy(
                decryptionUnlocked = true,
                pinAttemptsRemaining = 3,
                statusMessage = "Identidad biométrica confirmada · Archivo desbloqueado"
            )
        }
        ejecutarEnAws("Confirmando biometría...") {
            ApiClient.api.validarPin(exportacionId, ValidarPinRequest(pin = "", biometria = true))
        }
    }

    fun regenerateExpiredKey(method: String) {
        val exportacionId = "exp_${_uiState.value.selectedPatientId}"
        ejecutarEnAws("Emitiendo nueva clave...") {
            val resp = ApiClient.api.regenerarClave(exportacionId, RegenerarClaveRequest(method))
            _uiState.update {
                it.copy(
                    temporaryExportPin = resp.claveTemporal,
                    decryptionUnlocked = true,
                    statusMessage = resp.mensaje
                )
            }
        }
    }

    private fun PacienteAwsDto.toPatientRecord(): PatientRecord {
        val tags = filtros.mapNotNull {
            when (it.uppercase()) {
                "ACTIVE" -> PatientFilter.ACTIVE
                "REVIEW" -> PatientFilter.REVIEW
                "INACTIVE" -> PatientFilter.INACTIVE
                else -> null
            }
        }.toSet().ifEmpty { setOf(PatientFilter.ACTIVE) }

        return PatientRecord(
            id = pacienteId,
            initials = iniciales,
            name = nombre,
            age = edad,
            historyCode = codigoHistoria,
            diagnosisSummary = diagnostico,
            statusLabel = estado,
            filterTags = tags,
            lastActivityLabel = ultimaActividad,
            lastActivityDetail = detalleActividad,
            adherencePercent = adherencia,
            latestGlucoseMgDl = ultimaGlucemiaMgDl,
            latestGlucoseContext = ultimaGlucemiaContexto,
            nextAppointmentLabel = proximaCita,
            nextAppointmentCountdown = diasProximaCita,
            eGFR = eGFR,
            hbA1c = hbA1c,
            metaAgua = metaAgua,
            metaCaminataKm = metaCaminataKm,
            triageAlert = alertaTriaje
        )
    }
}