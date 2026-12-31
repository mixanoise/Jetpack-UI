package lab.round.review

import lab.round.MenuPhoto

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFFFFCF8)
private val Ink = Color(0xFF30221C)
private val Muted = Color(0xFF71645A)
private val Rule = Color(0xFFE7DFD6)
private val Cream = Color(0xFFF4EEE6)
private val Roast = Color(0xFF963F21)
private val Peach = Color(0xFFFFE3D2)
private val Round = RoundedCornerShape(18.dp)
private val Body = TextStyle(fontSize = 16.sp, lineHeight = 22.sp)
private val Note = TextStyle(fontSize = 14.sp, lineHeight = 19.sp)
private val Label = Body.copy(fontWeight = FontWeight.Medium)
private val Title = TextStyle(fontSize = 21.sp, lineHeight = 26.sp,
    fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
private val Display = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
    fontSize = 34.sp, lineHeight = 41.sp, letterSpacing = (-1).sp)

private data class Coffee(val name: String, val recipe: String, val price: Int)
private val menu = listOf(
    Coffee("Капучино", "Эспрессо, молоко и плотная молочная пена", 210),
    Coffee("Латте", "Эспрессо с большим количеством молока", 280),
    Coffee("Американо", "Двойной эспрессо и горячая вода", 170),
    Coffee("Айс-латте", "Эспрессо, холодное молоко и лёд", 320)
)
private val filters = listOf("Все", "Горячие", "Холодные")
private val milk = listOf("Обычное", "Овсяное")
private val volumes = listOf(200, 300, 400)

// The first six lines are pairs of regular and oat cappuccinos, ordered by volume.
private fun drink(line: Int) = (line - 5).coerceAtLeast(0)
private fun cost(line: Int) = if (line < 6) {
    menu[0].price + (line / 2) * 50 + (line % 2) * 50
} else menu[drink(line)].price

private fun configuration(line: Int): String = if (line < 6) {
    "${volumes[line / 2]} мл · ${milk[line % 2].lowercase()} молоко"
} else menu[drink(line)].name

private fun countText(n: Int): String {
    val word = when {
        n % 100 in 11..14 -> "напитков"
        n % 10 == 1 -> "напиток"
        n % 10 in 2..4 -> "напитка"
        else -> "напитков"
    }
    return "$n $word"
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var page by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var variant by rememberSaveable { mutableIntStateOf(2) }
    var basket by rememberSaveable {
        mutableStateOf(IntArray(9).apply { if (initialActive) this[2] = 1 })
    }
    val menuScroll = rememberScrollState()
    val change: (Int, Int) -> Unit = { line, delta ->
        val next = basket[line] + delta
        if (next >= 0) {
            basket = basket.copyOf().also { it[line] = next }
            if (line < 6 && next > 0) variant = line
        }
    }
    val back = { page = -1 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = page >= 0, onBack = back)
    }
    Box(modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            if (page < 0) {
                Catalogue(filter, { filter = it }, menuScroll, basket, onOpen = { index ->
                    if (index == 0 && basket[variant] == 0) {
                        variant = (0..5).firstOrNull { basket[it] > 0 } ?: variant
                    }
                    page = index
                }, change = change)
            } else {
                val line = if (page == 0) variant else page + 5
                Detail(page, line, basket, { variant = it }, back, change)
            }
        }
    }
}

@Composable
private fun Copy(
    value: String, style: TextStyle = Body, color: Color = Ink, modifier: Modifier = Modifier
) {
    BasicText(value, modifier, style.copy(color = color))
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
}

private enum class Mark { Back, Next, Check, Plus, Minus, Pin, Bag, Cup }

@Composable
private fun Icon(mark: Mark, tint: Color, extent: Int = 22) {
    Canvas(Modifier.size(extent.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(u * 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun point(x: Int, y: Int) = Offset(x * u, y * u)
        fun line(x: Int, y: Int, x2: Int, y2: Int) =
            drawLine(tint, point(x,y), point(x2,y2), stroke.width, StrokeCap.Round)
        when (mark) {
            Mark.Plus, Mark.Minus -> {
                line(5,12,19,12)
                if (mark == Mark.Plus) line(12,5,12,19)
            }
            Mark.Back -> { line(4,12,20,12); line(4,12,11,5); line(4,12,11,19) }
            Mark.Next -> { line(9,6,15,12); line(9,18,15,12) }
            Mark.Check -> { line(4,12,10,18); line(10,18,20,6) }
            Mark.Bag -> {
                drawPath(Path().apply {
                    moveTo(4*u,8*u); lineTo(20*u,8*u); lineTo(21*u,21*u)
                    lineTo(3*u,21*u); close()
                }, tint, style = stroke)
                drawArc(tint, 180f, 180f, false, point(8,3), Size(8*u,10*u), style = stroke)
            }
            Mark.Pin -> {
                drawPath(Path().apply {
                    moveTo(12*u,22*u)
                    cubicTo(9*u,19*u,4*u,14*u,4*u,10*u)
                    cubicTo(4*u,0f,20*u,0f,20*u,10*u)
                    cubicTo(20*u,14*u,15*u,19*u,12*u,22*u)
                }, tint, style = stroke)
                drawCircle(tint, 2.5f*u, point(12,10), style = stroke)
            }
            Mark.Cup -> {
                line(3,6,21,6)
                line(6,3,18,3)
                line(5,6,7,21)
                line(19,6,17,21)
                line(7,21,17,21)
            }
        }
    }
}

@Composable
private fun Pickup() {
    Column(horizontalAlignment = Alignment.End) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.Pin, Roast, 18)
            Spacer(Modifier.width(5.dp))
            Copy("Большая, 12", Label)
        }
        Copy("Самовывоз через 10 мин", Note, Muted)
    }
}

@Composable
private fun ColumnScope.Catalogue(
    filter: Int, setFilter: (Int) -> Unit, scroll: ScrollState, basket: IntArray,
    onOpen: (Int) -> Unit, change: (Int, Int) -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 15.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Copy("Зерно", Display.copy(fontSize = 37.sp, lineHeight = 45.sp), Ink,
            Modifier.semantics { heading() })
        Pickup()
    }
    Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 20.dp)) {
        filters.forEachIndexed { i, label ->
            val selected = i == filter
            Column(Modifier.weight(if (i == 0) 0.72f else 1.14f)
                .selectable(selected, role = Role.Tab, onClick = { setFilter(i) }),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                    Copy(label, if (selected) Label.copy(fontWeight = FontWeight.Bold) else Label,
                        if (selected) Roast else Muted)
                }
                Box(Modifier.fillMaxWidth().height(3.dp).background(if (selected) Roast else Cream))
            }
        }
    }
    Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = 20.dp)) {
        val visible = menu.indices.filter { filter == 0 || (filter == 2) == (it == 3) }
        visible.forEachIndexed { position, index ->
            key(index) {
                if (position > 0) Divider()
                val lines = basket.indices.filter { drink(it) == index && basket[it] > 0 }
                val amount = lines.sumOf { basket[it] }
                val coffee = menu[index]
                val target = if (index == 0) Modifier.testTag("open") else Modifier
                Row(target.fillMaxWidth().clickable(role = Role.Button, onClick = { onOpen(index) })
                    .padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        MenuPhoto(index, Modifier.size(120.dp).clip(Round))
                        if (amount > 0) {
                            Row(Modifier.align(Alignment.TopEnd).padding(6.dp)
                                .background(Ink, CircleShape).padding(horizontal = 8.dp, vertical = 4.dp)
                                .semantics { contentDescription = "В корзине" },
                                verticalAlignment = Alignment.CenterVertically) {
                                Icon(Mark.Check, Paper, 15)
                                Spacer(Modifier.width(3.dp))
                                Copy("$amount", Note.copy(fontWeight = FontWeight.Bold), Paper)
                            }
                        }
                    }
                    Spacer(Modifier.width(17.dp))
                    Column(Modifier.weight(1f)) {
                        Copy(coffee.name, Title)
                        Spacer(Modifier.height(4.dp))
                        Copy(if (index == 0 && lines.size == 1) configuration(lines.first())
                            else coffee.recipe, Note, Muted, Modifier.heightIn(min = 38.dp))
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            val price = when {
                                lines.isEmpty() && index == 0 -> "от ${coffee.price} ₽"
                                lines.isEmpty() -> "${coffee.price} ₽"
                                lines.size > 1 -> {
                                    val subtotal = lines.sumOf { basket[it].toLong() * cost(it) }
                                    "$subtotal ₽ в корзине"
                                }
                                amount > 1 -> "$amount × ${cost(lines.single())} ₽"
                                else -> "${cost(lines.single())} ₽"
                            }
                            Copy(price, Label.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                if (amount > 0) Roast else Ink, Modifier.weight(1f, fill = false))
                            Box(Modifier.size(34.dp).background(Cream, CircleShape),
                                contentAlignment = Alignment.Center) { Icon(Mark.Next, Ink, 18) }
                        }
                    }
                }
            }
        }
    }
    Basket(basket, change)
}

@Composable
private fun Basket(basket: IntArray, change: (Int, Int) -> Unit) {
    val lines = basket.indices.filter { basket[it] > 0 }
    val total = lines.sumOf { basket[it].toLong() * cost(it) }
    val count = basket.sum()
    Divider()
    Column(Modifier.fillMaxWidth().background(Cream).padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = if (count == 0) 60.dp else 32.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.Bag, if (count == 0) Muted else Roast, 24)
            Spacer(Modifier.width(10.dp))
            Copy(if (count == 0) "Корзина пуста" else countText(count), Label,
                if (count == 0) Muted else Ink, Modifier.weight(1f))
            Copy("$total ₽", Title, if (count == 0) Muted else Ink)
        }
        if (lines.isNotEmpty()) {
            Column(Modifier.heightIn(max = 192.dp).verticalScroll(rememberScrollState())) {
                lines.forEach { line ->
                    key(line) {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Copy(menu[drink(line)].name, Label)
                                if (line < 6) Copy(configuration(line), Note, Muted)
                            }
                            Stepper(line, basket[line], false) { change(line, it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Detail(
    index: Int, line: Int, basket: IntArray, choose: (Int) -> Unit,
    back: () -> Unit, change: (Int, Int) -> Unit
) {
    val coffee = menu[index]
    val quantity = basket[line]
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 22.dp, top = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.testTag("back").heightIn(min = 48.dp).clip(CircleShape)
            .clickable(role = Role.Button, onClick = back).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.Back, Ink)
            Spacer(Modifier.width(8.dp))
            Copy("Меню", Label)
        }
        Pickup()
    }
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(10.dp))
        if (index == 0) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MenuPhoto(index, Modifier.size(168.dp).clip(Round))
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Copy(coffee.name, Display.copy(fontSize = 30.sp, lineHeight = 37.sp),
                        modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.height(9.dp))
                    Copy(coffee.recipe, Body, Muted)
                }
            }
            Spacer(Modifier.height(36.dp))
            Copy("Объём и молоко", Title, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(18.dp))
            PriceGrid(line, basket, choose)
        } else {
            MenuPhoto(index, Modifier.fillMaxWidth().aspectRatio(1.12f).clip(Round))
            Spacer(Modifier.height(22.dp))
            Copy(coffee.name, Display, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(8.dp))
            Copy(coffee.recipe, Body, Muted)
        }
        Spacer(Modifier.height(20.dp))
    }
    Divider()
    Column(Modifier.fillMaxWidth().background(Cream).padding(horizontal = 20.dp, vertical = 20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Copy(configuration(line), Label, modifier = Modifier.weight(1f))
            if (quantity > 1) Copy("${cost(line)} ₽ за шт.", Note, Muted)
        }
        Spacer(Modifier.height(14.dp))
        if (quantity == 0) {
            Box(Modifier.testTag("action").fillMaxWidth().heightIn(min = 60.dp).clip(Round)
                .background(Roast).clickable(role = Role.Button) { change(line, 1) },
                contentAlignment = Alignment.Center) {
                Copy("Добавить за ${cost(line)} ₽", Label.copy(fontSize = 18.sp), Paper)
            }
        } else {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Mark.Check, Roast, 19)
                        Spacer(Modifier.width(5.dp))
                        Copy("В корзине", Label, Roast)
                    }
                    Copy("${cost(line).toLong() * quantity} ₽", Title)
                }
                Stepper(line, quantity, true) { change(line, it) }
            }
        }
    }
}

@Composable
private fun PriceGrid(selected: Int, basket: IntArray, choose: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Spacer(Modifier.weight(1f))
            milk.forEachIndexed { column, name ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Copy(name, Label)
                    Copy(if (column == 0) "без доплаты" else "+50 ₽", Note, Muted)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        volumes.forEachIndexed { row, volume ->
            Divider()
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(32.dp), contentAlignment = Alignment.Center) {
                        Icon(Mark.Cup, Muted, 20 + row * 4)
                    }
                    Spacer(Modifier.width(6.dp))
                    Copy("$volume мл", Label)
                }
                repeat(2) { column ->
                    val line = row * 2 + column
                    val picked = line == selected
                    val amount = basket[line]
                    val foreground = if (picked) Paper else Ink
                    Column(Modifier.weight(1f).heightIn(min = 68.dp).clip(Round)
                        .background(if (picked) Ink else Cream)
                        .selectable(picked, role = Role.RadioButton, onClick = { choose(line) })
                        .semantics { contentDescription = configuration(line) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (picked) {
                                Icon(Mark.Check, Peach, 18)
                                Spacer(Modifier.width(5.dp))
                            }
                            Copy("${cost(line)} ₽", Label.copy(fontSize = 18.sp), foreground)
                        }
                        if (amount > 0) {
                            Copy("В корзине · $amount", Note.copy(fontSize = 13.sp),
                                if (picked) Peach else Roast)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stepper(line: Int, quantity: Int, detail: Boolean, change: (Int) -> Unit) {
    val extent = if (detail) 58.dp else 48.dp
    val item = if (line < 6) "Капучино, ${configuration(line)}" else configuration(line)
    val decrease = if (quantity == 1) "Убрать из корзины" else "Уменьшить количество"
    Row(Modifier.clip(Round).background(if (detail) Roast else Paper),
        verticalAlignment = Alignment.CenterVertically) {
        val color = if (detail) Paper else Ink
        Box(Modifier.size(extent).clickable(role = Role.Button) { change(-1) }
            .semantics { contentDescription = "$decrease, $item" },
            contentAlignment = Alignment.Center) { Icon(Mark.Minus, color) }
        Box(Modifier.widthIn(min = 32.dp), contentAlignment = Alignment.Center) {
            Copy("$quantity", Title, color)
        }
        val plus = if (detail) Modifier.testTag("action") else Modifier
        Box(plus.size(extent).clickable(role = Role.Button) { change(1) }
            .semantics { contentDescription = "Увеличить количество, $item" },
            contentAlignment = Alignment.Center) { Icon(Mark.Plus, color) }
    }
}
