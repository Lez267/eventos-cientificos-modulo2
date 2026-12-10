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
   - (Correo real): `RESEND_API_KEY` (recomendado en Render Free por HTTPS 443) + `MAIL_FROM`, **o** SMTP estándar (`MAIL_ENABLED=true`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`).
3. Copia la URL pública generada por Render (ej. `https://eventos-cientificos-mod2-api.onrender.com`).

### Paso 4: Frontend en Vercel (auto-deploy en cada `git push`)
1. En [Vercel](https://vercel.com), importa el mismo repositorio de GitHub.
2. En **Root Directory**, selecciona `frontend`.
3. En **Environment Variables**, agrega:
   - `VITE_API_BASE_URL` = `https://<TU_BACKEND>.onrender.com`
4. Despliega. A partir de ese momento, **cada `git push` a `main` actualizará automáticamente Vercel y Render**.
