package com.carefollow.app.navigation

object CareFollowRoutes {
    const val ROLE_SELECTION = "role_selection"

    // Patient Tab Routes
    const val PATIENT_HOME = "patient_home"
    const val PATIENT_DAILY_LOG = "patient_daily_log"
    const val PATIENT_PROGRESS = "patient_progress"
    const val PATIENT_HISTORY = "patient_history"

    // Patient Stack Routes
    const val PATIENT_TREATMENT = "patient_treatment"
    const val NOTIFICATIONS_PRIVACY = "notifications_privacy"
    const val DOWNLOAD_DATA_COPY = "download_data_copy"
    const val AUTHORIZE_DECRYPTION = "authorize_decryption"
    const val INCORRECT_PIN = "incorrect_pin"
    const val EXPIRED_KEY = "expired_key"

    // Doctor Tab Routes
    const val DOCTOR_DASHBOARD = "doctor_dashboard"
    const val DOCTOR_PATIENTS = "doctor_patients"
    const val DOCTOR_PATIENT_DETAIL = "doctor_patient_detail"

    // Doctor Stack Routes
    const val DOCTOR_ADJUST_MEDICATION = "doctor_adjust_medication"

    // Shared Stack Routes
    const val CLINICAL_REPORT_PREVIEW = "clinical_report_preview"
    const val PATIENT_REGISTER = "patient_register"
    const val PATIENT_EDIT = "patient_edit/{pacienteId}"

    fun patientEditRoute(pacienteId: String): String = "patient_edit/$pacienteId"
}
