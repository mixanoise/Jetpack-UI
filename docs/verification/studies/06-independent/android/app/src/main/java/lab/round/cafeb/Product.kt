package lab.round.cafeb

import lab.round.MenuPhoto

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Palette(
    val paper: Color, val ink: Color, val muted: Color, val soft: Color,
    val line: Color, val accent: Color, val onAccent: Color, val tint: Color
)

private val Day = Palette(
    Color(0xFFFFFCF7), Color(0xFF27231F), Color(0xFF6B6157), Color(0xFFF3EEE7),
    Color(0xFFE2DBD1), Color(0xFF214F40), Color.White, Color(0xFFE4EFE7)
)
private val Night = Palette(
    Color(0xFF201F1D), Color(0xFFFFFAF3), Color(0xFFCCC1B6), Color(0xFF322F2C),
    Color(0xFF514C45), Color(0xFFA7DCC1), Color(0xFF103425), Color(0xFF294137)
)
private val Colors = staticCompositionLocalOf { Day }
private val Gutter = 20.dp
private val Tile = RoundedCornerShape(20.dp)
private val Option = RoundedCornerShape(16.dp)
private val Bold = FontWeight.Bold
private val Medium = FontWeight.Medium

private data class Drink(
    val name: String, val description: String, val volumes: List<Int>,
    val prices: List<Int>, val milk: Boolean = true
)
private val drinks = listOf(
    Drink("Капучино", "Эспрессо со взбитым молоком и густой пеной", listOf(200, 300, 400), listOf(210, 260, 310)),
    Drink("Латте", "Много тёплого молока, эспрессо и тонкий слой пены", listOf(300), listOf(280)),
    Drink("Американо", "Двойной эспрессо и горячая вода", listOf(250), listOf(170), false),
    Drink("Айс-латте", "Холодное молоко, эспрессо и кубики льда", listOf(400), listOf(320))
)
private val categories = listOf("Все", "Горячие", "Холодные")
private val milks = listOf("Обычное", "Овсяное")

// Each size has two milk slots. A change of recipe keeps earlier portions intact.
private const val Slots = 6
private fun price(key: Int) = drinks[key / Slots].prices[key % Slots / 2] + 50 * (key % 2)
private fun rub(value: Int) = "$value ₽"
private fun amountText(qty: Int) = "$qty " + when {
    qty % 100 in 11..14 -> "напитков"
    qty % 10 == 1 -> "напиток"
    qty % 10 in 2..4 -> "напитка"
    else -> "напитков"
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var current by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var choices by rememberSaveable { mutableStateOf(intArrayOf(2, 0, 0, 0)) }
    var cart by rememberSaveable {
        mutableStateOf(IntArray(drinks.size * Slots).also { if (initialActive) it[2] = 1 })
    }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val menuScroll = rememberScrollState()
    val filterScroll = rememberScrollState()
    val active = cart.indices.filter { cart[it] > 0 }
    fun change(key: Int, delta: Int) {
        cart = cart.copyOf().also { it[key] = (it[key] + delta).coerceAtLeast(0) }
        if (cart.count { it > 0 } < 2) expanded = false
    }
    fun back() {
        if (current >= 0) current = -1 else expanded = false
    }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = current >= 0 || expanded) { back() }
    }
    CompositionLocalProvider(Colors provides if (dark) Night else Day) {
        Box(modifier.fillMaxSize().background(Colors.current.paper), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                if (current < 0) {
                    Catalog(
                        filter, { filter = it }, cart, menuScroll, filterScroll,
                        open = { index ->
                            val existing = active.firstOrNull { it / Slots == index }
                            if (existing != null && cart[index * Slots + choices[index]] == 0) {
                                choices = choices.copyOf().also { it[index] = existing % Slots }
                            }
                            current = index
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Basket(cart, active, expanded, { expanded = !expanded }, ::change)
                } else {
                    val index = current
                    val key = index * Slots + choices[index]
                    Details(index, key, cart[key], ::back,
                        choose = { next -> choices = choices.copyOf().also { it[index] = next } },
                        adjust = { delta -> change(key, delta) }
                    )
                }
            }
        }
    }
}

@Composable
private fun Label(
    text: String, size: Int, weight: FontWeight = FontWeight.Normal,
    color: Color = Colors.current.ink, modifier: Modifier = Modifier,
    family: FontFamily = FontFamily.SansSerif
) {
    BasicText(text, modifier, style = TextStyle(
        color = color, fontFamily = family, fontSize = size.sp, lineHeight = (size + 6).sp,
        letterSpacing = (if (size >= 28) -0.8f else -0.15f).sp, fontWeight = weight,
        fontFeatureSettings = "tnum"
    ))
}

@Composable
private fun Catalog(
    filter: Int, select: (Int) -> Unit, cart: IntArray, scroll: ScrollState,
    filterScroll: ScrollState, open: (Int) -> Unit, modifier: Modifier
) {
    val c = Colors.current
    val visible = when (filter) {
        1 -> listOf(0, 1, 2)
        2 -> listOf(3)
        else -> drinks.indices.toList()
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = if (maxWidth.value / LocalDensity.current.fontScale < 340) 1 else 2
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(top = 24.dp, bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Gutter), verticalAlignment = Alignment.CenterVertically) {
                Label("Зерно", 38, Bold, c.accent, Modifier.semantics { heading() }, FontFamily.Serif)
                Spacer(Modifier.weight(1f).widthIn(min = 8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Glyph(Sign.Pin, c.accent, 18)
                        Spacer(Modifier.width(5.dp))
                        Label("Большая, 12", 16, Bold)
                    }
                    Spacer(Modifier.height(2.dp))
                    Label("Самовывоз через 10 минут", 14, color = c.muted)
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(filterScroll).padding(horizontal = Gutter).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categories.forEachIndexed { i, title ->
                    val selected = filter == i
                    val ink = if (selected) c.onAccent else c.ink
                    Row(
                        Modifier.clip(CircleShape).background(if (selected) c.accent else c.soft)
                            .selectable(selected, role = Role.Tab, onClick = { select(i) })
                            .heightIn(min = 48.dp).padding(horizontal = 21.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (i != 0) {
                            Glyph(if (i == 1) Sign.Steam else Sign.Cold, ink, 18)
                            Spacer(Modifier.width(7.dp))
                        }
                        Label(title, 16, Medium, ink)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Column(Modifier.padding(horizontal = Gutter), verticalArrangement = Arrangement.spacedBy(26.dp)) {
                visible.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { i ->
                            val count = (0 until Slots).sumOf { cart[i * Slots + it] }
                            DrinkTile(i, count, { open(i) }, Modifier.weight(1f))
                        }
                        if (row.size < columns) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DrinkTile(index: Int, quantity: Int, open: () -> Unit, modifier: Modifier) {
    val c = Colors.current
    val item = drinks[index]
    val tag = if (index == 0) Modifier.testTag("open") else Modifier
    Column(
        modifier.then(tag).clip(RoundedCornerShape(20.dp, 20.dp, 8.dp, 8.dp))
            .clickable(role = Role.Button, onClickLabel = "Выбрать напиток", onClick = open)
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.92f).clip(Tile).background(c.soft)) {
            MenuPhoto(index, Modifier.matchParentSize())
            if (quantity > 0) {
                Row(
                    Modifier.align(Alignment.TopEnd).padding(10.dp).background(c.accent, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(Sign.Check, c.onAccent, 16)
                    Spacer(Modifier.width(4.dp))
                    Label("$quantity шт.", 14, Bold, c.onAccent)
                }
            }
        }
        Row(
            Modifier.padding(top = 12.dp, start = 3.dp, end = 1.dp, bottom = 3.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Label(item.name, 19, Bold)
                Spacer(Modifier.height(2.dp))
                Label((if (item.prices.size > 1) "от " else "") + rub(item.prices.first()), 16, Medium, c.muted)
            }
            Box(Modifier.size(40.dp).background(c.tint, CircleShape), contentAlignment = Alignment.Center) {
                Glyph(Sign.Plus, c.accent, 22)
            }
        }
    }
}

@Composable
private fun ColumnScope.Details(
    index: Int, key: Int, count: Int, back: () -> Unit, choose: (Int) -> Unit, adjust: (Int) -> Unit
) {
    val c = Colors.current
    val drink = drinks[index]
    val sizeIndex = key % Slots / 2
    val milk = key % 2
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.27f).background(c.soft)) {
            MenuPhoto(index, Modifier.matchParentSize())
            Box(
                Modifier.padding(start = 16.dp, top = 16.dp).size(48.dp).clip(CircleShape)
                    .background(c.paper).testTag("back").semantics { contentDescription = "Назад к меню" }
                    .clickable(role = Role.Button, onClick = back),
                contentAlignment = Alignment.Center
            ) { Glyph(Sign.Back, c.ink, 24) }
        }
        Column(Modifier.padding(horizontal = Gutter, vertical = 22.dp)) {
            Label(drink.name, 32, Bold, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(5.dp))
            Label(drink.description, 16, color = c.muted)
            Spacer(Modifier.height(26.dp))
            Label("Объём", 20, Bold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                drink.volumes.forEachIndexed { i, volume ->
                    val selected = i == sizeIndex
                    val option = if (drink.volumes.size == 1) Modifier else
                        Modifier.selectable(selected, role = Role.RadioButton, onClick = { choose(i * 2 + milk) })
                    Column(
                        Modifier.weight(1f).clip(Option).background(if (selected) c.tint else c.paper)
                            .border(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.line, Option)
                            .then(option).padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Label("$volume мл", 17, Bold, if (selected) c.accent else c.ink)
                        Spacer(Modifier.height(3.dp))
                        Label(rub(drink.prices[i]), 15, Medium, if (selected) c.accent else c.muted)
                    }
                }
            }
            if (drink.milk) {
                Spacer(Modifier.height(26.dp))
                Label("Молоко", 20, Bold)
                Spacer(Modifier.height(6.dp))
                Column(Modifier.selectableGroup()) {
                    milks.forEachIndexed { i, name ->
                        if (i > 0) Line()
                        val selected = milk == i
                        Row(
                            Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton,
                                onClick = { choose(sizeIndex * 2 + i) }).heightIn(min = 56.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Label(name, 17, if (selected) Medium else FontWeight.Normal, modifier = Modifier.weight(1f))
                            if (i > 0) Label("+50 ₽", 16, Medium, c.muted, Modifier.padding(end = 14.dp))
                            Box(
                                Modifier.size(23.dp).border(2.dp, if (selected) c.accent else c.muted, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Spacer(Modifier.size(13.dp).background(c.accent, CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
    Line()
    Box(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 18.dp)) {
        if (count == 0) {
            Box(
                Modifier.fillMaxWidth().clip(Option).background(c.accent).testTag("action")
                    .clickable(role = Role.Button, onClick = { adjust(1) }).heightIn(min = 60.dp),
                contentAlignment = Alignment.Center
            ) { Label("Добавить за " + rub(price(key)), 18, Bold, c.onAccent) }
        } else {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Glyph(Sign.Check, c.accent, 19)
                        Spacer(Modifier.width(5.dp))
                        Label("В корзине", 16, Medium, c.accent)
                    }
                    Label(rub(price(key) * count), 22, Bold)
                }
                Stepper(count, adjust, true)
            }
        }
    }
}

@Composable
private fun Basket(
    cart: IntArray, active: List<Int>, expanded: Boolean, toggle: () -> Unit,
    change: (Int, Int) -> Unit
) {
    val c = Colors.current
    val total = active.sumOf { price(it) * cart[it] }
    Line()
    if (expanded && active.size > 1) {
        Column(Modifier.heightIn(max = 230.dp).verticalScroll(rememberScrollState()).padding(horizontal = Gutter)) {
            active.forEach { key ->
                val drink = drinks[key / Slots]
                val volume = drink.volumes[key % Slots / 2]
                val milk = if (drink.milk) " · " + milks[key % 2].lowercase() else ""
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label(drink.name + " · " + rub(price(key) * cart[key]), 16, Bold)
                        Label("$volume мл" + milk, 14, color = c.muted)
                    }
                    Stepper(cart[key], { change(key, it) })
                }
                Line()
            }
        }
    }
    val single = active.singleOrNull()
    val more = if (active.size > 1) Modifier.clickable(
        role = Role.Button, onClickLabel = if (expanded) "Свернуть корзину" else "Показать корзину", onClick = toggle
    ) else Modifier
    Row(
        Modifier.fillMaxWidth().then(more).padding(horizontal = Gutter, vertical = 18.dp).heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val ink = if (active.isEmpty()) c.muted else c.accent
        Glyph(Sign.Bag, ink, 26)
        Spacer(Modifier.width(12.dp))
        if (active.isEmpty()) {
            Label("Корзина пуста", 17, Medium, ink, Modifier.weight(1f))
            Label(rub(0), 18, Medium, ink)
        } else {
            Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
                Label(amountText(cart.sum()), 15, Medium, c.muted)
                Label(rub(total), 22, Bold)
            }
            if (single != null) Stepper(cart[single], { change(single, it) })
            else Glyph(if (expanded) Sign.Down else Sign.Up, ink, 24)
        }
    }
}

@Composable
private fun Stepper(count: Int, adjust: (Int) -> Unit, detail: Boolean = false) {
    val c = Colors.current
    Row(Modifier.clip(Option).background(c.accent), verticalAlignment = Alignment.CenterVertically) {
        for (delta in listOf(-1, 1)) {
            val add = delta > 0
            val tag = if (detail && add) Modifier.testTag("action") else Modifier
            if (add) Box(Modifier.widthIn(min = 40.dp), contentAlignment = Alignment.Center) {
                Label(count.toString(), 19, Bold, c.onAccent)
            }
            Box(
                Modifier.size(54.dp).then(tag).semantics {
                    contentDescription = if (add) "Увеличить количество"
                        else if (count == 1) "Удалить из корзины" else "Уменьшить количество"
                }.clickable(role = Role.Button, onClick = { adjust(delta) }),
                contentAlignment = Alignment.Center
            ) { Glyph(if (add) Sign.Plus else Sign.Minus, c.onAccent, 22) }
        }
    }
}

@Composable
private fun Line() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Colors.current.line))
}

private enum class Sign { Pin, Bag, Plus, Minus, Check, Back, Up, Down, Steam, Cold }

@Composable
private fun Glyph(sign: Sign, ink: Color, dpSize: Int) {
    Canvas(Modifier.size(dpSize.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val path = Path()
            with(path) {
                when (sign) {
                    Sign.Pin -> {
                        moveTo(12f, 22f)
                        cubicTo(10f, 20f, 4f, 15f, 4f, 10f)
                        cubicTo(4f, -0.5f, 20f, -0.5f, 20f, 10f)
                        cubicTo(20f, 15f, 14f, 20f, 12f, 22f)
                        close()
                        drawCircle(ink, 2.7f, Offset(12f, 10f), style = stroke)
                    }
                    Sign.Bag -> {
                        moveTo(4.5f, 7.5f)
                        lineTo(19.5f, 7.5f)
                        lineTo(21f, 19f)
                        cubicTo(21f, 21f, 20f, 21.5f, 18f, 21.5f)
                        lineTo(6f, 21.5f)
                        cubicTo(4f, 21.5f, 3f, 21f, 3f, 19f)
                        close()
                        moveTo(8f, 10f)
                        lineTo(8f, 6f)
                        cubicTo(8f, 1f, 16f, 1f, 16f, 6f)
                        lineTo(16f, 10f)
                    }
                    Sign.Plus, Sign.Minus -> {
                        moveTo(5f, 12f); lineTo(19f, 12f)
                        if (sign == Sign.Plus) { moveTo(12f, 5f); lineTo(12f, 19f) }
                    }
                    Sign.Check -> { moveTo(4f, 12f); lineTo(9f, 17f); lineTo(20f, 6f) }
                    Sign.Back -> {
                        moveTo(11f, 4f); lineTo(3f, 12f); lineTo(11f, 20f)
                        moveTo(3f, 12f); lineTo(21f, 12f)
                    }
                    Sign.Up -> { moveTo(5f, 15f); lineTo(12f, 8f); lineTo(19f, 15f) }
                    Sign.Down -> { moveTo(5f, 9f); lineTo(12f, 16f); lineTo(19f, 9f) }
                    Sign.Steam -> {
                        for (x in listOf(5f, 12f, 19f)) {
                            moveTo(x, 20f)
                            cubicTo(x - 5f, 14f, x + 5f, 11f, x, if (x == 12f) 2f else 5f)
                        }
                    }
                    Sign.Cold -> {
                        moveTo(12f, 1.5f); lineTo(12f, 22.5f)
                        moveTo(3f, 6.5f); lineTo(21f, 17.5f)
                        moveTo(3f, 17.5f); lineTo(21f, 6.5f)
                        moveTo(8f, 4f); lineTo(12f, 7f); lineTo(16f, 4f)
                        moveTo(8f, 20f); lineTo(12f, 17f); lineTo(16f, 20f)
                    }
                }
            }
            drawPath(path, ink, style = stroke)
        }
    }
}
