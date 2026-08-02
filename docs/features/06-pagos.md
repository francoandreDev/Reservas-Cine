# feature/06-pagos

## Problema del dominio

Reservar no significa comprar. Una reserva temporal bloquea asientos, pero el negocio necesita representar que el pago puede aprobarse o fallar.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

El pago exitoso debe conservar los asientos. El pago fallido o vencido no debe convertir el hold en compra.

## Solucion anterior que deja de funcionar

`feature/05-reserva-temporal` solo sabia liberar holds vencidos. No podia expresar si una reserva habia sido pagada ni si el pago habia fallado.

## Analisis

Ahora los estados son necesarios porque el negocio distingue resultados: `HELD`, `PAID`, `PAYMENT_FAILED` y `EXPIRED`.
No se introducen eventos ni notificaciones porque todavia no hay procesos secundarios.

## Decision de diseno

- Agregar `ReservationStatus`.
- Agregar transiciones de dominio en `Reservation`.
- Agregar `RegisterPaymentResultUseCase`.
- Persistir el estado de la reserva en PostgreSQL.
- Liberar asientos cuando el pago falla.

## Trade-offs

- El estado se mantiene dentro de `Reservation`; no se agrega una maquina de estados externa.
- Un hold expirado no puede pasar a `PAID`.
- El pago fallido libera asientos inmediatamente.
- No se modelan proveedores de pago reales todavia.

## Implementacion

- `Reservation.confirmPaymentAt(...)`
- `Reservation.markPaymentFailed()`
- `RegisterPaymentResultUseCase`
- `V4__add_reservation_payment_status.sql`
- Metodos de persistencia para marcar pagado o fallido.

## Tests

La forma de probar esta fase es:

- Tests de transiciones validas.
- Tests de transiciones invalidas.
- Test de caso de uso para pago exitoso.
- Test de caso de uso para pago fallido.
- Test que impide pagar una reserva vencida.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- `HELD -> PAID` funciona antes del vencimiento.
- `HELD -> PAYMENT_FAILED` funciona.
- Una reserva vencida no puede pagarse.
- Un pago fallido invoca la liberacion del hold.

## Como depurar

- Si se permite pagar una reserva vencida, revisar `Reservation.confirmPaymentAt(...)`.
- Si un pago fallido conserva el bloqueo, revisar `markPaymentFailedAndReleaseSeats(...)`.
- Si aparece un estado desconocido, revisar el check constraint de `cinema_reservations.status`.

## Commit sugerido

`feat(payments): model paid and unpaid reservation states`
