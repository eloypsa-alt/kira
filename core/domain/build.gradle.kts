plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Pure Kotlin: no Android, no Room, no java.* APIs, so it can become common code for iOS
// (ADR-016). Models, repository contracts and use cases (ADR-011).
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

// CI runs `./gradlew testDebugUnitTest`; a JVM module only has `test`. This alias makes the
// domain tests part of that same command without changing the workflow.
tasks.register("testDebugUnitTest") {
    group = "verification"
    description = "Runs the domain unit tests (alias of test, for CI)."
    dependsOn("test")
}
