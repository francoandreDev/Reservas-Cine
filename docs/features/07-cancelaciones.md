# feature/07-cancelaciones

## Problema del dominio

Una reserva puede cancelarse. Si se cancela, sus asientos no deben seguir bloqueados.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

Cancelar debe liberar correctamente los asientos para que puedan reservarse de nuevo.

## Solucion anterior que deja de funcionar

`feature/06-pagos` distingue reservas retenidas, pagadas, fallidas y vencidas, pero no permite cancelar una reserva vigente ni liberar su bloqueo.

## Analisis

La cancelacion es una transicion del dominio. No es una politica comercial compleja todavia; por eso se permite cancelar reservas `HELD` o `PAID` y se rechazan estados que ya no representan una reserva vigente.

## Decision de diseno

- Agregar estado `CANCELLED`.
- Agregar `Reservation.cancel()`.
- Agregar `CancelReservationUseCase`.
- Persistir la cancelacion y borrar los locks de asiento.

## Trade-offs

- No se modelan reembolsos ni ventanas de cancelacion.
- La liberacion se mantiene transaccional dentro del adaptador JDBC.
- Las reglas comerciales de cancelacion quedan para una fase de politicas si aparecen.

## Implementacion

- `Reservation.cancel()`
- `CancelReservationUseCase`
- `V5__add_cancelled_reservation_status.sql`
- `markReservationCancelledAndReleaseSeats(...)`

## Tests

La forma de probar esta fase es:

- Cancelar una reserva retenida.
- Cancelar una reserva pagada.
- Impedir cancelar una reserva con pago fallido.
- Verificar que el caso de uso invoque liberacion de asientos.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- `HELD -> CANCELLED` funciona.
- `PAID -> CANCELLED` funciona.
- `PAYMENT_FAILED -> CANCELLED` falla.
- La aplicacion libera los asientos al cancelar.

## Como depurar

- Si un estado no cancelable se cancela, revisar `Reservation.cancel()`.
- Si el asiento sigue bloqueado tras cancelar, revisar `markReservationCancelledAndReleaseSeats(...)`.
- Si falla la migracion, revisar el constraint `cinema_reservations_status_chk`.

## Commit sugerido

`feat(reservations): cancel reservations and release seats`
