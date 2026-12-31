package io.github.mixanoise.jetpackui.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

// The outer hit target does not scale. Static color and focus feedback remain.
@Composable
fun AppMotionButton(
    label: String,
    onClick: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AppTokens.colors
    val spacing = AppTokens.spacing
    val shape = AppTokens.shapes.medium
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val target = if (enabled && pressed && !reducedMotion) 0.98f else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reducedMotion) snap() else tween(AppTokens.motion.fast, easing = FastOutSlowInEasing),
        label = "buttonScale",
    )
    val alternate = !enabled || pressed
    val foreground = if (alternate) colors.onSecondaryContainer else colors.onPrimary
    Box(
        modifier.defaultMinSize(minWidth = spacing.touchTarget, minHeight = spacing.touchTarget)
            .clickable(interactionSource = interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.defaultMinSize(minWidth = spacing.touchTarget, minHeight = spacing.touchTarget)
                .graphicsLayer {
                    val renderedScale = if (reducedMotion || !enabled) 1f else scale
                    scaleX = renderedScale
                    scaleY = renderedScale
                }
                .clip(shape).background(if (alternate) colors.secondaryContainer else colors.primary)
                .then(if (focused) Modifier.border(2.dp, foreground, shape) else if (!enabled) Modifier.border(1.dp, foreground, shape) else Modifier)
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            contentAlignment = Alignment.Center,
        ) { AppText(label, style = AppTokens.typography.labelLarge, color = foreground) }
    }
}

// Noninteractive decoration only. For actionable content, explicitly manage exit semantics/focus.
@Composable
fun AppDecorativeReveal(visible: Boolean, reducedMotion: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (reducedMotion) {
        if (visible) Box(modifier) { content() }
        return
    }
    val duration = AppTokens.motion.normal
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(duration)),
        exit = fadeOut(tween(duration)),
    ) { content() }
}
