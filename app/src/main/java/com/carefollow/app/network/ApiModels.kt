package com.carefollow.app.network

import com.carefollow.app.model.ReminderSettings

// =========================================================================
// Modelos JSON (DTOs) simples para enviar y recibir datos de AWS API Gateway
// =========================================================================

data class PacientesListResponse(
    val pacientes: List<PacienteAwsDto> = emptyList()
)

data class PacienteDetalleResponse(
    val paciente: PacienteAwsDto? = null,
    val medicaciones: List<MedicacionAwsDto> = emptyList(),
    val glucemias: List<GlucemiaAwsDto> = emptyList(),
    val historial: List<HistorialAwsDto> = emptyList(),
    val exportacion: ExportacionAwsDto? = null
)

data class PacienteAwsDto(
    val pacienteId: String = "",
    val iniciales: String = "--",
    val nombre: String = "",
    val edad: Int = 0,
    val codigoHistoria: String = "",
    val diagnostico: String = "",
    val estado: String = "",
    val filtros: List<String> = emptyList(),
    val ultimaActividad: String = "",
    val detalleActividad: String = "",
    val adherencia: Int = 0,
    val ultimaGlucemiaMgDl: Int = 0,
    val ultimaGlucemiaContexto: String = "",
    val proximaCita: String = "",
    val diasProximaCita: String = "",
    val eGFR: Int = 0,
    val hbA1c: String = "",
    val alertaTriaje: String? = null,
    val vasosAgua: Int = 0,
    val metaAgua: Int = 8,
    val caminataKm: Double = 0.0,
    val metaCaminataKm: Double = 5.0,
    val caminataMin: Int = 0,
    val notaMedica: String? = null,
    val notaMedicaFecha: String? = null,
    val historialNotasMedicas: List<String>? = null,
    val sesionesActividad: List<SesionActividadAwsDto>? = null,
    val metasTerapeuticas: List<MetaTerapeuticaAwsDto>? = null,
    val recordatorios: ReminderSettings? = null
)

data class SesionActividadAwsDto(
    val id: String = "",
    val titulo: String = "",
    val categoria: String = "Caminata",
    val duracionMin: Int = 0,
    val distanciaKm: Double? = null
)

data class MetaTerapeuticaAwsDto(
    val id: String = "",
    val titulo: String = "",
    val objetivo: String = "",
    val subtitulo: String = "",
    val etiqueta: String = ""
)

data class MedicacionAwsDto(
    val medicacionId: String = "",
    val pacienteId: String = "",
    val nombre: String = "",
    val claseFarmaco: String = "",
    val dosisMg: Int = 500,
    val dosisDisponibles: List<Int> = listOf(500, 850, 1000),
    val frecuenciaDia: Int = 1,
    val comidas: List<String> = listOf("Desayuno"),
    val horarioTexto: String = "",
    val instruccion: String = "",
    val estadoHoy: String = "PENDING",
    val motivoOmision: String? = null,
    val activo: Boolean = true
)

data class GlucemiaAwsDto(
    val pacienteId: String = "",
    val registroId: String = "",
    val fechaHora: String = "",
    val contexto: String = "",
    val valorMgDl: Int = 0
)

data class HistorialAwsDto(
    val pacienteId: String = "",
    val diaId: String = "",
    val diaCorto: String = "",
    val numeroDia: String = "",
    val fechaCompleta: String = "",
    val esHoy: Boolean = false,
    val esFuturo: Boolean = false,
    val habitosCompletados: Int = 0,
    val glucosaAyunas: Int = 0,
    val glucosaPosprandial: Int = 0,
    val notaComida: String = "",
    val vasosAgua: Int = 0,
    val caminataKm: Double = 0.0,
    val caminataMin: Int = 0,
    val estadoAnimo: String = "",
    val notaRetrospectiva: String = ""
)

data class ExportacionAwsDto(
    val exportacionId: String = "",
    val pacienteId: String = "",
    val rangoFechas: String = "Últimos 3 meses",
    val cifradoActivo: Boolean = true,
    val claveTemporal: String = "",
    val intentosRestantes: Int = 3,
    val desbloqueado: Boolean = false,
    val caducada: Boolean = false
)

// --- Requests (Cuerpos JSON para POST y PUT) ---

data class PacienteFormRequest(
    val nombre: String,
    val edad: Int,
    val codigoHistoria: String,
    val diagnostico: String,
    val estado: String,
    val metaAgua: Int,
    val metaCaminataKm: Double,
    val hbA1c: String,
    val eGFR: Int,
    val proximaCita: String
)

data class PacienteCreadoResponse(
    val mensaje: String = "",
    val paciente: PacienteAwsDto? = null
)

data class AguaRequest(val vasosAgua: Int)

data class ActividadRequest(
    val categoria: String,
    val minutos: Int,
    val id: String? = null
)

data class GlucemiaRequest(
    val contexto: String,
    val valorMgDl: Int,
    val registroId: String? = null
)

data class EstadoMedicacionRequest(
    val estadoHoy: String,
    val motivoOmision: String? = null
)

data class NotaMedicaRequest(val nota: String)

data class MetaTerapeuticaRequest(
    val metaId: String,
    val nuevoObjetivo: String
)

data class PrescripcionRequest(
    val medicaciones: List<MedicacionAwsDto>,
    val justificacion: String
)

data class NotaHistorialRequest(val notaRetrospectiva: String)

data class ExportacionRequest(
    val pacienteId: String,
    val rangoFechas: String,
    val cifradoActivo: Boolean
)

data class ValidarPinRequest(
    val pin: String = "",
    val biometria: Boolean = false
)

data class ValidarPinResponse(
    val valido: Boolean = false,
    val intentosRestantes: Int = 2,
    val claveTemporal: String? = null,
    val mensaje: String = ""
)

data class RegenerarClaveRequest(val metodo: String)

data class RegenerarClaveResponse(
    val claveTemporal: String = "",
    val mensaje: String = ""
)

data class MensajeResponse(
    val mensaje: String = ""
)
