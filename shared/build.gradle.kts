import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    // Android lint for a KMP module comes from the standalone lint plugin (lintAndroidMain).
    alias(libs.plugins.android.lint)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

// KIRA's UI, written once for Android and iOS (ADR-019): dependency container, typed navigation,
// shell, screens, ViewModels and the texts. Packages stay app.kira.android.* so the R8 rules and
// the navigation routes do not change. :app and iosApp only host it.
kotlin {
    // UiTest and testDataLayer are expect/actual declarations (Beta in Kotlin 2.5): accepted on purpose.
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    android {
        namespace = "app.kira.shared"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        // Without this, Compose Resources generates the accessors but does not package the texts.
        androidResources {
            enable = true
        }
        // Any app that uses :shared receives the rules that keep the navigation serializers.
        optimization {
            consumerKeepRules.publish = true
            consumerKeepRules.file("consumer-rules.pro")
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    // Static framework "Shared" for iosApp (built by embedAndSignAppleFrameworkForXcode from Xcode).
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    iosSimulatorArm64 {
        // The macOS CI job picks the exact simulator (iPhone 16, iOS 18.6) and passes its id.
        providers.gradleProperty("kira.iosSimulatorId").orNull?.let { id ->
            testRuns.named("test") { deviceId = id }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:designsystem"))
            api(project(":core:domain"))
            api(project(":core:data"))
            implementation(libs.cmp.runtime)
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.ui)
            implementation(libs.cmp.animation)
            // Only for the drawer container (ModalNavigationDrawer); see docs/DECISIONS.md ADR-004.
            implementation(libs.cmp.material3)
            implementation(libs.cmp.resources)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.annotation)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.cmp.ui.test)
        }
        iosTest.dependencies {
            implementation(libs.okio)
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
    packageOfResClass = "app.kira.shared.resources"
    publicResClass = false
}

// android.yml runs `testDebugUnitTest` and `lintDebug`, which a KMP module does not have.
// These aliases keep that workflow unchanged AND prove the work ran (ADR-017).
kiraVerifiedCiAliases(
    hostTestTask = "testAndroidHostTest",
    expectedHostTests = 18,
)
