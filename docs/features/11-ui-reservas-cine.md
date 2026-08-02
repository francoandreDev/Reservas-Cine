# feature/11-ui-reservas-cine

## Problema del dominio

El dominio ya protege reservas temporales, pagos, cancelaciones, expiración y concurrencia, pero esas capacidades no eran visibles desde el navegador. Además, una reserva de cine real empieza eligiendo película, sala y horario, no una función fija.

## Qué solución anterior deja de funcionar

El panel inicial sólo confirmaba que Angular existía. La primera UI ya permitía reservar, pero seguía anclada a una función demo única; eso no representa la decisión real del cliente en cartelera.

## Análisis

La UI necesita leer cartelera, mostrar funciones por película y cargar el mapa de asientos de la función seleccionada. También necesita separar mentalmente las decisiones del usuario: primero elegir cuenta, luego función, después asientos y finalmente confirmar. La experiencia necesita señales visuales propias de cine, transiciones suaves, mejores posters y un switch claro/oscuro porque el usuario puede estar navegando en ambientes de baja luz. Además, cuando hay varias cuentas demo, el usuario debe distinguir entre sus asientos temporales/pagados y los asientos temporales/pagados de otros clientes. No debe duplicar reglas del dominio ni decidir disponibilidad por sí misma. Sólo presenta el estado devuelto por la API y bloquea acciones obvias para mejorar la experiencia.

## Decisión de diseño

Se agregó una capa REST mínima en `interfaces/rest/cinema`, un read model JDBC para cartelera/workspace y un seed demo idempotente con varias películas, salas y horarios. La lógica de negocio sigue en dominio y casos de uso. Angular separa modelos, cliente HTTP, store de pantalla, servicio de tema y componentes presentacionales. La experiencia visual se organiza desde una página inicial que actúa como nexo. Desde ahí se entra a la página de reservas o a la página de estadísticas. El flujo de reservas mantiene tres pasos internos: `Cartelera`, `Asientos` y `Reserva`.

## Arquitectura frontend

- `src/app/app.*`: shell mínimo de Angular.
- `src/app/core/theme`: servicio transversal de tema claro/oscuro.
- `src/app/features/booking/data-access`: contratos HTTP, modelos y store de pantalla.
- `src/app/features/booking/pages`: contenedor del flujo de reserva.
- `src/app/features/booking/ui`: componentes presentacionales sin llamadas HTTP.

La regla es que `ui` recibe datos y emite eventos; `pages` coordina el flujo; `data-access` habla con la API y traduce estado para la pantalla. El estado visual de asiento (`own-held`, `other-held`, `own-paid`, `other-paid`) es una traducción de presentación calculada en el store a partir de reservas reales.

## Navegación de páginas

La portada explica el propósito del sistema con lenguaje de usuario final: cómo elegir cuenta, escoger película y horario, seleccionar asientos, reservar por 15 minutos, pagar o cancelar. También permite elegir entre dos caminos:

- `Reservar entradas`: abre la experiencia de cartelera, asientos y confirmación.
- `Ver estadísticas`: abre una página separada de análisis operativo.

Tanto `Reservas` como `Estadísticas` tienen botón para volver al inicio. La barra de sesión sigue persistente porque la cuenta activa afecta las reservas visibles y la lectura de asientos propios/ajenos.

## Vista operativa

La vista `Estadísticas` resume ocupación por película, sala, usuario y horario. Es un read model: no crea reglas nuevas ni cambia el aggregate. Sirve para observar cómo se están ocupando las funciones sin consultar tablas manualmente.

Se usan gráficos simples con HTML/CSS porque el volumen demo es pequeño y todavía no apareció un problema que justifique una librería de visualización. La vista combina barras para comparar grupos y gráficos circulares para entender proporciones de temporales, pagados y disponibles. Cada gráfico conserva números visibles para que el dato sea legible aunque el color no sea suficiente.

## Manejo de usuario

La UI mantiene perfiles demo locales para que el flujo pueda probar reservas por cliente sin introducir autenticación antes de tiempo. Al reservar, el frontend envía `customerId` y `customerName` a la API. El mapa de asientos sigue bloqueando todas las reservas activas de la función, sin importar el usuario, mientras que la lista de "Tus reservas activas" se filtra por la cuenta seleccionada.

El selector vive en una barra superior persistente porque representa el contexto de sesión de toda la experiencia, no una decisión propia de cartelera ni del hero visual.

Esto mantiene separadas dos responsabilidades distintas:

- Disponibilidad: depende de la función completa y protege la invariante central.
- Pertenencia de reservas: depende del cliente seleccionado y sólo afecta la presentación.

## Trade-offs

La cartelera usa datos semilla para acelerar validación local. Todavía no hay catálogo administrativo de películas, salas ni funciones porque ese problema de negocio no apareció en el roadmap. La película sigue siendo atributo de `Screening`; no se creó un aggregate `Movie` porque la invariante central continúa viviendo en la función. Los posters son assets locales abstractos, no posters oficiales, para evitar dependencia de red y mantener el setup reproducible. Se mejoraron con composiciones más cercanas a afiche de cine, pero siguen siendo SVG propios para no agregar una dependencia visual externa antes de necesitarla.

## Tests

- Backend: `.\mvnw.cmd test`
- Frontend: `bun run test -- --watch=false`
- Build frontend: `bun run build`

## Validación manual

1. Levantar PostgreSQL con `docker compose up -d postgres`.
2. Levantar backend con `SERVER_PORT=8081 .\mvnw.cmd spring-boot:run`.
3. Levantar frontend con `bun run start -- --host 127.0.0.1 --port 4200`.
4. Abrir `http://127.0.0.1:4200/`.
5. Elegir una película y un horario de la cartelera.
6. Avanzar a `Asientos` y confirmar que aparece la sala/hora elegida.
7. Seleccionar uno o más asientos y avanzar a `Reserva`.
8. Confirmar que el resumen conserva película, sala, horario y asientos.
9. Reservar por 15 minutos.
10. Confirmar que los asientos quedan bloqueados sólo para esa función.
11. Pagar o cancelar una reserva y refrescar.
12. Cambiar de cuenta desde el selector de avatar y confirmar que "Tus reservas activas" sólo muestra reservas del usuario activo.
13. En `Asientos`, confirmar que una reserva temporal propia, una temporal ajena, una compra propia y una compra ajena tienen estados visuales distintos cuando existan datos para cada caso.
14. Entrar a `Reserva` sin elegir nuevos asientos cuando la cuenta activa ya tenga reservas activas.
15. Volver al inicio desde `Reservas`.
16. Abrir `Estadísticas` desde el inicio y revisar ocupación por película, sala, usuario y horario, incluyendo barras y gráficos circulares.
17. Volver al inicio desde `Estadísticas`.
18. Intentar reservar un asiento ya bloqueado desde otra cuenta o pestaña: la API debe rechazarlo y la UI debe mostrar el mensaje.
19. Cambiar entre modo claro y oscuro desde el switch de la cabecera.
20. Activar `prefers-reduced-motion` en el sistema o navegador y confirmar que las animaciones quedan prácticamente anuladas.

## Resultado esperado

La pantalla inicial explica el sistema y dirige al usuario a reservas o estadísticas. Reservas guía por cartelera, selección de asientos y confirmación. Estadísticas muestra ocupación en una página aparte. Cada página muestra sólo la información necesaria para decidir, con posters locales, transiciones suaves, feedback de API, bloqueo de asientos, distinción entre asientos propios/ajenos, reservas por usuario, pago, cancelación, liberación de vencidas, estadísticas operativas y persistencia de tema claro/oscuro.

## Commit sugerido

`feat(ui): add cinema reservation workspace`
