package app.kira.android.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kira.android.di.LocalAppContainer
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraOptionSelector
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.model.AnimationMode
import app.kira.shared.resources.Res
import app.kira.shared.resources.settings_animation_off
import app.kira.shared.resources.settings_animation_on
import app.kira.shared.resources.settings_animation_system
import app.kira.shared.resources.settings_animations_body
import app.kira.shared.resources.settings_animations_title
import app.kira.shared.resources.settings_kicker
import app.kira.shared.resources.settings_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(LocalAppContainer.current)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(state, onAnimationModeSelected = viewModel::onAnimationModeSelected)
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAnimationModeSelected: (AnimationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = KiraTheme.spacing
    val labels = AnimationMode.entries.associateWith { stringResource(it.labelRes) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter, vertical = spacing.l)
            .testTag(SettingsTestTags.Screen),
    ) {
        KiraMicrotext(stringResource(Res.string.settings_kicker))
        Spacer(Modifier.height(spacing.s))
        KiraHeadline(stringResource(Res.string.settings_title), style = KiraTheme.typography.display)
        Spacer(Modifier.height(spacing.xl))
        KiraHeadline(stringResource(Res.string.settings_animations_title), style = KiraTheme.typography.title)
        Spacer(Modifier.height(spacing.s))
        KiraText(
            stringResource(Res.string.settings_animations_body),
            style = KiraTheme.typography.body,
            color = KiraTheme.colors.onBackgroundMuted,
        )
        Spacer(Modifier.height(spacing.m))
        // Until DataStore answers, the options are not shown, so a stored choice never flickers.
        if (state.loaded) {
            KiraOptionSelector(
                // The heading above already names the group.
                label = null,
                options = AnimationMode.entries,
                selected = state.animationMode,
                optionLabel = { labels.getValue(it) },
                onSelect = onAnimationModeSelected,
            )
        }
    }
}

private val AnimationMode.labelRes: StringResource
    get() = when (this) {
        AnimationMode.System -> Res.string.settings_animation_system
        AnimationMode.On -> Res.string.settings_animation_on
        AnimationMode.Off -> Res.string.settings_animation_off
    }

object SettingsTestTags {
    const val Screen = "kira_settings"
}
