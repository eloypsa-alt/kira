"""Guardas del protocolo de desarrollo autónomo supervisado (docs/DEV_PROTOCOL.md §8, ADR-018).

Compara dos commits de un repositorio git y comprueba:

- G1, prohibido siempre (sin excepción): esquemas publicados de Room intactos, ninguna opción
  destructiva de Room en código Kotlin y ningún material secreto añadido.
- G2, cambios sensibles: firma, esquema y migraciones, rutas de almacenamiento, las propias
  protecciones y ADR anteriores. Solo pasan si el PR lleva la etiqueta `sensible-autorizado`.
- G3, coherencia de Room en el commit de llegada (sin excepción).

Uso:
  guards.py --base <sha> --head <sha> [--labels "a,b"] [--repo <ruta>]

Sale con 1 si alguna guarda falla. Escribe un resumen en $GITHUB_STEP_SUMMARY si existe.
Solo usa la biblioteca estándar de Python y git. No lee secretos.
"""
import argparse
import os
import re
import subprocess
import sys

LABEL = "sensible-autorizado"

SCHEMA_DIR = "core/data/schemas/"
SCHEMA_JSON_DIR = "core/data/schemas/app.kira.core.data.db.KiraDatabase/"
DATABASE_FILE = "core/data/src/commonMain/kotlin/app/kira/core/data/db/KiraDatabase.kt"
MIGRATION_TEST = "core/data/src/androidHostTest/kotlin/app/kira/core/data/MigrationTest.kt"
DECISIONS = "docs/DECISIONS.md"

# Se escriben por partes para que este archivo no se detecte a sí mismo.
DESTRUCTIVE_PATTERNS = [
    re.compile(r"\bfallbackToDestructive" + r"Migration\w*"),
    re.compile(r"\ballowDataLoss" + r"OnRecovery\b"),
    re.compile(r"\bexportSchema\s*=\s*" + r"false\b"),
]
SECRET_FILE = re.compile(r"\.(jks|keystore|p12|pfx)$", re.IGNORECASE)
PRIVATE_KEY = re.compile(r"-{5}BEGIN (?:[A-Z0-9]+ )*PRIVATE KEY-{5}")

SIGNING_FILES = {".github/workflows/android.yml", "docs/SIGNING.md"}
SIGNING_LINE = re.compile(
    r"signingConfig|applicationId|storeFile|storePassword|keyAlias|keyPassword|KIRA_SIGNING"
)
STORAGE_FILES = {
    "core/data/src/androidMain/kotlin/app/kira/core/data/KiraDataLayer.android.kt",
    "core/data/src/iosMain/kotlin/app/kira/core/data/KiraDataLayer.ios.kt",
}
STORAGE_LINE = re.compile(r"FILE_NAME|kira\.db|kira_preferences|getDatabasePath|NSApplicationSupportDirectory")
# Un archivo con estas anotaciones define el esquema: cualquier cambio puede cambiar el identityHash.
SCHEMA_SOURCE = re.compile(r"@(Entity|Database|DatabaseView|Fts3|Fts4)\b")
MIGRATION_SOURCE = re.compile(r"\b(Migration|AutoMigration)\s*\(")
# Configuración de Room y de las pruebas de migración (schemaDirectory, assets de MigrationTest).
SCHEMA_BUILD_FILES = {"core/data/build.gradle.kts"}
PROTECTION_FILES = {
    "CLAUDE.md",
    "docs/DEV_PROTOCOL.md",
    ".github/workflows/guards.yml",
    ".github/scripts/guards.py",
    ".github/scripts/test_guards.py",
    ".github/scripts/test_hook.py",
    ".github/scripts/hook_corpus.json",
    ".github/scripts/count_tests.py",
    ".github/scripts/find_simulator.py",
    ".github/workflows/multiplatform.yml",
}
PROTECTION_PREFIXES = ("buildSrc/", ".claude/")
# ADR-023: los recuentos esperados de iOS los ajusta Claude sin etiqueta, si es lo único que cambia.
IOS_COUNTS_FILE = ".github/workflows/multiplatform.yml"
IOS_COUNTS_LINE = re.compile(r'^\s*KIRA_EXPECTED_IOS_TESTS:\s*"[a-z/]+=\d+(,[a-z/]+=\d+)*"\s*$')


def git(repo, *args):
    return subprocess.run(
        ["git", "-C", repo, *args], check=True, capture_output=True, text=True
    ).stdout


def show(repo, rev, path):
    """Contenido de un archivo en un commit, o None si no existe."""
    try:
        return git(repo, "show", f"{rev}:{path}")
    except subprocess.CalledProcessError:
        return None


def changed_files(repo, base, head):
    """Lista de (estado, ruta) sin detección de renombres: un renombre es un borrado y un alta."""
    out = git(repo, "diff", "--name-status", "--no-renames", base, head)
    result = []
    for line in out.splitlines():
        status, path = line.split("\t", 1)
        result.append((status[0], path))
    return result


def changed_lines(repo, base, head, path):
    """Líneas añadidas y borradas de un archivo (sin las cabeceras del diff)."""
    out = git(repo, "diff", "-U0", "--no-renames", base, head, "--", path)
    lines = []
    for line in out.splitlines():
        if line.startswith(("+++", "---")):
            continue
        if line.startswith(("+", "-")):
            lines.append(line[1:])
    return lines


def added_lines(repo, base, head, path):
    out = git(repo, "diff", "-U0", "--no-renames", base, head, "--", path)
    return [l[1:] for l in out.splitlines() if l.startswith("+") and not l.startswith("+++")]


def strip_kotlin_comments(source):
    """Quita comentarios de Kotlin respetando las cadenas de texto simples."""
    out = []
    i, n = 0, len(source)
    in_string = False
    while i < n:
        c = source[i]
        if in_string:
            out.append(c)
            if c == "\\" and i + 1 < n:
                out.append(source[i + 1])
                i += 2
                continue
            if c == '"':
                in_string = False
            i += 1
        elif source.startswith("//", i):
            j = source.find("\n", i)
            i = n if j == -1 else j
        elif source.startswith("/*", i):
            depth, i = 1, i + 2
            while i < n and depth:
                if source.startswith("/*", i):
                    depth, i = depth + 1, i + 2
                elif source.startswith("*/", i):
                    depth, i = depth - 1, i + 2
                else:
                    i += 1
        else:
            if c == '"':
                in_string = True
            out.append(c)
            i += 1
    return "".join(out)


def is_test_source(path):
    """Pruebas de cualquier módulo (src/test, src/androidHostTest, src/iosTest, …)."""
    return bool(re.search(r"/src/(test|\w*Test)/", path))


def is_main_source(path):
    """Código de producción de :core:data (no las pruebas: src/test, src/*Test)."""
    return path.startswith("core/data/src/") and not re.match(r"core/data/src/(test|\w*Test)/", path)


class Report:
    def __init__(self):
        self.rows = []  # (grupo, estado, detalle)

    def add(self, group, ok, detail):
        self.rows.append((group, ok, detail))

    @property
    def failed(self):
        return any(ok is False for _, ok, _ in self.rows)

    def markdown(self):
        lines = ["## Guardas del protocolo (ADR-018)", "", "| Guarda | Resultado | Detalle |", "| --- | --- | --- |"]
        for group, ok, detail in self.rows:
            mark = {True: "OK", False: "FALLA", None: "Autorizado"}[ok]
            lines.append(f"| {group} | {mark} | {detail} |")
        return "\n".join(lines) + "\n"


def check_g1(repo, base, head, files, report):
    problems = []
    for status, path in files:
        if path.startswith(SCHEMA_DIR) and status in ("M", "D"):
            problems.append(f"esquema publicado {'modificado' if status == 'M' else 'borrado'}: `{path}`")
        if status != "D" and SECRET_FILE.search(path):
            problems.append(f"archivo de clave o certificado: `{path}`")
        if status != "D" and path.endswith((".kt", ".kts")) and not is_test_source(path):
            code = strip_kotlin_comments(show(repo, head, path) or "")
            for pattern in DESTRUCTIVE_PATTERNS:
                match = pattern.search(code)
                if match:
                    problems.append(f"`{match.group(0)}` en `{path}`")
        if status != "D":
            try:
                lines = added_lines(repo, base, head, path)
            except subprocess.CalledProcessError:
                lines = []
            if any(PRIVATE_KEY.search(l) for l in lines):
                problems.append(f"clave privada en `{path}`")
    if problems:
        for p in problems:
            report.add("G1 prohibido siempre", False, p)
    else:
        report.add("G1 prohibido siempre", True, "sin cambios prohibidos")


def sensitive_changes(repo, base, head, files):
    """Devuelve la lista de cambios sensibles (categoría, detalle)."""
    found = []
    for status, path in files:
        if path in SIGNING_FILES:
            found.append(("firma", f"`{path}`"))
        elif path == "app/build.gradle.kts":
            if any(SIGNING_LINE.search(l) for l in changed_lines(repo, base, head, path)):
                found.append(("firma", "líneas de firma o applicationId en `app/build.gradle.kts`"))
        if path.startswith(SCHEMA_DIR) and status == "A":
            found.append(("esquema", f"esquema nuevo `{path}`"))
        if path in SCHEMA_BUILD_FILES:
            found.append(("esquema", f"configuración de Room en `{path}`"))
        if is_main_source(path) and path.endswith(".kt"):
            sources = (show(repo, base, path) or "") + (show(repo, head, path) or "")
            if path == DATABASE_FILE or SCHEMA_SOURCE.search(sources):
                found.append(("esquema", f"definición del esquema en `{path}`"))
            if "Migration" in os.path.basename(path) or MIGRATION_SOURCE.search(sources):
                found.append(("migración", f"`{path}`"))
        if path in STORAGE_FILES:
            found.append(("rutas", f"`{path}`"))
        elif is_main_source(path) and any(
            STORAGE_LINE.search(l) for l in changed_lines(repo, base, head, path)
        ):
            found.append(("rutas", f"nombre o ruta de almacenamiento en `{path}`"))
        if path in PROTECTION_FILES or path.startswith(PROTECTION_PREFIXES):
            if not only_ios_counts(repo, base, head, status, path):
                found.append(("protecciones", f"`{path}`"))
        if path == DECISIONS:
            old = show(repo, base, path)
            new = show(repo, head, path) or ""
            if old is not None and not new.rstrip().startswith(old.rstrip()):
                found.append(("ADR anterior", "texto existente de `docs/DECISIONS.md` cambiado o borrado"))
    return found


def only_ios_counts(repo, base, head, status, path):
    """True si el cambio de multiplatform.yml se limita a subir o mantener los recuentos esperados de iOS.

    Compara el archivo entero: el de la base, con solo la línea de recuentos sustituida, debe ser idéntico al
    de llegada. Los módulos deben ser los mismos y ningún recuento puede bajar (son mínimos de count_tests.py).
    """
    if path != IOS_COUNTS_FILE or status != "M":
        return False
    old, new = show(repo, base, path), show(repo, head, path)
    if old is None or new is None:
        return False
    old_lines, new_lines = old.split("\n"), new.split("\n")
    old_idx = [i for i, l in enumerate(old_lines) if IOS_COUNTS_LINE.match(l)]
    new_idx = [i for i, l in enumerate(new_lines) if IOS_COUNTS_LINE.match(l)]
    if len(old_idx) != 1 or old_idx != new_idx:
        return False
    k = old_idx[0]
    if old_lines[:k] + [new_lines[k]] + old_lines[k + 1:] != new_lines:
        return False
    before, after = ios_counts(old_lines[k]), ios_counts(new_lines[k])
    return before.keys() == after.keys() and all(after[m] >= before[m] for m in before)


def ios_counts(line):
    value = line.split(":", 1)[1].strip().strip('"')
    return {m: int(n) for m, n in (item.split("=") for item in value.split(","))}


def check_g2(repo, base, head, files, labels, report):
    found = sensitive_changes(repo, base, head, files)
    if not found:
        report.add("G2 cambios sensibles", True, "ninguno")
        return
    authorized = LABEL in labels
    for category, detail in found:
        report.add(f"G2 {category}", None if authorized else False,
                   detail + ("" if authorized else f" (necesita la etiqueta `{LABEL}`)"))


def check_g3(repo, head, report):
    source = show(repo, head, DATABASE_FILE)
    if source is None:
        report.add("G3 coherencia de Room", False, f"no existe `{DATABASE_FILE}`")
        return
    match = re.search(r"const\s+val\s+VERSION\s*=\s*(\d+)", source)
    if not match:
        report.add("G3 coherencia de Room", False, "no se encuentra `const val VERSION`")
        return
    version = int(match.group(1))
    listing = git(repo, "ls-tree", "--name-only", head, SCHEMA_JSON_DIR)
    versions = sorted(
        int(m.group(1))
        for name in listing.splitlines()
        if (m := re.search(r"/(\d+)\.json$", name))
    )
    problems = []
    if not versions:
        problems.append("no hay esquemas exportados")
    else:
        if versions[-1] != version:
            problems.append(f"`VERSION` es {version} pero el esquema más alto es {versions[-1]}")
        missing = [v for v in range(1, version + 1) if v not in versions]
        if missing:
            problems.append(f"faltan los esquemas {missing}")
    if version > 1:
        code = ""
        listing = git(repo, "ls-tree", "-r", "--name-only", head, "core/data/src/commonMain/")
        for path in listing.splitlines():
            if path.endswith(".kt"):
                code += strip_kotlin_comments(show(repo, head, path) or "")
        for v in range(1, version):
            if not re.search(
                rf"Migration\(\s*{v}\s*,\s*{v + 1}\s*\)|MIGRATION_{v}_{v + 1}\b"
                rf"|AutoMigration\(\s*from\s*=\s*{v}\s*,\s*to\s*=\s*{v + 1}\s*[,)]",
                code,
            ):
                problems.append(f"no hay migración de {v} a {v + 1}")
        if show(repo, head, MIGRATION_TEST) is None:
            problems.append("no existe `MigrationTest`")
    if problems:
        for p in problems:
            report.add("G3 coherencia de Room", False, p)
    else:
        report.add("G3 coherencia de Room", True, f"versión {version}, esquemas {versions}")


def run(repo, base, head, labels):
    report = Report()
    files = changed_files(repo, base, head)
    check_g1(repo, base, head, files, report)
    check_g2(repo, base, head, files, labels, report)
    check_g3(repo, head, report)
    return report


def main(argv=None):
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", required=True)
    parser.add_argument("--head", required=True)
    parser.add_argument("--labels", default="")
    parser.add_argument("--repo", default=".")
    args = parser.parse_args(argv)
    labels = {l.strip() for l in args.labels.split(",") if l.strip()}
    report = run(args.repo, args.base, args.head, labels)
    text = report.markdown()
    print(text)
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as f:
            f.write(text)
    if report.failed:
        print("::error::Alguna guarda falló. Ver docs/DEV_PROTOCOL.md §5 y §8.")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
