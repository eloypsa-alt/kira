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
  2. PR 2A-bis, antes del 2B: módulos con el plugin multiplataforma
     (`com.android.kotlin.multiplatform.library`), destinos iOS, `@ConstructedBy` en la base de
     datos, sistema de diseño y textos en Compose Resources, proyecto Xcode y un workflow de macOS
     separado del de Android y de la firma.
  3. PR 2B: las pantallas se escriben una vez, en el módulo de interfaz común.
- **Se mantiene:** ADR-001 a ADR-015, inyección manual (ADR-011), KSP solo para Room (ADR-012), la
  firma estable de Android y su workflow.
- **Requisitos externos para iOS:** compilar necesita macOS (un runner macOS de GitHub Actions) e
  instalar en un iPhone necesita una cuenta del Apple Developer Program.
