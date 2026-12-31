package probe.shift

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

private val tasks = listOf("Убрать инструменты", "Проверить вытяжку", "Закрыть шкаф с ключами")

private object Ink {
    val paper = Color(0xFFF0F2EB)
    val dark = Color(0xFF142923)
    val green = Color(0xFF00664B)
    val panel = Color(0xFF123F35)
    val track = Color(0xFF718F86)
    val active = Color(0xFFC3F78C)
    val line = Color(0xFFDCE3DF)
    val outline = Color(0xFF63766D)
    val checked = Color(0xFFE1F3E6)
    val focus = Color(0xFF244CC6)
}

/**
 * Local checklist. A supplied feedback sink replaces the Android request and
 * receives the new checked state, including when a check is removed.
 */
@Composable
fun Shift(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    hapticsEnabled: Boolean = true,
    onFeedback: ((Boolean) -> Unit)? = null,
) {
    var checks by rememberSaveable { mutableIntStateOf(0) }
    val view = LocalView.current
    BoxWithConstraints(
        modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val available = if (constraints.hasBoundedHeight) maxHeight else 0.dp
        val compact = maxWidth < 350.dp || maxHeight < 650.dp || LocalDensity.current.fontScale > 1.2f
        Column(
            Modifier.widthIn(max = 520.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).heightIn(min = available)
                .padding(horizontal = 16.dp)
                .padding(top = if (compact) 20.dp else 36.dp, bottom = if (compact) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 20.dp else 36.dp, Alignment.CenterVertically),
        ) {
            Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BasicText(
                    "Мастерская",
                    style = TextStyle(color = Ink.green, fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp, lineHeight = 23.sp),
                )
                BasicText(
                    "Конец смены",
                    Modifier.semantics { heading() },
                    style = TextStyle(color = Ink.dark, fontWeight = FontWeight.Bold,
                        fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-1).sp),
                )
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White)) {
                Progress(checks.countOneBits(), compact, reducedMotion)
                tasks.forEachIndexed { index, task ->
                    val bit = 1 shl index
                    key(bit) {
                        if (index != 0) {
                            Spacer(Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                                .height(1.dp).background(Ink.line))
                        }
                        CheckRow(
                            label = task,
                            checked = checks and bit != 0,
                            compact = compact,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.testTag("item${index + 1}"),
                            onToggle = {
                                // A second tap can precede recomposition of this row.
                                checks = checks xor bit
                                val nowChecked = checks and bit != 0
                                if (hapticsEnabled) {
                                    if (onFeedback != null) {
                                        onFeedback(nowChecked)
                                    } else if (view.isHapticFeedbackEnabled) {
                                        val tick = when {
                                            Build.VERSION.SDK_INT < 34 -> HapticFeedbackConstants.CLOCK_TICK
                                            nowChecked -> HapticFeedbackConstants.TOGGLE_ON
                                            else -> HapticFeedbackConstants.TOGGLE_OFF
                                        }
                                        view.performHapticFeedback(tick)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Progress(count: Int, compact: Boolean, reducedMotion: Boolean) {
    val amount = if (reducedMotion) rememberUpdatedState(count.toFloat())
        else animateFloatAsState(count.toFloat(), tween(180), label = "Completed tasks")
    Column(
        Modifier.fillMaxWidth().background(Ink.panel)
            .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 16.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            "Готово $count из ${tasks.size}",
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = TextStyle(color = Color.White, fontSize = 24.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
        )
        Canvas(Modifier.fillMaxWidth().height(9.dp)) {
            val gap = 6.dp.toPx()
            val width = (size.width - gap * (tasks.size - 1)) / tasks.size
            val radius = CornerRadius(size.height / 2)
            scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
                repeat(tasks.size) { index ->
                    val start = Offset(index * (width + gap), 0f)
                    val part = (amount.value - index).coerceIn(0f, 1f)
                    drawRoundRect(Ink.track, start, Size(width, size.height), radius)
                    if (part > 0f) drawRoundRect(Ink.active, start, Size(width * part, size.height), radius)
                }
            }
        }
    }
}

@Composable
private fun CheckRow(
    label: String,
    checked: Boolean,
    compact: Boolean,
    reducedMotion: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val contact = contactDepth(source, reducedMotion)
    val target = if (checked) 1f else 0f
    val mark = if (reducedMotion) rememberUpdatedState(target)
        else animateFloatAsState(target, tween(155), label = "Check mark")
    Row(
        modifier.fillMaxWidth().heightIn(min = if (compact) 86.dp else 104.dp)
            .toggleable(
                value = checked, interactionSource = source, indication = null,
                role = Role.Checkbox, onValueChange = { onToggle() },
            )
            .background(if (checked) Ink.checked else Color.White)
            .drawBehind {
                drawRect(Ink.dark, alpha = contact.value * 0.10f)
                if (focused) {
                    val inset = 4.dp.toPx()
                    drawRoundRect(
                        Ink.focus, Offset(inset, inset),
                        Size(size.width - 2 * inset, size.height - 2 * inset),
                        CornerRadius(19.dp.toPx()), style = Stroke(3.dp.toPx()),
                    )
                }
            }
            .padding(if (compact) 14.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            label, Modifier.weight(1f),
            style = TextStyle(color = Ink.dark, fontSize = 18.sp, lineHeight = 25.sp,
                fontWeight = FontWeight.Medium),
        )
        Canvas(Modifier.size(32.dp)) {
            val t = mark.value
            val edge = 2.dp.toPx()
            val side = size.minDimension
            scale(if (reducedMotion) 1f else 1f - contact.value * 0.12f) {
                drawRoundRect(
                    if (checked || t > 0f) Ink.green else Ink.outline,
                    Offset(edge / 2, edge / 2), Size(side - edge, side - edge),
                    CornerRadius(8.dp.toPx()), style = Stroke(edge),
                )
                if (t > 0f) {
                    drawRoundRect(Ink.green, cornerRadius = CornerRadius(9.dp.toPx()))
                    val a = Offset(side * .24f, side * .51f)
                    val b = Offset(side * .43f, side * .69f)
                    val c = Offset(side * .77f, side * .31f)
                    val stroke = 3.dp.toPx()
                    drawLine(Color.White, a, a + (b - a) * (t / .34f).coerceAtMost(1f), stroke, StrokeCap.Round)
                    if (t > .34f) {
                        drawLine(Color.White, b, b + (c - b) * ((t - .34f) / .66f), stroke, StrokeCap.Round)
                    }
                }
            }
        }
    }
}

// Collect pairs so even a press and release delivered in one frame leave a cue.
@Composable
private fun contactDepth(source: MutableInteractionSource, reducedMotion: Boolean): State<Float> {
    val depth = remember(source) { Animatable(0f) }
    val instant by rememberUpdatedState(reducedMotion)
    var held by remember(source) { mutableStateOf(false) }
    LaunchedEffect(source) {
        val down = mutableSetOf<PressInteraction.Press>()
        var release: Job? = null
        source.interactions.collect { event ->
            when (event) {
                is PressInteraction.Press -> {
                    down.add(event)
                    held = true
                    release?.cancel()
                    depth.snapTo(1f)
                }
                is PressInteraction.Release -> if (down.remove(event.press) && down.isEmpty()) {
                    held = false
                    if (instant) depth.snapTo(0f)
                    else release = launch { depth.animateTo(0f, tween(110)) }
                }
                is PressInteraction.Cancel -> if (down.remove(event.press) && down.isEmpty()) {
                    held = false
                    release?.cancel()
                    depth.snapTo(0f)
                }
            }
        }
    }
    // Switching the preference during a hold keeps its tint. A tail ends at once.
    return if (reducedMotion) rememberUpdatedState(if (held) 1f else 0f) else depth.asState()
}
