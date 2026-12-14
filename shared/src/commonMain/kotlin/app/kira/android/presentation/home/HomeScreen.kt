package app.kira.android.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.glyph
import app.kira.android.navigation.labelRes
import app.kira.core.designsystem.component.KiraAgendaCard
import app.kira.core.designsystem.component.KiraCardTone
import app.kira.core.designsystem.component.KiraEditorialHeader
import app.kira.core.designsystem.component.KiraOrganicCard
import app.kira.core.designsystem.component.KiraSpaceCard
import app.kira.core.designsystem.component.content
import app.kira.core.designsystem.component.contentMuted
import app.kira.core.designsystem.illustration.KiraSculpture
import app.kira.core.designsystem.illustration.KiraSculptureTone
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import app.kira.core.designsystem.component.KiraEmptyState
import app.kira.core.designsystem.component.KiraEntrance
import app.kira.core.designsystem.component.KiraListRow
import app.kira.core.designsystem.component.KiraOrnament
import app.kira.core.designsystem.component.KiraSectionHeader
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.android.presentation.common.display
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.RecentItemType
import androidx.compose.runtime.LaunchedEffect
import org.jetbrains.compose.resources.StringResource

/**
 * Inicio (Phase 2D, visual direction "Organic Editorial Experience"): editorial cover with a clay
 * sculpture, Próximo compromiso on a mulberry card, Tu día on an olive card, the four workspaces as
 * coloured cards (V3) and recent activity. The greeting and the date are live (device clock, through
 * [HomeViewModel]). Agenda and tasks show their empty states until Calendar and Plan exist; nothing
 * here is sample data.
 */
/** Route: obtains the ViewModel from the container and hands plain state to the screen. */
@Composable
fun HomeRoute(
    onOpenRecent: (RecentTarget) -> Unit,
    onOpenWorkspace: (WorkspaceKind) -> Unit,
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
    HomeScreen(state, modifier, recent, recentViewModel::onOpen, onOpenWorkspace)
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
    modifier: Modifier = Modifier,
    recent: RecentUiState = RecentUiState(loaded = true),
    onOpenRecentItem: (RecentItem) -> Unit = {},
    onOpenWorkspace: (WorkspaceKind) -> Unit = {},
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
        // (A) Editorial cover: the largest text on the screen, with a mulberry sculpture behind the end side.
        KiraEntrance(0) {
            KiraEditorialHeader(
                headline = stringResource(Greeting.greetingRes(now.time)),
                subtitle = Greeting.formatDate(now.date),
                art = {
                    KiraSculpture(
                        KiraSculptureTone.Mora,
                        Modifier.size(150.dp).offset(x = 28.dp),
                        seed = 0,
                    )
                },
            )
        }

        // (B) Próximo compromiso.
        Spacer(Modifier.height(spacing.l))
        KiraEntrance(1) {
            KiraAgendaCard(
                kicker = stringResource(Res.string.home_next_title),
                title = stringResource(Res.string.home_next_empty_title),
                detail = stringResource(Res.string.home_next_empty_body),
                tone = KiraCardTone.Mora,
            )
        }

        // (C) Tu día.
        Spacer(Modifier.height(spacing.xl))
        KiraEntrance(2) {
            Column {
                KiraSectionHeader(stringResource(Res.string.home_today_title), glyph = KiraGlyph.Plan)
                Spacer(Modifier.height(spacing.m))
                Box(Modifier.fillMaxWidth()) {
                    KiraOrganicCard(
                        Modifier.fillMaxWidth().padding(end = 36.dp),
                        tone = KiraCardTone.Oliva,
                        mirrored = true,
                    ) {
                        Column(Modifier.padding(end = 24.dp)) {
                            KiraText(
                                stringResource(Res.string.home_today_empty_title),
                                style = KiraTheme.typography.subtitle,
                                color = KiraCardTone.Oliva.content(),
                            )
                            Spacer(Modifier.height(spacing.xs))
                            KiraText(
                                stringResource(Res.string.home_today_empty_body),
                                style = KiraTheme.typography.bodySmall,
                                color = KiraCardTone.Oliva.contentMuted(),
                            )
                        }
                    }
                    KiraSculpture(
                        KiraSculptureTone.Cereza,
                        Modifier.size(64.dp).align(Alignment.CenterEnd).clearAndSetSemantics {},
                        seed = 1,
                    )
                }
            }
        }

        // (D) Tus espacios: the four workspaces as coloured cards (decision V3).
        Spacer(Modifier.height(spacing.xl))
        KiraEntrance(3) {
            Column {
                KiraSectionHeader(stringResource(Res.string.home_spaces_title), glyph = KiraGlyph.Academic)
                Spacer(Modifier.height(spacing.m))
                val tones = listOf(KiraCardTone.Crema, KiraCardTone.Mora, KiraCardTone.Oliva, KiraCardTone.Cereza)
                WorkspaceKind.entries.chunked(2).forEachIndexed { row, pair ->
                    if (row > 0) Spacer(Modifier.height(spacing.s))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                        pair.forEachIndexed { col, space ->
                            KiraSpaceCard(
                                title = stringResource(space.labelRes),
                                glyph = space.glyph,
                                tone = tones[row * 2 + col],
                                onClick = { onOpenWorkspace(space) },
                                modifier = Modifier.weight(1f),
                                aspectRatio = 1.6f,
                            )
                        }
                    }
                }
            }
        }

        // (E) Actividad reciente.
        Spacer(Modifier.height(spacing.xl))
        KiraSectionHeader(stringResource(Res.string.home_recent_title), glyph = KiraGlyph.Focus)
        Spacer(Modifier.height(spacing.m))
        if (!recent.loaded) {
            // Nothing until the database answers, so the empty state never flashes.
        } else if (recent.entries.isEmpty()) {
            KiraOrganicCard(Modifier.fillMaxWidth()) {
                KiraEmptyState(
                    title = stringResource(Res.string.home_recent_empty_title),
                    body = stringResource(Res.string.home_recent_empty_body),
                    ornament = KiraOrnament.Heart,
                )
            }
        } else {
            KiraOrganicCard(Modifier.fillMaxWidth(), contentPadding = spacing.s) {
                Column {
                    recent.entries.forEachIndexed { index, entry ->
                        val type = stringResource(entry.item.type.labelRes)
                        key(entry.item.type, entry.item.id) {
                            KiraEntrance(minOf(index, 8)) {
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
                    }
                }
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
