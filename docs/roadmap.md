# Roadmap evolutivo

Este roadmap debe seguirse en orden.
No se avanza a la siguiente feature hasta cerrar completamente la actual segun `docs/project-rules.md`.

## feature/01-modelo-inicial

### Problema del dominio

Necesitamos representar la realidad basica de un cine que ofrece funciones y permite crear reservas.

### Solucion anterior que deja de funcionar

No existe modelo de dominio. Cualquier implementacion directa como tablas/controladores produciria un CRUD sin lenguaje del negocio.

### Decision esperada

Crear entidades, Value Objects y casos de uso basicos sin reglas complejas.

### Implementar unicamente

- `Screening`.
- `Auditorium`.
- `Seat`.
- `Customer`.
- `Reservation`.
- Casos de uso basicos para representar y crear una reserva.

### No implementar todavia

- Concurrencia.
- Eventos.
- CQRS.
- Estados.
- Politicas.
- Pago.
- Expiracion.

### Pruebas requeridas antes de cerrar

- Tests de dominio que demuestren que los objetos se crean con datos validos basicos.
- Tests de caso de uso que demuestren que una reserva basica puede solicitarse.
- Tests que documenten explicitamente las reglas que aun no existen para no simular cobertura falsa.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(domain): add initial cinema reservation model`.

## feature/02-reglas-de-negocio

### Problema del dominio

El sistema permite estados invalidos.

### Solucion anterior que deja de funcionar

El modelo inicial representa conceptos, pero no protege suficientemente sus invariantes.

### Decision esperada

Agregar solo las validaciones necesarias dentro del dominio.

### Implementar unicamente

- Reglas de construccion y comportamiento para evitar estados invalidos.
- Errores de dominio claros.

### No implementar todavia

- Aggregate Root definitivo si el problema todavia no lo exige.
- Concurrencia.
- Persistencia compleja.

### Pruebas requeridas antes de cerrar

- Tests de dominio para cada estado invalido detectado.
- Tests que demuestren que controladores o servicios de aplicacion no duplican reglas de negocio.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(domain): enforce basic cinema reservation rules`.

## feature/03-aggregate-funcion

### Problema del dominio

Hay que decidir quien protege la invariante principal.

### Regla en riesgo

Un asiento no puede estar reservado dos veces para la misma funcion.

### Solucion anterior que deja de funcionar

Entidades separadas pueden permitir reservas duplicadas si ninguna tiene autoridad clara sobre los asientos de una funcion.

### Decision esperada

Analizar Aggregates y elegir el Aggregate Root correcto.
La decision debe explicar por que `Screening` protege la disponibilidad de asientos mejor que alternativas como `Reservation` o `Seat`.

### Implementar unicamente

- Aggregate Root elegido.
- Metodos de comportamiento para reservar asientos desde el Aggregate.
- Reglas de consistencia dentro del limite del Aggregate.

### Pruebas requeridas antes de cerrar

- Test de dominio que intente reservar el mismo asiento dos veces en la misma funcion.
- Test de dominio que permita reservar el mismo asiento en funciones distintas si aplica al modelo.
- Test de caso de uso que demuestre que la escritura pasa por el Aggregate Root.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `refactor(domain): make screening protect seat reservation invariant`.

## feature/04-concurrencia

### Problema del dominio

Dos usuarios reservan el mismo asiento simultaneamente.

### Solucion anterior que deja de funcionar

El Aggregate protege la regla en memoria, pero dos transacciones concurrentes pueden leer disponibilidad al mismo tiempo.

### Decision esperada

Analizar race conditions, optimistic locking y pessimistic locking.
Elegir la solucion mas adecuada para el nivel de contencion esperado y justificarla.

### Implementar unicamente

- Control de concurrencia necesario para la invariante principal.
- Manejo de error predecible cuando la reserva pierde la carrera.

### Pruebas requeridas antes de cerrar

- Test de integracion concurrente contra PostgreSQL.
- Test que demuestre que solo una de dos reservas simultaneas puede confirmar el mismo asiento para la misma funcion.
- Test o verificacion de error para la solicitud perdedora.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Testcontainers debe ejecutarse, no omitirse.
- Commit sugerido: `feat(reservations): protect seat booking under concurrency`.

## feature/05-reserva-temporal

### Problema del dominio

El cliente selecciona asientos pero nunca paga.

### Solucion anterior que deja de funcionar

Una reserva indefinida bloquea asientos aunque no exista compra.

### Decision esperada

Agregar expiracion automatica de reservas sin introducir pagos completos todavia.

### Implementar unicamente

- Reserva temporal.
- Tiempo de expiracion.
- Liberacion de asientos expirados.

### Pruebas requeridas antes de cerrar

- Test de dominio para detectar reserva expirada.
- Test de aplicacion o integracion que libere asiento vencido.
- Test que demuestre que una reserva no expirada mantiene el bloqueo.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(reservations): expire temporary seat holds`.

## feature/06-pagos

### Problema del dominio

Reservar no significa comprar.

### Solucion anterior que deja de funcionar

La reserva temporal no representa el resultado del pago ni la diferencia entre hold y compra.

### Decision esperada

Agregar estados del dominio relacionados con pago solo cuando el flujo lo necesite.

### Implementar unicamente

- Estados de reserva vinculados al pago.
- Transiciones validas entre estados.
- Caso de uso para registrar resultado de pago.

### Pruebas requeridas antes de cerrar

- Tests de transiciones validas.
- Tests de transiciones invalidas.
- Test que asegure que un pago exitoso conserva los asientos.
- Test que asegure que un pago fallido o vencido no compra asientos.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(payments): model paid and unpaid reservation states`.

## feature/07-cancelaciones

### Problema del dominio

Una reserva puede cancelarse.

### Solucion anterior que deja de funcionar

Una reserva comprada o retenida no tiene forma de liberar asientos correctamente.

### Decision esperada

Modelar cancelaciones manteniendo consistencia de asientos y estado de reserva.

### Implementar unicamente

- Comportamiento de cancelacion.
- Liberacion de asientos.
- Restricciones sobre que reservas pueden cancelarse.

### Pruebas requeridas antes de cerrar

- Test que cancele una reserva y libere asientos.
- Test que impida cancelar estados no cancelables.
- Test de integracion que demuestre que un asiento cancelado puede reservarse de nuevo.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(reservations): cancel reservations and release seats`.

## feature/08-politicas

### Problema del dominio

Aparecen reglas comerciales modificables.

### Ejemplos

- Maximo de entradas.
- Descuentos.
- Promociones.
- Tipos de asiento.

### Solucion anterior que deja de funcionar

Reglas hardcodeadas dentro de entidades pueden volverse dificiles de cambiar cuando son politicas del negocio.

### Decision esperada

Introducir politicas solo para reglas que realmente cambian por negocio.

### Implementar unicamente

- Politicas necesarias para el problema elegido.
- Punto de extension claro sin generalizar de mas.

### Pruebas requeridas antes de cerrar

- Tests por politica.
- Tests de aplicacion que demuestren como se selecciona/aplica la politica.
- Test que demuestre que cambiar una politica no rompe la invariante principal.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(policies): add configurable cinema reservation policies`.

## feature/09-domain-events

### Problema del dominio

El dominio ya tiene suficiente complejidad y aparecen procesos secundarios que no deben acoplarse al flujo principal.

### Ejemplos

- Envio de correo.
- Estadisticas.
- Notificaciones.

### Solucion anterior que deja de funcionar

El caso de uso principal empieza a coordinar efectos secundarios que no pertenecen a la regla central de reserva.

### Decision esperada

Introducir Domain Events para desacoplar procesos secundarios.

### Implementar unicamente

- Eventos de dominio necesarios.
- Publicacion desde el dominio o la aplicacion segun la decision documentada.
- Handlers secundarios.

### Pruebas requeridas antes de cerrar

- Test de dominio o aplicacion que verifique que el evento se produce.
- Test del handler secundario.
- Test que demuestre que fallar un proceso secundario no rompe la consistencia principal, si esa es la decision tomada.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Commit sugerido: `feat(events): publish reservation domain events`.

## feature/10-escalabilidad

### Problema del dominio

El Aggregate comienza a ser un cuello de botella real o medible.

### Solucion anterior que deja de funcionar

El modelo transaccional directo protege bien la consistencia, pero puede no responder a necesidades de lectura, consulta o carga.

### Decision esperada

Analizar si tiene sentido introducir CQRS, proyecciones, cache o consistencia eventual.
No introducirlos si no hay evidencia.

### Implementar unicamente

- La tecnica minima que resuelve el cuello de botella demostrado.
- Observabilidad para detectar degradacion y frescura de datos.

### Pruebas requeridas antes de cerrar

- Test o benchmark que reproduzca el cuello de botella.
- Test de consistencia entre escritura y lectura si existen proyecciones.
- Test de invalidacion o TTL si se agrega cache.
- Prueba de contrato que demuestre que la API conserva comportamiento esperado.

### Evidencia esperada

- `cd backend && .\mvnw.cmd test`.
- Comando de medicion documentado.
- Commit sugerido: `perf(reservations): scale reservation reads with justified projections`.
