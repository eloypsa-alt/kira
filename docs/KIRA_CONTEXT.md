# KIRA · Contexto del proyecto

> **Qué es:** el documento de contexto que permite a una conversación nueva entender KIRA sin el historial de
> otras conversaciones. Lo leen Claude Code (ver `CLAUDE.md`), Memo y el autor.
> **Auditoría:** 11 de diciembre de 2026, sobre `main` en `e6ca40a` ("Fase 2A-bis: base Kotlin Multiplatform (#4)").
> **Última actualización:** 11 de diciembre de 2026, en el PR del protocolo de desarrollo autónomo supervisado
> (ADR-018, [`DEV_PROTOCOL.md`](DEV_PROTOCOL.md)), sobre `main` en `ef1055a` (PR 5 fusionado).
>
> Regla de lectura: lo que aparece aquí como **aprobado** tiene evidencia en el repositorio, en un PR fusionado o
> en un documento de planificación marcado como aprobado. Lo que no tiene evidencia aparece como **pendiente**,
> **propuesta no autorizada** o **información que falta**. Este documento no sustituye a `docs/DECISIONS.md`
> (ADR), que sigue siendo la fuente de verdad técnica. Si hay contradicción, manda el ADR y el código de `main`.

---

## 0. Fuentes revisadas y límites de esta auditoría

| Fuente | Revisada | Notas |
| --- | --- | --- |
| Repositorio `eloypsa-alt/kira` (público desde el 12 dic 2026 por decisión del autor, para tener minutos de CI ilimitados; volverá a ser privado al terminar el proyecto; como GitHub bloquea `pull_request_target` por defecto en los repositorios públicos desde el 2 dic 2026, el autor creó la política de Actions `guardas` (activa, limitada a `.github/workflows/guards.yml`, con todos los eventos permitidos, `pull_request_target` incluido) para que la guarda de los PR siga funcionando), rama `main` y ramas remotas | Sí | Código, `README.md`, `docs/DECISIONS.md` (ADR-001 a ADR-026), `docs/SIGNING.md`, `docs/BACKUP_FORMAT.md`, workflows |
| PR 1 a PR 4 (descripción, comentarios, revisiones, quién fusionó) | Sí | Ninguno tiene comentarios ni revisiones en GitHub |
| Ejecuciones de GitHub Actions y sus logs | Sí | Huella de firma y resultados |
| Claude Docs: "KIRA · Revisión técnica del PR 1 (Fase 1)" | Sí | 10 dic 2026 |
| Claude Docs: "KIRA · Plan de la Fase 2" | Sí | 10 dic 2026, aprobado (citado como "Plan aprobado" en el PR 3) |
| Claude Docs: "KIRA: diagnóstico multiplataforma del PR 3" | Sí | 10 dic 2026 |
| Claude Docs: "KIRA: plan técnico del PR 2A-bis" | Sí | 11 dic 2026, aprobado |
| Claude Docs: "KIRA: propuesta técnica de la Fase 2A-ter (interfaz compartida)" | Sí | 11 dic 2026, aprobada solo como planificación |
| Google Drive | Sí (búsqueda) | No contiene el documento maestro |
| **Conversaciones anteriores (chat)** | **No** | La auditoría no tuvo acceso a ellas. Solo se conoce lo que quedó escrito en las fuentes de arriba |
| **Documento maestro de KIRA** | **No encontrado** | Se cita en el ADR-016 y en los planes (secciones 14 y 19, "15 entidades", regla "aplicación Android nativa") |
| **Revisiones de Memo (ChatGPT)** | **No disponibles** | No hay rastro escrito. A partir de ahora se registran en [`MEMO_REVIEWS.md`](MEMO_REVIEWS.md) |
| Memoria o instrucciones de proyecto previas | No encontradas | El repositorio no tenía `CLAUDE.md` antes de este documento |

---

## 1. Objetivo y visión general

- **KIRA** es una aplicación de organización integral: estudio, vida cotidiana, proyectos, ideas, notas,
  archivos, calendario y planificación en un único workspace.
- Lema: **"Keep. Guarda. Anote."** · *Everything has a place.*
- Estilo **editorial**, **almacenamiento local** y funcionamiento **sin conexión** desde el primer arranque.
- Plataformas: **Android** (hoy existe como APK firmado que genera la CI en el artefacto `KIRA-apk`; no es una
  publicación en una tienda de aplicaciones) e **iOS 18 o posterior** (prevista; hoy solo el dominio y los datos
  se compilan y prueban en el simulador). Ver ADR-016.
- Lenguaje: Kotlin. Lógica y persistencia compartidas con Kotlin Multiplatform.
- Proyecto de desarrollo a largo plazo, por fases (1 a 9).
- `applicationId`: `app.kira.android`. `minSdk` 26, `targetSdk` 37, `compileSdk` 37.2.

---

## 2. Identidad visual y experiencia de usuario (aprobado e implementado en la Fase 1)

| Elemento | Decisión | Referencia |
| --- | --- | --- |
| Tema | Un solo tema oscuro. Los componentes usan roles semánticos (`KiraColors`), nunca la paleta directa | ADR-003 |
| Paleta | Desde la Fase 2D, "Organic Editorial Experience": Oscuro `#0B0B0B`, Crema `#F4E9DB`, Oliva `#6B7A3F`, Mora `#3A1532`, Cereza `#8E1B1B`, con variantes accesibles; el amarillo y el ámbar de la Fase 1 quedan solo como colores de etiqueta | ADR-003, ADR-024 |
| Contraste | Todo texto ≥ 4,5:1 y todo trazo ≥ 3:1 sobre cada fondo y tarjeta, comprobado en `KiraContrastTest` | ADR-024 |
| Tipografía | Manrope variable empaquetada (SIL OFL 1.1), sin fuentes descargables. ExtraBold para titulares, SemiBold para subtítulos, Regular para contenido | ADR-005 |
| Componentes | Todos propios: `KiraText`, `KiraHeadline`, `KiraMicrotext`, `KiraButton`, `KiraIconButton`, `KiraPanel`, `KiraSectionHeader`, `KiraListRow`, `KiraTopBar`, `KiraBottomBar`, `KiraEmptyState`, `KiraTag`, `KiraEntrance`. Material 3 solo por dentro (ripple y `ModalNavigationDrawer`) | ADR-004 |
| Formas | Asimétricas (radios grandes en esquinas opuestas). Sin sombras ni elevación | ADR-004 |
| Ilustraciones e iconos | Dibujados en código con `Canvas`: estrellas, corazones, espirales, manchas orgánicas, subrayado a mano, set `KiraGlyph`. Decorativos para accesibilidad | ADR-006 |
| Navegación | Barra inferior con 5 pestañas: **Inicio, Keep, Calendar, Plan, Núcleo** (una pila por pestaña). Cajón lateral con 4 espacios (**Academic, Personal, Projects, Ideas**) y 4 herramientas (**Inbox, Alert, Focus, Progress**). Rutas tipadas `@Serializable` | ADR-007 |
| Datos ficticios | Prohibidos. Lo que depende de datos muestra un estado vacío diseñado. No hay botones decorativos: todo lo pulsable navega | ADR-008 |
| Movimiento | Centralizado en `KiraMotion`, respeta "Quitar animaciones" del sistema en Android y "Reducir movimiento" en iOS (`rememberSystemAnimationsEnabled` en `:shared`, se relee al volver a primer plano). La preferencia propia (`AnimationMode`: Sistema / Activado / Desactivado) se almacena en DataStore desde la 2A. En el 2B-1 (PR 12) se elige en la pantalla **Ajustes** (menú lateral) y `rememberKiraMotion` la aplica en toda la app: la elección del usuario gana al sistema | ADR-009, plan de la Fase 2 |
| Idioma de la interfaz | Español (163 textos en Compose Resources, `shared/src/commonMain/composeResources/`) | Código, ADR-019 |

---

## 3. Arquitectura y tecnologías

### 3.1 Módulos actuales (en `main`)

| Módulo | Tipo | Contenido |
| --- | --- | --- |
| `:app` | Aplicación Android (envoltorio) | `KiraApplication`, `MainActivity`, iconos, R8, firma, capturas de referencia |
| `:shared` | Kotlin Multiplatform + Compose Multiplatform | Contenedor de dependencias, navegación, armazón, Inicio, secciones, 163 textos (Compose Resources), `MainViewController()` para iOS |
| `iosApp/` | App iOS (SwiftUI, iOS 18.0) | Aloja la interfaz de `:shared`. Sin firma; solo simulador |
| `:core:designsystem` | Kotlin Multiplatform | Tema, componentes, ilustraciones, Manrope (Compose Resources) |
| `:core:domain` | Kotlin Multiplatform (android, iosArm64, iosSimulatorArm64) | Modelos, contratos de repositorio, casos de uso. Todo en `commonMain` |
| `:core:data` | Kotlin Multiplatform | Room 3, DataStore, repositorios, `KiraDataLayer`. `androidMain`/`iosMain` solo eligen driver y rutas |

Flujo de dependencias: Application → `AppContainer` → casos de uso → ViewModels → pantallas sin estado
(ADR-011, ADR-015). El contenedor llega a la interfaz por `CompositionLocal` (`LocalAppContainer`).

### 3.2 Versiones (catálogo `gradle/libs.versions.toml`)

Gradle 9.9.3 · AGP 9.5.3 · Kotlin 2.5.0 · KSP 2.3.15 · Room 3.0.3 (`androidx.room3`) · SQLite 2.7.1 ·
DataStore 1.3.0 (`preferences-core`) · Okio 3.17.0 · Coroutines 1.11.0 · kotlinx-datetime 0.8.0 ·
Compose BOM 2026.12.00 · Compose Multiplatform 1.13.0 · Navigation 2.10.2 (JetBrains 2.10.0) · Lifecycle 2.11.1
(JetBrains 2.11.0) · Roborazzi 1.81.0 · kotlinx-serialization 1.13.0 ·
Robolectric 4.18.1 · JDK 21 en CI.

### 3.3 Persistencia

- Room 3 con API de driver. Android: `AndroidSQLiteDriver`, `getDatabasePath("kira.db")`.
  iOS: `BundledSQLiteDriver`, `Library/Application Support/kira.db`.
- DataStore Preferences en código común (`createWithPath`). Android:
  `files/datastore/kira_preferences.preferences_pb`. iOS: `Library/Application Support/kira_preferences.preferences_pb`.
- Esquema v1, `identityHash` `6c8a94bd4d8d4a8e5a24f48b9a41dddf`, exportado en `core/data/schemas/`.
- Entidades actuales: **Workspace** (4 fijos, sembrados en `onCreate` y de forma idempotente en `onOpen`),
  **Semester**, **Subject**, **Project**. Más preferencias (`animationMode`) y consulta de actividad reciente.

---

## 4. Decisiones APROBADAS (con motivo)

| # | Decisión | Motivo | Fuente |
| --- | --- | --- | --- |
| ADR-001 | Toolchain alineado con otro proyecto Android del autor; `minSdk` 26 | Menos riesgo de incompatibilidades; `java.time` y fuentes variables sin desugaring | DECISIONS.md |
| ADR-002 | Módulos separados; el sistema de diseño no conoce navegación ni datos. Futuros `:feature:*` solo cuando el tamaño lo justifique | Separación de responsabilidades | DECISIONS.md |
| ADR-003 | Tema oscuro único con roles semánticos | Identidad negro/amarillo; un tema claro sería otro `KiraColors` | DECISIONS.md |
| ADR-004 | Componentes propios, Material solo por dentro | Identidad propia sin colores por defecto | DECISIONS.md |
| ADR-005 | Manrope empaquetada | Funcionar sin conexión | DECISIONS.md |
| ADR-006 | Ilustraciones e iconos en código | Nitidez, coherencia, sin `material-icons-extended` | DECISIONS.md |
| ADR-007 | Navegación híbrida con Navigation Compose tipada | Espacios y herramientas comparten una sola implementación | DECISIONS.md |
| ADR-008 | Sin datos ficticios ni botones decorativos | Honestidad de la interfaz | DECISIONS.md |
| ADR-009 | Movimiento desactivable | Accesibilidad | DECISIONS.md |
| ADR-010 | Pruebas JVM + Robolectric en cada PR | Calidad continua | DECISIONS.md |
| ADR-011 | Inyección manual de dependencias, sin Hilt | Simplicidad; migrable a Hilt sin tocar clases | DECISIONS.md |
| ADR-012 | KSP solo para Room | Room 2.7+ no admite kapt | DECISIONS.md |
| ADR-013 | Convenciones de Room: UUID en texto, instantes en ms UTC, fechas como día epoch, enums por nombre con respaldo, FK `RESTRICT`, sin migraciones destructivas, esquema versionado con prueba por migración | Integridad y respaldos sin choques de id | DECISIONS.md |
| ADR-014 | Formato de respaldo JSON versionado definido ahora, implementado en la Fase 9 | Que todo lo guardado desde hoy sea respaldable | DECISIONS.md, BACKUP_FORMAT.md |
| ADR-015 | Contenedor por `CompositionLocal` | Pruebas sustituyen el contenedor sin tocar la Application | DECISIONS.md |
| ADR-016 | **Android e iOS 18+ con Kotlin Multiplatform**; interfaz con Compose Multiplatform; Room 3; código común sin APIs de Java. Sustituye la regla "aplicación Android nativa" del documento maestro | Escribir lógica e interfaz una sola vez; Room 2.x en mantenimiento | DECISIONS.md, diagnóstico del PR 3 |
| ADR-017 | Estructura KMP de dominio y datos, alias de tareas verificables, `multiplatform.yml` separado | Que la CI pruebe de verdad los módulos KMP | DECISIONS.md |
| ADR-018 | Protocolo de desarrollo autónomo supervisado: guardas en la CI, etiqueta `sensible-autorizado`, vigilante local, revisor independiente | Que Claude Code avance sin pedir permiso para lo rutinario y nunca en lo sensible | DECISIONS.md, DEV_PROTOCOL.md |
| ADR-019 | Interfaz compartida con Compose Multiplatform en `:shared`; sistema de diseño KMP; app `iosApp` solo para el simulador | Escribir las pantallas una vez para Android e iOS | DECISIONS.md, carta 2A-ter |
| ADR-020 | Pruebas de iOS en macOS solo a mano (`workflow_dispatch`); repositorio público con la política de Actions `guardas` | Ahorrar minutos sin perder la prueba en el simulador antes de cada fusión | DECISIONS.md |
| ADR-023 | Menos permisos: Claude fusiona solo con todo en verde y sin cambios sensibles (DEV_PROTOCOL §4.5); los recuentos de iOS ya no necesitan etiqueta | Petición del autor del 14 de diciembre de 2026 | DECISIONS.md |
| ADR-024 | Dirección visual "Organic Editorial Experience": paleta y fondo | Referencia del autor; contraste AA | DECISIONS.md |
| ADR-025 | Piezas orgánicas, "Tus espacios" en Inicio, color fijo por espacio y barra con luz | Referencia del autor | DECISIONS.md |
| ADR-026 | Hoja de ruta de las Fases 3 a 9 (`ROADMAP.md`) aprobada una sola vez | Petición del autor de no ser consultado | DECISIONS.md |
| Plan F2 | Dividir la Fase 2 en dos PR (2A infraestructura, 2B pantallas) | Revisiones más pequeñas | Plan de la Fase 2 (aprobado) |
| Plan F2 | 4 espacios fijos, sin espacios creados por el usuario; carpetas personalizadas en Núcleo (Fase 4) | Estructura del documento maestro | Plan de la Fase 2, código |
| Plan F2 | Archivar es la acción por defecto; eliminar pide confirmación e indica cuántos elementos afecta | "spec 14" del documento maestro | Plan de la Fase 2 |
| Plan F2 | Criterios de aceptación: los 8 de la sección 19 del documento maestro (introducir, editar, guardar, persistir al cerrar, recuperar, errores y estados vacíos, navegación, identidad visual) | Definición de terminado | Plan de la Fase 2 |
| Firma | Firma estable del APK con GitHub Actions Secrets (PR 2) | Que cada versión se instale encima sin perder datos | SIGNING.md |
| 2A-bis | `multiplatform.yml` separado (Linux + macOS), sin secretos ni APK; iOS en Application Support; interfaz compartida fuera del 2A-bis; PR 3 fusionado antes | Aprobado el 11 dic | Plan técnico 2A-bis |
| 2A-ter | Plan aprobado (D1 a D7, D2 con condiciones) y **carta aprobada el 11 dic** (inicio autorizado). Autorizaciones específicas 1 (`multiplatform.yml`) y 2 (`KiraDataLayer.create(directory)` en iOS) concedidas | Interfaz escrita una vez para Android e iOS | Carta `docs/phases/fase-2a-ter.md`, ADR-019 |

---

## 5. Funcionalidades y módulos

### 5.1 Funcionalidades IMPLEMENTADAS (en `main`)

| Funcionalidad | Estado | Fase |
| --- | --- | --- |
| Estructura Android, sistema de diseño completo, ilustraciones en código | Implementado | 1 |
| Navegación híbrida (5 pestañas + cajón con 4 espacios y 4 herramientas) | Implementado | 1 |
| Inicio con saludo y fecha reales; estados vacíos para agenda, tareas y actividad | Implementado | 1 |
| Portadas editoriales para secciones de fases posteriores (`SectionCatalog`) | Implementado | 1 |
| Animaciones que respetan el ajuste del sistema | Implementado | 1 |
| Firma estable del release; la CI genera el APK firmado como artefacto `KIRA-apk` | Implementado | PR 2 |
| Dominio KMP: modelos, contratos, casos de uso con validaciones (semestres, asignaturas, proyectos, espacios, actividad, preferencias) | Implementado (sin pantallas) | 2A / 2A-bis |
| Datos KMP: Room 3 v1, 4 espacios sembrados, DataStore, repositorios | Implementado (sin pantallas) | 2A / 2A-bis |
| Contenedor de dependencias y `HomeViewModel` | Implementado | 2A |
| Almacenamiento iOS probado en el simulador | Implementado | 2A-bis |
| Interfaz compartida (`:shared`, Compose Multiplatform) y app iOS mínima abierta en el simulador | Implementado en el PR 10 (pendiente de fusión) | 2A-ter |

**Importante:** hoy ninguna pantalla escribe en la base de datos. No hay datos de usuarios.

### 5.2 Funcionalidades PENDIENTES (planificadas por fases)

| Fase | Contenido | Estado |
| --- | --- | --- |
| 2A-ter | Interfaz compartida con Compose Multiplatform, módulo `:shared`, app iOS mínima (`iosApp/`) | Implementada en el PR 10; **pendiente de que el autor autorice la fusión** |
| 2B | Ajustes (control en la interfaz de la preferencia de animaciones, que ya se guarda en DataStore); Academic (semestres y asignaturas: crear, editar, archivar, eliminar, restaurar); Projects (crear, editar, estado, archivar, eliminar, filtrar); Personal e Ideas con sus proyectos; Inicio con actividad reciente real. Pantallas escritas una vez en el módulo común | Pendiente, después de la 2A-ter |
| 3 | Keep y editor enriquecido (notas y etiquetas) | Pendiente · especificación por recuperar |
| 4 | Núcleo y gestor documental (archivos, carpetas personalizadas) | Pendiente · especificación por recuperar |
| 5 | Calendar (eventos) | Pendiente · especificación por recuperar |
| 6 | Plan e Inbox (tareas) | Pendiente · especificación por recuperar |
| 7 | Alert y notificaciones | Pendiente · especificación por recuperar |
| 8 | Focus y Progress | Pendiente · especificación por recuperar |
| 9 | Animaciones, sonidos, optimización y pruebas; exportación/importación de respaldos (formato ya definido, ADR-014) | Pendiente · especificación por recuperar |

**Especificación funcional de las Fases 3 a 9: pendiente de recuperar.** La tabla solo recoge el nombre de cada
fase según el `README.md` y las menciones de los planes (por ejemplo, "notas y etiquetas (Fase 3), archivos
(Fase 4), eventos (Fase 5), tareas e Inbox (Fase 6)" en el plan de la Fase 2). El detalle original está en el
documento maestro, que **no está disponible** (ver §11). En su lugar rige la hoja de ruta [`ROADMAP.md`](ROADMAP.md) (ADR-026),
propuesta de Claude aprobada por el autor; si el documento maestro aparece, se comparan antes de seguir.

---

## 6. Fase 2A-ter: decisiones aprobadas

Aprobado como planificación el 11 dic; la carta, aprobada el mismo día, autorizó la implementación:

- **D1:** módulo nuevo `:shared` (KMP) con contenedor, navegación, armazón, pantallas y ViewModels. `:app` queda
  como envoltorio Android (conserva `applicationId`, firma, `MainActivity`, `KiraApplication`).
- **D2 (con condiciones):** se mantiene la barra inferior Compose compartida. La arquitectura deja preparada una
  barra SwiftUI nativa posterior (`KiraShellState`, `showBottomBar`) sin rehacer pantallas. ADR-016 no cambia.
- **D3:** Navigation Compose tipada con el artefacto multiplataforma de JetBrains. Sin Navigation 3.
- **D4:** proyecto Xcode en `iosApp/`, iOS 18.0 mínimo, compilado sin firmar en CI.
- **D5:** los 76 textos y Manrope pasan a Compose Resources. Sin traducciones nuevas.
- **D6:** Roborazzi solo en Android (`:app`). Las capturas de iOS son una comprobación aparte en el simulador.
- **D7:** `release-check.yml` nuevo, sin secretos; no toca `android.yml` ni la firma; solo compila el release,
  lo instala en emulador y lo recorre; se ejecuta solo si cambian `app/`, `shared/`, `core/`, `gradle/` o el
  propio workflow.
- Condiciones extra: pruebas de equivalencia `java.time` → `kotlinx-datetime` con reloj y zona controlados; la
  etapa 1 debe demostrar `runComposeUiTest` con Robolectric antes de mover pantallas; los objetivos de 48 pruebas
  en Linux y 30 en iOS no cuentan hasta que la CI los demuestre.
- Etapas: 0 referencias (capturas, línea base de dependencias, `check_apk.py`, `release-check.yml`) ·
  1 sistema de diseño KMP · 2 fecha y hora comunes · 3 módulo `:shared` · 4 app iOS · 5 documentación (ADR-019;
  la propuesta lo llamaba ADR-018, número que pasó al protocolo de desarrollo).
- **Estado:** carta aprobada el 11 de diciembre (20:33 UTC) e implementada en el PR 10 (etapas 0 a 5, detalle y
  recuentos en la carta). Falta la autorización del autor para fusionarlo.

---

## 7. Estado de los Pull Requests (verificado por API el 11 dic 2026, en la última actualización)

| PR | Título | Rama | Estado | Fusionado por | Fecha (UTC) |
| --- | --- | --- | --- | --- | --- |
| #1 | Fase 1: estructura Android, identidad visual y navegación | `fase-1/estructura-identidad-navegacion` | Fusionado | eloypsa-alt | 2026-12-10 06:11 |
| #2 | Firma estable del APK con GitHub Actions Secrets | `ci/firma-estable` | Fusionado | eloypsa-alt | 2026-12-10 07:18 |
| #3 | Fase 2A: infraestructura de datos local | `fase-2/datos-locales-espacios` | Fusionado | eloypsa-alt | 2026-12-11 11:02 |
| #4 | Fase 2A-bis: base Kotlin Multiplatform | `fase-2/multiplataforma` | **Fusionado** | eloypsa-alt | **2026-12-11 15:35** |
| #5 | Documentación: contexto del proyecto, instrucciones y registro de revisiones | `docs/contexto-proyecto` | **Fusionado** (Squash and merge, `ef1055a`, autorizado por el autor) | eloypsa-alt | **2026-12-11 16:51** |
| #6 | Protocolo de desarrollo autónomo supervisado | `ci/protocolo-autonomo` | **Fusionado** (Squash and merge, `99607cb`, etiqueta `sensible-autorizado`) | eloypsa-alt | **2026-12-11 17:34** |
| #7 | Vigilante local, etapa 1 | `ci/vigilante-etapa-1` | **Fusionado** (Squash and merge, `3adf3b3`, etiqueta `sensible-autorizado`) | eloypsa-alt | **2026-12-11 19:28** |
| #8 | Vigilante local, etapa 2 (centinelas) | `ci/vigilante-etapa-2` | **Fusionado** (Squash and merge, `25b77a1`, etiqueta `sensible-autorizado`) | eloypsa-alt | **2026-12-11 19:45** |
| #9 | Vigilante local, etapa 3 (preventivo) | `ci/vigilante-etapa-3` | **Fusionado** (Squash and merge, `a542eb8`, etiqueta `sensible-autorizado`) | eloypsa-alt | **2026-12-11 20:14** |
| #10 | Fase 2A-ter: interfaz compartida (Compose Multiplatform) | `fase-2/interfaz-compartida` | **Abierto** en esta actualización (etiqueta `sensible-autorizado`) | — | — |

- Esta tabla describe el estado en la fecha de la última actualización. El PR que contiene este documento no
  puede registrar su propia fusión: si el PR 5 se fusiona, el siguiente PR que actualice este documento
  sustituye su fila por la fecha y quién lo fusionó. Para el estado actual, consulta la API (ver `CLAUDE.md`).
- **PR 4:** fusionado el 11 de diciembre de 2026 a las 15:35 UTC por la cuenta `eloypsa-alt` (dato de la API de
  GitHub). Fue un Squash and merge: los 6 commits del PR quedaron en `main` como un único commit, `e6ca40a`.
  El autor confirmó después, durante la revisión del PR 5, que autorizó esa fusión. No había constancia escrita
  previa de la autorización: la confirmación es posterior a la fusión. La propuesta de la 2A-ter, escrita antes,
  todavía dice que "el PR 4 todavía no está fusionado"; ese texto quedó desactualizado.
- Ramas remotas que siguen existiendo: las 9 de los PR ya fusionados, `prueba/room3` (experimento de Room 3,
  commit `4a490e7`, no fusionado directamente) y `fase-2/interfaz-compartida` (PR 10, abierto). No hay decisión
  sobre limpiarlas.

---

## 8. CI/CD y firma Android

### 8.1 Workflows

| Workflow | Disparadores | Qué hace |
| --- | --- | --- |
| `android.yml` ("Android CI") | push a `main`, pull_request, manual | Pruebas JVM + Robolectric (`testDebugUnitTest`), lint, APK debug (`KIRA-debug-apk`), comprueba los 4 secretos por nombre, release firmado (artefacto `KIRA-apk`), verifica la firma y muestra la huella SHA-256 en el resumen del run, informes |
| `multiplatform.yml` ("Multiplatform CI") | push a `main`, pull_request, manual | Linux: compila dominio, datos, diseño y `:shared` (y sus pruebas) para iOS. macOS 15 arm64 (solo a mano, `workflow_dispatch`, ADR-020), Xcode 16.4, iPhone 16 con iOS 18.6: `iosSimulatorArm64Test`, comprueba el recuento, publica `ios-test-reports`; compila `iosApp` sin firmar, la abre en el simulador, comprueba que sigue abierta a los 10 segundos y publica la captura (`ios-screens`). Sin secretos ni APK |
| `release-check.yml` ("Release check", ADR-019) | pull_request y push a `main` que cambien `app/`, `shared/`, `core/`, `gradle/` o sus propios archivos | Release con R8 sin secretos, línea base de dependencias de Android, Manrope y los 163 textos en el APK (`check_apk.py`) y recorrido en un emulador API 35 con una clave desechable (`walk_app.py`). No repite pruebas unitarias ni toca `android.yml` ni la firma. Las capturas de referencia de Roborazzi las verifica `android.yml` |
| `guards.yml` ("Guards", ADR-018) | pull_request (incluidas etiquetas), push a `main`, fin de Android CI en `main` | Guardas G1 (prohibido siempre), G2 (cambios sensibles con la etiqueta `sensible-autorizado`) y G3 (coherencia de Room). En `main`, compara la huella del APK firmado con la esperada carácter a carácter. Sin secretos |

Recuento de pruebas en `main` (CI): **Linux 34** (dominio 9, datos 13, app 12) · **Simulador iOS 16** (dominio 9,
datos 7). En el PR 10 (sin fusionar): **Linux 49** (dominio 9, datos 13, diseño 2, shared 14, app 11) ·
**Simulador iOS 31** (dominio 9, datos 7, diseño 2, shared 13). Los alias `testDebugUnitTest` y `lintDebug` de los módulos KMP fallan si se ejecutan menos pruebas de
las esperadas o si no hay informe de lint (`buildSrc/src/main/kotlin/KiraCiAliases.kt`, scripts en `.github/scripts/`).

Estado de la CI en `main` en el momento del PR 4 (`e6ca40a`; `main` está hoy en `12186dd`, PR 11 fusionado), comprobado en los logs y en el artefacto `reports`: Android CI **en verde**
(`:core:domain` 9, `:core:data` 13, `:app` 12) y Multiplatform CI **en verde** (simulador: `core/domain` 9,
`core/data` 7, total 16; Xcode 16.4, iPhone 16, iOS 18.6). Todas las ejecuciones anteriores de `main` también
estaban en verde. Desde ADR-020, un push a `main` ya no ejecuta el simulador: su recuento procede de la última
ejecución manual.

### 8.2 Firma

- Clave `kira-release.jks` (PKCS12, RSA 4096, alias `kira`). **Nunca en el repositorio** (`.gitignore` excluye
  `*.jks`, `*.keystore`, `*.apk`, `*.aab`).
- Secretos de GitHub Actions: `KIRA_SIGNING_KEYSTORE_BASE64`, `KIRA_SIGNING_STORE_PASSWORD`,
  `KIRA_SIGNING_KEY_PASSWORD`, `KIRA_SIGNING_KEY_ALIAS`.
- La clave se decodifica en `$RUNNER_TEMP` y se borra al terminar (`trap`). Si falta un secreto, el release se
  compila sin firmar solo para verificar R8 y no se genera el artefacto `KIRA-apk`.
- **Huella SHA-256 del certificado** (pública, debe ser idéntica siempre):
  `d4ef3a95c9c8860e49a3a0356245564b45620cd3b063607c0219bcb745f77fcd`
  (verificada en las ejecuciones del 10 y del 11 de diciembre, incluida la de `main` en `e6ca40a`).
- Copias de seguridad: existe una copia de seguridad cifrada de la clave fuera del repositorio. `SIGNING.md`
  menciona además el gestor de contraseñas y una copia sin conexión, que la auditoría no pudo verificar.
- `versionCode` 1 y `versionName` "0.1.0-fase1" no han cambiado desde la Fase 1. No hay política de versionado
  definida (ver §11).

---

## 9. Restricciones técnicas que NO se deben romper

1. **Firma:** no cambiar `signingConfigs`, `applicationId` (`app.kira.android`), la clave, los secretos ni
   `android.yml` sin autorización explícita. La huella debe seguir siendo `d4ef3a95…7fcd`.
2. **Datos (prohibición absoluta, ni siquiera con autorización):** nunca `fallbackToDestructiveMigration`,
   `allowDataLossOnRecovery` ni ninguna opción que borre o recree datos. Cada cambio de esquema lleva versión
   nueva exportada en `core/data/schemas/`, migración y prueba de que los datos sobreviven. Un esquema ya
   publicado (v1 y su `identityHash`) no se modifica (ADR-013, ADR-017).
3. **Rutas de datos en Android** (`kira.db`, `files/datastore/kira_preferences.preferences_pb`) no cambian.
4. **Convenciones de almacenamiento** de ADR-013 (UUID texto, ms UTC, día epoch, enums por nombre, FK `RESTRICT`).
5. **Código común sin APIs de Java/Android:** `kotlin.time`, `kotlinx-datetime`, `kotlin.uuid`.
6. **Inyección manual** (sin Hilt) y **KSP solo para Room**.
7. **Identidad visual:** componentes propios, colores solo por roles de `KiraColors`, Manrope local, tema oscuro
   único, sin sombras.
8. **Sin datos ficticios ni botones decorativos.**
9. **Funciona sin conexión.** Sin sincronización en la nube (excluida expresamente).
10. **Movimiento siempre desactivable.**
11. **R8:** las rutas serializables dependen del paquete `app.kira.android.**` y de `@KeepForR8` (`androidx.annotation.Keep` en Android) en `WorkspaceKind` y `ToolKind`; `:shared` publica esas reglas como reglas de consumo.
12. **Pruebas:** el recuento real de la CI es la evidencia, no el color verde. No reducir las pruebas existentes.
13. **Honestidad sobre iOS:** pasar pruebas en el simulador no equivale a compatibilidad completa con iOS ni a
    funcionar en un iPhone físico.
14. **Versiones mínimas:** Android API 26, iOS 18.0.
15. **Sin secretos en el repositorio.**

---

## 10. Forma de trabajo y responsabilidades

### 10.1 Roles (definidos por el autor el 11 dic 2026)

| Rol | Responsabilidades |
| --- | --- |
| **Autor** | Toma las decisiones y autoriza los cambios. Es quien fusiona los PR (los 4 PR constan fusionados por la cuenta `eloypsa-alt`) |
| **Claude Code** | Programación, cambios en el repositorio, pruebas, commits y Pull Requests. Prepara planes, diagnósticos y propuestas |
| **Memo (ChatGPT)** | Revisiones independientes, análisis de propuestas, detección de problemas. Registro en [`MEMO_REVIEWS.md`](MEMO_REVIEWS.md) |

Claude Code **no** fusiona PR, **no** inicia fases nuevas y **no** ejecuta acciones irreversibles sin
autorización explícita del autor.

Desde el 11 de diciembre de 2026 rige el **protocolo de desarrollo autónomo supervisado**
([`DEV_PROTOCOL.md`](DEV_PROTOCOL.md), ADR-018): iniciar una fase se autoriza aprobando su carta
(`docs/phases/`), y dentro de ella Claude Code trabaja por etapas sin pedir permiso para lo rutinario. Siguen
necesitando autorización expresa la fusión en `main` y los cambios sensibles (firma, secretos, esquema,
migraciones, rutas de almacenamiento, protecciones y ADR anteriores), que se marcan con la etiqueta
`sensible-autorizado`. Un subagente de solo lectura revisa cada PR antes de marcarlo como listo.

### 10.2 Método observado en el historial (evidencia en PR y documentos)

1. Antes de programar, Claude Code entrega un **plan técnico** (documento) con decisiones a aprobar.
2. El autor aprueba (a veces con condiciones). Solo entonces se crea la rama.
3. Ramas por fase: `fase-N/<tema>`, `ci/<tema>`, `prueba/<tema>`.
4. **Un commit por paso**, con la CI en verde antes de pasar al siguiente. Mensajes en español:
   "Fase 2A · paso 3: …", "Fase 2A · ajuste 1: …".
5. Cada informe da **recuentos reales de pruebas** sacados de la CI.
6. Cada decisión de arquitectura se registra como **ADR** en `docs/DECISIONS.md` y se actualiza el `README.md`.
7. La descripción del PR enlaza el plan aprobado y marca cada paso con su casilla.
8. Fusionar un PR y empezar la fase siguiente son **autorizaciones separadas**. Con el protocolo, empezar una
   fase equivale a aprobar su carta.
9. Documentación y comunicación en español.

---

## 11. Información que falta (no inventada)

| # | Qué falta | Por qué importa |
| --- | --- | --- |
| 1 | **Documento maestro de KIRA** (especificación original: secciones 14 y 19, las 15 entidades, regla "Android nativa") | Contiene la especificación funcional original de las Fases 3 a 9, que queda **pendiente de recuperar**, y los criterios de aceptación. Propuesta: añadirlo a `docs/` o a la base de conocimiento del proyecto |
| 2 | Contenido de las conversaciones anteriores | Solo se conoce lo que quedó en el repositorio y en los documentos |
| 3 | Las 11 entidades restantes del modelo de datos (notas, etiquetas, archivos, eventos, tareas…) | Diseño de las fases siguientes |
| 4 | Revisiones anteriores de Memo | No hay rastro escrito. Las nuevas se registran en [`MEMO_REVIEWS.md`](MEMO_REVIEWS.md) |
| 5 | Autorización de la fusión del PR 4 | **Resuelto:** el autor confirmó después que autorizó el Squash and merge (§7). No existía constancia escrita previa |
| 6 | Política de versionado (`versionCode` / `versionName`) | Sigue en 1 / "0.1.0-fase1" |
| 7 | Canal de distribución de Android (APK directo, Play Store…) e iOS (cuenta Apple Developer Program) | Afecta firma y publicación |
| 8 | Limpieza de ramas ya fusionadas y de `prueba/room3` | Mantenimiento |
| 9 | Copias de la clave en el gestor de contraseñas y sin conexión (`SIGNING.md`) | Solo se verificó que existe una copia de seguridad cifrada |

---

## 12. Decisiones PENDIENTES

| Tema | Situación | Fuente |
| --- | --- | --- |
| Fusionar el PR 10 (Fase 2A-ter) | Implementado; espera la autorización del autor | Carta 2A-ter |
| Identificador definitivo, firma y distribución de la app iOS | `app.kira.ios.dev` es provisional, solo para el simulador | ADR-019 |
| Menú lateral sin la estrella pequeña junto a "KIRA" ni los separadores amarillos de las secciones (pedido del autor el 11 dic) | Hecho en el 2B-1 (PR 12, fusionado) | Carta 2B |
| Ideas de diseño del autor: iconos animados con estilo de dibujo 2D (trazo a mano con movimientos leves) y apagar alarmas deslizando con una burbuja que suena | Anotadas como propuesta para la Fase 7 o una fase de diseño posterior; fuera de la 2A-ter | Carta 2A-ter |
| Barra SwiftUI nativa con Liquid Glass y paso a Xcode 26 | Aplazada a una fase posterior propia (D2) | Propuesta 2A-ter, D2 |
| Reglas de copia de seguridad de Android (`backup_rules.xml` y `data_extraction_rules.xml` siguen vacías) | Sin decidir; prevista para la Fase 2 | Revisión del PR 1, deuda 3 |
| Pruebas instrumentadas en emulador | Prevista "Fase 2 o 9"; `release-check.yml` (PR 10) ya recorre el release en un emulador | Revisión del PR 1, deuda 6; propuesta 2A-ter, D7 |
| Barra inferior con texto al 200 % | Prevista para la Fase 9 | Revisión del PR 1, deuda 7 |
| Comprobación manual de que una actualización firmada conserva los datos | Prevista para el 2B | Plan de la Fase 2; plan técnico 2A-bis |
| Plan detallado del 2B adaptado a la interfaz común | Aprobado el 13 dic (E1 a E5) y recogido en la carta `docs/phases/fase-2b.md` | Plan técnico del 2B |
| Política de versionado, distribución y limpieza de ramas | Sin decidir (§11) | Esta auditoría |
| Prefijo de rama para cambios solo de documentación | Sin decidir. El PR 5 usó `docs/contexto-proyecto`, pero `docs/` no es una convención aprobada | Revisión técnica del PR 5 (H2) |

---

## 13. Propuestas todavía NO autorizadas (no implementar)

- Iconos animados con estilo de dibujo 2D, como un trazo a mano con movimientos leves, y apagar alarmas o notificaciones deslizando el dedo, con animación y sonido de burbuja (ideas
  del autor del 11 dic; propuesta para la Fase 7 o una fase de diseño posterior, como efecto propio de KIRA).
- Barra de pestañas SwiftUI nativa / Liquid Glass / Xcode 26 (ADR-016; aplazada por D2 de la propuesta 2A-ter).
- Firma, aprovisionamiento, TestFlight o App Store para iOS; pruebas en iPhone físico (propuesta 2A-ter, fuera
  del alcance; ADR-016, requisitos externos).
- Renombrar los paquetes `app.kira.android.*` (propuesta 2A-ter, fuera del alcance).
- Migrar a Hilt (posible según ADR-011, no decidido).
- Módulos `:feature:*` (ADR-002: solo "cuando su tamaño lo justifique").
- Tema claro o de alto contraste (posible según ADR-003, no decidido).
- Navigation 3 (descartada en la propuesta 2A-ter, D3).
- Sincronización en la nube (excluida expresamente en el plan técnico 2A-bis y en la propuesta 2A-ter).

---

## 14. Estado actual del proyecto (resumen)

- **Fase 1:** terminada.
- **Pull Requests:** PR 1 a PR 14, PR 16 y PR 18 fusionados; PR 15 (documentación) y PR 17 (2D-1) abiertos en esta actualización.
- **Fase 2:** en curso. 2A (PR 3), 2A-bis (PR 4) y 2A-ter (PR 10) **fusionadas**. 2B con carta aprobada el 13 dic:
  2B-1 (componentes de formulario, menú lateral, Ajustes y bocetos animados en los diálogos) fusionado (PR 12);
  2B-2 (Academic, Projects, Personal, Ideas e Inicio con datos reales, ADR-021) fusionado (PR 14). Capturas de referencia regrabadas a mano con `screenshots.yml` (PR 13).
  2C-1 (Inicio más limpio, movimiento y secciones por llegar) fusionado (PR 16), sin la prueba de iOS por falta de
  máquinas macOS en GitHub, con autorización del autor. 2D (nueva dirección visual, ADR-024 y ADR-025) con carta
  aprobada el 14 dic: 2D-1 en el PR 17; 2D-2 (Perfil y Ajustes) pendiente.
- **Forma de trabajo:** protocolo de desarrollo autónomo supervisado (ADR-018), vigente desde el PR 6. Vigilante local
  en modo preventivo, en periodo de prueba durante la 2A-ter (etapa 4 de su activación, `DEV_PROTOCOL.md` §9).
- **Próximo paso posible:** fusionar el PR 17 (2D-1) y empezar la 2D-2 (Perfil y Ajustes), que espera el prototipo
  de Ajustes del autor y la autorización de la foto de perfil.
- **Android:** APK firmado generado por la CI (artefacto `KIRA-apk`, no publicado en tiendas) con huella
  estable. Desde el 2B-2, Academic, Projects, Personal, Ideas, Inicio y Ajustes guardan y muestran datos reales.
- **iOS (PR 10):** app mínima que abre la interfaz común en el simulador y 31 pruebas en el simulador. Sin firma ni
  pruebas en un iPhone físico.
- **Fases 3 a 9:** pendientes; su especificación funcional original está por recuperar.

---

## 15. Mantenimiento de este documento

- Se actualiza en cada PR que cambie el estado, los recuentos o las decisiones, y cuando el autor aprueba o
  rechaza algo.
- Cada decisión nueva se añade aquí con su fuente (ADR, PR o documento aprobado) y fecha.
- Si este documento contradice el código o los ADR, se corrige este documento, no el código.

## Documentos de referencia

- Repositorio: [`README.md`](../README.md), [`CLAUDE.md`](../CLAUDE.md), [`DEV_PROTOCOL.md`](DEV_PROTOCOL.md), [`DECISIONS.md`](DECISIONS.md),
  [`SIGNING.md`](SIGNING.md), [`BACKUP_FORMAT.md`](BACKUP_FORMAT.md), [`MEMO_REVIEWS.md`](MEMO_REVIEWS.md)
- Revisión técnica del PR 1: <https://claude.ai/artifact/Y3bzgVvLk1CGMtj6ETKcCf>
- Plan de la Fase 2: <https://claude.ai/artifact/EeK8fmDWwV7DtC4gXz8i8c>
- Diagnóstico multiplataforma del PR 3: <https://claude.ai/artifact/UmB6QKRgT4KeaKjfv8ZpEF>
- Plan técnico del PR 2A-bis: <https://claude.ai/artifact/J1MqtxDq1kbGNjXasGn2Ew>
- Propuesta técnica de la Fase 2A-ter: <https://claude.ai/artifact/5cQSZ1onYgawQ5Gn9oRdvU>
