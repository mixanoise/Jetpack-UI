package lab.round.washa

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0E1216)
private val Panel = Color(0xFF1A2026)
private val Line = Color(0xFF303840)
private val White = Color(0xFFF2F6F7)
private val Muted = Color(0xFFA9B5BF)
private val Mint = Color(0xFF60E5D3)
private val Deep = Color(0xFF0B302F)
private val Tint = Color(0xFF123332)
private val Edge = Color(0xFF33736D)
private val Coral = Color(0xFFFFABA6)

private data class Machine(val id: Int, val kg: Int, val until: String? = null) {
    val number get() = id.toString().padStart(2, '0')
    val available get() = until == null && id != 5
}

private val machines = listOf(
    Machine(1, 6, "18:35"), Machine(2, 9),
    Machine(3, 6), Machine(4, 9, "18:55"),
    Machine(5, 6), Machine(6, 9, "18:27")
)

private data class Program(val title: String, val temp: Int, val minutes: Int, val price: Int) {
    val cost get() = "$price ₽"
    val finish get() = timeAt(minutes)
}

private val programs = listOf(
    Program("Быстрая", 30, 25, 190),
    Program("Повседневная", 40, 50, 260),
    Program("Хлопок", 60, 80, 320)
)

private fun timeAt(offset: Int): String {
    val t = 18 * 60 + 20 + offset
    return "${t / 60}:${(t % 60).toString().padStart(2, '0')}"
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var opened by rememberSaveable { mutableIntStateOf(if (initialDetail) 2 else 0) }
    var second by rememberSaveable { mutableIntStateOf(1) }
    var third by rememberSaveable { mutableIntStateOf(1) }
    var booked by rememberSaveable { mutableIntStateOf(if (initialActive) 1 shl 2 else 0) }
    val back = { opened = 0 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = opened != 0, onBack = back)
    }
    BoxWithConstraints(modifier.fillMaxSize().background(Night)) {
        val hallScroll = rememberScrollState()
        val detailScroll = rememberScrollState()
        val page = Modifier.fillMaxWidth().verticalScroll(if (opened == 0) hallScroll else detailScroll)
            .heightIn(min = maxHeight).padding(horizontal = 22.dp)
        if (opened == 0) {
            val tileHeight = ((maxHeight - 264.dp) / 3).coerceIn(170.dp, 222.dp)
            Hall(page, tileHeight, booked, onOpen = { opened = it })
        } else {
            val machine = machines.first { it.id == opened }
            val bit = 1 shl machine.id
            val index = if (opened == 2) second else third
            val held = (booked and bit) != 0
            Column(page) {
                Header(back)
                if (held) {
                    Confirmation(machine, programs[index]) { booked = booked and bit.inv() }
                } else {
                    Choose(machine, index, onSelect = {
                        if (opened == 2) second = it else third = it
                    }, onBook = { booked = booked or bit })
                }
            }
        }
    }
}

@Composable
private fun Label(
    text: String, size: Int, height: Int,
    color: Color = White, weight: FontWeight = FontWeight.Normal,
    tracking: Float = 0f, modifier: Modifier = Modifier
) {
    BasicText(
        text, modifier, style = TextStyle(
            color = color, fontSize = size.sp, lineHeight = height.sp,
            fontWeight = weight, letterSpacing = tracking.sp, fontFamily = FontFamily.SansSerif
        )
    )
}

@Composable
private fun Modifier.press(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return alpha(if (pressed) 0.72f else 1f)
        .clickable(source, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun Rule() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
}

@Composable
private fun Header(onBack: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().height(82.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack == null) {
            Waves()
            Spacer(Modifier.width(9.dp))
            Label("Цикл", 25, 32, weight = FontWeight.Bold, tracking = -0.8f)
        } else {
            Row(
                Modifier.testTag("back").press(onBack).height(48.dp).padding(end = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(Sign.Back, White, 24)
                Spacer(Modifier.width(8.dp))
                Label("Все машины", 16, 23, weight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.weight(1f))
        Symbol(Sign.Pin, Muted, 19)
        Spacer(Modifier.width(6.dp))
        Label("Садовая, 7", 16, 23, Muted, FontWeight.Medium)
    }
    Rule()
}

@Composable
private fun Hall(modifier: Modifier, tileHeight: Dp, booked: Int, onOpen: (Int) -> Unit) {
    val free = machines.count { it.available && (booked and (1 shl it.id)) == 0 }
    Column(modifier) {
        Header()
        Spacer(Modifier.height(29.dp))
        Label("Стиральные машины", 33, 42, weight = FontWeight.SemiBold, tracking = -1f)
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(if (free > 0) Mint else Muted, CircleShape))
            Spacer(Modifier.width(9.dp))
            Label("Свободно $free из ${machines.size}", 17, 24, if (free > 0) Mint else Muted, FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Symbol(Sign.Clock, Muted, 18)
            Spacer(Modifier.width(6.dp))
            Label(timeAt(0), 16, 24, Muted)
        }
        Spacer(Modifier.height(25.dp))
        for (row in 0..2) {
            if (row > 0) Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (machine in machines.slice(row * 2..row * 2 + 1)) {
                    Tile(
                        machine, (booked and (1 shl machine.id)) != 0,
                        Modifier.weight(1f).height(tileHeight)
                    ) { onOpen(machine.id) }
                }
            }
        }
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun Tile(machine: Machine, held: Boolean, modifier: Modifier, onOpen: () -> Unit) {
    val open = machine.available
    val shape = RoundedCornerShape(22.dp)
    val touch = when {
        machine.id == 2 -> Modifier.testTag("open").press(onOpen)
        open -> Modifier.press(onOpen)
        else -> Modifier.semantics(mergeDescendants = true) {}
    }
    Column(
        modifier.then(touch).background(if (open && !held) Tint else Panel, shape)
            .border(1.dp, if (held) Mint else if (open) Edge else Line, shape)
            .padding(horizontal = 18.dp, vertical = 17.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(machine.number, 42, 50, if (machine.id == 5) Muted else White, FontWeight.Medium, -1.5f)
            Spacer(Modifier.weight(1f))
            if (held) {
                Box(Modifier.size(36.dp).border(1.5.dp, Mint, CircleShape), contentAlignment = Alignment.Center) {
                    Symbol(Sign.Check, Mint, 22)
                }
            } else if (open) {
                Box(Modifier.size(36.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
                    Symbol(Sign.Forward, Deep, 22)
                }
            } else if (machine.id == 5) {
                Symbol(Sign.Wrench, Muted, 25)
            } else {
                Symbol(Sign.Clock, Muted, 24)
            }
        }
        Label("${machine.kg} кг", 16, 23, if (open) Color(0xFFADD1CC) else Muted)
        Spacer(Modifier.weight(1f))
        when {
            held -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label("Ваша бронь", 18, 25, Mint, FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Symbol(Sign.Forward, Mint, 18)
                }
                Label("до ${timeAt(10)}", 16, 23, White)
            }
            open -> {
                Label("Свободна", 18, 25, Mint, FontWeight.SemiBold)
                Label("Выбрать режим", 15, 23, Color(0xFFADD1CC))
            }
            machine.until != null -> {
                Label("Стирает", 18, 25, White, FontWeight.Medium)
                Label("до ${machine.until}", 16, 23, Muted)
            }
            else -> Label("Обслуживание", 17, 25, Muted, FontWeight.Medium, -0.3f)
        }
    }
}

@Composable
private fun ColumnScope.Choose(
    machine: Machine, index: Int, onSelect: (Int) -> Unit, onBook: () -> Unit
) {
    val current = programs[index]
    Spacer(Modifier.height(29.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label("Машина № ${machine.number}", 33, 42, weight = FontWeight.SemiBold, tracking = -1f)
        Spacer(Modifier.weight(1f))
        Label(
            "${machine.kg} кг", 16, 22, White, FontWeight.Medium,
            modifier = Modifier.background(Panel, RoundedCornerShape(10.dp)).padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
    Spacer(Modifier.height(33.dp))
    Label("Выберите программу", 20, 27, weight = FontWeight.Medium, tracking = -0.3f)
    Spacer(Modifier.height(16.dp))
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        programs.forEachIndexed { i, program ->
            Option(program, i == index) { onSelect(i) }
        }
    }
    Spacer(Modifier.height(28.dp))
    Spacer(Modifier.weight(1f))
    Rule()
    Spacer(Modifier.height(23.dp))
    PairLine("Окончание при старте сейчас", current.finish)
    Spacer(Modifier.height(13.dp))
    PairLine("Стоимость стирки", current.cost, true)
    Spacer(Modifier.height(26.dp))
    Box(
        Modifier.fillMaxWidth().height(62.dp).testTag("action").press(onBook)
            .background(Mint, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center
    ) {
        Label("Забронировать на 10 минут", 18, 25, Deep, FontWeight.SemiBold, -0.2f)
    }
    Spacer(Modifier.height(13.dp))
    Label("При бронировании деньги не списываются", 14, 21, Muted,
        modifier = Modifier.align(Alignment.CenterHorizontally))
    Spacer(Modifier.height(29.dp))
}

@Composable
private fun Option(program: Program, selected: Boolean, choose: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val shape = RoundedCornerShape(19.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 97.dp).alpha(if (down) 0.78f else 1f)
            .selectable(selected, source, null, role = Role.RadioButton, onClick = choose)
            .background(if (selected) Tint else Panel, shape)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) Mint else Line, shape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(23.dp).border(2.dp, if (selected) Mint else Muted, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Box(Modifier.size(13.dp).background(Mint, CircleShape))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Label(program.title, 19, 26, White, FontWeight.Medium, -0.25f)
            Spacer(Modifier.height(4.dp))
            Label("${program.temp} °C   ·   ${program.minutes} мин", 16, 23, if (selected) Color(0xFFADD1CC) else Muted)
        }
        Label(program.cost, 19, 27, if (selected) Mint else White, FontWeight.SemiBold)
    }
}

@Composable
private fun PairLine(key: String, value: String, total: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label(key, if (total) 18 else 16, 26, if (total) White else Muted,
            if (total) FontWeight.Medium else FontWeight.Normal, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        Label(value, if (total) 26 else 18, if (total) 34 else 26, White,
            if (total) FontWeight.SemiBold else FontWeight.Medium, -0.35f)
    }
}

@Composable
private fun ColumnScope.Confirmation(machine: Machine, program: Program, cancel: () -> Unit) {
    Spacer(Modifier.height(44.dp))
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(74.dp).background(Tint, CircleShape), contentAlignment = Alignment.Center) {
            Symbol(Sign.Check, Mint, 41)
        }
        Spacer(Modifier.height(22.dp))
        Label("Машина забронирована", 29, 39, weight = FontWeight.SemiBold, tracking = -0.85f)
        Spacer(Modifier.height(7.dp))
        Label("Бронь до ${timeAt(10)}", 20, 28, Mint, FontWeight.Medium)
    }
    Spacer(Modifier.height(36.dp))
    Column(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp))
            .padding(horizontal = 21.dp, vertical = 23.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Машина № ${machine.number}", 23, 31, weight = FontWeight.SemiBold, tracking = -0.45f)
            Spacer(Modifier.weight(1f))
            Label("${machine.kg} кг", 17, 26, Muted)
        }
        Spacer(Modifier.height(19.dp))
        Rule()
        Spacer(Modifier.height(19.dp))
        PairLine("Программа", program.title)
        Spacer(Modifier.height(13.dp))
        PairLine("Температура", "${program.temp} °C")
        Spacer(Modifier.height(13.dp))
        PairLine("Длительность", "${program.minutes} мин")
        Spacer(Modifier.height(19.dp))
        Rule()
        Spacer(Modifier.height(19.dp))
        PairLine("Стоимость стирки", program.cost, true)
    }
    Spacer(Modifier.height(17.dp))
    Label("Деньги не списаны", 15, 23, Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
    Spacer(Modifier.height(28.dp))
    Spacer(Modifier.weight(1f))
    Box(
        Modifier.fillMaxWidth().height(60.dp).press(cancel)
            .border(1.dp, Color(0xFF704A4E), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Label("Отменить бронь", 18, 25, Coral, FontWeight.Medium)
    }
    Spacer(Modifier.height(31.dp))
}

@Composable
private fun Waves() {
    Canvas(Modifier.size(32.dp)) {
        val u = size.width / 32
        repeat(3) {
            val y = (8 + it * 8) * u
            val wave = Path().apply {
                moveTo(2 * u, y)
                cubicTo(6 * u, y - 4 * u, 10 * u, y - 4 * u, 16 * u, y)
                cubicTo(22 * u, y + 4 * u, 26 * u, y + 4 * u, 30 * u, y)
            }
            drawPath(wave, Mint, style = Stroke(3 * u, cap = StrokeCap.Round))
        }
    }
}

private enum class Sign { Pin, Clock, Forward, Back, Wrench, Check }

@Composable
private fun Symbol(sign: Sign, color: Color, width: Int) {
    Canvas(Modifier.size(width.dp)) {
        val u = size.width / 24
        val stroke = Stroke(
            width = (if (sign == Sign.Check) 2.4f else 1.85f) * u,
            cap = StrokeCap.Round, join = StrokeJoin.Round
        )
        val path = Path()
        with(path) {
            when (sign) {
                Sign.Pin -> {
                    moveTo(12*u, 22*u)
                    cubicTo(10*u, 20*u, 4*u, 14*u, 4*u, 10*u)
                    cubicTo(4*u, -0.6f*u, 20*u, -0.6f*u, 20*u, 10*u)
                    cubicTo(20*u, 14*u, 14*u, 20*u, 12*u, 22*u)
                    close()
                    drawCircle(color, 2.6f*u, Offset(12*u, 10*u), style = stroke)
                }
                Sign.Clock -> {
                    drawCircle(color, 9.4f*u, style = stroke)
                    moveTo(12*u, 6.5f*u)
                    lineTo(12*u, 12*u)
                    lineTo(16*u, 14.5f*u)
                }
                Sign.Forward, Sign.Back -> {
                    val d = if (sign == Sign.Forward) 1f else -1f
                    moveTo((12 - d*8)*u, 12*u)
                    lineTo((12 + d*8)*u, 12*u)
                    moveTo(12*u, 4*u)
                    lineTo((12 + d*8)*u, 12*u)
                    lineTo(12*u, 20*u)
                }
                Sign.Check -> {
                    moveTo(4*u, 12*u)
                    lineTo(9.5f*u, 17.5f*u)
                    lineTo(20*u, 6.8f*u)
                }
                Sign.Wrench -> {
                    moveTo(16.7f*u, 2.7f*u)
                    lineTo(13*u, 6.4f*u)
                    lineTo(17.6f*u, 11*u)
                    lineTo(21.3f*u, 7.3f*u)
                    cubicTo(22.5f*u, 12*u, 18*u, 16*u, 13.6f*u, 14.4f*u)
                    lineTo(7*u, 21*u)
                    cubicTo(4.7f*u, 23.3f*u, 0.7f*u, 19.3f*u, 3*u, 17*u)
                    lineTo(9.6f*u, 10.4f*u)
                    cubicTo(8*u, 6*u, 12*u, 1.5f*u, 16.7f*u, 2.7f*u)
                    close()
                }
            }
        }
        drawPath(path, color, style = stroke)
    }
}
