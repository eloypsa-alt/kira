import org.gradle.api.GradleException
import org.gradle.api.Project

/**
 * android.yml runs `./gradlew testDebugUnitTest lintDebug`. Kotlin Multiplatform modules built
 * with com.android.kotlin.multiplatform.library have no debug variant, so those tasks would
 * simply not exist there and the CI would stay green without testing them.
 *
 * These aliases keep the workflow unchanged and make the result verifiable (ADR-017):
 *  - testDebugUnitTest runs [hostTestTask] and FAILS if fewer than [expectedHostTests] tests
 *    actually executed (skipped tests do not count). It prints the real count.
 *  - lintDebug runs [lintTask] and FAILS if no lint report was written.
 */
fun Project.kiraVerifiedCiAliases(
    hostTestTask: String,
    expectedHostTests: Int,
    lintTask: String = "lintAndroidMain",
) {
    val module = path
    val resultsDir = layout.buildDirectory.dir("test-results/$hostTestTask")
    val reportsDir = layout.buildDirectory.dir("reports")

    tasks.register("testDebugUnitTest") {
        group = "verification"
        description = "Runs $hostTestTask and checks that at least $expectedHostTests tests ran (CI alias)."
        dependsOn(hostTestTask)
        doLast {
            val files = resultsDir.get().asFile
                .listFiles { file -> file.name.startsWith("TEST-") && file.name.endsWith(".xml") }
                .orEmpty()
            val executed = files.sumOf { file ->
                val xml = file.readText()
                Regex("<testcase\\b").findAll(xml).count() - Regex("<skipped\\b").findAll(xml).count()
            }
            if (executed < expectedHostTests) {
                throw GradleException(
                    "$module: se esperaban al menos $expectedHostTests pruebas ejecutadas, " +
                        "pero los resultados de $hostTestTask contienen $executed.",
                )
            }
            logger.lifecycle("KIRA_TEST_COUNT $module $hostTestTask: $executed pruebas ejecutadas (mínimo $expectedHostTests)")
        }
    }

    tasks.register("lintDebug") {
        group = "verification"
        description = "Runs $lintTask and checks that it wrote a lint report (CI alias)."
        dependsOn(lintTask)
        doLast {
            val reports = reportsDir.get().asFile
                .listFiles { file -> file.name.startsWith("lint-results") }
                .orEmpty()
            if (reports.isEmpty()) {
                throw GradleException("$module: $lintTask no generó ningún informe de lint en build/reports.")
            }
            logger.lifecycle("KIRA_LINT_REPORT $module: ${reports.joinToString { it.name }}")
        }
    }
}
