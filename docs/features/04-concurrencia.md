# feature/04-concurrencia

## Problema del dominio

Dos usuarios pueden reservar el mismo asiento al mismo tiempo. `Screening` protege la regla en memoria, pero dos procesos pueden cargar la funcion cuando el asiento todavia aparece libre.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

## Solucion anterior que deja de funcionar

`Screening.reserveSeats(...)` funciona dentro de una sola instancia del Aggregate. No protege una carrera entre transacciones separadas que leen el mismo estado inicial.

## Analisis

- Race condition: dos transacciones leen la misma funcion antes de que alguna escriba la reserva.
- Optimistic locking: evita locks previos; se intenta escribir y se detecta conflicto al confirmar.
- Pessimistic locking: bloquea antes de decidir; protege la regla, pero reduce concurrencia y exige administrar esperas/deadlocks.

Para esta etapa se elige una escritura optimista respaldada por PostgreSQL con `primary key (screening_id, seat_code)` en `cinema_reserved_seats`.

## Decision de diseno

- Agregar un puerto `ScreeningReservationStore` en aplicacion.
- Agregar un adaptador JDBC en infraestructura.
- Persistir la ocupacion del asiento como una fila unica por funcion y asiento.
- Convertir el conflicto `DuplicateKeyException` en `DomainRuleViolation` con un mensaje estable.

## Trade-offs

- La base de datos se usa como ultima defensa transaccional de la invariante.
- No se bloquea la funcion completa; dos asientos distintos pueden avanzar sin pelear por el mismo lock logico.
- La restriccion SQL es tecnologia introducida ahora porque el problema ya es transaccional.
- No se agregan estados temporales, pagos ni cancelaciones todavia.

## Implementacion

- `V2__create_cinema_reservation_model.sql`
- `ScreeningReservationStore`
- `JdbcScreeningReservationStore`
- Test concurrente contra PostgreSQL con Testcontainers.

## Tests

La forma de probar esta fase es:

- Cargar la misma funcion en dos hilos antes de escribir.
- Intentar reservar el mismo asiento desde ambos hilos.
- Verificar que solo una escritura quede persistida.
- Verificar que la solicitud perdedora reciba `Seat is already reserved for this screening`.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- Testcontainers debe arrancar PostgreSQL.
- La prueba concurrente debe dejar una sola fila en `cinema_reserved_seats`.
- La solicitud perdedora debe fallar con `DomainRuleViolation`.

## Como depurar

- Si ambas reservas entran, revisar la PK de `cinema_reserved_seats`.
- Si falla con un error SQL sin traducir, revisar `JdbcScreeningReservationStore.appendReservation(...)`.
- Si el test se omite, Docker no esta disponible.

## Commit sugerido

`feat(reservations): protect seat booking under concurrency`
