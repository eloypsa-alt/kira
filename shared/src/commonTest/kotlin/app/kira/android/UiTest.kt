package app.kira.android

/**
 * Base class for Compose UI tests written once in commonTest (Phase 2A-ter, same pattern as
 * :core:designsystem). On Android the actual class adds @RunWith(AndroidJUnit4) and
 * @Config(sdk = [35]) so runComposeUiTest runs with Robolectric; on iOS it is empty.
 */
expect abstract class UiTest()
