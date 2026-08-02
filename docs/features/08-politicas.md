# feature/08-politicas

## Problema del dominio

Aparece una regla comercial modificable: el cine puede limitar el maximo de entradas por reserva.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

La politica de maximo de entradas no debe romper esa invariante ni quedar mezclada con la disponibilidad de asientos.

## Solucion anterior que deja de funcionar

`Screening` ya protege disponibilidad, pagos, expiracion y cancelacion. Si se hardcodea ahi cada regla comercial nueva, el Aggregate tendra demasiadas razones para cambiar.

## Analisis

La regla de maximo de entradas puede cambiar por decision comercial. No es una propiedad esencial de `Screening`; es una politica que se aplica al solicitar una reserva.

## Decision de diseno

- Agregar `ReservationPolicy` como contrato de dominio.
- Agregar `MaximumTicketsPolicy`.
- Agregar `ReservationPolicies` para componer reglas sin una jerarquia prematura.
- Hacer que la aplicacion seleccione la politica y que `Screening` la ejecute antes de reservar.

## Trade-offs

- La politica sigue siendo codigo, no configuracion externa.
- No se agregan descuentos, promociones ni tipos de asiento hasta que aparezca el problema concreto.
- La invariante principal se mantiene en `Screening`; las politicas no toman posesion de la disponibilidad.

## Implementacion

- `ReservationPolicy`
- `MaximumTicketsPolicy`
- `ReservationPolicies`
- Sobrecarga de `Screening.reserveSeats(...)` que recibe una politica
- Casos de uso configurables con una politica

## Tests

La forma de probar esta fase es:

- Test de politica que rechaza reservas sobre el maximo.
- Test de politica que acepta reservas dentro del maximo.
- Test de aplicacion que demuestra como se selecciona/aplica la politica.
- Test que demuestra que cambiar la politica no rompe la invariante principal.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- La politica rechaza solicitudes sobre el maximo permitido.
- La aplicacion delega la regla al dominio.
- `Screening` sigue rechazando asientos duplicados aunque existan politicas.

## Como depurar

- Si el maximo no se respeta, revisar `MaximumTicketsPolicy`.
- Si la aplicacion contiene la regla hardcodeada, moverla a una politica.
- Si se duplica un asiento, revisar `Screening.ensureSeatsAreAvailable(...)`, no la politica.

## Commit sugerido

`feat(policies): add configurable cinema reservation policies`
