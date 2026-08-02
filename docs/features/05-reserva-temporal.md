# feature/05-reserva-temporal

## Problema del dominio

Un cliente puede seleccionar asientos y nunca pagar. Si la reserva queda indefinida, el asiento se bloquea para siempre aunque no exista compra.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

La regla se protege, pero ahora necesita distinguir un bloqueo vigente de uno vencido.

## Solucion anterior que deja de funcionar

`feature/04-concurrencia` persiste una fila unica por funcion y asiento. Esa fila protege contra carreras, pero tambien mantiene ocupado el asiento aunque el cliente abandone el flujo.

## Analisis

El problema no exige pagos completos ni estados de compra. Solo exige que una reserva tenga un vencimiento y que sus asientos puedan liberarse cuando ese vencimiento llega.

## Decision de diseno

- Agregar `expiresAt` a `Reservation`.
- Agregar `Reservation.isExpiredAt(...)` como comportamiento de dominio.
- Agregar `ReleaseExpiredReservationsUseCase` para coordinar la liberacion.
- Agregar `ScreeningReservationStore.releaseExpiredReservations(...)` para borrar los locks vencidos en PostgreSQL.

## Trade-offs

- Se borra el bloqueo de asiento vencido, pero se conserva la fila de reserva para auditoria minima.
- No se agregan estados de pago todavia.
- La expiracion automatica queda modelada como caso de uso invocable; un scheduler real se puede agregar cuando exista el problema operativo.

## Implementacion

- `Reservation.expiresAt`
- `ReleaseExpiredReservationsUseCase`
- `V3__add_temporary_reservation_expiration.sql`
- Liberacion de filas en `cinema_reserved_seats` cuando `cinema_reservations.expires_at <= now`.

## Tests

La forma de probar esta fase es:

- Test de dominio para `Reservation.isExpiredAt(...)`.
- Test de integracion que libere un asiento vencido.
- Test de integracion que mantenga bloqueado un asiento no vencido.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- Las reservas vencidas liberan filas de `cinema_reserved_seats`.
- Las reservas no vencidas siguen bloqueando el asiento.

## Como depurar

- Si un hold vencido no se libera, revisar `expires_at` y `releaseExpiredReservations(...)`.
- Si un hold vigente se libera antes de tiempo, revisar el `now` usado por el caso de uso.
- Si falla la migracion, revisar que `expires_at` se agregue y rellene antes de marcarse `not null`.

## Commit sugerido

`feat(reservations): expire temporary seat holds`
