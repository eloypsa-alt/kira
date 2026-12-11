import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
    // KSP is used only for the Room compiler (ADR-012), once per target (ADR-017).
    alias(libs.plugins.ksp)
    // Room 3 exports the schema through its Gradle plugin (ADR-016).
    alias(libs.plugins.room3)
}

// Shared persistence for Android and iOS (ADR-016, ADR-017). Entities, DAOs, repositories,
// migrations and preferences live in commonMain; each platform only provides the SQLite
// driver and where the files go.
kotlin {
    // Room's generated KiraDatabaseConstructor is an expect/actual object (stable in practice,
    // still labelled Beta by Kotlin); this only silences that label.
    compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }

    android {
        namespace = "app.kira.core.data"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        // Robolectric needs Android resources; host tests also run commonTest.
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    iosArm64()
    iosSimulatorArm64 {
        // The macOS CI job picks the exact simulator (iPhone 16, iOS 18.6) and passes its id.
        providers.gradleProperty("kira.iosSimulatorId").orNull?.let { id ->
            testRuns.named("test") { deviceId = id }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.datastore.core)
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.okio)
        }
        androidMain.dependencies {
            implementation(libs.androidx.sqlite.framework)
        }
        iosMain.dependencies {
            implementation(libs.androidx.sqlite.bundled)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.androidx.room3.testing)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
}

// MigrationTestHelper reads the committed schemas from the test APK's assets (Robolectric
// sees them because the host test includes Android resources). They are added only to the
// host tests, never to the library that ships in the app.
androidComponents {
    onVariants { variant ->
        variant.hostTests.values.forEach { test ->
            test.sources.assets?.addStaticSourceDirectory("$projectDir/schemas")
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

// android.yml runs `testDebugUnitTest` and `lintDebug`; see buildSrc/KiraCiAliases.kt.
// 13 = 9 Robolectric + 2 common mappers + 1 common preferences + 1 Android paths.
kiraVerifiedCiAliases(
    hostTestTask = "testAndroidHostTest",
    expectedHostTests = 13,
)
