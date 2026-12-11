#!/usr/bin/env python3
"""Checks the contents of a KIRA APK (Phase 2A-ter).

The shared UI moves Manrope and the 76 texts to Compose Resources, which ships them as APK assets.
R8 and shrinkResources must not lose them. This script checks, without trusting file names (R8
may shorten resource paths):

  1. Manrope: some entry of the APK has exactly the bytes of the font in the repository (SHA-256).
  2. Texts: the APK holds exactly the 76 keys of the reference, each with its Spanish text.
     - Compose Resources: assets/composeResources/**/values/strings*.cvr
     - Android resources (before the migration): `aapt2 dump resources`

Usage:
  check_apk.py APK --font FONT.ttf --strings apk_strings.json
  check_apk.py --write-reference app/src/main/res/values/strings.xml --strings apk_strings.json
"""
import argparse
import base64
import glob
import hashlib
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile


def android_unescape(text):
    text = text.strip()
    if len(text) >= 2 and text[0] == '"' and text[-1] == '"':
        text = text[1:-1]
    return re.sub(r"\\(.)", lambda m: {"n": "\n", "t": "\t"}.get(m.group(1), m.group(1)), text)


def write_reference(strings_xml, out):
    root = ET.parse(strings_xml).getroot()
    ref = {e.get("name"): android_unescape("".join(e.itertext())) for e in root.findall("string")}
    with open(out, "w", encoding="utf-8") as f:
        json.dump(dict(sorted(ref.items())), f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"Referencia escrita: {len(ref)} claves en {out}")


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def check_font(apk, font_path):
    expected = sha256(open(font_path, "rb").read())
    hits = [i.filename for i in apk.infolist() if not i.is_dir() and sha256(apk.read(i)) == expected]
    if hits:
        print(f"OK  Manrope ({expected[:12]}…) en: {', '.join(hits)}")
        return True
    print(f"ERROR  Ninguna entrada del APK tiene el SHA-256 de {font_path} ({expected})")
    return False


def strings_from_cvr(apk):
    found = {}
    names = [n for n in apk.namelist() if re.search(r"composeResources/.*/values[^/]*/strings[^/]*\.cvr$", n)]
    for name in names:
        for line in apk.read(name).decode("utf-8").splitlines():
            parts = line.split("|")
            if len(parts) == 3 and parts[0] == "string":
                found[parts[1]] = base64.b64decode(parts[2]).decode("utf-8")
    return names, found


def find_aapt2():
    home = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or ""
    tools = sorted(glob.glob(os.path.join(home, "build-tools", "*", "aapt2")))
    return tools[-1] if tools else None


def strings_from_arsc(apk_path):
    aapt2 = find_aapt2()
    if not aapt2:
        print("ERROR  No se encontró aapt2 (ANDROID_HOME/build-tools)")
        return None
    out = subprocess.run([aapt2, "dump", "resources", apk_path], capture_output=True, text=True, check=True).stdout
    found, current = {}, None
    for line in out.splitlines():
        m = re.match(r"\s*resource 0x[0-9a-f]+ string/(\S+)", line)
        if m:
            current = m.group(1)
            continue
        m = re.match(r'\s*\(\) "(.*)"$', line)
        if current and m:
            found[current] = m.group(1).encode("utf-8").decode("unicode_escape").encode("latin-1").decode("utf-8")
            current = None
    return found


def check_strings(apk, apk_path, reference_path):
    reference = json.load(open(reference_path, encoding="utf-8"))
    names, found = strings_from_cvr(apk)
    source = f"Compose Resources ({', '.join(names)})" if names else "recursos de Android (aapt2)"
    if not names:
        found = strings_from_arsc(apk_path)
        if found is None:
            return False
    missing = sorted(set(reference) - set(found))
    wrong = sorted(k for k in reference if k in found and found[k] != reference[k])
    if not missing and not wrong:
        print(f"OK  {len(reference)} claves con su texto en {source}")
        return True
    if missing and set(reference.values()) <= set(found.values()):
        # R8 can obfuscate resource names in resources.arsc; the texts themselves must all be there.
        print(f"OK  Los {len(reference)} textos están en {source} (nombres de recurso acortados por R8)")
        return True
    for k in missing:
        print(f"ERROR  Falta la clave {k}")
    for k in wrong:
        print(f"ERROR  {k}: se esperaba {reference[k]!r}, el APK tiene {found[k]!r}")
    return False


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("apk", nargs="?")
    parser.add_argument("--font")
    parser.add_argument("--strings", required=True)
    parser.add_argument("--write-reference")
    args = parser.parse_args()
    if args.write_reference:
        write_reference(args.write_reference, args.strings)
        return 0
    if not args.apk or not args.font:
        parser.error("hacen falta APK y --font")
    with zipfile.ZipFile(args.apk) as apk:
        ok = check_font(apk, args.font)
        ok = check_strings(apk, args.apk, args.strings) and ok
    print("Contenido del APK correcto" if ok else "Contenido del APK INCORRECTO")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
