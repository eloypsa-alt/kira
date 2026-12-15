# KIRA · Hoja de ruta de las Fases 3 a 9

> **Qué es este documento.** Es una propuesta de Claude, escrita el 15 de diciembre de 2026 a petición del autor
> ("quiero que te hagas cargo de todo, sin consultas mías"). **No es la especificación original:** el documento
> maestro sigue sin recuperarse (`KIRA_CONTEXT.md` §11). Se basa en el nombre de cada fase en `README.md`, en las
> descripciones que ya muestra la app (`SectionCatalog`) y en las ideas que el autor fue dejando en el hilo.
>
> **Qué autoriza su aprobación (ADR-026).** Que Claude inicie cada fase de esta lista sin otra consulta: redacta
> su carta a partir de esta hoja, la marca como aprobada citando la aprobación de la hoja y avanza por sus etapas.
> La fusión sigue `DEV_PROTOCOL.md` §4.5. **No autoriza** ningún cambio sensible (§4.3): cada uno sigue
> necesitando la etiqueta `sensible-autorizado`, que solo pone el autor. Si el documento maestro aparece, manda
> sobre esta hoja y Claude se detiene a compararlos.

## Principios comunes

- Todo funciona sin conexión y guarda en el teléfono. Sin cuentas, sin nube, sin anuncios.
- Una sola interfaz para Android e iPhone (Compose Multiplatform), con la dirección visual de la Fase 2D.
- Cada entidad nueva entra con una versión nueva del esquema exportada, su migración y una prueba de que los
  datos anteriores sobreviven (ADR-013). Nada destructivo.
- Cada dato puede vincularse a un espacio (Academic, Personal, Projects, Ideas) y, cuando aplica, a una
  asignatura o un proyecto. Así lo que se guarda en una herramienta aparece en el espacio correspondiente.
- Inicio se llena con datos reales a medida que llegan las fases: "Próximo compromiso" con Calendar (5),
  "Tu día" con Plan (6) y "Actividad reciente" con todo lo que se crea.

## Fases

| Fase | Contenido | Autorizaciones específicas previstas (etiqueta) |
| --- | --- | --- |
| 3 · Keep | Notas con editor enriquecido: títulos, texto con negrita y cursiva, listas, casillas y enlaces. Etiquetas propias, fijar, archivar, papelera con restauración y búsqueda. Vínculo a espacio, asignatura o proyecto. Las notas de una asignatura aparecen en ella | Esquema v2 (notas, etiquetas) y su migración |
| 4 · Núcleo | Gestor documental: importar archivos y fotos con el selector del sistema, carpetas propias, renombrar, mover, vincular a espacio, asignatura o proyecto, abrir con otra app y vista previa de imágenes y PDF | Esquema v3 (archivos, carpetas); carpeta privada nueva para las copias, declarada en `KiraDataLayer.android.kt` y `KiraDataLayer.ios.kt` (rutas); el `FileProvider` para abrir con otra app (AndroidManifest y `file_paths.xml`) se presenta al autor en el mismo PR |
| 5 · Calendar | Eventos con fecha, hora, lugar y color; repetición diaria, semanal o mensual; vistas de agenda, semana y mes; horario de clases desde las asignaturas. Inicio muestra el próximo compromiso con su cuenta regresiva | Esquema v4 (eventos) |
| 6 · Plan e Inbox | Tareas con fecha, prioridad y subtareas; listas Hoy, Próximas y Hechas; Inbox para capturar algo en segundos y clasificarlo después como tarea, nota o evento. Inicio muestra "Tu día" | Esquema v5 (tareas, entradas de Inbox) |
| 7 · Alert | Recordatorios locales para eventos y tareas en Android e iPhone, con el permiso de notificaciones explicado antes de pedirlo; posponer y apagar deslizando, con la burbuja que el autor propuso | Ninguna por regla, pero la carta lista los permisos exactos y **se detiene** antes de usar `USE_EXACT_ALARM` o `SCHEDULE_EXACT_ALARM`, que tienen consecuencias en Play Store |
| 8 · Focus y Progress | Focus: temporizador de concentración por bloques (por ejemplo 25/5) ligado a una tarea o asignatura, con historial. Progress: resúmenes semanales de tareas hechas, tiempo de foco y avance por asignatura o proyecto | Esquema v6 (sesiones de foco) |
| 9 · Pulido y versión 1.0 | Iconos animados de trazo a mano (idea del autor), sonidos suaves opcionales y desactivables (propuesta de Claude), rendimiento, accesibilidad (texto al 200 %), copia de seguridad para exportar e importar (formato de ADR-014; importar nunca borra datos sin una copia previa y una confirmación), pruebas en emulador y versión 1.0 | Política de versiones (`versionCode`/`versionName`): autorización por norma, sin guarda técnica; reglas de copia del sistema (`backup_rules.xml`, `data_extraction_rules.xml`): parada antes de decidirlas |

## Fuera de esta hoja

Dos ideas del autor que estaban en `KIRA_CONTEXT.md` §12 y §13 como no autorizadas **pasan a esta hoja** al
aprobarla: la burbuja para apagar alarmas (Fase 7) y los iconos animados de trazo a mano (Fase 9).
Lo demás sigue fuera:

Sincronización en la nube, cuentas, firma y publicación en App Store o Play Store, pruebas en un iPhone físico,
tema claro, Hilt, módulos `:feature:*` y Navigation 3. Siguen en `KIRA_CONTEXT.md` §13 y necesitan una decisión
aparte del autor.

## Cómo avanza cada fase

0. Cada fase empieza cuando la anterior está fusionada en `main`.
1. Claude redacta la carta (`docs/phases/fase-N.md`) desde esta hoja, con etapas pequeñas y criterios de
   aceptación, y la marca "aprobada por la hoja de ruta (ADR-026)". Solo concreta lo que la hoja dice; lo que
   añada funciones, entidades, dependencias o módulos fuera de ella se pregunta.
2. Implementa por etapas con la CI en verde, revisión independiente y prueba en el simulador de iPhone.
3. Fusiona según §4.5. Cuando una etapa necesita un cambio sensible, abre el PR, explica el cambio en lenguaje
   sencillo y espera la etiqueta del autor; mientras tanto sigue con lo que no dependa de él.
4. Se detiene (§5 del protocolo) ante cualquier riesgo para los datos, la firma o los secretos, y cuando algo de
   la hoja resulte imposible o contradictorio.
