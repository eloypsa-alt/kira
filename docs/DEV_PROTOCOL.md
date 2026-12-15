# KIRA · Protocolo de desarrollo autónomo supervisado

> Aprobado por el autor el 11 de diciembre de 2026 (decisiones A1 a A7 del documento "KIRA Autonomous
> Development Protocol: diagnóstico y propuesta", versión 2). Decisión de arquitectura: ADR-018.
> `CLAUDE.md` resume las reglas. Este documento las detalla. Si se contradicen, manda `CLAUDE.md`.
> Actualizado el 14 de diciembre de 2026 con la autorización del autor (ADR-023): fusión autónoma con todo en
> verde (§4.5) y recuentos de iOS sin etiqueta (§4.3).

## 1. Objetivo

Claude Code investiga, planifica, implementa, prueba, corrige, documenta, hace commits y abre PR **sin pedir
permiso para cada paso**, siempre dentro de una fase cuya **carta** aprobó el autor. El autor solo interviene en
las decisiones que de verdad lo requieren: aprobar la carta, las decisiones de diseño, los cambios sensibles,
las fusiones que los llevan y las paradas. Las demás fusiones las hace Claude cuando todo está en verde (§4.5).

## 2. Capas de protección, de más a menos fuerte

| Capa | Dónde | Qué protege | Depende de que alguien siga las reglas |
| --- | --- | --- | --- |
| 1. Guardas del servidor | `.github/workflows/guards.yml` y `.github/scripts/guards.py` | Lo prohibido siempre, los cambios sensibles sin etiqueta, la coherencia de Room y la huella exacta de firma en `main` | No |
| 2. Reglas escritas | `CLAUDE.md`, este documento y la carta de cada fase | Alcance, matriz de autonomía, paradas y registro | Sí |
| 3. Hook local `PreToolUse` | `.claude/settings.json` y `.claude/hooks/guard.py` | Bloquea antes de ejecutar las operaciones prohibidas y pide confirmación en las sensibles | No. En la nube lo carga el script de inicio del entorno (§9) |
| 4. Revisión independiente | Subagente de solo lectura | Errores y desviaciones del alcance antes de marcar el PR como listo | Sí |

Ninguna protección crítica depende solo del hook. Lo que toca los datos, la firma, los secretos y el esquema
también lo frena `guards.yml`, el proxy del entorno o ambos. Hay tres casos en los que, sin el hook, solo quedan
la norma y la detección posterior, porque el repositorio no tiene protección de rama (§10): fusionar un PR,
forzar un push y poner la etiqueta `sensible-autorizado`. Ninguno de los tres puede borrar datos de los
usuarios ni cambiar la firma sin que `main-guards` o `signing-fingerprint` lo detecten en `main`. Las protecciones que ya existían siguen igual: pruebas y recuentos mínimos
(`android.yml`, `multiplatform.yml`, `buildSrc`), `SchemaExportTest`, `MigrationTest`, la validación del
`identityHash` al abrir la base y el `.gitignore` de material secreto.

## 3. El ciclo de una fase

1. **Carta de fase.** Claude redacta `docs/phases/<fase>.md` a partir de [`phases/TEMPLATE.md`](phases/TEMPLATE.md)
   y del plan aprobado. Enumera etapas, archivos y módulos permitidos, dependencias con su versión, pruebas
   esperadas, criterios de aceptación, lo que queda fuera y las **autorizaciones específicas pendientes**.
2. **Aprobación.** El autor aprueba la carta. Eso autoriza a empezar la fase y todas sus etapas, pero **no**
   autoriza ningún cambio sensible (§4.3). Para las fases de la hoja de ruta aprobada (`ROADMAP.md`, ADR-026),
   la aprobación de la hoja hace de aprobación de la carta, siempre que la carta no salga del alcance de la hoja;
   Claude lo anota en el campo "Carta aprobada" citando la hoja. Cada fase empieza cuando la anterior está
   fusionada, y la revisión independiente (§7) compara su carta con la hoja y señala lo que se salga.
3. **Implementar y probar.** Claude crea la rama desde `main`, sube la carta como primer commit y avanza por
   etapas. Compila y ejecuta las pruebas que el entorno permite.
4. **CI.** Cada etapa termina con `android.yml`, `multiplatform.yml` y `guards.yml` en verde antes de pasar a
   la siguiente. Si algo falla, Claude busca la causa y la corrige. Puede repetir un job una sola vez, y nunca
   salta, desactiva ni rebaja pruebas.
5. **Revisión independiente y PR listo.** El subagente revisor lee el diff (§7). Claude resuelve cada hallazgo,
   lo anota en la carta y marca el PR como listo.
6. **Fusión.** Claude fusiona solo si se cumplen todas las condiciones de §4.5. Si no, con la autorización
   expresa del autor y el método que indique.
7. **Comprobación en `main`.** `main-guards` y `signing-fingerprint` deben quedar en verde. Claude lo comprueba
   y cierra la carta.

## 4. Matriz de autonomía

### 4.1 Claude lo hace solo, dentro de una fase con carta aprobada

| Operación | Condición |
| --- | --- |
| Investigar, leer código, buscar documentación y versiones | Siempre, también fuera de una fase |
| Crear la rama de la fase, hacer commits y pushes en ella | Nunca en `main` ni con `--force` |
| Editar código, pruebas y documentación | Dentro de los archivos y módulos que lista la carta |
| Compilar, ejecutar pruebas, lint y scripts locales | Siempre |
| Añadir las dependencias que lista la carta | Con la versión que indica |
| Abrir el PR como borrador, actualizarlo y marcarlo como listo | Con la CI y las guardas en verde y la revisión independiente resuelta |
| Corregir fallos de CI y repetir un job una vez | Encontrando la causa |
| Decisiones de implementación dentro del alcance | Anotándolas en la carta con su motivo |
| Escribir un ADR nuevo que documente lo implementado | Si no modifica ni sustituye uno anterior |
| Lanzar el subagente revisor | De solo lectura, antes de marcar el PR como listo |
| Dividir una etapa en partes más pequeñas | Sin cambiar el alcance |
| Fusionar el PR en `main` (squash and merge) | Solo si se cumplen todas las condiciones de §4.5; avisa al autor después |
| Ajustar los recuentos esperados de iOS (`KIRA_EXPECTED_IOS_TESTS` en `multiplatform.yml`) | Solo esa línea, con los recuentos reales de la CI, los mismos módulos y sin bajar ninguno. `guards.yml` lo comprueba; bajar un recuento o quitar un módulo sigue necesitando la etiqueta |

### 4.2 Requiere autorización expresa del autor

| Operación | Barrera técnica además de la norma |
| --- | --- |
| Aprobar la carta, es decir, iniciar la fase (salvo las fases de la hoja de ruta aprobada, ADR-026) | — |
| Fusionar en `main` un PR que no cumple §4.5 (por ejemplo, con cambios sensibles o sin la prueba de iOS) | Hook (pregunta) y detección posterior en `main` |
| Todo lo de §4.3 | `guards.yml` (etiqueta) y, según el caso, la huella exacta en `main` o el hook |
| Dependencias, archivos o módulos fuera de la carta | Revisión independiente e informe |
| Borrar ramas, forzar un push, reescribir la historia | Proxy (borrado de ramas) y hook. Forzar un push: hoy solo norma |
| Servicios externos, datos fuera del dispositivo, publicar o comentar en nombre del autor | Norma |

### 4.3 Lo que una carta de fase no autoriza nunca

Aunque la carta esté aprobada, cada uno de estos cambios necesita una **autorización expresa y específica**
que nombre el cambio concreto. La carta los enumera como "autorizaciones específicas pendientes" y Claude las
pide cuando llega a esa etapa, con una tarjeta de decisión. Mientras espera, sigue con lo que no dependa de ellas.

- **Firma:** `android.yml`, `signingConfigs`, `applicationId`, la clave, `docs/SIGNING.md`.
- **Secretos.**
- **Esquema de Room y migraciones:** esquema nuevo en `core/data/schemas/`, `KiraDatabase.VERSION`,
  `KiraDatabase.MIGRATIONS` o archivos de migración.
- **Rutas de almacenamiento:** `KiraDataLayer.android.kt`, `KiraDataLayer.ios.kt`, `KiraDatabase.FILE_NAME`
  y el nombre del archivo de preferencias.
- **Las propias protecciones:** `CLAUDE.md`, este documento, `.github/workflows/guards.yml`,
  `.github/scripts/guards.py`, sus pruebas y las del hook (`test_guards.py`, `test_hook.py`, `hook_corpus.json`), `.github/scripts/count_tests.py`, `.github/scripts/find_simulator.py`, `.github/workflows/multiplatform.yml`, `buildSrc/` y `.claude/` (incluido `.claude/hooks/mode`).
  Excepción: un cambio de `multiplatform.yml` que solo sube o mantiene los recuentos de la línea
  `KIRA_EXPECTED_IOS_TESTS`, con los mismos módulos, no es sensible (ADR-023).
- **Modificar o sustituir un ADR anterior.** Añadir uno nuevo no cuenta.

Lo que `CLAUDE.md` llama "Prohibido siempre" sigue prohibido **incluso con autorización**, y `guards.yml` no
admite etiqueta ni excepción para ello.

### 4.4 Cómo se registra una autorización específica

1. Claude la pide con una tarjeta de decisión que nombra el cambio exacto, su motivo y sus consecuencias.
2. El autor la concede y pone en el PR la etiqueta **`sensible-autorizado`**. **Claude nunca pone ni quita esa
   etiqueta.** Si el autor lo prefiere, puede pedir a Claude que le dé el enlace exacto.
3. Claude anota la autorización en la carta (tabla "Autorizaciones específicas") con la fecha y el cambio que cubre.

La etiqueta cubre los cambios sensibles del PR en el que se pone, y solo los que se anotaron en la carta.

### 4.5 Cuándo fusiona Claude sin preguntar

Claude fusiona un PR con squash and merge, sin pedir autorización, solo si se cumplen **todas** estas condiciones:

1. El PR pertenece a una fase con carta aprobada y está dentro de su alcance.
2. En el último commit están en verde `android.yml`, `multiplatform.yml`, `release-check.yml` y `guards.yml`.
3. La prueba del simulador de iOS (ADR-020) pasó en ese mismo commit.
4. El PR no tiene ni tuvo la etiqueta `sensible-autorizado` y el informe G2 de `guards.yml` dice "ninguno": no
   contiene ningún cambio de §4.3.
5. La revisión independiente está resuelta y la carta tiene los recuentos reales de la CI.
6. No hay ninguna parada abierta (§5) ni una pregunta pendiente al autor sobre ese PR.
7. El PR no está en conflicto con `main`.

Si falta cualquiera, Claude pregunta al autor como antes. Después de fusionar, comprueba `main-guards` y
`signing-fingerprint` en `main`, cierra la carta y avisa al autor con el resultado. Si algo falla en `main`,
se detiene (§5).

## 5. Mecanismo de parada

Claude se detiene si ocurre cualquiera de estas cosas:

1. La tarea necesita algo de §4.2 o §4.3 que la carta no autoriza.
2. Falla una prueba que existía antes de la fase y la causa no está en el código de la fase, o un recuento baja
   del mínimo.
3. Falla una guarda de `guards.yml`, o el hook bloquea una operación.
4. La CI sigue en rojo después de tres intentos de corrección con causas distintas, o el fallo está en un
   servicio externo.
5. Un hecho técnico contradice la carta: por ejemplo, una dependencia aprobada no funciona o una prueba demuestra
   que el plan no es viable.
6. Cualquier indicio de que los datos de los usuarios, la firma o un secreto podrían verse afectados, aunque no
   esté en esta lista.
7. El autor escribe "detente", "para" o "stop".

Al detenerse, Claude:

- No sigue con la parte afectada. El trabajo hecho queda subido en la rama; nada se borra ni se reescribe.
- Anota la incidencia en la carta: qué pasó, qué evidencia hay y qué opciones ve.
- Muestra al autor una tarjeta de decisión con dos a cuatro opciones y su recomendación, en lenguaje sencillo.
- Sigue con lo que no dependa de esa decisión. Si todo depende de ella, espera.

Fuera de estos casos, Claude **no** se detiene a confirmar pasos rutinarios: los hace y los registra.

## 6. Registro de decisiones, pruebas y cambios

| Qué | Dónde | Cuándo |
| --- | --- | --- |
| Alcance aprobado y fecha | Carta de fase, al inicio | Primer commit de la fase |
| Decisiones tomadas sin consultar, con su motivo y la alternativa descartada | Carta, tabla "Decisiones" | Al tomarlas |
| Cada etapa: commit, recuento de pruebas por plataforma sacado de la CI, enlace al run | Carta, tabla "Etapas" | Cuando termina la CI de la etapa |
| Fallos de CI y su causa raíz | Carta y mensaje del commit que lo corrige | Al corregirlos |
| Hallazgos del revisor y su resolución | Carta, tabla "Revisión independiente" | Antes de marcar el PR como listo |
| Autorizaciones específicas | Carta, tabla "Autorizaciones específicas" | Al concederse |
| Desviaciones y paradas | Carta, tabla "Incidencias" | Al ocurrir |
| Decisiones de arquitectura | ADR nuevo en `docs/DECISIONS.md` | En el commit de documentación de la fase |
| Revisiones de Memo | `docs/MEMO_REVIEWS.md` (sin cambios) | Como define ese documento |

Los recuentos se copian siempre de la CI, nunca de una ejecución local.

## 7. Revisión independiente (subagente)

- **Solo lectura:** se lanza con un tipo de agente sin herramientas de edición ni de escritura (por ejemplo,
  `Explore` o `Plan`), o con `/code-review` en modo informe. No hace commits, pushes ni comentarios en GitHub.
- **Independiente:** recibe el diff, la carta y los ADR, pero no el razonamiento del agente principal.
- **Sus resultados no son una aprobación.** El agente principal evalúa cada hallazgo y lo marca en la carta como
  **Corregido** (con el commit), **Rechazado** (con el motivo) o **Escalado** (se consulta al autor).
- Se usa una vez por PR, antes de marcarlo como listo, y otra vez si el PR cambia de forma sustancial después.

## 8. Guardas del servidor (`guards.yml`)

Sin secretos. Permisos de solo lectura (`contents`, `actions`, `pull-requests`). La lógica está en
`.github/scripts/guards.py` y sus pruebas en `.github/scripts/test_guards.py`.

| Job | Cuándo | Qué comprueba |
| --- | --- | --- |
| `guard-tests` | Cada PR y cada push a `main` | Pruebas de `guards.py` y del hook: cada regla falla con su caso |
| `pr-guards` | Cada PR, también al poner o quitar etiquetas (`pull_request_target`) | G1, G2 y G3 sobre el diff entre la base y la cabeza del PR |
| `main-guards` | Cada push a `main` | G1, G2 y G3 sobre todos los commits del push. Para G2 lee las etiquetas del PR fusionado que los llevó a `main`. Si falla, `main` ya cambió: es una alarma, y Claude se detiene y avisa |
| `signing-fingerprint` | Al terminar Android CI en `main` | Descarga `KIRA-apk` de ese run (falla si no existe), exige firma v2 verificada, compara la huella SHA-256 con la esperada carácter a carácter y comprueba el `applicationId` |

- **G1, prohibido siempre (sin excepción):** modificar o borrar un esquema publicado de `core/data/schemas/`;
  `fallbackToDestructiveMigration`, `allowDataLossOnRecovery` o `exportSchema = false` en código Kotlin (sin
  contar comentarios); añadir `*.jks`, `*.keystore`, `*.p12`, `*.pfx` o texto con `BEGIN … PRIVATE KEY`.
- **G2, autorización específica (etiqueta `sensible-autorizado`):** todo lo de §4.3 que se puede detectar en
  el diff.
- **G3, coherencia de Room (sin excepción):** `KiraDatabase.VERSION` igual al esquema exportado más alto; si la
  versión es mayor que 1, hay una migración por cada salto y existe `MigrationTest`.

**Un PR no puede debilitar las guardas que lo revisan:** `pr-guards` usa `pull_request_target`, que ejecuta
`guards.yml` tal como está en `main`, y tanto `pr-guards` como `main-guards` ejecutan el `guards.py` anterior
al cambio. Ninguno ejecuta código del PR. Consecuencia: el PR que introduce `guards.yml` no tiene `pr-guards`
(la base aún no lo tiene) y lo revisa `main-guards` al fusionarse.

La huella esperada es pública (aparece en el resumen de cada run de `android.yml` y en `KIRA_CONTEXT.md` §8.2)
y está escrita como constante en `guards.yml`. El job no tiene acceso a la clave ni a ningún secreto: solo descarga el APK ya
firmado. Cambiar esa constante es un cambio de protecciones (G2).

## 9. Vigilante local (hook `PreToolUse`)

Programa que Claude Code ejecuta antes de cada comando o edición: `.claude/hooks/guard.py`. Decide entre
dejar pasar, **bloquear** (lo prohibido) o **preguntar al autor en el hilo** (lo que necesita su
autorización), según la matriz de §4. Analiza cada comando por partes (programa y argumentos), así que un
mensaje de commit o un `echo` que mencionan `git push --force` no cuentan como push. Usa la misma lista de
archivos protegidos que `guards.py`. Si falla, deja pasar (falla abierto) y lo registra.

**Cómo se carga.**

- **En la nube:** los hilos empiezan en `/home/user`, fuera del repositorio, y no leen `.claude/settings.json`
  del proyecto. Por eso el script de inicio del entorno de la nube (aprobado por el autor el 11 de diciembre de
  2026) lo registra en la configuración de usuario (`~/.claude/settings.json`) con la ruta absoluta del
  repositorio. Si la sesión no tiene el repositorio `kira`, no hace nada.
- **En un computador:** `.claude/settings.json` del proyecto lo registra cuando Claude Code se abre en la
  carpeta del repositorio.

**Modo**, de mayor a menor prioridad:

1. `KIRA_HOOK_MODE=observe` (u `off`) en las variables del entorno de la nube: **interruptor de emergencia**.
   Solo puede bajar a observación, nunca subir. El autor lo pone en la configuración del entorno en claude.ai,
   sin PR. Claude no puede cambiar esa configuración sin que el autor apruebe la tarjeta que la plataforma le
   muestra.
2. El archivo `.claude/hooks/mode` del repositorio: `observe`, `sentinels` o `enforce`. Cambiarlo es un cambio
   de protecciones (G2). En modo `enforce`, el vigilante bloquea las escrituras en `.claude/` hechas con los
   programas de terminal que reconoce (`>`, `sed -i`, `cp`, `mv`, `rm`, `tee`…) y pregunta en las ediciones
   normales.
3. El argumento `--mode` del registro (siempre `observe`).

**Registro.** Cada decisión se anota en `/tmp/kira-hook.log`, que se pierde al cerrarse el contenedor. Al
terminar una sesión de trabajo, Claude copia en la carta de fase o en el hilo el resumen de
`python3 .claude/hooks/guard.py --summary`.

**Límites conocidos.** Siempre habrá formas de escribir un comando que no reconoce: código dentro de
`python3 -c`, sustituciones complejas o la API GraphQL de GitHub (bloqueada por el proxy del entorno). Por eso
es una ayuda contra errores y no la barrera principal: lo que importa lo detectan también `guards.yml` y la
huella de firma en `main`. Con el vigilante en `observe` o `sentinels`, forzar un push o fusionar siguen
dependiendo solo de la norma y de la detección posterior (§4.2).

**Pruebas.** `.github/scripts/test_hook.py` y el corpus `.github/scripts/hook_corpus.json` (comandos y
ediciones del trabajo diario con la decisión esperada en modo `enforce`). Se ejecutan en `guard-tests`. Toda
regla nueva se prueba contra el corpus. Ningún comando rutinario del corpus puede quedar bloqueado.

**Activación gradual** (plan "KIRA: plan para activar el vigilante local", aprobado el 11 de diciembre de 2026):

| Etapa | Modo | Estado |
| --- | --- | --- |
| 0. Comprobar la carga en un hilo nuevo | `observe` | Superada el 11 de diciembre: 6 de 6 acciones registradas, sin bloqueos |
| 1. Corregir reglas, corpus, interruptor y resumen | `observe` | Fusionada (PR 7, `3adf3b3`) |
| 2. Centinelas | `sentinels` | Superada (PR 8, `25b77a1`): el centinela `deny` bloqueó, el `ask` preguntó y el interruptor de emergencia los dejó pasar |
| 3. Preventivo | `enforce` | Autorizada el 11 de diciembre; activa desde el PR 9 |
| 4. Periodo de prueba | `enforce` | Durante la Fase 2A-ter: resumen del registro en la carta |

Cada cambio de etapa es un PR con la etiqueta `sensible-autorizado`, y solo afecta a las sesiones que empiecen
después de fusionarlo. Para volver atrás: el interruptor de emergencia (inmediato para las sesiones nuevas), un
PR que vuelva `mode` a `observe`, o un PR que retire el registro.

**Vuelta a observación sin discusión** si hay dos falsos positivos en una sesión, si un bloqueo impide un paso
ya autorizado o si el vigilante falla (errores, tiempos agotados). Nada crítico depende del vigilante: las
guardas del servidor siguen siendo la barrera principal.

## 10. Limitaciones conocidas

- Claude actúa con la misma cuenta de GitHub que el autor, así que el servidor no distingue quién puso la
  etiqueta. La etiqueta es una barrera de norma y de hook, no criptográfica.
- `main` no tiene protección de rama (repositorio privado sin GitHub Pro). Una fusión o un push directo no se
  impiden en el servidor: `main-guards` y `signing-fingerprint` lo detectan después.
- `main-guards` lee las etiquetas del PR cuando se ejecuta, no en el momento de la fusión. Si alguien pusiera la
  etiqueta después de fusionar y repitiera el job, la alarma desaparecería. Repetir ese job sin una causa ajena
  al contenido (por ejemplo, un fallo de GitHub) también es una decisión del autor.
- Las comprobaciones de G2 son por archivo y por patrón: detectan los cambios sensibles conocidos, pero no
  sustituyen a las pruebas existentes (`SchemaExportTest`, `MigrationTest`, validación del `identityHash`) ni a
  la revisión independiente.
- Los workflows con `workflow_run` solo se activan desde la rama por defecto. `signing-fingerprint` empieza a
  funcionar en el primer run de `main` después de fusionar `guards.yml`.
