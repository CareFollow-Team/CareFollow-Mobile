package com.carefollow.app.model

enum class UserRole {
    PATIENT,
    DOCTOR
}

enum class DoseStatus {
    TAKEN,
    PENDING,
    OMITTED
}

enum class PatientFilter {
    ALL,
    ACTIVE,
    REVIEW,
    INACTIVE
}

enum class GlucoseContext(val label: String) {
    FASTING("En Ayunas"),
    BEFORE_MEAL("Antes de comer"),
    POSTPRANDIAL("2h Posprandial"),
    BEDTIME("Antes de dormir")
}

enum class ActivityCategory(val label: String) {
    WALKING("Caminata"),
    BIKE("Bicicleta estática"),
    WEIGHTS("Pesas suaves"),
    STRETCHING("Aeróbicos / Estir.")
}

data class MedicationDose(
    val id: String,
    val name: String,
    val dosage: String,
    val scheduleLabel: String,
    val status: DoseStatus,
    val omitReason: String? = null
)

data class PrescribedDrug(
    val id: String,
    val name: String,
    val drugClass: String,
    val dosageMg: Int,
    val availableDosages: List<Int>,
    val frequencyPerDay: Int,
    val meals: Set<String>,
    val instruction: String,
    val nextDoseLabel: String,
    val active: Boolean = true
)

data class GlucoseReading(
    val id: String,
    val timestampLabel: String,
    val contextLabel: String,
    val valueMgDl: Int
)

data class ActivitySession(
    val id: String,
    val title: String,
    val category: ActivityCategory,
    val durationMinutes: Int,
    val distanceKm: Double? = null
)

data class TherapeuticGoal(
    val id: String,
    val title: String,
    val targetLabel: String,
    val subtitle: String,
    val tag: String
)

data class PatientRecord(
    val id: String = "",
    val initials: String = "--",
    val name: String = "",
    val age: Int = 0,
    val historyCode: String = "",
    val diagnosisSummary: String = "",
    val statusLabel: String = "",
    val filterTags: Set<PatientFilter> = emptySet(),
    val lastActivityLabel: String = "",
    val lastActivityDetail: String = "",
    val adherencePercent: Int = 0,
    val latestGlucoseMgDl: Int = 0,
    val latestGlucoseContext: String = "",
    val nextAppointmentLabel: String = "",
    val nextAppointmentCountdown: String = "",
    val eGFR: Int = 0,
    val hbA1c: String = "",
    val metaAgua: Int = 8,
    val metaCaminataKm: Double = 5.0,
    val triageAlert: String? = null
)

data class DailyHistoryRecord(
    val id: String = "",
    val dayShort: String = "",
    val dayNumber: String = "",
    val fullDateLabel: String = "Sin historial registrado",
    val isToday: Boolean = false,
    val isFuture: Boolean = false,
    val completedHabits: Int = 0,
    val totalHabits: Int = 4,
    val fastingGlucose: Int = 0,
    val postMealGlucose: Int = 0,
    val mealNote: String = "",
    val glassesTaken: Int = 0,
    val walkKm: Double = 0.0,
    val walkMinutes: Int = 0,
    val moodQuote: String = "",
    val retrospectiveNote: String = ""
)

data class ReminderSettings(
    val masterMedicationEnabled: Boolean = true,
    val breakfastTime: String = "08:00 AM",
    val dinnerTime: String = "20:00 PM",
    val postprandialGlucoseEnabled: Boolean = true,
    val hydrationEnabled: Boolean = true,
    val hydrationIntervalLabel: String = "Cada 2 horas (09:00 a 21:00)",
    val nightDndEnabled: Boolean = true,
    val shareRealtimeWithDoctor: Boolean = true,
    val biometricUnlockEnabled: Boolean = false,
    val emergencyContactName: String = "",
    val emergencyContactRelation: String = "",
    val emergencyContactPhone: String = ""
)
