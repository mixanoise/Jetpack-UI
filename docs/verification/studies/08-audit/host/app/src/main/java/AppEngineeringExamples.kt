package io.github.mixanoise.jetpackui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Starter examples: include AppTheme.kt and AppComponents.kt in the same package.
data class EngineeringItem(val id: String, val label: String)

@Composable
fun AppKeyedList(
    items: List<EngineeringItem>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The state owner must supply unique, stable IDs and an immutable snapshot.
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = { it.id }, contentType = { "action" }) { item ->
            AppButton(label = item.label, onClick = { onSelect(item.id) },
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun AppAdaptivePanels(
    primary: @Composable () -> Unit,
    detail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Demonstrates responsive content grouping, not a navigation implementation.
    // Own selection and other persistent state above this layout.
    BoxWithConstraints(modifier) {
        if (constraints.hasBoundedWidth && maxWidth >= 720.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.weight(1f)) { primary() }
                Box(Modifier.weight(1f)) { detail() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                primary()
                detail()
            }
        }
    }
}

@Composable
fun AppCanvasProgress(
    fraction: Float,
    label: String,
    modifier: Modifier = Modifier,
) {
    require(fraction.isFinite()) { "Progress must be finite" }
    val value = fraction.coerceIn(0f, 1f)
    val track = AppTokens.colors.surfaceVariant
    val fill = AppTokens.colors.primary
    Column(modifier) {
        AppText(label)
        Canvas(Modifier.fillMaxWidth().height(8.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
        }) {
            drawRect(track)
            val width = size.width * value
            val x = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - width else 0f
            drawRect(fill, topLeft = androidx.compose.ui.geometry.Offset(x, 0f),
                size = androidx.compose.ui.geometry.Size(width, size.height))
        }
    }
}
