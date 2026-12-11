package app.kira.android.presentation.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import app.kira.shared.resources.*
import app.kira.core.designsystem.component.KiraEmptyState
import app.kira.core.designsystem.component.KiraEntrance
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraPanel
import app.kira.core.designsystem.component.KiraPanelTone
import app.kira.core.designsystem.component.KiraTag
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Editorial landing for a section whose features arrive in a later phase. It contains no
 * buttons and no sample data: only what the section is for, its phase and an honest empty state.
 */
@Composable
fun SectionScreen(info: SectionInfo, modifier: Modifier = Modifier) {
    val spacing = KiraTheme.spacing
    val colors = KiraTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.m, bottom = spacing.xxl),
    ) {
        KiraEntrance(0) { KiraMicrotext(stringResource(info.kickerRes)) }
        Spacer(Modifier.height(spacing.s))
        KiraEntrance(1) {
            Column {
                KiraHeadline(stringResource(info.titleRes), style = KiraTheme.typography.display)
                KiraScribble(colors.accent, Modifier.width(96.dp).height(14.dp))
            }
        }
        Spacer(Modifier.height(spacing.l))
        KiraEntrance(2) {
            // Asymmetric composition: the paragraph is indented from the headline's edge.
            KiraText(
                stringResource(info.descriptionRes),
                Modifier.padding(start = spacing.offset),
                style = KiraTheme.typography.body,
                color = colors.onBackgroundMuted,
            )
        }
        Spacer(Modifier.height(spacing.m))
        KiraEntrance(3) {
            KiraTag(stringResource(Res.string.section_phase_tag, info.phase), Modifier.padding(start = spacing.offset))
        }
        Spacer(Modifier.height(spacing.xl))
        KiraEntrance(4) {
            KiraPanel(Modifier.fillMaxWidth(), tone = KiraPanelTone.Outline) {
                KiraEmptyState(
                    title = stringResource(info.emptyTitleRes),
                    body = stringResource(Res.string.section_empty_body, info.phase),
                    ornament = info.ornament,
                    blobSeed = info.phase,
                )
            }
        }
    }
}
