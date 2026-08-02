# feature/09-domain-events

## Problema del dominio

El flujo de reservas ya tiene suficiente complejidad: holds, concurrencia, expiracion, pagos, cancelaciones y politicas. Ahora aparecen procesos secundarios como correo y estadisticas que no deben acoplarse al camino principal.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

Los procesos secundarios no deben romper ni revertir la decision principal de reservar o pagar.

## Solucion anterior que deja de funcionar

Los casos de uso podian terminar acumulando llamadas secundarias. Eso mezcla coordinacion del negocio principal con efectos laterales como email o metricas.

## Analisis

Ahora si tiene sentido introducir Domain Events porque ya hay decisiones del dominio que otros procesos quieren observar. Antes de esta fase habrian sido abstraccion prematura.

## Decision de diseno

- Agregar `DomainEvent`.
- Publicar `ReservationRequested` y `ReservationPaid` desde casos de uso despues de que la decision principal fue aceptada.
- Agregar `DomainEventPublisher` con handlers secundarios.
- Los handlers fallidos no rompen la consistencia principal.

## Trade-offs

- El publisher es sincronico y en memoria.
- No hay outbox ni broker todavia.
- Se acepta tolerar fallo secundario sin retry por ahora; si hace falta confiabilidad operacional, eso aparece como nuevo problema.

## Implementacion

- `ReservationRequested`
- `ReservationPaid`
- `DomainEventPublisher`
- `ReservationEmailNotificationHandler`
- `ReservationStatisticsHandler`

## Tests

La forma de probar esta fase es:

- Test de aplicacion que verifica emision de `ReservationRequested`.
- Test de aplicacion que verifica emision de `ReservationPaid`.
- Test de handler secundario.
- Test que demuestra que fallar un handler no rompe el flujo principal.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- Los eventos se publican despues de la decision principal.
- Email y estadisticas se acoplan a eventos, no a casos de uso concretos.
- Un fallo de handler secundario no lanza excepcion al flujo principal.

## Como depurar

- Si no aparece un evento, revisar el caso de uso que toma la decision.
- Si un handler afecta la reserva, revisar `DomainEventPublisher`.
- Si se requiere retry o garantias, no agregarlas aqui sin un problema operativo concreto.

## Commit sugerido

`feat(events): publish reservation domain events`
