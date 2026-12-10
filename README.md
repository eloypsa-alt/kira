# KIRA

**Keep. Guarda. Anote.** · *Everything has a place.*

KIRA es una aplicación Android nativa (Kotlin + Jetpack Compose) de organización integral:
estudio, vida cotidiana, proyectos, ideas, notas, archivos, calendario y planificación en un
único workspace, con estilo editorial y almacenamiento local.

## Estado

| Fase | Contenido | Estado |
| --- | --- | --- |
| 1 | Estructura Android, identidad visual y navegación | **En revisión** |
| 2 | Base de datos local (Room) y sistema de espacios | Pendiente |
| 3 | Keep y editor enriquecido | Pendiente |
| 4 | Núcleo y gestor documental | Pendiente |
| 5 | Calendar | Pendiente |
| 6 | Plan e Inbox | Pendiente |
| 7 | Alert y notificaciones | Pendiente |
| 8 | Focus y Progress | Pendiente |
| 9 | Animaciones, sonidos, optimización y pruebas | Pendiente |

## Estructura

```
app/                         Aplicación (applicationId app.kira.android)
  navigation/                Rutas tipadas, las 5 pestañas y helpers de navegación
  presentation/shell/        Contenedor: barra superior, cajón lateral, NavHost, barra inferior
  presentation/home/         Inicio (saludo y fecha reales, estados vacíos)
  presentation/section/      Pantalla editorial para secciones de fases posteriores
core/designsystem/           Sistema de diseño KIRA (módulo independiente)
  theme/                     Paleta, Manrope, espaciado, formas, movimiento, KiraTheme
  component/                 Componentes propios: texto, botón, panel, barras, filas, estados vacíos
  illustration/              Ilustraciones dibujadas en código: estrellas, corazones, espirales, manchas, iconos
docs/DECISIONS.md            Decisiones técnicas (ADR)
licenses/                    Licencias de recursos de terceros (Manrope, SIL OFL 1.1)
```

Las capas **domain** y **data** se crean en la Fase 2 junto con Room, para no dejar
paquetes vacíos ni modelos sin uso.

## Compilar

Requisitos: JDK 21 y Android SDK con la plataforma 37.

```bash
./gradlew testDebugUnitTest   # pruebas JVM + Robolectric
./gradlew assembleDebug       # APK de depuración
```

Cada push y cada pull request se compila en GitHub Actions; el APK de depuración queda como artefacto
`KIRA-debug-apk` y el release firmado como `KIRA-apk` (ver `docs/SIGNING.md`).
