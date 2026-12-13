# Carta de fase · 2A-ter: interfaz compartida (Compose Multiplatform)

> Carta redactada a partir de la propuesta técnica aprobada. Sigue el protocolo de desarrollo autónomo supervisado
> ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md), ADR-018). Esta carta autoriza la fase cuando el autor la
> aprueba. No autoriza ninguno de los cambios sensibles de la sección "Autorizaciones específicas pendientes".

## Estado

| Campo | Valor |
| --- | --- |
| Plan técnico de origen | "KIRA: propuesta técnica de la Fase 2A-ter (interfaz compartida)", aprobada como planificación el 11 de diciembre de 2026 (D1, D3, D4, D5, D6 y D7; D2 con condiciones) |
| Carta aprobada por el autor | 11 de diciembre de 2026, 20:33 UTC (tarjeta de decisión en el hilo del proyecto) |
| Rama | `fase-2/interfaz-compartida` |
| PR | [#10](https://github.com/eloypsa-alt/kira/pull/10) (listo para revisión) |
| Estado | Implementada; pendiente de que el autor autorice la fusión |

## Condiciones del autor, que forman parte de la carta

1. **D2:** se mantiene la barra inferior Compose compartida en las dos plataformas. La arquitectura deja preparada
   una futura barra SwiftUI nativa (Liquid Glass) sin rehacer pantallas: `KiraShellState` común y parámetro
   `showBottomBar`. ADR-016 no se modifica.
2. **D6:** Roborazzi solo para Android. Las capturas de iOS son una comprobación independiente en el simulador.
3. **D7:** `release-check.yml` no modifica ni sustituye `android.yml` ni los workflows de firma, no usa secretos
   y conserva la huella. Solo compila el release y lo prueba en el emulador. No repite las pruebas unitarias ni
   el lint, y solo se ejecuta cuando cambian `app/`, `shared/`, `core/`, `gradle/` o el propio workflow.
4. La migración de `java.time` a `kotlinx-datetime` incluye pruebas de equivalencia con reloj y zona horaria
   controlados.
5. La etapa 1 demuestra la ejecución real de `runComposeUiTest` con Robolectric antes de mover las pantallas.
   Si falla, se aplica la alternativa de la propuesta (sección 7) y se actualizan los recuentos.
6. Los objetivos de pruebas (48 en Linux y 30 en iOS, o 46 y 30 con la alternativa) no cuentan como cumplidos
   hasta que la CI los demuestre.

## Alcance

**Incluye:**

- `:core:designsystem` pasa a Kotlin Multiplatform (Android, `iosArm64` e `iosSimulatorArm64`). Manrope pasa a
  Compose Resources.
- Módulo nuevo `:shared` (KMP) con el contenedor de dependencias, la navegación tipada, el armazón, las pantallas,
  los ViewModels y los 76 textos en Compose Resources. Se conservan los paquetes `app.kira.android.*`.
- `KiraShellState` y `showBottomBar` (D2).
- Preferencia de movimiento del sistema como `expect`/`actual` (Android: `ANIMATOR_DURATION_SCALE`; iOS:
  Reducir movimiento).
- `Greeting` y `HomeViewModel` pasan de `java.time` y `java.util.Locale` a `kotlinx-datetime`.
- `:app` queda como envoltorio Android: `MainActivity`, `KiraApplication`, iconos, tema de ventana, R8 y firma,
  sin cambios funcionales.
- Aplicación iOS mínima en `iosApp/` (SwiftUI, iOS 18.0 mínimo) que aloja `MainViewController()`. Se compila sin
  firmar en la CI.
- Pruebas de captura con Roborazzi en `:app` (10 capturas), prueba de arranque de `MainActivity`, línea base de
  dependencias de Android, `check_apk.py` y el workflow nuevo `release-check.yml`.
- ADR nuevo (ADR-019, interfaz compartida), `README.md` y `docs/KIRA_CONTEXT.md`.

**Queda fuera (no se toca en esta fase):**

- Pantallas y funciones del PR 2B (semestres, asignaturas, proyectos) y de fases posteriores.
- Barra SwiftUI nativa, Liquid Glass y el paso a Xcode 26.
- Firma, aprovisionamiento, TestFlight o App Store para iOS, y pruebas en un iPhone físico.
- La firma de Android: `signingConfigs`, `applicationId`, `versionCode`, `minSdk`, `android.yml`, los secretos y
  `docs/SIGNING.md`.
- El esquema v1, las migraciones y las rutas o nombres de almacenamiento.
- `:core:domain` y `:core:data`, salvo la función añadida `KiraDataLayer.create(directory)` en iOS (autorización
  pendiente 2).
- Cambios de diseño, componentes nuevos, traducciones, modo claro y sincronización en la nube.
- Cambiar el nombre de los paquetes `app.kira.android.*`.
- ADR-016 y cualquier otro ADR anterior.

**Archivos y módulos permitidos:**

- `core/designsystem/**`
- `shared/**` (nuevo)
- `app/**`, salvo las líneas de firma de `app/build.gradle.kts`
- `iosApp/**` (nuevo)
- `settings.gradle.kts` (añadir `:shared`), `build.gradle.kts` raíz (declarar plugins) y
  `gradle/libs.versions.toml`
- `gradle/dependency-baseline/**` (nuevo)
- `gradle.properties`, solo para `roborazzi.test.verify=true` (añadido durante la fase; ver la revisión independiente, hallazgo 1)
- `.github/workflows/release-check.yml` (nuevo), `.github/scripts/check_apk.py` (nuevo) con su referencia de
  claves (`apk_strings.json`) y `.github/scripts/walk_app.py` (nuevo, recorrido en el emulador)
- `.github/workflows/multiplatform.yml` y `core/data/src/iosMain/.../KiraDataLayer.ios.kt`, solo con la
  autorización específica correspondiente
- `docs/DECISIONS.md` (solo añadir), `docs/phases/fase-2a-ter.md`, `docs/KIRA_CONTEXT.md` y `README.md`

**Dependencias nuevas o actualizadas (con versión exacta):**

| Dependencia | Versión | Motivo |
| --- | --- | --- |
| Plugin `org.jetbrains.compose` | 1.13.0 | Compose Resources (fuente y textos) |
| `org.jetbrains.compose.runtime`, `foundation`, `ui`, `animation`, `material3` | 1.13.0 | Interfaz en código común. En Android resuelven a las `androidx` actuales (BOM 2026.12.00) |
| `org.jetbrains.compose.components:components-resources` | 1.13.0 | Compose Resources |
| `org.jetbrains.compose.ui:ui-test` | 1.13.0 | `runComposeUiTest` en `commonTest` |
| `org.jetbrains.androidx.navigation:navigation-compose` | 2.10.0 | Navigation tipada multiplataforma (ADR-007). En Android resuelve a 2.10.2 |
| `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose` y `lifecycle-runtime-compose` | 2.11.0 | ViewModels en código común. En Android resuelve a 2.11.1 |
| `io.github.takahirom.roborazzi` (plugin, `roborazzi`, `roborazzi-compose`, `roborazzi-junit-rule`) | 1.81.0 | Capturas de referencia de Android, solo en pruebas de `:app` |
| `org.jetbrains.kotlin.plugin.serialization` en `:shared` | la de Kotlin 2.5.0 | Rutas `@Serializable` (ya se usa en `:app`) |
| `androidx.annotation:annotation` en `androidMain` de `:shared` (añadida durante la fase) | 1.9.1 declarada; Android resuelve 1.10.0, la misma que en `main` | `@Keep` para las rutas (`KeepForR8`). Comprobado con `releaseRuntimeClasspath` en la rama y en `main`; ahora también en la línea base |

En Android ninguna versión de las que la app usa hoy cambia ni baja. Lo comprueba la línea base de dependencias
en cada etapa.

## Etapas y criterios de aceptación

Cada etapa compila en Android y en los dos destinos iOS y termina con `android.yml`, `multiplatform.yml` y
`guards.yml` en verde antes de la siguiente. Si una puerta falla, Claude corrige dentro de la etapa. Si la
corrección cambia el plan, se detiene y consulta.

| # | Etapa | Criterio de aceptación | Commit | Recuento de la CI (Linux / iOS) | Run |
| --- | --- | --- | --- | --- | --- |
| 0 | Referencias: Roborazzi y 10 capturas en `:app`, prueba de arranque, línea base de dependencias, `check_apk.py` con las 76 claves y `release-check.yml`. Ningún código de producción | Capturas grabadas en la CI y **revisadas por el autor**. `release-check.yml` en verde con la app actual. Linux: 34 + 11 = 45 | `504bb44` (capturas grabadas, recorrido completo) | Linux 45 (dominio 9, datos 13, app 23) / iOS 16 | [Release check](https://github.com/eloypsa-alt/kira/actions/runs/48874871821) |
| 1 | Sistema de diseño KMP: `:core:designsystem` a KMP, Manrope en Compose Resources, clase base `UiTest` y 2 pruebas comunes | Las 10 capturas idénticas. Las 2 pruebas comunes se ejecutan en Linux (Robolectric) y en el simulador. `check_apk.py` encuentra Manrope en el release. Dependencias de Android sin cambios | `7cc8253`, `3e4c7dc` | Linux 47 (dominio 9, datos 13, diseño 2, app 23) / iOS 18 (dominio 9, datos 7, diseño 2) | [CI](https://github.com/eloypsa-alt/kira/actions/runs?query=branch%3Afase-2%2Finterfaz-compartida) |
| 2 | Fecha y hora comunes: `Greeting` y `HomeViewModel` a `kotlinx-datetime`, todavía en `:app` | La prueba de equivalencia con `java.time` pasa con los 7 días y los 12 meses, con reloj y zona fijos. Capturas idénticas | `b63964c` | Linux 48 (dominio 9, datos 13, diseño 2, app 24) / iOS 18 | [Android CI](https://github.com/eloypsa-alt/kira/actions/runs/48885681495), [Release check](https://github.com/eloypsa-alt/kira/actions/runs/48885681500) |
| 3 | Módulo `:shared`: se mueve con `git mv`, sin cambiar paquetes, el contenedor, las rutas, el armazón, las pantallas, los ViewModels y los textos. `KiraShellState` y `showBottomBar`. `:app` queda como envoltorio. Puede dividirse en 3a y 3b | Capturas idénticas. Recuentos de la propuesta (sección 7). `check_apk.py` encuentra las 76 claves. El emulador recorre las 5 pestañas, el cajón, un espacio y una herramienta con el release de R8. Huella del APK firmado sin cambios | `1c93b38`, `86e10fe` | Linux 48 (dominio 9, datos 13, diseño 2, shared 13, app 11) / iOS 29 (dominio 9, datos 7, diseño 2, shared 11). Huella `d4ef3a95…7fcd` | [Android CI](https://github.com/eloypsa-alt/kira/actions/runs/48891480318), [Multiplatform CI](https://github.com/eloypsa-alt/kira/actions/runs/48891480444), [Release check](https://github.com/eloypsa-alt/kira/actions/runs/48891480338) |
| 4 | Aplicación iOS: `iosApp/`, `MainViewController()`, `KiraDataLayer.create(directory)` y prueba del contenedor de iOS | `iosApp` se compila sin firmar, se abre en el simulador (iPhone 16, iOS 18.6) y sigue abierta a los 10 segundos. Capturas de iOS publicadas. 30 pruebas en el simulador | `4b0ff2a`, `14fb79d`, `75b803d` | Linux 48 (dominio 9, datos 13, diseño 2, shared 13, app 11) / iOS 30 (dominio 9, datos 7, diseño 2, shared 12). `iosApp` abierta a los 10 segundos (captura `ios-screens`). Huella `d4ef3a95…7fcd` | [Multiplatform CI](https://github.com/eloypsa-alt/kira/actions/runs/48896069356), [Android CI](https://github.com/eloypsa-alt/kira/actions/runs/48896069302), [Release check](https://github.com/eloypsa-alt/kira/actions/runs/48896069326) |
| 5 | Documentación: ADR-019, `README.md` y `KIRA_CONTEXT.md`, con el resumen del vigilante local | CI completa en verde | `4b323e4`; revisión: `fa68cd5`, `f82a6c3` | **Final: Linux 49** (dominio 9, datos 13, diseño 2, shared 14, app 11) / **iOS 31** (dominio 9, datos 7, diseño 2, shared 13). `iosApp` abierta a los 10 segundos. Huella `d4ef3a95…7fcd`. Capturas del emulador iguales a las de la etapa 0 (salvo píxeles de la barra de estado y de gestos del sistema) | [Android CI](https://github.com/eloypsa-alt/kira/actions/runs/48900978102), [Multiplatform CI](https://github.com/eloypsa-alt/kira/actions/runs/48900978083), [Release check](https://github.com/eloypsa-alt/kira/actions/runs/48900978089) |

Los recuentos se copian de la CI, nunca de una ejecución local.

**Criterios de aceptación de la fase:**

- **Android igual que hoy.** Las 10 capturas coinciden píxel a píxel con las de la etapa 0, y las del emulador no
  muestran diferencias visibles.
- **Firma intacta.** La huella del APK firmado sigue siendo
  `d4ef3a95c9c8860e49a3a0356245564b45620cd3b063607c0219bcb745f77fcd`. `android.yml`, los secretos,
  `signingConfigs`, el `applicationId`, `versionCode` y `minSdk` no cambian.
- **Release funcional.** El release con R8 contiene Manrope (mismo SHA-256) y las 76 claves, y en el emulador
  recorre la app sin cerrarse. El mismo control pasa sobre el `KIRA-apk` firmado.
- **Dependencias de Android sin cambios** frente a la línea base.
- **Pruebas.** Las 34 pruebas actuales de Linux y las 16 del simulador siguen ejecutándose. El recuento final
  coincide con la columna que confirme la etapa 1.
- **iOS.** La app se compila sin firmar y se abre en el simulador. No se presenta como compatibilidad iOS
  completa.
- **D2 preparada.** `KiraShellState` controla la pestaña actual y la barra de Compose se puede ocultar.
- **Decisiones intactas.** Persistencia, inyección manual, arquitectura del PR 4, ADR-004, ADR-007 y ADR-016.

## Autorizaciones específicas pendientes

Cambios que la aprobación de esta carta **no** autoriza ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md) §4.3).
Claude los pide al llegar a la etapa, con una tarjeta de decisión. El autor la concede y pone la etiqueta
`sensible-autorizado` en el PR.

| Cambio exacto | Categoría | Etapa | Concedida (fecha) |
| --- | --- | --- | --- |
| 1. `.github/workflows/multiplatform.yml`: añadir `core/designsystem` y `shared` a `KIRA_EXPECTED_IOS_TESTS` con su recuento real, y en la etapa 4 compilar `iosApp` sin firmar, abrirla en el simulador y guardar capturas. Incluye, por necesidad, compilar diseño y `:shared` para iOS en el job de Linux y ejecutar sus `iosSimulatorArm64Test`. No toca firma ni secretos | Protecciones | 1, 3 y 4 | 2026-12-11 21:38 UTC (tarjeta de decisión) |
| 2. `core/data/src/iosMain/.../KiraDataLayer.ios.kt`: hacer pública la creación de la capa de datos en una carpeta dada (`KiraDataLayer.create(directory)`) para las pruebas de iOS. No cambia rutas, nombres de archivo ni el comportamiento de `create()` | Rutas de almacenamiento | 3 (adelantada: la usan las pruebas comunes de `:shared`) | 2026-12-11 22:20 UTC (tarjeta de decisión) |

Como todas van en el mismo PR, la etiqueta se pone una sola vez, cuando el autor conceda la primera. Las demás se
conceden igualmente por separado, con su tarjeta.

## Decisiones tomadas durante la fase

| Fecha | Decisión | Motivo | Alternativa descartada |
| --- | --- | --- | --- |
| 2026-12-11 | El ADR de la interfaz compartida será ADR-019 | La propuesta lo llamaba ADR-018, pero ese número ya es el protocolo (PR 6) | — |
| 2026-12-11 | Las capturas de referencia se grabaron en la CI (job `screenshots` de `release-check.yml`, que las grababa si faltaban y las comparaba si el commit llevaba `[capturas]`; retirado en la revisión, ver abajo) y `android.yml` las verifica con `roborazzi.test.verify=true` en `gradle.properties` | En este entorno Maven Central devuelve 429 para Robolectric, y grabar y verificar en la misma imagen de Ubuntu evita diferencias de píxeles entre máquinas. `android.yml` no se toca | Grabarlas en local; un workflow aparte |
| 2026-12-11 | El recorrido del emulador usa `uiautomator` desde un script (`walk_app.py`), sin pruebas instrumentadas | Prueba el APK de release tal cual, con R8, sin compilar un APK de pruebas aparte | Pruebas instrumentadas sobre `release`, que obligan a cambiar `testBuildType` |
| 2026-12-11 | `release-check.yml` también se ejecuta cuando cambian sus propios scripts (`check_apk.py`, `apk_strings.json` y `walk_app.py`) | Forman parte del propio control (condición D7: "el propio workflow") | — |
| 2026-12-11 | `check_apk.py` busca Manrope por su SHA-256, no por su nombre | R8 acorta las rutas de los recursos (hoy la fuente está en `res/-z.ttf`) | Buscar `manrope.ttf` por nombre |
| 2026-12-11 | El autor revisó las 10 capturas de referencia (21:38 UTC: "me encanta") | Puerta de la etapa 0 | — |
| 2026-12-11 | Idea del autor de iconos animados (precisada después: iconos de línea con estilo de dibujo animado 2D, como un trazo a mano sobre papel con movimientos leves) queda **fuera de esta fase**, como propuesta para una fase posterior que él debe autorizar | Esta fase exige que Android no cambie ni un píxel | Incluirla ahora |
| 2026-12-11 | Idea del autor de apagar alarmas y notificaciones deslizando el dedo, con animación y sonido de burbuja, queda **fuera de esta fase**. Se anota junto a los iconos animados como propuesta para la Fase 7 (alertas) o una fase de diseño posterior: un efecto propio de KIRA inspirado en la idea, sin copiar el de otra marca | Esta fase exige que Android no cambie ni un píxel y no añade sonidos | Incluirla ahora |
| 2026-12-11 | Comentario del autor sobre el menú lateral: no le gustan la estrella pequeña junto a "KIRA" ni los separadores amarillos de las secciones "A · Espacios" y "B · Herramientas". Solo en el menú; el resto le gusta. Queda **fuera de esta fase** y se anota para el inicio del 2B | Esta fase exige que Android no cambie ni un píxel | Cambiarlo ahora y regrabar las capturas |
| 2026-12-11 | `@Keep` de `androidx.annotation` no está disponible en código común (la propuesta lo daba por hecho y era un error). Las rutas usan `@KeepForR8`, una anotación opcional `expect` que en Android es `androidx.annotation.Keep` y en iOS no existe. Además, `:shared` publica las reglas de R8 de la app como reglas de consumo | Mantener las rutas a salvo de R8 sin dependencias de Android en `commonMain` | Reglas solo en `proguard-rules.pro` de la app |
| 2026-12-11 | `KiraShellState.currentTab` es `TopLevelDestination?`: vale `null` cuando la pantalla visible no es una pestaña (un espacio o una herramienta) | Refleja el estado real sin inventar una pestaña | Recordar la última pestaña |
| 2026-12-11 | La autorización 2 se aplica en la etapa 3 y no en la 4: el contenedor de pruebas común de `:shared` la necesita para ejecutar las mismas pruebas en el simulador | Las pruebas de `:shared` corren en iOS desde la etapa 3 | Esperar a la etapa 4 sin pruebas de iOS de `:shared` |
| 2026-12-11 | El ayudante de pruebas de Android se llama `TestAppContainer.android.kt` | Evita una clase JVM duplicada con el `expect` común | |
| 2026-12-11 | Las rutas con enumerados (`WorkspaceRoute`, `ToolRoute`) declaran su tipo de argumento con un `NavType` común que guarda el nombre del valor. En iOS no hay reflexión y la navegación fallaba sin él (CI de `1c93b38`); se usa igual en Android para que ambas plataformas se comporten igual | Las 4 pruebas de navegación fallaban en el simulador | Un mapa solo para iOS |
| 2026-12-11 | `DefaultAppContainerTest` pasa a `commonTest`: es la prueba del contenedor de iOS (sobre una base de datos real en una carpeta temporal del simulador) y sigue ejecutándose en Android | Una sola prueba para las dos plataformas. iOS: 30 | Duplicarla en `iosTest` |
| 2026-12-11 | La preferencia de movimiento es un `@Composable` común (`rememberSystemAnimationsEnabled`) que se vuelve a leer al volver la app a primer plano, como hacía `MainActivity.onResume` | Mismo comportamiento en Android y en iOS (Reducir movimiento) | Leerla solo al abrir |
| 2026-12-11 | `iosApp` usa un proyecto Xcode escrito a mano (grupos sincronizados de Xcode 16), sin herramientas nuevas. El marco `Shared` es estático y lo genera `embedAndSignAppleFrameworkForXcode`. Identificador provisional `app.kira.ios.dev`, solo para el simulador | Sin dependencias nuevas; la firma de iOS queda fuera de la fase | XcodeGen o Tuist |
| 2026-12-11 | `iosApp/Info.plist` declara `CADisableMinimumFrameDurationOnPhone`, que Compose Multiplatform exige para arrancar; los demás datos los genera Xcode. La CI guarda la salida de la app y los informes de cierre si se cierra | Sin esa clave la app se cerraba al abrirse (CI de `14fb79d`) | Desactivar la comprobación de Compose |
| 2026-12-11 | `runComposeUiTest` con Robolectric **funciona** en las pruebas de host de Android (2 de 2 ejecutadas en la CI), así que se sigue la columna principal de recuentos (48 en Linux y 30 en iOS al final) | Condición 5 del autor | Alternativa de la sección 7 |
| 2026-12-11 | `checkAndroidDependencyBaseline` compara solo los grupos `androidx` y lista los de JetBrains | En Android, los artefactos `org.jetbrains.compose.*` y `org.jetbrains.androidx.*` son stubs vacíos (`classes.jar` de 24 bytes) que apuntan a `androidx`; solo `components-resources` lleva código | Compararlos también, lo que fallaría sin que cambie nada real |
| 2026-12-11 | Las herramientas de vista previa siguen en `androidMain` con el artefacto `androidx` de siempre | `org.jetbrains.compose.ui:ui-tooling-preview` sí trae código propio y añadiría una biblioteca nueva a Android | Usar el artefacto de JetBrains |

## Revisión independiente

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |
| 1 | `gradle.properties` no estaba en los archivos permitidos | Corregido: añadido a la lista con su motivo; el README avisa de que las capturas se verifican en la CI de Ubuntu | este commit |
| 2 | `androidx.annotation` no estaba en la tabla de dependencias ni en la línea base | Corregido: Android resuelve 1.10.0, igual que en `main` (comprobado en las dos ramas). Añadida a la tabla y a la línea base | este commit |
| 3 | El job `screenshots` de `release-check.yml` ejecutaba pruebas con Robolectric, en contra de la condición D7 | Corregido: job retirado. `android.yml` ya compara las 10 capturas en cada ejecución | este commit |
| 4 | Sin evidencia del control sobre el `KIRA-apk` firmado ni de la comparación de capturas del emulador | Corregido: `check_apk.py` pasa sobre el `KIRA-apk` del run [48896069302](https://github.com/eloypsa-alt/kira/actions/runs/48896069302) (Manrope y 76 claves, huella `d4ef3a95…7fcd` con `apksigner`). Capturas del emulador comparadas por programa con las de la etapa 0: 02 a 08 iguales salvo la barra de gestos del sistema; 01 (Inicio) variaba entre ejecuciones porque se tomaba durante la animación de apertura del sistema. `walk_app.py` espera ahora a que la pantalla se estabilice | este commit |
| 5 | `:app` no tenía guarda de recuento: las capturas podrían dejar de ejecutarse sin que la CI fallara | Corregido: `app/build.gradle.kts` falla en la CI si se ejecutan menos de 11 pruebas en `:app` | este commit |
| 6 | La prueba común de la fuente no demuestra que Manrope se dibuja en iOS | Aceptado y documentado en el ADR-019 (punto 8): en iOS se comprobó de forma visual en la captura del simulador | este commit |
| 7 | `currentTab` publicaba un `null` falso en el primer fotograma; `showBottomBar = false` y `select()` no tenían prueba | Corregido: no se publica sin entrada de navegación; prueba nueva común `shellStateDrivesTabsWithoutComposeBar` (Linux y simulador) | este commit |
| 8 | Reducir movimiento en iOS no está probado | Aceptado y documentado en el ADR-019 (punto 8) | este commit |
| 9 | Carpetas temporales de las pruebas sin borrar | Corregido en Android (se borran al terminar); en iOS quedan en el directorio temporal de la app del simulador, que el sistema vacía (comentado) | este commit |
| 10 | `release-check.yml` no se dispara con `gradle.properties` ni los `build.gradle.kts` de la raíz | Aceptado: las rutas siguen la letra de D7. `android.yml` compila el release en todos los casos. Ampliarlas sería decisión del autor | — |
| 11 | La fila de la autorización 1 no nombraba las tareas de diseño y `:shared` | Corregido en la fila | este commit |
| 12 | Incoherencias de documentación (graba/compara, `onResume`, §6 de KIRA_CONTEXT, etapa del vigilante, CI de `main`, comando de iOS del README, línea base en el ADR-019) | Corregidas | este commit |
| 13 | Cambios sin commit | Incluidos en este commit | este commit |

## Vigilante local (etapa 4 de su activación, periodo de prueba)

Resumen de `python3 .claude/hooks/guard.py --summary` al final de cada sesión de trabajo de la fase, con los
falsos positivos que aparezcan.

| Fecha | Decisiones (allow / ask / deny) | Falsos positivos | Acción |
| --- | --- | --- | --- |
| 2026-12-11 (20:33 a 23:30 UTC, toda la implementación, modo `enforce`) | 198 / 1 / 0 | 1: añadir el ADR-019 al final de `docs/DECISIONS.md` con `cat >> … <<EOF` pidió confirmación como "ADR anterior". El vigilante no distingue añadir un ADR nuevo de modificar uno anterior cuando la escritura es por terminal | Se confirmó y se comprobó en el diff que solo se añade texto al final. Propuesta para más adelante (cambio de protecciones, necesita autorización): permitir los añadidos al final de `DECISIONS.md`. Mientras tanto, añadir ADR con una edición normal |

## Incidencias y paradas

| Fecha | Qué pasó | Evidencia | Decisión del autor |
| --- | --- | --- | --- |
| 2026-12-11 | Dos fallos de CI corregidos dentro de los 3 intentos: las 4 pruebas de navegación fallaban en iOS (tipos de argumento enumerados) y la app de iOS se cerraba al abrirse (faltaba una clave de `Info.plist`). Ninguno afectó a Android, los datos ni la firma | Runs de `1c93b38` y `14fb79d` | No hizo falta parar |
| 2026-12-12 | Los minutos gratis de GitHub Actions se agotaron y ningún trabajo arrancaba. El autor hizo público el repositorio y aprobó el PR 11 (simulador de iOS solo a mano, ADR-020). Al ser público, GitHub bloqueó la guarda de los PR (`pull_request_target`); el autor creó la política de Actions `guardas` y volvió a funcionar | Runs con `startup_failure`; PR 11 fusionado en `12186dd` | Repositorio público; PR 11 fusionado; política `guardas` |
| 2026-12-13 | `main` (con el PR 11) se fusionó en esta rama sin forzar nada (`9271e58`); conflictos solo en la documentación. CI completa en verde: Linux 49 (dominio 9, datos 13, diseño 2, shared 14, app 11), PR guards en verde y simulador lanzado a mano con 31 pruebas (dominio 9, datos 7, diseño 2, shared 13) y la app de iOS abierta 10 segundos | Runs 49048396926, 49048393626 y 49048398081 | — |

## Cierre

- Fusión: pendiente
- `main-guards` y `signing-fingerprint` en `main`: pendiente
- Limitaciones que quedan: el simulador no sustituye a un iPhone real; sin firma ni distribución de iOS; sin
  Liquid Glass hasta la fase de la barra nativa; accesibilidad de iOS revisada solo de forma básica.
