package lab.round

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance

enum class ZernoCue { SELECT, ADD, STEP, REMOVE }

@Composable
internal fun rememberZernoCue(override: ((ZernoCue) -> Unit)?): (ZernoCue) -> Unit {
    val view = LocalView.current
    return override ?: remember(view) {
        { cue: ZernoCue ->
            val feedback = when (cue) {
                // Reaching zero is also a step. CLOCK_TICK can map to an unsupported
                // texture effect even on a device that plays a selection tick.
                ZernoCue.SELECT, ZernoCue.STEP, ZernoCue.REMOVE -> if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK
                    else HapticFeedbackConstants.CLOCK_TICK
                ZernoCue.ADD -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
                    else HapticFeedbackConstants.VIRTUAL_KEY
            }
            if (view.isHapticFeedbackEnabled) view.performHapticFeedback(feedback)
            Unit
        }
    }
}

// Compose also applies the host's duration scale to every animation below.
internal val LocalMotion = staticCompositionLocalOf { true }

@Composable
internal fun motionValue(
    target: Float, duration: Int, label: String, easing: Easing = FastOutSlowInEasing
): State<Float> = if (LocalMotion.current) {
    animateFloatAsState(target, tween(duration, easing = easing), label = label)
} else {
    rememberUpdatedState(target)
}

internal enum class Surface { Plain, Card, Option, Action, Step }

@Composable
internal fun Modifier.control(
    onClick: () -> Unit,
    selected: Boolean? = null,
    role: Role = Role.Button,
    surface: Surface = Surface.Plain,
    actionLabel: String? = null,
    outsideFocus: Boolean = false,
    enabled: Boolean = true
): Modifier {
    val moving = LocalMotion.current
    val source = remember(enabled, moving) { MutableInteractionSource() }
    val focused by key(source) { source.collectIsFocusedAsState() }
    val pressure = remember(source) { Animatable(0f) }
    val pressed = if (moving) null else key(source) { source.collectIsPressedAsState() }
    if (moving && enabled) {
        LaunchedEffect(source) {
            val held = mutableSetOf<PressInteraction.Press>()
            source.interactions.filterIsInstance<PressInteraction>().filter { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> held.add(interaction) && held.size == 1
                    is PressInteraction.Release -> held.remove(interaction.press) && held.isEmpty()
                    is PressInteraction.Cancel -> held.remove(interaction.press) && held.isEmpty()
                    else -> false
                }
            }.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> pressure.animateTo(1f, tween(72))
                    is PressInteraction.Release -> {
                        // A scroll container can emit press and release in the same frame.
                        if (pressure.value < 0.62f) pressure.snapTo(0.62f)
                        pressure.animateTo(0f, tween(148))
                    }
                    is PressInteraction.Cancel -> pressure.animateTo(0f, tween(75))
                    else -> Unit
                }
            }
        }
    }
    val visual = drawWithContent {
        drawContent()
        val amount = when {
            !enabled -> 0f
            moving -> pressure.value
            pressed?.value == true -> 1f
            else -> 0f
        }
        val dark = surface == Surface.Action || surface == Surface.Step
        val radius = when (surface) {
            Surface.Card -> 12.dp
            Surface.Option -> 14.dp
            Surface.Action -> 17.dp
            Surface.Step -> 23.dp
            Surface.Plain -> 9.dp
        }.toPx()
        if (amount > 0f) {
            when (surface) {
                Surface.Step -> {
                    val r = (17f + 4f * amount).dp.toPx()
                    drawCircle(Color.White.copy(alpha = 0.19f * amount), r)
                    drawCircle(Color.White.copy(alpha = 0.39f * amount), r, style = Stroke(1.dp.toPx()))
                }
                Surface.Card -> {
                    drawRoundRect(green.copy(alpha = 0.13f * amount), cornerRadius = CornerRadius(radius))
                    val d = 2.dp.toPx()
                    drawRoundRect(green.copy(alpha = 0.64f * amount), Offset(d, d),
                        Size(size.width - 2 * d, size.height - 2 * d), CornerRadius(radius),
                        style = Stroke(1.5.dp.toPx()))
                }
                else -> drawRoundRect(
                    if (dark) Color.White.copy(alpha = 0.16f * amount) else green.copy(alpha = 0.115f * amount),
                    cornerRadius = CornerRadius(radius)
                )
            }
        }
        if (focused) {
            val half = 1.5.dp.toPx()
            val x = if (outsideFocus) -4.dp.toPx() else half + 1.dp.toPx()
            val y = if (outsideFocus) half else half + 1.dp.toPx()
            drawRoundRect(if (dark) Color(0xFFFFDA86) else keyboard,
                Offset(x, y), Size(size.width - 2 * x, size.height - 2 * y),
                CornerRadius(radius - half), style = Stroke(2 * half))
        }
    }
    return if (selected == null) {
        visual.clickable(source, indication = null, enabled = enabled, role = role,
            onClickLabel = actionLabel, onClick = onClick)
    } else {
        visual.selectable(selected, source, indication = null, enabled = enabled, role = role, onClick = onClick)
    }
}

/**
 * The broad add button and the stepper share physical space. Only a committed
 * replacement can arm this guard. Another finger position and repeated steps
 * always work, as do accessibility and keyboard actions without a pointer.
 */
internal class ReplacementGuard {
    private class Touch(val point: Offset, var time: Long)
    private var current: Touch? = null
    private var replacement: Touch? = null
    val hasPointer get() = current != null

    fun committed(replaced: Boolean) {
        replacement = if (replaced) current else null
    }

    fun observe(): Modifier = Modifier.pointerInput(this) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val last = replacement
            if (last != null && down.uptimeMillis - last.time in 0L..viewConfiguration.doubleTapTimeoutMillis &&
                (down.position - last.point).getDistance() <= viewConfiguration.touchSlop * 1.5f) {
                down.consume()
                return@awaitEachGesture
            }
            val contact = Touch(down.position, down.uptimeMillis)
            current = contact
            try {
                do {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                        ?: break
                    contact.time = change.uptimeMillis
                    if (!change.pressed) {
                        // Foundation calls onClick on the Main pass of this event.
                        awaitPointerEvent(PointerEventPass.Final)
                        break
                    }
                } while (true)
            } finally {
                current = null
            }
        }
    }
}
