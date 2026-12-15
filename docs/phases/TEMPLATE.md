# Carta de fase · <nombre de la fase>

> Plantilla del protocolo de desarrollo autónomo supervisado ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md)).
> Copia este archivo como `docs/phases/<fase>.md`, rellénalo a partir del plan aprobado y súbelo como primer
> commit de la rama de la fase.

## Estado

| Campo | Valor |
| --- | --- |
| Plan técnico de origen | <enlace al plan aprobado> |
| Carta aprobada por el autor | <fecha, "pendiente", o "por la hoja de ruta (ADR-026, PR 20, fecha)"> |
| Rama | `fase-N/<tema>` |
| PR | <enlace> |
| Estado | Borrador / En curso / Detenida / Lista para revisar / Fusionada |

## Alcance

**Incluye:**

- <qué se construye>

**Queda fuera (no se toca en esta fase):**

- <qué no se hace>

**Archivos y módulos permitidos:**

- <rutas o módulos>

**Dependencias nuevas o actualizadas (con versión exacta):**

| Dependencia | Versión | Motivo |
| --- | --- | --- |

## Etapas y criterios de aceptación

| # | Etapa | Criterio de aceptación | Commit | Recuento de la CI (Linux / iOS) | Run |
| --- | --- | --- | --- | --- | --- |
| 0 | | | | | |

Los recuentos se copian de la CI, nunca de una ejecución local.

## Autorizaciones específicas pendientes

Cambios que la aprobación de esta carta **no** autoriza ([`../DEV_PROTOCOL.md`](../DEV_PROTOCOL.md) §4.3).
Claude los pide al llegar a la etapa, con una tarjeta de decisión. El autor la concede y pone la etiqueta
`sensible-autorizado` en el PR.

| Cambio exacto | Categoría (firma, secretos, esquema, migración, rutas, protecciones, ADR anterior) | Etapa | Concedida (fecha) |
| --- | --- | --- | --- |

## Decisiones tomadas durante la fase

| Fecha | Decisión | Motivo | Alternativa descartada |
| --- | --- | --- | --- |

## Revisión independiente

| # | Hallazgo del revisor | Resolución (Corregido / Rechazado / Escalado) | Commit o motivo |
| --- | --- | --- | --- |

## Incidencias y paradas

| Fecha | Qué pasó | Evidencia | Decisión del autor |
| --- | --- | --- | --- |

## Cierre

- Fusión: <fecha, método, commit en `main`>
- `main-guards` y `signing-fingerprint` en `main`: <resultado y enlace>
- Limitaciones que quedan: <lista>
