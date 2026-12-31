package lab.round.cafea

import lab.round.MenuPhoto

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFFFFCF7)
private val Ink = Color(0xFF262620)
private val Pine = Color(0xFF185441)
private val Mint = Color(0xFFE5F0E9)
private val Oat = Color(0xFFF1EDE5)
private val Muted = Color(0xFF6E695F)
private val Line = Color(0xFFE2DCD2)
private val Heavy = FontWeight.Bold
private val Strong = FontWeight.SemiBold
private val Medium = FontWeight.Medium
private val Panel = RoundedCornerShape(20.dp)
private val Pill = RoundedCornerShape(50)

private data class Portion(val ml: Int, val rub: Int)
private data class Drink(
    val name: String,
    val description: String,
    val sizes: List<Portion>,
    val milk: Boolean = true,
    val cold: Boolean = false
)

private val menu = listOf(
    Drink("Капучино", "Эспрессо с молоком и пышной пенкой",
        listOf(Portion(200, 210), Portion(300, 260), Portion(400, 310))),
    Drink("Латте", "Много тёплого молока и порция эспрессо",
        listOf(Portion(300, 280))),
    Drink("Американо", "Двойной эспрессо и горячая вода",
        listOf(Portion(300, 170)), milk = false),
    Drink("Айс-латте", "Эспрессо с холодным молоком и льдом",
        listOf(Portion(400, 320)), cold = true)
)

private data class Recipe(val drink: Int, val size: Portion, val oat: Boolean) {
    val price get() = size.rub + if (oat) 50 else 0
}

private val recipes = buildList {
    menu.forEachIndexed { index, drink ->
        drink.sizes.forEach { size ->
            add(Recipe(index, size, false))
            if (drink.milk) add(Recipe(index, size, true))
        }
    }
}

private fun standard(index: Int) = Recipe(index, menu[index].sizes[if (index == 0) 1 else 0], false)
private fun money(rub: Long) = "$rub ₽"
private fun quantityText(n: Int): String {
    val noun = when {
        n % 100 in 11..14 -> "напитков"
        n % 10 == 1 -> "напиток"
        n % 10 in 2..4 -> "напитка"
        else -> "напитков"
    }
    return "$n $noun"
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var category by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(recipes.indexOf(standard(0))) }
    var counts by rememberSaveable {
        mutableStateOf(IntArray(recipes.size).apply {
            if (initialActive) this[recipes.indexOf(standard(0))] = 1
        })
    }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val listPosition = rememberScrollState()
    val change: (Recipe, Int) -> Unit = { recipe, delta ->
        val index = recipes.indexOf(recipe)
        counts = counts.copyOf().apply { this[index] = (this[index] + delta).coerceAtLeast(0) }
        if (counts.sum() == 0) expanded = false
    }
    BackHandler(enabled = detail || expanded) {
        if (expanded) expanded = false else detail = false
    }
    Box(modifier.fillMaxSize().background(Paper)) {
        if (detail) {
            DrinkScreen(
                recipe = recipes[selected],
                count = counts[selected],
                choose = { selected = recipes.indexOf(it) },
                change = change,
                back = { detail = false }
            )
        } else {
            val menuSemantics = if (expanded) Modifier.clearAndSetSemantics {} else Modifier
            Column(Modifier.fillMaxSize().then(menuSemantics)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(listPosition)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    CafeHeader()
                    Spacer(Modifier.height(27.dp))
                    Label("Меню", 35, Heavy, tracking = -1.1f)
                    Spacer(Modifier.height(16.dp))
                    Categories(category) { category = it }
                    Spacer(Modifier.height(22.dp))
                    val items = menu.indices.filter {
                        category == 0 || menu[it].cold == (category == 2)
                    }
                    items.chunked(2).forEachIndexed { row, indices ->
                        if (row > 0) Spacer(Modifier.height(25.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            indices.forEach { index ->
                                val variants = recipes.indices.filter { recipes[it].drink == index }
                                val total = variants.sumOf { counts[it] }
                                DrinkCard(index, total, Modifier.weight(1f)) {
                                    selected = when {
                                        selected in variants && counts[selected] > 0 -> selected
                                        else -> variants.firstOrNull { counts[it] > 0 }
                                            ?: recipes.indexOf(standard(index))
                                    }
                                    detail = true
                                }
                            }
                            if (indices.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                CartBar(counts, expanded) { expanded = !expanded }
            }
            if (expanded) {
                Box(Modifier.fillMaxSize().background(Ink.copy(alpha = .28f))
                    .tap("Свернуть корзину") { expanded = false })
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Paper, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                ) {
                    Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 14.dp, top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Label("Корзина", 26, Heavy, modifier = Modifier.weight(1f), tracking = -.6f)
                        Box(Modifier.size(48.dp).clip(CircleShape).iconButton("Закрыть корзину") {
                            expanded = false
                        }, contentAlignment = Alignment.Center) {
                            Symbol(Mark.Close, 23.dp, Ink)
                        }
                    }
                    Column(Modifier.fillMaxWidth().heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                        recipes.forEachIndexed { index, recipe ->
                            if (counts[index] > 0) {
                                CartLine(recipe, counts[index]) { change(recipe, it) }
                            }
                        }
                    }
                    CartBar(counts, true) { expanded = false }
                }
            }
        }
    }
}

@Composable
private fun CafeHeader() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Symbol(Mark.Bean, 37.dp, Pine)
        Spacer(Modifier.width(6.dp))
        Label("Зерно", 31, Heavy, Pine, tracking = -1.1f)
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Symbol(Mark.Pin, 17.dp, Pine)
                Spacer(Modifier.width(4.dp))
                Label("Большая, 12", 16, Strong)
            }
            Spacer(Modifier.height(2.dp))
            Label("Самовывоз через 10 мин", 13, FontWeight.Normal, Muted)
        }
    }
}

@Composable
private fun Categories(current: Int, choose: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Все", "Горячие", "Холодные").forEachIndexed { index, text ->
            val active = current == index
            val fg = if (active) Color.White else Ink
            Row(
                Modifier.weight(when (index) { 0 -> .65f; 1 -> 1.11f; else -> 1.24f })
                    .heightIn(min = 48.dp).clip(Pill).background(if (active) Pine else Oat)
                    .choice(active, Role.Tab) { choose(index) },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) {
                if (index > 0) {
                    Symbol(if (index == 1) Mark.Hot else Mark.Cold, 20.dp, fg)
                    Spacer(Modifier.width(7.dp))
                }
                Label(text, 15, Medium, fg)
            }
        }
    }
}

@Composable
private fun DrinkCard(index: Int, count: Int, modifier: Modifier, open: () -> Unit) {
    val item = menu[index]
    val tag = if (index == 0) Modifier.testTag("open") else Modifier
    Column(modifier.then(tag).tap("Выбрать напиток", open)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(Panel).background(Oat)) {
            MenuPhoto(index, Modifier.fillMaxSize())
            if (count > 0) {
                Row(Modifier.align(Alignment.TopEnd).padding(10.dp)
                    .background(Pine, Pill).padding(horizontal = 10.dp, vertical = 6.dp)
                    .semantics { contentDescription = "В корзине, ${quantityText(count)}" },
                    verticalAlignment = Alignment.CenterVertically) {
                    Symbol(Mark.Check, 17.dp, Color.White)
                    Spacer(Modifier.width(4.dp))
                    Label("$count", 14, Heavy, Color.White)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 2.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label(item.name, 19, Strong, tracking = -.35f)
                Spacer(Modifier.height(3.dp))
                val price = money(item.sizes.first().rub.toLong())
                Label(if (item.sizes.size > 1) "от $price" else price, 16, Medium, Muted)
            }
            Box(Modifier.size(42.dp).background(if (count > 0) Pine else Mint, CircleShape),
                contentAlignment = Alignment.Center) {
                Symbol(Mark.Plus, 23.dp, if (count > 0) Color.White else Pine)
            }
        }
    }
}

@Composable
private fun DrinkScreen(
    recipe: Recipe, count: Int, choose: (Recipe) -> Unit,
    change: (Recipe, Int) -> Unit, back: () -> Unit
) {
    val item = menu[recipe.drink]
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                MenuPhoto(recipe.drink, Modifier.fillMaxWidth().height(324.dp)
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)))
                Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 10.dp)) {
                    Label(item.name, 34, Heavy, tracking = -1f)
                    Spacer(Modifier.height(4.dp))
                    Label(item.description, 16, FontWeight.Normal, Muted)
                    Spacer(Modifier.height(25.dp))
                    Label("Объём", 20, Strong, tracking = -.35f)
                    Spacer(Modifier.height(12.dp))
                    if (item.sizes.size == 1) {
                        Row(Modifier.fillMaxWidth().background(Oat, Panel).padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Symbol(Mark.Cup, 28.dp, Pine)
                            Spacer(Modifier.width(12.dp))
                            Label("${recipe.size.ml} мл", 17, Strong, modifier = Modifier.weight(1f))
                            Label(money(recipe.size.rub.toLong()), 16, Medium, Muted)
                        }
                    } else Row(Modifier.fillMaxWidth().selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item.sizes.forEach { size ->
                            val chosen = recipe.size == size
                            val outline = RoundedCornerShape(17.dp)
                            val fg = if (chosen) Pine else Ink
                            Column(
                                Modifier.weight(1f).clip(outline)
                                    .background(if (chosen) Mint else Paper)
                                    .border(if (chosen) 2.dp else 1.dp, if (chosen) Pine else Line, outline)
                                    .choice(chosen) { choose(recipe.copy(size = size)) }
                                    .padding(vertical = 13.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(Modifier.height(37.dp), contentAlignment = Alignment.BottomCenter) {
                                    Symbol(Mark.Cup, (16 + size.ml / 20).dp, fg)
                                }
                                Spacer(Modifier.height(7.dp))
                                Label("${size.ml} мл", 17, Strong, fg)
                                Spacer(Modifier.height(2.dp))
                                Label(money(size.rub.toLong()), 15, Medium, if (chosen) Pine else Muted)
                            }
                        }
                    }
                    if (item.milk) {
                        Spacer(Modifier.height(24.dp))
                        Label("Молоко", 20, Strong, tracking = -.35f)
                        Spacer(Modifier.height(7.dp))
                        Column(Modifier.fillMaxWidth().selectableGroup()) {
                            listOf(false, true).forEach { oat ->
                                if (oat) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Line))
                                val chosen = recipe.oat == oat
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 53.dp)
                                        .choice(chosen) { choose(recipe.copy(oat = oat)) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(22.dp).border(2.dp,
                                        if (chosen) Pine else Color(0xFFB6B2A9), CircleShape),
                                        contentAlignment = Alignment.Center) {
                                        if (chosen) Box(Modifier.size(12.dp).background(Pine, CircleShape))
                                    }
                                    Spacer(Modifier.width(13.dp))
                                    Label(if (oat) "Овсяное" else "Обычное", 17, Medium,
                                        modifier = Modifier.weight(1f))
                                    if (oat) Label("+50 ₽", 16, Medium, Muted)
                                }
                            }
                        }
                    }
                }
            }
            Box(Modifier.padding(20.dp).size(48.dp).clip(CircleShape).background(Paper)
                .testTag("back").iconButton("Назад к меню", back), contentAlignment = Alignment.Center) {
                Symbol(Mark.Back, 24.dp, Ink)
            }
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(Line))
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp)) {
            val action = Modifier.testTag("action")
            if (count == 0) {
                Box(Modifier.fillMaxWidth().height(62.dp).clip(Panel).background(Pine)
                    .then(action).tap { change(recipe, 1) }, contentAlignment = Alignment.Center) {
                    Label("Добавить за ${money(recipe.price.toLong())}", 18, Strong, Color.White)
                }
            } else {
                Row(Modifier.fillMaxWidth().height(62.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
                        Symbol(Mark.Check, 23.dp, Pine)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Label("В корзине", 17, Strong, Pine)
                        Label(money(recipe.price.toLong() * count), 16, Medium, Muted)
                    }
                    Stepper(count, true, action) { change(recipe, it) }
                }
            }
        }
    }
}

@Composable
private fun CartBar(counts: IntArray, expanded: Boolean, toggle: () -> Unit) {
    val count = counts.sum()
    val sum = recipes.indices.sumOf { counts[it].toLong() * recipes[it].price }
    Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp)) {
        if (count == 0) {
            Row(Modifier.fillMaxWidth().height(62.dp).background(Oat, Panel),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Symbol(Mark.Bag, 23.dp, Muted)
                Spacer(Modifier.width(10.dp))
                Label("Корзина пуста", 16, Medium, Muted)
            }
        } else {
            Row(Modifier.fillMaxWidth().height(62.dp).clip(Panel).background(Pine)
                .tap(if (expanded) "Свернуть корзину" else "Показать корзину", toggle)
                .padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Symbol(Mark.Bag, 24.dp, Color.White)
                Spacer(Modifier.width(10.dp))
                Label(quantityText(count), 17, Strong, Color.White, Modifier.weight(1f))
                Label(money(sum), 18, Strong, Color.White)
                Spacer(Modifier.width(12.dp))
                Symbol(if (expanded) Mark.Down else Mark.Up, 19.dp, Color.White)
            }
        }
    }
}

@Composable
private fun CartLine(recipe: Recipe, count: Int, change: (Int) -> Unit) {
    val item = menu[recipe.drink]
    val milk = when {
        !item.milk -> ""
        recipe.oat -> " · овсяное"
        else -> " · обычное"
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Label(item.name, 18, Strong)
            Label("${recipe.size.ml} мл$milk", 14, Medium, Muted)
            Label(money(count.toLong() * recipe.price), 16, Strong, Pine)
        }
        Stepper(count, false, change = change)
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Line))
}

@Composable
private fun Stepper(count: Int, primary: Boolean, plusModifier: Modifier = Modifier, change: (Int) -> Unit) {
    val fg = if (primary) Color.White else Pine
    val button = if (primary) 54.dp else 48.dp
    Row(Modifier.clip(Panel).background(if (primary) Pine else Mint),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(button).iconButton(if (count == 1) "Удалить из корзины" else "Уменьшить количество") {
            change(-1)
        }, contentAlignment = Alignment.Center) { Symbol(Mark.Minus, 22.dp, fg) }
        Box(Modifier.widthIn(min = 36.dp), contentAlignment = Alignment.Center) {
            Label("$count", 18, Strong, fg)
        }
        Box(Modifier.size(button).then(plusModifier)
            .iconButton("Увеличить количество") { change(1) }, contentAlignment = Alignment.Center) {
            Symbol(Mark.Plus, 22.dp, fg)
        }
    }
}

@Composable
private fun Label(
    text: String, size: Int, weight: FontWeight, color: Color = Ink,
    modifier: Modifier = Modifier, tracking: Float = 0f
) {
    BasicText(text, modifier, style = TextStyle(
        color = color, fontFamily = FontFamily.SansSerif, fontWeight = weight,
        fontSize = size.sp, lineHeight = (size + 6).sp, letterSpacing = tracking.sp
    ))
}

private fun Modifier.iconButton(name: String, click: () -> Unit) =
    semantics { contentDescription = name }.tap(click = click)

private fun Modifier.tap(label: String? = null, click: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    this.alpha(if (pressed) .68f else 1f).clickable(
        interactionSource = source, indication = null, role = Role.Button,
        onClickLabel = label, onClick = click
    )
}

private fun Modifier.choice(chosen: Boolean, role: Role = Role.RadioButton, click: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    this.alpha(if (pressed) .66f else 1f).selectable(
        selected = chosen, interactionSource = source, indication = null, role = role, onClick = click
    )
}

private enum class Mark { Bean, Pin, Hot, Cold, Plus, Minus, Bag, Back, Cup, Check, Up, Down, Close }

@Composable
private fun Symbol(mark: Mark, extent: Dp, tint: Color) {
    Canvas(Modifier.size(extent)) {
        val unit = size.minDimension / 24f
        val pen = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(unit, unit, Offset.Zero) {
            fun line(x: Float, y: Float, x2: Float, y2: Float, width: Float = 1.9f) {
                drawLine(tint, Offset(x, y), Offset(x2, y2), width, StrokeCap.Round)
            }
            fun outline(draw: Path.() -> Unit) = drawPath(Path().apply(draw), tint, style = pen)
            when (mark) {
                Mark.Bean -> rotate(36f, Offset(12f, 12f)) {
                    drawPath(Path().apply {
                        moveTo(13.1f, .8f)
                        cubicTo(1f, -1f, .3f, 20.2f, 9.8f, 23f)
                        cubicTo(4.5f, 14.5f, 17.6f, 8.7f, 13.1f, .8f)
                        close()
                        moveTo(14.4f, 1.2f)
                        cubicTo(24.5f, 4.2f, 22.2f, 24.8f, 11.2f, 23.3f)
                        cubicTo(6.7f, 14.8f, 20f, 10.3f, 14.4f, 1.2f)
                        close()
                    }, tint)
                }
                Mark.Pin -> {
                    outline {
                        moveTo(12f, 22f)
                        cubicTo(9f, 19f, 4.5f, 14f, 4.5f, 9.5f)
                        cubicTo(4.5f, -.3f, 19.5f, -.3f, 19.5f, 9.5f)
                        cubicTo(19.5f, 14f, 15f, 19f, 12f, 22f)
                        close()
                    }
                    drawCircle(tint, 2.5f, Offset(12f, 9.4f), style = pen)
                }
                Mark.Hot -> {
                    outline {
                        moveTo(3f, 9f); lineTo(17f, 9f); lineTo(17f, 14f)
                        cubicTo(17f, 23f, 3f, 23f, 3f, 14f); close()
                        moveTo(17f, 10f); cubicTo(24f, 9f, 24f, 17f, 17f, 16f)
                        moveTo(8f, 6f); cubicTo(10f, 4f, 6f, 4f, 8f, 2f)
                        moveTo(13f, 6f); cubicTo(15f, 4f, 11f, 4f, 13f, 2f)
                    }
                }
                Mark.Cold -> repeat(6) { i ->
                    rotate(i * 60f, Offset(12f, 12f)) {
                        line(12f, 12f, 12f, 2f, 1.7f)
                        line(12f, 6f, 9.6f, 3.9f, 1.6f)
                        line(12f, 6f, 14.4f, 3.9f, 1.6f)
                    }
                }
                Mark.Plus, Mark.Minus -> {
                    line(5f, 12f, 19f, 12f, 2.1f)
                    if (mark == Mark.Plus) line(12f, 5f, 12f, 19f, 2.1f)
                }
                Mark.Bag -> outline {
                    moveTo(5f, 7f); lineTo(19f, 7f); lineTo(20.5f, 19f)
                    cubicTo(20.7f, 21f, 20f, 21.5f, 18f, 21.5f); lineTo(6f, 21.5f)
                    cubicTo(4f, 21.5f, 3.3f, 21f, 3.5f, 19f); close()
                    moveTo(8.5f, 10f); lineTo(8.5f, 6f)
                    cubicTo(8.5f, 1f, 15.5f, 1f, 15.5f, 6f); lineTo(15.5f, 10f)
                }
                Mark.Back -> {
                    line(4f, 12f, 20f, 12f, 2.1f)
                    line(4f, 12f, 11f, 5f, 2.1f)
                    line(4f, 12f, 11f, 19f, 2.1f)
                }
                Mark.Cup -> outline {
                    moveTo(5f, 6f); lineTo(6f, 2f); lineTo(18f, 2f); lineTo(19f, 6f)
                    moveTo(4f, 6f); lineTo(20f, 6f)
                    moveTo(6f, 6f); lineTo(8f, 22f); lineTo(16f, 22f); lineTo(18f, 6f)
                    moveTo(6.7f, 11f); lineTo(17.3f, 11f)
                    moveTo(7.4f, 17f); lineTo(16.6f, 17f)
                }
                Mark.Check -> {
                    line(4f, 12f, 9.5f, 17.4f, 2.5f)
                    line(9.5f, 17.4f, 20f, 6.7f, 2.5f)
                }
                Mark.Up, Mark.Down -> {
                    val y = if (mark == Mark.Up) 15f else 9f
                    line(5f, y, 12f, 24f - y, 2.2f)
                    line(12f, 24f - y, 19f, y, 2.2f)
                }
                Mark.Close -> {
                    line(5f, 5f, 19f, 19f)
                    line(5f, 19f, 19f, 5f)
                }
            }
        }
    }
}
