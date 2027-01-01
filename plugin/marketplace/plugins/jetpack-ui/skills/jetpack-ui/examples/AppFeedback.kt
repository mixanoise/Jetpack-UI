package io.github.mixanoise.jetpackui.designsystem

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

// Share the source with exactly one Foundation action. There is no second gesture detector.
// A complete press/release pair can arrive between rendered frames. Animate only the return.
@Composable
internal fun rememberContactDepth(
    source: InteractionSource,
    enabled: Boolean,
    reducedMotion: Boolean,
): State<Float> {
    val duration = AppTokens.motion.fast
    val depth = remember(source, enabled, reducedMotion, duration) { Animatable(0f) }
    if (enabled && !reducedMotion && duration > 0) {
        LaunchedEffect(source, depth) {
            val down = mutableSetOf<PressInteraction.Press>()
            var returning: Job? = null
            source.interactions.collect { event ->
                when (event) {
                    is PressInteraction.Press -> {
                        returning?.cancel()
                        down.add(event)
                        depth.snapTo(1f)
                    }
                    is PressInteraction.Release -> if (down.remove(event.press) && down.isEmpty()) {
                        returning = launch { depth.animateTo(0f, tween(duration)) }
                    }
                    is PressInteraction.Cancel -> if (down.remove(event.press) && down.isEmpty()) {
                        returning?.cancel()
                        depth.snapTo(0f)
                    }
                }
            }
        }
    }
    return depth.asState()
}

// Apply inside the clipped background. Contact stays local and leaves hit testing untouched.
internal fun Modifier.contactTint(depth: State<Float>, foreground: Color): Modifier = drawBehind {
    val amount = depth.value
    if (amount > 0f) drawRect(foreground, alpha = 0.06f * amount)
}

enum class AppCue { Selection, Confirmation }

fun interface AppFeedback {
    // The return value describes the Android request. It cannot confirm a physical sensation.
    fun request(cue: AppCue): Boolean
}

// Android only. Use in the owner of a committed interaction, never during composition.
// A host with existing feedback should use that one source instead of stacking effects.
@Composable
fun rememberAppFeedback(enabled: Boolean = true): AppFeedback {
    val view = LocalView.current
    return remember(view, enabled) {
        AppFeedback { cue ->
            if (!enabled || !view.isHapticFeedbackEnabled) return@AppFeedback false
            val effect = when (cue) {
                AppCue.Selection -> when {
                    Build.VERSION.SDK_INT >= 34 -> HapticFeedbackConstants.SEGMENT_TICK
                    Build.VERSION.SDK_INT >= 21 -> HapticFeedbackConstants.CLOCK_TICK
                    else -> return@AppFeedback false
                }
                AppCue.Confirmation -> if (Build.VERSION.SDK_INT >= 30) {
                    HapticFeedbackConstants.CONFIRM
                } else return@AppFeedback false
            }
            view.performHapticFeedback(effect)
        }
    }
}

// Use a current, single-source reducer. It returns true only after accepting a new value.
// For asynchronous saves request confirmation once at actual success instead.
fun <T> selectWithFeedback(
    next: T,
    feedback: AppFeedback,
    applyIfChanged: (T) -> Boolean,
): Boolean {
    if (!applyIfChanged(next)) return false
    feedback.request(AppCue.Selection)
    return true
}
