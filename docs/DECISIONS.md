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
