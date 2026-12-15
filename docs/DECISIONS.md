# Decisiones técnicas (ADR)

Registro breve de decisiones de arquitectura. Cada entrada indica contexto, decisión y consecuencias.

## ADR-001 · Proyecto nuevo, toolchain alineado con el resto de proyectos del autor

- **Contexto:** KIRA empieza desde cero en un repositorio propio.
- **Decisión:** Gradle 9.9.3, Android Gradle Plugin 9.5.3 (Kotlin integrado), Kotlin 2.5.0,
  Compose BOM 2026.12.00, Navigation 2.10.2, compileSdk 37.2 (exigido por Compose 1.13),
  targetSdk 37, JDK 21 en CI. Son las mismas versiones que
  ya compilan en otro proyecto Android del autor, lo que reduce el riesgo de incompatibilidades.
- **Consecuencias:** `minSdk = 26` (Android 8.0) para cubrir la mayoría de dispositivos y
  permitir `java.time` y fuentes variables sin desugaring.

## ADR-002 · Módulos

- **Decisión:** dos módulos en la Fase 1: `:app` y `:core:designsystem`. El sistema de diseño no
  conoce la navegación ni los datos; la app no dibuja colores ni formas por su cuenta.
- **Consecuencias:** en la Fase 2 se añaden `:core:data` (Room, DataStore, repositorios) y
  `:core:domain` (modelos y casos de uso). Las funciones (Keep, Calendar…) podrán separarse en
  módulos `:feature:*` cuando su tamaño lo justifique.

## ADR-003 · Tema oscuro único

- **Contexto:** la identidad se basa en el contraste negro/amarillo.
- **Decisión:** un solo tema oscuro. Los componentes usan roles semánticos (`KiraColors`), nunca
  la paleta directa, de modo que un tema claro o de alto contraste sería un nuevo `KiraColors`.
- **Contraste:** texto secundario al 72 % de blanco sobre #080808 (> 9:1); ámbar #B77A28 sobre
  negro ≈ 5,6:1, apto para texto.

## ADR-004 · Componentes propios en lugar de Material

- **Decisión:** todos los componentes visibles son propios (`KiraPanel`, `KiraButton`,
  `KiraBottomBar`, `KiraListRow`, `KiraTopBar`, `KiraEmptyState`, `KiraTag`, `KiraSectionHeader`).
  Material 3 solo se usa por dentro para: el ripple, y el contenedor deslizante del cajón
  (`ModalNavigationDrawer`), que aporta gesto, scrim y semántica de accesibilidad. Su esquema de
  color se mapea a la paleta KIRA para que nunca aparezcan colores por defecto.
- **Formas:** asimétricas (radios grandes en esquinas opuestas). Sin sombras ni elevación.

## ADR-005 · Manrope como fuente variable empaquetada

- **Decisión:** un único archivo `manrope.ttf` (variable, SIL OFL 1.1) en `res/font`, instanciado
  por peso con `FontVariation`. ExtraBold para titulares, SemiBold para subtítulos, Regular para
  contenido.
- **Por qué no Google Fonts descargables:** KIRA debe funcionar sin conexión desde el primer
  arranque.

## ADR-006 · Ilustraciones e iconos dibujados en código

- **Decisión:** estrellas, corazones, espirales, manchas orgánicas, subrayados y el set de iconos
  (`KiraGlyph`) se dibujan con `Canvas`. Mismo trazo redondo en todo, color del tema, nítidos en
  cualquier densidad y sin la dependencia `material-icons-extended`.
- **Accesibilidad:** son decorativos; el texto visible de cada pestaña, fila o botón es lo que se
  anuncia. Los botones solo con icono exigen `contentDescription`.

## ADR-007 · Navegación híbrida con Navigation Compose tipada

- **Decisión:** `navigation-compose` con rutas `@Serializable`.
  - Barra inferior con las 5 pestañas (Inicio, Keep, Calendar, Plan, Núcleo), una pila por pestaña
    con estado guardado/restaurado.
  - Cajón lateral con los 4 espacios (Academic, Personal, Projects, Ideas) y las 4 herramientas
    (Inbox, Alert, Focus, Progress), también accesibles desde Inicio.
  - Espacios y herramientas son rutas parametrizadas (`WorkspaceRoute(space)`, `ToolRoute(tool)`)
    que comparten una sola implementación: no se duplican calendarios, editores ni tareas.
- **Consecuencias:** en pantallas secundarias el gesto de borde es el "atrás" del sistema y el
  cajón se abre solo desde pantallas principales.

## ADR-008 · Sin datos ficticios ni botones decorativos

- **Decisión:** en la Fase 1 solo el saludo y la fecha de Inicio son dinámicos (reloj del
  dispositivo). Todo lo que depende de datos muestra un estado vacío diseñado que indica en qué
  fase se habilita. No hay botones sin función: cada elemento pulsable navega.

## ADR-009 · Movimiento desactivable

- **Decisión:** `KiraMotion` centraliza las animaciones (entrada escalonada, transiciones de
  navegación, pestaña seleccionada). Hoy respeta el ajuste del sistema "Quitar animaciones";
  en la Fase 2 se añadirá una preferencia propia en DataStore que lo sobrescriba.

## ADR-010 · Pruebas

- **Decisión:** pruebas JVM para la lógica pura (saludo, formato de fecha, modelo de navegación) y
  pruebas de UI con Robolectric sobre el grafo real de navegación, ejecutadas en cada PR por
  GitHub Actions junto con lint y la compilación del APK.

## ADR-011 · Inyección manual de dependencias (decidido para la Fase 2)

- **Decisión:** contenedor propio a nivel de aplicación, sin Hilt.
  - `KiraApplication` crea `DefaultAppContainer`, que implementa la interfaz `AppContainer`.
  - El contenedor construye con `lazy`: base de datos y DataStore → fuentes de datos → repositorios → casos de uso,
    cada pieza recibida por constructor. Solo expone interfaces.
  - Un ViewModel por pantalla; su `Factory` toma el contenedor desde `CreationExtras` y pasa los casos de uso.
  - Cada pantalla tiene una función de ruta que obtiene el ViewModel y una pantalla sin estado que recibe estado y eventos.
- **Módulos:** `:core:domain` (Kotlin puro: modelos, interfaces de repositorio, casos de uso), `:core:data`
  (Room, DataStore, fuentes de datos, implementaciones), `:app` (contenedor, ViewModels, pantallas).
- **Pruebas:** repositorios falsos para ViewModels, Room en memoria, DataStore en archivo temporal, `FakeAppContainer` para UI.
- **Migración a Hilt:** posible sin tocar las clases, porque toda dependencia llega por constructor.

## ADR-012 · KSP solo para Room

- **Contexto:** Room 2.7+ ya no admite kapt; su compilador requiere KSP.
- **Decisión:** KSP se aplica únicamente en `:core:data` para el compilador de Room. No se usa para inyección
  de dependencias ni en otros módulos.

## ADR-013 · Convenciones de almacenamiento en Room

- **Decisión:** ids UUID en texto; instantes en milisegundos UTC; fechas de calendario como día
  epoch; enums guardados por nombre con valor de respaldo si se lee uno desconocido.
- **Integridad:** claves foráneas `RESTRICT`; los casos de uso bloquean el borrado de un padre con
  hijos y la base de datos lo impide también.
- **Migraciones:** sin `fallbackToDestructiveMigration`. Cada versión exporta su esquema a
  `core/data/schemas/` (versionado en git) y cada migración tiene una prueba que comprueba que los
  datos sobreviven.
- **Espacios:** los 4 espacios fijos se crean en `onCreate` y de forma idempotente en `onOpen`.

## ADR-014 · Formato de respaldo definido ahora, implementado en la Fase 9

- **Decisión:** JSON versionado con UUID (`docs/BACKUP_FORMAT.md`). La exportación e importación se
  implementan en la Fase 9, cuando existan todas las entidades.

## ADR-015 · El contenedor llega a la UI por CompositionLocal

- **Decisión:** `KiraApplication` crea `DefaultAppContainer`; `MainActivity` lo provee con
  `LocalAppContainer`. Cada ruta obtiene su ViewModel con `containerViewModelFactory`, que pasa los
  casos de uso al constructor. Las pruebas de UI proveen un contenedor de prueba (base de datos en
  memoria, reloj fijo) de la misma forma.
- **Por qué no `CreationExtras` con la Application:** con CompositionLocal las pruebas sustituyen el
  contenedor sin tocar la Application, y la migración a Hilt solo cambia la obtención del ViewModel.

## ADR-016 · KIRA apunta a Android e iOS con Kotlin Multiplatform

- **Contexto:** KIRA tendrá dos plataformas: Android e iOS 18 o posterior, incluido iOS 26. Esto
  sustituye la regla del documento maestro "aplicación Android nativa". Diagnóstico completo:
  "KIRA: diagnóstico multiplataforma del PR 3".
- **Decisión:** la lógica de negocio y la persistencia se escriben una sola vez en Kotlin
  Multiplatform. La interfaz se comparte con Compose Multiplatform. En iOS 26, un marco SwiftUI
  pequeño aporta la barra de pestañas y la navegación nativas (Liquid Glass) y Compose dibuja el
  contenido de cada pantalla.
- **Persistencia:** Room 3 (`androidx.room3`) con la API de driver de SQLite, en lugar de Room 2.x,
  que está en modo mantenimiento. En Android se usa `AndroidSQLiteDriver` (SQLite del sistema, que
  también funciona con Robolectric). Las migraciones y callbacks reciben `SQLiteConnection`. El
  esquema v1 y las convenciones de ADR-013 no cambian. DataStore usa solo `datastore-preferences-core`,
  con el archivo en la misma ruta que antes (`files/datastore/kira_preferences.preferences_pb`).
- **Código común sin APIs de Java:** el dominio usa `kotlin.time` (Instant, Clock),
  `kotlinx-datetime` (LocalDate, TimeZone) y `kotlin.uuid`. El contenedor expone reloj y zona horaria.
- **Por etapas:**
  1. PR 3 (este ajuste): el código de dominio y datos deja de depender de APIs exclusivas de Java o
     Android, salvo la apertura de archivos. Los módulos siguen compilándose para Android y JVM.
  2. PR 2A-bis: `:core:domain` y `:core:data` pasan al plugin multiplataforma
     (`com.android.kotlin.multiplatform.library`) con destinos Android, `iosArm64` e
     `iosSimulatorArm64`, y un workflow `multiplatform.yml` separado (detalle en ADR-017). La
     aplicación Android y su firma no cambian.
  3. PR 2A-ter, antes del 2B: estudio e implementación de la interfaz compartida (sistema de
     diseño y textos en Compose Multiplatform y Compose Resources, proyecto Xcode con el marco
     SwiftUI). Se decide en su propio PR.
  4. PR 2B: las pantallas se escriben una vez, en el módulo de interfaz común.
- **Se mantiene:** ADR-001 a ADR-015, inyección manual (ADR-011), KSP solo para Room (ADR-012), la
  firma estable de Android y su workflow.
- **Versión mínima prevista de iOS:** 18.0 para la futura aplicación. Las pruebas de la CI se
  ejecutan en el simulador iPhone 16 con iOS 18.6 (Xcode 16.4).
- **Requisitos externos para iOS:** compilar necesita macOS (un runner macOS de GitHub Actions) e
  instalar en un iPhone necesita una cuenta del Apple Developer Program.

## ADR-017 · Estructura multiplataforma de los módulos de dominio y datos (PR 2A-bis)

- **Contexto:** ADR-016 fija Kotlin Multiplatform. Este ADR describe cómo quedan los módulos
  compartidos y qué se verifica en cada plataforma.
- **Plugins:** `org.jetbrains.kotlin.multiplatform`, `com.android.kotlin.multiplatform.library`
  y `com.android.lint` (este último da la tarea `lintAndroidMain`, que el plugin KMP no crea).
  `:core:data` añade KSP y el plugin `androidx.room3`. `:app` y `:core:designsystem` no cambian.
- **Source sets:**
  - `:core:domain`: todo en `commonMain`; pruebas en `commonTest` con `kotlin.test`.
  - `:core:data`: entidades, DAOs, mapeadores, repositorios, migraciones, semilla, `KiraDataLayer`
    y la configuración común de Room (`buildKira`) en `commonMain`. `androidMain` e `iosMain`
    solo eligen el driver y las rutas. Las pruebas Robolectric están en `androidHostTest`; las
    pruebas reales de iOS, en `iosTest`. `withHostTest` incluye `commonTest`, así que las pruebas
    comunes corren en Android y en iOS.
- **Room y KSP:** `@ConstructedBy(KiraDatabaseConstructor::class)`; el compilador de Room se aplica
  a `kspAndroid`, `kspIosArm64` y `kspIosSimulatorArm64`. El esquema sigue en
  `core/data/schemas` (v1, `identityHash` 6c8a94bd4d8d4a8e5a24f48b9a41dddf) y se añade solo a los
  assets de las pruebas de host para `MigrationTestHelper`. No hay `fallbackToDestructiveMigration`
  ni ninguna opción que borre o recree datos.
- **Drivers y rutas:**
  - Android: `AndroidSQLiteDriver`; `getDatabasePath("kira.db")` y
    `files/datastore/kira_preferences.preferences_pb`, las mismas rutas de la fase 2A.
  - iOS: `BundledSQLiteDriver`; `Library/Application Support/kira.db` y
    `Library/Application Support/kira_preferences.preferences_pb`. Application Support es privada
    de la app, no aparece en la app Archivos y entra en la copia de seguridad.
- **DataStore:** `PreferenceDataStoreFactory.createWithPath` (Okio) en código común. Se declaran
  explícitamente `datastore-core` 1.3.0 y `okio` 3.17.0, porque el código común usa sus tipos
  (`DataStore`, `Path`, `okio.IOException`), aunque `datastore-preferences-core` ya los expone.
- **Alias verificables:** en los módulos KMP, `testDebugUnitTest` y `lintDebug` ejecutan
  `testAndroidHostTest` y `lintAndroidMain`, y fallan si se ejecutaron menos pruebas de las
  esperadas (dominio 9, datos 13) o si no hay informe de lint. Imprimen `KIRA_TEST_COUNT`.
- **CI:** `android.yml` y la firma no cambian. `multiplatform.yml`, sin secretos ni APK:
  - Linux: compila dominio y datos (incluido KSP y las pruebas) para `iosArm64` e
    `iosSimulatorArm64`.
  - macOS (`macos-15`, Apple Silicon): exige arm64, Xcode 16.4 y el simulador iPhone 16 con iOS
    18.6, y falla con un mensaje claro si falta alguno; ejecuta `iosSimulatorArm64Test`, comprueba
    el recuento (dominio 9, datos 7) y publica los informes.
- **Límite:** compilar y probar los módulos en el simulador no equivale a compatibilidad iOS
  completa. No hay todavía aplicación iOS, proyecto Xcode, interfaz compartida ni pruebas en un
  dispositivo físico.


## ADR-018 · Protocolo de desarrollo autónomo supervisado

- **Contexto:** hasta ahora Claude Code pedía autorización para cada etapa y para muchos pasos rutinarios. El
  autor quiere autonomía real dentro de límites claros, sin perder el control de lo sensible. Aprobado el 11 de
  diciembre de 2026 (decisiones A1 a A7 de "KIRA Autonomous Development Protocol", versión 2).
- **Decisión:** se adopta [`DEV_PROTOCOL.md`](DEV_PROTOCOL.md), con cuatro capas:
  1. **Guardas del servidor** (`.github/workflows/guards.yml`, `.github/scripts/guards.py`): en cada PR,
     G1 (prohibido siempre, sin excepción), G2 (cambios sensibles, solo con la etiqueta `sensible-autorizado`)
     y G3 (coherencia de Room); en `main`, las mismas guardas como alarma y la comparación exacta de la huella
     del APK firmado con la constante pública `EXPECTED_SIGNING_SHA256`. Sin secretos y con permisos de lectura.
     `pr-guards` usa `pull_request_target` y el `guards.py` de la base, para que un PR no pueda debilitar las
     guardas que lo revisan.
  2. **Reglas escritas:** `CLAUDE.md`, `DEV_PROTOCOL.md` y una **carta por fase** (`docs/phases/`). Aprobar la
     carta autoriza la fase y todas sus etapas (cambio A1 en `CLAUDE.md`).
  3. **Hook local `PreToolUse`**, solo si se valida antes en el entorno, sin riesgo y en tres fases (observar,
     centinelas, aplicar). Nunca es la única barrera de nada crítico.
  4. **Revisor independiente:** un subagente de solo lectura; el agente principal resuelve cada hallazgo.
- **Lo que no cambia:** una carta aprobada no sustituye la autorización expresa para firma, secretos, esquema de
  Room, migraciones, rutas de almacenamiento, las propias protecciones ni la modificación de un ADR anterior.
  Fusionar en `main` sigue siendo decisión del autor. "Prohibido siempre" no admite excepción. `android.yml`,
  `multiplatform.yml`, la firma y los secretos no se tocan.
- **Numeración:** este ADR ocupa el número 018. El ADR de la interfaz compartida de la Fase 2A-ter, que su
  propuesta llamaba ADR-018, pasa a ser el **ADR-019** (A7).
- **Consecuencias:** menos interrupciones para el autor y un registro completo por fase en el repositorio. Se
  puede deshacer con un PR que revierta estos archivos. Limitaciones: Claude usa la misma cuenta de GitHub que
  el autor, así que la etiqueta no es una barrera criptográfica; `main` no tiene protección de rama
  (repositorio privado sin GitHub Pro), por lo que las guardas de `main` detectan después en lugar de impedir;
  `signing-fingerprint` usa `workflow_run`, que solo funciona desde la rama por defecto, y se verifica en el
  primer run de `main` después de fusionar.
- **Validación del hook (11 de diciembre de 2026):** las reglas del hook (`.claude/hooks/guard.py`) tienen
  pruebas propias (`.github/scripts/test_hook.py`), que se ejecutan en `guards.yml`. Comprobar que el entorno
  carga el hook no se pudo hacer dentro de este PR: los hooks se cargan al iniciar la sesión, una sesión nueva
  siempre arranca en `main`, no se recargan en una sesión ya iniciada (se probó y no hubo registro) y el
  contenedor no tiene un CLI con sesión iniciada para lanzar otra. Por eso el hook entra **en modo observar**:
  no bloquea nada y solo registra en `/tmp/kira-hook.log` lo que habría decidido. La primera sesión en `main`
  después de fusionar comprueba ese registro (fase 1). Pasar a los modos `sentinels` y `enforce` es un cambio
  de protecciones y necesita autorización expresa en un PR posterior. Hasta entonces, el protocolo funciona con
  las otras tres capas, que no dependen del hook.

## ADR-019 · Interfaz compartida con Compose Multiplatform (Fase 2A-ter)

- **Contexto:** ADR-016 fijó Android e iOS con Kotlin Multiplatform, y ADR-017 llevó el dominio y los datos a
  código común. La interfaz seguía en `:app`, solo para Android. La carta
  [`docs/phases/fase-2a-ter.md`](phases/fase-2a-ter.md), aprobada por el autor el 11 de diciembre de 2026, recoge
  las decisiones D1 a D7 de la propuesta técnica y sus condiciones.
- **Decisión:**
  1. **`:shared`** (KMP: Android, `iosArm64`, `iosSimulatorArm64`) contiene el contenedor de dependencias, la
     navegación tipada, el armazón, las pantallas, los ViewModels y los 76 textos. Se movió con `git mv` y
     conserva los paquetes `app.kira.android.*`. `:app` queda como envoltorio Android (`MainActivity`,
     `KiraApplication`, iconos, tema de ventana, R8 y firma, sin cambios).
  2. **`:core:designsystem`** pasa a KMP. Manrope y los textos usan **Compose Resources**.
  3. **Compose Multiplatform 1.13.0** con Navigation 2.10.0 y Lifecycle 2.11.0 de JetBrains. En Android esos
     artefactos resuelven a las mismas bibliotecas `androidx` de antes; la línea base de dependencias
     (`gradle/dependency-baseline/`) lo comprueba en `release-check.yml` cuando cambian `app/`, `shared/`, `core/`
     o `gradle/`.
  4. **Barra inferior Compose compartida** (D2). `KiraShellState` y `showBottomBar` dejan preparada una barra
     SwiftUI nativa posterior sin rehacer pantallas. ADR-016 no cambia.
  5. **Código común sin plataforma:** fechas con `kotlinx-datetime`; preferencia de movimiento del sistema como
     `expect`/`actual` (`ANIMATOR_DURATION_SCALE` en Android, Reducir movimiento en iOS); rutas protegidas de R8
     con `@KeepForR8` (`androidx.annotation.Keep` en Android); argumentos enumerados de las rutas con un
     `NavType` común, porque iOS no tiene reflexión.
  6. **`iosApp/`:** aplicación SwiftUI mínima (iOS 18.0) que aloja `MainViewController()`. Proyecto Xcode escrito
     a mano, marco estático `Shared` generado por `embedAndSignAppleFrameworkForXcode`, `Info.plist` con
     `CADisableMinimumFrameDurationOnPhone`. Sin firma; identificador provisional `app.kira.ios.dev`, solo para
     el simulador.
  7. **Pruebas:** las de interfaz se escriben una vez en `commonTest` con `runComposeUiTest` y se ejecutan en
     Linux (Robolectric) y en el simulador. Roborazzi guarda 10 capturas de referencia de Android y la CI las
     compara píxel a píxel. `release-check.yml` (sin secretos, sin tocar `android.yml`) compila el release con
     R8, comprueba Manrope y los 76 textos en el APK y lo recorre en un emulador. `multiplatform.yml` compila
     `iosApp`, la abre en el simulador y comprueba que sigue abierta a los 10 segundos.
  8. **Límites de lo probado en iOS:** la preferencia Reducir movimiento está compilada pero no probada en el
     simulador. La prueba común de la fuente solo comprueba el tema; que Manrope se dibuja en iOS se ha visto en
     la captura del simulador (revisión visual), no con una prueba automática.
- **Consecuencias:** las pantallas del 2B se escriben una sola vez para Android e iOS. Android no cambia: las 10
  capturas siguen idénticas, la huella de firma es la misma y las dependencias `androidx` no cambian de versión.
  Se puede deshacer revirtiendo el PR 10, sin efecto en los datos (no cambian el esquema, las migraciones ni las
  rutas de almacenamiento). Riesgos: Compose Multiplatform en iOS es más joven que en Android; la app de iOS solo
  se ha probado en el simulador, no en un iPhone físico, y no tiene firma ni distribución. Descartadas: Navigation
  3, barra SwiftUI nativa en esta fase, XcodeGen o Tuist, y renombrar los paquetes.

## ADR-020 · Pruebas de iOS en macOS solo a mano

- **Contexto:** el 11 de diciembre de 2026 la cuenta agotó los minutos gratis de GitHub Actions y todos los
  trabajos dejaron de arrancar ("recent account payments have failed or your spending limit needs to be
  increased"). Los minutos de macOS cuentan unas 10 veces más que los de Linux, y el trabajo del simulador de
  iOS de `multiplatform.yml` se ejecutaba en cada push y en cada PR. El autor prefirió no pagar y aceptó que las
  pruebas de iOS se lancen a mano.
- **Decisión:** el trabajo `iOS simulator tests (macOS)` de `multiplatform.yml` solo se ejecuta con
  `workflow_dispatch`. Claude Code lo lanza sobre la rama de cada PR que toque código común o de iOS antes de
  marcarlo como listo, y anota su resultado en la carta. La compilación para iOS en Linux, `android.yml`,
  `release-check.yml` y `guards.yml` siguen igual.
- **Consecuencias:** un PR puede verse en verde sin haber pasado por el simulador hasta que se lanza a mano; por
  eso el informe del PR siempre indica si se lanzó y con qué recuento. Un push a `main` ya no ejecuta el
  simulador; si hace falta, se lanza a mano sobre `main`. Se deshace quitando la condición `if:` del trabajo.
  Alternativas descartadas: pagar los minutos de más o una etiqueta en el PR (fácil de olvidar puesta, y cada
  push gastaría minutos).
- **Actualización (12 dic 2026, antes de fusionar):** el autor hizo público el repositorio para tener minutos
  ilimitados, aceptando que cualquiera vea el código, y piensa volver a hacerlo privado al terminar el
  proyecto. Mientras sea público, macOS no gasta minutos, pero la decisión se mantiene para que nada cambie el
  día que vuelva a ser privado; lanzar el simulador a mano sigue siendo obligatorio antes de marcar un PR como
  listo. Con el repositorio público, GitHub bloquea `pull_request_target` por defecto desde el 2 dic 2026; el
  autor creó la política de Actions `guardas` (activa, limitada a `guards.yml`) para que la guarda de los PR
  siga funcionando. Los artefactos de la CI, incluido el APK firmado `KIRA-apk`, y los logs quedan visibles
  para cualquier usuario de GitHub; no contienen secretos.

## ADR-021 · Pantallas con datos del 2B-2: rutas con ids de texto y bocetos por diálogo

- **Contexto:** el 2B-2 convierte Academic, Projects, Personal, Ideas e Inicio en pantallas que guardan datos
  (carta `docs/phases/fase-2b.md`, decisiones E1 a E5 y respuestas del autor). Las pantallas viven en `:shared`
  y se ejecutan igual en Android e iOS, donde no hay reflexión para los argumentos de navegación.
- **Decisión:**
  - Las rutas nuevas (`SemesterRoute`, `SemesterFormRoute`, `SubjectFormRoute`, `ProjectFormRoute`) llevan los ids
    como texto; un id vacío en una ruta de formulario significa "crear". El espacio de un proyecto viaja como el
    nombre de `WorkspaceKind`. Así ninguna ruta nueva necesita un `NavType` propio.
  - Cada espacio de proyectos muestra solo los suyos; el filtro (Todos, un estado o Archivo) vive en el
    ViewModel y no se guarda.
  - Un semestre con asignaturas no se elimina: el diálogo lo explica, dice cuántas tiene y ofrece archivarlo
    (archivar es la acción por defecto del plan aprobado).
  - Inicio abre cada elemento reciente donde vive. Para una asignatura o un proyecto busca su semestre o su
    espacio con dos casos de uso nuevos de solo lectura (`GetSubjectUseCase`, `GetProjectUseCase`), sin cambiar
    el modelo guardado.
  - Cada diálogo de KIRA lleva su propio par de bocetos animados (petición del autor del 13 dic): confirmar,
    eliminar y calendario, cada uno distinto. Los diálogos nuevos del 2B-2 reutilizan el tono que les
    corresponde (Peligro para eliminar, normal para el bloqueo de un semestre).
- **Consecuencias:** no cambian el esquema v1, las migraciones, la firma ni las rutas de almacenamiento. Los
  textos pasan de 83 a 162. Se puede deshacer pantalla por pantalla volviendo a `SectionScreen`. Alternativas
  descartadas: ids tipados en las rutas (necesitarían un `NavType` por tipo en iOS) y ampliar `RecentItem` con el
  padre (cambiaría la consulta de la base de datos).

## ADR-022 · Movimiento de la 2C: temblor de mano, rebote al elegir y transiciones con dirección

- **Contexto:** al probar KIRA en su teléfono (13 dic), el autor pidió que las líneas de Inicio, las selecciones y
  lo demás también se movieran, no solo los bocetos de los diálogos, y notó que al cambiar de pantalla la
  anterior "desaparece de forma rara" (carta `docs/phases/fase-2c.md`, decisión D3).
- **Decisión:**
  - Los dibujos ya existentes (espiral, subrayados, glifos de sección, líneas y adornos de los estados vacíos)
    tiemblan con `Modifier.kiraBoil()`: un desplazamiento fijo de fracciones de dp y de grado en la capa de
    dibujo, tres fotogramas cada 160 ms, con un temporizador que se cancela cuando el dibujo sale de pantalla. Los
    bocetos de los diálogos usan el mismo reloj. No se usa el reloj de fotogramas (`withFrameMillis`): un bucle
    sin fin con él deja la app siempre "ocupada" y las pruebas con Espresso y uiautomator no terminan.
  - Elegir una opción o un color produce un rebote corto (`kiraSelectBounce`), solo cuando cambia la selección.
  - Las filas de las listas entran escalonadas (`KiraEntrance`, con `key` por id).
  - Entre pestañas, fundido; hacia una pantalla interior, deslizamiento corto desde la derecha, y al volver, al
    revés.
  - Con "Siempre desactivadas" o con el movimiento reducido del sistema, nada se mueve: `kiraBoil` no añade
    capa, el rebote no se ejecuta y las transiciones son `None`. Lo comprueba `MotionUiTest`.
- **Consecuencias:** solo cambia la apariencia; no toca datos, esquema, firma ni protecciones. El movimiento
  constante gasta algo de batería mientras la pantalla está a la vista. Las capturas de referencia se graban con
  el movimiento apagado. Se puede deshacer quitando los modificadores. Alternativas descartadas: redibujar cada
  adorno en tres variantes (más código por adorno) y deslizar también entre pestañas (las pestañas no tienen
  dirección).

## ADR-023 · Menos permisos: fusión autónoma con todo en verde y recuentos de iOS sin etiqueta

- **Contexto:** el 14 de diciembre de 2026 el autor pidió que Claude le pida menos permisos de trámite. Aprobó
  por tarjeta de decisión la propuesta concreta: fusionar sin preguntar cuando todo está en verde, ajustar los
  recuentos de iOS sin etiqueta, y seguir preguntando por lo delicado.
- **Decisión:**
  - Claude fusiona con squash and merge, sin preguntar, solo si se cumplen todas las condiciones de
    `DEV_PROTOCOL.md` §4.5: fase con carta aprobada; `android.yml`, `multiplatform.yml`, `release-check.yml`,
    `guards.yml` y la prueba del simulador de iOS en verde en el último commit; ningún cambio sensible (G2 pasa
    sin etiqueta); revisión independiente resuelta; ninguna parada ni pregunta abierta; sin conflictos. Después
    comprueba `main` y avisa al autor.
  - Un cambio de `multiplatform.yml` que solo sube o mantiene los recuentos de la línea `KIRA_EXPECTED_IOS_TESTS`
    deja de ser sensible. `guards.py` lo comprueba: el archivo de la base con solo esa línea sustituida debe ser
    idéntico al nuevo, con los mismos módulos y ningún recuento menor (son mínimos). Bajar uno sigue necesitando
    la etiqueta.
  - Siguen necesitando al autor: iniciar una fase, las decisiones de diseño, todo lo de §4.3 (firma, secretos,
    esquema y migraciones, rutas, protecciones, ADR anteriores) y la fusión de los PR que lo contienen. Lo
    prohibido siempre sigue prohibido.
- **Consecuencias:** el autor deja de aprobar fusiones rutinarias y etiquetas de recuentos; se entera después,
  con el resultado de `main`. El riesgo es que un error que pasa todas las pruebas llegue a `main` sin una mirada
  del autor; lo limitan la revisión independiente, las guardas y que nada de lo fusionado así toca datos, firma ni
  protecciones. Se puede deshacer con otro PR que restaure las reglas. El vigilante local sigue preguntando al
  fusionar. Alternativas descartadas: fusión autónoma también con cambios sensibles (el autor perdería el control
  de lo delicado) y quitar la etiqueta para todos los cambios de `multiplatform.yml` (dejaría sin guarda los
  pasos de la CI de iOS).

## ADR-024 · Dirección visual "Organic Editorial Experience": paleta y fondo

- **Contexto:** el 14 de diciembre de 2026 el autor aprobó una nueva dirección visual a partir de su documento
  de referencia (carta 2D, V1 a V5): más color, fondo con profundidad y tarjetas orgánicas, con la misma
  tipografía.
- **Decisión:**
  - Paleta de la referencia: oscuro `#0B0B0B`, crema `#F4E9DB`, oliva `#6B7A3F`, mora `#3A1532` y cereza
    `#8E1B1B`. El amarillo y el ámbar dejan de ser colores de la interfaz (V2).
  - Variantes accesibles de los mismos tonos, solo donde un color lleva texto o un trazo fino: oliva honda
    `#5F6D38` bajo texto crema (4,7:1), oliva clara `#A3B068` y cereza clara `#E87878` como texto sobre los
    fondos oscuros, y mora clara `#C77BB7` para trazos.
  - Roles nuevos en `KiraColors`: `accentContainer` y `onAccentContainer` (rellenos: botón principal, opción
    elegida, día elegido), `accentSoft` y las superficies de color `surfaceMora`, `surfaceOliva`,
    `surfaceCereza` y `surfaceCrema`. `onAccent` se retira.
  - Fondo con profundidad (`kiraBackdrop`): luz mora desde arriba a la derecha y un brillo oliva abajo a la
    izquierda, estático.
  - Los seis colores de etiqueta de asignaturas y proyectos (`KiraSwatch`) no cambian: son elección del usuario
    y se guardan por nombre.
  - `KiraContrastTest` comprueba que cada texto cumple 4,5:1 y cada trazo 3:1 sobre cada fondo, incluido el punto
    más claro del brillo.
- **Consecuencias:** solo cambia la apariencia; no toca datos, esquema, firma ni protecciones. Las capturas de
  referencia se regraban. Se puede deshacer volviendo a los valores anteriores de `Color.kt`. Alternativas
  descartadas: usar los tonos de la referencia tal cual para el texto (oliva 3,9:1 y cereza 2,2:1 no se leen bien)
  y conservar el amarillo como acento (el autor eligió retirarlo).
## ADR-025 · Dirección visual "Organic Editorial Experience": piezas, Inicio y color por espacio

- **Contexto:** el ADR-024 fijó la paleta y el fondo de la Fase 2D. Las etapas 2 a 4 añadieron piezas y una
  estructura de Inicio que también son decisiones de diseño duraderas.
- **Decisión:**
  - Piezas propias en `core/designsystem`: tarjeta orgánica (radios 32/14 y luz suave arriba), cabecera
    editorial, tarjetas de espacio, agenda y resumen del día, y escultura dibujada en código (V4), siempre
    quieta. `KiraPanel` adopta los mismos radios.
  - Inicio vuelve a mostrar "Tus espacios" como cuatro tarjetas de color (V3, sustituye a D2 de la 2C).
  - Cada espacio tiene un color fijo, el mismo en su tarjeta de Inicio y en la escultura de la cabecera de su
    pantalla: Academic crema, Personal mora, Projects oliva, Ideas cereza.
  - La barra inferior flota y marca la pestaña elegida con un círculo oliva y una luz suave detrás.
  - Las tarjetas oliva usan un oliva más hondo (`#48532A`) y el texto secundario de las tarjetas va al 90 %,
    para que todo texto cumpla 4,5:1 también en la parte iluminada (`KiraContrastTest`).
- **Consecuencias:** solo cambia la apariencia; no hay cambios de datos, de almacenamiento ni de firma. Se
  deshace volviendo a las piezas anteriores. Alternativas descartadas: esculturas como imágenes (más peso y
  sin adaptarse al color) y esculturas animadas (rompen la espera de las pruebas y distraen).

## ADR-026 · Hoja de ruta de las Fases 3 a 9 con una sola aprobación

- **Contexto:** el 15 de diciembre de 2026 el autor pidió que Claude se hiciera cargo "de todo, sin consultas
  mías de nada" hasta la versión final, y eligió en una tarjeta preparar una hoja de ruta que aprueba una sola
  vez. La especificación original de las Fases 3 a 9 sigue sin recuperarse.
- **Decisión:** `docs/ROADMAP.md` describe las Fases 3 a 9 como propuesta de Claude. Su aprobación por el autor
  (con la etiqueta `sensible-autorizado` en el PR, porque cambia `CLAUDE.md` y `DEV_PROTOCOL.md`) hace de
  aprobación de cada carta de esas fases, mientras la carta no salga de su alcance. No cambia nada más: los
  cambios sensibles de §4.3 (esquema, migraciones, rutas de almacenamiento, firma, protecciones) siguen
  necesitando la etiqueta del autor en cada PR, y la fusión sigue §4.5.
- **Consecuencias:** el autor solo interviene para poner etiquetas en los PR sensibles (el esquema de cada fase
  con datos nuevos) y en las paradas de §5. El riesgo es que la app se aleje de la idea original del autor; se
  mitiga con capturas en cada fase y con la regla de detenerse si aparece el documento maestro. Se deshace
  retirando la hoja con otro ADR. Alternativa descartada: pedir una carta aprobada por fase (lo que el autor
  quería evitar).
