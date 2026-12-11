"""Prints KIRA_IOS_SIMULATOR_ID=<udid> for an available simulator with the exact device name
and iOS version. Fails with a clear message instead of falling back to another version."""
import json
import subprocess
import sys

name, version = sys.argv[1], sys.argv[2]


def simctl(*args):
    return json.loads(subprocess.check_output(["xcrun", "simctl", "list", *args, "-j"]))


runtimes = [
    r for r in simctl("runtimes")["runtimes"]
    if r.get("platform", "iOS") == "iOS" and r.get("version") == version and r.get("isAvailable")
]
if not runtimes:
    print(f"::error::No available iOS {version} simulator runtime on this image.", file=sys.stderr)
    sys.exit(1)

runtime_id = runtimes[0]["identifier"]
devices = [
    d for d in simctl("devices")["devices"].get(runtime_id, [])
    if d.get("name") == name and d.get("isAvailable")
]
if not devices:
    print(f"::error::No available '{name}' simulator for iOS {version} ({runtime_id}).", file=sys.stderr)
    sys.exit(1)

udid = devices[0]["udid"]
print(f"Using {name}, iOS {version}, {runtime_id}, {udid}", file=sys.stderr)
print(f"KIRA_IOS_SIMULATOR_ID={udid}")
