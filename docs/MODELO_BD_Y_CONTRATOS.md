# Modelo de Base de Datos y Contratos de Integración — Módulo 2 (Equipo Neftalí)

## 1. Compatibilidad con el Modelo ER Compartido

Todas las **7 tablas compartidas** definidas en el diagrama ER grupal se conservan **100% idénticas** (mismos nombres, claves y columnas) para garantizar integración directa con los equipos 1, 3, 4 y 5:

| Tabla compartida | Módulo dueño | Estado en Módulo 2 |
|---|---|---|
| `roles` | Módulo 5 (Jared) | Idéntica al diagrama ER |
| `usuarios` | Módulo 5 (Jared) | Idéntica al diagrama ER |
| `usuario_rol` | Módulo 5 (Jared) | Idéntica al diagrama ER |
| `categorias` | Módulo 1 / 5 | Idéntica al diagrama ER (`Kids`, `Junior`, `Media superior`, `Superior`) |
| `evento` | Transversal (Módulo 5) | Idéntica al diagrama ER (`id_evento, nombre, descripcion, fecha_inicio, fecha_fin, estado`) |
| `notificaciones` | Transversal | Idéntica al diagrama ER |
| `auditoria` | Transversal (Módulo 5) | Idéntica al diagrama ER (solo inserción) |

---

## 2. Extensiones propias del Módulo 2 y su justificación normativa

| Tabla / Campo agregado | Requisito / Regla que lo exige | Justificación técnica |
|---|---|---|
| `solicitud_categoria` y `solicitud_disponibilidad` | `RF-EVA-03`, `RF-EVA-04`, `RN-EVA-03` | El diagrama ER establece que `evaluadores` solo se crea **tras autorizar** al aspirante, pero los requisitos obligan a capturar categorías y disponibilidad **durante el registro público**. Estas tablas guardan las preferencias de la solicitud en 1NF y se transfieren automáticamente a `evaluador_categoria` y `disponibilidad` al activar la cuenta. |
| `institucion`, `grado_academico`, `areas_formacion`, `linea_investigacion`, `folio` en `solicitudes_evaluador` / `evaluadores` | Manual §8.3, §9.2 y `RN-EVL-02` | El Manual exige capturar institución, áreas (`CE, CI, DS, SA, SP, TI`) y línea de investigación. Además, `institucion` en `evaluadores` permite al **Módulo 3 (Evaristo e Ian)** bloquear conflictos de interés institucionales. `folio` permite consultar el estado sin exponer correos ni IDs secuenciales. |
| `tokens_seguridad` | Manual §8.3 y `RF-COM-04` | Almacena únicamente el hash SHA-256 del enlace de confirmación de **un solo uso con expiración (72 h)** y de recuperación de contraseña, persistente ante reinicios del servidor. |
| `sesiones` | `RNF-SEG-05` | Permite aplicar expiración real por inactividad de **30 minutos** e invalidación inmediata en servidor al cerrar sesión (`logout`). |

---

## 3. Contrato de Integración para Módulo 3 (`RF-EVA-11`)

- **Endpoint:** `GET /api/v1/integracion/evaluadores/autorizados?categoriaId={opcional}`
- **Roles permitidos:** `ORGANIZADOR`, `ADMINISTRADOR`
- **Respuesta:** Lista de evaluadores **confirmados y activos** con `idEvaluador`, `idUsuario`, `nombreCompleto`, `institucion`, `gradoAcademico`, `areasFormacion`, `categorias` y `disponibilidades`, sin duplicar registros.
