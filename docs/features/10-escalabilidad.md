# feature/10-escalabilidad

## Problema del dominio

El roadmap pide analizar escalabilidad solo cuando el Aggregate empiece a ser un cuello de botella.

## Regla del negocio en riesgo

> Un asiento no puede estar reservado dos veces para la misma funcion.

Cualquier optimizacion de lectura o cache no puede debilitar la escritura consistente que protege esa regla.

## Solucion anterior que deja de funcionar

Con el estado actual no hay evidencia de que la solucion anterior haya dejado de funcionar. `Screening` protege la escritura, PostgreSQL protege la carrera concurrente y las consultas disponibles aun son internas.

## Analisis

Se evaluaron:

- CQRS: separaria escrituras y lecturas, pero hoy no existe una carga de lectura que lo justifique.
- Proyecciones: ayudarian para consultas densas de disponibilidad, pero aun no hay endpoints ni reportes que demanden latencia especifica.
- Cache: podria acelerar disponibilidad, pero introduciria invalidacion y riesgo de datos obsoletos sobre asientos.
- Consistencia eventual: no aplica para la invariante principal, que sigue requiriendo consistencia fuerte en escritura.

## Decision de diseno

No introducir CQRS, proyecciones, cache ni consistencia eventual en esta fase.

La implementacion correcta es una caracterizacion de rendimiento pequena que deje evidencia de que el Aggregate actual no es todavia un cuello de botella para una funcion chica/mediana.

## Trade-offs

- Se evita complejidad prematura.
- No hay optimizacion especulativa para lecturas.
- Si aparecen pantallas de disponibilidad con alto trafico, se reabre esta decision con mediciones reales.

## Implementacion

- `ScreeningScalabilityCharacterizationTest` mide una operacion repetida sobre 120 asientos/reservas dentro del Aggregate.
- No se agregan migraciones ni dependencias.

## Tests

La forma de probar esta fase es:

- Reproducir una carga local pequena sobre el Aggregate.
- Confirmar que no falla la invariante ni aparece una degradacion obvia.
- Mantener la suite completa como contrato de comportamiento.

Comando:

```powershell
cd backend
.\mvnw.cmd test
```

Resultado esperado:

- La caracterizacion completa 120 reservas en menos de 1 segundo en entorno local.
- Todos los tests previos siguen pasando.

## Como depurar

- Si esta prueba se vuelve lenta, revisar `Screening.hasReservedSeat(...)` y el tamano real esperado de una funcion.
- Si aparecen consultas de disponibilidad lentas, medirlas contra PostgreSQL con datos representativos antes de decidir CQRS/cache.
- Si se propone cache, documentar TTL, invalidacion y comportamiento ante escritura concurrente.

## Commit sugerido

`perf(reservations): document scaling decision without premature projections`
