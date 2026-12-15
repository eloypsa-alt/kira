package app.kira.android.presentation.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.sculptureTone
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.illustration.KiraSculpture
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Editorial header of a workspace screen (2D, stage 4): kicker, display title and scribble on the
 * start side, and a sculpture in the workspace's colour on the end side, as on its Inicio card.
 * The sculpture is decoration and is hidden from accessibility services.
 */
@Composable
fun WorkspaceHeader(
    space: WorkspaceKind,
    kicker: String,
    title: String,
    modifier: Modifier = Modifier,
) {
    val spacing = KiraTheme.spacing
    Box(modifier.fillMaxWidth()) {
        KiraSculpture(
            space.sculptureTone,
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-4).dp)
                .size(112.dp)
                .clearAndSetSemantics {},
            seed = space.ordinal,
        )
        Column(Modifier.fillMaxWidth(0.72f)) {
            KiraMicrotext(kicker)
            Spacer(Modifier.height(spacing.s))
            KiraHeadline(title, style = KiraTheme.typography.display)
            KiraScribble(KiraTheme.colors.accent, Modifier.width(96.dp).height(14.dp))
        }
    }
}
