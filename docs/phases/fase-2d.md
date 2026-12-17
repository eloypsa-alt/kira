# Carta de fase · 2D: nueva dirección visual

> Carta redactada a partir del plan aprobado. Sigue el protocolo de desarrollo autónomo supervisado
> ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md), ADR-018). Esta carta autoriza la etapa cuando el autor la
> aprueba. No autoriza ninguno de los cambios sensibles de la sección "Autorizaciones específicas pendientes".

## Estado

| Campo | Valor |
| --- | --- |
| Plan técnico de origen | "KIRA: plan de la nueva dirección visual": V1 a V5 aprobadas tal como están el 14 de diciembre de 2026, 22:22 UTC (tarjeta de decisión) |
| Carta aprobada por el autor | 14 de diciembre de 2026, 22:58 UTC (tarjeta de decisión en el hilo del proyecto) |
| Rama | `fase-2/2d-1-direccion-visual` (PR 2D-1, etapas 1 a 4, fusionado); `fase-2/2d-2-esferas` (PR 2D-2, etapa 5); después `fase-2/2d-3-perfil-ajustes` (PR 2D-3, etapa 6) |
| PR | 2D-1: [#17](https://github.com/eloypsa-alt/kira/pull/17) (fusionado, 445fceb) · 2D-2: este PR · 2D-3: pendiente |
| Estado | En curso (2D-2). Ampliación V6 aprobada el 15 de diciembre de 2026, 02:14 UTC (tarjeta de decisión) |

## Origen

El 14 de diciembre el autor envió su documento de referencia "KIRA · Dirección visual · Inicio · Concepto 02"
("Organic Editorial Experience") y pidió "un eje más completo para la app en cuanto al diseño, con más colores",
sin cambiar la tipografía. La 2C-1 se fusionó antes (PR 16). La etapa 4 de la 2C (Perfil y Ajustes) pasa a ser
la etapa 5 de esta carta, para construirla directamente con el estilo nuevo.

## Decisiones del autor, que forman parte de la carta

1. **V1:** paleta de la referencia: oliva `#6B7A3F`, mora `#3A1532`, cereza `#8E1B1B`, crema `#F4E9DB` y oscuro
   `#0B0B0B`. Texto crema sobre las superficies de color. Variantes accesibles solo cuando hay texto: oliva
   `#5F6D38` bajo texto crema (4,7:1), oliva `#718142` y cereza `#DC4747` como texto sobre el fondo oscuro
   (4,6:1 y 4,7:1). Objetivo WCAG AA: 4,5:1 para texto normal y 3:1 para iconos y texto grande.
2. **V2:** el amarillo `#FFBE59` y el ámbar `#B77A28` actuales se retiran; el oliva y el crema ocupan su papel
   (seleccionado, destacado, foco). Los bocetos animados de los diálogos pasan a cereza (eliminar), oliva
   (calendario) y mora (preguntas).
3. **V3:** "Tus espacios" vuelven a Inicio como 4 tarjetas de color (Academic, Personal, Projects, Ideas). Sustituye
   la parte de D2 (carta 2C) que los quitó de Inicio.
4. **V4:** las esculturas se dibujan en código (formas orgánicas con degradados de luz y sombra), sin imágenes ni
   recursos de terceros. La pieza acepta también una imagen, para el futuro.
5. **V5:** orden: paleta y fondo → piezas nuevas → Inicio → resto de pantallas → Perfil y Ajustes.
6. **V6 (14 dic, 23:13, ampliación de la carta):** el prototipo del autor (lámina 3 de Canva, "pelotitas de
   elección") sustituye en Inicio las 4 tarjetas de "Tus espacios" (cambia V3). Es un selector de esferas en
   diagonal que se gira deslizando el dedo: la esfera del frente es la elegida. Recorre primero los 4 espacios y
   después las 4 herramientas (Inbox, Alert, Focus, Progress). El título de arriba dice "Espacios" o
   "Herramientas" según el grupo, y abajo aparecen el nombre y la descripción de la opción del frente. Tocar la
   esfera del frente, o su nombre, abre esa opción. El menú lateral no cambia.

Se mantienen: Manrope y sus tamaños, las 5 pestañas y el menú lateral, el movimiento de la 2C y la opción de
apagarlo, y todo lo que guarda cada pantalla. El saludo usa el nombre del Perfil; sin nombre, dice "Hola.".

## Alcance

**Incluye:**

- 2D-1 (etapas 1 a 4): tokens de color y fondo con degradado; componentes existentes adaptados; piezas nuevas
  (portada editorial, escultura, tarjeta orgánica, tarjeta de agenda, tarjeta de resumen del día, tarjeta de
  espacio, barra de navegación orgánica); Inicio con la composición del plan; Academic, Projects, Personal,
  Ideas, secciones por llegar y menú lateral con el estilo nuevo.
- 2D-2 (etapa 5): selector de esferas de V6 en Inicio, con esferas de cerámica dibujadas en código (V4), gesto de
  deslizar, alternativa sin gesto (tocar una esfera lateral la trae al frente) y lectura completa con TalkBack y
  VoiceOver (cada esfera es un botón con su nombre).
- 2D-3 (etapa 6): Perfil (D4 de la carta 2C) y Ajustes con cuatro secciones (D6), con el estilo nuevo y el
  prototipo de Ajustes del autor cuando lo envíe; la foto pequeña y el nombre en Inicio.
- ADR nuevo con la dirección visual, `README.md` y `docs/KIRA_CONTEXT.md` al día.

**Queda fuera (no se toca en esta fase):**

- Funciones de las Fases 3 a 9: Próximo compromiso y Tu día invitan a su espacio sin inventar datos.
- Imágenes 3D o fotos de terceros; imágenes decorativas tipo Pinterest (D5, Fase 4).
- Tipografía, el esquema de datos v1, las migraciones, la firma, `android.yml` y los secretos.
- Cambiar o mover los archivos de almacenamiento existentes (`kira.db`, `kira_preferences`).

**Archivos y módulos permitidos:**

- `core/designsystem/`, `shared/`, `app/` (pruebas y capturas de Android), `iosApp/` si hace falta.
- `core/domain/` y `core/data/` solo en el 2D-3, para el perfil: claves nuevas dentro de `kira_preferences` y la
  foto (ver autorización 2). Sin tocar Room.
- `.github/scripts/walk_app.py` y `.github/scripts/apk_strings.json`.
- `docs/` (ADR nuevos al final de `DECISIONS.md`, esta carta, la carta 2C, `KIRA_CONTEXT.md`) y `README.md`.

**Dependencias nuevas o actualizadas (con versión exacta):**

| Dependencia | Versión | Motivo |
| --- | --- | --- |
| Ninguna prevista | — | Degradados, formas y sombras con Compose; el selector de fotos ya está en `activity-compose` 1.13.0. Si una etapa necesitara otra, se anota aquí antes de añadirla |

## Etapas y criterios de aceptación

| # | Etapa | Criterio de aceptación | Commit | Recuento de la CI (Linux / iOS) | Run |
| --- | --- | --- | --- | --- | --- |
| 1 | Paleta y fondo (2D-1) | Tokens nuevos; ningún uso restante de amarillo o ámbar; contrastes de V1 comprobados en una prueba; capturas regrabadas y revisadas por el autor antes de seguir | 20aae08, 9438584 | Linux 86 (domain 9, data 13, designsystem 14, shared 29, app 21) / iOS 58 (domain 9, data 7, designsystem 14, shared 28), recuentos finales del PR en dfdd353 | Android 49433170380, iOS 49433186349 |
| 2 | Piezas nuevas (2D-1) | Las 7 piezas en el catálogo de diseño, con pruebas comunes (Android e iPhone); la escultura queda quieta con las animaciones apagadas | 71c3183, 681813d | Linux 86 (domain 9, data 13, designsystem 14, shared 29, app 21) / iOS 58 (domain 9, data 7, designsystem 14, shared 28), recuentos finales del PR en dfdd353 | Android 49433170380, iOS 49433186349 |
| 3 | Inicio (2D-1) | Portada, Próximo compromiso, Tu día, Tus espacios, Actividad reciente y barra orgánica; sin datos ficticios; pruebas de Inicio y de navegación; capturas revisadas por el autor y `KIRA-apk` en su teléfono | 8f5d609, 59ba77f, 7975837 | Linux 86 (domain 9, data 13, designsystem 14, shared 29, app 21) / iOS 58 (domain 9, data 7, designsystem 14, shared 28), recuentos finales del PR en dfdd353 | Android 49433170380, iOS 49433186349 |
| 4 | Resto de pantallas (2D-1) | Academic, Projects, Personal, Ideas, secciones por llegar, menú lateral y diálogos con el estilo nuevo; capturas revisadas | 3d0ea15, 5ebde6a, c55df60 | Linux 86 (domain 9, data 13, designsystem 14, shared 29, app 21) / iOS 58 (domain 9, data 7, designsystem 14, shared 28), recuentos finales del PR en dfdd353 | Android 49433170380, iOS 49433186349 |
| 5 | Selector de esferas (2D-2) | En Inicio, en lugar de las 4 tarjetas: 8 opciones (4 espacios y 4 herramientas); deslizar gira y cambia el título del grupo y el nombre y la descripción de abajo; tocar la esfera del frente abre la opción; tocar una lateral la trae al frente; con las animaciones apagadas cambia sin giro; pruebas comunes (Android e iPhone) y de navegación; capturas revisadas por el autor y `KIRA-apk` en su teléfono | e422001, bc2b23d, 186a922, 77da4e9, c1f8a9d | Linux 90 (domain 9, data 13, designsystem 16, shared 30, app 22) / iOS 61 (domain 9, data 7, designsystem 16, shared 29) en c1f8a9d | Android 50026914080, iOS 50029181522 |
| 6 | Perfil y Ajustes (2D-3) | Criterio de la etapa 4 de la carta 2C, con el estilo nuevo; el saludo de Inicio usa el nombre guardado; prueba de actualización en el teléfono del autor | | | |

Los recuentos se copian de la CI, nunca de una ejecución local. Las pruebas del simulador de iOS se lanzan a mano
(ADR-020) antes de marcar cada PR como listo. Las etapas 1 a 4 van en el mismo PR (17), así que comparten los recuentos finales. Cada PR pasa la revisión independiente y necesita la autorización de
fusión del autor por separado.

## Autorizaciones específicas pendientes

Cambios que la aprobación de esta carta **no** autoriza ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md) §4.3).
Claude los pide al llegar a la etapa, con una tarjeta de decisión. El autor la concede y pone la etiqueta
`sensible-autorizado` en el PR.

| Cambio exacto | Categoría (firma, secretos, esquema, migración, rutas, protecciones, ADR anterior) | Etapa | Concedida (fecha) |
| --- | --- | --- | --- |
| 1. `.github/workflows/multiplatform.yml`: ajustar los recuentos esperados de `KIRA_EXPECTED_IOS_TESTS` con las pruebas nuevas o retiradas de cada PR | Protecciones | 1 a 6 | |
| 2. Un archivo de almacenamiento nuevo para la foto de perfil (`profile_photo.jpg`, en la misma carpeta privada que `kira.db`), declarado en `KiraDataLayer.android.kt` y `KiraDataLayer.ios.kt`. No cambia ni mueve los archivos existentes (trasladada desde la carta 2C) | Rutas | 6 | |

Si una etapa necesitara cambiar el esquema de datos, me detengo y lo consulto antes: versión nueva exportada,
migración y prueba de que los datos sobreviven (ADR-013).

## Decisiones tomadas durante la fase

| Fecha | Decisión | Motivo | Alternativa descartada |
| --- | --- | --- | --- |
| 2026-12-14 | Para texto y trazos sobre las tarjetas oscuras se usan oliva `#A3B068`, cereza `#E87878` y mora `#C77BB7`, más claras que las variantes de V1 (`#718142`, `#DC4747`) | Las de V1 cumplen sobre el fondo, pero no sobre las tarjetas (`#1E1519`) ni sobre mora: 4,3:1 y 3,8:1. Las nuevas pasan 5,5:1 en todos los fondos (`KiraContrastTest`). Mismo tono, más luz | Las variantes de V1, que fallan en las tarjetas |
| 2026-12-14 | Los seis colores de etiqueta de asignaturas y proyectos (incluidos amarillo y ámbar) se mantienen | Son la elección del usuario, se guardan por nombre (`ColorTag`) y solo se ven como muestras | Cambiarlos, lo que alteraría lo que el usuario eligió |
| 2026-12-14 | Las esculturas quedan quietas siempre | Una animación sin fin con fotogramas deja la app "ocupada" y rompe las pruebas (ADR-022); quietas cumplen el criterio de la etapa 2 sin gastar batería | Respiración o giro lento |
| 2026-12-14 | La pestaña elegida de la barra de abajo lleva un halo de luz oliva y un círculo oliva hondo; las demás, sin halo | Petición del autor: la luz leve bajo el botón de la casa de su referencia | Subrayado a mano de la 2C |
| 2026-12-14 | Idea del autor (lámina de Canva, descartada como diseño): girar entre espacios deslizando el dedo. Se valora en la etapa 3, sin cambiar V3 | El autor pidió quedarse con su referencia principal y tomar solo la idea | Construir la lámina de Canva |
| 2026-12-14 | Etapa 4: cada espacio tiene su color fijo (Academic crema, Personal mora, Projects oliva, Ideas cereza), compartido por su tarjeta de Inicio y una escultura en la cabecera de su pantalla. Los paneles pasan a las esquinas orgánicas 32/14 y el tono oscuro recibe la misma luz suave arriba que las tarjetas | Coherencia con la referencia; sin textos nuevos ni cambios de datos | Etapa 4 |
| 2026-12-15 | La escultura acepta por ahora solo tono y forma; la opción de usar una imagen (V4) se aplaza hasta que haga falta | Sin uso todavía; añadirla después no cambia nada de lo hecho | Revisión, hallazgo 5 |
| 2026-12-15 | Las secciones por llegar (Keep, Calendar, Plan, Núcleo y herramientas) conservan su icono y su panel de la 2C: son herramientas, no espacios, y se rediseñan cuando se construyan (fases 3 a 8) | Evita rehacer pantallas provisionales | Revisión, hallazgo 8 |
| 2026-12-15 | "Próximo compromiso" y "Tu día" no llevan todavía a Calendar ni a Plan: esas secciones aún no tienen contenido. Se enlazarán cuando lo tengan | Un toque que lleva a una pantalla vacía confunde | Revisión, hallazgo 9 |

## Revisión independiente

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |
| 1 | Grave: el texto de la tarjeta oliva de "Tu día" quedaba por debajo de 4,5:1 (3,1 a 4,0) en la parte iluminada | Corregido: oliva de tarjeta más hondo (`#48532A`), texto secundario al 90 % y prueba nueva que mide cada tarjeta en su relleno y en su parte iluminada | este commit |
| 2 | KIRA_CONTEXT con la paleta amarilla y el estado del PR 14 | Corregido: paleta y contraste de la 2D, ADR-024 y ADR-025 en la tabla, estado de 2C y 2D | este commit |
| 3 | README con 19 capturas y sin 2C ni 2D | Corregido: 20 capturas y estado de la Fase 2 | este commit |
| 4 | Texto `home_kicker` sin uso | Corregido: retirado (163 textos) | este commit |
| 5 | V4 prevé una imagen en la escultura | Aplazado y anotado en las decisiones | este commit |
| 6 | Faltaba un ADR para las etapas 2 a 4 | Corregido: ADR-025 | este commit |
| 7 | La escultura de Inicio podía tapar el saludo en pantallas estrechas | Corregido: 112 dp en vez de 150 | este commit |
| 8 | Secciones por llegar con el estilo de la 2C | Anotado como decisión: se rediseñan cuando se construyan | este commit |
| 9 | Las tarjetas de agenda y día no llevan a ninguna parte | Anotado como decisión: se enlazan cuando Calendar y Plan tengan contenido | este commit |

| 2D-2 · 1 | Grave: el arrastre en cualquier dirección bloqueaba el desplazamiento de Inicio con el dedo sobre las esferas | Corregido: solo el arrastre horizontal gira; prueba nueva que desliza en vertical sobre las esferas | este commit |
| 2D-2 · 2 | El nombre de la esfera del frente no abría la opción (V6 lo pide) | Corregido: nombre y descripción son un botón "Abrir" | este commit |
| 2D-2 · 3 | Accesibilidad: laterales sin etiqueta, sin posición, cambios sin anunciar | Corregido: "Traer al frente", "n de 8" y anuncio del nombre (2 textos nuevos, 165) | este commit |
| 2D-2 · 4 | El giro se escribía durante la composición | Corregido: `LaunchedEffect` | este commit |
| 2D-2 · 5 | Clave de densidad en el gesto | Corregido | este commit |
| 2D-2 · 6 | Índice guardado fuera de rango | Corregido: `coerceIn` | este commit |
| 2D-2 · 7 | Sin prueba de abrir una herramienta | Corregido: prueba con Progress | este commit |
| 2D-2 · 8 | Faltaba el ADR de V6 y KIRA_CONTEXT | Corregido: ADR-027 | este commit |

## Incidencias y paradas

| Fecha | Qué pasó | Evidencia | Decisión del autor |
| --- | --- | --- | --- |
| 2026-12-14 | El Inicio nuevo ya no tiene el texto "SOMETHING NEW?" que usaban como marca dos pruebas y `walk_app.py`; además "Academic" aparece ahora en Inicio y en el menú. Corregido: la marca es "PRÓXIMO COMPROMISO" y el recorrido abre Academic desde su tarjeta de Inicio, con el menú cerrado | Runs de `71c3183` y `444c703` (Release check y Android CI) | — |
| 2026-12-15 | En el simulador de iPhone falló `spaceAndAgendaCardsAreSingleButtons`: la tarjeta de espacio a todo el ancho era más alta que la ventana de prueba y la de agenda quedaba fuera, sin recibir el toque. En Android pasaba. Se corrige la prueba (tarjeta de 160 dp, como en la cuadrícula); la app no cambia | Run 49430262983 | No necesaria: es la prueba, no la app |

## Cierre

- Fusión 2D-1: pendiente
- Fusión 2D-2: pendiente
- `main-guards` y `signing-fingerprint` en `main`: pendiente
- Limitaciones que quedan: pendiente
