package app.kira.android.presentation.shell

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import app.kira.shared.resources.*
import app.kira.android.navigation.ToolKind
import app.kira.android.navigation.SettingsRoute
import app.kira.android.navigation.ToolRoute
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.WorkspaceRoute
import app.kira.android.navigation.glyph
import app.kira.android.navigation.labelRes
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraIconButton
import app.kira.core.designsystem.component.KiraListRow
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Drawer content. Material's ModalDrawerSheet is used only as the sliding container (it
 * brings the drag gesture, scrim and accessibility pane semantics); everything inside is KIRA.
 */
@Composable
fun KiraDrawerContent(
    currentEntry: NavBackStackEntry?,
    onWorkspace: (WorkspaceKind) -> Unit,
    onTool: (ToolKind) -> Unit,
    onClose: () -> Unit,
    onSettings: () -> Unit = {},
) {
    val colors = KiraTheme.colors
    val spacing = KiraTheme.spacing
    val selectedSpace = currentEntry
        ?.takeIf { it.destination.hasRoute(WorkspaceRoute::class) }
        ?.toRoute<WorkspaceRoute>()?.space
    val settingsSelected = currentEntry?.destination?.hasRoute(SettingsRoute::class) == true
    val selectedTool = currentEntry
        ?.takeIf { it.destination.hasRoute(ToolRoute::class) }
        ?.toRoute<ToolRoute>()?.tool

    ModalDrawerSheet(
        drawerContainerColor = colors.background,
        drawerContentColor = colors.onBackground,
        drawerShape = KiraTheme.shapes.panelMirrored,
        modifier = Modifier.fillMaxHeight().testTag(KiraTestTags.Drawer),
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l, vertical = spacing.m),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KiraHeadline("KIRA", style = KiraTheme.typography.headline)
                Spacer(Modifier.weight(1f))
                KiraIconButton(KiraGlyph.Close, stringResource(Res.string.nav_close_menu), onClose)
            }
            KiraText(
                stringResource(Res.string.kira_motto),
                style = KiraTheme.typography.label,
                color = colors.accent,
            )

            Spacer(Modifier.height(spacing.xl))
            // Plain section titles: no index letter, rule or sparkle (author's request, Phase 2B).
            KiraHeadline(stringResource(Res.string.drawer_spaces), style = KiraTheme.typography.title)
            Spacer(Modifier.height(spacing.s))
            WorkspaceKind.entries.forEach { space ->
                KiraListRow(
                    title = stringResource(space.labelRes),
                    glyph = space.glyph,
                    onClick = { onWorkspace(space) },
                    selected = space == selectedSpace,
                )
            }

            Spacer(Modifier.height(spacing.l))
            KiraHeadline(stringResource(Res.string.drawer_tools), style = KiraTheme.typography.title)
            Spacer(Modifier.height(spacing.s))
            ToolKind.entries.forEach { tool ->
                KiraListRow(
                    title = stringResource(tool.labelRes),
                    glyph = tool.glyph,
                    onClick = { onTool(tool) },
                    selected = tool == selectedTool,
                )
            }

            Spacer(Modifier.height(spacing.l))
            KiraListRow(
                title = stringResource(Res.string.settings_title),
                glyph = KiraGlyph.Settings,
                onClick = onSettings,
                selected = settingsSelected,
            )

            Spacer(Modifier.height(spacing.xl))
            KiraText(
                stringResource(Res.string.kira_philosophy),
                style = KiraTheme.typography.label,
                color = colors.accentDeep,
            )
        }
    }
}
