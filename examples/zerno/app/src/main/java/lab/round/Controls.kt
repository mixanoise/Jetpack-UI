package lab.round

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private fun DrawScope.tick(center: Offset, radius: Float, progress: Float, color: Color) {
    if (progress <= 0f) return
    val start = center + Offset(-0.52f, -0.01f) * radius
    val elbow = center + Offset(-0.13f, 0.35f) * radius
    val end = center + Offset(0.55f, -0.39f) * radius
    val fraction = progress.coerceIn(0f, 1f)
    val path = Path().apply {
        moveTo(start.x, start.y)
        val first = start + (elbow - start) * (fraction / 0.35f).coerceAtMost(1f)
        lineTo(first.x, first.y)
        if (fraction > 0.35f) {
            val second = elbow + (end - elbow) * ((fraction - 0.35f) / 0.65f)
            lineTo(second.x, second.y)
        }
    }
    drawPath(path, color, style = Stroke(radius * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun Berry(selected: Boolean, side: Dp, modifier: Modifier = Modifier, reveal: State<Float>? = null) {
    val selection = motionValue(if (selected) 1f else 0f, 172, "Ягода")
    Canvas(modifier.size(side)) {
        val u = size.minDimension / 26f
        val center = Offset(12f * u, 15f * u)
        val radius = 10.8f * u
        if (!selected) {
            drawCircle(outline, radius - 0.8f * u, center, style = Stroke(1.6f * u))
        } else {
            val p = reveal?.value ?: selection.value
            val leaf = Path().apply {
                moveTo(12f * u, 4.1f * u)
                cubicTo(14f * u, 0.4f * u, 18f * u, 0f, 23.4f * u, 0.5f * u)
                cubicTo(21.6f * u, 3.5f * u, 19.4f * u, 5f * u, 17f * u, 5f * u)
                close()
            }
            drawPath(leaf, green, alpha = 0.3f + 0.7f * p)
            drawCircle(green, radius, center)
            tick(center, radius, 0.78f + 0.22f * p, Color.White)
        }
    }
}

@Composable
internal fun Milk(oat: Boolean, available: Float, choose: (Boolean) -> Unit) {
    val position = motionValue(if (oat) 1f else 0f, 202, "Молоко")
    val stacked = available < 192f
    val compact = available < 326f && !stacked
    val shape = RoundedCornerShape(17.dp)
    val track = Modifier.fillMaxWidth().clip(shape).background(tray).border(1.dp, outline, shape)
        .selectableGroup().drawBehind {
            val pad = 3.dp.toPx()
            val shift = if (stacked || layoutDirection == LayoutDirection.Ltr)
                position.value else 1f - position.value
            val lane = if (stacked) Size(size.width, size.height / 2) else Size(size.width / 2, size.height)
            val origin = if (stacked) Offset(pad, pad + shift * lane.height)
                else Offset(pad + shift * lane.width, pad)
            val box = Size(lane.width - 2 * pad, lane.height - 2 * pad)
            val corners = CornerRadius(14.dp.toPx())
            val arrival = if (oat) position.value else 1f - position.value
            drawRoundRect(sage, origin, box, corners, alpha = 0.3f + 0.7f * arrival)
            val stroke = Stroke(1.5.dp.toPx())
            if (arrival >= 1f) {
                drawRoundRect(green, origin, box, corners, style = stroke)
            } else {
                // Retain the leading arcs along the track, but never draw
                // a moving dark line underneath the stationary lettering.
                val edge = ((arrival - 0.9f) * 10f).coerceIn(0f, 1f)
                val tip = green.copy(alpha = arrival)
                val middle = green.copy(alpha = edge)
                val span = if (stacked) size.width else size.height
                val d = (5.dp.toPx() / span).coerceAtMost(0.2f)
                val stops = arrayOf(0f to tip, d to tip, 2 * d to middle,
                    1 - 2 * d to middle, 1 - d to tip, 1f to tip)
                val border = if (stacked) Brush.horizontalGradient(*stops) else Brush.verticalGradient(*stops)
                drawRoundRect(border, origin, box, corners, style = stroke)
            }
        }
    if (stacked) {
        Column(track) {
            for (option in listOf(false, true)) {
                MilkChoice(Modifier.fillMaxWidth(), option, oat == option, false, choose)
            }
        }
    } else {
        Row(track.height(IntrinsicSize.Min)) {
            for (option in listOf(false, true)) {
                MilkChoice(Modifier.weight(1f).fillMaxHeight(), option, oat == option, compact, choose)
            }
        }
    }
}

@Composable
private fun MilkChoice(
    modifier: Modifier, oat: Boolean, selected: Boolean, compact: Boolean, choose: (Boolean) -> Unit
) {
    val check = motionValue(if (selected) 1f else 0f, 165, "Выбор молока")
    val name = if (oat) "Овсяное" else "Обычное"
    val color = if (selected) green else ink
    Row(modifier.heightIn(min = 56.dp).testTag(if (oat) "oat" else "regular")
        .control({ choose(oat) }, selected, Role.RadioButton, Surface.Option)
        .padding(horizontal = 7.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        // Keep both slots measured even when their checks are absent.
        Canvas(Modifier.size(18.dp)) {
            if (selected) tick(center, size.width * 0.56f, 0.78f + 0.22f * check.value, green)
        }
        if (compact) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label(name, 16, 22, medium, color)
                Label(if (oat) "+${money(50)}" else "Включено", 14, 20,
                    color = if (selected) green else graphite)
            }
        } else {
            Label(if (oat) "$name +${money(50)}" else name, 16, 23, medium, color)
        }
    }
}

@Composable
internal fun Volumes(drink: Drink, short: Boolean, available: Float, choose: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        for (size in sizes) {
            if (size != sizes.first()) Rule()
            val selected = drink.size == size
            val weight = if (selected) medium else FontWeight.Normal
            val color = if (selected) green else ink
            val priceColor = if (selected) green else graphite
            val amount = money(price(size, drink.oat))
            Row(Modifier.fillMaxWidth().testTag("size$size").heightIn(min = if (short) 52.dp else 54.dp)
                .control({ choose(size) }, selected, Role.RadioButton, outsideFocus = true)
                .padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (available < 174f) {
                    Column(Modifier.weight(1f)) {
                        Label(volume(size), 18, 25, weight, color)
                        Label(amount, 18, 25, weight, priceColor)
                    }
                } else {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (short) 12.dp else 18.dp)) {
                        Label(volume(size), 18, 25, weight, color)
                        Spacer(Modifier.size(3.dp).background(if (selected) green else outline, CircleShape))
                        Label(amount, 18, 25, weight, priceColor)
                    }
                }
                Berry(selected, 26.dp)
            }
        }
    }
}

internal class CartFocus {
    val action = FocusRequester()
    val plus = FocusRequester()
    val open = FocusRequester()
    val cold = FocusRequester()
    var addFocused = false
    var minusFocused = false
    var pending = false
}

@Composable
internal fun Footer(
    drink: Drink, detail: Boolean, margin: Dp, content: Dp, compactScreen: Boolean,
    focus: CartFocus, change: (Int, Boolean) -> Unit
) {
    val density = LocalDensity.current
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val available = content.value / density.fontScale
    val minimumDigits = maxOf(3, drink.count.toString().length)
    val numeralWidth = with(density) { (12 * minimumDigits + 6).sp.toDp() }
    val wideCounter = 104.dp + maxOf(72.dp, numeralWidth)
    val compact = compactScreen || (content - wideCounter - 9.dp).value / density.fontScale < 158f
    val meter = if (compact) 104.dp + maxOf(58.dp, numeralWidth) else wideCounter
    val tiny = available < 204f || (content - meter - 9.dp).value / density.fontScale < 82f
    val counter = if (tiny) content else meter
    val emptyMenu = !detail && !drink.active
    val closure = motionValue(if (drink.active) 1f else 0f, 252, "Добавление")
    val receipt = motionValue(if (emptyMenu) 0f else 1f, 226, "Состав")
    val surface = motionValue(if (detail && !drink.active) 0f else 1f, 214, "Чек")
    val guard = remember(detail) { ReplacementGuard() }
    val input = LocalInputModeManager.current
    val step: (Int) -> Unit = { delta ->
        guard.committed(!drink.active || (delta < 0 && drink.count == 1))
        val focused = if (drink.active) focus.minusFocused else focus.addFocused
        change(delta, focused && !guard.hasPointer && input.inputMode == InputMode.Keyboard)
    }
    val headerHeight = with(density) { (if (tiny) 101 else if (compact) 55 else 31).sp.toDp() }
    val buttonHeight = with(density) {
        maxOf(60.dp, (if (tiny) 54 else if (compact) 44 else 29).sp.toDp())
    }
    Column(Modifier.fillMaxWidth().drawBehind { drawRect(lerp(paper, tray, surface.value)) }) {
        Rule()
        Column(Modifier.fillMaxWidth().padding(horizontal = margin)
            .padding(top = if (compact) 10.dp else 14.dp, bottom = if (compact) 13.dp else 18.dp)) {
            // Only the empty menu collapses the receipt. Configuration and
            // quantity editing share the same fixed thumb position.
            Box(Modifier.fillMaxWidth().clipToBounds().layout { measurable, constraints ->
                val child = measurable.measure(constraints)
                val visible = (child.height * receipt.value).roundToInt()
                layout(child.width, visible) { child.placeRelative(0, visible - child.height) }
            }.padding(bottom = if (compact) 6.dp else 9.dp).heightIn(min = headerHeight),
                contentAlignment = Alignment.Center) {
                when {
                    drink.active -> Receipt(drink, compact, tiny, closure)
                    detail -> Draft(drink, compact)
                }
            }
            Box(Modifier.fillMaxWidth().height(buttonHeight).then(guard.observe()),
                contentAlignment = Alignment.Center) {
                if (emptyMenu) {
                    EmptyCart()
                } else {
                    if (drink.active && !tiny) {
                        Column(Modifier.align(Alignment.CenterStart).width(content - counter - 9.dp)
                            .clearAndSetSemantics {}
                            .graphicsLayer { alpha = ((closure.value - 0.86f) / 0.14f).coerceIn(0f, 1f) }) {
                            if (!compact) {
                                Label("Капучино · ${volume(drink.size)}", 17, 23, medium)
                                Gap(2)
                            }
                            Label("${drink.milk} молоко", 15, 21, color = graphite)
                        }
                    }
                    // The one green surface reveals the receipt underneath it.
                    // Neither the touch targets nor their labels stretch with it.
                    Spacer(Modifier.matchParentSize().drawBehind {
                        val p = closure.value
                        val inset = (size.width - counter.toPx()).coerceAtLeast(0f) * p
                        val left = if (layoutDirection == LayoutDirection.Ltr) inset else 0f
                        drawRoundRect(green, Offset(left, 0f), Size(size.width - inset, size.height),
                            CornerRadius((17f + 7f * p).dp.toPx()))
                    })
                    if (drink.active) {
                        Stepper(drink.count, step, focus, Modifier.align(Alignment.CenterEnd)
                            .width(counter).fillMaxHeight())
                    } else {
                        Box(Modifier.fillMaxSize().testTag("action").focusRequester(focus.action)
                            .onFocusChanged { focus.addFocused = it.isFocused }
                            .control({ step(1) }, surface = Surface.Action)
                            .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                            Label("Добавить за ${drink.unitPrice} ₽", 18, 25, medium, Color.White,
                                Modifier.fillMaxWidth().graphicsLayer {
                                    val p = closure.value
                                    translationX = direction * (content - counter).toPx() * p / 2f
                                    alpha = (2.5f - 3f * p).coerceIn(0f, 1f)
                                }, align = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Draft(drink: Drink, compact: Boolean) {
    Column(Modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        if (compact) {
            Label("Капучино · ${volume(drink.size)}", 16, 22, medium,
                modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
            Label("${drink.milk} молоко", 15, 21, color = graphite,
                modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
        } else {
            Label("${volume(drink.size)} · ${drink.milk} молоко", 16, 23, medium, graphite)
        }
    }
}

@Composable
private fun EmptyCart() {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Glyph("bag", 24, graphite)
        Label("Корзина пуста", 17, 24, medium, graphite, Modifier.weight(1f))
        Label(money(0), 20, 28, medium, graphite)
    }
}

@Composable
private fun Receipt(drink: Drink, compact: Boolean, tiny: Boolean, closure: State<Float>) {
    val total = money(drink.unitPrice.toLong() * drink.count)
    val confirmation = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Berry(true, 22.dp, reveal = closure)
            Label("В корзине", 16, 23, medium, green)
            if (drink.count in 2..999 && !compact) {
                Label("·  по ${money(drink.unitPrice)}", 15, 22, color = graphite)
            }
        }
    }
    Column(Modifier.fillMaxWidth().testTag("receipt").clearAndSetSemantics {
        contentDescription = "В корзине ${cups(drink.count)} капучино по ${volume(drink.size)}, " +
            "${drink.milk.lowercase()} молоко, итого $total"
        liveRegion = LiveRegionMode.Polite
    }) {
        if (tiny) {
            confirmation()
            Label(total, 23, 29, strong)
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                confirmation()
                Spacer(Modifier.weight(1f))
                Label(total, 23, 29, strong)
            }
        }
        if (compact) Label("Капучино · ${volume(drink.size)}", 15, 21, medium)
        if (tiny) Label("${drink.milk} молоко", 15, 21, color = graphite)
    }
}

@Composable
private fun Stepper(count: Int, change: (Int) -> Unit, focus: CartFocus, modifier: Modifier) {
    val position = motionValue(count.toFloat(), 120, "Чашки", LinearOutSlowInEasing)
    Row(modifier.drawBehind {
        val split = 52.dp.toPx()
        val top = center.y - 10.dp.toPx()
        val bottom = center.y + 10.dp.toPx()
        for (x in listOf(split, size.width - split)) {
            drawLine(Color.White.copy(alpha = 0.29f), Offset(x, top), Offset(x, bottom),
                strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
        }
    }, verticalAlignment = Alignment.CenterVertically) {
        StepButton(false, count, Modifier.onFocusChanged { focus.minusFocused = it.isFocused }) { change(-1) }
        Box(Modifier.weight(1f).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
            Label(count.toString(), 20, 27, medium, Color.White, Modifier.graphicsLayer {
                translationY = (count - position.value).coerceIn(-1f, 1f) * 5.dp.toPx()
            })
        }
        StepButton(true, count, Modifier.focusRequester(focus.plus)) { change(1) }
    }
}

@Composable
private fun StepButton(plus: Boolean, count: Int, modifier: Modifier, change: () -> Unit) {
    val name = if (plus) "plus" else "minus"
    val enabled = !plus || count < Int.MAX_VALUE
    Box(modifier.width(52.dp).fillMaxHeight().testTag(name).semantics {
        contentDescription = when {
            plus -> "Добавить чашку"
            count == 1 -> "Удалить из корзины"
            else -> "Убрать чашку"
        }
    }.control(change, surface = Surface.Step, enabled = enabled), contentAlignment = Alignment.Center) {
        Glyph(name, 24, if (enabled) Color.White else sage.copy(alpha = 0.5f))
    }
}
