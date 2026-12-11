package app.kira.android.navigation

import kotlin.annotation.AnnotationTarget.CLASS

/**
 * androidx.annotation.Keep on Android, nothing on iOS. androidx.annotation publishes @Keep only for
 * the JVM, so common code uses this optional expectation (Phase 2A-ter).
 */
@OptIn(ExperimentalMultiplatform::class)
@OptionalExpectation
@Target(CLASS)
expect annotation class KeepForR8()
