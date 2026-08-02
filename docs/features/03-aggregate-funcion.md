# feature/03-aggregate-funcion

## Problema del dominio

El sistema ya evita estados invalidos internos, pero dos reservas separadas todavia podian tomar el mismo asiento para la misma funcion si cada `Reservation` se creaba por su cuenta.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

## Solucion anterior que deja de funcionar

`Reservation.requested(...)` validaba que el asiento perteneciera a la sala, pero `Reservation` no conoce todas las reservas de una funcion. Por eso no puede saber si el asiento ya fue tomado en esa misma funcion.

## Analisis

Alternativas:

- `Reservation` como Aggregate Root: no alcanza, porque una reserva individual no conoce las otras reservas de la funcion.
- `Seat` como Aggregate Root: confunde el concepto fisico del asiento con su disponibilidad por funcion.
- `Screening` como Aggregate Root: representa la funcion concreta, conoce su auditorium y puede mantener las reservas aceptadas para esa funcion.

## Decision de diseno

`Screening` pasa a ser el Aggregate Root para reservar asientos de una funcion.
El caso de uso debe pedirle a `Screening` que reserve, y `Reservation` queda como entidad creada dentro de ese limite.

## Trade-offs

- `Screening` mantiene una coleccion de reservas en memoria por ahora.
- No se resuelve todavia la carrera entre dos procesos o transacciones concurrentes.
- La persistencia real del Aggregate se posterga hasta que el problema de concurrencia exija transacciones y versionado.

## Implementacion

- `Screening.reserveSeats(...)` valida disponibilidad antes de aceptar una reserva.
- `Screening.hasReservedSeat(...)` permite expresar disponibilidad dentro del Aggregate.
- `RequestReservationUseCase` ya no crea `Reservation` directamente.
- `Reservation` queda con constructor y factory de paquete para reducir creaciones fuera del dominio.

## Tests

La forma de probar esta fase es:

- Intentar reservar el mismo asiento dos veces en la misma funcion.
- Reservar el mismo asiento en funciones distintas.
- Verificar que el caso de uso pasa por `Screening`.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- La segunda reserva del mismo asiento para la misma funcion falla con `DomainRuleViolation`.
- El mismo asiento puede reservarse en otra funcion.
- El caso de uso recibe el mismo error del Aggregate si intenta duplicar una reserva.

## Como depurar

- Si se duplica un asiento dentro de la misma funcion, revisar `Screening.reserveSeats(...)`.
- Si el caso de uso crea reservas directamente, debe volver a delegar en `Screening`.
- Si aparece un fallo concurrente, no resolverlo en esta fase: pertenece a `feature/04-concurrencia`.

## Commit sugerido

`refactor(domain): make screening protect seat reservation invariant`
