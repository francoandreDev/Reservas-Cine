# Reglas del proyecto

Este proyecto existe para aprender diseño de software con DDD, Clean Architecture y diseno evolutivo.
Las tecnologias son soporte, no el centro de la decision.

## Principio rector

No se construye un CRUD.
Se construye un sistema de reservas de cine cuya arquitectura evoluciona solo cuando aparece un problema real del dominio.

La secuencia obligatoria para cada cambio es:

1. Problema del dominio.
2. Regla del negocio en riesgo.
3. Analisis de por que la solucion anterior ya no alcanza.
4. Decision de diseno.
5. Trade-offs aceptados.
6. Implementacion.
7. Tests y evidencia.
8. Commit sugerido.

## Dominio

El sistema modela reservas de cine.

Conceptos principales:

- `Screening`: funcion.
- `Auditorium`: sala.
- `Seat`: asiento.
- `Customer`: cliente.
- `Reservation`: reserva.

La invariante principal es:

> Un asiento no puede estar reservado dos veces para la misma funcion.

Todo diseno debe proteger esa regla.

## Reglas de modelado

- Las reglas viven en el dominio.
- Los controladores no validan reglas de negocio.
- Los servicios de aplicacion no contienen reglas de negocio; coordinan casos de uso.
- Las entidades exponen comportamiento, no solo getters y setters.
- Los Aggregates existen para proteger invariantes.
- Los Value Objects representan conceptos, restricciones y lenguaje del negocio.
- No se introduce un patron hasta que el problema lo justifique.
- No se introduce una libreria hasta que exista una necesidad concreta.
- No se empieza por la base de datos ni se disena pensando en tablas.

## Reglas de arquitectura evolutiva

Cada feature debe empezar simple y hacer visible el dolor que justifica el siguiente paso.
Si una solucion anterior todavia representa correctamente la realidad del negocio, no se refactoriza por gusto.

No se permite introducir antes de tiempo:

- Concurrencia avanzada.
- Domain Events.
- CQRS.
- Proyecciones.
- Cache.
- Consistencia eventual.
- Estados de pago.
- Politicas configurables.

Cada una de esas decisiones aparece solo en la feature donde el roadmap declara el problema correspondiente.

## Flujo Git

Cada feature se trabaja en una rama propia:

```text
feature/01-modelo-inicial
feature/02-reglas-de-negocio
feature/03-aggregate-funcion
feature/04-concurrencia
feature/05-reserva-temporal
feature/06-pagos
feature/07-cancelaciones
feature/08-politicas
feature/09-domain-events
feature/10-escalabilidad
```

Antes de crear una rama se debe revisar `git status --short --branch`.
No se debe mezclar trabajo de dos features en una misma rama.
No se debe cerrar una feature sin commit sugerido.

## Contrato de entrega por feature

Una feature esta terminada solo si cumple todo esto:

- El problema del dominio esta escrito.
- La regla del negocio en riesgo esta escrita.
- La limitacion de la solucion anterior esta escrita.
- La decision de diseno esta escrita.
- Los trade-offs estan escritos.
- La implementacion compila.
- Los tests relevantes existen o se justifica por que todavia no aplican.
- Los tests automatizados pasan.
- Existe una forma manual clara de validar el comportamiento cuando sea necesario.
- La documentacion explica como depurar un fallo.
- El commit sugerido esta escrito en formato Conventional Commits.

## Regla de pruebas

Antes de dar una fase por finalizada se debe disenar como probar que el problema quedo resuelto.
La prueba debe fallar conceptualmente si el problema vuelve a aparecer.

Orden recomendado:

1. Pruebas de dominio para reglas puras.
2. Pruebas de aplicacion para casos de uso.
3. Pruebas de integracion para persistencia, transacciones y concurrencia.
4. Pruebas de API para contratos HTTP.
5. Pruebas de UI solo cuando exista comportamiento de usuario que validar.

No se acepta una entrega que solo "se ve bien" o "compila".
Debe existir evidencia de que la regla del negocio queda protegida.

## Formato de explicacion antes del codigo

Antes de implementar cada feature se debe escribir una explicacion breve:

- Que problema aparecio.
- Que regla del negocio esta en riesgo.
- Que decision de diseno se tomo.
- Que trade-offs tiene.

## Criterio para detenerse

Si se intenta introducir complejidad antes de tiempo, el trabajo se detiene y se documenta por que todavia no es necesaria.
La decision puede retomarse cuando aparezca el problema del dominio que la justifica.
