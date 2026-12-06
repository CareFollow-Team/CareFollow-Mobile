package com.carefollow.app.network

import com.carefollow.app.model.ReminderSettings
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CareFollowApiService {

    // 1. Endpoint para poblar las de Lambda
    @POST("seed")
    suspend fun poblarBaseDeDatos(): MensajeResponse

    // 2. Obtener lista de pacientes (Dashboard Médico y Directorio)
    @GET("pacientes")
    suspend fun obtenerPacientes(): PacientesListResponse

    // 3. Obtener ficha completa de un paciente (Datos + Medicaciones + Glucemias + Historial)
    @GET("pacientes/{pacienteId}")
    suspend fun obtenerPacienteDetalle(
        @Path("pacienteId") pacienteId: String
    ): PacienteDetalleResponse

    // 4. Actualizar vasos de agua del día
    @POST("pacientes/{pacienteId}/agua")
    suspend fun actualizarAgua(
        @Path("pacienteId") pacienteId: String,
        @Body request: AguaRequest
    ): MensajeResponse

    // 5. Registrar actividad física (caminata, bicicleta, etc.)
    @POST("pacientes/{pacienteId}/actividad")
    suspend fun registrarActividad(
        @Path("pacienteId") pacienteId: String,
        @Body request: ActividadRequest
    ): MensajeResponse

    // 6. Guardar lectura de glucemia capilar
    @POST("pacientes/{pacienteId}/glucemias")
    suspend fun registrarGlucemia(
        @Path("pacienteId") pacienteId: String,
        @Body request: GlucemiaRequest
    ): MensajeResponse

    // 7. Confirmar, omitir o deshacer una toma de medicación
    @PUT("medicaciones/{medicacionId}/estado")
    suspend fun actualizarEstadoMedicacion(
        @Path("medicacionId") medicacionId: String,
        @Body request: EstadoMedicacionRequest
    ): MensajeResponse

    // 8. Médico guarda nota clínica en la ficha del paciente
    @POST("pacientes/{pacienteId}/nota-medica")
    suspend fun guardarNotaMedica(
        @Path("pacienteId") pacienteId: String,
        @Body request: NotaMedicaRequest
    ): MensajeResponse

    // 9. Médico actualiza una meta terapéutica
    @PUT("pacientes/{pacienteId}/metas")
    suspend fun actualizarMetaTerapeutica(
        @Path("pacienteId") pacienteId: String,
        @Body request: MetaTerapeuticaRequest
    ): MensajeResponse

    // 10. Médico firma y guarda ajuste de medicación
    @PUT("pacientes/{pacienteId}/prescripcion")
    suspend fun guardarPrescripcion(
        @Path("pacienteId") pacienteId: String,
        @Body request: PrescripcionRequest
    ): MensajeResponse

    // 11. Guardar nota retrospectiva en un día del historial
    @PUT("pacientes/{pacienteId}/historial/{diaId}")
    suspend fun guardarNotaHistorial(
        @Path("pacienteId") pacienteId: String,
        @Path("diaId") diaId: String,
        @Body request: NotaHistorialRequest
    ): MensajeResponse

    // 12. Guardar ajustes de notificaciones y privacidad
    @PUT("pacientes/{pacienteId}/recordatorios")
    suspend fun actualizarRecordatorios(
        @Path("pacienteId") pacienteId: String,
        @Body settings: ReminderSettings
    ): MensajeResponse

    // 13. Crear solicitud de exportación portátil
    @POST("exportaciones")
    suspend fun crearExportacion(
        @Body request: ExportacionRequest
    ): MensajeResponse

    // 14. Validar PIN de 6 dígitos o biometría para descifrar ZIP - 123456
    @POST("exportaciones/{exportacionId}/validar-pin")
    suspend fun validarPin(
        @Path("exportacionId") exportacionId: String,
        @Body request: ValidarPinRequest
    ): ValidarPinResponse

    // 15. Regenerar clave temporal caducada (>48h)
    @POST("exportaciones/{exportacionId}/regenerar-clave")
    suspend fun regenerarClave(
        @Path("exportacionId") exportacionId: String,
        @Body request: RegenerarClaveRequest
    ): RegenerarClaveResponse

    // 16. Vaciar todos los vasos de agua del día (poner en 0)
    @DELETE("pacientes/{pacienteId}/agua")
    suspend fun vaciarAgua(
        @Path("pacienteId") pacienteId: String
    ): MensajeResponse

    // 17. Eliminar una sesión individual de actividad física
    @DELETE("pacientes/{pacienteId}/actividad/{sesionId}")
    suspend fun eliminarActividad(
        @Path("pacienteId") pacienteId: String,
        @Path("sesionId") sesionId: String
    ): MensajeResponse

    // 18. Vaciar todas las actividades físicas del día
    @DELETE("pacientes/{pacienteId}/actividad")
    suspend fun vaciarActividades(
        @Path("pacienteId") pacienteId: String
    ): MensajeResponse

    // 19. Eliminar una lectura individual de glucemia capilar
    @DELETE("pacientes/{pacienteId}/glucemias/{registroId}")
    suspend fun eliminarGlucemia(
        @Path("pacienteId") pacienteId: String,
        @Path("registroId") registroId: String
    ): MensajeResponse

    // 20. Vaciar todas las lecturas de glucemia capilar
    @DELETE("pacientes/{pacienteId}/glucemias")
    suspend fun vaciarGlucemias(
        @Path("pacienteId") pacienteId: String
    ): MensajeResponse

    // 21. Eliminar permanentemente un fármaco prescrito
    @DELETE("medicaciones/{medicacionId}")
    suspend fun eliminarMedicacion(
        @Path("medicacionId") medicacionId: String
    ): MensajeResponse

    // 22. Borrar nota retrospectiva de un día del historial
    @DELETE("pacientes/{pacienteId}/historial/{diaId}/nota")
    suspend fun borrarNotaHistorial(
        @Path("pacienteId") pacienteId: String,
        @Path("diaId") diaId: String
    ): MensajeResponse

    // 23. Registrar un nuevo paciente en AWS DynamoDB
    @POST("pacientes")
    suspend fun crearPaciente(
        @Body request: PacienteFormRequest
    ): PacienteCreadoResponse

    // 24. Editar los datos de un paciente existente en AWS DynamoDB
    @PUT("pacientes/{pacienteId}")
    suspend fun actualizarPaciente(
        @Path("pacienteId") pacienteId: String,
        @Body request: PacienteFormRequest
    ): MensajeResponse

    // 25. Eliminar un paciente y sus registros de AWS DynamoDB
    @DELETE("pacientes/{pacienteId}")
    suspend fun eliminarPaciente(
        @Path("pacienteId") pacienteId: String
    ): MensajeResponse
}

/**
 * Cambiar aquí la BASE URL de AWS de cada uno para realizar las pruebas
 */
object ApiClient {
    const val BASE_URL = "https://c9b1hq6u3a.execute-api.us-east-1.amazonaws.com/"

    val api: CareFollowApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CareFollowApiService::class.java)
    }
}
