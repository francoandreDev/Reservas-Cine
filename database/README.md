# Base de datos

El proyecto usa PostgreSQL 18 en desarrollo local mediante `docker-compose.yml`.
El puerto host es `55432`; dentro del contenedor PostgreSQL sigue usando `5432`.

La version del esquema vive en migraciones Flyway dentro de `backend/src/main/resources/db/migration`.
No se debe modificar la base manualmente: cualquier cambio de contrato debe entrar como nueva migracion.

## Por que PostgreSQL

Una reserva es un dato transaccional con invariantes fuertes: pertenece a un recurso, tiene un rango horario valido y no debe solaparse con otra reserva confirmada del mismo recurso.
PostgreSQL permite proteger esas reglas cerca del dato con constraints, indices y transacciones.

## Por que Flyway

El esquema es parte del contrato del sistema.
Flyway deja cada cambio versionado, revisable y repetible en cualquier ambiente.
Hibernate queda en modo `validate` para comprobar que las entidades futuras coincidan con la base, no para crear o cambiar tablas automaticamente.

## Puertos y volumen

- Host: `localhost:55432`.
- Contenedor: `5432`.
- Volumen Docker: `reservas_postgres_cluster_data`.
- Ruta del volumen en contenedor: `/var/lib/postgresql`.

Se usa `55432` porque puede existir un PostgreSQL local en `5432`.
Se monta `/var/lib/postgresql` porque PostgreSQL 18 organiza datos por version mayor dentro de esa ruta.

## Esquema inicial

`V1__create_reservation_schema.sql` crea:

- `resources`: recursos reservables.
- `reservations`: reservas asociadas a un recurso.
- Checks de campos no vacios, estado permitido y orden temporal.
- Indices por recurso/fecha y estado/fecha.
- Constraint `reservations_no_confirmed_overlap` para impedir solapes de reservas confirmadas.

El constraint de solape usa `btree_gist` y `tstzrange`.
Esto coloca una regla critica en PostgreSQL, donde todas las rutas de escritura deben respetarla.

## Validacion

1. Ejecuta `docker compose up -d postgres`.
2. Verifica `docker compose ps postgres`.
3. Esperado: el servicio `postgres` debe estar `healthy` y exponer `55432->5432`.
4. Ejecuta `cd backend && .\mvnw.cmd test`.
5. Esperado: Flyway aplica `V1__create_reservation_schema.sql` y el contexto Spring inicia contra PostgreSQL. Si Docker no esta activo, la prueba de Testcontainers se omite.

## Comprobacion manual opcional

Si no tienes `psql` instalado en Windows, usa el cliente dentro de Docker:

```powershell
docker run --rm postgres:18-alpine psql "postgresql://reservas_app:reservas_dev_password@host.docker.internal:55432/reservas" -c "select current_user, current_database();"
```

Resultado esperado:

```text
 current_user | current_database
--------------+------------------
 reservas_app | reservas
```

## Debug

Revisa `docker compose logs postgres` si la base no levanta.
Revisa los logs de Spring si Flyway falla; los errores de constraints o sintaxis salen durante el arranque.
Si aparece `password authentication failed` al usar `5432`, probablemente estas conectando contra un PostgreSQL local distinto al contenedor.
Usa `55432` para el proyecto.

## Operacion local

Para detener la base sin borrar datos:

```powershell
docker compose stop postgres
```

Para borrar el volumen de desarrollo y reconstruir la base desde cero:

```powershell
docker compose down -v
docker compose up -d postgres
```

Solo usa `down -v` cuando aceptes perder los datos locales.
