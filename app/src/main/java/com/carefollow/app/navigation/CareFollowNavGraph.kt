package com.carefollow.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.carefollow.app.model.UserRole
import com.carefollow.app.ui.components.ApiErrorBanner
import com.carefollow.app.ui.components.CareFollowLoadingOverlay
import com.carefollow.app.ui.components.DoctorBottomBar
import com.carefollow.app.ui.components.DoctorTopBar
import com.carefollow.app.ui.components.PatientBottomBar
import com.carefollow.app.ui.components.PatientTopBar
import com.carefollow.app.ui.components.StackTopBar
import com.carefollow.app.ui.screens.*
import com.carefollow.app.ui.theme.Surface
import com.carefollow.app.viewmodel.CareFollowViewModel
import kotlinx.coroutines.launch

@Composable
fun CareFollowNavGraph(
    viewModel: CareFollowViewModel,
    navController: NavHostController = rememberNavController()
) {
    val state by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: CareFollowRoutes.ROLE_SELECTION

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val patientTabRoutes = setOf(
        CareFollowRoutes.PATIENT_HOME,
        CareFollowRoutes.PATIENT_DAILY_LOG,
        CareFollowRoutes.PATIENT_PROGRESS,
        CareFollowRoutes.PATIENT_HISTORY
    )
    val doctorTabRoutes = setOf(
        CareFollowRoutes.DOCTOR_DASHBOARD,
        CareFollowRoutes.DOCTOR_PATIENTS,
        CareFollowRoutes.DOCTOR_PATIENT_DETAIL
    )

    Scaffold(
        containerColor = Surface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            when (currentRoute) {
                CareFollowRoutes.ROLE_SELECTION -> Unit
                in patientTabRoutes -> PatientTopBar(
                    subtitle = when (currentRoute) {
                        CareFollowRoutes.PATIENT_DAILY_LOG -> "Registro Diario"
                        CareFollowRoutes.PATIENT_PROGRESS -> "Mi Evolución"
                        CareFollowRoutes.PATIENT_HISTORY -> "Calendario de Hábitos"
                        else -> "Cuidado Diario Compartido"
                    },
                    patientInitials = state.selectedPatient.initials,
                    onSwitchRole = {
                        navController.navigate(CareFollowRoutes.ROLE_SELECTION) {
                            launchSingleTop = true
                        }
                    },
                    onOpenProfile = {
                        navController.navigate(CareFollowRoutes.NOTIFICATIONS_PRIVACY)
                    },
                    onRefresh = { viewModel.cargarDatosDesdeAws() }
                )
                in doctorTabRoutes -> DoctorTopBar(
                    activePatientFirstName = state.patientName.substringBefore(" "),
                    onSwitchToPatient = {
                        viewModel.enterAsPatient(state.selectedPatientId)
                        navController.navigate(CareFollowRoutes.PATIENT_HOME) {
                            popUpTo(CareFollowRoutes.ROLE_SELECTION)
                        }
                    },
                    onRefresh = { viewModel.cargarDatosDesdeAws() }
                )
                CareFollowRoutes.PATIENT_TREATMENT -> StackTopBar(
                    title = "Mi Tratamiento",
                    subtitle = "Pauta de ${state.doctorName}",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.DOCTOR_ADJUST_MEDICATION -> StackTopBar(
                    title = "Ajustar Medicación",
                    subtitle = "${state.selectedPatient.name} · ${state.selectedPatient.historyCode}",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.CLINICAL_REPORT_PREVIEW -> StackTopBar(
                    title = "Vista Previa del Informe",
                    subtitle = "${state.patientName} · PDF Oficial",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.NOTIFICATIONS_PRIVACY -> StackTopBar(
                    title = "Notificaciones y Privacidad",
                    subtitle = "Preferencias de ${state.patientName}",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.DOWNLOAD_DATA_COPY -> StackTopBar(
                    title = "Descargar Copia de Datos",
                    subtitle = "Portabilidad RGPD Art. 20",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.AUTHORIZE_DECRYPTION -> StackTopBar(
                    title = "Autorizar Descifrado",
                    subtitle = "Seguridad AES-256",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.INCORRECT_PIN -> StackTopBar(
                    title = "Validación Requerida",
                    subtitle = "Control de Acceso",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.EXPIRED_KEY -> StackTopBar(
                    title = "Clave Caducada",
                    subtitle = "Regeneración Segura",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.PATIENT_REGISTER -> StackTopBar(
                    title = "Registrar Paciente",
                    subtitle = "Guardar en AWS DynamoDB",
                    onBack = { navController.popBackStack() }
                )
                CareFollowRoutes.PATIENT_EDIT -> StackTopBar(
                    title = "Editar Paciente",
                    subtitle = "Actualizar datos en AWS",
                    onBack = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            when (currentRoute) {
                in patientTabRoutes -> PatientBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { target ->
                        navController.navigate(target) {
                            popUpTo(CareFollowRoutes.PATIENT_HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                in doctorTabRoutes -> DoctorBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { target ->
                        navController.navigate(target) {
                            popUpTo(CareFollowRoutes.DOCTOR_DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                else -> Unit
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (state.apiError != null) {
                    ApiErrorBanner(
                        errorMessage = state.apiError ?: "",
                        onRetry = { viewModel.cargarDatosDesdeAws() },
                        onDismiss = { viewModel.clearApiError() }
                    )
                }
                NavHost(
                    navController = navController,
                    startDestination = CareFollowRoutes.ROLE_SELECTION,
                    modifier = Modifier.weight(1f)
                ) {
            composable(CareFollowRoutes.ROLE_SELECTION) {
                RoleSelectionScreen(
                    patients = state.patients,
                    selectedPatientId = state.selectedPatientId,
                    onSelectPatient = { patientId ->
                        viewModel.enterAsPatient(patientId)
                        navController.navigate(CareFollowRoutes.PATIENT_HOME) {
                            launchSingleTop = true
                        }
                    },
                    onRegisterNewPatient = {
                        viewModel.selectRole(UserRole.PATIENT)
                        navController.navigate(CareFollowRoutes.PATIENT_REGISTER)
                    },
                    onSelectDoctor = {
                        viewModel.selectRole(UserRole.DOCTOR)
                        navController.navigate(CareFollowRoutes.DOCTOR_DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAccessibilityHelp = {
                        navController.navigate(CareFollowRoutes.NOTIFICATIONS_PRIVACY)
                    }
                )
            }

            composable(CareFollowRoutes.PATIENT_REGISTER) {
                PatientFormScreen(
                    existingPatient = null,
                    onSave = { request ->
                        viewModel.registrarPaciente(request) {
                            if (state.activeRole == UserRole.DOCTOR) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(CareFollowRoutes.PATIENT_HOME) {
                                    popUpTo(CareFollowRoutes.ROLE_SELECTION)
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            composable(
                route = CareFollowRoutes.PATIENT_EDIT,
                arguments = listOf(navArgument("pacienteId") { type = NavType.StringType })
            ) { entry ->
                val pacienteId = entry.arguments?.getString("pacienteId") ?: state.selectedPatientId
                val patientToEdit = state.patients.firstOrNull { it.id == pacienteId } ?: state.selectedPatient
                PatientFormScreen(
                    existingPatient = patientToEdit,
                    onSave = { request ->
                        viewModel.editarPaciente(pacienteId, request) {
                            navController.popBackStack()
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            composable(CareFollowRoutes.PATIENT_HOME) {
                PatientHomeScreen(
                    state = state,
                    onAddWater = { viewModel.addWaterGlass() },
                    onRemoveWater = { viewModel.removeWaterGlass() },
                    onResetWater = { viewModel.resetWaterGlasses() },
                    onConfirmDose = { viewModel.confirmDose(it) },
                    onUndoDose = { viewModel.undoDose(it) },
                    onEditMyProfile = {
                        if (state.selectedPatientId.isNotBlank()) {
                            navController.navigate(CareFollowRoutes.patientEditRoute(state.selectedPatientId))
                        }
                    },
                    onOpenDailyLog = {
                        navController.navigate(CareFollowRoutes.PATIENT_DAILY_LOG) {
                            popUpTo(CareFollowRoutes.PATIENT_HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenTreatment = { navController.navigate(CareFollowRoutes.PATIENT_TREATMENT) },
                    onOpenProgress = {
                        navController.navigate(CareFollowRoutes.PATIENT_PROGRESS) {
                            popUpTo(CareFollowRoutes.PATIENT_HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(CareFollowRoutes.PATIENT_DAILY_LOG) {
                PatientDailyLogScreen(
                    state = state,
                    onAddWater = { viewModel.addWaterGlass() },
                    onRemoveWater = { viewModel.removeWaterGlass() },
                    onResetWater = { viewModel.resetWaterGlasses() },
                    onConfirmDose = { viewModel.confirmDose(it) },
                    onOmitDose = { id, reason -> viewModel.omitDose(id, reason) },
                    onUndoDose = { viewModel.undoDose(it) },
                    onSelectActivityCategory = { viewModel.selectActivityCategory(it) },
                    onAddQuickActivity = { viewModel.addQuickActivity(it) },
                    onDeleteActivity = { viewModel.deleteActivitySession(it) },
                    onClearActivities = { viewModel.clearAllActivities() },
                    onSelectGlucoseContext = { viewModel.selectGlucoseContext(it) },
                    onAdjustGlucose = { viewModel.adjustPendingGlucose(it) },
                    onSaveGlucose = { viewModel.saveGlucoseReading() },
                    onDeleteGlucose = { viewModel.deleteGlucoseReading(it) },
                    onClearGlucose = { viewModel.clearAllGlucoseReadings() },
                    onSyncDailyLog = {
                        showMessage("Registro diario sincronizado con ${state.doctorName}")
                        navController.navigate(CareFollowRoutes.PATIENT_HOME) {
                            popUpTo(CareFollowRoutes.PATIENT_HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(CareFollowRoutes.PATIENT_PROGRESS) {
                PatientProgressScreen(
                    state = state,
                    onBackToHome = {
                        navController.navigate(CareFollowRoutes.PATIENT_HOME) {
                            popUpTo(CareFollowRoutes.PATIENT_HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onSelectPeriod = { viewModel.setProgressPeriod(it) },
                    onDownloadWeeklyPdf = { navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) },
                    onShareDigitalReport = {
                        showMessage("Informe compartido con ${state.doctorName}")
                        navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW)
                    }
                )
            }

            composable(CareFollowRoutes.PATIENT_HISTORY) {
                PatientHistoryScreen(
                    state = state,
                    onSelectDay = { viewModel.selectHistoryDay(it) },
                    onExportDayPdf = { navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) },
                    onSaveRetrospectiveNote = { dayId, note -> viewModel.saveRetrospectiveNote(dayId, note) },
                    onDeleteRetrospectiveNote = { dayId -> viewModel.deleteRetrospectiveNote(dayId) }
                )
            }

            composable(CareFollowRoutes.PATIENT_TREATMENT) {
                PatientTreatmentScreen(
                    state = state,
                    onOpenPreviousReport = { navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.DOCTOR_DASHBOARD) {
                DoctorDashboardScreen(
                    state = state,
                    onReviewPatient = { patientId ->
                        viewModel.selectPatient(patientId)
                        navController.navigate(CareFollowRoutes.DOCTOR_PATIENT_DETAIL)
                    },
                    onExploreAllPatients = { navController.navigate(CareFollowRoutes.DOCTOR_PATIENTS) },
                    onAddPatient = { navController.navigate(CareFollowRoutes.PATIENT_REGISTER) },
                    onOpenNewPrescription = { navController.navigate(CareFollowRoutes.DOCTOR_ADJUST_MEDICATION) },
                    onOpenCohortReport = { navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) }
                )
            }

            composable(CareFollowRoutes.DOCTOR_PATIENTS) {
                DoctorPatientsScreen(
                    state = state,
                    onSearchChange = { viewModel.updatePatientSearch(it) },
                    onSelectFilter = { viewModel.setPatientFilter(it) },
                    onToggleSort = { viewModel.toggleSortPatients() },
                    onAddPatient = { navController.navigate(CareFollowRoutes.PATIENT_REGISTER) },
                    onEditPatient = { patientId ->
                        navController.navigate(CareFollowRoutes.patientEditRoute(patientId))
                    },
                    onDeletePatient = { patientId ->
                        viewModel.eliminarPaciente(patientId)
                    },
                    onOpenPatientDetail = { patientId ->
                        viewModel.selectPatient(patientId)
                        navController.navigate(CareFollowRoutes.DOCTOR_PATIENT_DETAIL)
                    }
                )
            }

            composable(CareFollowRoutes.DOCTOR_PATIENT_DETAIL) {
                DoctorPatientDetailScreen(
                    state = state,
                    onBackToPatients = {
                        navController.navigate(CareFollowRoutes.DOCTOR_PATIENTS) {
                            popUpTo(CareFollowRoutes.DOCTOR_DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onEditPatient = { patientId ->
                        navController.navigate(CareFollowRoutes.patientEditRoute(patientId))
                    },
                    onDeletePatient = { patientId ->
                        viewModel.eliminarPaciente(patientId) {
                            navController.navigate(CareFollowRoutes.DOCTOR_PATIENTS) {
                                popUpTo(CareFollowRoutes.DOCTOR_PATIENTS) { inclusive = true }
                            }
                        }
                    },
                    onSelectPeriod = { viewModel.setDoctorDetailPeriod(it) },
                    onSaveNote = { viewModel.saveDoctorNote(it) },
                    onUpdateGoal = { id, target -> viewModel.updateTherapeuticGoal(id, target) },
                    onOpenReportPreview = { navController.navigate(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) },
                    onOpenAdjustMedication = { navController.navigate(CareFollowRoutes.DOCTOR_ADJUST_MEDICATION) }
                )
            }

            composable(CareFollowRoutes.DOCTOR_ADJUST_MEDICATION) {
                DoctorAdjustMedicationScreen(
                    state = state,
                    onUpdateDosage = { id, mg -> viewModel.updateDrugDosage(id, mg) },
                    onUpdateFrequency = { id, freq -> viewModel.updateDrugFrequency(id, freq) },
                    onToggleMeal = { id, meal -> viewModel.toggleDrugMeal(id, meal) },
                    onUpdateInstruction = { id, instr -> viewModel.updateDrugInstruction(id, instr) },
                    onSuspendDrug = { viewModel.suspendDrug(it) },
                    onDeleteDrug = { viewModel.deletePrescribedDrug(it) },
                    onAddSuggestedDrug = { name, mg -> viewModel.addSuggestedDrug(name, mg) },
                    onSignAndSave = { justification ->
                        viewModel.signAndSavePrescription(justification)
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            composable(CareFollowRoutes.CLINICAL_REPORT_PREVIEW) {
                ClinicalReportPreviewScreen(
                    state = state,
                    onOpenSecureDownload = { navController.navigate(CareFollowRoutes.AUTHORIZE_DECRYPTION) },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.NOTIFICATIONS_PRIVACY) {
                NotificationsPrivacyScreen(
                    state = state,
                    onUpdateSettings = { viewModel.updateReminderSettings(it) },
                    onOpenDownloadCopy = { navController.navigate(CareFollowRoutes.DOWNLOAD_DATA_COPY) },
                    onSaveSettings = {
                        viewModel.saveReminderSettingsToAws()
                        showMessage("Preferencias guardadas correctamente")
                        navController.popBackStack()
                    },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.DOWNLOAD_DATA_COPY) {
                DownloadDataCopyScreen(
                    state = state,
                    onSelectRange = { viewModel.selectExportRange(it) },
                    onToggleEncryption = { viewModel.toggleExportEncryption() },
                    onOpenAuthorizeDecryption = {
                        viewModel.createExportInAws()
                        navController.navigate(CareFollowRoutes.AUTHORIZE_DECRYPTION)
                    },
                    onSimulateExpiredKey = { navController.navigate(CareFollowRoutes.EXPIRED_KEY) },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.AUTHORIZE_DECRYPTION) {
                AuthorizeDecryptionScreen(
                    state = state,
                    onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                    onPinFailed = { navController.navigate(CareFollowRoutes.INCORRECT_PIN) },
                    onBiometricUnlock = { viewModel.unlockWithBiometrics() },
                    onSimulateExpiredKey = { navController.navigate(CareFollowRoutes.EXPIRED_KEY) },
                    onBackToReport = { navController.popBackStack(CareFollowRoutes.CLINICAL_REPORT_PREVIEW, inclusive = false) },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.INCORRECT_PIN) {
                IncorrectPinScreen(
                    state = state,
                    onRetryVerifyPin = { pin -> viewModel.verifyPin(pin) },
                    onPinSuccess = {
                        navController.popBackStack()
                    },
                    onBiometricUnlock = { viewModel.unlockWithBiometrics() },
                    onCancelToReport = {
                        navController.popBackStack(CareFollowRoutes.CLINICAL_REPORT_PREVIEW, inclusive = false)
                    },
                    onShowMessage = showMessage
                )
            }

            composable(CareFollowRoutes.EXPIRED_KEY) {
                ExpiredKeyScreen(
                    state = state,
                    onRegenerateKey = { method -> viewModel.regenerateExpiredKey(method) },
                    onProceedToAuthorize = { navController.navigate(CareFollowRoutes.AUTHORIZE_DECRYPTION) },
                    onBackToSettings = {
                        navController.popBackStack(CareFollowRoutes.NOTIFICATIONS_PRIVACY, inclusive = false)
                    },
                    onShowMessage = showMessage
                )
            }
        }
            }
            CareFollowLoadingOverlay(
                visible = state.isLoading,
                message = state.loadingMessage
            )
        }
    }
}
