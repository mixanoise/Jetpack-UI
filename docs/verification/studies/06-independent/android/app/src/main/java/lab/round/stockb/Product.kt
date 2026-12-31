package lab.round.stockb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color.White
private val Ground = Color(0xFFF2F4F5)
private val Ink = Color(0xFF191E22)
private val Secondary = Color(0xFF58636B)
private val Rule = Color(0xFFDAE0E3)
private val Outline = Color(0xFF939DA4)
private val Signal = Color(0xFFFF741D)
private val Rust = Color(0xFFA43E00)
private val Attention = Color(0xFFFFF1E5)
private val Green = Color(0xFF126B4F)
private val Mint = Color(0xFFE4F4ED)
private val Corners = RoundedCornerShape(6.dp)
private val Bold = FontWeight.Bold
private val Medium = FontWeight.Medium
private val Gutter = 20.dp

private data class Item(val name: String, val sku: String, val plan: Int)

private val manifest = listOf(
    Item("Лента упаковочная 48 мм", "UP-048", 24),
    Item("Короб 400 × 300", "KR-400", 12),
    Item("Стрейч-плёнка 500 мм", "ST-500", 8),
    Item("Маркер чёрный", "MK-101", 10),
    Item("Нож складской", "NJ-018", 4),
    Item("Пакеты 30 × 40", "PK-304", 6)
)
private val tape = manifest.first()
private val totalPlan = manifest.sumOf { it.plan }

@Composable
@Suppress("UNUSED_PARAMETER") // The warehouse terminal uses a fixed light theme.
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var received by rememberSaveable { mutableIntStateOf(if (initialActive) tape.plan else 18) }
    var last by rememberSaveable { mutableIntStateOf(if (initialActive) 6 else 0) }
    var quantity by rememberSaveable { mutableIntStateOf(6) }
    var receipt by rememberSaveable { mutableStateOf(initialActive) }
    var query by rememberSaveable { mutableStateOf("") }
    val scroll = rememberScrollState()
    val focus = LocalFocusManager.current
    val remaining = tape.plan - received
    val back = { detail = false }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail, onBack = back)
    }
    Box(modifier.fillMaxSize().background(Ground).imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize().background(Paper)) {
            if (detail) {
                TopBar(back)
                CheckItem(
                    received, quantity, last, receipt,
                    change = { quantity = it.coerceIn(1, remaining) },
                    accept = {
                        if (!receipt && quantity in 1..(tape.plan - received)) {
                            last = quantity
                            received += quantity
                            receipt = true
                        }
                    },
                    undo = {
                        if (last > 0) {
                            received -= last
                            quantity = last
                            last = 0
                            receipt = false
                        }
                    },
                    continueReceiving = {
                        quantity = remaining
                        receipt = false
                    },
                    back = back
                )
            } else {
                TopBar()
                Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                    Summary(remaining)
                    Search(query) { query = it }
                    val matches = manifest.filter {
                        it.name.contains(query.trim(), ignoreCase = true) ||
                            it.sku.contains(query.trim(), ignoreCase = true)
                    }
                    Row(
                        Modifier.fillMaxWidth().background(Ground)
                            .padding(horizontal = Gutter, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Label("ТОВАР / АРТИКУЛ")
                        Label("ПРИНЯТО / ПЛАН")
                    }
                    Divider()
                    matches.forEach { item ->
                        key(item.sku) {
                            Position(item, if (item == tape) received else item.plan) {
                                focus.clearFocus()
                                detail = true
                            }
                        }
                    }
                    if (matches.isEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Txt("В поставке ничего не найдено", 17, Medium)
                            Txt("Очистить поиск", 16, Bold, Rust,
                                Modifier.clickable(role = Role.Button) { query = "" }.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(back: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(end = Gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back == null) {
            Spacer(Modifier.width(Gutter))
            Box(Modifier.size(32.dp).background(Signal, RoundedCornerShape(5.dp)), Alignment.Center) {
                Symbol(Mark.Warehouse, Ink, 23)
            }
            Spacer(Modifier.width(10.dp))
            Txt("Склад", 21, Bold)
            Spacer(Modifier.width(14.dp))
            Spacer(Modifier.width(1.dp).height(20.dp).background(Rule))
            Spacer(Modifier.width(14.dp))
            Txt("Приёмка", 16, Medium, Secondary, Modifier.weight(1f))
            Symbol(Mark.Pin, Secondary, 18)
            Spacer(Modifier.width(5.dp))
            Txt("B-04", 16, Bold, mono = true)
        } else {
            Box(
                Modifier.testTag("back").size(56.dp).semantics { contentDescription = "Назад к поставке" }
                    .clickable(role = Role.Button, onClick = back),
                Alignment.Center
            ) { Symbol(Mark.Back, Ink, 25) }
            Txt("Сверка позиции", 20, Bold, modifier = Modifier.weight(1f))
            Txt("ПР-1048", 15, Medium, Secondary, mono = true)
        }
    }
    Divider()
}

@Composable
private fun Summary(remaining: Int) {
    val complete = remaining == 0
    Column(Modifier.padding(start = Gutter, end = Gutter, top = 19.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt("Поставка ПР-1048", 24, Bold, modifier = Modifier.weight(1f).semantics { heading() })
            val tint = if (complete) Green else Rust
            Row(
                Modifier.background(if (complete) Mint else Attention, RoundedCornerShape(4.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (complete) Symbol(Mark.Check, tint, 16)
                else Canvas(Modifier.size(8.dp)) { drawCircle(Signal) }
                Spacer(Modifier.width(6.dp))
                Txt(if (complete) "Завершена" else "В работе", 13, Bold, tint)
            }
        }
        Spacer(Modifier.height(4.dp))
        Txt("Север Инструмент", 16, color = Secondary)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Metric("Принято, шт.", totalPlan - remaining, totalPlan, Modifier.weight(1f))
            Metric("Закрыто позиций", manifest.size - if (complete) 0 else 1,
                manifest.size, Modifier.weight(1f), segmented = true)
        }
    }
}

@Composable
private fun Metric(title: String, current: Int, plan: Int, modifier: Modifier, segmented: Boolean = false) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Txt(title, 14, Medium, Secondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt("$current", 30, Bold, modifier = Modifier.alignByBaseline())
            Txt(" / $plan", 21, Medium, Secondary, Modifier.alignByBaseline())
        }
        Spacer(Modifier.height(7.dp))
        if (segmented) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(plan) {
                    val fill = if (it >= current) Rule else if (current == plan) Green else Signal
                    Spacer(Modifier.weight(1f).height(6.dp).background(fill))
                }
            }
        } else Progress(current, plan)
    }
}

@Composable
private fun Progress(current: Int, plan: Int) {
    val ratio = current.toFloat() / plan
    Box(Modifier.fillMaxWidth().height(6.dp).background(Rule).progressSemantics(ratio)) {
        Spacer(Modifier.fillMaxHeight().fillMaxWidth(ratio).background(if (current == plan) Green else Signal))
    }
}

@Composable
private fun Search(value: String, change: (String) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val manager = LocalFocusManager.current
    val label = "Поиск по названию или артикулу"
    BasicTextField(
        value = value,
        onValueChange = change,
        modifier = Modifier.padding(horizontal = Gutter, vertical = 20.dp)
            .fillMaxWidth().heightIn(min = 50.dp).onFocusChanged { focused = it.isFocused }
            .border(if (focused) 2.dp else 1.dp, if (focused) Rust else Outline, Corners)
            .semantics { contentDescription = label },
        textStyle = TextStyle(color = Ink, fontSize = 16.sp),
        singleLine = true,
        cursorBrush = SolidColor(Rust),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { manager.clearFocus() }),
        decorationBox = { field ->
            Row(Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Symbol(Mark.Search, Secondary, 21)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Txt(label, 15, color = Secondary)
                    field()
                }
                if (value.isNotEmpty()) {
                    Box(Modifier.size(48.dp).semantics { contentDescription = "Очистить поиск" }
                        .clickable(role = Role.Button) { change("") }, Alignment.Center) {
                        Symbol(Mark.Close, Ink, 20)
                    }
                } else Spacer(Modifier.width(12.dp))
            }
        }
    )
}

@Composable
private fun Position(item: Item, current: Int, open: () -> Unit) {
    val pending = current < item.plan
    val interaction = if (item == tape) Modifier.testTag("open")
        .clickable(role = Role.Button, onClickLabel = "Сверить позицию", onClick = open)
    else Modifier
    Box(Modifier.fillMaxWidth().background(if (pending) Attention else Paper).then(interaction)
        .semantics(mergeDescendants = true) {
            stateDescription = if (pending) "Осталось ${item.plan - current} шт." else "Принято полностью"
        }) {
        if (pending) Spacer(Modifier.matchParentSize().wrapContentWidth(Alignment.Start)
            .width(4.dp).background(Signal))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 80.dp).padding(horizontal = Gutter, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pending) Symbol(Mark.Partial, Rust, 22)
            else Symbol(Mark.Done, Green, 22)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Txt(item.name, 16, if (pending) Bold else Medium)
                Spacer(Modifier.height(3.dp))
                Txt(item.sku, 14, Medium, if (pending) Rust else Secondary, mono = true)
            }
            Row {
                Txt("$current", 18, Bold, if (pending) Rust else Ink, Modifier.alignByBaseline())
                Txt(" / " + item.plan.toString().padStart(2, '\u2007'), 16, Medium, Secondary,
                    Modifier.alignByBaseline())
            }
            Box(Modifier.width(24.dp), contentAlignment = Alignment.CenterEnd) {
                if (item == tape) Symbol(Mark.Next, if (pending) Rust else Ink, 18)
            }
        }
    }
    Divider()
}

@Composable
private fun CheckItem(
    received: Int,
    quantity: Int,
    last: Int,
    receipt: Boolean,
    change: (Int) -> Unit,
    accept: () -> Unit,
    undo: () -> Unit,
    continueReceiving: () -> Unit,
    back: () -> Unit
) {
    val left = tape.plan - received
    Column(Modifier.fillMaxSize().background(Ground)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            ItemIdentity(received, left)
            Divider()
            ReceivingPanel(left, quantity, last, receipt, change, undo)
        }
        Divider()
        Column(Modifier.fillMaxWidth().background(Paper).padding(Gutter)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt(if (receipt) "Всего по поставке" else "После приёмки", 16, Medium,
                    Secondary, Modifier.weight(1f))
                val summary = if (receipt) "${totalPlan - left} из $totalPlan шт."
                    else "${received + quantity} из ${tape.plan} шт."
                Txt(summary, 19, Bold, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            Spacer(Modifier.height(16.dp))
            if (receipt) {
                Action(if (left == 0) "К поставке" else "Принять остаток",
                    Modifier, if (left == 0) back else continueReceiving)
            } else {
                Action("Принять $quantity шт.", Modifier.testTag("action"), accept)
            }
        }
    }
}

@Composable
private fun ItemIdentity(received: Int, left: Int) {
    Column(Modifier.fillMaxWidth().background(Paper).padding(horizontal = Gutter, vertical = 24.dp)) {
        Txt(tape.sku, 16, Bold, Rust, mono = true)
        Spacer(Modifier.height(6.dp))
        Txt(tape.name, 26, Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(20.dp))
        Divider()
        Fact(Mark.Pin, "Ячейка", "B-04-12")
        Divider()
        Fact(Mark.Code, "Штрихкод", "4601234567893")
        Divider()
        Spacer(Modifier.height(21.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt("Принято", 16, Medium, Secondary, Modifier.weight(1f))
            Txt("$received из ${tape.plan} шт.", 21, Bold, if (left == 0) Green else Ink)
        }
        Spacer(Modifier.height(12.dp))
        Progress(received, tape.plan)
    }
}

@Composable
private fun ReceivingPanel(
    left: Int,
    quantity: Int,
    last: Int,
    receipt: Boolean,
    change: (Int) -> Unit,
    undo: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 24.dp)) {
        if (!receipt) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("К приёмке", 20, Bold, modifier = Modifier.weight(1f))
                Txt("Осталось $left шт.", 15, Medium, Rust)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().background(Paper, Corners).border(1.dp, Outline, Corners),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Step(false, quantity > 1) { change(quantity - 1) }
                Row(
                    Modifier.weight(1f).padding(vertical = 12.dp)
                        .semantics(mergeDescendants = true) { stateDescription = "К приёмке $quantity шт." },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Txt("$quantity", 36, Bold)
                    Txt(" шт.", 18, Medium, Secondary)
                }
                Step(true, quantity < left) { change(quantity + 1) }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().background(Mint, Corners).padding(18.dp)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(Mark.Done, Green, 32)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Txt("Принято", 21, Bold, Green)
                    Txt(if (left == 0) "Поставка завершена" else "Осталось $left шт.", 15, Medium, Green)
                }
                Txt("+$last шт.", 18, Bold, Green)
            }
        }
        if (last > 0) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp)
                    .clickable(role = Role.Button, onClick = undo),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(Mark.Undo, Ink, 20)
                Spacer(Modifier.width(9.dp))
                Txt("Отменить приёмку $last шт.", 16, Medium)
            }
        }
    }
}

@Composable
private fun Action(title: String, modifier: Modifier, click: () -> Unit) {
    Box(
        modifier.fillMaxWidth().heightIn(min = 60.dp).background(Signal, Corners)
            .clickable(role = Role.Button, onClick = click).padding(12.dp),
        Alignment.Center
    ) { Txt(title, 18, Bold) }
}

@Composable
private fun Step(add: Boolean, enabled: Boolean, click: () -> Unit) {
    Box(
        Modifier.padding(6.dp).size(60.dp).background(if (enabled) Ground else Paper, Corners)
            .semantics { contentDescription = if (add) "Добавить единицу" else "Убавить единицу" }
            .clickable(enabled = enabled, role = Role.Button, onClick = click),
        Alignment.Center
    ) { Symbol(if (add) Mark.Plus else Mark.Minus, if (enabled) Ink else Outline, 26) }
}

@Composable
private fun Fact(icon: Mark, label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), verticalAlignment = Alignment.CenterVertically) {
        Symbol(icon, Secondary, 22)
        Spacer(Modifier.width(10.dp))
        Txt(label, 16, color = Secondary, modifier = Modifier.weight(1f))
        Txt(value, 18, Bold, mono = true)
    }
}

@Composable
private fun Divider() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(Rule))

@Composable
private fun Label(text: String) {
    BasicText(text, style = TextStyle(color = Secondary, fontSize = 12.sp, lineHeight = 16.sp,
        letterSpacing = 0.6.sp, fontWeight = Bold))
}

@Composable
private fun Txt(
    text: String,
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Ink,
    modifier: Modifier = Modifier,
    mono: Boolean = false
) {
    BasicText(text, modifier, style = TextStyle(
        color = color, fontSize = size.sp, lineHeight = (size + 6).sp, fontWeight = weight,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
        fontFeatureSettings = "tnum"
    ))
}

private enum class Mark { Warehouse, Search, Close, Pin, Code, Next, Back, Done, Partial, Check, Plus, Minus, Undo }

@Composable
private fun Symbol(mark: Mark, color: Color, edge: Int) {
    Canvas(Modifier.size(edge.dp)) {
        val u = size.minDimension / 24f
        val stroke = Stroke(2f * u)
        fun point(x: Int, y: Int) = Offset(x * u, y * u)
        fun line(x: Int, y: Int, x2: Int, y2: Int, tint: Color = color) {
            drawLine(tint, point(x, y), point(x2, y2), 2.1f * u, StrokeCap.Round)
        }
        when (mark) {
            Mark.Warehouse -> {
                line(2, 20, 2, 8); line(2, 8, 12, 3); line(12, 3, 22, 8); line(22, 8, 22, 20)
                for (y in 11..20 step 3) line(7, y, 17, y)
            }
            Mark.Search -> {
                drawCircle(color, 7.5f * u, point(10, 10), style = stroke)
                line(16, 16, 21, 21)
            }
            Mark.Close -> { line(5, 5, 19, 19); line(19, 5, 5, 19) }
            Mark.Pin -> {
                drawArc(color, 145f, 250f, false, topLeft = point(4, 2),
                    size = androidx.compose.ui.geometry.Size(16 * u, 16 * u), style = stroke)
                line(5, 14, 12, 22); line(19, 14, 12, 22)
                drawCircle(color, 2.6f * u, point(12, 10))
            }
            Mark.Code -> {
                for (x in listOf(2, 6, 9, 14, 18, 22)) line(x, 5, x, 19)
            }
            Mark.Next -> { line(9, 5, 16, 12); line(16, 12, 9, 19) }
            Mark.Back -> { line(4, 12, 21, 12); line(4, 12, 12, 4); line(4, 12, 12, 20) }
            Mark.Check, Mark.Done -> {
                if (mark == Mark.Done) drawCircle(color, 10.6f * u)
                val tint = if (mark == Mark.Done) Paper else color
                line(7, 12, 10, 15, tint); line(10, 15, 17, 8, tint)
            }
            Mark.Partial -> {
                drawCircle(color, 9.5f * u, style = stroke)
                drawArc(color, -90f, 180f, true, topLeft = point(5, 5),
                    size = androidx.compose.ui.geometry.Size(14 * u, 14 * u))
            }
            Mark.Plus, Mark.Minus -> {
                line(4, 12, 20, 12)
                if (mark == Mark.Plus) line(12, 4, 12, 20)
            }
            Mark.Undo -> {
                line(3, 8, 15, 8); line(3, 8, 8, 3); line(3, 8, 8, 13)
                drawArc(color, -90f, 180f, false, topLeft = point(9, 8),
                    size = androidx.compose.ui.geometry.Size(12 * u, 12 * u), style = stroke)
                line(15, 20, 9, 20)
            }
        }
    }
}
