package app.kira.core.designsystem

/**
 * Base class for Compose UI tests written once in commonTest (Phase 2A-ter).
 *
 * A commonTest class cannot carry @RunWith. On Android the actual class adds
 * @RunWith(AndroidJUnit4::class) and @Config(sdk = [35]), which JUnit and Robolectric inherit, so
 * runComposeUiTest runs on the JVM. On iOS it is empty and the tests run on the simulator.
 */
expect abstract class UiTest()
