package lab.round

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

internal val paper = Color(0xFFFCF8F1)
internal val ink = Color(0xFF2A231E)
internal val graphite = Color(0xFF685E53)
internal val green = Color(0xFF304833)
internal val sage = Color(0xFFE4EBDC)
internal val rule = Color(0xFFDED6CA)
internal val tray = Color(0xFFF4EEE4)
internal val outline = Color(0xFF74685D)
internal val keyboard = Color(0xFF97401B)
internal val medium = FontWeight.Medium
internal val strong = FontWeight.SemiBold
internal val sizes = listOf(200, 300, 400)
internal val names = listOf("Капучино", "Латте", "Американо", "Айс-латте")
internal val prices = listOf(210, 280, 170, 320)
private val categories = listOf("Все", "Горячие", "Холодные")

internal fun money(value: Number) = "$value\u00A0₽"
internal fun volume(value: Int) = "$value\u00A0мл"
internal fun price(size: Int, oat: Boolean) = prices[0] + (size - 200) / 2 + if (oat) 50 else 0

internal fun cups(count: Int): String {
    val noun = when {
        count % 100 in 11..14 -> "чашек"
        count % 10 == 1 -> "чашка"
        count % 10 in 2..4 -> "чашки"
        else -> "чашек"
    }
    return "$count\u00A0$noun"
}

internal data class Drink(val size: Int, val oat: Boolean, val count: Int) {
    val active get() = count > 0
    val unitPrice get() = price(size, oat)
    val milk get() = if (oat) "Овсяное" else "Обычное"
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    onCue: ((ZernoCue) -> Unit)? = null
) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var category by rememberSaveable { mutableIntStateOf(0) }
    var size by rememberSaveable { mutableIntStateOf(300) }
    var oat by rememberSaveable { mutableStateOf(false) }
    var count by rememberSaveable { mutableIntStateOf(if (initialActive) 1 else 0) }
    val drink = Drink(size, oat, count)
    val menuScroll = rememberScrollState()
    val tabScroll = rememberScrollState()
    val cue = rememberZernoCue(onCue)
    val cartFocus = remember { CartFocus() }
    val input = LocalInputModeManager.current
    val goBack = { detail = false }
    BackHandler(enabled = detail, onBack = goBack)

    CompositionLocalProvider(LocalMotion provides (!reduceMotion && ValueAnimator.areAnimatorsEnabled())) {
        val progress = motionValue(if (detail) 1f else 0f, 274, "Капучино")
        BoxWithConstraints(modifier.fillMaxSize().background(paper), contentAlignment = Alignment.TopCenter) {
            val width = minOf(maxWidth, 520.dp)
            val scale = LocalDensity.current.fontScale
            val compact = width.value / scale < 360f
            val margin = if (compact) 16.dp else 20.dp
            val content = width - margin * 2
            val short = compact || maxHeight < 812.dp
            val photo = remember(progress, width, maxHeight, scale) { PhotoLink(progress) }
            Column(Modifier.width(width).fillMaxHeight()) {
                if (detail) {
                    BackButton(goBack, margin, count > 1, compact)
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = margin)) {
                        Gap(4)
                        DetailHeading(content, short, photo)
                        Column {
                            Gap(16)
                            Title("Молоко")
                            Gap(10)
                            Milk(oat, content.value / scale) { choice ->
                                if (oat != choice) {
                                    oat = choice
                                    cue(ZernoCue.SELECT)
                                }
                            }
                            Gap(if (short) 18 else 20)
                            Title("Объём")
                            Gap(4)
                            Volumes(drink, short, content.value / scale) { choice ->
                                if (size != choice) {
                                    size = choice
                                    cue(ZernoCue.SELECT)
                                }
                            }
                            Gap(8)
                        }
                    }
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(menuScroll)
                        .padding(horizontal = margin)) {
                        Column {
                            Masthead(content.value / scale < 368f)
                            Gap(if (compact) 12 else 22)
                            Filters(category, tabScroll, compact, cartFocus.cold) { choice ->
                                if (category != choice) {
                                    category = choice
                                    cue(ZernoCue.SELECT)
                                }
                            }
                        }
                        Gap(if (compact) 16 else 24)
                        Catalog(category, drink, compact, content.value / scale < 207f,
                            photo, cartFocus.open) { detail = true }
                        Gap(20)
                    }
                }
                Footer(drink, detail, margin, content, compact, cartFocus) { delta, keyboard ->
                    // A callback retained by a previous frame cannot perform a different action.
                    if (drink.active != (count > 0)) return@Footer
                    val next = (count.toLong() + delta).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                    if (next == count) return@Footer
                    val event = when {
                        count == 0 -> ZernoCue.ADD
                        next == 0 -> ZernoCue.REMOVE
                        else -> ZernoCue.STEP
                    }
                    if (event != ZernoCue.STEP) cartFocus.pending = keyboard
                    count = next
                    if (count == 0) {
                        size = 300
                        oat = false
                    }
                    cue(event)
                }
            }
            // Wait until the replacement node belongs to this composition. A tap,
            // a restored cart or an ordinary step never requests keyboard focus.
            LaunchedEffect(drink.active, detail, category) {
                if (cartFocus.pending) {
                    cartFocus.pending = false
                    if (input.inputMode == InputMode.Keyboard) {
                        val target = when {
                            drink.active -> cartFocus.plus
                            detail -> cartFocus.action
                            category == 2 -> cartFocus.cold
                            else -> cartFocus.open
                        }
                        target.requestFocus()
                    }
                }
            }
        }
    }
}

// The visible route owns the only image. Interpolate the crop window and centre
// in root coordinates, so neither a scrolled list nor the shorter header needs
// a guessed origin. The underlying photo remains square and scales uniformly.
private class PhotoLink(val progress: State<Float>) {
    var small by mutableStateOf<Rect?>(null)
    var large by mutableStateOf<Rect?>(null)
}

private class PhotoCrop(val fraction: Float, val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val top = size.height * (1f - fraction) / 2f
        return Outline.Rounded(RoundRect(0f, top, size.width, size.height - top, CornerRadius(radius)))
    }
}

@Composable
private fun LinkedPhoto(photo: PhotoLink, detail: Boolean, modifier: Modifier, expand: Boolean = false) {
    // On return the cup settles *inside* its original slot. The adjacent
    // pictures, filters and all controls stay unobscured, even after scrolling.
    val frameModifier = if (expand) modifier else modifier.clip(RoundedCornerShape(12.dp))
    Box(frameModifier.onGloballyPositioned { coordinates ->
        val bounds = Rect(coordinates.positionInRoot(),
            Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat()))
        if (detail) photo.large = bounds else photo.small = bounds
    }) {
        MenuPhoto(0, Modifier.fillMaxWidth().wrapContentHeight(unbounded = true)
            .aspectRatio(1f).graphicsLayer {
                val fraction = photo.progress.value
                if (!expand) {
                    val zoom = if (detail) 1f + 0.13f * (1f - fraction) else 1f + 0.19f * fraction
                    scaleX = zoom
                    scaleY = zoom
                } else {
                    val target = photo.large ?: return@graphicsLayer
                    if (target.width <= 0f) return@graphicsLayer
                    val frame = lerp(photo.small ?: target, target, fraction)
                    val zoom = frame.width / target.width
                    translationX = frame.center.x - target.center.x
                    translationY = frame.center.y - target.center.y + minOf(0f, target.bottom - frame.bottom)
                    scaleX = zoom
                    scaleY = zoom
                    clip = true
                    shape = PhotoCrop(frame.height / frame.width, (12f + 2f * fraction).dp.toPx() / zoom)
                }
            })
    }
}

@Composable
internal fun Label(text: String, size: Int, line: Int, weight: FontWeight = FontWeight.Normal,
                  color: Color = ink, modifier: Modifier = Modifier, serif: Boolean = false, align: TextAlign = TextAlign.Unspecified) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = size.sp, lineHeight = line.sp,
        fontWeight = weight, fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        letterSpacing = when {
            serif && size >= 40 -> (-1.25).sp
            serif && size >= 30 -> (-1.1).sp
            serif -> (-0.45).sp
            size >= 20 -> (-0.35).sp
            else -> 0.sp
        }, fontFeatureSettings = "tnum", textAlign = align))
}

@Composable
internal fun Title(text: String) {
    Label(text, 20, 26, medium, modifier = Modifier.semantics { heading() })
}

@Composable
internal fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

@Composable
internal fun Rule() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(rule))

@Composable
private fun CoffeeMark() {
    val side = with(LocalDensity.current) { 38.sp.toDp() }
    Canvas(Modifier.size(side)) {
        val u = size.width / 40f
        val twig = Path().apply {
            moveTo(4*u, 36*u)
            cubicTo(12*u, 32*u, 17*u, 25*u, 21*u, 15*u)
            moveTo(18*u, 22*u)
            lineTo(14*u, 18*u)
            moveTo(16*u, 24*u)
            cubicTo(19*u, 23*u, 23*u, 23*u, 26*u, 25*u)
            moveTo(12*u, 29*u)
            lineTo(18*u, 33*u)
        }
        val leaves = Path().apply {
            moveTo(19*u, 19*u)
            cubicTo(18*u, 8*u, 25*u, 2*u, 38*u, 2*u)
            cubicTo(36*u, 14*u, 29*u, 20*u, 19*u, 19*u)
            close()
            moveTo(16*u, 22*u)
            cubicTo(6*u, 22*u, 1*u, 16*u, 1*u, 5*u)
            cubicTo(12*u, 5*u, 18*u, 12*u, 16*u, 22*u)
            close()
        }
        val veins = Path().apply {
            moveTo(20*u, 18*u)
            cubicTo(23*u, 14*u, 26*u, 11*u, 31*u, 8*u)
            moveTo(15*u, 21*u)
            cubicTo(13*u, 17*u, 10*u, 14*u, 7*u, 11*u)
        }
        drawPath(twig, green, style = Stroke(2*u, cap = StrokeCap.Round))
        drawPath(leaves, green)
        drawPath(veins, paper, style = Stroke(1.25f*u, cap = StrokeCap.Round))
        drawCircle(green, 5.2f*u, Offset(26*u, 25*u))
        drawCircle(green, 4.5f*u, Offset(18*u, 33*u))
    }
}

@Composable
private fun Masthead(compact: Boolean) {
    Gap(if (compact) 18 else 26)
    val brand = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            CoffeeMark()
            Label("Зерно", 42, 54, medium, green, Modifier.semantics { heading() }, serif = true)
        }
    }
    val place = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Glyph("pin", 18, green)
            Label("Большая, 12", 16, 23, medium)
        }
    }
    if (compact) {
        brand()
        Gap(8)
        place()
        Label("Самовывоз через 10 минут", 15, 22, color = graphite)
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            brand()
            Column(horizontalAlignment = Alignment.End) {
                place()
                Gap(2)
                Label("Самовывоз через 10 минут", 15, 22, color = graphite)
            }
        }
    }
}

@Composable
private fun Filters(value: Int, scroll: ScrollState, compact: Boolean, coldFocus: FocusRequester,
                    select: (Int) -> Unit) {
    val tabs = remember { mutableStateMapOf<Int, Rect>() }
    val position = motionValue(value.toFloat(), 214, "Категория")
    Box(Modifier.fillMaxWidth()) {
        Spacer(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.dp).background(rule))
        Box(Modifier.horizontalScroll(scroll)) {
            Row(Modifier.selectableGroup().drawBehind {
                val index = position.value.toInt().coerceIn(0, categories.lastIndex)
                val first = tabs[index] ?: return@drawBehind
                val frame = lerp(first, tabs[index + 1] ?: first, position.value - index)
                val r = 1.4.dp.toPx()
                drawRoundRect(green, Offset(frame.left, size.height - 2 * r),
                    Size(frame.width, 2 * r), CornerRadius(r))
            }, horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 32.dp)) {
                categories.forEachIndexed { index, text ->
                    val chosen = value == index
                    Box(Modifier.testTag(listOf("all", "hot", "cold")[index])
                        .widthIn(min = 48.dp).heightIn(min = 54.dp)
                        .onPlaced {
                            tabs[index] = Rect(it.positionInParent(),
                                Size(it.size.width.toFloat(), it.size.height.toFloat()))
                        }
                        .then(if (index == 2) Modifier.focusRequester(coldFocus) else Modifier)
                        .control({ select(index) }, chosen, Role.Tab)
                        .padding(bottom = 3.dp), contentAlignment = Alignment.Center) {
                        Label(text, 17, 24, medium, if (chosen) green else graphite)
                    }
                }
            }
        }
    }
}

@Composable
private fun Catalog(category: Int, drink: Drink, compact: Boolean, stacked: Boolean, photo: PhotoLink,
                    openFocus: FocusRequester, open: () -> Unit) {
    val drinks = when (category) {
        1 -> listOf(0, 1, 2)
        2 -> listOf(3)
        else -> listOf(0, 1, 2, 3)
    }
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            for (index in drinks) {
                Entry(index, drink, !stacked, Modifier.fillMaxWidth(), photo, openFocus, open)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
            for (pair in drinks.chunked(2)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    for (index in pair) Entry(index, drink, false, Modifier.weight(1f), photo, openFocus, open)
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Entry(index: Int, drink: Drink, horizontal: Boolean, modifier: Modifier, photo: PhotoLink,
                  openFocus: FocusRequester, open: () -> Unit) {
    val canOpen = index == 0
    val inCart = canOpen && drink.active
    val entry = if (canOpen) modifier.zIndex(1f).testTag("open").focusRequester(openFocus)
        .control(open, surface = Surface.Card, actionLabel = if (inCart) "Изменить капучино" else "Выбрать капучино",
            outsideFocus = true)
    else modifier.semantics(mergeDescendants = true) {}
    val image = @Composable { size: Modifier ->
        if (canOpen) LinkedPhoto(photo, false, size.aspectRatio(1f))
        else MenuPhoto(index, size.aspectRatio(1f).clip(RoundedCornerShape(12.dp)))
    }
    val caption = @Composable { area: Modifier ->
        Column(area) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Label(names[index], if (horizontal) 19 else 21, 28, medium, ink,
                    Modifier.weight(1f, fill = false), serif = true)
                if (inCart) {
                    Berry(true, 20.dp, Modifier.semantics { contentDescription = "В корзине" })
                }
            }
            Gap(4)
            val cost = when {
                inCart && horizontal -> "${money(drink.unitPrice)} за чашку"
                inCart -> money(drink.unitPrice)
                canOpen -> "от ${money(prices[index])}"
                else -> money(prices[index])
            }
            val action = if (inCart) "Изменить" else "Выбрать"
            if (canOpen && !horizontal) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Label(cost, 17, 23, color = graphite, modifier = Modifier.alignByBaseline())
                    Label(action, 16, 23, medium, green, Modifier.alignByBaseline())
                }
            } else {
                Label(cost, 17, 23, color = graphite)
                if (canOpen) {
                    Gap(4)
                    Label(action, 16, 23, medium, green)
                }
            }
        }
    }
    if (horizontal) {
        Row(entry, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            image(Modifier.fillMaxWidth(0.35f))
            caption(Modifier.weight(1f))
        }
    } else {
        Column(entry) {
            image(Modifier.fillMaxWidth())
            Gap(11)
            caption(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun BackButton(back: () -> Unit, margin: Dp, allCups: Boolean, compact: Boolean) {
    val height = if (compact) maxOf(48.dp, with(LocalDensity.current) { 38.sp.toDp() }) else 48.dp
    Row(Modifier.fillMaxWidth().padding(start = margin - 4.dp, top = 8.dp, end = margin)
        .heightIn(min = height), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.testTag("back").heightIn(min = 48.dp).control(back)
            .padding(start = 4.dp, end = if (compact) 5.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Glyph("back", 22, green)
            Label("Меню", 16, 23, medium, green)
        }
        if (allCups) Label("Настройки для всех чашек", 14, 19, color = graphite,
            modifier = Modifier.weight(1f), align = TextAlign.End)
    }
}

@Composable
private fun DetailHeading(content: Dp, short: Boolean, photo: PhotoLink) {
    val title = @Composable {
        Label(names[0], if (short) 27 else 35, if (short) 36 else 43, medium, ink,
            Modifier.semantics { heading() }, serif = true)
    }
    if (short && content.value / LocalDensity.current.fontScale >= 205f) {
        Row(Modifier.fillMaxWidth().zIndex(1f), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LinkedPhoto(photo, true, Modifier.width(minOf(content * 0.275f, 112.dp)).aspectRatio(1f))
            title()
        }
    } else {
        if (!short) {
            LinkedPhoto(photo, true, Modifier.fillMaxWidth().aspectRatio(1.29f), expand = true)
            Gap(12)
        }
        title()
    }
}

@Composable
internal fun Glyph(name: String, side: Int, color: Color) {
    Canvas(Modifier.size(side.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path()
        with(path) {
            when (name) {
                "pin" -> {
                    moveTo(12*u, 22*u)
                    cubicTo(10*u, 20*u, 4*u, 14*u, 4*u, 10*u)
                    cubicTo(4*u, -1*u, 20*u, -1*u, 20*u, 10*u)
                    cubicTo(20*u, 14*u, 14*u, 20*u, 12*u, 22*u)
                    drawCircle(color, 2.5f*u, Offset(12*u, 10*u), style = stroke)
                }
                "bag" -> {
                    moveTo(5*u, 8*u); lineTo(19*u, 8*u); lineTo(20*u, 21*u)
                    lineTo(4*u, 21*u); close()
                    moveTo(8*u, 10*u); lineTo(8*u, 7*u)
                    cubicTo(8*u, 1*u, 16*u, 1*u, 16*u, 7*u)
                    lineTo(16*u, 10*u)
                }
                "back" -> {
                    val d = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
                    val tip = (12 - 8*d)*u
                    moveTo((12 + 8*d)*u, 12*u); lineTo(tip, 12*u)
                    moveTo(tip + 7*d*u, 5*u); lineTo(tip, 12*u); lineTo(tip + 7*d*u, 19*u)
                }
                else -> {
                    moveTo(5*u, 12*u); lineTo(19*u, 12*u)
                    if (name == "plus") { moveTo(12*u, 5*u); lineTo(12*u, 19*u) }
                }
            }
        }
        drawPath(path, color, style = stroke)
    }
}
