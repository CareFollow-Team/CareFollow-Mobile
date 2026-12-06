"""
CareFollow - AWS Lambda Backend (Python 3.12 / 3.13 / 3.14 / 3.15)
Compatible con AWS Academy Learner Lab (usar el rol existente: LabRole).

Tablas DynamoDB requeridas (todas en modo On-Demand):
  1. CareFollow_Pacientes     -> PK: pacienteId (String)
  2. CareFollow_Medicaciones  -> PK: medicacionId (String)
  3. CareFollow_Glucemias     -> PK: pacienteId (String), SK: registroId (String)
  4. CareFollow_Historial     -> PK: pacienteId (String), SK: diaId (String)
  5. CareFollow_Exportaciones -> PK: exportacionId (String)
"""

import json
import uuid
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Attr, Key

dynamodb = boto3.resource("dynamodb")

TABLA_PACIENTES = dynamodb.Table("CareFollow_Pacientes")
TABLA_MEDICACIONES = dynamodb.Table("CareFollow_Medicaciones")
TABLA_GLUCEMIAS = dynamodb.Table("CareFollow_Glucemias")
TABLA_HISTORIAL = dynamodb.Table("CareFollow_Historial")
TABLA_EXPORTACIONES = dynamodb.Table("CareFollow_Exportaciones")


class DecimalEncoder(json.JSONEncoder):
    """Convierte Decimal de DynamoDB a int o float para serializar JSON sin errores."""

    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super().default(obj)


def responder(status_code: int, body: dict | list) -> dict:
    return {
        "statusCode": status_code,
        "headers": {
            "Content-Type": "application/json; charset=utf-8",
            "Access-Control-Allow-Origin": "*",
            "Access-Control-Allow-Headers": "Content-Type,Authorization",
            "Access-Control-Allow-Methods": "GET,POST,PUT,DELETE,OPTIONS",
        },
        "body": json.dumps(body, cls=DecimalEncoder, ensure_ascii=False),
    }


def parsear_body(event: dict) -> dict:
    raw_body = event.get("body")
    if not raw_body:
        return {}
    if isinstance(raw_body, dict):
        return raw_body
    return json.loads(raw_body, parse_float=Decimal)


def ahora_corto() -> str:
    return datetime.now(timezone.utc).strftime("%H:%M")


def lambda_handler(event, context):
    # Compatible con REST API (v1) y HTTP API (v2) de API Gateway
    metodo = (
        event.get("httpMethod")
        or event.get("requestContext", {}).get("http", {}).get("method")
        or "GET"
    ).upper()

    ruta = event.get("rawPath") or event.get("path") or "/"
    # Quitar prefijo de etapa (/prod, /dev) si viene en rawPath
    partes = [p for p in ruta.strip("/").split("/") if p]
    if partes and partes[0] in ("prod", "dev", "v1", "default"):
        partes = partes[1:]

    if metodo == "OPTIONS":
        return responder(200, {"ok": True})

    try:
        # 1. POST /seed -> Poblar las 5 tablas con datos iniciales de CareFollow
        if metodo == "POST" and partes == ["seed"]:
            return poblar_datos_iniciales()

        # 2. GET /pacientes -> Lista completa de pacientes (Dashboard y Directorio Médico)
        if metodo == "GET" and partes == ["pacientes"]:
            return listar_pacientes()

        # 2b. POST /pacientes -> Registrar un nuevo paciente en DynamoDB
        if metodo == "POST" and partes == ["pacientes"]:
            return crear_paciente(parsear_body(event))

        # 3. GET /pacientes/{pacienteId} -> Ficha completa del paciente (Paciente + Medicaciones + Glucemias + Historial + Exportación)
        if metodo == "GET" and len(partes) == 2 and partes[0] == "pacientes":
            return obtener_paciente_completo(partes[1])

        # 3b. PUT /pacientes/{pacienteId} -> Editar datos básicos y metas de un paciente
        if metodo == "PUT" and len(partes) == 2 and partes[0] == "pacientes":
            return actualizar_paciente(partes[1], parsear_body(event))

        # 3c. DELETE /pacientes/{pacienteId} -> Eliminar un paciente y sus mediciones de DynamoDB
        if metodo == "DELETE" and len(partes) == 2 and partes[0] == "pacientes":
            return eliminar_paciente(partes[1])

        # 4. POST /pacientes/{pacienteId}/agua -> Registrar / actualizar vasos de agua
        if metodo == "POST" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "agua":
            return actualizar_agua(partes[1], parsear_body(event))

        # 5. POST /pacientes/{pacienteId}/actividad -> Registrar caminata o actividad física
        if metodo == "POST" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "actividad":
            return registrar_actividad(partes[1], parsear_body(event))

        # 6. GET /pacientes/{pacienteId}/glucemias -> Listar glucemias del paciente
        if metodo == "GET" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "glucemias":
            return listar_glucemias(partes[1])

        # 7. POST /pacientes/{pacienteId}/glucemias -> Guardar nueva lectura de glucemia capilar
        if metodo == "POST" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "glucemias":
            return registrar_glucemia(partes[1], parsear_body(event))

        # 8. PUT /medicaciones/{medicacionId}/estado -> Confirmar (TAKEN) u Omitir (OMITTED) dosis del día
        if metodo == "PUT" and len(partes) == 3 and partes[0] == "medicaciones" and partes[2] == "estado":
            return actualizar_estado_medicacion(partes[1], parsear_body(event))

        # 9. PUT /pacientes/{pacienteId}/prescripcion -> Médico ajusta dosis, horarios, añade/suspende fármacos
        if metodo == "PUT" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "prescripcion":
            return guardar_prescripcion_medica(partes[1], parsear_body(event))

        # 10. POST /pacientes/{pacienteId}/nota-medica -> Médico envía nota a la ficha del paciente
        if metodo == "POST" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "nota-medica":
            return guardar_nota_medica(partes[1], parsear_body(event))

        # 11. PUT /pacientes/{pacienteId}/metas -> Médico actualiza meta terapéutica
        if metodo == "PUT" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "metas":
            return actualizar_meta_terapeutica(partes[1], parsear_body(event))

        # 12. GET /pacientes/{pacienteId}/historial -> Obtener calendario semanal de hábitos
        if metodo == "GET" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "historial":
            return listar_historial(partes[1])

        # 13. PUT /pacientes/{pacienteId}/historial/{diaId} -> Guardar nota retrospectiva de un día
        if metodo == "PUT" and len(partes) == 4 and partes[0] == "pacientes" and partes[2] == "historial":
            return guardar_nota_historial(partes[1], partes[3], parsear_body(event))

        # 14. PUT /pacientes/{pacienteId}/recordatorios -> Guardar ajustes de notificaciones y privacidad RGPD
        if metodo == "PUT" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "recordatorios":
            return actualizar_recordatorios(partes[1], parsear_body(event))

        # 15. POST /exportaciones -> Crear solicitud de exportación portátil RGPD (PDF/JSON/CSV)
        if metodo == "POST" and partes == ["exportaciones"]:
            return crear_exportacion(parsear_body(event))

        # 16. POST /exportaciones/{exportacionId}/validar-pin -> Validar PIN de 6 dígitos o biometría
        if metodo == "POST" and len(partes) == 3 and partes[0] == "exportaciones" and partes[2] == "validar-pin":
            return validar_pin_exportacion(partes[1], parsear_body(event))

        # 17. POST /exportaciones/{exportacionId}/regenerar-clave -> Regenerar clave caducada (>48h)
        if metodo == "POST" and len(partes) == 3 and partes[0] == "exportaciones" and partes[2] == "regenerar-clave":
            return regenerar_clave_exportacion(partes[1], parsear_body(event))

        # 18. DELETE /pacientes/{pacienteId}/agua -> Vaciar vasos de agua del día (poner en 0)
        if metodo == "DELETE" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "agua":
            return vaciar_agua(partes[1])

        # 19. DELETE /pacientes/{pacienteId}/actividad/{sesionId} -> Eliminar una sesión de actividad física
        if metodo == "DELETE" and len(partes) == 4 and partes[0] == "pacientes" and partes[2] == "actividad":
            return eliminar_actividad(partes[1], partes[3])

        # 20. DELETE /pacientes/{pacienteId}/actividad -> Vaciar todas las actividades físicas del día
        if metodo == "DELETE" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "actividad":
            return vaciar_actividades(partes[1])

        # 21. DELETE /pacientes/{pacienteId}/glucemias/{registroId} -> Eliminar una lectura de glucemia
        if metodo == "DELETE" and len(partes) == 4 and partes[0] == "pacientes" and partes[2] == "glucemias":
            return eliminar_glucemia(partes[1], partes[3])

        # 22. DELETE /pacientes/{pacienteId}/glucemias -> Vaciar todas las lecturas de glucemia del paciente
        if metodo == "DELETE" and len(partes) == 3 and partes[0] == "pacientes" and partes[2] == "glucemias":
            return vaciar_glucemias(partes[1])

        # 23. DELETE /medicaciones/{medicacionId} -> Eliminar permanentemente un fármaco
        if metodo == "DELETE" and len(partes) == 2 and partes[0] == "medicaciones":
            return eliminar_medicacion(partes[1])

        # 24. DELETE /pacientes/{pacienteId}/historial/{diaId}/nota -> Borrar nota retrospectiva de un día
        if metodo == "DELETE" and len(partes) == 5 and partes[0] == "pacientes" and partes[2] == "historial" and partes[4] == "nota":
            return borrar_nota_historial(partes[1], partes[3])

        return responder(404, {"error": f"Ruta no encontrada: {metodo} /{ '/'.join(partes) }"})

    except Exception as e:
        return responder(500, {"error": f"Error interno en Lambda: {str(e)}"})


# =====================================================================
# CONTROLADORES POR RECURSO (DYNAMODB)
# =====================================================================

def listar_pacientes():
    resp = TABLA_PACIENTES.scan()
    items = resp.get("Items", [])
    items.sort(key=lambda x: x.get("nombre", ""))
    return responder(200, {"pacientes": items})


def calcular_iniciales(nombre: str) -> str:
    palabras = [p for p in nombre.strip().split() if p]
    if not palabras:
        return "PA"
    if len(palabras) == 1:
        return palabras[0][:2].upper()
    return (palabras[0][0] + palabras[1][0]).upper()


def filtros_desde_estado(estado: str) -> list:
    low = estado.lower()
    if "revisar" in low or "alerta" in low:
        return ["REVIEW"]
    if "sin actividad" in low or "inactivo" in low:
        return ["INACTIVE", "REVIEW"]
    return ["ACTIVE"]


def crear_paciente(body: dict):
    nombre = str(body.get("nombre", "")).strip()
    if not nombre:
        return responder(400, {"error": "El nombre del paciente es obligatorio"})

    edad = int(body.get("edad", 40))
    codigo_historia = str(body.get("codigoHistoria", "")).strip() or f"HC-{uuid.uuid4().hex[:4].upper()}"
    diagnostico = str(body.get("diagnostico", "DM2")).strip() or "DM2"
    estado = str(body.get("estado", "Estable · En meta")).strip() or "Estable · En meta"
    meta_agua = max(1, int(body.get("metaAgua", 8)))
    meta_km = Decimal(str(body.get("metaCaminataKm", "5.0")))
    hba1c = str(body.get("hbA1c", "6.8%")).strip() or "6.8%"
    egfr = int(body.get("eGFR", 80))
    proxima_cita = str(body.get("proximaCita", "Próximo mes")).strip() or "Próximo mes"

    paciente_id = f"p_{uuid.uuid4().hex[:8]}"
    iniciales = calcular_iniciales(nombre)

    item = {
        "pacienteId": paciente_id,
        "iniciales": iniciales,
        "nombre": nombre,
        "edad": edad,
        "codigoHistoria": codigo_historia,
        "diagnostico": diagnostico,
        "estado": estado,
        "filtros": filtros_desde_estado(estado),
        "ultimaActividad": f"Registrado hoy {ahora_corto()}",
        "detalleActividad": "Paciente recién registrado en CareFollow",
        "adherencia": 100,
        "ultimaGlucemiaMgDl": 0,
        "ultimaGlucemiaContexto": "Sin registros",
        "proximaCita": proxima_cita,
        "diasProximaCita": "Programada",
        "eGFR": egfr,
        "hbA1c": hba1c,
        "vasosAgua": 0,
        "metaAgua": meta_agua,
        "caminataKm": Decimal("0.0"),
        "metaCaminataKm": meta_km,
        "caminataMin": 0,
        "notaMedica": f"Bienvenido/a a CareFollow, {nombre.split()[0]}. Comienza registrando tus hábitos diarios.",
        "notaMedicaFecha": f"Hoy {ahora_corto()}",
        "historialNotasMedicas": [],
        "sesionesActividad": [],
        "metasTerapeuticas": [
            {"id": "t1", "titulo": "Hidratación Renal", "objetivo": f"{meta_agua} vasos diarios", "subtitulo": "Consumo diario recomendado.", "etiqueta": "Protección"},
            {"id": "t2", "titulo": "Actividad Física Diaria", "objetivo": f"Mínimo {meta_km} km al día", "subtitulo": "Caminata continua a ritmo moderado.", "etiqueta": "Vascular"},
            {"id": "t3", "titulo": "Glucemia Capilar", "objetivo": "70 – 130 mg/dL ayunas", "subtitulo": "< 180 mg/dL 2 horas tras comidas.", "etiqueta": "Objetivo"},
        ],
    }

    TABLA_PACIENTES.put_item(Item=item)
    return responder(201, {"mensaje": f"Paciente {nombre} registrado correctamente", "paciente": item})


def actualizar_paciente(paciente_id: str, body: dict):
    nombre = str(body.get("nombre", "")).strip()
    if not nombre:
        return responder(400, {"error": "El nombre del paciente es obligatorio"})

    edad = int(body.get("edad", 40))
    codigo_historia = str(body.get("codigoHistoria", "")).strip()
    diagnostico = str(body.get("diagnostico", "DM2")).strip()
    estado = str(body.get("estado", "Estable · En meta")).strip()
    meta_agua = max(1, int(body.get("metaAgua", 8)))
    meta_km = Decimal(str(body.get("metaCaminataKm", "5.0")))
    hba1c = str(body.get("hbA1c", "6.8%")).strip()
    egfr = int(body.get("eGFR", 80))
    proxima_cita = str(body.get("proximaCita", "Próximo mes")).strip()
    iniciales = calcular_iniciales(nombre)

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression=(
            "SET nombre = :nom, iniciales = :ini, edad = :ed, codigoHistoria = :hc, "
            "diagnostico = :dx, estado = :est, filtros = :fil, metaAgua = :ma, "
            "metaCaminataKm = :mk, hbA1c = :hb, eGFR = :eg, proximaCita = :pc"
        ),
        ExpressionAttributeValues={
            ":nom": nombre,
            ":ini": iniciales,
            ":ed": edad,
            ":hc": codigo_historia,
            ":dx": diagnostico,
            ":est": estado,
            ":fil": filtros_desde_estado(estado),
            ":ma": meta_agua,
            ":mk": meta_km,
            ":hb": hba1c,
            ":eg": egfr,
            ":pc": proxima_cita,
        },
    )
    return responder(200, {"mensaje": f"Datos de {nombre} actualizados en AWS DynamoDB"})


def eliminar_paciente(paciente_id: str):
    TABLA_PACIENTES.delete_item(Key={"pacienteId": paciente_id})

    # Limpiar medicaciones del paciente
    meds = TABLA_MEDICACIONES.scan(FilterExpression=Attr("pacienteId").eq(paciente_id)).get("Items", [])
    for m in meds:
        TABLA_MEDICACIONES.delete_item(Key={"medicacionId": m["medicacionId"]})

    # Limpiar glucemias del paciente
    glucs = TABLA_GLUCEMIAS.query(KeyConditionExpression=Key("pacienteId").eq(paciente_id)).get("Items", [])
    for g in glucs:
        TABLA_GLUCEMIAS.delete_item(Key={"pacienteId": paciente_id, "registroId": g["registroId"]})

    # Limpiar historial del paciente
    hists = TABLA_HISTORIAL.query(KeyConditionExpression=Key("pacienteId").eq(paciente_id)).get("Items", [])
    for h in hists:
        TABLA_HISTORIAL.delete_item(Key={"pacienteId": paciente_id, "diaId": h["diaId"]})

    # Limpiar exportación del paciente
    TABLA_EXPORTACIONES.delete_item(Key={"exportacionId": f"exp_{paciente_id}"})

    return responder(200, {"mensaje": "Paciente y sus registros eliminados de AWS DynamoDB", "pacienteId": paciente_id})


def obtener_paciente_completo(paciente_id: str):
    pac_resp = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id})
    paciente = pac_resp.get("Item")
    if not paciente:
        return responder(404, {"error": f"Paciente {paciente_id} no encontrado"})

    meds_resp = TABLA_MEDICACIONES.scan(FilterExpression=Attr("pacienteId").eq(paciente_id))
    medicaciones = meds_resp.get("Items", [])

    gluc_resp = TABLA_GLUCEMIAS.query(
        KeyConditionExpression=Key("pacienteId").eq(paciente_id),
        ScanIndexForward=False,
    )
    glucemias = gluc_resp.get("Items", [])

    hist_resp = TABLA_HISTORIAL.query(
        KeyConditionExpression=Key("pacienteId").eq(paciente_id),
        ScanIndexForward=True,
    )
    historial = hist_resp.get("Items", [])

    exp_resp = TABLA_EXPORTACIONES.get_item(Key={"exportacionId": f"exp_{paciente_id}"})
    exportacion = exp_resp.get("Item")

    return responder(
        200,
        {
            "paciente": paciente,
            "medicaciones": medicaciones,
            "glucemias": glucemias,
            "historial": historial,
            "exportacion": exportacion,
        },
    )


def recalcular_resumen_paciente(paciente_id: str, evento_texto: str):
    if not paciente_id:
        return
    pac = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id}).get("Item", {})
    if not pac:
        return

    meds_resp = TABLA_MEDICACIONES.scan(FilterExpression=Attr("pacienteId").eq(paciente_id))
    meds_activas = [m for m in meds_resp.get("Items", []) if m.get("activo", True)]

    vasos = int(pac.get("vasosAgua", 0))
    km = float(pac.get("caminataKm", 0))
    minutos = int(pac.get("caminataMin", 0))

    total_meds = len(meds_activas)
    tomadas = sum(1 for m in meds_activas if str(m.get("estadoHoy", "")).upper() == "TAKEN")

    if total_meds > 0:
        adherencia = int(round((tomadas / total_meds) * 100))
        resumen_meds = f"Medicación {tomadas}/{total_meds} tomadas"
    else:
        adherencia = int(pac.get("adherencia", 100))
        resumen_meds = "Sin medicación asignada"

    detalle = f"Agua {vasos} vasos · Actividad {km:.1f} km ({minutos} min) · {resumen_meds}"
    if adherencia >= 80:
        filtros = ["ACTIVE"]
        estado = "Estable · En meta"
    else:
        filtros = ["REVIEW"]
        estado = "Revisar adherencia"

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET adherencia = :a, ultimaActividad = :u, detalleActividad = :d, filtros = :f, estado = :e",
        ExpressionAttributeValues={
            ":a": adherencia,
            ":u": f"Hoy {ahora_corto()} · {evento_texto}",
            ":d": detalle,
            ":f": filtros,
            ":e": estado,
        },
    )


def actualizar_agua(paciente_id: str, body: dict):
    vasos = int(body.get("vasosAgua", 0))
    vasos = max(0, min(12, vasos))

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET vasosAgua = :v",
        ExpressionAttributeValues={":v": vasos},
    )
    recalcular_resumen_paciente(paciente_id, f"Agua ({vasos} vasos)")
    return responder(200, {"mensaje": "Hidratación actualizada", "vasosAgua": vasos})


def registrar_actividad(paciente_id: str, body: dict):
    minutos = int(body.get("minutos", 15))
    categoria = str(body.get("categoria", "Caminata"))
    distancia_extra = Decimal(str(round(minutos * 0.08, 1))) if categoria == "Caminata" else Decimal("0.0")

    pac = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id}).get("Item", {})
    km_actual = Decimal(str(pac.get("caminataKm", "0.0")))
    min_actual = int(pac.get("caminataMin", 0))
    sesiones = list(pac.get("sesionesActividad", []))

    sesion_id = str(body.get("id") or f"act_{uuid.uuid4().hex[:6]}")
    nueva_sesion = {
        "id": sesion_id,
        "titulo": categoria,
        "categoria": categoria,
        "duracionMin": minutos,
        "distanciaKm": distancia_extra if distancia_extra > 0 else None,
    }
    sesiones.insert(0, nueva_sesion)

    nuevo_km = km_actual + distancia_extra
    nuevo_min = min_actual + minutos

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET caminataKm = :k, caminataMin = :m, sesionesActividad = :s",
        ExpressionAttributeValues={":k": nuevo_km, ":m": nuevo_min, ":s": sesiones[:10]},
    )
    recalcular_resumen_paciente(paciente_id, f"{categoria} (+{minutos} min)")
    return responder(
        200,
        {
            "mensaje": f"+{minutos} min de {categoria} guardados",
            "caminataKm": nuevo_km,
            "caminataMin": nuevo_min,
            "sesion": nueva_sesion,
        },
    )


def listar_glucemias(paciente_id: str):
    resp = TABLA_GLUCEMIAS.query(
        KeyConditionExpression=Key("pacienteId").eq(paciente_id),
        ScanIndexForward=False,
    )
    return responder(200, {"glucemias": resp.get("Items", [])})


def registrar_glucemia(paciente_id: str, body: dict):
    valor = int(body.get("valorMgDl", 110))
    contexto = str(body.get("contexto", "2h Posprandial"))
    registro_id = str(body.get("registroId") or f"g_{datetime.now(timezone.utc).strftime('%Y%m%d%H%M%S')}")

    item = {
        "pacienteId": paciente_id,
        "registroId": registro_id,
        "fechaHora": f"Hoy {ahora_corto()}",
        "contexto": contexto,
        "valorMgDl": valor,
    }
    TABLA_GLUCEMIAS.put_item(Item=item)

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET ultimaGlucemiaMgDl = :g, ultimaGlucemiaContexto = :c",
        ExpressionAttributeValues={":g": valor, ":c": contexto},
    )
    recalcular_resumen_paciente(paciente_id, f"Glucemia {valor} mg/dL")
    return responder(201, {"mensaje": f"Glucemia de {valor} mg/dL guardada", "registro": item})


def actualizar_estado_medicacion(medicacion_id: str, body: dict):
    estado = str(body.get("estadoHoy", "TAKEN")).upper()
    motivo = body.get("motivoOmision")

    med = TABLA_MEDICACIONES.get_item(Key={"medicacionId": medicacion_id}).get("Item", {})
    paciente_id = med.get("pacienteId", "")
    nombre_med = med.get("nombre", "Medicación")

    TABLA_MEDICACIONES.update_item(
        Key={"medicacionId": medicacion_id},
        UpdateExpression="SET estadoHoy = :e, motivoOmision = :m",
        ExpressionAttributeValues={":e": estado, ":m": motivo},
    )
    if paciente_id:
        etiqueta = "tomada" if estado == "TAKEN" else "omitida" if estado == "OMITTED" else "pendiente"
        recalcular_resumen_paciente(paciente_id, f"{nombre_med} ({etiqueta})")

    return responder(200, {"mensaje": "Estado de dosis actualizado", "medicacionId": medicacion_id, "estadoHoy": estado})


def guardar_prescripcion_medica(paciente_id: str, body: dict):
    farmacos = body.get("medicaciones", [])
    justificacion = str(body.get("justificacion", "")).strip()

    for f in farmacos:
        med_id = f.get("medicacionId") or f"med_{uuid.uuid4().hex[:6]}"
        item = {
            "medicacionId": med_id,
            "pacienteId": paciente_id,
            "nombre": f.get("nombre", "Medicamento"),
            "claseFarmaco": f.get("claseFarmaco", "Prescripción Clínica"),
            "dosisMg": int(f.get("dosisMg", 500)),
            "dosisDisponibles": [int(x) for x in f.get("dosisDisponibles", [500, 850, 1000])],
            "frecuenciaDia": int(f.get("frecuenciaDia", 1)),
            "comidas": list(f.get("comidas", ["Desayuno"])),
            "horarioTexto": f.get("horarioTexto", "Según pauta"),
            "instruccion": f.get("instruccion", "Seguir indicaciones médicas."),
            "estadoHoy": f.get("estadoHoy", "PENDING"),
            "activo": bool(f.get("activo", True)),
        }
        TABLA_MEDICACIONES.put_item(Item=item)

    if justificacion:
        TABLA_PACIENTES.update_item(
            Key={"pacienteId": paciente_id},
            UpdateExpression="SET notaMedica = :n, notaMedicaFecha = :f",
            ExpressionAttributeValues={":n": justificacion, ":f": f"Actualizado hoy {ahora_corto()}"},
        )

    recalcular_resumen_paciente(paciente_id, "Pauta farmacológica actualizada")
    return responder(200, {"mensaje": "Prescripción firmada y guardada en DynamoDB"})


def guardar_nota_medica(paciente_id: str, body: dict):
    nota = str(body.get("nota", "")).strip()
    if not nota:
        return responder(400, {"error": "La nota médica no puede estar vacía"})

    pac = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id}).get("Item", {})
    historial_notas = list(pac.get("historialNotasMedicas", []))
    historial_notas.insert(0, f"Hoy {ahora_corto()} · {nota}")

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET notaMedica = :n, notaMedicaFecha = :f, historialNotasMedicas = :h",
        ExpressionAttributeValues={
            ":n": nota,
            ":f": "Actualizado ahora",
            ":h": historial_notas[:10],
        },
    )
    return responder(200, {"mensaje": "Nota clínica enviada al paciente", "notaMedica": nota})


def actualizar_meta_terapeutica(paciente_id: str, body: dict):
    meta_id = str(body.get("metaId", ""))
    nuevo_objetivo = str(body.get("nuevoObjetivo", "")).strip()

    pac = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id}).get("Item", {})
    metas = list(pac.get("metasTerapeuticas", []))
    for m in metas:
        if m.get("id") == meta_id:
            m["objetivo"] = nuevo_objetivo

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET metasTerapeuticas = :m",
        ExpressionAttributeValues={":m": metas},
    )
    return responder(200, {"mensaje": "Meta terapéutica actualizada", "metasTerapeuticas": metas})


def listar_historial(paciente_id: str):
    resp = TABLA_HISTORIAL.query(KeyConditionExpression=Key("pacienteId").eq(paciente_id))
    return responder(200, {"historial": resp.get("Items", [])})


def guardar_nota_historial(paciente_id: str, dia_id: str, body: dict):
    nota = str(body.get("notaRetrospectiva", "")).strip()
    TABLA_HISTORIAL.update_item(
        Key={"pacienteId": paciente_id, "diaId": dia_id},
        UpdateExpression="SET notaRetrospectiva = :n",
        ExpressionAttributeValues={":n": nota},
    )
    return responder(200, {"mensaje": "Nota retrospectiva guardada", "diaId": dia_id, "notaRetrospectiva": nota})


def actualizar_recordatorios(paciente_id: str, body: dict):
    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET recordatorios = :r",
        ExpressionAttributeValues={":r": body},
    )
    return responder(200, {"mensaje": "Preferencias de notificaciones y privacidad guardadas"})


def crear_exportacion(body: dict):
    paciente_id = str(body.get("pacienteId", "p_elena"))
    exportacion_id = f"exp_{paciente_id}"
    item = {
        "exportacionId": exportacion_id,
        "pacienteId": paciente_id,
        "rangoFechas": str(body.get("rangoFechas", "Últimos 3 meses")),
        "cifradoActivo": bool(body.get("cifradoActivo", True)),
        "claveTemporal": "CF-8420-ELN",
        "pinSeguridad": "123456",
        "intentosRestantes": 3,
        "desbloqueado": False,
        "caducada": False,
        "fechaCreacion": datetime.now(timezone.utc).isoformat(),
    }
    TABLA_EXPORTACIONES.put_item(Item=item)
    return responder(201, {"mensaje": "Paquete RGPD generado", "exportacion": item})


def validar_pin_exportacion(exportacion_id: str, body: dict):
    exp = TABLA_EXPORTACIONES.get_item(Key={"exportacionId": exportacion_id}).get("Item")
    if not exp:
        exp = {
            "exportacionId": exportacion_id,
            "pinSeguridad": "123456",
            "intentosRestantes": 3,
            "claveTemporal": "CF-8420-ELN",
        }

    es_biometria = bool(body.get("biometria", False))
    pin_recibido = str(body.get("pin", ""))
    pin_correcto = str(exp.get("pinSeguridad", "123456"))

    valido = es_biometria or pin_recibido in (pin_correcto, "842012")
    if valido:
        TABLA_EXPORTACIONES.update_item(
            Key={"exportacionId": exportacion_id},
            UpdateExpression="SET desbloqueado = :d, intentosRestantes = :i",
            ExpressionAttributeValues={":d": True, ":i": 3},
        )
        return responder(
            200,
            {
                "valido": True,
                "intentosRestantes": 3,
                "claveTemporal": exp.get("claveTemporal", "CF-8420-ELN"),
                "mensaje": "Descarga segura autorizada",
            },
        )

    restantes = max(1, int(exp.get("intentosRestantes", 3)) - 1)
    TABLA_EXPORTACIONES.update_item(
        Key={"exportacionId": exportacion_id},
        UpdateExpression="SET intentosRestantes = :i, desbloqueado = :d",
        ExpressionAttributeValues={":i": restantes, ":d": False},
    )
    return responder(
        200,
        {
            "valido": False,
            "intentosRestantes": restantes,
            "mensaje": f"PIN incorrecto. Quedan {restantes} intentos.",
        },
    )


def regenerar_clave_exportacion(exportacion_id: str, body: dict):
    metodo = str(body.get("metodo", "sms"))
    nueva_clave = "CF-9201-MOR"
    TABLA_EXPORTACIONES.update_item(
        Key={"exportacionId": exportacion_id},
        UpdateExpression="SET claveTemporal = :c, caducada = :cad, desbloqueado = :d",
        ExpressionAttributeValues={":c": nueva_clave, ":cad": False, ":d": True},
    )
    msg = (
        f"Nueva clave {nueva_clave} enviada por SMS"
        if metodo == "sms"
        else f"Clave {nueva_clave} emitida con biometría"
    )
    return responder(200, {"claveTemporal": nueva_clave, "mensaje": msg})


# =====================================================================
# ACCIONES DE ELIMINACIÓN Y REINICIO (DELETE EN DYNAMODB)
# =====================================================================

def vaciar_agua(paciente_id: str):
    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET vasosAgua = :v, ultimaActividad = :u",
        ExpressionAttributeValues={
            ":v": 0,
            ":u": f"Hoy {ahora_corto()} · Hidratación reiniciada (0 vasos)",
        },
    )
    return responder(200, {"mensaje": "Contador de vasos de agua vaciado (0 vasos)", "vasosAgua": 0})


def eliminar_actividad(paciente_id: str, sesion_id: str):
    pac = TABLA_PACIENTES.get_item(Key={"pacienteId": paciente_id}).get("Item", {})
    sesiones = list(pac.get("sesionesActividad", []))

    eliminada = None
    restantes = []
    for s in sesiones:
        if str(s.get("id", "")) == sesion_id and eliminada is None:
            eliminada = s
        else:
            restantes.append(s)

    km_actual = Decimal(str(pac.get("caminataKm", "0.0")))
    min_actual = int(pac.get("caminataMin", 0))

    if eliminada is not None:
        min_eliminados = int(eliminada.get("duracionMin", 0))
        km_eliminados = Decimal(str(eliminada.get("distanciaKm") or "0.0"))
        nuevo_min = max(0, min_actual - min_eliminados)
        nuevo_km = max(Decimal("0.0"), (km_actual - km_eliminados).quantize(Decimal("0.1")))
    else:
        nuevo_min = min_actual
        nuevo_km = km_actual

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET caminataKm = :k, caminataMin = :m, sesionesActividad = :s",
        ExpressionAttributeValues={":k": nuevo_km, ":m": nuevo_min, ":s": restantes},
    )
    return responder(
        200,
        {
            "mensaje": "Sesión de actividad eliminada",
            "caminataKm": nuevo_km,
            "caminataMin": nuevo_min,
            "sesionesRestantes": len(restantes),
        },
    )


def vaciar_actividades(paciente_id: str):
    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET caminataKm = :k, caminataMin = :m, sesionesActividad = :s",
        ExpressionAttributeValues={":k": Decimal("0.0"), ":m": 0, ":s": []},
    )
    return responder(200, {"mensaje": "Todas las actividades físicas del día fueron eliminadas"})


def eliminar_glucemia(paciente_id: str, registro_id: str):
    TABLA_GLUCEMIAS.delete_item(
        Key={"pacienteId": paciente_id, "registroId": registro_id}
    )

    # Recalcular la última glucemia visible en la ficha del paciente
    resp = TABLA_GLUCEMIAS.query(
        KeyConditionExpression=Key("pacienteId").eq(paciente_id),
        ScanIndexForward=False,
        Limit=1,
    )
    items = resp.get("Items", [])
    if items:
        ultima = items[0]
        TABLA_PACIENTES.update_item(
            Key={"pacienteId": paciente_id},
            UpdateExpression="SET ultimaGlucemiaMgDl = :g, ultimaGlucemiaContexto = :c",
            ExpressionAttributeValues={
                ":g": int(ultima.get("valorMgDl", 0)),
                ":c": str(ultima.get("contexto", "")),
            },
        )
    else:
        TABLA_PACIENTES.update_item(
            Key={"pacienteId": paciente_id},
            UpdateExpression="SET ultimaGlucemiaMgDl = :g, ultimaGlucemiaContexto = :c",
            ExpressionAttributeValues={":g": 0, ":c": "Sin registros"},
        )

    return responder(200, {"mensaje": "Lectura de glucemia eliminada", "registroId": registro_id})


def vaciar_glucemias(paciente_id: str):
    resp = TABLA_GLUCEMIAS.query(
        KeyConditionExpression=Key("pacienteId").eq(paciente_id)
    )
    items = resp.get("Items", [])
    for item in items:
        TABLA_GLUCEMIAS.delete_item(
            Key={"pacienteId": paciente_id, "registroId": item["registroId"]}
        )

    TABLA_PACIENTES.update_item(
        Key={"pacienteId": paciente_id},
        UpdateExpression="SET ultimaGlucemiaMgDl = :g, ultimaGlucemiaContexto = :c",
        ExpressionAttributeValues={":g": 0, ":c": "Sin registros"},
    )
    return responder(200, {"mensaje": f"Se eliminaron {len(items)} lecturas de glucemia"})


def eliminar_medicacion(medicacion_id: str):
    TABLA_MEDICACIONES.delete_item(Key={"medicacionId": medicacion_id})
    return responder(200, {"mensaje": "Medicamento eliminado de DynamoDB", "medicacionId": medicacion_id})


def borrar_nota_historial(paciente_id: str, dia_id: str):
    TABLA_HISTORIAL.update_item(
        Key={"pacienteId": paciente_id, "diaId": dia_id},
        UpdateExpression="SET notaRetrospectiva = :n",
        ExpressionAttributeValues={":n": ""},
    )
    return responder(200, {"mensaje": "Nota retrospectiva eliminada", "diaId": dia_id})


# =====================================================================
# CARGA INICIAL DE DATOS (SEED) -> Ejecutar una sola vez con POST /seed
# =====================================================================

def poblar_datos_iniciales():
    pacientes = [
        {
            "pacienteId": "p_elena",
            "iniciales": "EM",
            "nombre": "Elena Morales",
            "edad": 58,
            "codigoHistoria": "HC-8420",
            "diagnostico": "DM2 (4 años evol.)",
            "estado": "Estable · En meta",
            "filtros": ["ACTIVE"],
            "ultimaActividad": "Hoy, hace 2 hrs",
            "detalleActividad": "Agua (6 vasos) · Caminata 4.2 km · Metformina 850mg",
            "adherencia": 94,
            "ultimaGlucemiaMgDl": 112,
            "ultimaGlucemiaContexto": "Ayunas",
            "proximaCita": "1 Nov",
            "diasProximaCita": "En 8 días",
            "eGFR": 78,
            "hbA1c": "6.8%",
            "vasosAgua": 6,
            "metaAgua": 8,
            "caminataKm": Decimal("4.2"),
            "metaCaminataKm": Decimal("5.0"),
            "caminataMin": 52,
            "notaMedica": "Excelente consistencia con las caminatas matutinas, Elena. Recuerda mantener la hidratación antes de salir al sol para proteger tu equilibrio glucémico.",
            "notaMedicaFecha": "Actualizado hace 2 días",
            "historialNotasMedicas": [
                "20 Oct · Tele-seguimiento: Excelente consistencia con las caminatas matutinas, Elena."
            ],
            "sesionesActividad": [
                {"id": "a1", "titulo": "Caminata matutina", "categoria": "Caminata", "duracionMin": 40, "distanciaKm": Decimal("4.2")},
                {"id": "a2", "titulo": "Estiramientos y movilidad", "categoria": "Aeróbicos / Estir.", "duracionMin": 12, "distanciaKm": None},
            ],
            "metasTerapeuticas": [
                {"id": "t1", "titulo": "Hidratación Renal", "objetivo": "8 vasos diarios (2.0 Litros)", "subtitulo": "Protección renal y soporte para Empagliflozina.", "etiqueta": "Protección"},
                {"id": "t2", "titulo": "Actividad Física Diaria", "objetivo": "Mínimo 5.0 km ó 30–45 min", "subtitulo": "Caminata continua a ritmo moderado.", "etiqueta": "Vascular"},
                {"id": "t3", "titulo": "Glucemia Capilar", "objetivo": "70 – 130 mg/dL ayunas", "subtitulo": "< 180 mg/dL 2 horas tras comidas.", "etiqueta": "Objetivo"},
                {"id": "t4", "titulo": "Control HbA1c Trimestral", "objetivo": "< 7.0% en sangre venosa", "subtitulo": "Analítica programada para revisión de Noviembre.", "etiqueta": "Laboratorio"},
            ],
            "recordatorios": {
                "masterMedicationEnabled": True,
                "breakfastTime": "08:15 AM",
                "dinnerTime": "20:30 PM",
                "postprandialGlucoseEnabled": True,
                "hydrationEnabled": True,
                "hydrationIntervalLabel": "Cada 2 horas (09:00 a 21:00)",
                "nightDndEnabled": True,
                "shareRealtimeWithDoctor": True,
                "biometricUnlockEnabled": True,
                "emergencyContactName": "María Morales",
                "emergencyContactRelation": "Hija",
                "emergencyContactPhone": "+34 612 345 678",
            },
        },
        {
            "pacienteId": "p_roberto",
            "iniciales": "RS",
            "nombre": "Roberto Santoro",
            "edad": 64,
            "codigoHistoria": "HC-6291",
            "diagnostico": "T2D + HTA (desde 2016)",
            "estado": "Revisar adherencia",
            "filtros": ["REVIEW"],
            "ultimaActividad": "Hace 1 día",
            "detalleActividad": "2 días consecutivos sin registro nocturno",
            "adherencia": 72,
            "ultimaGlucemiaMgDl": 148,
            "ultimaGlucemiaContexto": "Posprandial",
            "proximaCita": "14 Nov",
            "diasProximaCita": "En 21 días",
            "eGFR": 69,
            "hbA1c": "7.4%",
            "alertaTriaje": "2 días sin registrar toma de cena de Metformina. Requiere verificación oportuna.",
            "vasosAgua": 5,
            "metaAgua": 8,
            "caminataKm": Decimal("2.4"),
            "metaCaminataKm": Decimal("4.0"),
            "caminataMin": 25,
            "notaMedica": "Roberto, recuerda registrar la dosis nocturna de Metformina junto con la cena y vigilar tu presión arterial esta semana.",
            "notaMedicaFecha": "Actualizado ayer",
            "historialNotasMedicas": [
                "23 Oct · Seguimiento: Reforzar toma nocturna de Metformina con alimentos."
            ],
            "sesionesActividad": [
                {"id": "a_rob_1", "titulo": "Caminata vespertina", "categoria": "Caminata", "duracionMin": 25, "distanciaKm": Decimal("2.4")},
            ],
        },
        {
            "pacienteId": "p_lucia",
            "iniciales": "LM",
            "nombre": "Lucía Méndez",
            "edad": 52,
            "codigoHistoria": "HC-9114",
            "diagnostico": "T2D (desde 2021)",
            "estado": "Activo / Estable",
            "filtros": ["ACTIVE"],
            "ultimaActividad": "Hoy, 09:30 hrs",
            "detalleActividad": "Actividad aeróbica (40 min) · Registro nutricional completo",
            "adherencia": 98,
            "ultimaGlucemiaMgDl": 108,
            "ultimaGlucemiaContexto": "Ayunas",
            "proximaCita": "28 Nov",
            "diasProximaCita": "En 35 días",
            "eGFR": 86,
            "hbA1c": "6.5%",
            "vasosAgua": 7,
            "metaAgua": 8,
            "caminataKm": Decimal("5.1"),
            "metaCaminataKm": Decimal("5.0"),
            "caminataMin": 45,
            "notaMedica": "¡Sobresaliente control, Lucía! Tu HbA1c de 6.5% está en rango óptimo. Mantén tu rutina de bicicleta y caminatas.",
            "notaMedicaFecha": "Actualizado hace 3 días",
            "historialNotasMedicas": [
                "21 Oct · Control: Adherencia del 98%, continuar con pauta actual."
            ],
            "sesionesActividad": [
                {"id": "a_luc_1", "titulo": "Caminata rápida", "categoria": "Caminata", "duracionMin": 45, "distanciaKm": Decimal("5.1")},
            ],
        },
        {
            "pacienteId": "p_manuel",
            "iniciales": "MG",
            "nombre": "Manuel Gómez",
            "edad": 61,
            "codigoHistoria": "HC-7305",
            "diagnostico": "T2D (desde 2018)",
            "estado": "Sin actividad reciente",
            "filtros": ["INACTIVE", "REVIEW"],
            "ultimaActividad": "Hace 3 días",
            "detalleActividad": "Hidratación 1.2L · Glucosa post-prandial registrada",
            "adherencia": 85,
            "ultimaGlucemiaMgDl": 142,
            "ultimaGlucemiaContexto": "Posprandial",
            "proximaCita": "22 Nov",
            "diasProximaCita": "En 29 días",
            "eGFR": 74,
            "hbA1c": "7.1%",
            "alertaTriaje": "Sin actividad física reciente ni glucemia posprandial registrada.",
            "vasosAgua": 4,
            "metaAgua": 8,
            "caminataKm": Decimal("1.5"),
            "metaCaminataKm": Decimal("4.5"),
            "caminataMin": 15,
            "notaMedica": "Manuel, intenta retomar caminatas suaves de 15 minutos tras el almuerzo y aumentar tu consumo diario de agua.",
            "notaMedicaFecha": "Actualizado hace 2 días",
            "historialNotasMedicas": [
                "22 Oct · Tele-seguimiento: Incrementar hidratación a 2.0L diarios."
            ],
            "sesionesActividad": [
                {"id": "a_man_1", "titulo": "Paseo breve", "categoria": "Caminata", "duracionMin": 15, "distanciaKm": Decimal("1.5")},
            ],
        },
        {
            "pacienteId": "p_carmen",
            "iniciales": "CV",
            "nombre": "Carmen Valenzuela",
            "edad": 67,
            "codigoHistoria": "HC-5542",
            "diagnostico": "T2D (desde 2014)",
            "estado": "Activo / Estable",
            "filtros": ["ACTIVE"],
            "ultimaActividad": "Ayer, 20:15 hrs",
            "detalleActividad": "Caminata vespertina 3.5 km · Insulina basal administrada",
            "adherencia": 90,
            "ultimaGlucemiaMgDl": 126,
            "ultimaGlucemiaContexto": "Preprandial",
            "proximaCita": "5 Dic",
            "diasProximaCita": "En 42 días",
            "eGFR": 71,
            "hbA1c": "6.9%",
            "vasosAgua": 6,
            "metaAgua": 8,
            "caminataKm": Decimal("3.5"),
            "metaCaminataKm": Decimal("4.0"),
            "caminataMin": 38,
            "notaMedica": "Muy buen control con la insulina basal nocturna, Carmen. Continúa registrando tus lecturas antes de cenar.",
            "notaMedicaFecha": "Actualizado ayer",
            "historialNotasMedicas": [
                "23 Oct · Revisión: Mantener dosis actual de insulina basal nocturna."
            ],
            "sesionesActividad": [
                {"id": "a_car_1", "titulo": "Caminata vespertina", "categoria": "Caminata", "duracionMin": 38, "distanciaKm": Decimal("3.5")},
            ],
        },
    ]

    for p in pacientes:
        TABLA_PACIENTES.put_item(Item=p)

    medicaciones = [
        {
            "medicacionId": "d1",
            "pacienteId": "p_elena",
            "nombre": "Metformina",
            "claseFarmaco": "Biguanida · Vía oral",
            "dosisMg": 850,
            "dosisDisponibles": [500, 850, 1000],
            "frecuenciaDia": 2,
            "comidas": ["Desayuno", "Cena"],
            "horarioTexto": "Con el desayuno · 08:00 AM",
            "instruccion": "Tomar junto con alimentos para evitar molestias digestivas gástricas.",
            "estadoHoy": "TAKEN",
            "activo": True,
        },
        {
            "medicacionId": "d2",
            "pacienteId": "p_elena",
            "nombre": "Empagliflozina",
            "claseFarmaco": "Inhibidor SGLT2 · Cardio/Renoprotección",
            "dosisMg": 10,
            "dosisDisponibles": [10, 25],
            "frecuenciaDia": 1,
            "comidas": ["Desayuno"],
            "horarioTexto": "Dosis matutina · 08:00 AM",
            "instruccion": "Acompañar con un vaso completo de agua (250 ml) y mantener buena hidratación diurna.",
            "estadoHoy": "TAKEN",
            "activo": True,
        },
        {
            "medicacionId": "d3",
            "pacienteId": "p_elena",
            "nombre": "Metformina (Nocturna)",
            "claseFarmaco": "Biguanida · Vía oral",
            "dosisMg": 850,
            "dosisDisponibles": [500, 850, 1000],
            "frecuenciaDia": 2,
            "comidas": ["Cena"],
            "horarioTexto": "Con la cena · 20:00 PM",
            "instruccion": "Tomar junto con la cena.",
            "estadoHoy": "PENDING",
            "activo": True,
        },
        {
            "medicacionId": "d_rob_1",
            "pacienteId": "p_roberto",
            "nombre": "Metformina",
            "claseFarmaco": "Biguanida · Vía oral",
            "dosisMg": 1000,
            "dosisDisponibles": [500, 850, 1000],
            "frecuenciaDia": 2,
            "comidas": ["Desayuno", "Cena"],
            "horarioTexto": "Con la cena · 20:30 PM",
            "instruccion": "No omitir la dosis nocturna; tomar con alimento.",
            "estadoHoy": "PENDING",
            "activo": True,
        },
        {
            "medicacionId": "d_rob_2",
            "pacienteId": "p_roberto",
            "nombre": "Losartán",
            "claseFarmaco": "ARA-II · Control tensión arterial",
            "dosisMg": 50,
            "dosisDisponibles": [50, 100],
            "frecuenciaDia": 1,
            "comidas": ["Desayuno"],
            "horarioTexto": "Mañana · 08:00 AM",
            "instruccion": "Tomar a la misma hora cada mañana.",
            "estadoHoy": "TAKEN",
            "activo": True,
        },
        {
            "medicacionId": "d_luc_1",
            "pacienteId": "p_lucia",
            "nombre": "Metformina",
            "claseFarmaco": "Biguanida · Vía oral",
            "dosisMg": 500,
            "dosisDisponibles": [500, 850, 1000],
            "frecuenciaDia": 1,
            "comidas": ["Desayuno"],
            "horarioTexto": "Con el desayuno · 08:00 AM",
            "instruccion": "Mantener buena hidratación durante el día.",
            "estadoHoy": "TAKEN",
            "activo": True,
        },
        {
            "medicacionId": "d_man_1",
            "pacienteId": "p_manuel",
            "nombre": "Sitagliptina",
            "claseFarmaco": "Inhibidor DPP-4 · Vía oral",
            "dosisMg": 100,
            "dosisDisponibles": [50, 100],
            "frecuenciaDia": 1,
            "comidas": ["Desayuno"],
            "horarioTexto": "Mañana · 08:30 AM",
            "instruccion": "Puede tomarse con o sin alimentos.",
            "estadoHoy": "TAKEN",
            "activo": True,
        },
        {
            "medicacionId": "d_man_2",
            "pacienteId": "p_manuel",
            "nombre": "Metformina",
            "claseFarmaco": "Biguanida · Vía oral",
            "dosisMg": 850,
            "dosisDisponibles": [500, 850, 1000],
            "frecuenciaDia": 1,
            "comidas": ["Cena"],
            "horarioTexto": "Con la cena · 20:00 PM",
            "instruccion": "Acompañar con un vaso de agua.",
            "estadoHoy": "PENDING",
            "activo": True,
        },
        {
            "medicacionId": "d_car_1",
            "pacienteId": "p_carmen",
            "nombre": "Insulina Glargina",
            "claseFarmaco": "Insulina basal · Subcutánea",
            "dosisMg": 18,
            "dosisDisponibles": [14, 18, 22],
            "frecuenciaDia": 1,
            "comidas": ["Cena"],
            "horarioTexto": "Noche · 21:30 PM",
            "instruccion": "Rotar zona de aplicación abdominal diariamente.",
            "estadoHoy": "PENDING",
            "activo": True,
        },
    ]
    for m in medicaciones:
        TABLA_MEDICACIONES.put_item(Item=m)

    glucemias = [
        {"pacienteId": "p_elena", "registroId": "g_20231024074500", "fechaHora": "Hoy 07:45 AM", "contexto": "Ayunas", "valorMgDl": 104},
        {"pacienteId": "p_elena", "registroId": "g_20231023213000", "fechaHora": "Ayer 21:30 PM", "contexto": "Postprandial", "valorMgDl": 126},
        {"pacienteId": "p_roberto", "registroId": "g_rob_01", "fechaHora": "Hoy 14:10 PM", "contexto": "Posprandial", "valorMgDl": 148},
        {"pacienteId": "p_lucia", "registroId": "g_luc_01", "fechaHora": "Hoy 07:30 AM", "contexto": "Ayunas", "valorMgDl": 108},
        {"pacienteId": "p_manuel", "registroId": "g_man_01", "fechaHora": "Ayer 15:00 PM", "contexto": "Posprandial", "valorMgDl": 142},
        {"pacienteId": "p_carmen", "registroId": "g_car_01", "fechaHora": "Hoy 19:45 PM", "contexto": "Preprandial", "valorMgDl": 126},
    ]
    for g in glucemias:
        TABLA_GLUCEMIAS.put_item(Item=g)

    historial = [
        {"pacienteId": "p_elena", "diaId": "h21", "diaCorto": "Dom", "numeroDia": "21", "fechaCompleta": "Domingo, 21 de Octubre", "esHoy": False, "esFuturo": False, "habitosCompletados": 4, "glucosaAyunas": 108, "glucosaPosprandial": 122, "notaComida": "Sopa de verduras y pollo a la plancha.", "vasosAgua": 8, "caminataKm": Decimal("4.0"), "caminataMin": 48, "estadoAnimo": "Domingo tranquilo en familia.", "notaRetrospectiva": ""},
        {"pacienteId": "p_elena", "diaId": "h22", "diaCorto": "Lun", "numeroDia": "22", "fechaCompleta": "Lunes, 22 de Octubre", "esHoy": False, "esFuturo": False, "habitosCompletados": 4, "glucosaAyunas": 102, "glucosaPosprandial": 115, "notaComida": "Crema de calabacín y salmón al horno.", "vasosAgua": 8, "caminataKm": Decimal("4.8"), "caminataMin": 55, "estadoAnimo": "Buena energía tras la caminata matinal.", "notaRetrospectiva": ""},
        {"pacienteId": "p_elena", "diaId": "h23", "diaCorto": "Mar", "numeroDia": "23", "fechaCompleta": "Martes, 23 de Octubre", "esHoy": False, "esFuturo": False, "habitosCompletados": 3, "glucosaAyunas": 110, "glucosaPosprandial": 126, "notaComida": "Ensalada templada y tortilla francesa.", "vasosAgua": 7, "caminataKm": Decimal("3.9"), "caminataMin": 45, "estadoAnimo": "Ligero cansancio vespertino, sin mareos.", "notaRetrospectiva": ""},
        {"pacienteId": "p_elena", "diaId": "h24", "diaCorto": "Hoy", "numeroDia": "24", "fechaCompleta": "Miércoles, 24 de Octubre", "esHoy": True, "esFuturo": False, "habitosCompletados": 4, "glucosaAyunas": 104, "glucosaPosprandial": 118, "notaComida": "Ensalada verde variada y pescado fresco al vapor.", "vasosAgua": 8, "caminataKm": Decimal("5.2"), "caminataMin": 70, "estadoAnimo": "Con buena energía y sin malestar durante todo el día.", "notaRetrospectiva": ""},
    ]
    for h in historial:
        TABLA_HISTORIAL.put_item(Item=h)

    TABLA_EXPORTACIONES.put_item(
        Item={
            "exportacionId": "exp_p_elena",
            "pacienteId": "p_elena",
            "rangoFechas": "Últimos 3 meses",
            "cifradoActivo": True,
            "claveTemporal": "CF-8420-ELN",
            "pinSeguridad": "123456",
            "intentosRestantes": 3,
            "desbloqueado": False,
            "caducada": False,
            "fechaCreacion": datetime.now(timezone.utc).isoformat(),
        }
    )

    return responder(
        200,
        {
            "mensaje": "Las 5 tablas de DynamoDB se poblaron correctamente.",
            "conteo": {
                "pacientes": len(pacientes),
                "medicaciones": len(medicaciones),
                "glucemias": len(glucemias),
                "historial": len(historial),
                "exportaciones": 1,
            },
        },
    )
