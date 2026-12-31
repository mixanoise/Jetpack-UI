package probe.previous
import lab.round.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val paper = Color(0xFFFCF8F1)
private val ink = Color(0xFF2A231E)
private val graphite = Color(0xFF685E53)
private val green = Color(0xFF304833)
private val sage = Color(0xFFE4EBDC)
private val rule = Color(0xFFDED6CA)
private val tray = Color(0xFFF4EEE4)
private val outline = Color(0xFF74685D)
private val keyboard = Color(0xFF97401B)
private val medium = FontWeight.Medium
private val strong = FontWeight.SemiBold
private val sizes = listOf(200, 300, 400)
private val names = listOf("Капучино", "Латте", "Американо", "Айс-латте")
private val prices = listOf(210, 280, 170, 320)
private val categories = listOf("Все", "Горячие", "Холодные")

private fun money(value: Number) = "$value\u00A0₽"
private fun volume(value: Int) = "$value\u00A0мл"
private fun price(size: Int, oat: Boolean) = prices[0] + (size - 200) / 2 + if (oat) 50 else 0

private fun cups(count: Int): String {
    val noun = when {
        count % 100 in 11..14 -> "чашек"
        count % 10 == 1 -> "чашка"
        count % 10 in 2..4 -> "чашки"
        else -> "чашек"
    }
    return "$count\u00A0$noun"
}

private data class Drink(val size: Int, val oat: Boolean, val count: Int) {
    val active get() = count > 0
    val unitPrice get() = price(size, oat)
    val milk get() = if (oat) "Овсяное" else "Обычное"
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var category by rememberSaveable { mutableIntStateOf(0) }
    var size by rememberSaveable { mutableIntStateOf(300) }
    var oat by rememberSaveable { mutableStateOf(false) }
    var count by rememberSaveable { mutableIntStateOf(if (initialActive) 1 else 0) }
    val drink = Drink(size, oat, count)
    val menuScroll = rememberScrollState()
    val tabScroll = rememberScrollState()
    val goBack = { detail = false }
    BackHandler(enabled = detail, onBack = goBack)

    BoxWithConstraints(modifier.fillMaxSize().background(paper), contentAlignment = Alignment.TopCenter) {
        val width = minOf(maxWidth, 520.dp)
        val scale = LocalDensity.current.fontScale
        val compact = width.value / scale < 360f
        val margin = if (compact) 16.dp else 20.dp
        val content = width - margin * 2
        val short = compact || maxHeight < 812.dp
        Column(Modifier.width(width).fillMaxHeight()) {
            if (detail) {
                BackButton(goBack, margin, count > 1 && !compact)
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = margin)) {
                    Gap(4)
                    DetailHeading(content, short)
                    Gap(16)
                    Title("Молоко")
                    Gap(10)
                    Milk(oat, content.value / scale < 318f) { oat = it }
                    Gap(if (short) 18 else 20)
                    Title("Объём")
                    Gap(4)
                    Volumes(drink, short) { size = it }
                    Gap(8)
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(menuScroll)
                    .padding(horizontal = margin)) {
                    Masthead(content.value / scale < 368f)
                    Gap(if (compact) 12 else 22)
                    Filters(category, tabScroll, compact) { category = it }
                    Gap(if (compact) 16 else 24)
                    Catalog(category, drink, compact, content.value / scale < 207f) { detail = true }
                    Gap(20)
                }
            }
            Footer(drink, detail, margin, compact, content.value / scale >= 346f) { delta ->
                count = (count.toLong() + delta).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                if (count == 0) {
                    size = 300
                    oat = false
                }
            }
        }
    }
}

@Composable
private fun Label(text: String, size: Int, line: Int, weight: FontWeight = FontWeight.Normal,
                  color: Color = ink, modifier: Modifier = Modifier, serif: Boolean = false) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = size.sp, lineHeight = line.sp,
        fontWeight = weight, fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        letterSpacing = when {
            serif && size >= 40 -> (-1.25).sp
            serif && size >= 30 -> (-1.1).sp
            serif -> (-0.45).sp
            size >= 20 -> (-0.35).sp
            else -> 0.sp
        }, fontFeatureSettings = "tnum"))
}

@Composable
private fun Title(text: String) {
    Label(text, 20, 26, medium, modifier = Modifier.semantics { heading() })
}

@Composable
private fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

@Composable
private fun Rule() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(rule))

@Composable
private fun Modifier.control(
    onClick: () -> Unit, selected: Boolean? = null, role: Role = Role.Button, filled: Boolean = false,
    actionLabel: String? = null, outsideFocus: Boolean = false
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val tint = if (filled) Color.White else green
    val surface = if (pressed) background(tint.copy(alpha = if (filled) 0.19f else 0.10f)) else this
    val visual = when {
        !focused -> surface
        outsideFocus -> surface.drawWithContent {
            drawContent()
            val inset = 4.dp.toPx()
            val half = 1.5.dp.toPx()
            drawRoundRect(keyboard, Offset(-inset, half),
                Size(size.width + 2 * inset, size.height - 2 * half),
                CornerRadius(8.dp.toPx()), style = Stroke(2 * half))
        }
        else -> surface.border(3.dp, if (filled) Color(0xFFFFDA86) else keyboard, RoundedCornerShape(8.dp))
    }
    return if (selected == null) {
        visual.clickable(source, indication = null, role = role, onClickLabel = actionLabel, onClick = onClick)
    } else {
        visual.selectable(selected, source, indication = null, role = role, onClick = onClick)
    }
}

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
private fun Filters(value: Int, scroll: ScrollState, compact: Boolean, select: (Int) -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Spacer(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.dp).background(rule))
        Row(Modifier.horizontalScroll(scroll).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 32.dp)) {
            categories.forEachIndexed { index, text ->
                val chosen = value == index
                Box(Modifier.testTag(listOf("all", "hot", "cold")[index])
                    .widthIn(min = 48.dp).heightIn(min = 54.dp)
                    .drawBehind {
                        if (chosen) {
                            val r = 1.dp.toPx()
                            drawLine(green, Offset(r, size.height - r), Offset(size.width - r, size.height - r),
                                strokeWidth = 2 * r, cap = StrokeCap.Round)
                        }
                    }.control({ select(index) }, chosen, Role.Tab).padding(bottom = 3.dp),
                    contentAlignment = Alignment.Center) {
                    Label(text, 17, 24, if (chosen) medium else FontWeight.Normal, if (chosen) green else graphite)
                }
            }
        }
    }
}

@Composable
private fun Catalog(category: Int, drink: Drink, compact: Boolean, stacked: Boolean, open: () -> Unit) {
    val drinks = when (category) {
        1 -> listOf(0, 1, 2)
        2 -> listOf(3)
        else -> listOf(0, 1, 2, 3)
    }
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            for (index in drinks) {
                Entry(index, drink, !stacked, Modifier.fillMaxWidth(), open)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
            for (pair in drinks.chunked(2)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    for (index in pair) Entry(index, drink, false, Modifier.weight(1f), open)
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Entry(index: Int, drink: Drink, horizontal: Boolean, modifier: Modifier, open: () -> Unit) {
    val canOpen = index == 0
    val inCart = canOpen && drink.active
    val entry = if (canOpen) modifier.testTag("open")
        .control(open, actionLabel = if (inCart) "Изменить капучино" else "Выбрать капучино",
            outsideFocus = true)
    else modifier.semantics(mergeDescendants = true) {}
    val image = @Composable { size: Modifier ->
        MenuPhoto(index, size.aspectRatio(1f).clip(RoundedCornerShape(12.dp)))
    }
    val caption = @Composable { area: Modifier ->
        Column(area) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Label(names[index], if (horizontal) 19 else 21, 28, medium, ink,
                    Modifier.weight(1f, fill = false), serif = true)
                if (inCart) {
                    Box(Modifier.size(18.dp).background(green, CircleShape)
                        .semantics { contentDescription = "В корзине" }, contentAlignment = Alignment.Center) {
                        Glyph("check", 13, Color.White)
                    }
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
private fun BackButton(back: () -> Unit, margin: Dp, allCups: Boolean) {
    Row(Modifier.fillMaxWidth().padding(start = margin - 4.dp, top = 8.dp, end = margin),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.testTag("back").heightIn(min = 48.dp).control(back)
            .padding(start = 4.dp, end = 14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Glyph("back", 22, green)
            Label("Меню", 16, 23, medium, green)
        }
        if (allCups) Label("Настройки для всех чашек", 14, 20, color = graphite)
    }
}

@Composable
private fun DetailHeading(content: Dp, short: Boolean) {
    val title = @Composable {
        Label(names[0], if (short) 27 else 35, if (short) 36 else 43, medium, ink,
            Modifier.semantics { heading() }, serif = true)
    }
    if (short && content.value / LocalDensity.current.fontScale >= 205f) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MenuPhoto(0, Modifier.width(minOf(content * 0.275f, 112.dp)).aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp)))
            title()
        }
    } else {
        if (!short) {
            // The cup and saucer occupy the middle 70% of the square photograph.
            MenuPhoto(0, Modifier.fillMaxWidth().aspectRatio(1.29f).clip(RoundedCornerShape(14.dp)))
            Gap(12)
        }
        title()
    }
}

@Composable
private fun Milk(oat: Boolean, compact: Boolean, choose: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(shape).border(1.dp, outline, shape)
        .selectableGroup()) {
        for (option in listOf(false, true)) {
            if (option) Spacer(Modifier.fillMaxHeight().width(1.dp).background(outline))
            val selected = oat == option
            Row(Modifier.weight(1f).fillMaxHeight().heightIn(min = 52.dp)
                .testTag(if (option) "oat" else "regular")
                .background(if (selected) sage else paper)
                .control({ choose(option) }, selected, Role.RadioButton)
                .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                if (selected) Glyph("check", 19, green)
                val name = if (option) "Овсяное" else "Обычное"
                if (compact) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Label(name, 16, 22, if (selected) medium else FontWeight.Normal,
                            if (selected) green else ink)
                        Label(if (option) "+${money(50)}" else "Включено", 14, 20,
                            color = if (selected) green else graphite)
                    }
                } else {
                    Label(if (option) "$name +${money(50)}" else name, 16, 23,
                        if (selected) medium else FontWeight.Normal, if (selected) green else ink)
                }
            }
        }
    }
}

@Composable
private fun Volumes(drink: Drink, short: Boolean, choose: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        for (size in sizes) {
            if (size != sizes.first()) Rule()
            val selected = drink.size == size
            Row(Modifier.fillMaxWidth().testTag("size$size").heightIn(min = if (short) 52.dp else 54.dp)
                .control({ choose(size) }, selected, Role.RadioButton, outsideFocus = true).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val weight = if (selected) medium else FontWeight.Normal
                val color = if (selected) green else ink
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (short) 12.dp else 18.dp)) {
                    Label(volume(size), 18, 25, weight, color)
                    Spacer(Modifier.size(3.dp).background(if (selected) green else outline, CircleShape))
                    Label(money(price(size, drink.oat)), 18, 25, weight, if (selected) green else graphite)
                }
                Box(Modifier.size(22.dp).then(if (selected) Modifier.background(green, CircleShape)
                    else Modifier.border(1.5.dp, outline, CircleShape)), contentAlignment = Alignment.Center) {
                    if (selected) Glyph("check", 16, Color.White)
                }
            }
        }
    }
}

@Composable
private fun Footer(drink: Drink, detail: Boolean, margin: Dp, compact: Boolean,
                   showUnit: Boolean, change: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(if (detail && !drink.active) paper else tray)) {
        Rule()
        Box(Modifier.fillMaxWidth().padding(start = margin, end = margin,
            top = if (compact) 12.dp else 17.dp, bottom = if (compact) 14.dp else 22.dp)) {
            when {
                drink.active -> Summary(drink, compact, showUnit, change)
                detail -> Box(Modifier.testTag("action").fillMaxWidth().heightIn(min = 60.dp)
                    .clip(RoundedCornerShape(15.dp)).background(green).control({ change(1) }, filled = true)
                    .padding(horizontal = 10.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Label("Добавить за ${drink.unitPrice} ₽", 18, 25, medium, Color.White)
                }
                else -> Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph("bag", 24, graphite)
                    Label("Корзина пуста", 17, 24, medium, graphite, Modifier.weight(1f))
                    Label(money(0), 20, 28, medium, graphite)
                }
            }
        }
    }
}

@Composable
private fun Summary(drink: Drink, compact: Boolean, showUnit: Boolean, change: (Int) -> Unit) {
    val total = money(drink.unitPrice.toLong() * drink.count)
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Glyph("check", 19, green)
            Label("В корзине", 16, 23, medium, green)
            if (drink.count > 1 && !compact) {
                Label("·  по ${money(drink.unitPrice)}", 15, 22, color = graphite)
            }
            Spacer(Modifier.weight(1f))
            Label(total, 23, 29, strong)
        }
        Gap(if (compact) 7 else 11)
        if (compact) {
            Label("Капучино · ${volume(drink.size)}", 15, 21, medium)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Label("${drink.milk} молоко", 15, 21, color = graphite, modifier = Modifier.weight(1f))
                Stepper(drink.count, false, change)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Label("Капучино · ${volume(drink.size)}", 17, 23, medium)
                    Gap(3)
                    Label("${drink.milk} молоко", 15, 22, color = graphite)
                }
                Stepper(drink.count, showUnit && drink.count < 100, change)
            }
        }
    }
}

@Composable
private fun Stepper(count: Int, showUnit: Boolean, change: (Int) -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(16.dp)).background(green),
        verticalAlignment = Alignment.CenterVertically) {
        for (delta in listOf(-1, 1)) {
            val plus = delta == 1
            if (plus) {
                Box(Modifier.widthIn(min = if (showUnit) 76.dp else 40.dp).clearAndSetSemantics {
                    contentDescription = cups(count)
                }, contentAlignment = Alignment.Center) {
                    Label(if (showUnit) cups(count) else count.toString(),
                        if (showUnit) 16 else 20, 27, medium, Color.White)
                }
            }
            val name = if (plus) "plus" else "minus"
            Box(Modifier.size(52.dp).testTag(name).semantics {
                contentDescription = if (plus) "Добавить чашку" else if (count == 1) "Удалить из корзины" else "Убрать чашку"
            }.control({ change(delta) }, filled = true), contentAlignment = Alignment.Center) {
                Glyph(name, 23, Color.White)
            }
        }
    }
}

@Composable
private fun Glyph(name: String, side: Int, color: Color) {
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
                "check" -> {
                    moveTo(4*u, 12*u); lineTo(10*u, 18*u); lineTo(20*u, 6*u)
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
