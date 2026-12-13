# Carta de fase · 2B: primeras pantallas con datos

> Carta redactada a partir del plan técnico aprobado. Sigue el protocolo de desarrollo autónomo supervisado
> ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md), ADR-018). Esta carta autoriza la fase cuando el autor la
> aprueba. No autoriza ninguno de los cambios sensibles de la sección "Autorizaciones específicas pendientes".

## Estado

| Campo | Valor |
| --- | --- |
| Plan técnico de origen | "KIRA: plan técnico del 2B (primeras pantallas con datos)": E1 a E5 aprobadas tal como están el 13 de diciembre de 2026, 15:48 UTC (tarjeta de decisión), y las dos preguntas abiertas respondidas por el autor en el documento. Parte de los pasos 5 a 7 del plan de la Fase 2 ya aprobado |
| Carta aprobada por el autor | 13 de diciembre de 2026, 15:50 UTC (tarjeta de decisión en el hilo del proyecto) |
| Rama | `fase-2/2b-1-componentes-ajustes` (PR 2B-1); después `fase-2/2b-2-pantallas` (PR 2B-2), desde `main` una vez fusionado el 2B-1 |
| PR | 2B-1: [#12](https://github.com/eloypsa-alt/kira/pull/12) (fusionado) · 2B-2: [#14](https://github.com/eloypsa-alt/kira/pull/14) |
| Estado | En curso (2B-2) |

## Decisiones del autor, que forman parte de la carta

1. **E1:** los formularios se abren como pantalla completa con botón Volver, iguales en Android y en iPhone.
2. **E2:** cuatro componentes nuevos con el estilo KIRA en `:core:designsystem` (campo de texto, diálogo de
   confirmación, selector de opciones y selector de color con los 6 colores). Para las fechas, el `DatePicker`
   de Material 3 con los colores de KIRA.
3. **E3:** ajuste de animaciones con tres opciones (Seguir el sistema, Siempre activas, Siempre desactivadas),
   "Seguir el sistema" por defecto. Si el sistema pide reducir el movimiento y el autor elige "Siempre activas",
   gana su elección dentro de KIRA.
4. **E4:** un workflow nuevo y manual, `.github/workflows/screenshots.yml`, que solo graba capturas cuando se lanza
   a mano y las publica como artefacto. No usa secretos ni firma, y no toca `android.yml` ni `release-check.yml`
   (condición D7 de la 2A-ter). El autor revisa las imágenes antes de que se suban a `app/screenshots/`.
5. **E5:** dos PR. **2B-1:** componentes, menú lateral y Ajustes (etapas 1 a 3). **2B-2:** Academic, Projects,
   Personal, Ideas e Inicio (etapas 4 a 6). Cada PR necesita la autorización de fusión del autor por separado.
6. **Pregunta 1:** una asignatura se puede mover de un semestre a otro desde su formulario de edición. El dominio
   ya lo permite (`SaveSubjectUseCase` valida el semestre de destino y que no haya otra asignatura con el mismo
   nombre allí); no cambia el esquema.
7. **Pregunta 2:** cada espacio (Projects, Personal, Ideas) muestra solo sus propios proyectos, como hoy están
   guardados.

## Alcance

**Incluye:**

- Componentes nuevos del sistema de diseño (E2), en el catálogo de diseño y con pruebas comunes.
- Menú lateral sin la estrella pequeña junto a "KIRA" y sin los separadores amarillos de "A · Espacios" y
  "B · Herramientas" (petición del autor del 11 de diciembre).
- Pantalla de Ajustes desde el menú lateral, con la preferencia de animaciones guardada en DataStore
  (`animationMode`, ya existente) y aplicada por `KiraMotion` en toda la app.
- Academic: crear, editar, mover, archivar, restaurar y eliminar semestres y asignaturas.
- Projects, Personal e Ideas: crear, editar, cambiar de estado, filtrar por estado, archivar y eliminar
  proyectos, cada espacio con los suyos.
- Inicio: actividad reciente real con enlace a cada elemento.
- Reglas del plan aprobado: archivar es la acción por defecto; eliminar pide confirmación y dice cuántos
  elementos afecta; un semestre con asignaturas no se puede eliminar; cada formulario valida, muestra que está
  guardando y cada lista tiene un estado vacío diseñado; sin datos ficticios.
- ADR nuevos, `README.md` y `docs/KIRA_CONTEXT.md` al día.

**Queda fuera (no se toca en esta fase):**

- Notas y etiquetas (Fase 3), archivos (Fase 4), eventos (Fase 5), tareas e Inbox (Fase 6). Calendar, Plan, Keep
  y Núcleo siguen como portadas.
- Iconos animados con estilo de dibujo 2D y la burbuja para apagar alarmas (fase de diseño posterior o Fase 7).
- Barra de pestañas nativa de iPhone, firma y distribución de iOS.
- Exportar e importar respaldos (Fase 9).
- El esquema de datos v1, las migraciones, la firma, `android.yml`, los secretos y las rutas y nombres de
  almacenamiento.

**Archivos y módulos permitidos:**

- `core/designsystem/`, `shared/`, `app/` (pruebas y capturas de Android), `iosApp/` si hace falta.
- `core/domain/` solo para casos de uso o validaciones que pidan las pantallas, sin cambiar el modelo guardado.
- `.github/workflows/screenshots.yml` (nuevo, E4) y `.github/scripts/` salvo los archivos protegidos.
- `docs/` (ADR nuevos al final de `DECISIONS.md`, esta carta, `KIRA_CONTEXT.md`) y `README.md`.

**Dependencias nuevas o actualizadas (con versión exacta):**

| Dependencia | Versión | Motivo |
| --- | --- | --- |
| Ninguna prevista | — | El `DatePicker` ya viene en `org.jetbrains.compose.material3` 1.13.0. Si una etapa necesitara otra, se anota aquí con su motivo antes de añadirla |

## Etapas y criterios de aceptación

| # | Etapa | Criterio de aceptación | Commit | Recuento de la CI (Linux / iOS) | Run |
| --- | --- | --- | --- | --- | --- |
| 1 | Componentes (2B-1) | Los 4 componentes y el calendario con estilo KIRA en `:core:designsystem`, con pruebas comunes que pasan en Linux y en el simulador; añadidos al catálogo | `071c7f7`, `7fdd925` | domain 9, data 13, designsystem 6, shared 14, app 11 / iOS: designsystem 6 (en la ejecución de la fila 3) | [49130581280](https://github.com/eloypsa-alt/kira/actions/runs/49130581280) |
| 2 | Menú lateral (2B-1) | Sin estrella ni separadores amarillos; capturas del menú y del catálogo regrabadas con `screenshots.yml` y revisadas por el autor; las demás capturas, idénticas | `7e80fb0`, `4ac4211` | Al final del 2B-1 (fila 3) | — |
| 3 | Ajustes (2B-1) | Pantalla desde el menú; la preferencia se guarda, sobrevive al cerrar y abrir (prueba con base en archivo) y `KiraMotion` la aplica en toda la app. La persistencia al cerrar y abrir la cubre la prueba existente `core/data/src/androidHostTest/.../PreferencesPersistenceTest.kt` (base en archivo); `SettingsTest` usa la capa de datos de prueba | `55613a5` a `0a751a6` (bocetos de los diálogos: `29da25c` a `d4b1f52`) | domain 9, data 13, designsystem 6, shared 18, app 15 / iOS: domain 9, data 7, designsystem 6, shared 17 (39), [49139912746](https://github.com/eloypsa-alt/kira/actions/runs/49139912746) sobre `d4b1f52` y la ejecución manual final sobre la cabeza del PR | [49140784404](https://github.com/eloypsa-alt/kira/actions/runs/49140784404) |
| 4 | Academic (2B-2) | Lista de semestres, detalle con asignaturas, formularios, mover asignatura, archivar, restaurar y eliminar con confirmación y recuento | `04766cb`, `02f56bb` | Fila 6 | — |
| 5 | Projects, Personal e Ideas (2B-2) | Lista por espacio con filtro por estado, formulario, cambio de estado, archivar y eliminar | `02f56bb` | Fila 6 | — |
| 6 | Inicio y documentación (2B-2) | Actividad reciente real con enlaces; ADR nuevos, README y KIRA_CONTEXT | `4e9d385` a `f9f5cb3` | domain 9, data 13, designsystem 6, shared 27, app 20 / iOS: domain 9, data 7, designsystem 6, shared 26 (48), [49150060363](https://github.com/eloypsa-alt/kira/actions/runs/49150060363) sobre `f9f5cb3` | [49150049856](https://github.com/eloypsa-alt/kira/actions/runs/49150049856) |

Los recuentos se copian de la CI, nunca de una ejecución local. Las pruebas del simulador de iOS se lanzan a mano
(ADR-020) antes de marcar cada PR como listo.

La fase termina cuando cumple los 8 criterios de la sección 19 del documento maestro, tal como los verifica el
plan de la Fase 2:

| Criterio | Cómo se verifica |
| --- | --- |
| Permite introducir información | Prueba de interfaz que crea un semestre, una asignatura y un proyecto, en Linux y en el simulador |
| Permite editarla | Pruebas de interfaz y de ViewModel que editan y comprueban el cambio, incluido mover una asignatura |
| Guarda correctamente | Pruebas de repositorio contra Room (ya existen) y de la pantalla contra la base real en memoria |
| Mantiene los datos al cerrar la app | Prueba con base en archivo que se cierra y se reabre, y prueba manual con el `KIRA-apk` firmado instalado encima de la versión anterior |
| Permite recuperar la información | Archivar y restaurar; listas y detalle |
| Gestiona errores y estados vacíos | Validaciones en los formularios; estado vacío en cada lista |
| Funciona con la navegación | Pruebas sobre el grafo real, incluida la barra controlada desde `KiraShellState` |
| Respeta la identidad visual | Solo componentes del sistema de diseño; capturas nuevas revisadas por el autor |

## Autorizaciones específicas pendientes

Cambios que la aprobación de esta carta **no** autoriza ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md) §4.3).
Claude los pide al llegar a la etapa, con una tarjeta de decisión. El autor la concede y pone la etiqueta
`sensible-autorizado` en el PR.

| Cambio exacto | Categoría (firma, secretos, esquema, migración, rutas, protecciones, ADR anterior) | Etapa | Concedida (fecha) |
| --- | --- | --- | --- |
| 1. `.github/workflows/multiplatform.yml`: subir los recuentos esperados de `KIRA_EXPECTED_IOS_TESTS` para `core/designsystem` y `shared` con las pruebas nuevas del 2B-1 | Protecciones | 1 a 3 | 13 de diciembre de 2026, 15:55 UTC (tarjeta de decisión) |
| 2. `.github/workflows/multiplatform.yml`: subir los recuentos esperados para `shared` (y `core/domain` si cambia) con las pruebas nuevas del 2B-2 | Protecciones | 4 a 6 | 13 de diciembre de 2026, 18:55 UTC (tarjeta de decisión): `shared` de 17 a 26 |

Si una etapa necesitara cambiar el esquema de datos, me detengo y lo consulto antes: versión nueva exportada,
migración y prueba de que los datos sobreviven (ADR-013).

## Decisiones tomadas durante la fase

| Fecha | Decisión | Motivo | Alternativa descartada |
| --- | --- | --- | --- |
| 2026-12-13 | El calendario usa Manrope (tipografía de Material 3 con la fuente de KIRA) | Con la tipografía por defecto salía en Roboto, distinto del resto de KIRA | Dejar Roboto |
| 2026-12-13 | Sin captura de referencia del calendario; se prueba con una prueba de interfaz común | Material 3 marca el día de hoy con el reloj real, así que la imagen cambiaría cada día y la comparación píxel a píxel fallaría | Captura que falla cada día |
| 2026-12-13 | El diálogo de eliminar tiene un tono "Peligro" con dos bocetos de dibujo animado fuera del cuadro (una exclamación y un triángulo de aviso) que "hierven" como en los dibujos 2D; quietos si las animaciones están desactivadas | Petición del autor del 13 de diciembre, sobre las capturas del 2B-1 | Iconos fijos |
| 2026-12-13 | Capturas de referencia regrabadas con `screenshots.yml`: cambian `drawerOpen` (menú) y `designCatalog` (glifo nuevo de Ajustes); nuevas `formCatalog` y `confirmDialog`; las otras 9 salen idénticas | Etapas 1 a 3 | — |
| 2026-12-13 | Cada diálogo de KIRA lleva su propio par de bocetos animados fuera del cuadro: confirmar normal, signo de pregunta celeste y espiral lila; eliminar, exclamación y aviso; calendario, hoja de calendario con un día en un círculo (salvia) y lápiz (coral). El calendario pasa a un panel propio de KIRA, con el `DatePicker` de Material dentro, para poder dibujar fuera del cuadro. Los diálogos del 2B-2 reutilizan estos tonos (ver la fila del 2B-2) | Petición del autor del 13 de diciembre: "para todos los cuadros algo parecido… tienen que ser su diferencia entre todos" | `DatePickerDialog` de Material sin bocetos |
| 2026-12-13 | Rutas nuevas con ids de texto (un id vacío crea); filtros en el ViewModel; un semestre con asignaturas no se elimina y el diálogo ofrece archivarlo; Inicio busca el semestre o el espacio de cada elemento con dos casos de uso de lectura (ADR-021) | Funciona igual en iOS sin `NavType` propios y no cambia el modelo guardado | Ids tipados en las rutas; ampliar `RecentItem` |
| 2026-12-13 | Eliminar una asignatura o un proyecto no da un número de elementos afectados: hoy no tienen nada que dependa de ellos (las únicas claves foráneas son semestre → asignatura y espacio → proyecto). El semestre sí dice cuántas asignaturas tiene | Regla "eliminar dice cuántos elementos afecta" del plan | Mostrar "0 elementos" |
| 2026-12-13 | Los diálogos del 2B-2 usan los tonos de diálogo existentes, cada uno con sus bocetos: eliminar (Peligro), bloqueo de semestre (normal) y calendario | Mantener un juego de bocetos reconocible por tipo de pregunta | Un par de bocetos nuevo por pantalla |
| 2026-12-13 | Vuelve la captura del calendario, abierto en marzo de 2026: Material solo marca "hoy" en el mes visible, así que en un mes pasado la imagen no cambia de un día a otro. Sustituye a la decisión anterior de no tener captura | Que el autor vea y revise los bocetos del calendario | Sin captura |
| 2026-12-13 | Los bocetos animados del diálogo son una excepción, pedida por el autor, a la exclusión de los "iconos animados con estilo de dibujo 2D": solo entran estos dos bocetos del tono Peligro; el resto de iconos animados sigue fuera de la 2B | Petición del autor del 13 de diciembre | Aplicar el estilo a todos los iconos ahora |

## Revisión independiente

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |
| 1 | Al arrancar, hasta que DataStore responde, `rememberKiraMotion` usa "Seguir el sistema": si el usuario eligió "Siempre desactivadas" y el sistema anima, los primeros fotogramas pueden animarse (menor) | Rechazado | Dura unos milisegundos y solo afecta a la entrada de la primera pantalla. Elegir "sin animación" hasta tener respuesta quitaría la animación de entrada a todos los demás usuarios |
| 2 | Ajustes muestra "Animaciones" como título y otra vez como etiqueta "ANIMACIONES" del selector (menor) | Corregido | La etiqueta del selector es opcional y Ajustes no la pone (`8225deb`) |
| 3 | `contentDescription = label` en el campo de texto podría hacer que TalkBack lea la etiqueta en vez del texto escrito (sugerencia) | Escalado al 2B-2 | Se comprueba con TalkBack y VoiceOver cuando los formularios lleguen a pantallas reales (etapa 4); hoy ninguna pantalla usa el campo |
| 4 | Con el tono Peligro el botón de confirmar sigue en amarillo, y tocar el margen de 60 dp no cierra el diálogo (sugerencia) | Rechazado | El autor revisó y aprobó el diálogo así; el amarillo es el color de acción de KIRA y los bocetos ya marcan el peligro. El margen es pequeño; fuera de él el diálogo se cierra |
| 5 | Los bocetos se recomponen unas 6 veces por segundo con las animaciones activas (sugerencia) | Rechazado | Son dos dibujos pequeños en un diálogo que dura segundos; el coste es despreciable y el código queda más simple |
| 6 | `modifier = Modifier` sobrante en `KiraDatePickerDialog` (menor) | Corregido | `8225deb` |
| 7 | `SettingsTest` no prueba la persistencia al cerrar y abrir (menor) | Corregido | La carta cita la prueba existente `PreferencesPersistenceTest` en el criterio de la etapa 3 |
| 8 | La comprobación de "Siempre activas" depende de haber elegido antes "Siempre desactivadas" (sugerencia) | Rechazado | Es intencionado: la prueba demuestra el cambio en los dos sentidos dentro de la misma sesión |
| 9 | `KIRA_CONTEXT.md` desactualizado (control de animaciones, menú lateral, PR 10) (media) | Corregido | `8225deb` |
| 10 | Columnas de commit, recuentos y run vacías (menor) | Corregido | Esta tabla de etapas, con los recuentos reales de la CI |
| 11 | Los bocetos animados contradicen la exclusión de iconos animados (menor) | Corregido | Anotada como excepción en "Decisiones tomadas durante la fase" |

**2B-2 (PR 14, revisión sobre `4b509a8`):**

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |
| 1 | Dos toques rápidos en la actividad reciente podían dejar una navegación pendiente que se repetía al volver a Inicio (media) | Corregido | Un toque a la vez hasta que navega (`f9f5cb3`) |
| 2 | Tocar una asignatura o un proyecto reciente que ya no existe no hace nada (menor) | Rechazado | La lista sale de la base de datos: un elemento borrado desaparece de ella al instante, así que en la práctica no se puede tocar |
| 3 | Archivar y eliminar sin protección contra el doble toque (menor) | Corregido | Un cambio a la vez en el detalle del semestre y en los formularios (`f9f5cb3`) |
| 4 | Un doble toque en una fila apilaba dos veces la misma pantalla (menor) | Corregido | `navigateSingleTop` en las rutas nuevas (`f9f5cb3`) |
| 5 | Guardar estaba activo antes de cargar el elemento editado (menor) | Corregido | `KiraFormScreen` desactiva Guardar hasta cargar (`f9f5cb3`) |
| 6 | Un semestre archivado con asignaturas ofrecía "Archivar en su lugar" (menor) | Corregido | El diálogo solo explica; `KiraConfirmDialog` admite no tener botón de confirmar (`f9f5cb3`) |
| 7 | Al mover una asignatura de un semestre archivado no se podía volver a elegir el original (menor) | Corregido | El semestre de origen siempre se ofrece (`f9f5cb3`) |
| 8 | Eliminar asignatura o proyecto no da un número (sugerencia) | Corregido | Anotado en "Decisiones tomadas durante la fase" |
| 9 | La actividad reciente mostraba el estado vacío antes de cargar; el icono no distingue el espacio del proyecto (sugerencia) | Corregido / Rechazado | El estado vacío solo aparece tras cargar (`f9f5cb3`). Todos los proyectos usan el icono de Projects porque `RecentItem` no lleva el espacio; cambiarlo tocaría la consulta de la base de datos |
| 11 | Recuento de pruebas | Correcto | 27 en Linux |
| 12 | Ninguna prueba editaba un semestre existente (menor) | Corregido | `createsASemesterAndASubject` lo edita y comprueba el nombre guardado (`f9f5cb3`) |
| 13 | Pruebas que buscan por texto (sugerencia) | Rechazado | Buscan lo que ve una persona; los toques ya excluyen diálogos y campos de texto |
| 14 | Carta sin las etapas 4 a 6 ni las decisiones del ADR-021; hallazgo 3 del 2B-1 pendiente (media) | Corregido / Escalado | Carta al día. La lectura con TalkBack y VoiceOver necesita un teléfono real: queda para la prueba manual en un dispositivo, junto con la de actualización firmada |
| 15 | ADR-021 y la carta prometían bocetos nuevos en los diálogos del 2B-2 (menor) | Corregido | Texto corregido: reutilizan los tonos existentes |

## Incidencias y paradas

| Fecha | Qué pasó | Evidencia | Decisión del autor |
| --- | --- | --- | --- |
| 2026-12-13 | `SettingsTest` falló en la CI y se arregló al tercer intento (el límite del protocolo): la prueba esperaba una variable que no deja recomponer; ahora espera al árbol de semántica | Runs de `2b22ba9` y `407610b` (fallo) y `0e4caae` (verde, shared 18 de 18) | No hizo falta: se resolvió dentro del límite |
| 2026-12-13 | Con el panel propio del calendario, la prueba `datePickerDialogReturnsTheSelectedDate` falló en Linux: en la pantalla baja de Robolectric los botones quedan fuera de la vista. Se arregló al primer intento desplazando el panel hasta ellos | Run 49139913058 (fallo) y 49140784404 (verde) | No hizo falta |
| 2026-12-13 | En el 2B-2, dos pruebas de interfaz tocaban antes de que el formulario se cerrara (una encontraba el campo de texto con el mismo nombre). Se arreglaron al segundo intento: guardar espera a que el formulario se cierre y los toques excluyen campos de texto | Runs de `02f56bb` (fallo) y `4e9d385` (verde, shared 27 de 27) | No hizo falta |
| 2026-12-13 | `release-check.yml` falló de forma intermitente en el emulador (no apareció un texto) en `7e80fb0`, `55613a5` y `85cc36d`. Con el mismo código pasó en `1a96206`, y `85cc36d` solo cambia una imagen de referencia, así que no viene del código. Se relanzó el trabajo fallido | [49134178943](https://github.com/eloypsa-alt/kira/actions/runs/49134178943) | No hizo falta. Si se repite, se propone que `walk_app.py` espere más al primer arranque |
| 2026-12-13 | Se repitió en `main` tras fusionar el PR 14 (`8ad1fbd`): el primer texto de Inicio no apareció en 60 s. El mismo código pasó 5 veces en el PR. Se relanzó el trabajo fallido y pasó | [49153356950](https://github.com/eloypsa-alt/kira/actions/runs/49153356950) (intento 1 fallo, intento 2 verde) | No hizo falta. Ya van 4 veces: se propone que `walk_app.py` espere más al primer arranque en la próxima etapa |

## Cierre

- Fusión 2B-1: PR 12, squash `2e7f7ee`, 13 dic, autorizada por el autor (tarjeta de decisión)
- Fusión 2B-2: PR 14, squash `8ad1fbd`, 13 dic, autorizada por el autor (tarjeta de decisión)
- `main-guards` y `signing-fingerprint` en `main` (`8ad1fbd`): en verde. Huella del APK
  `d4ef3a95c9c8860e49a3a0356245564b45620cd3b063607c0219bcb745f77fcd`, igual a la esperada. Android CI: domain 9,
  data 13, designsystem 6, shared 27, app 20
- **Prueba manual de actualización (13 dic, teléfono Android del autor):** se instaló el `KIRA-apk` de `2e7f7ee`
  (2B-1), se eligió "Siempre desactivadas" en Ajustes y se instaló encima, sin desinstalar, el `KIRA-apk` de
  `8ad1fbd` (2B-2). El autor confirmó que la preferencia se conservó. Ambos APK tienen la misma huella (comprobado
  con `apksigner`). Probado en un dispositivo
- Limitaciones que quedan:
  - La lectura con TalkBack y VoiceOver no se ha probado en un dispositivo (hallazgo 3 del 2B-1)
  - Las dos versiones tienen `versionCode` 1: Android acepta instalar encima con el mismo número, pero hará falta
    una política de versionado antes de distribuir (KIRA_CONTEXT §11, punto 6)
  - iOS solo se ha probado en el simulador
- Opinión del autor tras usar la app en su teléfono (13 dic): se siente vacía y cuesta orientarse; pide perfil con
  foto y biografía, más movimiento, otra transición entre pantallas, quitar los números de sección y el lema de
  Inicio, no repetir el menú lateral en Inicio, un Ajustes más completo e imágenes decorativas tipo Pinterest.
  Recogido en el plan de mejoras de diseño (2C), pendiente de su aprobación
