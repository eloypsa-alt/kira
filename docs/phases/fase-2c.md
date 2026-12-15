# Carta de fase · 2C: mejoras de diseño

> Carta redactada a partir del plan aprobado. Sigue el protocolo de desarrollo autónomo supervisado
> ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md), ADR-018). Esta carta autoriza la etapa cuando el autor la
> aprueba. No autoriza ninguno de los cambios sensibles de la sección "Autorizaciones específicas pendientes".

## Estado

| Campo | Valor |
| --- | --- |
| Plan técnico de origen | "KIRA: plan de mejoras de diseño (2C)": D1 a D6 aprobadas tal como están el 13 de diciembre de 2026, 20:05 UTC (tarjeta de decisión) |
| Carta aprobada por el autor | 13 de diciembre de 2026, 20:38 UTC (tarjeta de decisión en el hilo del proyecto) |
| Rama | `fase-2/2c-1-inicio-movimiento` (PR 2C-1); después `fase-2/2c-2-perfil-ajustes` (PR 2C-2), desde `main` una vez fusionado el 2C-1 |
| PR | 2C-1: [#16](https://github.com/eloypsa-alt/kira/pull/16) · 2C-2: trasladado a la carta 2D (etapa 5) |
| Estado | Cerrada: 2C-1 fusionada; la etapa 4 pasa a la carta [`fase-2d.md`](fase-2d.md) |

## Origen

El 13 de diciembre el autor instaló el `KIRA-apk` en su teléfono Android. La prueba de actualización firmada salió
bien (carta 2B, Cierre), pero la app se siente vacía y cuesta orientarse. Esta etapa responde a su opinión
antes de cerrar la Fase 2.

## Decisiones del autor, que forman parte de la carta

1. **D1:** la 2C se hace ahora, antes de cerrar la Fase 2.
2. **D2:** Inicio sin los números de sección 01–05 (parecían días del calendario), sin las secciones Espacios y
   Herramientas (ya están en el menú lateral) y con el lema "Keep. Guarda. Anote." solo en el menú lateral. Arriba,
   una foto de perfil pequeña que abre el Perfil (llega con el 2C-2).
3. **D3:** movimiento leve en toda la app (subrayado del saludo, espiral, líneas de sección, iconos de los títulos,
   selecciones, interruptores y entrada de las listas) y una transición nueva entre pantallas, con un
   deslizamiento corto en la dirección de la navegación. Todo se detiene con "Siempre desactivadas" o cuando el
   sistema pide reducir el movimiento.
4. **D4:** Perfil con foto, nombre y biografía editable, guardado solo en el teléfono.
5. **D5:** las imágenes decorativas tipo Pinterest quedan fuera; se diseñan junto a la Fase 4 (archivos) porque
   necesitan un esquema v2.
6. **D6:** Ajustes con cuatro secciones (Perfil, Apariencia, Datos y Acerca de KIRA). Las demás opciones llegan con
   cada fase (Notas, Calendario, Tareas, Notificaciones, Concentración, Copias de seguridad).

## Alcance

**Incluye:**

- 2C-1 (etapas 1 a 3): Inicio reorganizado (D2, salvo la foto), movimiento y transiciones (D3), y secciones vacías
  (Keep, Calendar, Plan, Núcleo, Inbox, Alert, Focus, Progress) con una explicación de para qué sirven, en qué fase
  llegan y un boceto animado propio.
- 2C-2 (etapa 4): Perfil (D4) y Ajustes con sus cuatro secciones (D6); la foto pequeña en Inicio.
- `walk_app.py` espera más al primer arranque (incidencia repetida 4 veces en la carta 2B).
- ADR nuevos, `README.md` y `docs/KIRA_CONTEXT.md` al día.

**Queda fuera (no se toca en esta etapa):**

- Imágenes decorativas tipo Pinterest (D5).
- Funciones de las Fases 3 a 9: las secciones vacías solo explican; no se inventa su contenido.
- El esquema de datos v1, las migraciones, la firma, `android.yml` y los secretos.
- Cambiar o mover los archivos de almacenamiento existentes (`kira.db`, `kira_preferences`).

**Archivos y módulos permitidos:**

- `core/designsystem/`, `shared/`, `app/` (pruebas y capturas de Android), `iosApp/` si hace falta.
- `core/domain/` y `core/data/` solo en el 2C-2, para el perfil: claves nuevas dentro de `kira_preferences` y la
  foto (ver autorización 2). Sin tocar Room.
- `.github/scripts/walk_app.py` y `.github/scripts/apk_strings.json`.
- `docs/` (ADR nuevos al final de `DECISIONS.md`, esta carta, `KIRA_CONTEXT.md`) y `README.md`.

**Dependencias nuevas o actualizadas (con versión exacta):**

| Dependencia | Versión | Motivo |
| --- | --- | --- |
| Ninguna prevista | — | El selector de fotos de Android viene en `androidx.activity:activity-compose` 1.13.0 (ya incluida); en iPhone se usa `PHPickerViewController` del sistema. Si una etapa necesitara otra, se anota aquí con su motivo antes de añadirla |

## Etapas y criterios de aceptación

| # | Etapa | Criterio de aceptación | Commit | Recuento de la CI (Linux / iOS) | Run |
| --- | --- | --- | --- | --- | --- |
| 1 | Inicio (2C-1) | Sin números de sección, sin Espacios ni Herramientas, lema solo en el menú lateral; las pruebas de Inicio y de navegación pasan; capturas regrabadas y revisadas por el autor | `ed6cdd4` | Fila 3 | — |
| 2 | Movimiento y transiciones (2C-1) | Trazos, selecciones, interruptores y listas con movimiento leve; transición con dirección; con las animaciones desactivadas todo queda quieto (prueba común); capturas con el movimiento detenido; el autor lo prueba en su teléfono con el `KIRA-apk` del PR (en lugar de un vídeo) | `80a8eaa`, `a4e0988` | Fila 3 | — |
| 3 | Secciones vacías (2C-1) | Cada sección por llegar explica para qué sirve y en qué fase llega, con su boceto; sin datos ficticios; capturas revisadas | `902af99` a `d444cc2` | domain 9, data 13, designsystem 8, shared 28, app 20 / iOS: pendiente | [49166855898](https://github.com/eloypsa-alt/kira/actions/runs/49166855898) |
| 4 | Perfil y Ajustes (2C-2) | Foto elegida con el selector del sistema, nombre y biografía (hasta 300 caracteres) que se guardan y sobreviven al cerrar y abrir (prueba con almacenamiento en archivo); quitar la foto la borra; Ajustes con 4 secciones; prueba en el teléfono del autor | | | |

Los recuentos se copian de la CI, nunca de una ejecución local. Las pruebas del simulador de iOS se lanzan a mano
(ADR-020) antes de marcar cada PR como listo. Cada PR pasa la revisión independiente y necesita la autorización de
fusión del autor por separado.

## Autorizaciones específicas pendientes

Cambios que la aprobación de esta carta **no** autoriza ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md) §4.3).
Claude los pide al llegar a la etapa, con una tarjeta de decisión. El autor la concede y pone la etiqueta
`sensible-autorizado` en el PR.

| Cambio exacto | Categoría (firma, secretos, esquema, migración, rutas, protecciones, ADR anterior) | Etapa | Concedida (fecha) |
| --- | --- | --- | --- |
| 1. `.github/workflows/multiplatform.yml`: ajustar los recuentos esperados de `KIRA_EXPECTED_IOS_TESTS` con las pruebas nuevas o retiradas de cada PR | Protecciones | 1 a 4 | 2C-1: 14 de diciembre de 2026, 18:00 UTC (tarjeta de decisión): `core/designsystem` de 6 a 8 y `shared` de 26 a 27. El 2C-2 lo pedirá de nuevo si cambia |
| 2. Un archivo de almacenamiento nuevo para la foto de perfil (`profile_photo.jpg`, en la misma carpeta privada que `kira.db`), declarado en `KiraDataLayer.android.kt` y `KiraDataLayer.ios.kt`. No cambia ni mueve los archivos existentes | Rutas | 4 | |

Si una etapa necesitara cambiar el esquema de datos, me detengo y lo consulto antes: versión nueva exportada,
migración y prueba de que los datos sobreviven (ADR-013).

## Decisiones tomadas durante la fase

| Fecha | Decisión | Motivo | Alternativa descartada |
| --- | --- | --- | --- |
| 2026-12-13 | El temblor de los dibujos antiguos (espiral, subrayado, glifos, líneas, adornos) se hace con un desplazamiento de la capa de dibujo (`kiraBoil`), no redibujando cada trazo | Mismo efecto visual que los bocetos de los diálogos, sin recomponer ni mover el diseño, y aplicable a cualquier dibujo | Redibujar cada adorno con tres variantes, como los bocetos |
| 2026-12-13 | Entre pestañas, fundido; hacia pantallas interiores, deslizamiento corto con dirección | Las pestañas son hermanas y no tienen "hacia dónde"; las pantallas interiores sí | Deslizar también entre pestañas |
| 2026-12-13 | Las secciones por llegar muestran "Mientras tanto" con los cuatro espacios que ya funcionan | Es el hilo entre secciones que pidió el autor, sin inventar funciones de las Fases 3 a 9 | Una lista de funciones futuras por sección |
| 2026-12-14 | Los iconos pequeños de los títulos de sección (reloj, calendario…) y la chispa quedan quietos; tiemblan la línea, la espiral, los subrayados, los adornos grandes y el icono grande de cada sección | Petición del autor tras probarlo en su teléfono | Temblor en todos los dibujos |
| 2026-12-13 | La etapa 2 se revisa instalando el `KIRA-apk` del PR en el teléfono del autor, en lugar de un vídeo del emulador | El movimiento se aprecia mejor en la mano, y el emulador de la CI corre con las animaciones del sistema desactivadas | Grabar un vídeo con el emulador |

## Revisión independiente

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |
| 1 | Cada `kiraBoil` tiene su propio bucle con `delay` y sigue despertando con la app en segundo plano; duplica `rememberBoilFrame` (media) | Corregido en parte | `rememberBoilFrame` usa el mismo reloj (`fa94f8a`). Se probó el reloj de fotogramas, pero deja la app siempre "ocupada" y rompe las pruebas de Espresso (`c0b5f96`, ADR-022); se mantiene el temporizador, que se cancela cuando el dibujo sale |
| 2 | `composed {}` está desaconsejado (baja) | Rechazado | Funciona y no recompone (el estado se lee en la capa). Pasar a `Modifier.Node` queda como deuda técnica |
| 3 | El rebote salta al activar las animaciones con una opción ya elegida (baja) | Corregido | `fa94f8a` |
| 4 | `betweenTabs` solo mira el destino inicial y el final (baja) | Rechazado | Las pantallas interiores no muestran la barra de pestañas, así que no se puede cambiar de pestaña desde ellas |
| 5 | Al volver de un detalle, las filas repiten la entrada escalonada (sugerencia) | Rechazado | Es breve y coincide con el deslizamiento de vuelta; se revisa con la opinión del autor en su teléfono |
| 6 | Fila de Inicio en una sola línea (sugerencia) | Corregido | `fa94f8a` |
| 7 | `MotionUiTest` prueba el reloj, no el modificador (baja) | Rechazado | Con las animaciones apagadas `kiraBoil` no añade capa (código directo); la prueba cubre el reloj que lo mueve |
| 8 | `inicioBottom` espera solo 5 s a la base de datos (baja) | Corregido | 15 s (`fa94f8a`) |
| 9 | Pruebas de navegación nuevas | Sin problema | — |
| 10 | Recuentos de iOS sin actualizar (sugerencia) | Escalado | Autorización 1, pedida al autor |
| 11 | `walk_app.py` podía ocultar un ANR de KIRA al pulsar "Esperar" (grave) | Corregido | Solo pulsa si el diálogo es de otra app; si es de KIRA, falla; y al final busca ANR de KIRA en logcat (`fa94f8a`) |
| 12 | El diagnóstico imprimía un recuento sin sentido (baja) | Corregido | Muestra la actividad en primer plano (`fa94f8a`) |
| 13 | README decía 162 textos (baja) | Corregido | `fa94f8a` |
| 14 | KIRA_CONTEXT decía 76 textos en tres sitios (baja) | Corregido | Dos actualizados; el de D5 es una decisión histórica y se deja (`fa94f8a`) |
| 15 | Textos y parámetros sobrantes | Sin problema | — |
| 16 | D3 nombra "interruptores", pero ningún interruptor cambia (sugerencia) | Aclarado | Ajustes no tiene interruptores: la elección de animaciones es un selector de opciones, que ya rebota. Si el 2C-2 añade interruptores, tendrán el mismo rebote |

## Incidencias y paradas

| Fecha | Qué pasó | Evidencia | Decisión del autor |
| --- | --- | --- | --- |
| 2026-12-13 | `MotionUiTest` falló: los límites de un nodo no incluyen la capa de dibujo. Corregido al primer intento: la prueba registra el fotograma del temblor | Runs de `902af99` (fallo) y `a4e0988` (verde, designsystem 8 de 8) | No hizo falta |
| 2026-12-13 | La captura `inicioBottom` cambiaba entre ejecuciones: Inicio es más corto y cuatro deslizamientos paraban a mitad de la inercia. Corregido al tercer intento (el límite del protocolo): desplazar hasta la frase final dentro de Inicio (la misma frase está en el menú lateral) y, antes, esperar a que aparezca el estado vacío de Actividad reciente, que llega cuando responde la base de datos y alarga la página | Runs de `d096051`, `a2d2230` y `8463130` (fallo) y `455aed7` (verde) | No hizo falta |
| 2026-12-13 | `release-check.yml` volvió a fallar de forma intermitente en `80a8eaa` y `d096051`: el primer texto de Inicio no apareció ni en 150 s. `walk_app.py` ahora pulsa "Esperar" si un diálogo del sistema tapa la app, y antes de fallar imprime los textos en pantalla y guarda `fallo.png`, para encontrar la causa la próxima vez. **Causa encontrada** con ese diagnóstico en `872cb1c` y `979faf5`: el lanzador del propio emulador se cuelga ("Pixel Launcher isn't responding") y su diálogo tapa KIRA en cualquier momento. Ahora el recorrido lo cierra con "Esperar" también antes de cada toque y desplazamiento; un ANR de KIRA sigue haciendo fallar el recorrido | Runs [49161392587](https://github.com/eloypsa-alt/kira/actions/runs/49161392587), 49163773994, 49169108612 y 49171397708 | No hizo falta |
| 2026-12-14 | Las pruebas del simulador de iOS de `436e044` no llegaron a empezar: GitHub canceló cuatro veces el trabajo de macOS a los 15 minutos por falta de máquinas ("The job was not acquired by Runner of type hosted even after multiple attempts"; "Due to capacity constraints, jobs targeting macOS arm64 runners may experience longer queue times"). La compilación de iOS en Linux pasó | Runs 49360496878, 49367098335, 49382368210 y 49397263267 | El autor autorizó fusionar el PR 16 sin esa prueba (tarjeta de decisión, 14 de diciembre de 2026, 21:50 UTC). Excepción puntual: la prueba de iOS se ejecutará en el PR de 2C-2 antes de su fusión |

## Cierre

- Fusión 2C-1: 14 de diciembre de 2026, squash and merge, `0567c6e` en `main` (PR 16), con autorización del autor por tarjeta
- Fusión 2C-2: no se hace aquí. El 14 de diciembre el autor aprobó una nueva dirección visual (carta 2D, V1 a V5); Perfil y Ajustes pasan a la etapa 5 de esa carta, con la autorización 2 trasladada
- `main-guards` y `signing-fingerprint` en `main`: en verde en `0567c6e`; huella `d4ef3a95c9c8860e49a3a0356245564b45620cd3b063607c0219bcb745f77fcd`, sin cambios
- Limitaciones que quedan: la 2C-1 se fusionó sin la prueba del simulador de iOS (incidencia del 14 de diciembre); se ejecuta en el PR 2D-1 antes de su fusión. V3 de la carta 2D devuelve los espacios a Inicio, como tarjetas
