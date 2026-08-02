# Arquitectura inicial

El proyecto usa una arquitectura hibrida: monorepo por runtime y, dentro del backend, capas por responsabilidad.

## Alcance

Este documento cubre el setup inicial, no todos los casos de negocio futuros.
La meta es que el proyecto arranque con fronteras claras y una ruta de crecimiento sencilla para reservas, recursos, usuarios y disponibilidad.
El orden de evolucion del dominio esta definido en `docs/roadmap.md`.
Las reglas de entrega estan definidas en `docs/project-rules.md`.

## Estructura

- `frontend/`: aplicacion Angular. Solo maneja experiencia de usuario, estado de UI, rutas y clientes HTTP.
- `backend/`: API Spring Boot. Expone contratos REST versionados y coordina casos de uso.
- `backend/src/main/java/com/frnco/reservas/domain`: reglas de negocio puras.
- `backend/src/main/java/com/frnco/reservas/application`: casos de uso y puertos.
- `backend/src/main/java/com/frnco/reservas/infrastructure`: configuracion, persistencia, seguridad y adaptadores tecnicos.
- `backend/src/main/java/com/frnco/reservas/interfaces`: controladores REST y DTOs de entrada/salida.
- `backend/src/main/resources/db/migration`: contratos de base de datos versionados con Flyway.
- `database/`: notas operativas de PostgreSQL.

## Por que arquitectura hibrida

La separacion principal es por runtime porque Angular, Spring Boot y PostgreSQL tienen ciclos de ejecucion, herramientas y fallos distintos.
Dentro del backend se usa separacion por capas para que el dominio no dependa de Spring, HTTP ni JPA.

Esto evita dos problemas comunes:

- Que un cambio de UI obligue a tocar reglas de negocio o migraciones.
- Que una decision de persistencia termine filtrandose a controladores o contratos publicos.

No se creo un backend multi-modulo todavia porque el proyecto esta iniciando.
Un multi-modulo Maven agregaria complejidad antes de tener suficiente superficie de dominio.
La frontera actual se documenta por paquetes y debe reforzarse mas adelante con ArchUnit cuando aparezcan mas casos de uso.

## Reglas de frontera

El frontend no conoce entidades JPA ni tablas.
Los controladores REST no deben contener reglas de negocio.
La capa `domain` no debe importar Spring ni persistencia.
Las migraciones son la fuente de verdad del esquema; Hibernate solo valida.

## Capas del backend

- `domain`: reglas del negocio, invariantes y modelos que no necesitan framework.
- `application`: casos de uso y puertos. Orquesta reglas del dominio sin conocer HTTP.
- `infrastructure`: configuracion tecnica, seguridad, persistencia, clientes externos y adaptadores.
- `interfaces`: controladores REST y DTOs. Traduce HTTP hacia casos de uso.

La direccion deseada de dependencias es `interfaces -> application -> domain` y `infrastructure -> application/domain`.
`domain` no debe importar nada de `interfaces` ni `infrastructure`.

## Decision actual

Se eligio Spring Boot con Maven wrapper, Angular con Bun y PostgreSQL con Flyway.
La primera migracion protege reservas confirmadas contra cruces de horario por recurso con un constraint `EXCLUDE` de PostgreSQL.

## Decisiones de backend

- Spring Boot se genero con Spring Initializr para partir de una base soportada por el ecosistema.
- Maven se eligio por convencion, onboarding simple y wrapper incluido.
- `spring.jpa.hibernate.ddl-auto=validate` evita que Hibernate modifique el esquema sin migracion.
- Spring Security se configura con deny-by-default: solo `GET /api/v1/system/status` y health quedan publicos.
- Actuator expone `health`, `info` y `metrics` para observabilidad inicial.
- La compresion HTTP queda habilitada para respuestas compresibles mayores a `1024` bytes.

## Decisiones de frontend

- Angular queda como SPA inicial, sin SSR, porque por ahora es una herramienta operativa interna y no una pagina publica indexable.
- Bun administra dependencias y scripts para mantener el estandar local.
- La UI inicial es una pantalla operativa minima, no una landing page, para priorizar el flujo real del producto.
- Los textos visibles estan en español; los nombres de archivos, identificadores y contratos quedan en ingles.

## Decisiones de base de datos

- PostgreSQL se usa porque las reservas necesitan consistencia fuerte, constraints, transacciones e indices.
- Flyway versiona el esquema porque la base de datos es un contrato compartido.
- La migracion inicial agrega checks, claves foraneas, indices y un constraint `EXCLUDE` para impedir reservas confirmadas solapadas por recurso.
- El host usa `55432` porque en esta maquina ya existe un PostgreSQL local en `5432`; dentro del contenedor se mantiene `5432`.
- El volumen se monta en `/var/lib/postgresql` porque las imagenes PostgreSQL 18 usan una carpeta de datos por version mayor.

## Validacion

- Frontend: `cd frontend && bun run build`.
- Backend: `cd backend && .\mvnw.cmd test`.
- Base local: `docker compose up -d postgres`.
- API local: `cd backend && .\mvnw.cmd spring-boot:run`.
- Estado esperado: `GET http://localhost:8080/api/v1/system/status` responde `UP`.

Si `8080` esta ocupado, ejecutar el backend con `SERVER_PORT=8081` y usar `http://localhost:8081/api/v1/system/status`.

## Riesgos conocidos y siguiente endurecimiento

- Las fronteras de paquetes estan documentadas, pero aun no estan enforced por ArchUnit.
- Todavia no hay OpenAPI; debe agregarse cuando aparezcan los primeros endpoints de negocio.
- No hay rate limiting aplicado todavia; debe agregarse antes de exponer endpoints mutables.
- No hay autenticacion real de usuarios; Spring Security esta en modo base y deny-by-default.
- No hay pruebas de concurrencia del constraint de reservas; deben agregarse cuando exista el caso de uso de creacion.

## Debug

- Si Angular falla, revisa version de Node con `node --version` y dependencias con `bun install`.
- Si Spring falla al iniciar, revisa `backend/src/main/resources/application.properties` y logs de Flyway.
- Si Spring no conecta a PostgreSQL, confirma que use `localhost:55432`.
- Si PostgreSQL falla, revisa `docker compose logs postgres`.
- Si `5432` aparece en errores locales, probablemente esta apuntando a otra instalacion de PostgreSQL.
