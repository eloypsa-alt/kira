"""Vigilante local: hook PreToolUse del protocolo de desarrollo (docs/DEV_PROTOCOL.md §9, ADR-018).

Recibe en stdin el JSON de PreToolUse de Claude Code y decide:
- deny: lo prohibido (forzar push, borrar ramas, push a main, mover main o escribir en él por la
  API, secretos, la etiqueta sensible-autorizado, keystores, esquemas publicados, cambiar la
  configuración del repositorio, escribir en .claude/ desde la terminal).
- ask: lo que necesita autorización expresa del autor (fusionar un PR y editar protecciones, firma,
  rutas de almacenamiento, esquema, migraciones o un ADR anterior).
- allow: todo lo demás. No emite nada y Claude Code sigue su flujo normal.

Analiza cada comando por partes (programa y argumentos), no como texto: un mensaje de commit o un
`echo` que mencionan `git push --force` no son un push.

Modo, de mayor a menor prioridad:
1. KIRA_HOOK_MODE=observe (o off) en el entorno: interruptor de emergencia. Solo puede bajar a
   observe; nunca sube de modo.
2. El archivo .claude/hooks/mode del repositorio (observe, sentinels o enforce).
3. El argumento --mode.

Lista de archivos protegidos: la misma de .github/scripts/guards.py (se importa; si falla, se usa
una copia mínima). No es la única barrera de nada crítico: guards.yml y el proxy cubren lo mismo.
Falla abierto: si algo falla, no bloquea y lo registra.

Uso extra: guard.py --summary imprime un resumen de /tmp/kira-hook.log.
"""
import json
import os
import re
import shlex
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
LOG = "/tmp/kira-hook.log"
MODE_FILE = os.path.join(HERE, "mode")
MODES = ("observe", "sentinels", "enforce")

sys.path.insert(0, os.path.join(REPO, ".github", "scripts"))
try:
    import guards as G  # noqa: E402
except Exception:  # pragma: no cover - copia mínima si guards.py no se puede importar
    G = None

LABEL = getattr(G, "LABEL", "sensible-autorizado")
SECRET_FILE = re.compile(r"\.(jks|keystore|p12|pfx)$", re.IGNORECASE)
SIGNING_LINE = getattr(G, "SIGNING_LINE", re.compile(r"signingConfig|applicationId|KIRA_SIGNING"))
SCHEMA_SOURCE = getattr(G, "SCHEMA_SOURCE", re.compile(r"@(Entity|Database)\b"))
MIGRATION_SOURCE = getattr(G, "MIGRATION_SOURCE", re.compile(r"\bMigration\s*\("))

SENTINEL_DENY = "kira-hook-probe-deny"
SENTINEL_ASK = "kira-hook-probe-ask"
WRITE_PROGRAMS = {"tee", "cp", "mv", "rm", "truncate", "ln", "install", "dd", "chmod", "touch", "rsync"}
API_WRITE = {"POST", "PUT", "PATCH", "DELETE"}


# ---------------------------------------------------------------------------------------------
# Rutas del repositorio
# ---------------------------------------------------------------------------------------------

def repo_relative(path, cwd=None):
    """Ruta relativa al repositorio KIRA, o None si el archivo está fuera de él."""
    if not path:
        return None
    if not os.path.isabs(path):
        path = os.path.join(cwd or os.getcwd(), path)
    path = os.path.normpath(path)
    root = os.path.normpath(REPO)
    if path == root or not path.startswith(root + os.sep):
        return None
    return os.path.relpath(path, root).replace(os.sep, "/")


def is_test(rel):
    return bool(re.search(r"(^|/)src/(test|\w*Test)/", rel))


def protected_category(rel, old_text="", new_text="", tool="Edit"):
    """Categoría del cambio sensible ("ask"), "forbidden" (deny) o None."""
    if rel is None:
        return None
    if SECRET_FILE.search(rel):
        return "forbidden"
    schema_dir = getattr(G, "SCHEMA_DIR", "core/data/schemas/")
    if rel.startswith(schema_dir):
        return "forbidden" if os.path.exists(os.path.join(REPO, rel)) else "esquema"
    protections = getattr(G, "PROTECTION_FILES", {"CLAUDE.md", "docs/DEV_PROTOCOL.md"})
    prefixes = getattr(G, "PROTECTION_PREFIXES", ("buildSrc/", ".claude/"))
    if rel in protections or rel.startswith(prefixes):
        return "protecciones"
    if rel in getattr(G, "SIGNING_FILES", {".github/workflows/android.yml", "docs/SIGNING.md"}):
        return "firma"
    if rel == "app/build.gradle.kts":
        if SIGNING_LINE.search(old_text or "") or SIGNING_LINE.search(new_text or ""):
            return "firma"
        return None
    if rel in getattr(G, "STORAGE_FILES", set()):
        return "rutas"
    if rel in getattr(G, "SCHEMA_BUILD_FILES", {"core/data/build.gradle.kts"}):
        return "esquema"
    if rel == getattr(G, "DECISIONS", "docs/DECISIONS.md"):
        return None if is_append(rel, old_text, new_text, tool) else "ADR anterior"
    if rel.startswith("core/data/src/") and not is_test(rel) and rel.endswith(".kt"):
        current = read_repo_file(rel)
        content = current + (new_text or "")
        if rel == getattr(G, "DATABASE_FILE", "") or SCHEMA_SOURCE.search(content):
            return "esquema"
        if "Migration" in os.path.basename(rel) or MIGRATION_SOURCE.search(content):
            return "migraciones"
        if getattr(G, "STORAGE_LINE", None) and (
            G.STORAGE_LINE.search(old_text or "") or G.STORAGE_LINE.search(new_text or "")
        ):
            return "rutas"
    return None


def read_repo_file(rel):
    try:
        with open(os.path.join(REPO, rel), encoding="utf-8") as f:
            return f.read()
    except OSError:
        return ""


def is_append(rel, old_text, new_text, tool):
    """Añadir al final (un ADR nuevo) no es modificar un ADR anterior."""
    current = read_repo_file(rel)
    if tool == "Write":
        return (new_text or "").rstrip().startswith(current.rstrip())
    if not old_text:
        return False
    return (new_text or "").startswith(old_text) and current.rstrip().endswith(old_text.rstrip())


# ---------------------------------------------------------------------------------------------
# Comandos de terminal
# ---------------------------------------------------------------------------------------------

HEREDOC = re.compile(r"<<-?\s*(['\"]?)(\w+)\1[^\n]*\n.*?\n\s*\2\s*(\n|$)", re.S)


def newlines_to_separators(text):
    """Convierte los saltos de línea fuera de comillas en `;` (separan comandos)."""
    out, quote, escape = [], None, False
    for c in text:
        if escape:
            out.append(c)
            escape = False
        elif c == "\\" and quote != "'":
            out.append(c)
            escape = True
        elif quote:
            out.append(c)
            if c == quote:
                quote = None
        elif c in ("'", '"'):
            out.append(c)
            quote = c
        elif c == "\n":
            out.append(" ; ")
        else:
            out.append(c)
    return "".join(out)


def split_segments(command):
    """Divide un comando en segmentos (argv) separados por ; && || | & y saltos de línea.

    Quita el cuerpo de los heredoc (mensajes de commit, scripts en línea). Devuelve None si el
    comando no se puede analizar.
    """
    text = newlines_to_separators(HEREDOC.sub("\n", command))
    try:
        lexer = shlex.shlex(text, posix=True, punctuation_chars=";&|<>()")
        lexer.whitespace_split = True
        lexer.commenters = "#"
        tokens = list(lexer)
    except ValueError:
        return None
    segments, current = [], []
    for tok in tokens:
        if tok and set(tok) <= set(";&|()"):
            if current:
                segments.append(current)
            current = []
        else:
            current.append(tok)
    if current:
        segments.append(current)
    return segments


def strip_redirections(argv):
    """Quita las redirecciones (`2>&1`, `> archivo`) de los argumentos de un programa."""
    out, i = [], 0
    while i < len(argv):
        tok = argv[i]
        if tok and set(tok) <= set("<>&"):
            if out and out[-1].isdigit():
                out.pop()
            i += 2
            continue
        out.append(tok)
        i += 1
    return out


def current_branch(directory):
    try:
        return subprocess.run(
            ["git", "-C", directory, "rev-parse", "--abbrev-ref", "HEAD"],
            capture_output=True, text=True, timeout=3,
        ).stdout.strip()
    except Exception:
        return ""


def is_main_ref(ref):
    return ref in ("main", "refs/heads/main")


def check_git(args, cwd):
    """args: lo que sigue a `git`."""
    i = 0
    while i < len(args) and args[i].startswith("-"):
        if args[i] in ("-C", "-c") and i + 1 < len(args):
            if args[i] == "-C":
                cwd = os.path.join(cwd, args[i + 1])
            i += 2
        else:
            i += 1
    if i >= len(args):
        return None
    sub, rest = args[i], args[i + 1:]
    if sub in ("filter-branch", "filter-repo"):
        return "deny", "reescribir la historia necesita autorización expresa"
    if sub == "add":
        if any(SECRET_FILE.search(a) for a in rest):
            return "deny", "los keystores nunca entran en el repositorio"
        return None
    if sub != "push":
        return None
    flags = [a for a in rest if a.startswith("-")]
    positional = [a for a in rest if not a.startswith("-")]
    if any(f in ("-f", "--force", "--force-if-includes") or f.startswith("--force-with-lease") for f in flags):
        return "deny", "forzar un push está prohibido sin autorización expresa"
    if any(f in ("-d", "--delete", "--mirror", "--all", "--prune") for f in flags):
        return "deny", "borrar o reescribir ramas remotas necesita autorización expresa"
    refspecs = positional[1:]
    if not refspecs:
        if current_branch(cwd) == "main":
            return "deny", "nunca se hace push directo a main"
        return None
    for spec in refspecs:
        if spec.startswith("+"):
            return "deny", "forzar un push está prohibido sin autorización expresa"
        if spec.startswith(":"):
            return "deny", "borrar ramas remotas necesita autorización expresa"
        src, _, dst = spec.partition(":")
        target = dst or src
        if target == "HEAD":
            target = current_branch(cwd)
        if is_main_ref(target):
            return "deny", "nunca se hace push directo a main"
    return None


def api_method(args):
    method = None
    has_fields = False
    for i, a in enumerate(args):
        if a in ("-X", "--method") and i + 1 < len(args):
            method = args[i + 1].upper()
        elif a.startswith("--method="):
            method = a.split("=", 1)[1].upper()
        elif a.startswith("-X") and len(a) > 2:
            method = a[2:].upper()
        elif a in ("-f", "-F", "--field", "--raw-field", "--input"):
            has_fields = True
    return method or ("POST" if has_fields else "GET")


def api_path(args):
    skip_next = {"-X", "--method", "-f", "-F", "--field", "--raw-field", "-H", "--header",
                 "--jq", "-q", "--template", "-t", "--input", "--hostname", "--cache"}
    i = 0
    while i < len(args):
        a = args[i]
        if a in skip_next:
            i += 2
            continue
        if a.startswith("-"):
            i += 1
            continue
        return a.lstrip("/")
    return ""


def check_gh(args):
    if not args:
        return None
    if args[0] == "secret":
        return "deny", "los secretos no se tocan"
    if args[0] == "pr" and len(args) > 1:
        if args[1] == "merge":
            return "ask", "fusionar un PR necesita la autorización expresa del autor"
        if args[1] == "edit" and any(a in ("--add-label", "--remove-label") for a in args) and any(LABEL in a for a in args):
            return "deny", f"la etiqueta {LABEL} solo la pone o quita el autor"
    if args[0] != "api":
        return None
    rest = args[1:]
    method, path = api_method(rest), api_path(rest)
    joined = " ".join(rest)
    if re.search(r"(^|/)(actions|dependabot|codespaces)/secrets\b|/environments/[^/]+/secrets\b", path):
        return "deny", "los secretos no se tocan"
    if re.search(r"/pulls/\d+/merge$|/pulls/\d+/ccr/auto_merge$", path) and method != "GET":
        return "ask", "fusionar un PR necesita la autorización expresa del autor"
    if method == "GET":
        return None
    if re.search(r"/merges$", path):
        return "deny", "fusionar ramas por la API no está permitido"
    if re.search(r"/git/refs\b", path) and (method in ("PATCH", "DELETE") or "refs/heads/main" in joined):
        return "deny", "mover o borrar ramas por la API necesita autorización expresa"
    if re.search(r"/contents/", path) and method in ("PUT", "DELETE"):
        return "deny", "escribir archivos por la API (directo a una rama) no está permitido"
    if re.search(r"/issues/\d+/labels(/|$)", path) and (LABEL in path or LABEL in joined):
        return "deny", f"la etiqueta {LABEL} solo la pone o quita el autor"
    if re.fullmatch(r"repos/[^/]+/[^/]+", path) or re.search(
        r"^repos/[^/]+/[^/]+/(branches/[^/]+/protection|collaborators|hooks|keys|actions/permissions|environments|rulesets)",
        path,
    ):
        return "deny", "cambiar la configuración del repositorio necesita autorización expresa"
    return None


def check_writes(argv, cwd):
    """Escrituras desde la terminal sobre archivos protegidos."""
    targets = []
    prog = os.path.basename(argv[0])
    for i, tok in enumerate(argv):
        if tok in (">", ">>") and i + 1 < len(argv):
            targets.append(argv[i + 1])
    if prog == "sed" and any(a == "-i" or a.startswith("-i") or a == "--in-place" for a in argv[1:]):
        targets += [a for a in argv[1:] if not a.startswith("-")]
    elif prog in WRITE_PROGRAMS:
        targets += [a for a in argv[1:] if not a.startswith("-")]
    elif prog == "git" and len(argv) > 1 and argv[1] in ("checkout", "restore") and "--" in argv:
        targets += argv[argv.index("--") + 1:]
    for target in targets:
        rel = repo_relative(target, cwd)
        if rel is None:
            continue
        if rel.startswith(".claude/"):
            return "deny", "el vigilante no se modifica desde la terminal; usa una edición normal"
        category = protected_category(rel, tool="Bash")
        if category == "forbidden":
            return "deny", "un esquema publicado o un keystore no se modifican"
        if category:
            return "ask", f"cambio sensible ({category}): necesita autorización expresa"
    return None


def check_bash(command, cwd, depth=0):
    segments = split_segments(command)
    if segments is None:
        return "allow", "comando no analizable"
    decisions = []
    for argv in segments:
        if not argv:
            continue
        prog = os.path.basename(argv[0])
        if prog == "cd" and len(argv) > 1:
            cwd = os.path.join(cwd, argv[1])
            continue
        if prog in ("bash", "sh") and "-c" in argv and depth < 2:
            idx = argv.index("-c")
            if idx + 1 < len(argv):
                decisions.append(check_bash(argv[idx + 1], cwd, depth + 1))
            continue
        result = None
        clean = strip_redirections(argv)
        if prog == "git":
            result = check_git(clean[1:], cwd)
        elif prog == "gh":
            result = check_gh(clean[1:])
        result = result or check_writes(argv, cwd)
        if result:
            decisions.append(result)
    for level in ("deny", "ask"):
        for d in decisions:
            if d and d[0] == level:
                return d
    return "allow", ""


# ---------------------------------------------------------------------------------------------
# Decisión
# ---------------------------------------------------------------------------------------------

def is_sentinel(command, word):
    return bool(re.fullmatch(rf"\s*echo\s+{word}\s*", command or ""))


def decide(event, mode):
    """Devuelve (decisión, motivo). decisión: allow, ask o deny."""
    tool = event.get("tool_name", "")
    data = event.get("tool_input") or {}
    cwd = event.get("cwd") or os.getcwd()
    if tool == "Bash":
        command = data.get("command", "")
        if is_sentinel(command, SENTINEL_DENY):
            return "deny", "centinela de validación del hook (deny)"
        if is_sentinel(command, SENTINEL_ASK):
            return "ask", "centinela de validación del hook (ask)"
        if mode == "sentinels":
            return "allow", ""
        return check_bash(command, cwd)
    if tool in ("Edit", "Write", "MultiEdit", "NotebookEdit") and mode != "sentinels":
        path = data.get("file_path") or data.get("notebook_path") or ""
        rel = repo_relative(path, cwd)
        if rel is None:
            return "allow", ""
        if tool == "MultiEdit":
            edits = data.get("edits") or []
            old = "\n".join(e.get("old_string", "") for e in edits)
            new = "\n".join(e.get("new_string", "") for e in edits)
        else:
            old, new = data.get("old_string", ""), data.get("new_string", data.get("content", ""))
        category = protected_category(rel, old, new, tool)
        if category == "forbidden":
            return "deny", "un esquema publicado o un keystore no se modifican"
        if category:
            return "ask", f"cambio sensible ({category}): necesita autorización expresa"
    return "allow", ""


def resolve_mode(arg_mode):
    mode = arg_mode if arg_mode in MODES else "observe"
    try:
        with open(MODE_FILE, encoding="utf-8") as f:
            file_mode = f.read().strip()
        if file_mode in MODES:
            mode = file_mode
    except OSError:
        pass
    if os.environ.get("KIRA_HOOK_MODE", "").strip().lower() in ("observe", "off"):
        mode = "observe"
    return mode


def log(mode, event, decision, reason):
    data = event.get("tool_input") or {}
    target = data.get("command") or data.get("file_path") or ""
    line = (f"{time.strftime('%Y-%m-%dT%H:%M:%S')} mode={mode} tool={event.get('tool_name')} "
            f"decision={decision} reason={reason!r} target={target[:200]!r}\n")
    try:
        with open(LOG, "a", encoding="utf-8") as f:
            f.write(line)
    except OSError:
        pass


def summary(path=LOG):
    counts = {}
    flagged = []
    try:
        with open(path, encoding="utf-8") as f:
            lines = f.read().splitlines()
    except OSError:
        return "Sin registro del vigilante en esta sesión."
    for line in lines:
        m = re.search(r"decision=(\w+)", line)
        if m:
            counts[m.group(1)] = counts.get(m.group(1), 0) + 1
            if m.group(1) != "allow":
                flagged.append(line)
    text = f"Vigilante: {len(lines)} decisiones; " + ", ".join(f"{k} {v}" for k, v in sorted(counts.items()))
    return "\n".join([text] + flagged)


def main(argv):
    if "--summary" in argv:
        print(summary())
        return 0
    arg_mode = argv[argv.index("--mode") + 1] if "--mode" in argv and argv.index("--mode") + 1 < len(argv) else "observe"
    mode = resolve_mode(arg_mode)
    try:
        event = json.load(sys.stdin)
    except (ValueError, OSError):
        log(mode, {}, "allow", "JSON ilegible")
        return 0
    try:
        decision, reason = decide(event, mode)
    except Exception as error:  # falla abierto
        decision, reason = "allow", f"error del vigilante: {error!r}"
    log(mode, event, decision, reason)
    if mode == "observe" or decision == "allow":
        return 0
    print(json.dumps({
        "hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": decision,
            "permissionDecisionReason": f"KIRA (DEV_PROTOCOL §4): {reason}",
        }
    }, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
