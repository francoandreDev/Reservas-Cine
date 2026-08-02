# feature/02-reglas-de-negocio

## Problema del dominio

El modelo inicial ya nombra los conceptos del cine, pero todavia permite estados que no representan una operacion real: funciones sin duracion valida, salas sin asientos, asientos repetidos dentro de una sala o reservas vacias.

## Regla del negocio en riesgo

La regla principal sigue siendo:

> Un asiento no puede estar reservado dos veces para la misma funcion.

En esta fase la regla en riesgo se aproxima desde estados internos invalidos. Si una reserva puede pedir un asiento inexistente o duplicar asientos dentro de la misma solicitud, el sistema no tiene una base confiable para proteger la invariante principal despues.

## Solucion anterior que deja de funcionar

`feature/01-modelo-inicial` representaba conceptos, pero aceptaba listas vacias, horarios incoherentes y reservas sobre asientos que no pertenecen a la sala de la funcion.

## Analisis

El problema no exige todavia concurrencia, persistencia, eventos ni definir el Aggregate Root principal. Si se resolviera desde controladores o servicios de aplicacion, la regla quedaria duplicada y seria facil crear estados invalidos desde otro flujo.

## Decision de diseno

- Agregar `DomainRuleViolation` como error explicito del dominio.
- Mantener las validaciones dentro de entidades y Value Objects.
- Hacer que `Reservation.requested(...)` valide que los asientos solicitados pertenezcan al auditorium de la funcion.
- Mantener `RequestReservationUseCase` como coordinador: genera identidad y delega la regla al dominio.

## Trade-offs

- La validacion de pertenencia de asiento vive temporalmente en `Reservation.requested(...)`.
- Aun no se protege la duplicidad entre dos reservas distintas para la misma funcion.
- No se introduce un Aggregate Root definitivo hasta `feature/03-aggregate-funcion`, donde el problema sera decidir quien protege esa invariante completa.

## Implementacion

Codigo principal:

- `DomainRuleViolation`
- Validaciones en `ScreeningSchedule`, `Auditorium`, `Customer`, `MovieTitle`, `SeatCode` y `Reservation`
- Delegacion desde `RequestReservationUseCase` hacia `Reservation.requested(...)`

## Tests

La forma de probar esta fase es:

- Tests de dominio por cada estado invalido agregado.
- Test de aplicacion que demuestra que el caso de uso no reimplementa la regla, sino que recibe el error del dominio.
- Tests existentes que siguen documentando que la duplicidad entre reservas distintas aun no esta protegida.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- Los estados invalidos fallan con `DomainRuleViolation`.
- Una reserva con asiento fuera del auditorium de la funcion falla desde el dominio.
- Dos reservas separadas sobre el mismo asiento aun pueden crearse, dejando preparado el problema de `feature/03-aggregate-funcion`.

## Como depurar

- Si se acepta un estado invalido, buscar primero la entidad o Value Object responsable.
- Si el caso de uso contiene validaciones de negocio, moverlas al dominio.
- Si el fallo viene de Spring/Flyway, esta feature no deberia haber cambiado runtime ni persistencia.

## Commit sugerido

`feat(domain): enforce basic cinema reservation rules`
