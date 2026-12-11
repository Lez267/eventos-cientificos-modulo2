-- Ajusta registros previos guardados en UTC a zona horaria oficial del evento (America/Mexico_City, UTC-6)
UPDATE auditoria
SET fecha = fecha - INTERVAL '6' HOUR;

UPDATE notificaciones
SET fecha_envio = fecha_envio - INTERVAL '6' HOUR;

UPDATE solicitudes_evaluador
SET fecha_solicitud = fecha_solicitud - INTERVAL '6' HOUR,
    fecha_respuesta = CASE WHEN fecha_respuesta IS NOT NULL THEN fecha_respuesta - INTERVAL '6' HOUR ELSE NULL END;

UPDATE evaluadores
SET fecha_autorizacion = fecha_autorizacion - INTERVAL '6' HOUR;

UPDATE usuarios
SET fecha_creacion = fecha_creacion - INTERVAL '6' HOUR;

UPDATE usuario_rol
SET fecha_asignacion = fecha_asignacion - INTERVAL '6' HOUR;

UPDATE sesiones
SET creada_en = creada_en - INTERVAL '6' HOUR,
    ultimo_acceso = ultimo_acceso - INTERVAL '6' HOUR,
    expira_en = expira_en - INTERVAL '6' HOUR;

UPDATE tokens_seguridad
SET creado_en = creado_en - INTERVAL '6' HOUR,
    expira_en = expira_en - INTERVAL '6' HOUR,
    usado_en = CASE WHEN usado_en IS NOT NULL THEN usado_en - INTERVAL '6' HOUR ELSE NULL END;
