# Formato de respaldo de KIRA (versión 1)

Estado: **definido en la Fase 2, implementación en la Fase 9** (ADR-014).
La exportación y la importación usarán el selector de documentos de Android (Storage Access
Framework). Este documento fija el formato para que todo lo que se guarde desde ahora pueda
respaldarse sin pérdidas.

## Archivo

- Un único archivo JSON en UTF-8, extensión `.kira.json`.
- Nombre sugerido: `KIRA-respaldo-AAAA-MM-DD.kira.json`.
- Los archivos adjuntos (Fase 4) irán en un `.zip` junto al JSON; su formato se añadirá aquí.

## Estructura

```json
{
  "format": "kira-backup",
  "formatVersion": 1,
  "schemaVersion": 1,
  "exportedAt": "2026-12-10T18:30:00Z",
  "app": { "versionName": "0.2.0", "versionCode": 2 },
  "data": {
    "workspaces": [ { "id": "workspace-academic", "kind": "Academic", "position": 0 } ],
    "semesters":  [ { "id": "UUID", "name": "…", "startDate": "2027-03-01", "endDate": null,
                      "archivedAt": null, "createdAt": "…Z", "updatedAt": "…Z" } ],
    "subjects":   [ { "id": "UUID", "semesterId": "UUID", "name": "…", "code": null, "color": "Sky",
                      "archivedAt": null, "createdAt": "…Z", "updatedAt": "…Z" } ],
    "projects":   [ { "id": "UUID", "workspaceId": "workspace-projects", "name": "…", "description": "",
                      "status": "Active", "color": "Yellow", "dueDate": null,
                      "archivedAt": null, "createdAt": "…Z", "updatedAt": "…Z" } ],
    "preferences": { "animationMode": "System" }
  }
}
```

## Reglas

| Regla | Detalle |
| --- | --- |
| Identificadores | UUID en texto, los mismos de la base de datos. Los espacios usan sus ids fijos |
| Instantes | ISO-8601 en UTC (`2026-12-10T18:30:00Z`) |
| Fechas de calendario | ISO-8601 sin hora (`2027-03-01`) |
| Enumeraciones | Por nombre (`"Active"`, `"Sky"`), igual que en la base de datos |
| Campos vacíos | `null`, nunca omitidos |
| `formatVersion` | Cambia solo si cambia la estructura del JSON |
| `schemaVersion` | Versión de Room con la que se exportó; la importación migra desde ella |
| Entidades nuevas | Cada fase añade su lista dentro de `data` (`notes`, `tasks`, `events`…). Un archivo antiguo sin esa lista se importa como lista vacía |

## Importación (Fase 9)

1. Validar `format`, `formatVersion` y que `schemaVersion` no sea mayor que la de la app.
2. Mostrar un resumen (cuántos elementos de cada tipo) y pedir confirmación.
3. Importar en una sola transacción: si algo falla, no se modifica nada.
4. Conflictos de id: el elemento existente se conserva salvo que el respaldo tenga un
   `updatedAt` más reciente. Nunca se borra un elemento que no esté en el respaldo.
