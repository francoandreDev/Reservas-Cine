# feature/01-modelo-inicial

## Problema del dominio

El sistema necesita representar la realidad minima de un cine: funciones, salas, asientos, clientes y reservas.
Sin este lenguaje, cualquier solucion empieza como un CRUD de tablas o endpoints y no como un modelo del negocio.

## Regla del negocio en riesgo

La invariante principal todavia no se protege en esta fase:

> Un asiento no puede estar reservado dos veces para la misma funcion.

Esta feature no intenta resolverla. La deja visible mediante tests para justificar la siguiente evolucion.

## Solucion anterior que deja de funcionar

El scaffold inicial solo verificaba que la aplicacion Spring levantara. No existia un modelo que expresara que es una funcion, una sala, un asiento, un cliente o una reserva.

## Analisis

El problema actual no es concurrencia, pago, expiracion ni persistencia. El problema es que el lenguaje del negocio no existe en codigo.

Por eso el dominio se implementa como clases Java simples, sin Spring, JPA ni repositorios. El caso de uso de aplicacion coordina la creacion de una reserva basica, pero no decide reglas de negocio complejas.

## Decision de diseno

- `Screening`, `Auditorium`, `Seat`, `Customer` y `Reservation` viven en `domain.model`.
- Los identificadores y conceptos simples se modelan como Value Objects.
- `RequestReservationUseCase` vive en `application.usecase` y crea una `Reservation` basica desde una funcion, cliente y asientos.
- No se agrega persistencia de reservas todavia porque el problema de esta fase es representacion, no almacenamiento.

## Trade-offs

- Se aceptan validaciones basicas de construccion para evitar objetos sin identidad o nombre.
- No se evita aun reservar el mismo asiento dos veces para la misma funcion.
- No se verifica aun que un asiento pedido pertenezca a la sala.
- No se agregan estados, pagos, expiracion, eventos, CQRS ni concurrencia.

## Implementacion

Codigo principal:

- `backend/src/main/java/com/frnco/reservas/domain/model`
- `backend/src/main/java/com/frnco/reservas/application/usecase`

## Tests

La forma de probar esta fase es:

- Tests de dominio para demostrar que los conceptos basicos se crean con datos validos.
- Tests de aplicacion para demostrar que una reserva basica puede solicitarse.
- Tests que documenten explicitamente que la invariante principal aun no esta protegida.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- Los tests de dominio pasan.
- El caso de uso crea una reserva con `screeningId`, `customerId` y asientos.
- Los tests `documentsRulesThatAreNotImplementedYet` y `doesNotProtectDuplicateReservationsYet` muestran el dolor que habilita `feature/03-aggregate-funcion`.

## Como depurar

- Si falla una construccion basica, revisar Value Objects en `domain.model`.
- Si falla la creacion de reserva, revisar `RequestReservationUseCase`.
- Si falla el contexto Spring, revisar la configuracion de PostgreSQL y Flyway, porque esta feature no cambia runtime web.

## Commit sugerido

`feat(domain): add initial cinema reservation model`
