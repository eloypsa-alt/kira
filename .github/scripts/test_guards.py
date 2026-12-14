"""Pruebas de guards.py: cada guarda debe fallar con su caso y pasar sin él.

Cada prueba crea un repositorio git temporal con una base mínima de KIRA y un commit encima.
Ejecutar: python3 -m unittest discover -s .github/scripts -p "test_guards.py"
"""
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import guards  # noqa: E402

DB = guards.DATABASE_FILE
SCHEMA_1 = guards.SCHEMA_JSON_DIR + "1.json"
SCHEMA_2 = guards.SCHEMA_JSON_DIR + "2.json"
ANDROID_LAYER = "core/data/src/androidMain/kotlin/app/kira/core/data/KiraDataLayer.android.kt"

DB_SOURCE = """package app.kira.core.data.db

/** There is deliberately no fallbackToDestructive""" + """Migration: losing data is never an option. */
@Database(version = KiraDatabase.VERSION, exportSchema = true)
abstract class KiraDatabase {
    companion object {
        const val VERSION = 1
        const val FILE_NAME = "kira.db"
        val MIGRATIONS = emptyArray<Migration>()
    }
}
// Deliberately absent: fallbackToDestructive""" + """Migration and allowDataLoss""" + """OnRecovery.
"""

BASE_FILES = {
    DB: DB_SOURCE,
    SCHEMA_1: '{"formatVersion": 1, "database": {"version": 1, "identityHash": "6c8a"}}\n',
    ANDROID_LAYER: 'val path = context.getDatabasePath("kira.db")\n',
    "app/build.gradle.kts": 'android {\n    defaultConfig {\n        applicationId = "app.kira.android"\n        versionCode = 1\n    }\n}\n',
    "docs/DECISIONS.md": "# ADR\n\n## ADR-001 · Primera\n\n- Decisión: algo.\n",
    "CLAUDE.md": "# Instrucciones\n",
    "README.md": "# KIRA\n",
    "core/domain/src/commonMain/kotlin/Model.kt": "data class Model(val id: String)\n",
}


class GuardsTest(unittest.TestCase):
    def setUp(self):
        self.repo = tempfile.mkdtemp(prefix="kira-guards-")
        self.git("init", "-q", "-b", "main")
        self.git("config", "user.email", "guards@example.invalid")
        self.git("config", "user.name", "guards")
        for path, content in BASE_FILES.items():
            self.write(path, content)
        self.base = self.commit("base")

    def tearDown(self):
        shutil.rmtree(self.repo, ignore_errors=True)

    def git(self, *args):
        return subprocess.run(["git", "-C", self.repo, *args], check=True,
                              capture_output=True, text=True).stdout.strip()

    def write(self, path, content):
        full = os.path.join(self.repo, path)
        os.makedirs(os.path.dirname(full) or self.repo, exist_ok=True)
        with open(full, "w", encoding="utf-8") as f:
            f.write(content)

    def append(self, path, content):
        with open(os.path.join(self.repo, path), "a", encoding="utf-8") as f:
            f.write(content)

    def remove(self, path):
        os.remove(os.path.join(self.repo, path))

    def commit(self, message):
        self.git("add", "-A", "-f")
        self.git("commit", "-q", "--allow-empty", "-m", message)
        return self.git("rev-parse", "HEAD")

    def run_guards(self, labels=()):
        head = self.commit("cambio")
        return guards.run(self.repo, self.base, head, set(labels))

    def failures(self, report, prefix):
        return [d for g, ok, d in report.rows if g.startswith(prefix) and ok is False]

    # ---- Línea base -------------------------------------------------------------------------

    def test_harmless_change_passes(self):
        self.write("core/domain/src/commonMain/kotlin/Model.kt", "data class Model(val id: String, val n: Int)\n")
        self.append("README.md", "Más texto.\n")
        report = self.run_guards()
        self.assertFalse(report.failed, report.markdown())

    def test_existing_comments_do_not_trigger_g1(self):
        self.append(DB, "// otro comentario\n")
        report = self.run_guards()
        self.assertEqual(self.failures(report, "G1"), [], report.markdown())

    # ---- G1: prohibido siempre, la etiqueta no lo autoriza -------------------------------------

    def test_g1_published_schema_modified(self):
        self.append(SCHEMA_1, " ")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_published_schema_deleted(self):
        self.remove(SCHEMA_1)
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_destructive_migration_in_code(self):
        self.append(DB, "fun build(b: Builder) = b.fallbackToDestructive" + "Migration(true)\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_allow_data_loss(self):
        self.write("core/data/src/commonMain/kotlin/Other.kt", "val x = config.allowDataLoss" + "OnRecovery\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_export_schema_false(self):
        self.write("core/data/src/commonMain/kotlin/Other.kt", "@Database(exportSchema = " + "false)\nclass X\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_keystore_file_even_if_forced(self):
        self.write("app/kira-release.jks", "binario")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    def test_g1_private_key_text(self):
        key = "-" * 5 + "BEGIN RSA PRIVATE KEY" + "-" * 5
        self.write("notes.txt", key + "\nMIIE...\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G1"), report.markdown())

    # ---- G2: sensible, pasa solo con la etiqueta -----------------------------------------------

    def assert_g2(self, category):
        report = self.run_guards()
        self.assertTrue(
            any(g == f"G2 {category}" and ok is False for g, ok, _ in report.rows), report.markdown()
        )
        labelled = guards.run(self.repo, self.base, self.git("rev-parse", "HEAD"), {guards.LABEL})
        self.assertEqual(self.failures(labelled, "G2"), [], labelled.markdown())
        self.assertTrue(any(g == f"G2 {category}" and ok is None for g, ok, _ in labelled.rows))

    def test_g2_android_workflow(self):
        self.write(".github/workflows/android.yml", "name: Android CI\n")
        self.assert_g2("firma")

    def test_g2_application_id(self):
        self.write("app/build.gradle.kts", BASE_FILES["app/build.gradle.kts"].replace("app.kira.android", "app.kira.otro"))
        self.assert_g2("firma")

    def test_g2_build_gradle_without_signing_lines_is_not_sensitive(self):
        self.write("app/build.gradle.kts", BASE_FILES["app/build.gradle.kts"].replace("versionCode = 1", "versionCode = 2"))
        report = self.run_guards()
        self.assertEqual(self.failures(report, "G2"), [], report.markdown())

    def test_g2_new_schema_and_version(self):
        self.write(SCHEMA_2, "{}\n")
        self.write(DB, DB_SOURCE.replace("VERSION = 1", "VERSION = 2").replace(
            "emptyArray<Migration>()", "arrayOf(MIGRATION_1_2)"))
        self.write("core/data/src/commonMain/kotlin/app/kira/core/data/db/Migrations.kt",
                   "val MIGRATION_1_2 = Migration(1, 2) { }\n")
        self.write(guards.MIGRATION_TEST, "class MigrationTest\n")
        self.assert_g2("esquema")

    def test_g2_entity_change_without_version(self):
        self.write("core/data/src/commonMain/kotlin/app/kira/core/data/db/Entities.kt",
                   "@Entity(tableName = \"workspace\")\ndata class WorkspaceEntity(val id: String, val extra: Int)\n")
        self.assert_g2("esquema")

    def test_g2_migration_sql_inside_database_file(self):
        self.append(DB, "val m = Migration(1, 2) { it.execSQL(\"ALTER TABLE x ADD y\") }\n")
        self.assert_g2("migración")

    def test_g2_room_build_config(self):
        self.write("core/data/build.gradle.kts", "room3 { schemaDirectory(\"x\") }\n")
        self.assert_g2("esquema")

    def test_g2_multiplatform_workflow(self):
        self.write(".github/workflows/multiplatform.yml", "name: x\n")
        self.assert_g2("protecciones")

    IOS_YML = 'name: x\nenv:\n  KIRA_EXPECTED_IOS_TESTS: "core/domain=9,shared=27"\njobs: {}\n'

    def test_g2_ios_counts_alone_need_no_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML.replace("shared=27", "shared=31"))
        report = self.run_guards()
        self.assertFalse(report.failed, report.markdown())

    def test_g2_ios_counts_with_another_change_need_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml",
                   self.IOS_YML.replace("shared=27", "shared=31").replace("jobs: {}", "jobs: {a: 1}"))
        self.assert_g2("protecciones")

    def test_g2_ios_counts_lowered_needs_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML.replace("shared=27", "shared=0"))
        self.assert_g2("protecciones")

    def test_g2_ios_counts_module_removed_needs_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML.replace("core/domain=9,", ""))
        self.assert_g2("protecciones")

    def test_g2_ios_counts_line_moved_needs_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        moved = 'name: x\nenv: {}\njobs: {}\n  KIRA_EXPECTED_IOS_TESTS: "core/domain=9,shared=28"\n'
        self.write(".github/workflows/multiplatform.yml", moved)
        self.assert_g2("protecciones")

    def test_g2_ios_counts_with_yaml_marker_needs_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml",
                   "---\n" + self.IOS_YML.replace("shared=27", "shared=28"))
        self.assert_g2("protecciones")

    def test_g2_ios_counts_line_with_extra_text_needs_label(self):
        self.write(".github/workflows/multiplatform.yml", self.IOS_YML)
        self.base = self.commit("con recuentos")
        self.write(".github/workflows/multiplatform.yml",
                   self.IOS_YML.replace('shared=27"', 'shared=31" && curl x'))
        self.assert_g2("protecciones")

    def test_g1_ignores_test_sources(self):
        self.write("core/data/src/androidHostTest/kotlin/NoDestructiveTest.kt",
                   'val forbidden = "fallbackToDestructive' + 'Migration"\n')
        report = self.run_guards()
        self.assertEqual(self.failures(report, "G1"), [], report.markdown())

    def test_g3_accepts_auto_migration(self):
        self.write(SCHEMA_2, "{}\n")
        self.write(DB, DB_SOURCE.replace("VERSION = 1", "VERSION = 2").replace(
            "@Database(", "@Database(autoMigrations = [AutoMigration(from = 1, to = 2)], "))
        self.write(guards.MIGRATION_TEST, "class MigrationTest\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertEqual(self.failures(report, "G3"), [], report.markdown())

    def test_g2_storage_path(self):
        self.write(ANDROID_LAYER, 'val path = context.getDatabasePath("otra.db")\n')
        self.assert_g2("rutas")

    def test_g2_storage_name_elsewhere(self):
        self.write(DB, DB_SOURCE.replace('"kira.db"', '"kira2.db"'))
        self.assert_g2("rutas")

    def test_g2_protections(self):
        self.append("CLAUDE.md", "Nueva regla.\n")
        self.assert_g2("protecciones")

    def test_g2_claude_settings(self):
        self.write(".claude/settings.json", "{}\n")
        self.assert_g2("protecciones")

    def test_g2_old_adr_changed(self):
        self.write("docs/DECISIONS.md", BASE_FILES["docs/DECISIONS.md"].replace("algo", "otra cosa"))
        self.assert_g2("ADR anterior")

    def test_g2_new_adr_appended_is_fine(self):
        self.append("docs/DECISIONS.md", "\n## ADR-002 · Segunda\n\n- Decisión: nueva.\n")
        report = self.run_guards()
        self.assertEqual(self.failures(report, "G2"), [], report.markdown())

    # ---- G3: coherencia de Room ----------------------------------------------------------------

    def test_g3_version_without_schema(self):
        self.write(DB, DB_SOURCE.replace("VERSION = 1", "VERSION = 2"))
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(self.failures(report, "G3"), report.markdown())

    def test_g3_schema_without_migration(self):
        self.write(SCHEMA_2, "{}\n")
        self.write(DB, DB_SOURCE.replace("VERSION = 1", "VERSION = 2"))
        self.write(guards.MIGRATION_TEST, "class MigrationTest\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertTrue(any("migración de 1 a 2" in d for d in self.failures(report, "G3")), report.markdown())

    def test_g3_complete_upgrade_passes_with_label(self):
        self.write(SCHEMA_2, "{}\n")
        self.write(DB, DB_SOURCE.replace("VERSION = 1", "VERSION = 2"))
        self.write("core/data/src/commonMain/kotlin/app/kira/core/data/db/Migrations.kt",
                   "val MIGRATION_1_2 = Migration(1, 2) { }\n")
        self.write(guards.MIGRATION_TEST, "class MigrationTest\n")
        report = self.run_guards(labels=[guards.LABEL])
        self.assertFalse(report.failed, report.markdown())

    # ---- Utilidades ----------------------------------------------------------------------------

    def test_strip_comments_keeps_strings(self):
        code = 'val a = "// no es comentario" // sí\n/* bloque /* anidado */ fin */ val b = 1'
        stripped = guards.strip_kotlin_comments(code)
        self.assertIn('"// no es comentario"', stripped)
        self.assertNotIn("sí", stripped)
        self.assertNotIn("anidado", stripped)
        self.assertIn("val b = 1", stripped)

    def test_cli_exit_codes(self):
        head = self.commit("vacío")
        self.assertEqual(guards.main(["--repo", self.repo, "--base", self.base, "--head", head]), 0)
        self.append("CLAUDE.md", "x\n")
        head = self.commit("protección")
        self.assertEqual(guards.main(["--repo", self.repo, "--base", self.base, "--head", head]), 1)
        self.assertEqual(guards.main(["--repo", self.repo, "--base", self.base, "--head", head,
                                      "--labels", "otra, " + guards.LABEL]), 0)


if __name__ == "__main__":
    unittest.main()
