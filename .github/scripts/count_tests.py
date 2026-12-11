"""Counts the tests that actually executed (skipped ones excluded) in each module's JUnit XML
results for a test task, prints the real numbers and fails if any module is below its minimum.

Usage: count_tests.py <testTask> "core/domain=9,core/data=7"
"""
import glob
import re
import sys

task, spec = sys.argv[1], sys.argv[2]
failed = False
total = 0
for entry in filter(None, (p.strip() for p in spec.split(","))):
    module, expected = entry.split("=")
    executed = 0
    for path in glob.glob(f"{module}/build/test-results/{task}/TEST-*.xml"):
        xml = open(path, encoding="utf-8").read()
        executed += len(re.findall(r"<testcase\b", xml)) - len(re.findall(r"<skipped\b", xml))
    total += executed
    status = "OK" if executed >= int(expected) else "FALTAN PRUEBAS"
    print(f"KIRA_TEST_COUNT {module} {task}: {executed} pruebas ejecutadas (mínimo {expected}) {status}")
    if executed < int(expected):
        failed = True
print(f"KIRA_TEST_COUNT total {task}: {total}")
sys.exit(1 if failed else 0)
