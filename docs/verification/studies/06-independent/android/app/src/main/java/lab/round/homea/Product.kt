package lab.round.homea

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val page = Color(0xFF171715)
private val panel = Color(0xFF262624)
private val high = Color(0xFF393936)
private val ink = Color(0xFFF9F6EF)
private val soft = Color(0xFFB9B8B1)
private val honey = Color(0xFFFFCA79)
private val brown = Color(0xFF302314)
private val edge = Color.White.copy(alpha = .065f)
private val corners = RoundedCornerShape(26.dp)
private val pill = RoundedCornerShape(50)
private val medium = FontWeight.Medium
private val bold = FontWeight.SemiBold

private enum class Mark {
    Home, Thermometer, Drop, Pendant, Floor, Strip, Wall, Spot, Desk,
    Power, Back, Right, Sun, Warm, Minus, Plus
}

private data class Lamp(
    val name: String, val kind: String, val mark: Mark,
    val brightness: Int, val kelvin: Int, val on: Boolean = false
)
private data class Room(val name: String, val degrees: String, val humidity: Int, val first: Int)
private val rooms = listOf(
    Room("Гостиная", "22,5", 46, 0),
    Room("Кухня", "23,0", 51, 4),
    Room("Спальня", "20,5", 44, 8)
)
private val lamps = listOf(
    Lamp("Над столом", "Подвесной светильник", Mark.Pendant, 70, 3000),
    Lamp("Торшер", "Напольный светильник", Mark.Floor, 35, 2700, true),
    Lamp("Подсветка полок", "Светодиодная лента", Mark.Strip, 60, 3000),
    Lamp("Бра у дивана", "Настенный светильник", Mark.Wall, 50, 2800),
    Lamp("Рабочая зона", "Подсветка столешницы", Mark.Strip, 85, 4000, true),
    Lamp("Над островом", "Подвесной светильник", Mark.Pendant, 60, 3200),
    Lamp("У окна", "Настенный светильник", Mark.Wall, 50, 3000),
    Lamp("Потолок", "Потолочные споты", Mark.Spot, 80, 3800),
    Lamp("Люстра", "Подвесной светильник", Mark.Pendant, 75, 3100),
    Lamp("У кровати", "Настольная лампа", Mark.Desk, 25, 2400),
    Lamp("У зеркала", "Настенный светильник", Mark.Wall, 80, 4000),
    Lamp("Гардероб", "Светодиодная лента", Mark.Strip, 90, 3800)
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var roomId by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var enabled by rememberSaveable {
        mutableStateOf(BooleanArray(lamps.size) { if (it == 0) initialActive else lamps[it].on })
    }
    var levels by rememberSaveable { mutableStateOf(IntArray(lamps.size) { lamps[it].brightness }) }
    var warmth by rememberSaveable { mutableStateOf(IntArray(lamps.size) { lamps[it].kelvin }) }
    val roomScroll = rememberScrollState()
    val toggle: (Int) -> Unit = { index ->
        enabled = enabled.copyOf().also { it[index] = !it[index] }
    }
    val index = selected
    val room = rooms[roomId]
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(index >= 0) { selected = -1 }
    }
    BoxWithConstraints(modifier.fillMaxSize().background(page)) {
        val height = maxHeight
        if (index < 0) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(roomScroll)
                    .heightIn(min = height).padding(horizontal = 22.dp, vertical = 30.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Mark.Home, honey, 30)
                    Spacer(Modifier.width(12.dp))
                    Label("Квартира", 33, ink, bold)
                }
                Spacer(Modifier.height(26.dp))
                Row(
                    Modifier.fillMaxWidth().height(58.dp).background(panel, pill)
                        .border(1.dp, edge, pill).padding(5.dp).selectableGroup()
                ) {
                    rooms.forEachIndexed { position, data ->
                        val current = roomId == position
                        Box(
                            Modifier.weight(1f).fillMaxHeight().clip(pill)
                                .background(if (current) Color(0xFF494843) else Color.Transparent)
                                .selectable(current, role = Role.Tab) { roomId = position },
                            contentAlignment = Alignment.Center
                        ) { Label(data.name, 16, if (current) ink else soft, medium) }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth().height(116.dp).background(panel, corners)
                        .border(1.dp, edge, corners),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Metric(Mark.Thermometer, "Температура", room.degrees + " °C")
                    Spacer(Modifier.width(1.dp).height(64.dp).background(Color.White.copy(.11f)))
                    Metric(Mark.Drop, "Влажность", "${room.humidity} %")
                }
                Spacer(Modifier.height(34.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Label("Освещение", 24, ink, bold)
                    Spacer(Modifier.weight(1f))
                    val count = (room.first until room.first + 4).count { enabled[it] }
                    Label("Включено $count из 4", 15, if (count > 0) honey else soft, medium)
                }
                Spacer(Modifier.height(16.dp))
                val tileHeight = ((height - 438.dp) / 2).coerceIn(158.dp, 224.dp)
                repeat(2) { row ->
                    if (row > 0) Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        repeat(2) { col ->
                            val id = room.first + 2 * row + col
                            Device(
                                id, enabled[id], levels[id],
                                Modifier.weight(1f).height(tileHeight),
                                { selected = id }, { toggle(id) }
                            )
                        }
                    }
                }
            }
        } else {
            Detail(
                room.name, lamps[index], enabled[index], levels[index], warmth[index],
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = height),
                back = { selected = -1 }, power = { toggle(index) },
                setLevel = { v -> levels = levels.copyOf().also { it[index] = v } },
                setWarmth = { v -> warmth = warmth.copyOf().also { it[index] = v } }
            )
        }
    }
}

@Composable
private fun Label(text: String, size: Int, color: Color, weight: FontWeight = FontWeight.Normal) {
    BasicText(text, style = TextStyle(
        color = color, fontSize = size.sp, fontWeight = weight,
        letterSpacing = (if (size >= 24) -0.65f else -.15f).sp,
        lineHeight = (size * 1.25f).sp
    ))
}

@Composable
private fun RowScope.Metric(mark: Mark, name: String, value: String) {
    Column(Modifier.weight(1f).padding(start = 21.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(mark, honey, 19)
            Spacer(Modifier.width(6.dp))
            Label(name, 15, soft, medium)
        }
        Spacer(Modifier.height(7.dp))
        Label(value, 31, ink, medium)
    }
}

@Composable
private fun Device(
    id: Int, on: Boolean, level: Int, modifier: Modifier,
    open: () -> Unit, toggle: () -> Unit
) {
    val lamp = lamps[id]
    val fg = if (on) brown else ink
    val hint = if (on) Color(0xFF62411C) else soft
    val surface = if (on) listOf(Color(0xFFFFD995), Color(0xFFF5B960))
        else listOf(Color(0xFF2D2D2A), Color(0xFF262624))
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    Column(
        modifier.then(if (id == 0) Modifier.testTag("open") else Modifier)
            .clip(corners).background(Brush.linearGradient(surface))
            .border(1.dp, edge, corners)
            .background(if (down) Color.Black.copy(.12f) else Color.Transparent)
            .clickable(source, null, onClickLabel = "Настроить светильник", role = Role.Button, onClick = open)
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(50.dp).background(fg.copy(alpha = .08f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(lamp.mark, fg, 29) }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(50.dp).semantics { contentDescription = lamp.name }
                    .toggleable(on, role = Role.Switch) { toggle() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(46.dp, 28.dp)
                        .background(if (on) brown else Color(0xFF555552), pill).padding(4.dp),
                    contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Spacer(Modifier.size(20.dp).background(if (on) honey else ink, CircleShape))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Label(lamp.name, 17, fg, bold)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(if (on) "Яркость $level %" else "Выключено", 15, hint, medium)
            Spacer(Modifier.weight(1f))
            Icon(Mark.Right, hint, 19)
        }
    }
}

@Composable
private fun Detail(
    room: String, lamp: Lamp, on: Boolean, level: Int, kelvin: Int, modifier: Modifier,
    back: () -> Unit, power: () -> Unit, setLevel: (Int) -> Unit, setWarmth: (Int) -> Unit
) {
    val tint = if (on) Color(0xFF382A1C) else Color(0xFF21211E)
    Column(
        modifier.background(Brush.verticalGradient(0f to tint, .39f to page, 1f to page))
            .padding(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.testTag("back").height(50.dp).clip(pill)
                        .clickable(role = Role.Button, onClickLabel = "Назад", onClick = back)
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Mark.Back, ink, 25)
                    Spacer(Modifier.width(10.dp))
                    Label(room, 17, ink, medium)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.background(if (on) honey.copy(.15f) else high, pill)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val status = if (on) honey else soft
                    Spacer(Modifier.size(8.dp).background(status, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Label(if (on) "Включено" else "Выключено", 15, status, medium)
                }
            }
            Spacer(Modifier.height(32.dp))
            Label(lamp.name, 35, ink, bold)
            Spacer(Modifier.height(4.dp))
            Label(lamp.kind, 17, soft)
            Spacer(Modifier.height(28.dp))
        }
        Column {
            Setting("Яркость", Mark.Sun, level, "%", 1, 100, 1, setLevel)
            Spacer(Modifier.height(16.dp))
            Setting("Температура света", Mark.Warm, kelvin, "К", 2000, 6500, 100, setWarmth)
        }
        Column {
            Spacer(Modifier.height(24.dp))
            val source = remember { MutableInteractionSource() }
            val pressed by source.collectIsPressedAsState()
            Row(
                Modifier.testTag("action").fillMaxWidth().height(68.dp).clip(pill)
                    .background(if (pressed) Color(0xFFE7AC52) else honey)
                    .clickable(source, null, role = Role.Button, onClick = power),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Mark.Power, brown, 25)
                Spacer(Modifier.width(10.dp))
                Label(if (on) "Выключить" else "Включить", 19, brown, bold)
            }
        }
    }
}

@Composable
private fun Setting(
    title: String, symbol: Mark, value: Int, unit: String,
    min: Int, max: Int, step: Int, change: (Int) -> Unit
) {
    val light = symbol == Mark.Sun
    val parameter = if (light) "яркость" else "температуру света"
    Column(
        Modifier.fillMaxWidth().background(panel, corners).border(1.dp, edge, corners)
            .padding(horizontal = 21.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(symbol, honey, 23)
            Spacer(Modifier.width(10.dp))
            Label(title, 18, ink, medium)
        }
        Spacer(Modifier.height(23.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StepButton(false, parameter, value > min) { change((value - step).coerceAtLeast(min)) }
            Spacer(Modifier.weight(1f))
            Label("$value $unit", 40, ink, medium)
            Spacer(Modifier.weight(1f))
            StepButton(true, parameter, value < max) { change((value + step).coerceAtMost(max)) }
        }
        Spacer(Modifier.height(22.dp))
        LightSlider(title, value, unit, min, max, step, light, change)
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth()) {
            Label(if (light) "1 %" else "Тёплый · 2000 К", 14, soft)
            Spacer(Modifier.weight(1f))
            Label(if (light) "100 %" else "6500 К · Холодный", 14, soft)
        }
    }
}

@Composable
private fun StepButton(increase: Boolean, setting: String, enabled: Boolean, perform: () -> Unit) {
    val name = if (increase) "Увеличить" else "Уменьшить"
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        Modifier.size(50.dp).clip(CircleShape)
            .background(if (pressed) Color(0xFF585854) else high)
            .semantics { contentDescription = "$name $setting" }
            .clickable(source, null, enabled = enabled, role = Role.Button, onClick = perform),
        contentAlignment = Alignment.Center
    ) {
        Icon(if (increase) Mark.Plus else Mark.Minus, if (enabled) ink else soft.copy(.35f), 25)
    }
}

@Composable
private fun LightSlider(
    title: String, value: Int, unit: String, min: Int, max: Int, step: Int,
    brightness: Boolean, change: (Int) -> Unit
) {
    val fraction = (value - min).toFloat() / (max - min)
    val steps = (max - min) / step
    val latestChange by rememberUpdatedState(change)
    val latestValue by rememberUpdatedState(value)
    val radius = 20.dp
    fun select(x: Float, width: Int, margin: Float) {
        val ratio = ((x - margin) / (width - margin * 2).coerceAtLeast(1f)).coerceIn(0f, 1f)
        val target = min + (ratio * steps).roundToInt() * step
        if (target != latestValue) latestChange(target)
    }
    Canvas(
        Modifier.fillMaxWidth().height(59.dp)
            .semantics {
                contentDescription = title
                stateDescription = "$value $unit"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    value.toFloat(), min.toFloat()..max.toFloat(), steps - 1
                )
                setProgress { requested ->
                    val target = min + ((requested - min) / step).roundToInt().coerceIn(0, steps) * step
                    if (target != value) change(target)
                    target != value
                }
            }
            .pointerInput(min, max, step) {
                detectTapGestures { p -> select(p.x, size.width, radius.toPx()) }
            }
            .pointerInput(min, max, step) {
                detectHorizontalDragGestures(
                    onDragStart = { select(it.x, size.width, radius.toPx()) }
                ) { motion, _ ->
                    motion.consume()
                    select(motion.position.x, size.width, radius.toPx())
                }
            }
    ) {
        val r = radius.toPx()
        val centerY = size.height / 2f
        val centerX = r + fraction * (size.width - 2 * r)
        val track = if (brightness) listOf(
            Color(0xFF58432C), Color(0xFFC58840), Color(0xFFFFC570), Color(0xFFFFEFBD)
        ) else listOf(
            Color(0xFFFF9237), Color(0xFFFFCA76), Color(0xFFFFE5BD),
            Color(0xFFF3F0E6), Color(0xFFB5D6FF)
        )
        drawLine(
            Brush.horizontalGradient(track), Offset(r, centerY), Offset(size.width - r, centerY),
            strokeWidth = 2 * r, cap = StrokeCap.Round
        )
        val thumb = Offset(centerX, centerY)
        drawCircle(Color.Black.copy(.20f), r + 3.dp.toPx(), thumb)
        drawCircle(Color.White, r + 1.dp.toPx(), thumb)
        drawCircle(page, r - 3.dp.toPx(), thumb)
        drawLine(
            ink, Offset(centerX, centerY - 6.dp.toPx()), Offset(centerX, centerY + 6.dp.toPx()),
            strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
        )
    }
}

@Composable
private fun Icon(mark: Mark, color: Color, side: Int) {
    Canvas(Modifier.size(side.dp)) {
        val u = size.minDimension / 24f
        val width = u * if (side < 26) 1.9f else 1.65f
        val outline = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun point(x: Number, y: Number) = Offset(x.toFloat() * u, y.toFloat() * u)
        fun line(x: Number, y: Number, toX: Number, toY: Number) {
            drawLine(color, point(x, y), point(toX, toY), width, StrokeCap.Round)
        }
        fun arc(x: Float, y: Float, diameter: Float, start: Float, sweep: Float) {
            drawArc(
                color, start, sweep, false, point(x, y),
                Size(diameter * u, diameter * u), style = outline
            )
        }
        fun ring(x: Number, y: Number, r: Float) {
            drawCircle(color, r * u, point(x, y), style = outline)
        }
        fun shade(top: Int, bottom: Int) {
            line(8, top, 16, top)
            line(8, top, 5, bottom)
            line(16, top, 19, bottom)
            line(5, bottom, 19, bottom)
        }
        when (mark) {
            Mark.Home -> {
                drawPath(Path().apply {
                    moveTo(3 * u, 10 * u)
                    lineTo(12 * u, 2.8f * u)
                    lineTo(21 * u, 10 * u)
                    lineTo(21 * u, 19.2f * u)
                    quadraticTo(21 * u, 21 * u, 19 * u, 21 * u)
                    lineTo(5 * u, 21 * u)
                    quadraticTo(3 * u, 21 * u, 3 * u, 19.2f * u)
                    close()
                }, color, style = outline)
                line(9.5f, 16.5f, 14.5f, 16.5f)
            }
            Mark.Thermometer -> {
                arc(9f, 2f, 6f, 180f, 180f)
                line(9, 5, 9, 13)
                line(15, 5, 15, 13)
                arc(7f, 12f, 10f, -53f, 286f)
                line(12, 10, 12, 17)
                drawCircle(color, 1.65f * u, point(12, 17))
            }
            Mark.Drop -> {
                drawPath(Path().apply {
                    moveTo(12 * u, 2 * u)
                    cubicTo(10 * u, 5 * u, 4.5f * u, 11 * u, 4.5f * u, 14.5f * u)
                    cubicTo(4.5f * u, 24 * u, 19.5f * u, 24 * u, 19.5f * u, 14.5f * u)
                    cubicTo(19.5f * u, 11 * u, 14 * u, 5 * u, 12 * u, 2 * u)
                    close()
                }, color, style = outline)
                arc(8f, 11f, 7f, 110f, 65f)
            }
            Mark.Pendant -> {
                line(12, 2, 12, 7)
                arc(3f, 7f, 18f, 180f, 180f)
                line(3, 16, 21, 16)
                arc(8.5f, 12.5f, 7f, 0f, 180f)
            }
            Mark.Floor -> {
                shade(3, 11)
                line(12, 11, 12, 21)
                line(8, 21, 16, 21)
                line(16, 11, 16, 14)
            }
            Mark.Strip -> {
                line(4, 6, 20, 6)
                line(4, 10, 20, 10)
                line(4, 6, 4, 10)
                line(20, 6, 20, 10)
                line(7, 14, 5, 17)
                line(12, 14, 12, 18)
                line(17, 14, 19, 17)
            }
            Mark.Wall -> {
                line(4, 10, 4, 21)
                line(4, 16, 8, 16)
                line(8, 16, 14, 10)
                line(11, 7, 16, 3)
                line(16, 3, 21, 8)
                line(21, 8, 17, 13)
                line(11, 7, 17, 13)
                line(17, 17, 17, 20)
                line(20, 15, 22, 17)
            }
            Mark.Spot -> {
                line(3, 4, 21, 4)
                line(7, 4, 7, 14)
                line(17, 4, 17, 14)
                line(7, 14, 17, 14)
                line(9, 18, 8, 21)
                line(15, 18, 16, 21)
            }
            Mark.Desk -> {
                shade(4, 13)
                line(12, 13, 12, 20)
                line(7, 20, 17, 20)
            }
            Mark.Sun -> {
                ring(12, 12, 4.5f)
                repeat(8) {
                    val angle = PI * it / 4
                    val x = cos(angle).toFloat()
                    val y = sin(angle).toFloat()
                    line(12 + 8 * x, 12 + 8 * y, 12 + 10.5f * x, 12 + 10.5f * y)
                }
            }
            Mark.Warm -> {
                ring(12, 12, 9.25f)
                drawArc(color, 90f, 180f, true, point(3, 3), Size(18 * u, 18 * u))
            }
            Mark.Power -> {
                arc(3f, 3.8f, 18f, -48f, 276f)
                line(12, 2, 12, 12)
            }
            Mark.Back -> {
                line(4, 12, 20, 12)
                line(4, 12, 11, 5)
                line(4, 12, 11, 19)
            }
            Mark.Right -> {
                line(9, 6, 15, 12)
                line(9, 18, 15, 12)
            }
            Mark.Plus, Mark.Minus -> {
                line(5, 12, 19, 12)
                if (mark == Mark.Plus) line(12, 5, 12, 19)
            }
        }
    }
}
