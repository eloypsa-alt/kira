import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    // Android lint for a KMP module comes from the standalone lint plugin (lintAndroidMain).
    alias(libs.plugins.android.lint)
}

// Shared business logic for Android and iOS (ADR-016, ADR-017): models, repository contracts
// and use cases, all in commonMain. No Android, Room or java.* APIs (ADR-011).
kotlin {
    android {
        namespace = "app.kira.core.domain"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        // Android host tests also run commonTest (source set tree "test").
        withHostTest { }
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
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// android.yml runs `testDebugUnitTest` and `lintDebug`, which a KMP module does not have.
// These aliases keep that workflow unchanged AND prove the work ran: they fail if fewer
// tests than expected executed, or if no lint report was written (ADR-017).
kiraVerifiedCiAliases(
    hostTestTask = "testAndroidHostTest",
    expectedHostTests = 9,
)
