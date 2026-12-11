package app.kira.android.presentation.shell

import androidx.compose.runtime.Composable

/**
 * Whether the system allows animations: Android's "Remove animations" setting
 * (`ANIMATOR_DURATION_SCALE`) or iOS's "Reduce Motion". It is read again every time the app
 * comes back to the foreground, because the user can change it in Settings meanwhile.
 */
@Composable
expect fun rememberSystemAnimationsEnabled(): Boolean
