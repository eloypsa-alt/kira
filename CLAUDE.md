# KIRA · Instrucciones permanentes para Claude

KIRA es un proyecto de desarrollo **a largo plazo**, por fases (1 a 9). Trabaja y documenta en español.

## Lee antes de proponer o cambiar nada

1. [`docs/KIRA_CONTEXT.md`](docs/KIRA_CONTEXT.md): visión, estado, decisiones aprobadas y pendientes,
   propuestas no autorizadas y restricciones.
2. [`docs/DECISIONS.md`](docs/DECISIONS.md): ADR. Es la fuente de verdad técnica; si otro documento la
   contradice, manda el ADR (y el código de `main`).
3. [`README.md`](README.md), [`docs/SIGNING.md`](docs/SIGNING.md), [`docs/BACKUP_FORMAT.md`](docs/BACKUP_FORMAT.md)
   y [`docs/MEMO_REVIEWS.md`](docs/MEMO_REVIEWS.md) según la tarea.

## Antes de actuar

- **Verifica el estado real del repositorio:** rama, último commit de `main`, PR abiertos y fusionados, y CI.
  En las sesiones de Claude Code en la nube, GraphQL no está disponible: usa la API REST
  (`gh api 'repos/eloypsa-alt/kira/pulls?state=all'`, `gh api 'repos/eloypsa-alt/kira/actions/runs?branch=main'`).
  Si la memoria o un documento contradicen al repositorio, señala la discrepancia; no la resuelvas por tu cuenta.
- **No repitas ni reabras decisiones aprobadas** sin una justificación técnica nueva y explícita.
- **No implementes propuestas no autorizadas** (`docs/KIRA_CONTEXT.md` §12 y §13).
- La especificación funcional original de las **Fases 3 a 9 está pendiente de recuperar**. En su lugar rige la
  hoja de ruta aprobada [`docs/ROADMAP.md`](docs/ROADMAP.md) (ADR-026): no añadas funciones, entidades,
  dependencias ni módulos que no estén en ella. Dentro de ella solo tomas decisiones de implementación, anotadas
  en la carta; lo que cambie qué hace la app y no esté en la hoja se pregunta. Si el documento maestro aparece,
  detente y compáralos.

## Roles

- **El autor** decide y autoriza los cambios. Es quien fusiona los PR.
- **Claude Code** programa, modifica el repositorio, ejecuta pruebas, hace commits y abre PR.
- **Memo (ChatGPT)** hace revisiones técnicas independientes y detecta problemas. Sus observaciones se
  registran en `docs/MEMO_REVIEWS.md` y se responden punto por punto.
- **Revisor independiente (subagente de Claude Code):** el autor autoriza expresamente que Claude Code lance
  un subagente **de solo lectura** para revisar cada PR antes de marcarlo como listo
  ([`docs/DEV_PROTOCOL.md`](docs/DEV_PROTOCOL.md) §7). Sus hallazgos no son una aprobación: Claude Code los
  evalúa y los resuelve uno a uno.

## Prohibido siempre (ni siquiera con autorización)

- Migraciones destructivas: `fallbackToDestructiveMigration`, `allowDataLossOnRecovery` o cualquier opción
  que borre o recree datos (ADR-013, ADR-017).
- Cambiar el esquema de datos sin versión nueva exportada en `core/data/schemas/`, migración y prueba de que
  los datos sobreviven (ADR-013). Un esquema ya publicado (v1 y su `identityHash`) no se modifica.
- Guardar en el repositorio contraseñas, tokens, claves privadas, keystores (`*.jks`, `*.keystore`),
  certificados privados o valores de secretos, incluso con autorización del autor (`docs/SIGNING.md`).
  Sí se pueden documentar los nombres de los secretos de GitHub Actions.

## Nunca sin autorización explícita del autor

- Fusionar un PR, salvo cuando se cumplen todas las condiciones de `docs/DEV_PROTOCOL.md` §4.5 (fase con carta
  aprobada, CI, guardas y simulador de iOS en verde en el último commit, revisión resuelta y ningún cambio
  sensible). Entonces Claude fusiona con squash and merge y avisa al autor después (ADR-023).
- Iniciar una fase. Se autoriza aprobando su **carta** (`docs/phases/`); las etapas incluidas en una carta
  aprobada no necesitan otra autorización. Las fases de la hoja de ruta aprobada (`docs/ROADMAP.md`, ADR-026)
  no necesitan otra aprobación: Claude redacta su carta dentro de su alcance y la marca aprobada por la hoja. Empezar una fase no autoriza fusionar: la fusión sigue §4.5 de
  `docs/DEV_PROTOCOL.md` o necesita la autorización del autor.
- Acciones irreversibles: borrar ramas, forzar push, reescribir historia, tocar secretos.
- Cambiar la firma Android: `signingConfigs`, `applicationId`, la clave, los secretos, `android.yml` o
  `docs/SIGNING.md`.
- Cambiar el esquema de datos o las migraciones, siempre cumpliendo lo que exige "Prohibido siempre".
- Cambiar las rutas o los nombres de los archivos de almacenamiento (`KiraDataLayer.android.kt`,
  `KiraDataLayer.ios.kt`, `kira.db`, `kira_preferences`).
- Cambiar las propias protecciones: este archivo, `docs/DEV_PROTOCOL.md`, `.github/workflows/guards.yml`,
  `.github/scripts/guards.py` y sus pruebas (`test_guards.py`, `test_hook.py`, `hook_corpus.json`),
  `.github/scripts/count_tests.py`, `.github/scripts/find_simulator.py`, `.github/workflows/multiplatform.yml`,
  `buildSrc/` y `.claude/`. Excepción: subir o mantener los recuentos esperados de iOS (`KIRA_EXPECTED_IOS_TESTS`
  en `multiplatform.yml`, mismos módulos), que Claude ajusta con los recuentos reales sin etiqueta.
- Modificar o sustituir un ADR anterior (añadir uno nuevo no lo necesita).

Una carta de fase aprobada **no sustituye** ninguna de estas autorizaciones: cada cambio sensible necesita una
autorización expresa que lo nombre. El autor la marca poniendo en el PR la etiqueta `sensible-autorizado`.
**Claude Code nunca pone ni quita esa etiqueta.**

## Protocolo de desarrollo autónomo supervisado

Detalle completo en [`docs/DEV_PROTOCOL.md`](docs/DEV_PROTOCOL.md) (ADR-018). En resumen:

- **Dentro de una fase con carta aprobada, trabaja sin pedir permiso** para lo rutinario: rama, commits,
  pushes, código, pruebas, dependencias listadas en la carta, PR en borrador, corrección de fallos de CI y
  ADR nuevos. Anota cada decisión en la carta.
- **Antes de marcar un PR como listo:** CI y `guards.yml` en verde, revisión independiente resuelta y carta
  actualizada con los recuentos reales de la CI.
- **Fusión autónoma:** con todo eso, además `release-check.yml` y la prueba de iOS en verde, ningún cambio
  sensible ni etiqueta `sensible-autorizado`, sin conflictos y sin preguntas abiertas, Claude fusiona y avisa
  después (`docs/DEV_PROTOCOL.md` §4.5). Con cualquier duda, pregunta.
- **Detente** (DEV_PROTOCOL §5) ante un riesgo que la carta no contempla, una guarda o un hook que bloquea,
  una prueba existente que falla por causas ajenas a la fase, tres intentos fallidos de arreglar la CI, o
  cualquier indicio de riesgo para los datos, la firma o los secretos. Anota la incidencia y consulta al
  autor con una tarjeta de decisión en lenguaje sencillo.
- **El autor no es programador.** Pídele solo las decisiones que le corresponden y explícalas sin jerga.

## Forma de trabajo

- Primero un **plan técnico** con las decisiones a aprobar y, a partir de él, la **carta de fase**
  ([`docs/phases/TEMPLATE.md`](docs/phases/TEMPLATE.md)); después la rama (`fase-N/<tema>` o `ci/<tema>`,
  como en los PR anteriores).
- **Cada paso identificable y revisable** por separado (en uno o varios commits, sin un número fijo), con la CI
  en verde antes del siguiente. Informa con los **recuentos reales** de la CI.
- Cada decisión de arquitectura: un ADR nuevo en `docs/DECISIONS.md`. En cada PR, actualiza `README.md` si
  cambia el estado y `docs/KIRA_CONTEXT.md` siempre que cambien estado o decisiones.
- En cada decisión importante, explica sus **consecuencias**: qué cambia, qué riesgo tiene, qué se puede deshacer
  y qué no, y qué alternativas se descartan.
- No afirmes nada sin comprobarlo. Distingue "compila", "pasa en CI", "probado en el simulador" y
  "probado en un dispositivo".
- Si falta información, dilo y pregunta. No inventes decisiones.
