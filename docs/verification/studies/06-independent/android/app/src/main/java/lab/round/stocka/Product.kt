package lab.round.stocka

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF192127)
private val Sub = Color(0xFF59656F)
private val Muted = Color(0xFF75808A)
private val Paper = Color.White
private val Ground = Color(0xFFF2F4F6)
private val Rule = Color(0xFFDCE1E5)
private val Orange = Color(0xFFFF761C)
private val Rust = Color(0xFFA64400)
private val Peach = Color(0xFFFFEADB)
private val Green = Color(0xFF15724F)
private val Mint = Color(0xFFE2F4EB)
private val Normal = FontWeight.Normal
private val Medium = FontWeight.Medium
private val Bold = FontWeight.Bold
private val Card = RoundedCornerShape(12.dp)
private val Control = RoundedCornerShape(8.dp)

private data class Item(val name: String, val sku: String, val plan: Int)
private val items = listOf(
    Item("Лента упаковочная 48 мм", "UP-048", 24),
    Item("Короб 400 × 300", "KR-400", 12),
    Item("Стрейч-плёнка 500 мм", "ST-500", 8),
    Item("Маркер чёрный", "MK-101", 10),
    Item("Нож складской", "NJ-018", 4),
    Item("Пакеты 30 × 40", "PK-304", 6)
)

@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var received by rememberSaveable { mutableIntStateOf(if (initialActive) 24 else 18) }
    var last by rememberSaveable { mutableIntStateOf(if (initialActive) 6 else 0) }
    var add by rememberSaveable { mutableIntStateOf(6) }
    var editing by rememberSaveable { mutableStateOf(!initialActive) }
    var search by rememberSaveable { mutableStateOf("") }
    val scroll = rememberScrollState()
    val focus = LocalFocusManager.current
    val back: () -> Unit = { index = -1 }
    BackHandler(enabled = index >= 0, onBack = back)
    Box(modifier.fillMaxSize().background(Ground)) {
        if (index < 0) {
            Column(Modifier.fillMaxSize()) {
                HomeBar()
                Column(Modifier.fillMaxWidth().verticalScroll(scroll)) {
                    Delivery(received)
                    Column(Modifier.padding(horizontal = 18.dp)) {
                        Gap(18)
                        SearchField(search) { search = it }
                        Gap(17)
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Label("Товары", 18, Bold)
                            Spacer(Modifier.weight(1f))
                            Label("Принято / План", 13, Medium, Sub)
                        }
                        Gap(10)
                        val term = keyForSearch(search)
                        val found = items.indices.filter {
                            term in keyForSearch(items[it].name + items[it].sku)
                        }
                        Column(Modifier.fillMaxWidth().clip(Card).background(Paper).border(1.dp, Rule, Card)) {
                            if (found.isEmpty()) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Label("Товары не найдены", 17, Bold)
                                    Gap(8)
                                    Box(
                                        Modifier.clip(Control).clickable(role = Role.Button) {
                                            search = ""
                                            focus.clearFocus()
                                        }.padding(14.dp)
                                    ) { Label("Сбросить поиск", 15, Bold, Rust) }
                                }
                            }
                            found.forEachIndexed { position, i ->
                                if (position > 0) Divider()
                                ItemRow(i, if (i == 0) received else items[i].plan) {
                                    focus.clearFocus()
                                    add = (24 - received).coerceAtLeast(1)
                                    editing = i == 0 && received < 24
                                    index = i
                                }
                            }
                        }
                        Gap(22)
                    }
                }
            }
        } else {
            val item = items[index]
            val qty = if (index == 0) received else item.plan
            val remaining = item.plan - qty
            val editable = editing && remaining > 0
            val delta = if (index == 0) last else 0
            val undo: () -> Unit = {
                if (last > 0) {
                    received -= last
                    last = 0
                    add = 24 - received
                    editing = true
                }
            }
            Column(Modifier.fillMaxSize()) {
                DetailBar(back)
                Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
                    ProductInfo(index, qty)
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        if (editable) {
                            Quantity(add, remaining) { add = it.coerceIn(1, remaining) }
                            if (delta > 0) {
                                Gap(12)
                                UndoButton(delta, undo)
                            }
                        } else {
                            Receipt(delta, remaining, received == 24, undo)
                        }
                    }
                }
                Divider()
                Column(Modifier.fillMaxWidth().background(Paper).padding(18.dp)) {
                    if (editable) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Label("После приёмки", 16, Medium, Sub)
                            Spacer(Modifier.weight(1f))
                            Label("${qty + add} из ${item.plan} шт.", 19, Bold)
                        }
                        Gap(16)
                        MainButton("Принять $add шт.", Modifier.testTag("action"), true) {
                            if (editing && add in 1..(24 - received)) {
                                received += add
                                last = add
                                editing = false
                            }
                        }
                    } else if (remaining > 0) {
                        MainButton("Продолжить приёмку") {
                            add = remaining
                            editing = true
                        }
                    } else {
                        MainButton("К поставке", click = back)
                    }
                }
            }
        }
    }
}

private fun keyForSearch(value: String) = value.lowercase().replace('ё', 'е')
    .replace('×', 'x').replace('х', 'x').filter { it.isLetterOrDigit() }

@Composable
private fun Label(
    value: String, size: Int, weight: FontWeight = Normal, color: Color = Ink,
    mono: Boolean = false, modifier: Modifier = Modifier
) {
    BasicText(
        value, modifier, style = TextStyle(
            color = color, fontSize = size.sp, lineHeight = (size + 5).sp,
            fontWeight = weight, fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            letterSpacing = if (size >= 23 && !mono) (-0.5).sp else 0.sp
        )
    )
}

@Composable private fun Gap(height: Int) = Spacer(Modifier.height(height.dp))
@Composable private fun Space(width: Int) = Spacer(Modifier.width(width.dp))
@Composable private fun Divider() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(Rule))

@Composable
private fun HomeBar() {
    Row(
        Modifier.fillMaxWidth().background(Paper).height(64.dp).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).background(Orange, Control), contentAlignment = Alignment.Center) {
            Icon("warehouse", 25)
        }
        Space(10)
        Label("Склад", 21, Bold)
        Spacer(Modifier.weight(1f))
        Icon("pin", 19, Sub)
        Space(6)
        Label("Зона", 14, Medium, Sub)
        Space(6)
        Label("B-04", 15, Bold, mono = true)
    }
    Divider()
}

@Composable
private fun Delivery(received: Int) {
    val complete = received == 24
    Column(Modifier.fillMaxWidth().background(Paper).padding(horizontal = 18.dp, vertical = 19.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Поставка ПР-1048", 26, Bold, modifier = Modifier.weight(1f))
            Row(
                Modifier.background(if (complete) Mint else Peach, RoundedCornerShape(6.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (complete) Icon("check", 15, Green)
                else Box(Modifier.size(7.dp).background(Color(0xFFE55C00), CircleShape))
                Space(6)
                Label(if (complete) "Завершена" else "В работе", 13, Bold, if (complete) Green else Rust)
            }
        }
        Gap(4)
        Label("Север Инструмент", 16, Normal, Sub)
        Gap(19)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("${40 + received}", 26, Bold, modifier = Modifier.alignByBaseline())
            Label(" / 64 шт.", 18, Medium, Sub, modifier = Modifier.alignByBaseline())
            Spacer(Modifier.weight(1f))
            Label("${if (complete) 6 else 5} из 6 позиций", 15, Medium, if (complete) Green else Sub)
        }
        Gap(9)
        Meter(40 + received, 64)
    }
    Divider()
}

@Composable
private fun Meter(count: Int, total: Int) {
    Box(
        Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFE5E9EC))
            .semantics { contentDescription = "Принято $count из $total шт." }
    ) {
        Box(Modifier.fillMaxWidth(count.toFloat() / total).fillMaxHeight().background(if (count == total) Green else Orange))
    }
}

@Composable
private fun SearchField(value: String, change: (String) -> Unit) {
    var active by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    BasicTextField(
        value, change,
        modifier = Modifier.fillMaxWidth().height(50.dp).onFocusChanged { active = it.isFocused }
            .background(Paper, Control).border(if (active) 2.dp else 1.dp, if (active) Orange else Color(0xFFCFD5DB), Control)
            .semantics { contentDescription = "Поиск по названию или артикулу" },
        textStyle = TextStyle(color = Ink, fontSize = 16.sp),
        singleLine = true, cursorBrush = SolidColor(Rust),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        decorationBox = { input ->
            Row(Modifier.fillMaxSize().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon("search", 22, Sub)
                Space(10)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Label("Поиск по названию или артикулу", 16, Normal, Sub)
                    input()
                }
                if (value.isNotEmpty()) {
                    Box(
                        Modifier.size(48.dp).semantics { contentDescription = "Очистить поиск" }
                            .clickable(role = Role.Button) { change("") },
                        contentAlignment = Alignment.Center
                    ) { Icon("clear", 20, Sub) }
                } else Space(12)
            }
        }
    )
}

@Composable
private fun ItemRow(i: Int, count: Int, open: () -> Unit) {
    val item = items[i]
    val done = count == item.plan
    val mark = if (i == 0) Modifier.testTag("open") else Modifier
    Box(mark.fillMaxWidth().background(if (done) Paper else Color(0xFFFFF8F1))
        .clickable(role = Role.Button, onClick = open)) {
        if (!done) Box(Modifier.matchParentSize()) { Box(Modifier.width(4.dp).fillMaxHeight().background(Orange)) }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 82.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Drawing(i, 34, !done)
            Space(12)
            Column(Modifier.weight(1f)) {
                Label(item.name, 16, Medium)
                Gap(4)
                Label(item.sku, 13, Medium, Sub, mono = true)
            }
            Space(6)
            Box(Modifier.width(23.dp), contentAlignment = Alignment.CenterEnd) {
                Label("$count", 17, Bold, if (done) Ink else Rust, mono = true)
            }
            Label(" / ", 14, Normal, Muted)
            Box(Modifier.width(23.dp), contentAlignment = Alignment.CenterStart) {
                Label("${item.plan}", 16, Medium, Sub, mono = true)
            }
            Space(10)
            Box(Modifier.size(21.dp), contentAlignment = Alignment.Center) {
                if (done) {
                    Box(Modifier.size(20.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
                        Icon("check", 15, Green)
                    }
                } else Icon("next", 21, Rust)
            }
        }
    }
}

@Composable
private fun DetailBar(back: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(64.dp).background(Paper).padding(start = 6.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).testTag("back").clip(Control)
            .semantics { contentDescription = "Назад к поставке" }.clickable(role = Role.Button, onClick = back),
            contentAlignment = Alignment.Center) { Icon("back", 25) }
        Space(6)
        Label("Сверка позиции", 20, Bold)
        Spacer(Modifier.weight(1f))
        Label("ПР-1048", 15, Medium, Sub, mono = true)
    }
    Divider()
}

@Composable
private fun ProductInfo(index: Int, qty: Int) {
    val entry = items[index]
    val left = entry.plan - qty
    Column(Modifier.fillMaxWidth().background(Paper).padding(horizontal = 18.dp)) {
        Gap(23)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(80.dp).background(if (index == 0) Peach else Ground, Card),
                contentAlignment = Alignment.Center) { Drawing(index, 60, index == 0) }
            Space(16)
            Column(Modifier.weight(1f)) {
                Label(entry.name, 24, Bold)
                Gap(6)
                Label(entry.sku, 16, Medium, Sub, mono = true)
            }
        }
        Gap(22)
        if (index == 0) {
            Row(Modifier.fillMaxWidth().background(Ground, Control).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(0.42f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon("pin", 17, Sub)
                        Space(5)
                        Label("Ячейка", 14, Medium, Sub)
                    }
                    Gap(6)
                    Label("B-04-12", 18, Bold, mono = true)
                }
                Box(Modifier.width(1.dp).height(44.dp).background(Color(0xFFCFD6DC)))
                Space(18)
                Column(Modifier.weight(0.58f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon("code", 18, Sub)
                        Space(6)
                        Label("Штрихкод", 14, Medium, Sub)
                    }
                    Gap(6)
                    Label("4601234567893", 18, Medium, mono = true)
                }
            }
            Gap(23)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Принято по позиции", 15, Medium, Sub)
            Spacer(Modifier.weight(1f))
            if (left > 0) Label("Осталось $left шт.", 15, Bold, Rust)
            else Icon("check", 23, Green)
        }
        Gap(4)
        Label("$qty из ${entry.plan} шт.", 26, Bold)
        Gap(12)
        Meter(qty, entry.plan)
        Gap(23)
    }
    Divider()
}

@Composable
private fun Quantity(value: Int, limit: Int, set: (Int) -> Unit) {
    var partial by rememberSaveable(limit) { mutableIntStateOf(1) }
    val selected = value == limit
    Column(Modifier.fillMaxWidth().background(Paper, Card).border(1.dp, Rule, Card).padding(18.dp)) {
        Label("Количество, шт.", 19, Bold)
        Gap(20)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Step(false, value > 1) { set(value - 1) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Label("$value", 42, Bold, mono = true)
            }
            Step(true, value < limit) { set(value + 1) }
        }
        Gap(20)
        Divider()
        Gap(8)
        Row(
            Modifier.fillMaxWidth().height(48.dp).clip(Control)
                .toggleable(value = selected, enabled = limit > 1, role = Role.Checkbox) { all ->
                    if (all) {
                        partial = value
                        set(limit)
                    } else {
                        set(partial)
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Box(Modifier.size(22.dp).background(if (limit > 1) Orange else Rule, RoundedCornerShape(5.dp)), contentAlignment = Alignment.Center) {
                    Icon("check", 17)
                }
            } else {
                Box(Modifier.size(22.dp).border(1.5.dp, Sub, RoundedCornerShape(5.dp)))
            }
            Space(10)
            Label("Весь остаток", 16, Medium)
            Spacer(Modifier.weight(1f))
            Label("$limit шт.", 16, Medium, Sub)
        }
    }
}

@Composable
private fun Step(plus: Boolean, enabled: Boolean, click: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.size(68.dp).clip(shape).background(if (enabled) Paper else Ground)
            .border(1.dp, if (enabled) Color(0xFFAFBAC3) else Rule, shape)
            .semantics { contentDescription = if (plus) "Увеличить на одну штуку" else "Уменьшить на одну штуку" }
            .clickable(enabled = enabled, role = Role.Button, onClick = click),
        contentAlignment = Alignment.Center
    ) { Icon(if (plus) "plus" else "minus", 30, if (enabled) Ink else Color(0xFFA8B0B7)) }
}

@Composable
private fun MainButton(label: String, modifier: Modifier = Modifier, primary: Boolean = false, click: () -> Unit) {
    Row(
        modifier.fillMaxWidth().height(58.dp).clip(Control).background(if (primary) Orange else Ink)
            .clickable(role = Role.Button, onClick = click),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (primary) {
            Icon("check", 23)
            Space(10)
        }
        Label(label, 18, Bold, if (primary) Ink else Paper)
    }
}

@Composable
private fun Receipt(delta: Int, left: Int, complete: Boolean, undo: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Paper, Card).border(1.dp, Rule, Card).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(52.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
            Icon("check", 32, Green)
        }
        Gap(10)
        Label("Принято", 24, Bold, Green)
        Gap(6)
        val status = when {
            complete -> "Поставка завершена"
            left == 0 -> "Позиция закрыта"
            else -> "Осталось $left шт."
        }
        Label(if (delta > 0) "Добавлено $delta шт. · $status" else status, 15, Normal, Sub)
        if (delta > 0) {
            Gap(20)
            UndoButton(delta, undo)
        }
    }
}

@Composable
private fun UndoButton(delta: Int, undo: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(50.dp).clip(Control).background(Paper).border(1.dp, Rule, Control)
            .clickable(role = Role.Button, onClick = undo),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon("undo", 21)
        Space(9)
        Label("Отменить приёмку $delta шт.", 16, Medium)
    }
}

private fun DrawScope.lineArt(color: Color, width: Float, vararg points: Int) {
    val path = Path().apply {
        moveTo(points[0].toFloat(), points[1].toFloat())
        for (i in 2 until points.size step 2) lineTo(points[i].toFloat(), points[i+1].toFloat())
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun Icon(kind: String, side: Int, color: Color = Ink) {
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            fun line(vararg coords: Int) = lineArt(color, 2f, *coords)
            when (kind) {
                "warehouse" -> {
                    line(2,20,2,8,12,3,22,8,22,20,2,20)
                    line(6,19,6,11,18,11,18,19)
                    line(6,15,18,15)
                }
                "search" -> {
                    drawCircle(color, 7.5f, Offset(10.5f,10.5f), style = Stroke(2f))
                    line(16,16,21,21)
                }
                "pin" -> {
                    val path = Path().apply {
                        moveTo(12f,22f)
                        cubicTo(9f,18f,4f,14f,4f,10f)
                        cubicTo(4f,-0.5f,20f,-0.5f,20f,10f)
                        cubicTo(20f,14f,15f,18f,12f,22f)
                        close()
                    }
                    drawPath(path, color, style = Stroke(2f, join = StrokeJoin.Round))
                    drawCircle(color, 2.6f, Offset(12f,10f), style = Stroke(2f))
                }
                "code" -> {
                    for (x in listOf(2, 6, 9, 13, 18, 22)) {
                        drawLine(color, Offset(x.toFloat(),4f), Offset(x.toFloat(),20f), if (x == 6 || x == 13) 3f else 1.5f)
                    }
                }
                "check" -> lineArt(color, 2.7f, 4,12,10,18,20,6)
                "next" -> line(9,5,16,12,9,19)
                "back" -> { line(11,4,3,12,11,20); line(3,12,21,12) }
                "clear" -> { line(5,5,19,19); line(5,19,19,5) }
                "minus" -> line(4,12,20,12)
                "plus" -> { line(4,12,20,12); line(12,4,12,20) }
                "undo" -> {
                    line(8,4,3,9,8,14)
                    val path = Path().apply {
                        moveTo(3f,9f)
                        lineTo(15f,9f)
                        cubicTo(23f,9f,23f,20f,15f,20f)
                        lineTo(11f,20f)
                    }
                    drawPath(path, color, style = Stroke(2f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

@Composable
private fun Drawing(index: Int, side: Int, accent: Boolean) {
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 40f, pivot = Offset.Zero) {
            val edge = if (accent) Color(0xFF603313) else Color(0xFF485660)
            val shade = if (accent) Color(0xFFFFA155) else Color(0xFFCED6DC)
            val face = if (accent) Color(0xFFFFD69E) else Color(0xFFEDF0F3)
            fun lines(vararg points: Int) = lineArt(edge, 1.8f, *points)
            fun piece(fill: Color, vararg points: Int) {
                val p = Path().apply {
                    moveTo(points[0].toFloat(), points[1].toFloat())
                    for (n in 2 until points.size step 2) lineTo(points[n].toFloat(), points[n+1].toFloat())
                    close()
                }
                drawPath(p, fill)
                drawPath(p, edge, style = Stroke(1.8f, join = StrokeJoin.Round))
            }
            fun oval(fill: Color, l: Float, t: Float, w: Float, h: Float) {
                drawOval(fill, Offset(l,t), Size(w,h))
                drawOval(edge, Offset(l,t), Size(w,h), style = Stroke(1.8f))
            }
            when (index) {
                0 -> {
                    val body = Path().apply {
                        moveTo(3f,14f); lineTo(3f,25f)
                        cubicTo(3f,36f,33f,36f,33f,25f)
                        lineTo(33f,14f); close()
                    }
                    drawPath(body, shade)
                    drawPath(body, edge, style = Stroke(1.8f))
                    oval(face,3f,6f,30f,16f)
                    oval(Paper,11f,10.5f,14f,7f)
                    piece(face,24,22,36,25,36,35,24,32)
                }
                1 -> {
                    piece(face,3,12,20,4,37,12,20,21)
                    piece(Paper,3,12,20,21,20,37,3,28)
                    piece(shade,20,21,37,12,37,28,20,37)
                    lines(12,8,29,16,29,22)
                    lines(7,25,12,28)
                }
                2 -> rotate(30f, Offset(20f,20f)) {
                    piece(shade,16,3,24,3,24,37,16,37)
                    piece(face,10,9,30,9,30,31,10,31)
                    lines(15,12,15,28)
                    lines(26,13,26,28)
                    lines(10,24,30,18)
                    lines(10,27,30,21)
                }
                3 -> rotate(42f, Offset(20f,20f)) {
                    piece(edge,15,2,25,2,25,13,15,13)
                    piece(face,15,13,25,13,25,31,22,34,18,34,15,31)
                    piece(edge,18,34,22,34,22,38,18,37)
                    lines(16,29,24,29)
                    lineArt(Paper,1.4f,18,5,18,10)
                }
                4 -> rotate(43f, Offset(20f,20f)) {
                    piece(face,16,1,24,6,24,17,16,17)
                    lines(17,7,24,11)
                    piece(shade,14,14,26,14,26,34,23,38,17,38,14,34)
                    lines(20,17,20,31)
                    piece(edge,18,20,22,20,22,24,18,24)
                }
                5 -> {
                    piece(shade,10,4,34,4,34,31,10,31)
                    piece(face,6,9,30,9,30,36,6,36)
                    lines(7,14,29,14)
                    lines(11,19,11,31,24,31)
                }
            }
        }
    }
}
