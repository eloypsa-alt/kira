import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    // Android lint for a KMP module comes from the standalone lint plugin (lintAndroidMain).
    alias(libs.plugins.android.lint)
    alias(libs.plugins.kotlin.compose)
    // Compose Multiplatform: Compose Resources for Manrope (Phase 2A-ter, ADR-019).
    alias(libs.plugins.compose.multiplatform)
}

// KIRA's design system for Android and iOS: palette, typography, spacing, shapes, motion, the
// ten components and the illustrations drawn in code, all in commonMain (ADR-016, ADR-019).
kotlin {
    // UiTest is an expect/actual class (Beta in Kotlin 2.5): accepted on purpose.
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    android {
        namespace = "app.kira.core.designsystem"
        // Compose 1.13 libraries require compiling against API 37.1 or later (AAR metadata check).
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        // Without this, Compose Resources generates the accessors but does not package the files.
        androidResources {
            enable = true
        }
        // Android host tests also run commonTest, with Robolectric (see UiTest).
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
            api(libs.cmp.runtime)
            api(libs.cmp.ui)
            api(libs.cmp.foundation)
            api(libs.cmp.animation)
            // Material 3 is used only as an implementation detail (ripple, drawer, selection colours).
            // Every visible component is custom; see docs/DECISIONS.md (ADR-004).
            implementation(libs.cmp.material3)
            implementation(libs.cmp.resources)
        }
        androidMain.dependencies {
            // Preview tooling is Android-only (development tools); same artifact as before.
            api(project.dependencies.platform(libs.androidx.compose.bom))
            api(libs.androidx.compose.ui.tooling.preview)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.cmp.ui.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.ext.junit)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.compose.ui.test.manifest)
        }
    }
}

compose.resources {
    packageOfResClass = "app.kira.core.designsystem.resources"
    publicResClass = false
}

// android.yml runs `testDebugUnitTest` and `lintDebug`, which a KMP module does not have.
// These aliases keep that workflow unchanged AND prove the work ran (ADR-017).
kiraVerifiedCiAliases(
    hostTestTask = "testAndroidHostTest",
    expectedHostTests = 16,
)
