package lab.round.cycle

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object Ink {
    val base = Color(0xFF101618)
    val text = Color(0xFFF3F8F8)
    val soft = Color(0xFFB0C1C4)
    val divider = Color(0xFF2F3A3E)
    val surface = Color(0xFF1D282C)
    val mint = Color(0xFF63E4DC)
    val onMint = Color(0xFF082425)
    val tint = Color(0xFF153434)
    val edge = Color(0xFF32615F)
    val focus = Color(0xFFFFD798)
}

private fun type(size: Int, height: Int, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontWeight = weight,
    fontSize = size.sp, lineHeight = height.sp, fontFeatureSettings = "tnum"
)

private val number = type(32, 40, FontWeight.SemiBold)
private val wordmark = number.copy(letterSpacing = (-1).sp)
private val title = type(24, 32, FontWeight.SemiBold)
private val body = type(17, 24, FontWeight.Medium)
private val note = type(14, 20, FontWeight.Normal)
private val tile = RoundedCornerShape(20.dp)
private val control = RoundedCornerShape(16.dp)
private const val now = 18 * 60 + 20
private const val hold = 10
private const val address = "Садовая, 7"

private fun time(minutes: Int) = "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
private val deadline = time(now + hold)

private data class Washer(val id: Int, val kg: Int, val until: Int? = null) {
    val label get() = "№\u00a0${id.toString().padStart(2, '0')}"
    val load get() = "$kg\u00a0кг"
}

private val available = listOf(Washer(2, 9), Washer(3, 6))
private val busy = listOf(
    Washer(6, 9, 18 * 60 + 27),
    Washer(1, 6, 18 * 60 + 35),
    Washer(4, 9, 18 * 60 + 55)
).sortedBy { it.until }
private val service = Washer(5, 6)

private enum class Cycle(val label: String, val heat: Int, val minutes: Int, val rubles: Int) {
    Quick("Быстрая", 30, 25, 190),
    Daily("Повседневная", 40, 50, 260),
    Cotton("Хлопок", 60, 80, 320);

    val info get() = "$heat\u00a0°C  ·  $minutes\u00a0мин"
    val price get() = "$rubles\u00a0₽"
    val end get() = time(now + minutes)
}

@Suppress("UNUSED_PARAMETER") // The brief fixes the palette to dark in both host modes.
@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var current by rememberSaveable { mutableIntStateOf(if (initialDetail) 2 else 0) }
    var reserved by rememberSaveable { mutableStateOf(if (initialActive) intArrayOf(2) else intArrayOf()) }
    var second by rememberSaveable { mutableStateOf(Cycle.Daily) }
    var third by rememberSaveable { mutableStateOf(Cycle.Daily) }
    val overviewScroll = rememberScrollState()
    val back = { current = 0 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = current != 0, onBack = back)
    }
    BoxWithConstraints(modifier.fillMaxSize().background(Ink.base), contentAlignment = Alignment.TopCenter) {
        val scale = LocalDensity.current.fontScale
        val compact = maxWidth < 392.dp || scale > 1.12f
        val side = if (compact) 12.dp else 20.dp
        val page = Modifier.widthIn(max = 560.dp).fillMaxWidth()
        if (current == 0) {
            Column(page.verticalScroll(overviewScroll).padding(horizontal = side, vertical = 12.dp)) {
                Overview(compact, reserved) { current = it }
            }
        } else {
            val washer = available.first { it.id == current }
            val booked = washer.id in reserved
            val cycle = if (washer.id == 2) second else third
            key(washer.id, booked) {
                Column(
                    page.verticalScroll(rememberScrollState())
                        .heightIn(min = if (constraints.hasBoundedHeight) maxHeight else 0.dp)
                        .padding(horizontal = side)
                        .padding(top = if (compact) 4.dp else 12.dp, bottom = if (compact) 12.dp else 28.dp)
                ) {
                    DetailHeader(washer, compact, back)
                    if (booked) {
                        Receipt(cycle, compact) { reserved = reserved.filterNot { it == washer.id }.toIntArray() }
                    } else {
                        Picker(
                            cycle, compact,
                            onChoose = { if (washer.id == 2) second = it else third = it },
                            onBook = { if (washer.id !in reserved) reserved += washer.id }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Label(
    value: String,
    style: TextStyle = body,
    color: Color = Ink.text,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start
) {
    BasicText(value, modifier, style = style.copy(color = color, textAlign = align))
}

@Composable
private fun Head(value: String, modifier: Modifier = Modifier) {
    Label(value, title, modifier = modifier.semantics { heading() })
}

@Composable
private fun Rule() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Ink.divider))
}

@Composable
private fun Gap(height: Int) {
    Spacer(Modifier.height(height.dp))
}

@Composable
private fun SurfaceControl(
    modifier: Modifier,
    shape: Shape,
    fill: Color,
    onClick: () -> Unit,
    edge: Color? = null,
    selected: Boolean? = null,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val interaction = if (selected == null) {
        Modifier.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
    } else {
        Modifier.selectable(
            selected, interactionSource = source, indication = null,
            role = Role.RadioButton, onClick = onClick
        )
    }
    val outline = when {
        focused -> Modifier.border(3.dp, if (fill == Ink.mint) Ink.onMint else Ink.focus, shape)
        edge != null -> Modifier.border(1.dp, edge, shape)
        else -> Modifier
    }
    val pressed = if (fill == Ink.mint) Color(0xFF40BEB8) else Color(0xFF315154)
    Box(
        modifier.clip(shape).background(if (down) pressed else fill).then(outline).then(interaction),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun Arrow(back: Boolean, color: Color = if (back) Ink.text else Ink.mint) {
    Canvas(Modifier.size(24.dp)) {
        val reverse = back != (layoutDirection == LayoutDirection.Rtl)
        fun at(x: Float, y: Float) = Offset(size.width * (if (reverse) 24f - x else x) / 24f, size.height * y / 24f)
        val end = at(20f, 12f)
        val stroke = 2.dp.toPx()
        drawLine(color, at(4f, 12f), end, stroke, StrokeCap.Round)
        drawLine(color, at(13f, 5f), end, stroke, StrokeCap.Round)
        drawLine(color, at(13f, 19f), end, stroke, StrokeCap.Round)
    }
}

@Composable
private fun Check(small: Boolean) {
    val color = if (small) Ink.mint else Ink.onMint
    Box(
        Modifier.size(if (small) 16.dp else 48.dp)
            .background(if (small) Ink.onMint else Ink.mint, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(if (small) 11.dp else 24.dp)) {
            val join = Offset(size.width * .39f, size.height * .74f)
            val stroke = if (small) 1.6.dp.toPx() else 2.5.dp.toPx()
            drawLine(color, Offset(size.width * .10f, size.height * .45f), join, stroke, StrokeCap.Round)
            drawLine(color, join, Offset(size.width * .9f, size.height * .22f), stroke, StrokeCap.Round)
        }
    }
}

@Composable
private fun Clock() {
    Canvas(Modifier.size(16.dp)) {
        val pen = 1.5.dp.toPx()
        drawCircle(Ink.soft, size.minDimension / 2 - pen, style = Stroke(pen))
        drawLine(Ink.soft, center, center + Offset(0f, -3.dp.toPx()), pen, StrokeCap.Round)
        drawLine(Ink.soft, center, center + Offset(2.5.dp.toPx(), 1.5.dp.toPx()), pen, StrokeCap.Round)
    }
}

@Composable
private fun Overview(compact: Boolean, reserved: IntArray, open: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (compact) {
            Column(Modifier.weight(1f)) {
                Label("Цикл", title, Ink.mint)
                Label(address, note, Ink.soft)
            }
        } else {
            Label("Цикл", wordmark, Ink.mint)
            Canvas(Modifier.width(36.dp).height(24.dp)) {
                drawLine(
                    Ink.edge, Offset(center.x + 4.dp.toPx(), 0f),
                    Offset(center.x - 4.dp.toPx(), size.height), 2.dp.toPx(), StrokeCap.Round
                )
            }
            Label(address, body, Ink.text, Modifier.weight(1f))
        }
        Clock()
        Spacer(Modifier.width(8.dp))
        Label(time(now))
    }
    Rule()
    Gap(if (compact) 12 else 23)
    val free = available.size - reserved.size
    val total = available.size + busy.size + 1
    Head(when (free) {
        1 -> "Свободна 1 из $total"
        0 -> "Свободных машин нет"
        else -> "Свободны $free из $total"
    })
    Gap(16)
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            available.forEach { washer ->
                Machine(washer, washer.id in reserved, Modifier.fillMaxWidth()) { open(washer.id) }
            }
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            available.forEach { washer ->
                Machine(washer, washer.id in reserved, Modifier.weight(1f)) { open(washer.id) }
            }
        }
    }
    Gap(if (compact) 24 else 40)
    if (compact) {
        Head("Стирают")
        Label("Время освобождения", note, Ink.soft)
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Head("Стирают", Modifier.weight(1f))
            Label("Освободятся", note, Ink.soft)
        }
    }
    Gap(8)
    busy.forEachIndexed { index, washer ->
        if (index > 0) Rule()
        StatusRow(washer, compact)
    }
    Gap(32)
    Head("На обслуживании")
    Gap(8)
    StatusRow(service, compact)
    Gap(16)
}

@Composable
private fun Machine(washer: Washer, booked: Boolean, modifier: Modifier, open: () -> Unit) {
    val foreground = if (booked) Ink.onMint else Ink.text
    SurfaceControl(
        modifier.then(if (washer.id == 2) Modifier.testTag("open") else Modifier).heightIn(min = 136.dp),
        tile, if (booked) Ink.mint else Ink.tint, open,
        edge = if (booked) null else Ink.edge
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(Modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                Label(washer.label, number, foreground, Modifier.weight(1f))
                Arrow(false, if (booked) Ink.onMint else Ink.mint)
            }
            Label(washer.load, note, if (booked) Ink.onMint else Ink.soft, Modifier.heightIn(min = 20.dp))
            Gap(4)
            if (booked) {
                Row(Modifier.heightIn(min = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Check(small = true)
                    Spacer(Modifier.width(6.dp))
                    Label("Ваша бронь", note.copy(fontWeight = FontWeight.Medium), Ink.onMint)
                }
                Label("до $deadline", title, Ink.onMint, Modifier.heightIn(min = 32.dp))
            } else {
                Row(Modifier.heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).background(Ink.mint, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Label("Свободна", body, Ink.mint)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(washer: Washer, compact: Boolean) {
    val until = washer.until
    val wait = until?.let { "через ${it - now}\u00a0мин" }
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 68.dp else 80.dp)
            .semantics(mergeDescendants = true) {
                stateDescription = if (washer == service) "На обслуживании" else "Стирает"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (compact) {
            Column(Modifier.weight(1f)) {
                Label(washer.label)
                Label(washer.load, note, Ink.soft)
            }
            if (until != null && wait != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Label(time(until), title)
                    Label(wait, note, Ink.soft)
                }
            }
        } else {
            Label(washer.label, body, modifier = Modifier.width(84.dp))
            Label(washer.load, body, Ink.soft, Modifier.weight(1f))
            if (until != null && wait != null) {
                Label(wait, body, Ink.soft)
                Label(time(until), title, Ink.text, Modifier.width(100.dp), TextAlign.End)
            }
        }
    }
}

@Composable
private fun DetailHeader(washer: Washer, compact: Boolean, back: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 56.dp else 72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SurfaceControl(
            Modifier.testTag("back").size(48.dp).semantics { contentDescription = "Назад" },
            CircleShape, Ink.surface, back
        ) { Arrow(true) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Label("Машина ${washer.label}", if (compact) body else title)
            Label("$address  ·  ${washer.load}", note, Ink.soft)
        }
    }
}

@Composable
private fun ColumnScope.Picker(
    cycle: Cycle,
    compact: Boolean,
    onChoose: (Cycle) -> Unit,
    onBook: () -> Unit
) {
    Gap(if (compact) 12 else 36)
    Head("Программа стирки")
    Gap(if (compact) 4 else 12)
    Label("Окончание при старте сейчас", note, Ink.soft)
    Gap(if (compact) 8 else 16)
    Column(
        Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
    ) {
        Cycle.entries.forEach { item ->
            val selected = item == cycle
            val tag = if (item == Cycle.Cotton) Modifier.testTag("cotton") else Modifier
            SurfaceControl(
                tag.fillMaxWidth().heightIn(min = if (compact) 84.dp else 96.dp), control,
                if (selected) Ink.tint else Ink.surface,
                onClick = { onChoose(item) },
                edge = if (selected) Ink.mint else null, selected = selected
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = if (compact) 6.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(20.dp).border(2.dp, if (selected) Ink.mint else Ink.soft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) Box(Modifier.size(10.dp).background(Ink.mint, CircleShape))
                        }
                    }
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Label(item.label)
                        Gap(if (compact) 0 else 6)
                        Label(item.info, note, Ink.soft)
                        if (compact) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Label(item.price, body, if (selected) Ink.mint else Ink.text, Modifier.weight(1f))
                                Label("до ${item.end}", note)
                            }
                        }
                    }
                    if (!compact) {
                        Column(Modifier.width(120.dp).padding(end = 16.dp), horizontalAlignment = Alignment.End) {
                            Label(item.price, body, if (selected) Ink.mint else Ink.text)
                            Gap(6)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Clock()
                                Spacer(Modifier.width(6.dp))
                                Label(item.end, note, Ink.soft)
                            }
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.weight(1f))
    Gap(if (compact) 12 else 24)
    if (!compact) {
        Rule()
        Gap(20)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Стоимость стирки", body, modifier = Modifier.weight(1f))
            Label(cycle.price, title)
        }
        Gap(8)
    }
    Label("При бронировании деньги не списываются", note, Ink.soft,
        Modifier.fillMaxWidth(), if (compact) TextAlign.Center else TextAlign.Start)
    Gap(if (compact) 8 else 20)
    SurfaceControl(Modifier.testTag("action").fillMaxWidth().heightIn(min = 56.dp), control, Ink.mint, onBook) {
        Label("Забронировать на $hold минут", body, Ink.onMint, Modifier.padding(8.dp), TextAlign.Center)
    }
}

@Composable
private fun Receipt(cycle: Cycle, compact: Boolean, cancel: () -> Unit) {
    Gap(if (compact) 12 else 48)
    Check(small = false)
    Gap(if (compact) 8 else 16)
    Head("Машина забронирована", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    Gap(if (compact) 4 else 8)
    Label("Бронь до\u00a0$deadline", number, Ink.mint)
    Gap(if (compact) 12 else 36)
    Rule()
    Gap(if (compact) 12 else 20)
    if (!compact) {
        Label("Программа", note, Ink.soft)
        Gap(4)
    }
    Label(cycle.label)
    Label(cycle.info, note, Ink.soft)
    Gap(if (compact) 12 else 20)
    Rule()
    Gap(if (compact) 12 else 20)
    if (compact) {
        Label("Окончание при старте сейчас", note, Ink.soft)
        Label(cycle.end)
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Окончание при старте сейчас", body, modifier = Modifier.weight(1f))
            Label(cycle.end, title)
        }
    }
    Gap(if (compact) 8 else 16)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label("Стоимость стирки", body, modifier = Modifier.weight(1f))
        Label(cycle.price, title)
    }
    Gap(if (compact) 4 else 8)
    Label("Деньги не списаны", note, Ink.soft)
    Gap(if (compact) 16 else 36)
    SurfaceControl(
        Modifier.testTag("cancel").fillMaxWidth().heightIn(min = 56.dp),
        control, Ink.surface, cancel, edge = Ink.soft
    ) {
        Label("Отменить бронь", body, modifier = Modifier.padding(8.dp), align = TextAlign.Center)
    }
}
