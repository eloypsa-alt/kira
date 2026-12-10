plugins {
    alias(libs.plugins.android.library)
    // KSP is used only for the Room compiler (ADR-012).
    alias(libs.plugins.ksp)
    // Room 3 exports the schema through its Gradle plugin (ADR-016).
    alias(libs.plugins.room3)
}

android {
    namespace = "app.kira.core.data"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    // Exported Room schemas are also test inputs for migration tests.
    sourceSets {
        getByName("test").assets.srcDir("$projectDir/schemas")
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(project(":core:domain"))

    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.framework)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.datastore.preferences.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.room3.testing)
}
