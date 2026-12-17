#!/usr/bin/env python3
"""Walks the installed KIRA release build on an emulator (Phase 2A-ter, release-check.yml).

A wrong R8 rule does not break the build: it breaks navigation when a route cannot be
deserialized, and the app closes. This walk taps the 5 tabs, opens the drawer, enters a workspace
and a tool, goes back, and fails if the app stops or a screen does not show its text. It saves a
screenshot of each screen in the output folder.

Usage: walk_app.py OUTPUT_DIR
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PACKAGE = "app.kira.android"
ACTIVITY = f"{PACKAGE}/.MainActivity"


def adb(*args, check=True):
    return subprocess.run(["adb", *args], capture_output=True, text=True, check=check).stdout


def nodes():
    for _ in range(5):
        adb("shell", "uiautomator", "dump", "/sdcard/kira-ui.xml", check=False)
        xml = adb("exec-out", "cat", "/sdcard/kira-ui.xml", check=False)
        if xml.strip().startswith("<?xml"):
            return ET.fromstring(xml).iter("node")
        time.sleep(1)
    raise SystemExit("ERROR  uiautomator no pudo leer la pantalla")


def center(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    return (x1 + x2) // 2, (y1 + y2) // 2


def find(text=None, desc=None):
    hits = [n for n in nodes()
            if (text is not None and n.get("text") == text) or (desc is not None and n.get("content-desc") == desc)]
    return hits


def alive():
    if not adb("shell", "pidof", PACKAGE, check=False).strip():
        print(adb("logcat", "-d", "-b", "crash", check=False)[-4000:])
        raise SystemExit("ERROR  La app se cerró")


OUT = "."

# System dialogs that a slow CI emulator can show over the app ("System UI isn't responding").
# Tapping "Wait" dismisses them, but only when the dialog is about ANOTHER app: an ANR of KIRA
# itself is exactly what this walk must catch, so it fails instead.
SYSTEM_DIALOG_BUTTONS = ("Wait", "Esperar")


def dismiss_system_dialog():
    screen = list(nodes())
    buttons = [n for n in screen if n.get("text") in SYSTEM_DIALOG_BUTTONS and n.get("package") != PACKAGE]
    if not buttons:
        return False
    dialog_text = " ".join(n.get("text") or "" for n in screen if n.get("package") != PACKAGE)
    if "KIRA" in dialog_text or PACKAGE in dialog_text:
        diagnose("(diálogo de KIRA sin respuesta)")
        raise SystemExit(f"ERROR  KIRA no responde (ANR): {dialog_text[:200]!r}")
    print(f"AVISO  diálogo del sistema sobre otra app: {dialog_text[:200]!r}; se pulsa {buttons[0].get('text')!r}")
    x, y = center(buttons[0])
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(1.5)
    return True


def no_anr():
    """Fails if Android logged an ANR of KIRA at any point of the walk, even one that went away."""
    events = adb("logcat", "-d", "-b", "events", "-b", "main", "-b", "system", check=False)
    if any(f"ANR in {PACKAGE}" in line or ("am_anr" in line and PACKAGE in line) for line in events.splitlines()):
        raise SystemExit("ERROR  Android registró un ANR de KIRA durante el recorrido")


def diagnose(text):
    """Before failing, records what was really on screen, so a red run explains itself."""
    try:
        seen = sorted({(n.get("package"), n.get("text")) for n in nodes() if n.get("text")})
        print(f"DIAGNÓSTICO  textos en pantalla mientras se esperaba {text!r}: {seen[:40]}")
        resumed = [line.strip() for line in adb("shell", "dumpsys", "activity", "activities", check=False).splitlines()
                   if "mResumedActivity" in line or "topResumedActivity" in line]
        print("DIAGNÓSTICO  actividad en primer plano:", resumed[:2])
        with open(os.path.join(OUT, "fallo.png"), "wb") as f:
            f.write(screencap())
    except Exception as error:  # the diagnosis must never hide the real failure
        print(f"DIAGNÓSTICO  no se pudo completar: {error}")


def wait_for(text, timeout=20):
    end = time.time() + timeout
    while time.time() < end:
        alive()
        if find(text=text):
            return
        dismiss_system_dialog()
        time.sleep(1)
    diagnose(text)
    raise SystemExit(f"ERROR  No apareció el texto {text!r}")


def tap(text=None, desc=None, lowest=False, timeout=15):
    # The CI emulator's own launcher can hang ("Pixel Launcher isn't responding") and its dialog
    # covers KIRA at any moment; dismiss it and look again before giving up.
    end = time.time() + timeout
    hits = find(text=text, desc=desc)
    while not hits and time.time() < end:
        dismiss_system_dialog()
        time.sleep(1)
        hits = find(text=text, desc=desc)
    if not hits:
        diagnose(text or desc)
        raise SystemExit(f"ERROR  No se encontró {text or desc!r} para pulsar")
    node = max(hits, key=lambda n: center(n)[1]) if lowest else hits[0]
    x, y = center(node)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(1.5)


def scroll_until(text=None, desc=None, tries=8):
    for _ in range(tries):
        if find(text=text, desc=desc):
            return
        dismiss_system_dialog()
        adb("shell", "input", "swipe", "540", "1700", "540", "700", "300")
        time.sleep(1)
    raise SystemExit(f"ERROR  No apareció {text or desc!r} al desplazar")


def screencap():
    return subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, check=True).stdout


def shot(out, name, timeout=10):
    """Saves the screen once it has settled: two captures in a row, half a second apart, are identical.
    Without this the first capture can land in the middle of the system's launch animation."""
    previous = screencap()
    deadline = time.time() + timeout
    while time.time() < deadline:
        time.sleep(0.5)
        current = screencap()
        if current == previous:
            break
        previous = current
    else:
        print(f"AVISO  {name}: la pantalla no se estabilizó en {timeout} s; se guarda la última captura")
    with open(os.path.join(out, f"{name}.png"), "wb") as f:
        f.write(previous)
    print(f"OK  {name}")


def main():
    global OUT
    out = OUT = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    adb("logcat", "-c", check=False)
    adb("shell", "am", "start", "-W", "-n", ACTIVITY)
    # The first cold start of a release build on a CI emulator can take more than a minute
    # (4 timeouts at 60 s in Phase 2B, all green on re-run).
    home = "PRÓXIMO COMPROMISO"  # Phase 2D: Inicio has no kicker; its first card label marks it.
    wait_for(home, timeout=150)
    shot(out, "01_inicio")
    for i, (tab, kicker) in enumerate([
        ("Keep", "NOTAS · EDITOR"),
        ("Calendar", "AGENDA · TIEMPO"),
        ("Plan", "TAREAS · OBJETIVOS"),
        ("Núcleo", "ARCHIVOS · SEMESTRES"),
    ], start=2):
        tap(text=tab, lowest=True)
        wait_for(kicker)
        shot(out, f"{i:02d}_{tab.lower().replace('ú', 'u')}")
    tap(text="Inicio", lowest=True)
    wait_for(home)
    # Side menu and a tool. Tools live only in the side menu (Phase 2C).
    tap(desc="Abrir menú de espacios y herramientas")
    wait_for("Herramientas")
    shot(out, "06_cajon")
    scroll_until("Focus")
    tap(text="Focus")
    wait_for("CONCENTRACIÓN")
    shot(out, "08_focus")
    tap(desc="Volver")
    wait_for(home)
    # A workspace from its card on Inicio (Phase 2D, decision V3). With the menu closed, "Academic"
    # is only on Inicio.
    # Inicio's sphere selector (decision V6): the front sphere is Academic; tapping it opens the space.
    scroll_until(desc="Academic")
    tap(desc="Academic")
    wait_for("ESTUDIO")
    shot(out, "07_academic")
    tap(desc="Volver")
    alive()
    no_anr()
    print("Recorrido completo: 5 pestañas, cajón, una herramienta y un espacio desde Inicio, sin cierres")
    return 0


if __name__ == "__main__":
    sys.exit(main())
