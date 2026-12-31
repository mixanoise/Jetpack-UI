// Generated scaffold: adapt labels, state and tests; compile in host project.
package io.example.audit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mixanoise.jetpackui.designsystem.AppButton
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import io.github.mixanoise.jetpackui.designsystem.AppTokens
import io.github.mixanoise.jetpackui.designsystem.AppTheme

@Composable
fun OfferButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    AppButton(label, onClick, modifier, enabled)
}

@Preview(widthDp = 360, showBackground = true)
@Composable
private fun OfferButtonCompactLightPreview() {
    AppTheme(darkTheme = false) { Box(Modifier.background(AppTokens.colors.surface)) { OfferButton(label = "Example", onClick = {}) } }
}

@Preview(widthDp = 840, showBackground = true)
@Composable
private fun OfferButtonExpandedDarkPreview() {
    AppTheme(darkTheme = true) { Box(Modifier.background(AppTokens.colors.surface)) { OfferButton(label = "Example", onClick = {}) } }
}
