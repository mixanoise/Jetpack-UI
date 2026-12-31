package lab.round.homeb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private class Ink(dark: Boolean) {
    val base = if (dark) Color(0xFF171716) else Color(0xFFF5F3EE)
    val panel = if (dark) Color(0xFF252523) else Color.White
    val raised = if (dark) Color(0xFF373734) else Color(0xFFECE9E2)
    val rule = if (dark) Color(0xFF45443F) else Color(0xFFD4D0C8)
    val title = if (dark) Color(0xFFF8F6F0) else Color(0xFF241F19)
    val body = if (dark) Color(0xFFBEBBB3) else Color(0xFF625F58)
    val accent = if (dark) Color(0xFFFFC16B) else Color(0xFF8A4706)
    val illuminated = if (dark) Color(0xFF382E22) else Color(0xFFFFEDD4)
    val rim = if (dark) Color(0xFF85603A) else Color(0xFFD69448)
    val switchOff = if (dark) Color(0xFF55554F) else Color(0xFF898880)
    val amber = Color(0xFFFFBD62)
    val onAmber = Color(0xFF39230C)
}

private val LocalInk = staticCompositionLocalOf { Ink(true) }
private val panelShape = RoundedCornerShape(22.dp)
private val medium = FontWeight.Medium
private val strong = FontWeight.SemiBold

private enum class Mark {
    Home, Back, More, Thermometer, Drop, Power, Minus, Plus,
    Pendant, Floor, Shelf, Wall, Ceiling
}

private data class Light(
    val name: String, val type: String, val mark: Mark,
    val isOn: Boolean, val level: Int, val kelvin: Int
)

private data class Room(
    val name: String, val location: String, val degrees: String, val humidity: Int, val ids: List<Int>
)

private val lights = listOf(
    Light("Над столом", "Подвесной светильник", Mark.Pendant, false, 70, 3000),
    Light("Торшер", "Напольный светильник", Mark.Floor, true, 35, 2700),
    Light("Подсветка полок", "Светодиодная лента", Mark.Shelf, false, 55, 3000),
    Light("Бра у дивана", "Настенный светильник", Mark.Wall, false, 40, 2700),
    Light("Основной свет", "Потолочный светильник", Mark.Ceiling, false, 90, 4000),
    Light("Рабочая зона", "Светодиодная лента", Mark.Shelf, true, 80, 4200),
    Light("Над островом", "Подвесной светильник", Mark.Pendant, false, 60, 3200),
    Light("Основной свет", "Потолочный светильник", Mark.Ceiling, false, 65, 3000),
    Light("Бра слева", "Настенный светильник", Mark.Wall, false, 25, 2400),
    Light("Бра справа", "Настенный светильник", Mark.Wall, false, 25, 2400),
    Light("Гардероб", "Светодиодная лента", Mark.Shelf, false, 85, 4000)
)
private val rooms = listOf(
    Room("Гостиная", "в гостиной", "22,5", 46, listOf(0, 1, 2, 3)),
    Room("Кухня", "на кухне", "23,0", 51, listOf(4, 5, 6)),
    Room("Спальня", "в спальне", "20,5", 43, listOf(7, 8, 9, 10))
)

@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    val ink = remember(dark) { Ink(dark) }
    var roomId by rememberSaveable { mutableIntStateOf(0) }
    var detail by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var power by rememberSaveable {
        mutableStateOf(BooleanArray(lights.size) { if (it == 0) initialActive else lights[it].isOn })
    }
    var levels by rememberSaveable { mutableStateOf(IntArray(lights.size) { lights[it].level }) }
    var warmth by rememberSaveable { mutableStateOf(IntArray(lights.size) { lights[it].kelvin }) }
    val overviewScroll = rememberScrollState()
    val room = rooms[roomId]
    val id = detail
    val up = { detail = -1 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = id >= 0, onBack = up)
    }
    CompositionLocalProvider(LocalInk provides ink) {
        Box(modifier.fillMaxSize().background(ink.base), contentAlignment = Alignment.TopCenter) {
            val page = Modifier.widthIn(max = 560.dp).fillMaxSize()
            if (id == -1) {
                Overview(
                    page, overviewScroll, room, power, levels,
                    select = { roomId = it },
                    open = { detail = it },
                    toggle = { key -> power = power.copyOf().also { it[key] = !it[key] } },
                    setRoom = { value ->
                        power = power.copyOf().also { copy -> room.ids.forEach { copy[it] = value } }
                    }
                )
            } else {
                Controls(
                    page, room.name, lights[id], power[id], levels[id], warmth[id],
                    up = up,
                    toggle = { power = power.copyOf().also { it[id] = !it[id] } },
                    setLevel = { n -> levels = levels.copyOf().also { it[id] = n } },
                    setWarmth = { n -> warmth = warmth.copyOf().also { it[id] = n } }
                )
            }
        }
    }
}

@Composable
private fun Label(
    text: String, size: Int, color: Color = LocalInk.current.title,
    weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier,
    center: Boolean = false
) {
    BasicText(
        text, modifier,
        style = TextStyle(
            color = color, fontSize = size.sp, fontWeight = weight,
            lineHeight = (size + if (size >= 24) 9 else 6).sp,
            letterSpacing = when {
                size >= 30 -> (-0.8).sp
                size >= 17 -> (-0.25).sp
                else -> 0.sp
            },
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            fontFeatureSettings = "tnum"
        )
    )
}

@Composable
private fun Overview(
    page: Modifier, scroll: ScrollState, room: Room, power: BooleanArray, levels: IntArray,
    select: (Int) -> Unit, open: (Int) -> Unit, toggle: (Int) -> Unit, setRoom: (Boolean) -> Unit
) {
    val ink = LocalInk.current
    val count = room.ids.count { power[it] }
    Column(page.verticalScroll(scroll).padding(horizontal = 20.dp).padding(top = 28.dp, bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Symbol(Mark.Home, ink.accent, 30)
            Spacer(Modifier.width(12.dp))
            Label("Квартира", 34, weight = strong, modifier = Modifier.semantics { heading() })
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().selectableGroup().drawBehind {
            drawRect(ink.rule, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
        }) {
            rooms.forEachIndexed { index, option ->
                val active = room == option
                Box(
                    Modifier.weight(1f).heightIn(min = 56.dp)
                        .selectable(active, role = Role.Tab, onClick = { select(index) })
                        .drawBehind {
                            if (active) {
                                val h = 3.dp.toPx()
                                drawRoundRect(ink.accent, Offset(0f, size.height - h), Size(size.width, h),
                                    androidx.compose.ui.geometry.CornerRadius(h / 2))
                            }
                        }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Label(option.name, 17, if (active) ink.accent else ink.body,
                        if (active) strong else medium, center = true)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier.fillMaxWidth().background(ink.panel, panelShape).padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Climate(Modifier.weight(1f), Mark.Thermometer, "Температура", "${room.degrees} °C")
            Spacer(Modifier.size(1.dp, 56.dp).background(ink.rule))
            Climate(Modifier.weight(1f), Mark.Drop, "Влажность", "${room.humidity} %")
        }
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Освещение", 24, weight = strong, modifier = Modifier.weight(1f).semantics { heading() })
            Label("Включено $count из ${room.ids.size}", 15, if (count > 0) ink.accent else ink.body, medium)
        }
        Spacer(Modifier.height(16.dp))
        room.ids.chunked(2).forEachIndexed { index, pair ->
            if (index > 0) Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                pair.forEach { id ->
                    androidx.compose.runtime.key(id) {
                        val tag = if (id == 0) Modifier.testTag("open") else Modifier
                        Device(Modifier.weight(1f).fillMaxHeight().then(tag), lights[id], power[id], levels[id],
                            open = { open(id) }, toggle = { toggle(id) })
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(CircleShape)
                .border(1.dp, ink.rule, CircleShape)
                .clickable(role = Role.Button, onClick = { setRoom(count == 0) })
                .padding(12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Symbol(Mark.Power, ink.title, 21)
            Spacer(Modifier.width(10.dp))
            val verb = if (count == 0) "Включить" else "Выключить"
            Label("$verb свет ${room.location}", 16, weight = medium, center = true)
        }
    }
}

@Composable
private fun Climate(modifier: Modifier, mark: Mark, name: String, value: String) {
    val ink = LocalInk.current
    Column(modifier.semantics(mergeDescendants = true) {}.padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Symbol(mark, ink.body, 19)
            Spacer(Modifier.width(6.dp))
            Label(name, 14, ink.body, medium)
        }
        Spacer(Modifier.height(7.dp))
        Label(value, 31, weight = medium)
    }
}

@Composable
private fun Device(
    modifier: Modifier, light: Light, on: Boolean, level: Int,
    open: () -> Unit, toggle: () -> Unit
) {
    val ink = LocalInk.current
    val color = if (on) ink.accent else ink.body
    Column(
        modifier.heightIn(min = 184.dp).clip(panelShape)
            .background(if (on) ink.illuminated else ink.panel)
            .drawBehind {
                if (on) drawRect(Brush.radialGradient(
                    listOf(ink.amber.copy(alpha = 0.17f), ink.amber.copy(alpha = 0f)),
                    Offset(34.dp.toPx(), 35.dp.toPx()), size.width * 0.83f
                ))
            }
            .then(if (on) Modifier.border(1.dp, ink.rim, panelShape) else Modifier)
            .clickable(role = Role.Button, onClickLabel = "Настроить", onClick = open)
            .padding(start = 16.dp, end = 12.dp, top = 11.dp, bottom = 17.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Symbol(light.mark, if (on) ink.accent else ink.title, 34)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(54.dp, 48.dp).clip(CircleShape)
                    .toggleable(value = on, role = Role.Switch, onValueChange = { toggle() })
                    .semantics { contentDescription = light.name },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(46.dp, 28.dp).background(if (on) ink.amber else ink.switchOff, CircleShape)
                    .padding(4.dp), contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
                    Spacer(Modifier.size(20.dp).background(if (on) ink.onAmber else Color.White, CircleShape))
                }
            }
        }
        Column(Modifier.padding(top = 18.dp)) {
            Label(light.name, 17, weight = strong)
            Spacer(Modifier.height(5.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(if (on) "Включено · $level %" else "Выключено", 14, color, medium, Modifier.weight(1f))
                Symbol(Mark.More, color, 18)
            }
        }
    }
}

@Composable
private fun Controls(
    page: Modifier, room: String, light: Light, on: Boolean, level: Int, kelvin: Int,
    up: () -> Unit, toggle: () -> Unit, setLevel: (Int) -> Unit, setWarmth: (Int) -> Unit
) {
    val ink = LocalInk.current
    Column(page.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 24.dp)) {
        Row(
            Modifier.testTag("back").heightIn(min = 48.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "Назад", onClick = up)
                .padding(end = 14.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Symbol(Mark.Back, ink.accent, 24)
            Spacer(Modifier.width(8.dp))
            Label(room, 17, ink.accent, medium)
        }
        Spacer(Modifier.height(18.dp))
        Label(light.name, 34, weight = strong, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(3.dp))
        Label(light.type, 16, ink.body)
        Box(
            Modifier.fillMaxWidth().heightIn(min = 282.dp).drawBehind {
                if (on) drawRect(Brush.radialGradient(
                    listOf(ink.amber.copy(alpha = 0.38f), ink.amber.copy(alpha = 0f)),
                    radius = size.minDimension / 2f
                ))
            }, contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.border(1.dp, if (on) ink.rim else ink.rule, CircleShape).padding(10.dp)
            ) {
                Column(
                    Modifier.testTag("action").sizeIn(minWidth = 174.dp, minHeight = 174.dp)
                        .clip(CircleShape).background(if (on) ink.amber else ink.panel)
                        .toggleable(on, role = Role.Switch, onValueChange = { toggle() })
                        .semantics {
                            stateDescription = if (on) "Включено" else "Выключено"
                            contentDescription = if (on) "Выключить" else "Включить"
                        }.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val foreground = if (on) ink.onAmber else ink.accent
                    Symbol(Mark.Power, foreground, 50)
                    Spacer(Modifier.height(12.dp))
                    Label(if (on) "Включено" else "Включить", 18, foreground, strong, center = true)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Setting("Яркость", level, 1, 100, 1, "%", "1 %", "100 %", setLevel)
        Spacer(Modifier.height(16.dp))
        Setting("Температура", kelvin, 2200, 6500, 100, "К", "Тёплый · 2200 К", "6500 К · Холодный", setWarmth)
    }
}

@Composable
private fun Setting(
    name: String, value: Int, low: Int, high: Int, step: Int, unit: String,
    start: String, end: String, change: (Int) -> Unit
) {
    val ink = LocalInk.current
    val formatted = "$value $unit"
    Column(Modifier.fillMaxWidth().background(ink.panel, panelShape).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(name, 18, weight = strong, modifier = Modifier.weight(1f))
            Nudge(false, value > low, name) { change((value - step).coerceAtLeast(low)) }
            Label(formatted, 21, ink.accent, medium, Modifier.widthIn(min = 98.dp), center = true)
            Nudge(true, value < high, name) { change((value + step).coerceAtMost(high)) }
        }
        Spacer(Modifier.height(8.dp))
        val currentChange by rememberUpdatedState(change)
        val fraction = (value - low).toFloat() / (high - low)
        val intervals = (high - low) / step
        var focused by remember { mutableStateOf(false) }
        fun update(x: Float, width: Int, inset: Float) {
            val ratio = ((x - inset) / (width - 2 * inset).coerceAtLeast(1f)).coerceIn(0f, 1f)
            currentChange(low + (intervals * ratio).roundToInt() * step)
        }
        Canvas(
            Modifier.fillMaxWidth().height(60.dp)
                .semantics {
                    contentDescription = name
                    stateDescription = formatted
                    progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), low.toFloat()..high.toFloat(), intervals - 1)
                    setProgress { requested ->
                        val next = low + ((requested - low) / step).roundToInt().coerceIn(0, intervals) * step
                        if (next != value) change(next)
                        next != value
                    }
                }
                .onFocusChanged { focused = it.isFocused }
                .onKeyEvent {
                    if (it.type != KeyEventType.KeyDown) false
                    else when (it.key) {
                        Key.DirectionLeft -> { change((value - step).coerceAtLeast(low)); true }
                        Key.DirectionRight -> { change((value + step).coerceAtMost(high)); true }
                        else -> false
                    }
                }
                .focusable()
                .pointerInput(low, high, step) {
                    val inset = 19.dp.toPx()
                    detectTapGestures { update(it.x, size.width, inset) }
                }
                .pointerInput(low, high, step) {
                    val inset = 19.dp.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { update(it.x, size.width, inset) }
                    ) { pointer, _ ->
                        pointer.consume()
                        update(pointer.position.x, size.width, inset)
                    }
                }
        ) {
            val inset = 19.dp.toPx()
            val x = inset + fraction * (size.width - 2 * inset)
            val thumb = Offset(x, center.y)
            val stroke = 26.dp.toPx()
            val a = Offset(stroke / 2f, center.y)
            val b = Offset(size.width - stroke / 2f, center.y)
            if (unit == "%") {
                drawLine(ink.switchOff, a, b, stroke, StrokeCap.Round)
                drawLine(ink.amber, a, thumb, stroke, StrokeCap.Round)
            } else {
                val spectrum = Brush.horizontalGradient(listOf(
                    Color(0xFFFF9E3A), Color(0xFFFFD390), Color(0xFFFFF2D9),
                    Color(0xFFE3EBFF), Color(0xFF98BDF4)
                ))
                drawLine(spectrum, a, b, stroke, StrokeCap.Round)
            }
            drawCircle(if (focused) ink.accent else Color.Black.copy(alpha = 0.45f), inset, thumb)
            drawCircle(Color.White, 16.dp.toPx(), thumb)
            drawLine(Color(0xFF5C554B), thumb - Offset(0f, 6.dp.toPx()), thumb + Offset(0f, 6.dp.toPx()),
                2.5.dp.toPx(), StrokeCap.Round)
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Label(start, 14, ink.body)
            Label(end, 14, ink.body)
        }
    }
}

@Composable
private fun Nudge(plus: Boolean, enabled: Boolean, name: String, change: () -> Unit) {
    val ink = LocalInk.current
    Box(
        Modifier.size(48.dp).clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = change)
            .semantics { contentDescription = name + if (plus) ", увеличить" else ", уменьшить" },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(38.dp).background(ink.raised, CircleShape), contentAlignment = Alignment.Center) {
            Symbol(if (plus) Mark.Plus else Mark.Minus, if (enabled) ink.title else ink.body.copy(alpha = 0.4f), 20)
        }
    }
}

@Composable
private fun Symbol(mark: Mark, tint: Color, dpSize: Int) {
    Canvas(Modifier.size(dpSize.dp)) {
        val width = if (dpSize >= 30) 1.55f else 1.9f
        val outline = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(size.minDimension / 24f, Offset.Zero) {
            fun line(x: Float, y: Float, u: Float, v: Float) {
                drawLine(tint, Offset(x, y), Offset(u, v), width, StrokeCap.Round)
            }
            fun path(build: Path.() -> Unit) {
                drawPath(Path().apply(build), tint, style = outline)
            }
            when (mark) {
                Mark.Home -> path {
                    moveTo(3f, 10f); lineTo(12f, 2.6f); lineTo(21f, 10f)
                    lineTo(21f, 21f); lineTo(14.6f, 21f); lineTo(14.6f, 14f)
                    lineTo(9.4f, 14f); lineTo(9.4f, 21f); lineTo(3f, 21f); close()
                }
                Mark.More -> path { moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f) }
                Mark.Back -> {
                    path { moveTo(11f, 4f); lineTo(3f, 12f); lineTo(11f, 20f) }
                    line(3f, 12f, 21f, 12f)
                }
                Mark.Thermometer -> {
                    path {
                        moveTo(9f, 13f); lineTo(9f, 5f)
                        cubicTo(9f, 1f, 15f, 1f, 15f, 5f); lineTo(15f, 13f)
                        cubicTo(19f, 16f, 17f, 22f, 12f, 22f)
                        cubicTo(7f, 22f, 5f, 16f, 9f, 13f)
                    }
                    line(12f, 9f, 12f, 17f)
                    drawCircle(tint, 1.8f, Offset(12f, 17f))
                }
                Mark.Drop -> path {
                    moveTo(12f, 2f); cubicTo(10f, 5f, 4.8f, 10.8f, 4.8f, 14f)
                    cubicTo(4.8f, 24f, 19.2f, 24f, 19.2f, 14f)
                    cubicTo(19.2f, 10.8f, 14f, 5f, 12f, 2f); close()
                }
                Mark.Power -> {
                    line(12f, 2.5f, 12f, 11f)
                    drawArc(tint, -51f, 282f, false, Offset(3.2f, 3.7f), Size(17.6f, 17.6f), style = outline)
                }
                Mark.Minus, Mark.Plus -> {
                    line(5f, 12f, 19f, 12f)
                    if (mark == Mark.Plus) line(12f, 5f, 12f, 19f)
                }
                Mark.Pendant -> {
                    line(12f, 1.8f, 12f, 8f)
                    path { moveTo(3f, 16f); cubicTo(4f, 5f, 20f, 5f, 21f, 16f); close() }
                    drawArc(tint, 0f, 180f, false, Offset(9f, 13f), Size(6f, 6f), style = outline)
                }
                Mark.Floor -> {
                    path { moveTo(7f, 3f); lineTo(17f, 3f); lineTo(20f, 11f); lineTo(4f, 11f); close() }
                    line(12f, 11f, 12f, 21f); line(7f, 21f, 17f, 21f)
                    line(17f, 11f, 17f, 14f)
                }
                Mark.Shelf -> {
                    line(3f, 5f, 21f, 5f); line(3f, 19f, 21f, 19f)
                    line(5f, 8f, 19f, 8f)
                    line(7f, 11f, 5.5f, 14f); line(12f, 11f, 12f, 15f)
                    line(17f, 11f, 18.5f, 14f)
                }
                Mark.Wall -> {
                    line(4f, 8f, 4f, 21f)
                    path { moveTo(4f, 17f); lineTo(14f, 17f); lineTo(14f, 12f) }
                    path { moveTo(10f, 4f); lineTo(18f, 4f); lineTo(21f, 12f); lineTo(7f, 12f); close() }
                }
                Mark.Ceiling -> {
                    line(2f, 6f, 22f, 6f)
                    path { moveTo(4f, 6f); cubicTo(4f, 15f, 20f, 15f, 20f, 6f) }
                    line(6f, 15f, 4f, 18f); line(12f, 16f, 12f, 20f); line(18f, 15f, 20f, 18f)
                }
            }
        }
    }
}
