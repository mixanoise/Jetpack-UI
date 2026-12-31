package lab.round.wallet

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private class Ink(val dark: Boolean) {
    val base = if (dark) Color(0xff0d1014) else Color(0xffeff2f4)
    val surface = if (dark) Color(0xff191d23) else Color.White
    val field = if (dark) Color(0xff282e36) else Color(0xffedf0f3)
    val text = if (dark) Color(0xfff6f7fa) else Color(0xff101619)
    val secondary = if (dark) Color(0xffa6afb9) else Color(0xff56606c)
    val accent = if (dark) Color(0xffbffa89) else Color(0xff326515)
    val onAccent = if (dark) Color(0xff112106) else Color.White
    val gain = if (dark) Color(0xff67dfb0) else Color(0xff007050)
    val rule = text.copy(alpha = .09f)
}

private val Theme = staticCompositionLocalOf { Ink(true) }
private val ink: Ink @Composable get() = Theme.current
private val Gutter = 22.dp
private val Panel = RoundedCornerShape(21.dp)

private enum class Mark { Wallet, Show, Hide, Back, Bag, Cup, Incoming, Outgoing, Car, Food, Mobile, Home, Check, Book }

private data class Record(
    val day: Int, val time: String, val title: String, val value: Long,
    val mark: Mark, val category: String, val alternative: String, val number: String
) {
    val income get() = value > 0
    fun label(changed: Boolean) = if (changed) alternative else category
}

// All amounts are kopecks. The list is in descending time order.
private val ledger = listOf(
    Record(26, "17:42", "Форма", -349000, Mark.Bag, "Покупки", "Для дома", "823 146 532"),
    Record(26, "12:15", "Кофейня «Зёрна»", -34000, Mark.Cup, "Кафе", "Рестораны", "823 021 590"),
    Record(26, "10:08", "Алина К.", 120000, Mark.Incoming, "Переводы", "Возврат долга", "822 908 241"),
    Record(25, "21:30", "Городское такси", -69000, Mark.Car, "Транспорт", "Путешествия", "822 451 693"),
    Record(25, "16:53", "Лавка у дома", -126050, Mark.Food, "Продукты", "Для дома", "822 350 841"),
    Record(25, "09:00", "Мобильная связь", -79000, Mark.Mobile, "Связь", "Подписки", "821 981 300"),
    Record(24, "18:40", "Книжная полка", -248000, Mark.Book, "Книги", "Образование", "821 780 129"),
    Record(24, "12:01", "ООО «Студия Север»", 3500000, Mark.Incoming, "Зарплата", "Другие доходы", "821 641 037")
)

private const val opening = 10_081_100L
private val receipts = ledger.filter { it.income }.sumOf { it.value }
private val expenses = -ledger.filterNot { it.income }.sumOf { it.value }
private val closing = opening + receipts - expenses
private val days = mapOf(26 to "среда", 25 to "вторник", 24 to "понедельник")
private val filters = listOf("Все", "Расходы", "Доходы")
private const val account = "Основной счёт"
private const val digits = "•••• 4821"

private fun money(value: Long, signed: Boolean = false): String {
    val sign = when {
        value < 0 -> "−"
        value > 0 && signed -> "+"
        else -> ""
    }
    val units = (abs(value) / 100).toString().reversed().chunked(3).joinToString(" ").reversed()
    val cents = abs(value) % 100
    val fraction = if (cents == 0L) "" else "," + cents.toString().padStart(2, '0')
    return sign + units + fraction + " ₽"
}

@Composable
private fun Label(
    value: String, size: Int, color: Color = ink.text, weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier, tracking: Float = 0f
) {
    BasicText(value, modifier, style = TextStyle(
        color = color, fontSize = size.sp, lineHeight = (size + 5).sp, fontWeight = weight,
        letterSpacing = tracking.sp, fontFeatureSettings = "tnum"
    ))
}

@Composable
private fun Icon(mark: Mark, color: Color, side: Int = 24) {
    Canvas(Modifier.size(side.dp)) {
        val pen = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun trace(block: Path.() -> Unit) = drawPath(Path().apply(block), color, style = pen)
        fun rect(x: Float, y: Float, width: Float, height: Float, r: Float) {
            drawRoundRect(color, Offset(x, y), Size(width, height), CornerRadius(r), style = pen)
        }
        fun dot(x: Float, y: Float, r: Float = 1.1f) = drawCircle(color, r, Offset(x, y))
        scale(size.width / 24f, pivot = Offset.Zero) {
            when (mark) {
                Mark.Wallet -> {
                    rect(2.5f, 6.5f, 18.5f, 14f, 3f)
                    trace {
                        moveTo(2.5f, 10f); lineTo(2.5f, 7f)
                        quadraticTo(2.5f, 4.8f, 5f, 4.4f); lineTo(15.7f, 2.6f)
                        quadraticTo(18f, 2.2f, 18f, 4.6f); lineTo(18f, 6.5f)
                    }
                    rect(14f, 11f, 8f, 5f, 2.5f)
                }
                Mark.Show, Mark.Hide -> {
                    trace {
                        moveTo(1.8f, 12f); cubicTo(7f, 2.5f, 17f, 2.5f, 22.2f, 12f)
                        cubicTo(17f, 21.5f, 7f, 21.5f, 1.8f, 12f); close()
                        if (mark == Mark.Hide) { moveTo(3f, 3f); lineTo(21f, 21f) }
                    }
                    drawCircle(color, 3f, Offset(12f, 12f), style = pen)
                }
                Mark.Back -> trace {
                    moveTo(20f, 12f); lineTo(4f, 12f); moveTo(11.5f, 4.5f)
                    lineTo(4f, 12f); lineTo(11.5f, 19.5f)
                }
                Mark.Bag -> trace {
                    moveTo(5f, 7.5f); lineTo(19f, 7.5f); lineTo(20.2f, 18.4f)
                    quadraticTo(20.5f, 21f, 18f, 21f); lineTo(6f, 21f)
                    quadraticTo(3.5f, 21f, 3.8f, 18.4f); close()
                    moveTo(8.5f, 10f); lineTo(8.5f, 6f)
                    cubicTo(8.5f, 1.6f, 15.5f, 1.6f, 15.5f, 6f); lineTo(15.5f, 10f)
                }
                Mark.Cup -> trace {
                    moveTo(3f, 8f); lineTo(17f, 8f); lineTo(17f, 12.5f)
                    cubicTo(17f, 21.3f, 3f, 21.3f, 3f, 12.5f); close()
                    moveTo(17f, 9f); cubicTo(23.8f, 8f, 23f, 15.7f, 17f, 15f)
                    moveTo(3f, 21f); lineTo(18f, 21f)
                    moveTo(8f, 3f); lineTo(8f, 5f); moveTo(12f, 3f); lineTo(12f, 5f)
                }
                Mark.Incoming, Mark.Outgoing -> trace {
                    moveTo(5f, 19f); lineTo(19f, 5f)
                    if (mark == Mark.Incoming) {
                        moveTo(5f, 8f); lineTo(5f, 19f); lineTo(16f, 19f)
                    } else {
                        moveTo(8f, 5f); lineTo(19f, 5f); lineTo(19f, 16f)
                    }
                }
                Mark.Car -> {
                    rect(2.5f, 10f, 19f, 8f, 2.5f)
                    trace {
                        moveTo(4f, 10f); lineTo(6.3f, 5f); lineTo(17.7f, 5f); lineTo(20f, 10f)
                        moveTo(5f, 18f); lineTo(5f, 20f); moveTo(19f, 18f); lineTo(19f, 20f)
                    }
                    dot(6.5f, 14f); dot(17.5f, 14f)
                }
                Mark.Food -> trace {
                    moveTo(2f, 9f); lineTo(22f, 9f); lineTo(19f, 20f); lineTo(5f, 20f); close()
                    moveTo(6f, 9f); lineTo(10f, 3f); moveTo(18f, 9f); lineTo(14f, 3f)
                    moveTo(10f, 13f); lineTo(10f, 16f); moveTo(14f, 13f); lineTo(14f, 16f)
                }
                Mark.Mobile -> { rect(5.5f, 2f, 13f, 20f, 3f); dot(12f, 18.4f) }
                Mark.Home -> trace {
                    moveTo(3.5f, 10f); lineTo(12f, 3f); lineTo(20.5f, 10f); lineTo(20.5f, 20.5f)
                    lineTo(14.5f, 20.5f); lineTo(14.5f, 14f); lineTo(9.5f, 14f)
                    lineTo(9.5f, 20.5f); lineTo(3.5f, 20.5f); close()
                }
                Mark.Check -> trace { moveTo(4f, 12f); lineTo(10f, 18f); lineTo(20f, 6.5f) }
                Mark.Book -> {
                    rect(5f, 3f, 14f, 18f, 2f)
                    trace { moveTo(5f, 17f); lineTo(19f, 17f); moveTo(9f, 7f); lineTo(15f, 7f) }
                }
            }
        }
    }
}

@Composable
private fun MerchantIcon(record: Record, changed: Boolean, large: Boolean = false) {
    val symbol = if (changed && record.alternative == "Для дома") Mark.Home else record.mark
    val tone = when (symbol) {
        Mark.Bag, Mark.Book -> if (ink.dark) Color(0xffc2adff) else Color(0xff7042bc)
        Mark.Cup -> if (ink.dark) Color(0xffffb990) else Color(0xff9b5020)
        Mark.Car -> if (ink.dark) Color(0xffffd667) else Color(0xff815700)
        Mark.Incoming -> ink.gain
        Mark.Food -> ink.accent
        else -> if (ink.dark) Color(0xff8ecaff) else Color(0xff1b61ad)
    }
    Box(Modifier.size(if (large) 68.dp else 46.dp).background(tone.copy(.14f), CircleShape),
        contentAlignment = Alignment.Center) { Icon(symbol, tone, if (large) 34 else 24) }
}

@Composable
private fun IconButton(tag: String, label: String, mark: Mark, click: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).testTag(tag)
        .semantics { contentDescription = label }.clickable(role = Role.Button, onClick = click),
        contentAlignment = Alignment.Center) { Icon(mark, ink.text) }
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var selected by rememberSaveable(initialDetail) { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var edits by rememberSaveable(initialActive) {
        mutableStateOf(BooleanArray(ledger.size) { it == 0 && initialActive })
    }
    var hidden by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val position = rememberScrollState()
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = selected >= 0) { selected = -1 }
    }
    CompositionLocalProvider(Theme provides remember(dark) { Ink(dark) }) {
        Box(modifier.fillMaxSize().background(ink.base)) {
            val index = selected
            if (index >= 0) {
                Details(index, edits[index], hidden, back = { selected = -1 }) { choice ->
                    edits = edits.copyOf().also { it[index] = choice }
                }
            } else {
                Column(Modifier.fillMaxSize().background(ink.surface).verticalScroll(position)) {
                    Overview(hidden) { hidden = !hidden }
                    History(filter, edits, { filter = it }, { selected = it })
                }
            }
        }
    }
}

@Composable
private fun Overview(hidden: Boolean, toggle: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(ink.base)
        .padding(start = Gutter, end = 10.dp, top = 13.dp, bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.Wallet, ink.accent, 23)
            Spacer(Modifier.width(10.dp))
            Label(account, 18, weight = FontWeight.Medium)
            Spacer(Modifier.width(10.dp))
            Label(digits, 15, ink.secondary, modifier = Modifier.weight(1f))
            IconButton("visibility", if (hidden) "Показать баланс" else "Скрыть баланс",
                if (hidden) Mark.Hide else Mark.Show, toggle)
        }
        Spacer(Modifier.height(7.dp))
        Label(if (hidden) "••••••" else money(closing), 43, weight = FontWeight.SemiBold, tracking = -1.4f)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(true, false).forEach { income ->
                if (!income) {
                    Spacer(Modifier.width(1.dp).height(36.dp).background(ink.rule))
                    Spacer(Modifier.width(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (income) Mark.Incoming else Mark.Outgoing, if (income) ink.gain else ink.secondary, 16)
                        Spacer(Modifier.width(5.dp))
                        Label(if (income) "Доходы за 3 дня" else "Расходы за 3 дня", 13, ink.secondary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Label(money(if (income) receipts else expenses), 20, weight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun History(filter: Int, edits: BooleanArray, changeFilter: (Int) -> Unit, open: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 20.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Label("Операции", 24, weight = FontWeight.SemiBold, tracking = -.4f)
        Label("24–26 августа", 14, ink.secondary)
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).background(ink.base, RoundedCornerShape(16.dp))
        .selectableGroup()) {
        filters.forEachIndexed { i, title ->
            val active = filter == i
            Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp))
                .selectable(active, role = Role.Tab) { changeFilter(i) }.padding(4.dp)
                .background(if (active) ink.accent else Color.Transparent, RoundedCornerShape(12.dp))
                .padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                Label(title, 15, if (active) ink.onAccent else ink.secondary, FontWeight.Medium)
            }
        }
    }
    val shown = ledger.indices.filter { filter == 0 || ledger[it].income == (filter == 2) }
    shown.groupBy { ledger[it].day }.forEach { (day, indices) ->
        Row(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 22.dp, bottom = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Label("$day августа, " + days.getValue(day), 14, ink.secondary, FontWeight.Medium)
            Label(money(indices.sumOf { ledger[it].value }, true), 14, ink.secondary)
        }
        indices.forEach { i ->
            val item = ledger[i]
            Row(Modifier.fillMaxWidth().then(if (i == 0) Modifier.testTag("open") else Modifier)
                .clickable(role = Role.Button, onClickLabel = "Открыть детали") { open(i) }
                .padding(horizontal = Gutter, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                MerchantIcon(item, edits[i])
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f).padding(end = 6.dp)) {
                    Label(item.title, 17, weight = FontWeight.Medium)
                    Spacer(Modifier.height(3.dp))
                    Label(item.label(edits[i]) + " · " + item.time, 14, ink.secondary)
                }
                Label(money(item.value, true), 17, if (item.income) ink.gain else ink.text, FontWeight.Medium)
            }
        }
    }
    Spacer(Modifier.height(26.dp))
}

@Composable
private fun Details(index: Int, changed: Boolean, hidden: Boolean, back: () -> Unit, edit: (Boolean) -> Unit) {
    val item = ledger[index]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Gutter),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.align(Alignment.CenterStart).offset(x = (-12).dp)) {
                IconButton("back", "Назад к операциям", Mark.Back, back)
            }
            Label("Детали операции", 18, weight = FontWeight.Medium)
        }
        Spacer(Modifier.height(26.dp))
        MerchantIcon(item, changed, true)
        Spacer(Modifier.height(14.dp))
        Label(item.title, 22, weight = FontWeight.Medium)
        Spacer(Modifier.height(7.dp))
        Label(money(item.value, true), 40, if (item.income) ink.gain else ink.text, FontWeight.SemiBold, tracking = -1f)
        Spacer(Modifier.height(9.dp))
        Label(item.day.toString() + " августа 2026, " + item.time, 15, ink.secondary)
        Spacer(Modifier.height(13.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(Mark.Check, ink.gain, 18)
            Label("Выполнено", 15, ink.gain, FontWeight.Medium)
        }
        SectionTitle(if (item.income) "Категория дохода" else "Категория расхода")
        Column(Modifier.fillMaxWidth().clip(Panel).background(ink.surface).selectableGroup()) {
            listOf(false, true).forEach { alternative ->
                val active = changed == alternative
                if (alternative) Divider()
                Row(Modifier.fillMaxWidth().then(if (alternative && index == 0) Modifier.testTag("action") else Modifier)
                    .selectable(active, role = Role.RadioButton) { edit(alternative) }
                    .padding(horizontal = 17.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (index == 0) {
                        Icon(if (alternative) Mark.Home else Mark.Bag, if (active) ink.accent else ink.secondary, 22)
                        Spacer(Modifier.width(13.dp))
                    }
                    Label(item.label(alternative), 17, weight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    val accent = ink.accent
                    val outline = ink.secondary
                    Canvas(Modifier.size(22.dp)) {
                        drawCircle(if (active) accent else outline, size.width / 2 - 1.dp.toPx(),
                            style = Stroke(2.dp.toPx()))
                        if (active) drawCircle(accent, 6.dp.toPx())
                    }
                }
            }
        }
        SectionTitle("Информация")
        Column(Modifier.fillMaxWidth().background(ink.surface, Panel)) {
            Field("Тип операции", if (item.income) "Зачисление" else "Оплата картой")
            Divider()
            Field(if (item.income) "Счёт зачисления" else "Счёт списания", account + "  " + digits)
            Divider()
            Field("Остаток после", if (hidden) "••••••" else money(closing - ledger.take(index).sumOf { it.value }))
            Divider()
            Field("Номер операции", item.number)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Label(title, 20, weight = FontWeight.SemiBold,
        modifier = Modifier.fillMaxWidth().padding(top = 31.dp, bottom = 13.dp).semantics { heading() })
}

@Composable
private fun Divider() {
    Spacer(Modifier.fillMaxWidth().padding(horizontal = 17.dp).height(1.dp).background(ink.rule))
}

@Composable
private fun Field(title: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 16.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically) {
        Label(title, 15, ink.secondary, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Label(value, 15, weight = FontWeight.Medium)
    }
}
