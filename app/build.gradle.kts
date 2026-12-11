plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "app.kira.android"
    // Compose 1.13 libraries require compiling against API 37.1 or later (AAR metadata check).
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "app.kira.android"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0-fase1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Stable release signing. Credentials come only from environment variables that CI fills
    // from GitHub Actions secrets; nothing secret is stored in the repository.
    val keystorePath = System.getenv("KIRA_SIGNING_KEYSTORE_PATH")
    val hasSigningKey = !keystorePath.isNullOrBlank()
    signingConfigs {
        if (hasSigningKey) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = System.getenv("KIRA_SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("KIRA_SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("KIRA_SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (hasSigningKey) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    // The whole UI (Phase 2A-ter, ADR-019). The androidx libraries below stay declared so the
    // Android app keeps resolving exactly the versions it used before the migration.
    implementation(project(":shared"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    // Only for the drawer container (ModalNavigationDrawer); see docs/DECISIONS.md ADR-004.
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // Reference screenshots of the current Android UI (Phase 2A-ter, D6). Tests only.
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Reference screenshots live in the repository (app/screenshots) so every later stage of
// Phase 2A-ter is compared against the UI as it was before the migration.
roborazzi {
    outputDir.set(file("screenshots"))
}

// Android dependency baseline (Phase 2A-ter): the shared UI must not change the versions of
// Compose, Navigation, Lifecycle, SavedState or Annotation (androidx) that the Android app resolves today.
// ./gradlew :app:checkAndroidDependencyBaseline            compares and fails on any change
// ./gradlew :app:checkAndroidDependencyBaseline -PupdateBaseline   rewrites the baseline file
val dependencyBaselineFile = rootProject.layout.projectDirectory
    .file("gradle/dependency-baseline/app-releaseRuntimeClasspath.txt")
val updateDependencyBaseline = providers.gradleProperty("updateBaseline").isPresent
tasks.register("checkAndroidDependencyBaseline") {
    group = "verification"
    description = "Compares the resolved Compose/Navigation/Lifecycle/SavedState versions with the baseline."
    val baseline = dependencyBaselineFile.asFile
    // Looked up when the task is configured: AGP creates the configuration after this script runs.
    val root = configurations.named("releaseRuntimeClasspath")
        .flatMap { it.incoming.resolutionResult.rootComponent }
    val update = updateDependencyBaseline
    doLast {
        val watched = listOf("androidx.compose", "androidx.navigation", "androidx.lifecycle", "androidx.savedstate", "androidx.annotation")
        // The org.jetbrains.compose / org.jetbrains.androidx artifacts publish, for Android, empty
        // stubs that point to the androidx ones; only components-resources carries code. They are
        // listed in the log for the stage report, not compared.
        val jetbrains = listOf("org.jetbrains.compose", "org.jetbrains.androidx")
        val seen = sortedSetOf<String>()
        val jetbrainsSeen = sortedSetOf<String>()
        val queue = ArrayDeque(listOf(root.get()))
        val visited = mutableSetOf<String>()
        while (queue.isNotEmpty()) {
            val component = queue.removeFirst()
            if (!visited.add(component.id.displayName)) continue
            val id = component.moduleVersion
            if (id != null && watched.any { id.group == it || id.group.startsWith("$it.") }) {
                seen += "${id.group}:${id.name}:${id.version}"
            }
            if (id != null && jetbrains.any { id.group == it || id.group.startsWith("$it.") }) {
                jetbrainsSeen += "${id.group}:${id.name}:${id.version}"
            }
            component.dependencies
                .filterIsInstance<org.gradle.api.artifacts.result.ResolvedDependencyResult>()
                .forEach { queue.addLast(it.selected) }
        }
        jetbrainsSeen.forEach { logger.lifecycle("KIRA_JETBRAINS_ON_ANDROID $it") }
        val current = seen.joinToString("\n", postfix = "\n")
        if (update) {
            baseline.parentFile.mkdirs()
            baseline.writeText(current)
            logger.lifecycle("KIRA_DEPENDENCY_BASELINE escrita: ${seen.size} módulos")
            return@doLast
        }
        if (!baseline.exists()) throw GradleException("Falta ${baseline.path}. Créala con -PupdateBaseline.")
        val expected = baseline.readLines().filter { it.isNotBlank() }.toSortedSet()
        val added = seen - expected
        val removed = expected - seen
        if (added.isNotEmpty() || removed.isNotEmpty()) {
            throw GradleException(
                "Las dependencias de Android cambiaron respecto a la línea base.\n" +
                    "Nuevas o con otra versión:\n  " + added.joinToString("\n  ") +
                    "\nYa no presentes o con otra versión:\n  " + removed.joinToString("\n  "),
            )
        }
        logger.lifecycle("KIRA_DEPENDENCY_BASELINE sin cambios: ${seen.size} módulos")
    }
}

// :app has no KMP alias that counts its tests (buildSrc), so android.yml would stay green if the
// 10 reference screenshots or the startup test stopped running. Fail when fewer than the expected
// tests execute. Only on CI (CI=true), where the suite is never filtered with --tests.
val expectedAppTests = 11
val onCi = providers.environmentVariable("CI").orNull == "true"
tasks.withType<Test>().matching { it.name == "testDebugUnitTest" }.configureEach {
    val resultsDir = reports.junitXml.outputLocation
    doLast {
        if (!onCi) return@doLast
        val executed = resultsDir.get().asFile
            .listFiles { f -> f.name.startsWith("TEST-") && f.name.endsWith(".xml") }.orEmpty()
            .sumOf { file ->
                val head = file.readText().substringAfter("<testsuite").substringBefore(">")
                fun attr(name: String) = Regex("""\b$name="(\d+)"""").find(head)?.groupValues?.get(1)?.toInt() ?: 0
                attr("tests") - attr("skipped")
            }
        println("KIRA_TEST_COUNT :app testDebugUnitTest: $executed pruebas ejecutadas (mínimo $expectedAppTests)")
        check(executed >= expectedAppTests) {
            "Solo se ejecutaron $executed pruebas en :app; se esperaban al menos $expectedAppTests (ADR-019)."
        }
    }
}

