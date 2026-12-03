# MediLink MX — SaaS de Expediente Clínico Electrónico Multi-tenant

Stack: React (Vite) + Spring Boot 3 + PostgreSQL, orquestado con Docker.

## Ejecutar con Docker

```bash
docker compose up -d --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- Swagger: http://localhost:8080/api/swagger-ui.html

Credenciales iniciales (super admin):
- Correo: `admin@medilink.mx`
- Contraseña: `Admin123!`
- Tenant ID: `00000000-0000-0000-0000-000000000001`

Usuarios de demostración (tenant `11111111-1111-1111-1111-111111111111`, contraseña `Admin123!`):
- `medico@demo.mx` (MEDICO)
- `enfermeria@demo.mx` (ENFERMERIA)
- `recepcion@demo.mx` (RECEPCION)
- `admin@demo.mx` (ADMIN_CLINICA)
- `auditor@demo.mx` (AUDITOR)

## Bases de datos

- **PostgreSQL 16** (puerto 5432): base principal de la aplicación (JPA + Flyway).
- **MySQL 8.4** (puerto 3306): segunda base; el backend replica en ella todos los datos de PostgreSQL cada 15 s
  (`MysqlMirrorService`, se activa con `MYSQL_MIRROR_ENABLED=true`). Credenciales: `medilink` / `medilink`.

## PWA

El frontend es una PWA instalable (`manifest.webmanifest`, `sw.js`, íconos) y muestra un aviso cuando el
dispositivo está fuera de línea. El service worker solo se registra en el build de producción y nunca cachea `/api`.

## Desarrollo local

Backend:
```bash
cd backend
mvn spring-boot:run
```

Frontend:
```bash
cd frontend
npm install
npm run dev
```

## Módulos implementados

- M1 Gestión multi-tenant (tenants, sucursales, usuarios, RBAC)
- M2 ECE (pacientes, expedientes, notas NOM-004, signos vitales, diagnósticos, recetas)
- M3 Pasaporte clínico portátil (generar, consumir, confirmar, rechazar, revocar)
- M4 Seguridad (JWT, roles, bloqueo por intentos)
- M5 Auditoría (bitácora inalterable)
- M6 Interoperabilidad (API FHIR R4 básica)
- M7 Administración y suscripción
- M8 Portal del paciente (básico)
- M9 Reportes operativos

Cumplimiento NOM-004, NOM-024 y LFPDPPP by design (retención, auditoría, consentimiento, ARCO).
