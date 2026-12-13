package app.kira.android.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.component.KiraColorPicker
import app.kira.core.designsystem.component.KiraHairline
import app.kira.core.designsystem.component.KiraOptionSelector
import app.kira.core.designsystem.component.KiraTextField
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Test-only catalog of the form components added in Phase 2B (decision E2). It is a separate
 * screenshot so the original catalog stays identical.
 */
@Composable
fun FormCatalog() {
    Column(
        Modifier.fillMaxSize().background(KiraTheme.colors.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        KiraTextField(value = "Primer semestre 2027", onValueChange = {}, label = "Nombre")
        KiraTextField(value = "", onValueChange = {}, label = "Código", placeholder = "Opcional, por ejemplo MAT101")
        KiraTextField(value = "", onValueChange = {}, label = "Nombre", error = "El nombre es obligatorio")
        KiraHairline()
        KiraOptionSelector(
            label = "Estado",
            options = listOf("Activo", "En pausa", "Terminado"),
            selected = "En pausa",
            optionLabel = { it },
            onSelect = {},
        )
        KiraOptionSelector(
            label = "Animaciones",
            options = listOf("Seguir el sistema", "Siempre activas", "Siempre desactivadas"),
            selected = "Seguir el sistema",
            optionLabel = { it },
            onSelect = {},
        )
        KiraColorPicker(label = "Color", selected = KiraSwatch.Sage, swatchLabel = { it.name }, onSelect = {})
    }
}
