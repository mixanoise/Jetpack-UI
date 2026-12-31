package io.github.mixanoise.jetpackui.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun AppText(text: String, modifier: Modifier = Modifier, style: TextStyle = AppTokens.typography.bodyMedium, color: Color = AppTokens.colors.onSurface) {
    BasicText(text = text, modifier = modifier, style = style.copy(color = color))
}

@Composable
fun AppButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, secondary: Boolean = false, reducedMotion: Boolean = false) {
    val c = AppTokens.colors
    val s = AppTokens.spacing
    val shape = AppTokens.shapes.medium
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val contact = rememberContactDepth(interactions, enabled, reducedMotion)
    val focused by interactions.collectIsFocusedAsState()
    val filled = enabled && (pressed == secondary)
    val bg = if (!enabled) c.surfaceVariant else if (filled) c.primary else c.secondaryContainer
    val fg = if (!enabled) c.onSurfaceVariant else if (filled) c.onPrimary else c.onSecondaryContainer
    Box(modifier.defaultMinSize(minWidth = s.touchTarget, minHeight = s.touchTarget)
        .clip(shape).background(bg).contactTint(contact, fg)
        .then(if (focused && enabled) Modifier.border(2.dp, fg, shape) else if (!enabled) Modifier.border(1.dp, c.outline, shape) else Modifier)
        .clickable(interactionSource = interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = s.lg, vertical = s.sm), contentAlignment = Alignment.Center) {
        AppText(label, style = AppTokens.typography.labelLarge, color = fg)
    }
}

@Composable
fun AppChoice(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, reducedMotion: Boolean = false) {
    val c = AppTokens.colors
    val s = AppTokens.spacing
    val shape = AppTokens.shapes.medium
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val contact = rememberContactDepth(interactions, enabled, reducedMotion)
    val focused by interactions.collectIsFocusedAsState()
    val bg = when {
        !enabled -> c.surfaceVariant
        pressed -> c.primaryContainer
        selected -> c.primary
        else -> c.secondaryContainer
    }
    val fg = when {
        !enabled -> c.onSurfaceVariant
        pressed -> c.onPrimaryContainer
        selected -> c.onPrimary
        else -> c.onSecondaryContainer
    }
    Row(modifier.defaultMinSize(minWidth = s.touchTarget, minHeight = s.touchTarget)
        .clip(shape).background(bg).contactTint(contact, fg)
        .then(if (focused && enabled) Modifier.border(2.dp, fg, shape) else if (!enabled) Modifier.border(1.dp, c.outline, shape) else Modifier)
        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, interactionSource = interactions, indication = null, onClick = onClick)
        .padding(horizontal = s.md, vertical = s.sm), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(s.sm)) {
        Box(Modifier.size(20.dp).border(if (pressed && enabled) 3.dp else 2.dp, fg, CircleShape),
            contentAlignment = Alignment.Center) {
            if (selected) Box(Modifier.size(10.dp).background(fg, CircleShape))
        }
        AppText(label, style = AppTokens.typography.labelLarge, color = fg)
    }
}

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(AppTokens.shapes.large).background(AppTokens.colors.surfaceContainer)
        .padding(AppTokens.spacing.md), content = content)
}

@Composable
fun AppToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, reducedMotion: Boolean = false) {
    val c = AppTokens.colors
    val s = AppTokens.spacing
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val pressed by interactions.collectIsPressedAsState()
    val contact = rememberContactDepth(interactions, enabled, reducedMotion)
    val shape = AppTokens.shapes.small
    val position = if (checked) 1f else 0f
    val travel by animateFloatAsState(
        targetValue = position,
        animationSpec = if (reducedMotion || !enabled) snap() else tween(AppTokens.motion.fast),
        label = "toggleTravel",
    )
    val labelColor = if (!enabled) c.onSurfaceVariant else if (pressed) c.onSecondaryContainer else c.onSurface
    Row(modifier.defaultMinSize(minWidth = s.touchTarget, minHeight = s.touchTarget).clip(shape)
        .background(if (!enabled) c.surfaceVariant else if (pressed) c.secondaryContainer else c.surface)
        .contactTint(contact, labelColor)
        .then(if (enabled && focused) Modifier.border(2.dp, labelColor, shape) else Modifier)
        .toggleable(value = checked, enabled = enabled, role = Role.Switch, interactionSource = interactions, indication = null, onValueChange = onCheckedChange)
        .padding(s.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(s.sm)) {
        AppText(label, modifier = Modifier.weight(1f), color = labelColor)
        Box(Modifier.size(width = 44.dp, height = 28.dp).clip(shape)
            .background(if (enabled && checked) c.primary else c.surfaceVariant)
            .border(1.dp, if (enabled && checked) c.onPrimary else c.onSurfaceVariant, shape).padding(4.dp),
            contentAlignment = Alignment.CenterStart) {
            // 44 dp track, two 4 dp insets, 20 dp thumb. offset follows layout direction.
            Box(Modifier.offset {
                val fraction = if (reducedMotion || !enabled) position else travel
                IntOffset((16.dp.toPx() * fraction).roundToInt(), 0)
            }.size(20.dp).clip(AppTokens.shapes.extraLarge).background(if (enabled && checked) c.onPrimary else c.onSurfaceVariant))
        }
    }
}

@Composable
fun AppField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, errorText: String? = null, visualTransformation: VisualTransformation = VisualTransformation.None) {
    val c = AppTokens.colors
    val s = AppTokens.spacing
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val shape = AppTokens.shapes.small
    Column(modifier, verticalArrangement = Arrangement.spacedBy(s.xs)) {
        AppText(label, style = AppTokens.typography.labelLarge)
        BasicTextField(value = value, onValueChange = onValueChange, enabled = enabled, singleLine = true,
            interactionSource = interactions, visualTransformation = visualTransformation,
            textStyle = AppTokens.typography.bodyLarge.copy(color = if (enabled) c.onSurface else c.onSurfaceVariant), cursorBrush = SolidColor(c.primary),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label; if (errorText != null) error(errorText) }.defaultMinSize(minHeight = s.touchTarget)
                .clip(shape).background(if (enabled) c.surface else c.surfaceVariant).border(if (enabled && focused) 2.dp else 1.dp,
                    if (errorText != null) c.error else if (focused) c.primary else c.outline, shape).padding(s.sm),
            decorationBox = { inner -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) { inner() } })
        if (errorText != null) AppText(errorText, color = c.error)
    }
}

@Composable
fun AppEmptyState(title: String, description: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(modifier.padding(AppTokens.spacing.lg), verticalArrangement = Arrangement.spacedBy(AppTokens.spacing.sm)) {
        AppText(title, style = AppTokens.typography.headlineSmall)
        AppText(description)
        if (actionLabel != null && onAction != null) AppButton(actionLabel, onAction)
    }
}
