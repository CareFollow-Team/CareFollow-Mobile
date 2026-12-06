# Guía AWS Academy · CareFollow (DynamoDB + Lambda Python + API Gateway)

## 1. Crear las 5 Tablas en DynamoDB (Modo: On-Demand)
1. **CareFollow_Pacientes** → Partition key: `pacienteId` (String)
2. **CareFollow_Medicaciones** → Partition key: `medicacionId` (String)
3. **CareFollow_Glucemias** → Partition key: `pacienteId` (String) | Sort key: `registroId` (String)
4. **CareFollow_Historial** → Partition key: `pacienteId` (String) | Sort key: `diaId` (String)
5. **CareFollow_Exportaciones** → Partition key: `exportacionId` (String)

## 2. Crear la Función Lambda (Python)
1. Ve a **AWS Lambda → Create function → Author from scratch**.
2. Nombre: `CareFollowBackend`.
3. Runtime: elige la última versión de Python disponible en AWS Academy (3.13 / 3.14 / 3.15 — el código usa solo `boto3`, `json`, `decimal`, `datetime` y `uuid`, 100% compatible).
4. **MUY IMPORTANTE en AWS Academy:** en *Change default execution role*, selecciona **Use an existing role → `LabRole`**.
5. Pega `lambda_function.py`, pulsa **Deploy**.
6. Para cargar automáticamente todos los datos iniciales en las 5 tablas, crea un evento de prueba (**Test**) con este JSON y ejecútalo una vez:
```json
{
  "httpMethod": "POST",
  "path": "/seed"
}
```

## 3. Crear el API Gateway (HTTP API o REST API con Lambda Proxy)
Conecta todas estas rutas a tu única Lambda `CareFollowBackend` y habilita **CORS** (`*`):

| # | Método | Ruta API Gateway | Pantallas Android que la usan |
|---|--------|------------------|-------------------------------|
| 1 | `POST` | `/seed` | Carga inicial de datos en las 5 tablas |
| 2 | `GET` | `/pacientes` | Dashboard Médico (3) y Directorio de Pacientes (4) |
| 3 | `GET` | `/pacientes/{pacienteId}` | Inicio Paciente (2), Detalle Médico (5), Progreso (7), Tratamiento (9), Informe (11) |
| 4 | `POST` | `/pacientes/{pacienteId}/agua` | Inicio Paciente (2) y Registro Diario (6) |
| 5 | `POST` | `/pacientes/{pacienteId}/actividad` | Registro Diario (6) |
| 6 | `GET` | `/pacientes/{pacienteId}/glucemias` | Registro Diario (6), Progreso (7) e Informe (11) |
| 7 | `POST` | `/pacientes/{pacienteId}/glucemias` | Registro Diario (6) |
| 8 | `PUT` | `/medicaciones/{medicacionId}/estado` | Inicio Paciente (2) y Registro Diario (6) |
| 9 | `PUT` | `/pacientes/{pacienteId}/prescripcion` | Ajustar Medicación (10) |
| 10 | `POST` | `/pacientes/{pacienteId}/nota-medica` | Seguimiento del Paciente (5) |
| 11 | `PUT` | `/pacientes/{pacienteId}/metas` | Seguimiento del Paciente (5) |
| 12 | `GET` | `/pacientes/{pacienteId}/historial` | Calendario e Historial (8) |
| 13 | `PUT` | `/pacientes/{pacienteId}/historial/{diaId}` | Calendario e Historial (8) |
| 14 | `PUT` | `/pacientes/{pacienteId}/recordatorios` | Notificaciones y Privacidad (12) |
| 15 | `POST` | `/exportaciones` | Descargar Copia de Datos RGPD (13) |
| 16 | `POST` | `/exportaciones/{exportacionId}/validar-pin` | Autorizar Descifrado (14) y Error de PIN (15) |
| 17 | `POST` | `/exportaciones/{exportacionId}/regenerar-clave` | Clave Caducada >48h (16) |
| 18 | `DELETE` | `/pacientes/{pacienteId}/agua` | Vaciar todos los vasos de agua (poner en 0) |
| 19 | `DELETE` | `/pacientes/{pacienteId}/actividad/{sesionId}` | Eliminar una sesión de actividad física |
| 20 | `DELETE` | `/pacientes/{pacienteId}/actividad` | Vaciar todas las actividades físicas del día |
| 21 | `DELETE` | `/pacientes/{pacienteId}/glucemias/{registroId}` | Eliminar una lectura de glucemia capilar |
| 22 | `DELETE` | `/pacientes/{pacienteId}/glucemias` | Vaciar todas las lecturas de glucemia |
| 23 | `DELETE` | `/medicaciones/{medicacionId}` | Eliminar permanentemente un fármaco prescrito |
| 24 | `DELETE` | `/pacientes/{pacienteId}/historial/{diaId}/nota` | Borrar la nota retrospectiva de un día |
| 25 | `POST` | `/pacientes` | Registrar nuevo paciente desde formulario |
| 26 | `PUT` | `/pacientes/{pacienteId}` | Editar datos de un paciente (Doctor o Paciente) |
| 27 | `DELETE` | `/pacientes/{pacienteId}` | Eliminar paciente y sus mediciones de DynamoDB |

> **Truco rápido en HTTP API (API Gateway):** con tu ruta comodín `ANY /{proxy+}` apuntando a `funCareFollow`, automáticamente quedan habilitados **los 27 endpoints** (GET, POST, PUT y DELETE) sin tener que crearlos uno por uno.

## 4. Conectar con Android Studio
La URL ya está configurada en `app/src/main/java/com/carefollow/app/network/CareFollowApi.kt`:
`https://c9b1hq6u3a.execute-api.us-east-1.amazonaws.com/`
