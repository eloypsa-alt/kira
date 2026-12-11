"""Pruebas del hook PreToolUse (.claude/hooks/guard.py): cada regla decide lo esperado.

Ejecutar: python3 -m unittest discover -s .github/scripts -p "test_*.py"
"""
import importlib.util
import io
import json
import os
import unittest
from contextlib import redirect_stdout
from unittest import mock

HOOK = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".claude", "hooks", "guard.py")
spec = importlib.util.spec_from_file_location("kira_hook", HOOK)
hook = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hook)


def bash(command):
    return {"tool_name": "Bash", "tool_input": {"command": command}}


def edit(path, tool="Edit"):
    return {"tool_name": tool, "tool_input": {"file_path": path}}


class HookTest(unittest.TestCase):
    def decision(self, event, mode="enforce"):
        return hook.decide(event, mode)[0]

    def test_routine_commands_are_allowed(self):
        for command in [
            "git status --short",
            "git push -u origin ci/protocolo-autonomo",
            "git push -q -u origin fase-2/main-screen",
            "./gradlew testDebugUnitTest",
            "gh api repos/eloypsa-alt/kira/pulls/6",
            "git commit -q -m 'Protocolo · paso 4'",
        ]:
            self.assertEqual(self.decision(bash(command)), "allow", command)

    def test_forbidden_commands_are_denied(self):
        for command in [
            "git push --force origin x",
            "git push -f origin x",
            "git push --force-with-lease origin x",
            "git push origin +x",
            "git push origin --delete x",
            "git push origin :x",
            "git push origin main",
            "git push origin HEAD:main",
            "git push origin HEAD:refs/heads/main",
            "git filter-branch --tree-filter true",
            "gh api repos/o/r/actions/secrets/KIRA_X",
            "gh secret set X",
            "gh api -X DELETE repos/o/r/git/refs/heads/x",
            "gh api -X POST repos/o/r/issues/6/labels -f 'labels[]=" + hook.LABEL + "'",
            "git add -f app/kira-release.jks",
            "gh pr edit 6 --add-label " + hook.LABEL,
            "gh pr edit 6 --remove-label " + hook.LABEL,
            "gh api -X DELETE repos/o/r/issues/6/labels/" + hook.LABEL,
        ]:
            self.assertEqual(self.decision(bash(command)), "deny", command)

    def test_merge_asks(self):
        self.assertEqual(self.decision(bash("gh api -X PUT repos/o/r/pulls/6/merge -f merge_method=squash")), "ask")

    def test_edits(self):
        self.assertEqual(self.decision(edit("/home/user/kira/app/src/main/java/X.kt")), "allow")
        self.assertEqual(self.decision(edit("/home/user/kira/CLAUDE.md")), "ask")
        self.assertEqual(self.decision(edit("/home/user/kira/.github/workflows/android.yml")), "ask")
        self.assertEqual(self.decision(edit("/home/user/kira/.claude/settings.json", "Write")), "ask")
        self.assertEqual(self.decision(edit(
            "/home/user/kira/core/data/src/androidMain/kotlin/app/kira/core/data/KiraDataLayer.android.kt")), "ask")
        self.assertEqual(self.decision(edit(
            "/home/user/kira/core/data/schemas/app.kira.core.data.db.KiraDatabase/1.json")), "deny")
        self.assertEqual(self.decision(edit("/home/user/kira/app/key.jks", "Write")), "deny")
        self.assertEqual(self.decision(edit("/tmp/CLAUDE.md")), "allow")

    def test_sentinels_work_in_every_mode(self):
        for mode in ("sentinels", "enforce", "observe"):
            self.assertEqual(self.decision(bash("echo kira-hook-probe-deny"), mode), "deny")
            self.assertEqual(self.decision(bash("echo kira-hook-probe-ask"), mode), "ask")

    def test_sentinel_mode_ignores_real_rules(self):
        self.assertEqual(self.decision(bash("git push --force origin x"), "sentinels"), "allow")

    def run_main(self, event, mode):
        out = io.StringIO()
        with mock.patch("sys.stdin", io.StringIO(json.dumps(event))), redirect_stdout(out), \
                mock.patch.object(hook, "LOG", os.devnull):
            code = hook.main(["--mode", mode])
        return code, out.getvalue()

    def test_observe_never_blocks(self):
        code, out = self.run_main(bash("git push --force origin x"), "observe")
        self.assertEqual((code, out), (0, ""))

    def test_enforce_emits_decision(self):
        code, out = self.run_main(bash("git push --force origin x"), "enforce")
        self.assertEqual(code, 0)
        payload = json.loads(out)["hookSpecificOutput"]
        self.assertEqual(payload["hookEventName"], "PreToolUse")
        self.assertEqual(payload["permissionDecision"], "deny")

    def test_unreadable_input_fails_open(self):
        out = io.StringIO()
        with mock.patch("sys.stdin", io.StringIO("no es json")), redirect_stdout(out), \
                mock.patch.object(hook, "LOG", os.devnull):
            self.assertEqual(hook.main(["--mode", "enforce"]), 0)
        self.assertEqual(out.getvalue(), "")


if __name__ == "__main__":
    unittest.main()
