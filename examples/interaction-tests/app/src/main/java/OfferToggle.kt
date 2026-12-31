// Generated scaffold: adapt labels, state and tests; compile in host project.
package io.example.audit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mixanoise.jetpackui.designsystem.AppToggleRow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import io.github.mixanoise.jetpackui.designsystem.AppTokens
import io.github.mixanoise.jetpackui.designsystem.AppTheme

@Composable
fun OfferToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    AppToggleRow(label, checked, onCheckedChange, modifier, enabled)
}

@Preview(widthDp = 360, showBackground = true)
@Composable
private fun OfferToggleCompactLightPreview() {
    AppTheme(darkTheme = false) { Box(Modifier.background(AppTokens.colors.surface)) { OfferToggle(label = "Example", checked = true, onCheckedChange = {}) } }
}

@Preview(widthDp = 840, showBackground = true)
@Composable
private fun OfferToggleExpandedDarkPreview() {
    AppTheme(darkTheme = true) { Box(Modifier.background(AppTokens.colors.surface)) { OfferToggle(label = "Example", checked = true, onCheckedChange = {}) } }
}
