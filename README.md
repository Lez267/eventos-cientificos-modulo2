# Plataforma Segura para la Gestión de Eventos de Divulgación Científica
## Módulo 2: Registro y confirmación de evaluadores (Equipo 2 — Neftalí)

Implementación completa del **Módulo 2** siguiendo estrictamente el **Manual de Diseño v1.0 (Propuesta 501)**, el modelo de datos compartido y los requisitos funcionales, no funcionales y de seguridad (`RF-EVA-01..11`, `RF-COM-01..07`, `RN-EVA-01..08`, `RNF-SEG-01..11`).

---

## Stack tecnológico

- **Backend:** Java `21.0.10`, Spring Boot `3.5.11`, Apache Maven `3.9.12` (Docker), Spring Security, JPA/Hibernate, Flyway, OpenAPI/Swagger.
- **Frontend:** React `19.2.4`, TypeScript `5.9.3`, Vite `6`, React Router `7`, Lucide Icons.
- **Base de datos:** PostgreSQL `17.8` (Neon en producción / Docker Compose en local).
- **Despliegue continuo:** GitHub → **Vercel** (Frontend) + **Render Docker** (Backend) + **Neon** (PostgreSQL 17).

---

## Seguridad implementada (Reto central del Equipo 2)

> **Reto de seguridad:** *Evitar que una persona se registre públicamente y obtenga automáticamente privilegios de evaluador.*

1. **Registro público sin auto-privilegios:** Al enviar la solicitud (`POST /api/v1/public/evaluadores/solicitudes`), el usuario se crea con `activo = false`, sin rol `EVALUADOR` y sin fila en `evaluadores`.
2. **Protección antiautomatización y tasa (`RNF-SEG-08`):** CAPTCHA firmado con HMAC de un solo uso y rate limiting por IP.
3. **Prevención de duplicados y enumeración (`RF-EVA-02`, Manual §9.4):** Rechaza registros duplicados sin exponer datos privados de terceros; login y recuperación usan mensajes neutrales.
4. **Control de periodo en servidor (`Manual §9.2`):** Si el evento está cerrado o fuera de fechas, el servidor rechaza la solicitud aunque se invoque la API directamente.
5. **Confirmación de un solo uso con expiración (`Manual §8.3`):** Al aprobar el organizador, se genera un token aleatorio de 256 bits (almacenado solo como hash SHA-256) válido por 72 h. Solo tras confirmar y crear una contraseña robusta (`BCrypt` fuerza 12) se activa la cuenta, se crea el registro en `evaluadores` y se asigna `ROLE_EVALUADOR`.
6. **Sesiones seguras (`RNF-SEG-05`):** Expiración por inactividad de **30 minutos** e invalidación en servidor al cerrar sesión (`POST /api/v1/auth/logout`).
7. **Bitácora de auditoría (`RNF-SEG-10`):** Registro de solo inserción en `auditoria` para solicitudes, duplicados, dictámenes, activaciones, cambios de preferencias, logins y accesos denegados (`403`).

---

## Matriz de permisos del Módulo 2

> Consulta también [docs/MODELO_BD_Y_CONTRATOS.md](docs/MODELO_BD_Y_CONTRATOS.md) para ver la compatibilidad 100% con las 7 tablas compartidas del diagrama ER y el contrato de integración con Módulo 3.

| Recurso / Operación | Público | Evaluador | Organizador | Administrador |
|---|---|---|---|---|
| Consultar evento, categorías, áreas y CAPTCHA | Sí | Sí | Sí | Sí |
| Enviar solicitud de evaluador | Sí (en periodo) | No aplica | No aplica | No aplica |
| Consultar estado por folio + correo | Sí | Sí | Sí | Sí |
| Confirmar o declinar invitación (token único) | Sí (con token) | No aplica | No aplica | No aplica |
| Consultar y dictaminar solicitudes (aprobar/rechazar) | No | No (`403`) | Sí | Sí |
| Consultar dashboard, directorio y auditoría | No | No (`403`) | Sí | Sí |
| Consultar perfil propio y actualizar preferencias/disponibilidad | No | Sí (solo propio) | No (`403`) | No (`403`) |
| Contrato integración Módulo 3 (`/api/v1/integracion/evaluadores/autorizados`) | No | No (`403`) | Sí | Sí |

---

## Cuentas de demostración (datos semilla)

Al iniciar por primera vez con `APP_SEED_DEMO_USERS=true`:
- **Organizador:** `organizador@eventos-cientificos.org` / `Organizador2026!`
- **Administrador:** `admin@eventos-cientificos.org` / `AdminEvento2026!`
- **Evaluadora confirmada:** `dra.martinez@uv.mx` / `Evaluador2026!`
- **Solicitud pendiente lista para aprobar/rechazar:** Folio `EV-26-DEMO02` (`dr.torres@itver.edu.mx`)

---

## Guía rápida de demostración y uso en producción

### Enlaces en producción
- **Aplicación web (Vercel):** `https://eventos-cientificos-modulo2.vercel.app`
- **API Backend (Render):** `https://eventos-cientificos-mod2-api.onrender.com`
- **Estado del servidor:** `https://eventos-cientificos-mod2-api.onrender.com/api/v1/public/health`
- **Documentación Swagger (OpenAPI):** `https://eventos-cientificos-mod2-api.onrender.com/api/v1/docs`

> **Tip antes de presentar:** Como Render está en plan gratuito, la instancia se suspende tras 15 minutos sin tráfico. Abre la página de Vercel **1 minuto antes de iniciar tu exposición** para que el backend despierte y todas las pantallas respondan al instante.

### Guion paso a paso para la demostración

#### 1. Sitio público y registro de aspirante (sin login)
1. Abre `https://eventos-cientificos-modulo2.vercel.app` y muestra la convocatoria, fechas, categorías (`Kids`, `Junior`, `Media superior`, `Superior`) y áreas (`CE`, `CI`, `DS`, `SA`, `SP`, `TI`) cargadas desde **Neon PostgreSQL 17**.
2. Entra a **Registrarse como evaluador** y completa los **3 pasos**:
   - Paso 1: datos personales, institución, grado, áreas y semblanza (mínimo 30 caracteres).
   - Paso 2: categorías de preferencia y periodos de disponibilidad.
   - Paso 3: revisión de datos, aceptar aviso de privacidad y resolver el **CAPTCHA**.
3. Al enviar, copia el **folio generado** (ejemplo: `EV-26-XXXXXX`) y explica que el registro quedó en estado **Pendiente / En revisión** y **no otorga permisos de evaluador**.
4. *(Opcional — prueba de seguridad)*: intenta enviar el formulario otra vez con el mismo correo para mostrar el bloqueo de duplicados sin exponer datos privados.
5. Entra a **Estado de solicitud**, ingresa el folio y correo para verificar el estado `Pendiente / En revisión`.

#### 2. Revisión y dictamen como Organizador
1. Entra a **Iniciar sesión** (`/login`) con la cuenta de organizador:
   - **Correo:** `organizador@eventos-cientificos.org`
   - **Contraseña:** `Organizador2026!`
2. Muestra el **Resumen del evento** (4 indicadores KPI, gráfica por categoría y actividad reciente).
3. Entra a **Solicitudes**, usa los filtros o el buscador y abre la solicitud recién creada (o la de ejemplo `EV-26-DEMO02`).
4. Captura observaciones y haz clic en **Aprobar solicitud** (se abrirá el diálogo de confirmación obligatoria).
5. Al confirmar, copia el **enlace único de confirmación** que muestra la pantalla *(y menciona que cuando se activa `RESEND_API_KEY` o SMTP, ese mismo enlace llega al correo del aspirante)*.
6. *(Opcional)*: si quieres demostrar un rechazo, abre otra solicitud, haz clic en **Rechazar solicitud**, captura el motivo (mínimo 10 caracteres) y confirma.
7. Haz clic en **Cerrar sesión** en la barra lateral izquierda.

#### 3. Confirmación de invitación y activación de cuenta (Reto de seguridad)
1. Pega y abre el **enlace único de confirmación** (`/confirmar-invitacion?token=...`) en el navegador.
2. Verifica que aparecen los datos del evento y del aspirante.
3. *(Opcional — prueba de seguridad)*: intenta poner una contraseña débil como `123456` para demostrar que el servidor la rechaza.
4. Captura una contraseña segura (mínimo 10 caracteres, mayúscula, minúscula, número y símbolo, por ejemplo: `EvaluadorNuevo2026!`) y haz clic en **Confirmar participación**.
5. Aparecerá la pantalla de **Cuenta de evaluador habilitada**.
6. *(Prueba de seguridad clave)*: vuelve a pegar el mismo enlace de invitación en el navegador para demostrar que **era de un solo uso** y ya quedó invalidado.

#### 4. Autogestión del Evaluador y control de acceso (RBAC)
1. Entra a **Iniciar sesión** (`/login`) con el correo del evaluador recién activado y su contraseña (o usa la cuenta demo `dra.martinez@uv.mx` / `Evaluador2026!`).
2. En **Mi perfil**, muestra su información, categorías y fecha de autorización.
3. En **Preferencias y disponibilidad**, agrega o cambia una categoría o periodo de fechas y haz clic en **Guardar preferencias** (se persiste en Neon).
4. En **Notificaciones**, muestra el historial de mensajes recibidos y marca alguno como leído.
5. *(Prueba negativa de seguridad)*: escribe manualmente en la barra del navegador `/organizador/solicitudes` mientras sigues como evaluador para mostrar que la plataforma bloquea el acceso (*"No tienes permiso para esta acción"*).

#### 5. Verificación final en Auditoría y Neon
1. Cierra sesión y vuelve a entrar como **Organizador** (`organizador@eventos-cientificos.org` / `Organizador2026!`).
2. Entra a **Evaluadores** para mostrar al nuevo evaluador ya confirmado y disponible para el Módulo 3.
3. Entra a **Auditoría** para enseñar toda la trazabilidad registrada (`SOLICITUD_EVALUADOR_CREADA`, `SOLICITUD_EVALUADOR_APROBADA`, `EVALUADOR_CONFIRMADO_Y_ACTIVADO`, `EVALUADOR_PREFERENCIAS_ACTUALIZADAS`, `LOGIN_EXITOSO`, `LOGOUT`, `ACCESO_DENEGADO`).
4. *(Opcional)*: abre **Neon → Tables** para enseñar en vivo los registros guardados en `usuarios`, `usuario_rol`, `solicitudes_evaluador`, `evaluadores`, `evaluador_categoria`, `disponibilidad` y `auditoria`.

---

## Ejecución local

### 1. Base de datos (Neon o PostgreSQL 17 local)
```bash
# Opción A: PostgreSQL 17 local con Docker
docker compose up -d

# Opción B: Usar tu cadena JDBC de Neon en backend/.env
```

### 2. Backend (Spring Boot 3.5.11 / Java 21)
```bash
cd backend
cp .env.example .env
# Ajusta DATABASE_URL, DATABASE_USERNAME y DATABASE_PASSWORD si usas Neon
mvn spring-boot:run
```
Documentación Swagger disponible en: `http://localhost:8080/api/v1/docs`

### 3. Pruebas automatizadas (unitarias, integración y seguridad)
```bash
cd backend
mvn test
```

### 4. Frontend (React 19 + TypeScript 5.9)
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Disponible en: `http://localhost:5173`

---

## Despliegue en producción (GitHub + Neon + Render + Vercel)

### Paso 1: Subir el repositorio a GitHub
```bash
git init
git add .
git commit -m "feat(modulo2): implementacion completa modulo evaluadores"
git branch -M main
git remote add origin https://github.com/<TU_USUARIO>/<TU_REPO>.git
git push -u origin main
```

### Paso 2: Base de datos en Neon (PostgreSQL 17)
1. Crea un proyecto en [Neon](https://neon.tech) seleccionando **PostgreSQL 17**.
2. Copia el host, base de datos, usuario y contraseña.
3. Arma la URL JDBC:
   `jdbc:postgresql://<HOST_NEON>/<DB_NAME>?sslmode=require`
4. Flyway ejecutará automáticamente `V1__schema_base_y_modulo2.sql` y `V2__datos_semilla.sql` al arrancar el backend.

### Paso 3: Backend en Render (Docker con auto-deploy)
1. En [Render](https://render.com), crea un **Blueprint** (o **Web Service → Docker**) conectado a tu repositorio de GitHub (`render.yaml` ya está listo en la raíz).
2. Configura las variables de entorno:
   - `DATABASE_URL`: `jdbc:postgresql://<HOST_NEON>/<DB_NAME>?sslmode=require`
   - `DATABASE_USERNAME`: `<USUARIO_NEON>`
   - `DATABASE_PASSWORD`: `<PASSWORD_NEON>`
   - `APP_FRONTEND_URL`: `https://<TU_APP>.vercel.app`
   - `CORS_ALLOWED_ORIGINS`: `https://<TU_APP>.vercel.app`
   - (Correo real): `BREVO_API_KEY` + `MAIL_FROM=<tu_correo_verificado>` (recomendado: gratis, 300/día a **cualquier correo** sin dominio propio por HTTPS 443), **o** `RESEND_API_KEY`, **o** SMTP estándar (`MAIL_ENABLED=true`).
3. Copia la URL pública generada por Render (ej. `https://eventos-cientificos-mod2-api.onrender.com`).

### Paso 4: Frontend en Vercel (auto-deploy en cada `git push`)
1. En [Vercel](https://vercel.com), importa el mismo repositorio de GitHub.
2. En **Root Directory**, selecciona `frontend`.
3. En **Environment Variables**, agrega:
   - `VITE_API_BASE_URL` = `https://<TU_BACKEND>.onrender.com`
4. Despliega. A partir de ese momento, **cada `git push` a `main` actualizará automáticamente Vercel y Render**.
