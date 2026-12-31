// Generated scaffold: adapt labels, state and tests; compile in host project.
package io.example.audit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mixanoise.jetpackui.designsystem.AppField
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import io.github.mixanoise.jetpackui.designsystem.AppTokens
import io.github.mixanoise.jetpackui.designsystem.AppTheme

@Composable
fun OfferField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, errorText: String? = null) {
    AppField(value, onValueChange, label, modifier, enabled, errorText)
}

@Preview(widthDp = 360, showBackground = true)
@Composable
private fun OfferFieldCompactLightPreview() {
    AppTheme(darkTheme = false) { Box(Modifier.background(AppTokens.colors.surface)) { OfferField(value = "Example", onValueChange = {}, label = "Label") } }
}

@Preview(widthDp = 840, showBackground = true)
@Composable
private fun OfferFieldExpandedDarkPreview() {
    AppTheme(darkTheme = true) { Box(Modifier.background(AppTokens.colors.surface)) { OfferField(value = "Example", onValueChange = {}, label = "Label") } }
}
