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
- La especificación funcional original de las **Fases 3 a 9 está pendiente de recuperar**: no inventes su
  contenido; pregunta.

## Roles

- **El autor** decide y autoriza los cambios. Es quien fusiona los PR.
- **Claude Code** programa, modifica el repositorio, ejecuta pruebas, hace commits y abre PR.
- **Memo (ChatGPT)** hace revisiones técnicas independientes y detecta problemas. Sus observaciones se
  registran en `docs/MEMO_REVIEWS.md` y se responden punto por punto.

## Prohibido siempre (ni siquiera con autorización)

- Migraciones destructivas: `fallbackToDestructiveMigration`, `allowDataLossOnRecovery` o cualquier opción
  que borre o recree datos (ADR-013, ADR-017).
- Cambiar el esquema de datos sin versión nueva exportada en `core/data/schemas/`, migración y prueba de que
  los datos sobreviven (ADR-013). Un esquema ya publicado (v1 y su `identityHash`) no se modifica.
- Guardar en el repositorio contraseñas, tokens, claves privadas, keystores (`*.jks`, `*.keystore`),
  certificados privados o valores de secretos, incluso con autorización del autor (`docs/SIGNING.md`).
  Sí se pueden documentar los nombres de los secretos de GitHub Actions.

## Nunca sin autorización explícita del autor

- Fusionar un PR.
- Iniciar una fase o etapa nueva. Fusionar y empezar son autorizaciones separadas.
- Acciones irreversibles: borrar ramas, forzar push, reescribir historia, tocar secretos.
- Cambiar la firma Android: `signingConfigs`, `applicationId`, la clave, los secretos o `android.yml`.
- Cambiar el esquema de datos, siempre cumpliendo lo que exige "Prohibido siempre".

## Forma de trabajo

- Primero un **plan técnico** con las decisiones a aprobar; después la rama (`fase-N/<tema>` o `ci/<tema>`,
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
