package app.kira.android.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import app.kira.shared.resources.*
import app.kira.android.di.LocalAppContainer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kira.android.navigation.ToolKind
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.glyph
import app.kira.android.navigation.labelRes
import app.kira.core.designsystem.component.KiraEmptyState
import app.kira.core.designsystem.component.KiraEntrance
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraListRow
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraOrnament
import app.kira.core.designsystem.component.KiraPanel
import app.kira.core.designsystem.component.KiraPanelTone
import app.kira.core.designsystem.component.KiraSectionHeader
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.illustration.KiraSpiral
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.android.presentation.common.display
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.RecentItemType
import androidx.compose.runtime.LaunchedEffect
import org.jetbrains.compose.resources.StringResource

/**
 * Inicio. The greeting and the date are live (device clock, through [HomeViewModel]). Agenda, tasks and recent activity show designed empty states until their data
 * sources exist; nothing here is sample data.
 */
/** Route: obtains the ViewModel from the container and hands plain state to the screen. */
@Composable
fun HomeRoute(
    onOpenWorkspace: (WorkspaceKind) -> Unit,
    onOpenTool: (ToolKind) -> Unit,
    onOpenRecent: (RecentTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val recentViewModel: RecentActivityViewModel = viewModel(factory = RecentActivityViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recent by recentViewModel.uiState.collectAsStateWithLifecycle()
    val target by recentViewModel.target.collectAsStateWithLifecycle()
    LaunchedEffect(target) {
        target?.let {
            recentViewModel.onNavigated()
            onOpenRecent(it)
        }
    }
    HomeScreen(state, onOpenWorkspace, onOpenTool, modifier, recent, recentViewModel::onOpen)
}

private val RecentItemType.labelRes: StringResource
    get() = when (this) {
        RecentItemType.Semester -> Res.string.recent_type_semester
        RecentItemType.Subject -> Res.string.recent_type_subject
        RecentItemType.Project -> Res.string.recent_type_project
    }

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenWorkspace: (WorkspaceKind) -> Unit,
    onOpenTool: (ToolKind) -> Unit,
    modifier: Modifier = Modifier,
    recent: RecentUiState = RecentUiState(loaded = true),
    onOpenRecentItem: (RecentItem) -> Unit = {},
) {
    val now = state.now
    val spacing = KiraTheme.spacing
    val colors = KiraTheme.colors

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.m, bottom = spacing.xxl),
    ) {
        // Header: asymmetric, spiral ornament on the right edge.
        Box(Modifier.fillMaxWidth()) {
            KiraSpiral(
                colors.accentDeep,
                Modifier.size(84.dp).align(Alignment.TopEnd).offset(x = 12.dp, y = (-4).dp),
            )
            Column(Modifier.padding(end = 72.dp)) {
                KiraEntrance(0) { KiraMicrotext(stringResource(Res.string.home_kicker)) }
                Spacer(Modifier.height(spacing.s))
                KiraEntrance(1) {
                    KiraHeadline(
                        stringResource(Greeting.greetingRes(now.time)),
                        style = KiraTheme.typography.display,
                    )
                }
                KiraScribble(colors.accent, Modifier.width(120.dp).height(14.dp))
            }
        }
        Spacer(Modifier.height(spacing.s))
        KiraEntrance(2) {
            KiraText(
                Greeting.formatDate(now.date),
                Modifier.padding(start = spacing.offset),
                style = KiraTheme.typography.subtitle,
                color = colors.onBackgroundMuted,
            )
        }

        Spacer(Modifier.height(spacing.xl))
        KiraEntrance(3) {
            Column {
                KiraSectionHeader("01", stringResource(Res.string.home_next_title))
                Spacer(Modifier.height(spacing.m))
                KiraPanel(Modifier.fillMaxWidth()) {
                    KiraEmptyState(
                        title = stringResource(Res.string.home_next_empty_title),
                        body = stringResource(Res.string.home_next_empty_body),
                        ornament = KiraOrnament.Star,
                        blobSeed = 1,
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.xl))
        KiraEntrance(4) {
            Column {
                KiraSectionHeader("02", stringResource(Res.string.home_today_title))
                Spacer(Modifier.height(spacing.m))
                KiraPanel(Modifier.fillMaxWidth().padding(start = spacing.offset), tone = KiraPanelTone.Outline, mirrored = true) {
                    KiraEmptyState(
                        title = stringResource(Res.string.home_today_empty_title),
                        body = stringResource(Res.string.home_today_empty_body),
                        ornament = KiraOrnament.Sparkle,
                        blobSeed = 2,
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.xl))
        KiraSectionHeader("03", stringResource(Res.string.home_spaces_title), kicker = stringResource(Res.string.drawer_spaces_kicker))
        Spacer(Modifier.height(spacing.s))
        WorkspaceKind.entries.forEach { space ->
            KiraListRow(
                title = stringResource(space.labelRes),
                glyph = space.glyph,
                onClick = { onOpenWorkspace(space) },
            )
        }

        Spacer(Modifier.height(spacing.xl))
        KiraSectionHeader("04", stringResource(Res.string.home_tools_title), kicker = stringResource(Res.string.drawer_tools_kicker))
        Spacer(Modifier.height(spacing.s))
        ToolKind.entries.forEach { tool ->
            KiraListRow(
                title = stringResource(tool.labelRes),
                glyph = tool.glyph,
                onClick = { onOpenTool(tool) },
            )
        }

        Spacer(Modifier.height(spacing.xl))
        KiraSectionHeader("05", stringResource(Res.string.home_recent_title))
        Spacer(Modifier.height(spacing.m))
        if (!recent.loaded) {
            // Nothing until the database answers, so the empty state never flashes.
        } else if (recent.entries.isEmpty()) {
            KiraEmptyState(
                title = stringResource(Res.string.home_recent_empty_title),
                body = stringResource(Res.string.home_recent_empty_body),
                ornament = KiraOrnament.Heart,
            )
        } else {
            recent.entries.forEach { entry ->
                val type = stringResource(entry.item.type.labelRes)
                KiraListRow(
                    title = entry.item.title,
                    glyph = if (entry.item.type == RecentItemType.Project) KiraGlyph.Projects else KiraGlyph.Academic,
                    caption = stringResource(
                        if (entry.item.wasEdited) Res.string.recent_edited else Res.string.recent_created,
                        type,
                        entry.day.display(),
                    ),
                    onClick = { onOpenRecentItem(entry.item) },
                )
            }
        }
        Spacer(Modifier.height(spacing.xl))
        KiraText(
            stringResource(Res.string.kira_philosophy),
            style = KiraTheme.typography.label,
            color = colors.accentDeep,
        )
    }
}
