package lab.round.cafea

import lab.round.MenuPhoto

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFFBF9F5)
private val Ink = Color(0xFF28251F)
private val Secondary = Color(0xFF706B62)
private val Pine = Color(0xFF214D3C)
private val Sage = Color(0xFFE6EFE7)
private val Sand = Color(0xFFF0ECE5)
private val Line = Color(0xFFE3DFD6)
private val Pill = RoundedCornerShape(50)
private val names = listOf("Капучино", "Латте", "Американо", "Айс-латте")
private val descriptions = listOf(
    "Эспрессо и тёплое молоко под плотной шапкой бархатистой пены.",
    "Много тёплого молока, порция эспрессо и тонкий слой нежной пены.",
    "Эспрессо с горячей водой. Чистый вкус кофе без добавления молока.",
    "Холодное молоко, эспрессо и крупные кубики льда."
)
private val volumes = listOf(200, 300, 400)
private val basePrices = listOf(210, 260, 310)

// The first six entries contain the three sizes with two milk choices each.
private fun unitPrice(key: Int) = when (key) {
    6 -> 280
    7 -> 170
    8 -> 320
    else -> basePrices[key / 2] + (key % 2) * 50
}

private fun countLabel(n: Int): String {
    val noun = when {
        n % 100 in 11..14 -> "напитков"
        n % 10 == 1 -> "напиток"
        n % 10 in 2..4 -> "напитка"
        else -> "напитков"
    }
    return "$n $noun"
}

@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var drink by rememberSaveable { mutableIntStateOf(0) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var variant by rememberSaveable { mutableIntStateOf(2) }
    var cart by rememberSaveable {
        mutableStateOf(IntArray(9).apply { if (initialActive) this[2] = 1 })
    }
    val menuScroll = rememberScrollState()
    val adjust: (Int, Int) -> Unit = { key, delta ->
        cart = cart.copyOf().apply { this[key] = (this[key] + delta).coerceAtLeast(0) }
    }
    BackHandler(enabled = detail) { detail = false }
    Column(modifier.fillMaxSize().background(Paper)) {
        if (detail) {
            val key = if (drink == 0) variant else drink + 5
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth()) {
                    MenuPhoto(
                        drink,
                        Modifier.fillMaxWidth().height(if (drink == 0) 316.dp else 412.dp)
                            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    )
                    Box(
                        Modifier.padding(18.dp).size(48.dp).clip(CircleShape)
                            .background(Paper).testTag("back")
                            .clickable(role = Role.Button) { detail = false }
                            .semantics { contentDescription = "Назад в меню" },
                        contentAlignment = Alignment.Center
                    ) { Mark("back", Ink, 24) }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 22.dp)) {
                    Label(names[drink], 33, 40, 700)
                    Spacer(Modifier.height(6.dp))
                    Label(descriptions[drink], 16, 23, 400, Secondary)
                    if (drink == 0) {
                        Choices(variant, cart) { variant = it }
                    } else {
                        Spacer(Modifier.height(28.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(Sand).padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Label("Объём", 17, 24, 500)
                            Label(if (drink == 3) "400 мл" else "300 мл", 17, 24, 600)
                        }
                    }
                }
            }
            DetailFooter(cart[key], unitPrice(key)) { adjust(key, it) }
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(menuScroll)
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp)
            ) {
                Brand()
                Spacer(Modifier.height(26.dp))
                Categories(filter) { filter = it }
                Spacer(Modifier.height(24.dp))
                val visible = names.indices.filter { filter == 0 || (it == 3) == (filter == 2) }
                visible.chunked(2).forEachIndexed { row, pair ->
                    if (row != 0) Spacer(Modifier.height(26.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        pair.forEach { index ->
                            val quantity = if (index == 0) (0..5).sumOf { cart[it] } else cart[index + 5]
                            DrinkCard(index, quantity, Modifier.weight(1f)) {
                                if (index == 0 && cart[variant] == 0 && quantity > 0) {
                                    variant = (0..5).first { cart[it] > 0 }
                                }
                                drink = index
                                detail = true
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            CartFooter(cart, adjust)
        }
    }
}

@Composable
private fun Brand() {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark("bean", Pine, 35)
            Spacer(Modifier.width(7.dp))
            BasicText(
                "Зерно",
                style = TextStyle(
                    color = Pine, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 38.sp, letterSpacing = (-1.6).sp, lineHeight = 50.sp
                )
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Mark("pin", Pine, 18)
                Spacer(Modifier.width(4.dp))
                Label("Большая, 12", 16, 22, 600)
            }
            Spacer(Modifier.height(3.dp))
            Label("Самовывоз через 10 мин", 13, 19, 400, Secondary)
        }
    }
}

@Composable
private fun Categories(selected: Int, select: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("Все", "Горячие", "Холодные").forEachIndexed { i, name ->
            val active = selected == i
            val textColor = if (active) Color.White else Ink
            Row(
                Modifier.weight(listOf(0.63f, 1f, 1.13f)[i]).height(48.dp)
                    .clip(Pill).background(if (active) Pine else Sand)
                    .selectable(active, role = Role.Tab, onClick = { select(i) }),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (i > 0) {
                    Mark(if (i == 1) "cup" else "snow", textColor, 19)
                    Spacer(Modifier.width(7.dp))
                }
                Label(name, 15, 20, 600, textColor)
            }
        }
    }
}

@Composable
private fun DrinkCard(index: Int, quantity: Int, modifier: Modifier, open: () -> Unit) {
    Column(
        modifier.then(if (index == 0) Modifier.testTag("open") else Modifier)
            .clip(RoundedCornerShape(21.dp, 21.dp, 12.dp, 12.dp))
            .clickable(role = Role.Button, onClickLabel = "Открыть напиток", onClick = open)
    ) {
        Box {
            MenuPhoto(index, Modifier.fillMaxWidth().aspectRatio(0.91f).clip(RoundedCornerShape(21.dp)))
            if (quantity > 0) {
                Row(
                    Modifier.align(Alignment.TopEnd).padding(10.dp).clip(Pill)
                        .background(Pine).padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Mark("check", Color.White, 16)
                    Spacer(Modifier.width(4.dp))
                    Label("$quantity шт.", 13, 18, 600, Color.White)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Label(names[index], 18, 24, 600)
                Spacer(Modifier.height(3.dp))
                Label(if (index == 0) "от 210 ₽" else "${unitPrice(index + 5)} ₽", 16, 22, 500, Secondary)
            }
            Box(
                Modifier.size(46.dp).background(Sage, CircleShape),
                contentAlignment = Alignment.Center
            ) { Mark("plus", Pine, 23) }
        }
    }
}

@Composable
private fun Choices(variant: Int, cart: IntArray, change: (Int) -> Unit) {
    val milk = variant % 2
    val size = variant / 2
    Spacer(Modifier.height(24.dp))
    Label("Объём", 20, 26, 600)
    Spacer(Modifier.height(12.dp))
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        volumes.forEachIndexed { index, volume ->
            val active = size == index
            val shape = RoundedCornerShape(17.dp)
            val hasItem = cart[index * 2] + cart[index * 2 + 1] > 0
            Box(
                Modifier.weight(1f).height(82.dp).clip(shape)
                    .background(if (active) Sage else Color.White)
                    .border(if (active) 2.dp else 1.dp, if (active) Pine else Line, shape)
                    .selectable(active, role = Role.RadioButton, onClick = { change(index * 2 + milk) }),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Label("$volume мл", 17, 23, 600, if (active) Pine else Ink)
                    Spacer(Modifier.height(3.dp))
                    Label("${basePrices[index]} ₽", 15, 21, 500, if (active) Pine else Secondary)
                }
                if (hasItem && !active) {
                    Box(Modifier.align(Alignment.TopEnd).padding(10.dp).size(7.dp).background(Pine, CircleShape))
                }
            }
        }
    }
    Spacer(Modifier.height(24.dp))
    Label("Молоко", 20, 26, 600)
    Spacer(Modifier.height(6.dp))
    Column(Modifier.selectableGroup()) {
        listOf("Обычное", "Овсяное").forEachIndexed { index, text ->
            val active = milk == index
            if (index == 1) Rule()
            Row(
                Modifier.fillMaxWidth().height(56.dp)
                    .selectable(active, role = Role.RadioButton, onClick = { change(size * 2 + index) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(23.dp).border(2.dp, if (active) Pine else Color(0xFFA9A69E), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (active) Box(Modifier.size(13.dp).background(Pine, CircleShape))
                }
                Spacer(Modifier.width(13.dp))
                Label(text, 17, 24, if (active) 600 else 400)
                if (cart[size * 2 + index] > 0 && !active) {
                    Spacer(Modifier.width(10.dp))
                    Mark("check", Pine, 17)
                }
                Spacer(Modifier.weight(1f))
                if (index == 1) Label("+50 ₽", 16, 22, 500, Secondary)
            }
        }
    }
}

@Composable
private fun CartFooter(cart: IntArray, adjust: (Int, Int) -> Unit) {
    val count = cart.sum()
    val total = cart.indices.sumOf { cart[it] * unitPrice(it) }
    val single = cart.indices.singleOrNull { cart[it] > 0 }
    Rule()
    Row(
        Modifier.fillMaxWidth().height(100.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark("bag", if (count == 0) Secondary else Pine, 26)
            Spacer(Modifier.width(11.dp))
            if (count == 0) Label("Корзина пуста", 17, 24, 500, Secondary)
            else Column {
                Label("Корзина", 17, 24, 600)
                Label(countLabel(count), 14, 20, 400, Secondary)
            }
        }
        if (single != null) Stepper(count, false) { adjust(single, it) }
        Label("$total ₽", 20, 27, 600, if (count > 0) Pine else Secondary)
    }
}

@Composable
private fun DetailFooter(count: Int, price: Int, adjust: (Int) -> Unit) {
    Rule()
    Box(Modifier.fillMaxWidth().height(100.dp).padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        if (count == 0) {
            Row(
                Modifier.fillMaxWidth().height(60.dp).clip(Pill).background(Pine)
                    .testTag("action").clickable(role = Role.Button) { adjust(1) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Mark("bag", Color.White, 23)
                Spacer(Modifier.width(11.dp))
                Label("Добавить за $price ₽", 18, 24, 600, Color.White)
            }
        } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Sage, CircleShape), contentAlignment = Alignment.Center) {
                        Mark("check", Pine, 23)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Label("В корзине", 16, 22, 500, Pine)
                        Label("${price * count} ₽", 21, 28, 700)
                    }
                }
                Stepper(count, true, adjust)
            }
        }
    }
}

@Composable
private fun Stepper(count: Int, detail: Boolean, adjust: (Int) -> Unit) {
    val tint = if (detail) Color.White else Pine
    Row(
        Modifier.clip(Pill).background(if (detail) Pine else Sage),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (delta in listOf(-1, 1)) {
            if (delta == 1) {
                Box(Modifier.widthIn(min = if (detail) 40.dp else 26.dp), contentAlignment = Alignment.Center) {
                    Label(count.toString(), 18, 24, 600, tint)
                }
            }
            val label = when {
                delta > 0 -> "Увеличить количество"
                count == 1 -> "Удалить из корзины"
                else -> "Уменьшить количество"
            }
            Box(
                Modifier.size(if (detail) 56.dp else 48.dp)
                    .then(if (detail && delta == 1) Modifier.testTag("action") else Modifier)
                    .clickable(role = Role.Button) { adjust(delta) }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center
            ) { Mark(if (delta == 1) "plus" else "minus", tint, 22) }
        }
    }
}

@Composable
private fun Rule() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Line))
}

@Composable
private fun Label(text: String, size: Int, line: Int, weight: Int, color: Color = Ink) {
    BasicText(
        text,
        style = TextStyle(
            fontFamily = FontFamily.SansSerif, fontWeight = FontWeight(weight),
            fontSize = size.sp, lineHeight = line.sp, color = color,
            letterSpacing = (if (size >= 30) -0.8 else -0.15).sp
        )
    )
}

@Composable
private fun Mark(name: String, tint: Color, dimension: Int) {
    Canvas(Modifier.size(dimension.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun segment(x: Int, y: Int, a: Int, b: Int, width: Float = 2f) {
            drawLine(tint, Offset(x * u, y * u), Offset(a * u, b * u), u * width, StrokeCap.Round)
        }
        when (name) {
            "bean" -> rotate(33f) {
                drawOval(tint, Offset(3.5f * u, 0f), androidx.compose.ui.geometry.Size(17 * u, 24 * u))
                val seam = Path().apply {
                    moveTo(13 * u, -1 * u)
                    cubicTo(4 * u, 9 * u, 21 * u, 15 * u, 11 * u, 25 * u)
                }
                drawPath(seam, Paper, style = Stroke(1.7f * u))
            }
            "pin" -> {
                drawPath(Path().apply {
                    moveTo(12 * u, 22 * u)
                    cubicTo(9 * u, 19 * u, 4 * u, 14 * u, 4 * u, 10 * u)
                    cubicTo(4 * u, -0.5f * u, 20 * u, -0.5f * u, 20 * u, 10 * u)
                    cubicTo(20 * u, 14 * u, 15 * u, 19 * u, 12 * u, 22 * u)
                    close()
                }, tint, style = stroke)
                drawCircle(tint, 2.5f * u, Offset(12 * u, 10 * u), style = stroke)
            }
            "cup" -> {
                segment(7, 3, 7, 6, 1.7f)
                segment(12, 2, 12, 6, 1.7f)
                drawPath(Path().apply {
                    moveTo(3 * u, 9 * u)
                    lineTo(17 * u, 9 * u)
                    lineTo(17 * u, 14 * u)
                    cubicTo(17 * u, 23 * u, 3 * u, 23 * u, 3 * u, 14 * u)
                    close()
                    moveTo(17 * u, 10 * u)
                    cubicTo(24 * u, 9 * u, 23 * u, 17 * u, 17 * u, 16 * u)
                }, tint, style = stroke)
            }
            "snow" -> repeat(6) { index ->
                rotate(index * 60f) {
                    segment(12, 2, 12, 12, 1.7f)
                    segment(9, 4, 12, 7, 1.7f)
                    segment(15, 4, 12, 7, 1.7f)
                }
            }
            "bag" -> drawPath(Path().apply {
                moveTo(5 * u, 7 * u)
                lineTo(19 * u, 7 * u)
                lineTo(20 * u, 19 * u)
                cubicTo(20 * u, 21 * u, 19 * u, 21 * u, 18 * u, 21 * u)
                lineTo(6 * u, 21 * u)
                cubicTo(5 * u, 21 * u, 4 * u, 21 * u, 4 * u, 19 * u)
                close()
                moveTo(8 * u, 10 * u)
                lineTo(8 * u, 6 * u)
                cubicTo(8 * u, 0.5f * u, 16 * u, 0.5f * u, 16 * u, 6 * u)
                lineTo(16 * u, 10 * u)
            }, tint, style = stroke)
            "plus", "minus" -> {
                segment(5, 12, 19, 12, 2.2f)
                if (name == "plus") segment(12, 5, 12, 19, 2.2f)
            }
            "back" -> {
                segment(4, 12, 20, 12)
                segment(4, 12, 11, 5)
                segment(4, 12, 11, 19)
            }
            "check" -> {
                segment(4, 12, 10, 18, 2.5f)
                segment(10, 18, 20, 6, 2.5f)
            }
        }
    }
}
