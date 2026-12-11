"""Pruebas del vigilante local (.claude/hooks/guard.py).

- Corpus (hook_corpus.json): cada comando y cada edición reciben la decisión esperada en modo enforce.
- Modos, interruptor de emergencia, salida JSON, fallo abierto y resumen del registro.

Ejecutar: python3 -m unittest discover -s .github/scripts -p "test_*.py"
"""
import importlib.util
import io
import json
import os
import tempfile
import unittest
from contextlib import redirect_stdout
from unittest import mock

HERE = os.path.dirname(os.path.abspath(__file__))
HOOK = os.path.join(HERE, "..", "..", ".claude", "hooks", "guard.py")
spec = importlib.util.spec_from_file_location("kira_hook", HOOK)
hook = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hook)

with open(os.path.join(HERE, "hook_corpus.json"), encoding="utf-8") as f:
    CORPUS = json.load(f)


def fill(text):
    return text.replace("{repo}", hook.REPO)


def bash(command, cwd=None):
    return {"tool_name": "Bash", "tool_input": {"command": fill(command)}, "cwd": cwd or hook.REPO}


def edit(tool, path, old="", new=""):
    data = {"file_path": fill(path)}
    if tool == "Write":
        data["content"] = new
    else:
        data.update(old_string=old, new_string=new)
    return {"tool_name": tool, "tool_input": data, "cwd": hook.REPO}


class CorpusTest(unittest.TestCase):
    def setUp(self):
        # Los pushes sin rama explícita se evalúan como si la rama actual fuera de trabajo.
        patcher = mock.patch.object(hook, "current_branch", return_value="ci/vigilante")
        patcher.start()
        self.addCleanup(patcher.stop)

    def test_bash_corpus(self):
        wrong = []
        for expected, command in CORPUS["bash"]:
            got = hook.decide(bash(command), "enforce")[0]
            if got != expected:
                wrong.append(f"{command!r}: esperado {expected}, obtenido {got}")
        self.assertEqual(wrong, [], "\n".join(wrong))

    def test_edit_corpus(self):
        wrong = []
        for expected, tool, path, old, new in CORPUS["edit"]:
            got = hook.decide(edit(tool, path, old, new), "enforce")[0]
            if got != expected:
                wrong.append(f"{tool} {path}: esperado {expected}, obtenido {got}")
        self.assertEqual(wrong, [], "\n".join(wrong))

    def test_routine_commands_never_blocked(self):
        routine = [c for e, c in CORPUS["bash"] if e == "allow"]
        self.assertGreaterEqual(len(routine), 25)


class BranchTest(unittest.TestCase):
    def test_push_without_refspec_on_main_is_denied(self):
        with mock.patch.object(hook, "current_branch", return_value="main"):
            self.assertEqual(hook.decide(bash("git push"), "enforce")[0], "deny")
            self.assertEqual(hook.decide(bash("git push origin HEAD"), "enforce")[0], "deny")
            self.assertEqual(hook.decide(bash("git push 2>&1 | tail -1"), "enforce")[0], "deny")

    def test_push_without_refspec_on_branch_is_allowed(self):
        with mock.patch.object(hook, "current_branch", return_value="fase-2/x"):
            self.assertEqual(hook.decide(bash("git push"), "enforce")[0], "allow")
            self.assertEqual(hook.decide(bash("git push origin HEAD"), "enforce")[0], "allow")


class DecisionsAppendTest(unittest.TestCase):
    def test_appending_a_new_adr_is_allowed(self):
        rel = "docs/DECISIONS.md"
        current = hook.read_repo_file(rel)
        tail = current.rstrip()[-80:]
        event = edit("Edit", "{repo}/" + rel, tail, tail + "\n\n## ADR-099 · Nueva\n\n- Decisión: x.")
        self.assertEqual(hook.decide(event, "enforce")[0], "allow")
        event = edit("Write", "{repo}/" + rel, "", current.rstrip() + "\n\n## ADR-099 · Nueva\n")
        self.assertEqual(hook.decide(event, "enforce")[0], "allow")


class ModeTest(unittest.TestCase):
    def test_sentinels_work_in_every_mode(self):
        for mode in hook.MODES:
            self.assertEqual(hook.decide(bash("echo kira-hook-probe-deny"), mode)[0], "deny")
            self.assertEqual(hook.decide(bash("echo kira-hook-probe-ask"), mode)[0], "ask")

    def test_sentinel_mode_ignores_real_rules(self):
        self.assertEqual(hook.decide(bash("git push --force origin x"), "sentinels")[0], "allow")
        self.assertEqual(hook.decide(edit("Edit", "{repo}/CLAUDE.md", "a", "b"), "sentinels")[0], "allow")

    def test_mode_file_overrides_argument(self):
        with tempfile.NamedTemporaryFile("w", delete=False) as f:
            f.write("enforce\n")
        try:
            with mock.patch.object(hook, "MODE_FILE", f.name), mock.patch.dict(os.environ, {}, clear=False):
                os.environ.pop("KIRA_HOOK_MODE", None)  # dentro de patch.dict: se restaura al salir
                self.assertEqual(hook.resolve_mode("observe"), "enforce")
        finally:
            os.unlink(f.name)

    def test_missing_mode_file_uses_argument(self):
        with mock.patch.object(hook, "MODE_FILE", "/nonexistent/mode"), mock.patch.dict(os.environ, {}, clear=False):
            os.environ.pop("KIRA_HOOK_MODE", None)
            self.assertEqual(hook.resolve_mode("sentinels"), "sentinels")
            self.assertEqual(hook.resolve_mode("raro"), "observe")

    def test_emergency_switch_only_lowers(self):
        with mock.patch.object(hook, "MODE_FILE", "/nonexistent/mode"):
            with mock.patch.dict(os.environ, {"KIRA_HOOK_MODE": "observe"}):
                self.assertEqual(hook.resolve_mode("enforce"), "observe")
            with mock.patch.dict(os.environ, {"KIRA_HOOK_MODE": "off"}):
                self.assertEqual(hook.resolve_mode("enforce"), "observe")
            with mock.patch.dict(os.environ, {"KIRA_HOOK_MODE": "enforce"}):
                self.assertEqual(hook.resolve_mode("observe"), "observe")

    def test_repository_mode_file_is_known(self):
        # Etapa 2 (DEV_PROTOCOL §9): solo los centinelas actúan.
        with open(hook.MODE_FILE, encoding="utf-8") as f:
            self.assertEqual(f.read().strip(), "sentinels")


class MainTest(unittest.TestCase):
    def run_main(self, payload, mode, env=None):
        out = io.StringIO()
        stdin = io.StringIO(payload if isinstance(payload, str) else json.dumps(payload))
        with mock.patch("sys.stdin", stdin), redirect_stdout(out), \
                mock.patch.object(hook, "LOG", os.devnull), \
                mock.patch.object(hook, "MODE_FILE", "/nonexistent/mode"), \
                mock.patch.dict(os.environ, env or {}, clear=False):
            if not env:
                os.environ.pop("KIRA_HOOK_MODE", None)
            code = hook.main(["--mode", mode])
        return code, out.getvalue()

    def test_observe_never_blocks(self):
        self.assertEqual(self.run_main(bash("git push --force origin x"), "observe"), (0, ""))

    def test_enforce_emits_decision(self):
        code, out = self.run_main(bash("git push --force origin x"), "enforce")
        payload = json.loads(out)["hookSpecificOutput"]
        self.assertEqual((code, payload["hookEventName"], payload["permissionDecision"]),
                         (0, "PreToolUse", "deny"))

    def test_emergency_switch_in_main(self):
        self.assertEqual(self.run_main(bash("git push --force origin x"), "enforce",
                                       {"KIRA_HOOK_MODE": "observe"}), (0, ""))

    def test_unreadable_input_fails_open(self):
        self.assertEqual(self.run_main("no es json", "enforce"), (0, ""))
        self.assertEqual(self.run_main({"tool_name": "Bash", "tool_input": "texto"}, "enforce"), (0, ""))
        self.assertEqual(self.run_main(["lista"], "enforce"), (0, ""))

    def test_internal_error_fails_open(self):
        with mock.patch.object(hook, "decide", side_effect=RuntimeError("x")):
            self.assertEqual(self.run_main(bash("git push --force origin x"), "enforce"), (0, ""))


class SummaryTest(unittest.TestCase):
    def test_summary_counts_and_lists_flagged(self):
        with tempfile.NamedTemporaryFile("w", delete=False) as f:
            f.write("t mode=observe tool=Bash decision=allow reason='' target='git status'\n")
            f.write("t mode=observe tool=Bash decision=deny reason='x' target='git push -f'\n")
        try:
            text = hook.summary(f.name)
        finally:
            os.unlink(f.name)
        self.assertIn("2 decisiones", text)
        self.assertIn("deny 1", text)
        self.assertIn("git push -f", text)

    def test_summary_without_log(self):
        self.assertIn("Sin registro", hook.summary("/nonexistent/log"))


if __name__ == "__main__":
    unittest.main()
