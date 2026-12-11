"""Hook PreToolUse del protocolo de desarrollo autónomo supervisado (docs/DEV_PROTOCOL.md §9, ADR-018).

Recibe en stdin el JSON de PreToolUse de Claude Code y decide:
- deny: operaciones prohibidas (forzar push, borrar ramas, push a main, secretos, la etiqueta
  sensible-autorizado, keystores, esquemas publicados).
- ask: operaciones que necesitan autorización expresa (fusionar un PR, editar protecciones).
- allow: todo lo demás (no emite nada y Claude Code sigue su flujo normal).

Modos (argumento --mode):
- observe: nunca bloquea; registra en /tmp/kira-hook.log lo que habría decidido.
- sentinels: solo actúa sobre `echo kira-hook-probe-deny` y `echo kira-hook-probe-ask`.
- enforce: aplica las reglas.

No es la única barrera de nada crítico: guards.yml y el proxy del entorno cubren lo mismo.
Si el JSON no se puede leer, no bloquea (falla abierto) y lo registra.
"""
import json
import os
import re
import sys
import time

LOG = "/tmp/kira-hook.log"
LABEL = "sensible-autorizado"

SENTINEL_DENY = re.compile(r"^\s*echo\s+kira-hook-probe-deny\s*$")
SENTINEL_ASK = re.compile(r"^\s*echo\s+kira-hook-probe-ask\s*$")

DENY_BASH = [
    (re.compile(r"\bgit\s+push\b[^|;&]*\s(-f|--force|--force-with-lease|--force-if-includes)\b|\bgit\s+push\b[^|;&]*\s\+\S"),
     "forzar un push está prohibido sin autorización expresa"),
    (re.compile(r"\bgit\s+push\b[^|;&]*\s(--delete|-d)\b|\bgit\s+push\b[^|;&]*\s:\S"),
     "borrar ramas remotas necesita autorización expresa"),
    (re.compile(r"\bgit\s+push\b[^|;&]*\s(\S+:)?(refs/heads/)?main\b(?!-)"),
     "nunca se hace push directo a main"),
    (re.compile(r"\bgit\s+(filter-branch|filter-repo)\b"), "reescribir la historia necesita autorización expresa"),
    (re.compile(r"/actions/secrets\b|\bgh\s+secret\b"), "los secretos no se tocan"),
    (re.compile(r"-X\s*DELETE\b[^|;&]*git/refs|git/refs[^|;&]*-X\s*DELETE\b"), "borrar ramas necesita autorización expresa"),
    (re.compile(r"\bissues/\d+/labels\b[^|;&]*" + LABEL + r"|" + LABEL + r"[^|;&]*\bissues/\d+/labels\b"),
     f"la etiqueta {LABEL} solo la pone o quita el autor"),
    (re.compile(r"\bgh\s+(pr|issue)\s+edit\b[^|;&]*--(add|remove)-label\b[^|;&]*" + LABEL),
     f"la etiqueta {LABEL} solo la pone o quita el autor"),
    (re.compile(r"\blabels/" + LABEL + r"\b"), f"la etiqueta {LABEL} solo la pone o quita el autor"),
    (re.compile(r"\bgit\s+add\b[^|;&]*\.(jks|keystore|p12|pfx)\b", re.I), "los keystores nunca entran en el repositorio"),
]
ASK_BASH = [
    (re.compile(r"\bpulls/\d+/merge\b|\bgh\s+pr\s+merge\b|\bpulls/\d+/ccr/auto_merge\b"),
     "fusionar un PR necesita la autorización expresa del autor"),
]

DENY_PATHS = [
    (re.compile(r"core/data/schemas/.+\.json$"), "un esquema publicado no se modifica"),
    (re.compile(r"\.(jks|keystore|p12|pfx)$", re.I), "los keystores nunca entran en el repositorio"),
]
ASK_PATHS = [
    (re.compile(r"(^|/)(CLAUDE\.md|docs/DEV_PROTOCOL\.md|\.github/workflows/(guards|android)\.yml|"
                r"\.github/scripts/(guards|test_guards|test_hook|count_tests)\.py|docs/SIGNING\.md)$|"
                r"(^|/)(buildSrc|\.claude)/"),
     "cambiar las protecciones o la firma necesita autorización expresa"),
    (re.compile(r"KiraDataLayer\.(android|ios)\.kt$|/db/KiraDatabase\.kt$|Migration[^/]*\.kt$"),
     "rutas de almacenamiento, esquema o migraciones necesitan autorización expresa"),
]


def decide(event, mode):
    """Devuelve (decisión, motivo). decisión: allow, ask o deny."""
    tool = event.get("tool_name", "")
    data = event.get("tool_input") or {}
    if tool == "Bash":
        command = data.get("command", "")
        if SENTINEL_DENY.match(command):
            return "deny", "centinela de validación del hook (deny)"
        if SENTINEL_ASK.match(command):
            return "ask", "centinela de validación del hook (ask)"
        if mode == "sentinels":
            return "allow", ""
        for pattern, reason in DENY_BASH:
            if pattern.search(command):
                return "deny", reason
        for pattern, reason in ASK_BASH:
            if pattern.search(command):
                return "ask", reason
    elif tool in ("Edit", "Write", "MultiEdit", "NotebookEdit") and mode != "sentinels":
        path = data.get("file_path") or data.get("notebook_path") or ""
        if path.startswith("/tmp/"):
            return "allow", ""
        for pattern, reason in DENY_PATHS:
            if pattern.search(path):
                if tool == "Write" and "schemas/" in path and not os.path.exists(path):
                    continue  # un esquema nuevo sí se puede crear (G2 exige la etiqueta)
                return "deny", reason
        for pattern, reason in ASK_PATHS:
            if pattern.search(path):
                return "ask", reason
    return "allow", ""


def log(mode, event, decision, reason):
    data = event.get("tool_input") or {}
    target = data.get("command") or data.get("file_path") or ""
    line = f"{time.strftime('%Y-%m-%dT%H:%M:%S')} mode={mode} tool={event.get('tool_name')} decision={decision} reason={reason!r} target={target[:200]!r}\n"
    try:
        with open(LOG, "a", encoding="utf-8") as f:
            f.write(line)
    except OSError:
        pass


def main(argv):
    mode = "observe"
    if "--mode" in argv:
        mode = argv[argv.index("--mode") + 1]
    try:
        event = json.load(sys.stdin)
    except (ValueError, OSError):
        log(mode, {}, "allow", "JSON ilegible")
        return 0
    decision, reason = decide(event, mode)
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
