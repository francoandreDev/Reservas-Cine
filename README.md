# Reservas

Proyecto base para gestion de reservas con Angular, Spring Boot y PostgreSQL.

El objetivo de este setup inicial es dejar tres responsabilidades separadas desde el primer commit:

- `frontend/`: experiencia de usuario y estado visual.
- `backend/`: contratos HTTP, casos de uso, seguridad, observabilidad y acceso a datos.
- `database/`: reglas operativas de PostgreSQL y migraciones versionadas.

La explicacion de arquitectura vive en `docs/architecture.md`.
La explicacion de base de datos vive en `database/README.md`.
Las reglas de trabajo del proyecto viven en `docs/project-rules.md`.
El roadmap evolutivo vive en `docs/roadmap.md`.

## Requisitos

- Node compatible con Angular 22
- Bun 1.3+
- Java 25
- Docker

## Por que esta armado asi

- Angular esta aislado en `frontend/` para no mezclar UI con contratos de backend ni persistencia.
- Spring Boot esta aislado en `backend/` porque el API necesita validacion, seguridad, observabilidad y transacciones propias.
- PostgreSQL se versiona con Flyway porque el esquema es un contrato del sistema, no un efecto secundario de Hibernate.
- Maven wrapper queda dentro del backend para que no haga falta instalar Maven globalmente.
- Bun queda como package manager del frontend porque es el estandar local del workspace.
- PostgreSQL usa el puerto host `55432` para evitar conflicto con un PostgreSQL local en `5432`.

## Desarrollo

```powershell
docker compose up -d postgres
```

PostgreSQL queda expuesto en `localhost:55432` para evitar conflicto con instalaciones locales en `5432`.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

El backend usa `SERVER_PORT=8080` por defecto. Si `8080` ya esta ocupado:

```powershell
cd backend
$env:SERVER_PORT='8081'
.\mvnw.cmd spring-boot:run
```

```powershell
cd frontend
bun run start
```

El frontend queda disponible normalmente en `http://localhost:4200`.

## Verificacion

```powershell
cd backend
.\mvnw.cmd test
```

Con Docker activo, la prueba usa Testcontainers y valida PostgreSQL real mas Flyway.

```powershell
cd frontend
bun run test -- --watch=false
bun run build
```

El backend expone `GET /api/v1/system/status` para comprobar que el API esta disponible.

## Debug rapido

- PostgreSQL: `docker compose ps postgres` y `docker compose logs postgres`.
- Backend: revisar `backend/backend-dev.log` si se arranco con redireccion de logs local.
- Frontend: revisar `frontend/frontend-dev.log` si se arranco con redireccion de logs local.
- Conflicto de puerto PostgreSQL: confirmar que la app use `localhost:55432`, no `localhost:5432`.
- Conflicto de puerto backend: usar `SERVER_PORT=8081` u otro puerto libre.

## Estado esperado

Despues de levantar PostgreSQL y backend:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/v1/system/status
```

o, si se uso `SERVER_PORT=8081`:

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/v1/system/status
```

Debe devolver un JSON con `service` igual a `reservas-api` y `status` igual a `UP`.
