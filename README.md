# KIRA

**Keep. Guarda. Anote.** · *Everything has a place.*

KIRA es una aplicación de organización integral para Android e iOS (iOS 18 o posterior),
escrita en Kotlin: estudio, vida cotidiana, proyectos, ideas, notas, archivos, calendario y
planificación en un único workspace, con estilo editorial y almacenamiento local. Hoy se publica
para Android. Dominio, datos e interfaz son Kotlin Multiplatform y Compose Multiplatform (ADR-016,
ADR-017, ADR-019): la misma interfaz funciona en Android y en una app iOS mínima (`iosApp/`), probada
en el simulador de iOS, todavía sin firma ni pruebas en un iPhone físico.

## Estado

| Fase | Contenido | Estado |
| --- | --- | --- |
| 1 | Estructura Android, identidad visual y navegación | Terminada |
| 2 | Base de datos local (Room) y sistema de espacios | **En curso** (2A infraestructura, 2A-bis multiplataforma, 2A-ter interfaz compartida, 2B pantallas, 2C diseño, 2D nueva dirección visual en curso) |
| 3 | Keep y editor enriquecido | Pendiente |
| 4 | Núcleo y gestor documental | Pendiente |
| 5 | Calendar | Pendiente |
| 6 | Plan e Inbox | Pendiente |
| 7 | Alert y notificaciones | Pendiente |
| 8 | Focus y Progress | Pendiente |
| 9 | Animaciones, sonidos, optimización y pruebas | Pendiente |

## Estructura

```
app/                         Envoltorio Android (applicationId app.kira.android): MainActivity, firma, R8,
                             capturas de referencia (Roborazzi, app/screenshots/)
shared/                      Kotlin Multiplatform + Compose Multiplatform: la interfaz común
  navigation/                Rutas tipadas, las 5 pestañas y helpers de navegación
  presentation/shell/        Contenedor: barra superior, cajón lateral, NavHost, barra inferior, KiraShellState
  presentation/home/         Inicio (saludo y fecha reales, estados vacíos)
  presentation/section/      Pantalla editorial para secciones de fases posteriores
  di/                        Contenedor de dependencias (AppContainer) y fábricas de ViewModel
  composeResources/          Los 165 textos de la interfaz
  iosMain/                   MainViewController() para la app iOS
iosApp/                      App iOS mínima (SwiftUI, iOS 18.0) que aloja la interfaz común; sin firma
core/domain/                 Kotlin Multiplatform (commonMain): modelos, contratos de repositorio y casos de uso
core/data/                   Kotlin Multiplatform: Room 3, DataStore y repositorios (KiraDataLayer)
  src/commonMain/            Código compartido por Android e iOS
  src/androidMain/           Driver y rutas de Android
  src/iosMain/               Driver y rutas de iOS (Application Support)
core/data/schemas/           Esquemas exportados de Room, base de las pruebas de migración
core/designsystem/           Sistema de diseño KIRA (Kotlin Multiplatform; Manrope en Compose Resources)
  theme/                     Paleta, Manrope, espaciado, formas, movimiento, KiraTheme
  component/                 Componentes propios: texto, botón, panel, barras, filas, estados vacíos
  illustration/              Ilustraciones dibujadas en código: estrellas, corazones, espirales, manchas, iconos
docs/DECISIONS.md            Decisiones técnicas (ADR)
docs/DEV_PROTOCOL.md         Protocolo de desarrollo autónomo supervisado (ADR-018)
docs/phases/                 Cartas de fase (plantilla en TEMPLATE.md)
licenses/                    Licencias de recursos de terceros (Manrope, SIL OFL 1.1)
```

Las dependencias fluyen Application → AppContainer → casos de uso → ViewModels (ADR-011, ADR-015).
El formato de respaldo está definido en `docs/BACKUP_FORMAT.md`.

## Compilar

Requisitos: JDK 21 y Android SDK con la plataforma 37.

```bash
./gradlew testDebugUnitTest   # pruebas JVM + Robolectric (dominio 9, datos 13, diseño 2, shared 14, app 11)
./gradlew lintDebug           # lint de todos los módulos
./gradlew assembleDebug       # APK de depuración
./gradlew :core:data:compileKotlinIosSimulatorArm64   # compilación iOS (también en Linux)
./gradlew :core:domain:iosSimulatorArm64Test :core:data:iosSimulatorArm64Test \
  :core:designsystem:iosSimulatorArm64Test :shared:iosSimulatorArm64Test   # simulador, solo macOS con Xcode
# App iOS: abrir iosApp/iosApp.xcodeproj en Xcode 16.4 (solo macOS)
```

Cada push y cada pull request se compila en GitHub Actions:

- `android.yml`: pruebas, lint, APK de depuración (`KIRA-debug-apk`) y release firmado (`KIRA-apk`,
  ver `docs/SIGNING.md`).
- `multiplatform.yml`: compilación iOS en Linux; en macOS, solo cuando se lanza a mano (ADR-020), pruebas en el simulador iPhone 16 con
  iOS 18.6 (informes en `ios-test-reports`) y la app `iosApp` compilada sin firmar, abierta en el
  simulador (captura en `ios-screens`).
- `release-check.yml`: release con R8 sin secretos, línea base de dependencias, Manrope y los 165 textos
  dentro del APK y recorrido en un emulador Android.

Las 21 capturas de referencia de Android (`app/screenshots/`, Roborazzi) se comparan píxel a píxel en
`android.yml` (`roborazzi.test.verify=true` en `gradle.properties`). Se graban en la imagen Ubuntu de la
CI con `screenshots.yml`, que se lanza a mano (modo `record` o `compare`), así que en otro equipo pueden salir
pequeñas diferencias de dibujo; la referencia es la CI.
- `guards.yml`: guardas del protocolo de desarrollo (prohibido siempre, cambios sensibles con la etiqueta
  `sensible-autorizado`, coherencia de Room) y, en `main`, comparación exacta de la huella de firma
  (`docs/DEV_PROTOCOL.md` §8).
