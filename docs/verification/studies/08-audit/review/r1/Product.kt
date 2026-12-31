package lab.round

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
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val paper = Color(0xFFFCF8F1)
private val ink = Color(0xFF2A231E)
private val graphite = Color(0xFF685E53)
private val green = Color(0xFF304833)
private val sage = Color(0xFFE4EBDC)
private val rule = Color(0xFFDED6CA)
private val tray = Color(0xFFF4EEE4)
private val medium = FontWeight.Medium
private val strong = FontWeight.SemiBold
private val sizes = listOf(200, 300, 400)
private val names = listOf("Капучино", "Латте", "Американо", "Айс-латте")
private val prices = listOf(210, 280, 170, 320)
private val categories = listOf("Все", "Горячие", "Холодные")

private fun money(value: Number) = "$value\u00A0₽"
private fun volume(value: Int) = "$value\u00A0мл"
private fun price(size: Int, oat: Boolean) = prices[0] + (size - 200) / 2 + if (oat) 50 else 0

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
        val compact = width.value / scale < 356f
        val margin = if (compact) 16.dp else 20.dp
        val content = width - margin * 2
        Column(Modifier.width(width).fillMaxHeight()) {
            if (detail) {
                BackButton(goBack, margin)
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = margin)) {
                    Gap(18)
                    Feature(drink, content, compact, detail = true)
                    Gap(28)
                    Rule()
                    Gap(26)
                    Title("Объём")
                    Gap(16)
                    Volumes(drink, content.value / scale < 210f) { size = it }
                    Gap(30)
                    Title("Молоко")
                    Gap(8)
                    Milk(drink.oat, content.value / scale < 235f) { oat = it }
                    if (count > 1) {
                        Gap(12)
                        Label("Изменения применяются ко всем чашкам", 15, 21, color = graphite)
                    }
                    Gap(20)
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(menuScroll)
                    .padding(horizontal = margin)) {
                    Masthead(compact)
                    Gap(if (compact) 20 else 34)
                    Label("Меню", 34, 42, strong, modifier = Modifier.semantics { heading() })
                    Gap(8)
                    Filters(category, tabScroll, compact) { category = it }
                    Gap(26)
                    Feature(drink, content, compact, cold = category == 2, onOpen = { detail = true })
                    if (category != 2) {
                        Gap(28)
                        Rule()
                        Gap(28)
                        OtherDrinks(category == 0, compact)
                    }
                    Gap(24)
                }
            }
            Footer(drink, detail, margin, content.value / scale < 205f) { delta ->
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
        letterSpacing = (if (size >= 24) -0.55f else 0f).sp, fontFeatureSettings = "tnum"))
}

@Composable
private fun Title(text: String) {
    Label(text, 23, 30, strong, modifier = Modifier.semantics { heading() })
}

@Composable
private fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

@Composable
private fun Rule() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(rule))

@Composable
private fun Modifier.control(
    onClick: () -> Unit, selected: Boolean? = null, role: Role = Role.Button, filled: Boolean = false
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val tint = if (filled) Color.White else green
    val visual = when {
        pressed -> background(tint.copy(alpha = 0.19f))
        focused -> background(tint.copy(alpha = 0.10f)).border(2.dp, tint)
        else -> this
    }
    return if (selected == null) {
        visual.clickable(source, indication = null, role = role, onClick = onClick)
    } else {
        visual.selectable(selected, source, indication = null, role = role, onClick = onClick)
    }
}

@Composable
private fun Masthead(compact: Boolean) {
    Gap(if (compact) 18 else 28)
    val brand = @Composable { Label("Зерно", 37, 48, FontWeight.Bold, green, serif = true) }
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
            horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 28.dp)) {
            categories.forEachIndexed { index, text ->
                val chosen = value == index
                Box(Modifier.testTag(listOf("all", "hot", "cold")[index])
                    .widthIn(min = 48.dp).heightIn(min = 54.dp)
                    .drawBehind {
                        if (chosen) {
                            val r = 1.5.dp.toPx()
                            drawLine(green, Offset(r, size.height - r), Offset(size.width - r, size.height - r),
                                strokeWidth = 2 * r, cap = StrokeCap.Round)
                        }
                    }.control({ select(index) }, chosen, Role.Tab).padding(bottom = 3.dp),
                    contentAlignment = Alignment.Center) {
                    Label(text, 17, 24, medium, if (chosen) green else graphite)
                }
            }
        }
    }
}

@Composable
private fun Photo(index: Int, modifier: Modifier, large: Boolean = false) {
    MenuPhoto(index, modifier.aspectRatio(1f).clip(RoundedCornerShape(if (large) 20.dp else 14.dp)))
}

@Composable
private fun Feature(drink: Drink, content: Dp, compact: Boolean, detail: Boolean = false,
                    cold: Boolean = false, onOpen: () -> Unit = {}) {
    val side = if (compact) content * 0.39f else content / 2
    val offer = !detail && !cold
    val button = @Composable {
        Primary(if (drink.active) "Изменить" else "Выбрать", Modifier.testTag("open"), true, onOpen)
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp)) {
        Photo(if (cold) 3 else 0, Modifier.width(side), true)
        Column(Modifier.weight(1f).heightIn(min = side),
            verticalArrangement = if (offer && !compact) Arrangement.SpaceBetween else Arrangement.Center) {
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Label(names[if (cold) 3 else 0], if (compact) 21 else if (detail) 26 else 24, 32, strong)
                Gap(if (detail) 10 else 5)
                when {
                    cold -> Label(money(prices[3]), 21, 28, medium)
                    detail -> {
                        Label(volume(drink.size), 17, 24, color = graphite)
                        Label("${drink.milk} молоко", 16, 23, color = graphite)
                        Gap(16)
                        Label(money(drink.unitPrice), 24, 30, strong)
                        Label("за чашку", 15, 21, color = graphite)
                    }
                    drink.active -> {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Glyph("check", 17, green)
                            Label("В корзине", 15, 21, medium, green)
                        }
                        Gap(3)
                        Label("${volume(drink.size)} · ${drink.milk.lowercase()}", 15, 22, color = graphite)
                        Gap(9)
                        Label("${money(drink.unitPrice)} за чашку", 17, 23, medium)
                    }
                    else -> {
                        Label("200–400\u00A0мл", 16, 23, color = graphite)
                        Gap(17)
                        Label("от ${money(prices[0])}", 22, 28, medium)
                    }
                }
            }
            if (offer && !compact) {
                Gap(10)
                button()
            }
        }
    }
    if (offer && compact) {
        Gap(16)
        button()
    }
}

@Composable
private fun OtherDrinks(all: Boolean, compact: Boolean) {
    val indices = if (all) 1..3 else 1..2
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            for (index in indices) {
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Photo(index, Modifier.width(84.dp))
                    Caption(index)
                }
            }
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (index in indices) {
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                    Photo(index, Modifier.fillMaxWidth())
                    Gap(12)
                    Caption(index)
                }
            }
        }
    }
}

@Composable
private fun Caption(index: Int) {
    Column {
        Label(names[index], 17, 23, medium)
        Gap(4)
        Label(money(prices[index]), 17, 23, color = graphite)
    }
}

@Composable
private fun BackButton(back: () -> Unit, margin: Dp) {
    Row(Modifier.padding(start = margin - 4.dp, top = 12.dp).testTag("back")
        .heightIn(min = 52.dp).clip(RoundedCornerShape(12.dp)).control(back)
        .padding(start = 4.dp, end = 14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Glyph("back", 24, green)
        Label("Меню", 17, 24, medium, green)
    }
}

@Composable
private fun Volumes(drink: Drink, stacked: Boolean, choose: (Int) -> Unit) {
    val segment = @Composable { size: Int, modifier: Modifier ->
        val selected = drink.size == size
        val shape = RoundedCornerShape(16.dp)
        Box(modifier.testTag("size$size").clip(shape).background(if (selected) sage else paper)
            .border(if (selected) 2.dp else 1.dp, if (selected) green else Color(0xFFC8BFB0), shape)
            .control({ choose(size) }, selected, Role.RadioButton)) {
            if (selected) Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(18.dp)
                .background(green, CircleShape), contentAlignment = Alignment.Center) {
                Glyph("check", 13, Color.White)
            }
            val amount = @Composable { Label(volume(size), 17, 23, medium, if (selected) green else ink) }
            val cost = @Composable { Label(money(price(size, drink.oat)), 16, 22, color = if (selected) green else graphite) }
            if (stacked) {
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 12.dp, end = 36.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    amount()
                    cost()
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Cup(size, if (selected) green else graphite)
                    Gap(8)
                    amount()
                    Gap(3)
                    cost()
                }
            }
        }
    }
    if (stacked) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (size in sizes) segment(size, Modifier.fillMaxWidth())
        }
    } else {
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (size in sizes) segment(size, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Milk(oat: Boolean, stacked: Boolean, choose: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        for (option in listOf(false, true)) {
            if (option) Rule()
            val selected = oat == option
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag(if (option) "oat" else "regular")
                .control({ choose(option) }, selected, Role.RadioButton).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                Box(Modifier.size(22.dp).border(if (selected) 2.dp else 1.5.dp,
                    if (selected) green else graphite, CircleShape), contentAlignment = Alignment.Center) {
                    if (selected) Spacer(Modifier.size(12.dp).background(green, CircleShape))
                }
                val extra = @Composable {
                    Label(if (option) "+${money(50)}" else "Включено", 16, 23, color = graphite)
                }
                Column(Modifier.weight(1f)) {
                    Label(if (option) "Овсяное" else "Обычное", 18, 25,
                        if (selected) medium else FontWeight.Normal)
                    if (stacked) extra()
                }
                if (!stacked) extra()
            }
        }
    }
}

@Composable
private fun Primary(text: String, modifier: Modifier, forward: Boolean, click: () -> Unit) {
    Row(modifier.fillMaxWidth().heightIn(min = if (forward) 52.dp else 60.dp)
        .clip(RoundedCornerShape(16.dp)).background(green).control(click, filled = true)
        .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        Label(text, if (forward) 17 else 18, 25, medium, Color.White)
        if (forward) Glyph("forward", 20, Color.White)
    }
}

@Composable
private fun Footer(drink: Drink, detail: Boolean, margin: Dp, stacked: Boolean, change: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(if (detail && !drink.active) paper else tray)) {
        Rule()
        Box(Modifier.fillMaxWidth().padding(start = margin, end = margin, top = 18.dp, bottom = 24.dp)) {
            when {
                drink.active -> {
                    val total = @Composable {
                        Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                            Label("В корзине", 15, 21, medium, green)
                            Label(money(drink.unitPrice.toLong() * drink.count), 25, 32, strong)
                        }
                    }
                    if (stacked) {
                        Column {
                            total()
                            Gap(8)
                            Stepper(drink.count, change)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            total()
                            Stepper(drink.count, change)
                        }
                    }
                }
                detail -> Primary("Добавить за ${drink.unitPrice} ₽", Modifier.testTag("action"), false) { change(1) }
                else -> Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph("bag", 25, graphite)
                    Label("Корзина пуста", 17, 24, medium, graphite, Modifier.weight(1f))
                    Label(money(0), 21, 28, medium, graphite)
                }
            }
        }
    }
}

@Composable
private fun Stepper(count: Int, change: (Int) -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(16.dp)).background(green),
        verticalAlignment = Alignment.CenterVertically) {
        for (delta in listOf(-1, 1)) {
            val plus = delta == 1
            if (plus) {
                Box(Modifier.widthIn(min = 40.dp).clearAndSetSemantics {
                    contentDescription = "Количество чашек: $count"
                }, contentAlignment = Alignment.Center) {
                    Label(count.toString(), 20, 27, medium, Color.White)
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
                "back", "forward" -> {
                    val d = if (name == "back") 1 else -1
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

@Composable
private fun Cup(ml: Int, color: Color) {
    Canvas(Modifier.size(32.dp)) {
        val u = size.width / 32f
        val top = (2f + (400 - ml) * 0.04f) * u
        val half = (10f - (400 - ml) * 0.01f) * u
        val left = 16*u - half
        val right = 16*u + half
        val outline = Path().apply {
            moveTo(left, top + 5*u); lineTo(left + 1.5f*u, top); lineTo(right - 1.5f*u, top)
            lineTo(right, top + 5*u); close()
            moveTo(left + u, top + 5*u); lineTo(left + 4*u, 30*u); lineTo(right - 4*u, 30*u)
            lineTo(right - u, top + 5*u)
        }
        drawPath(outline, color, style = Stroke(1.8f*u, join = StrokeJoin.Round))
    }
}
