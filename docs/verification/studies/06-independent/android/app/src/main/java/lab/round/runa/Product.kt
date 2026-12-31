package lab.round.runa

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

private val Night = Color(0xFF090F1C)
private val Panel = Color(0xFF151F31)
private val Edge = Color(0xFF2B394F)
private val Ink = Color(0xFFF5F8FF)
private val Quiet = Color(0xFFA7B6CD)
private val Lime = Color(0xFFC2F958)
private val Blue = Color(0xFF81AAFF)
private val Round = RoundedCornerShape(21.dp)

private const val All = "Все типы"
private const val Unknown = "Без типа"
private const val Tempo = "Темповая"
private const val Easy = "Лёгкая"
private const val Interval = "Интервальная"
private val types = listOf(All, Easy, Interval, Tempo, Unknown)

private data class Run(
    val place: String, val date: String, val kind: String,
    val distance: String, val time: String, val pace: String
)

private val week = listOf(
    Run("Набережная", "14 июня · 08:15", Unknown, "5,00", "25:30", "5:06"),
    Run("Парк", "11 июня", Easy, "7,00", "42:00", "6:00"),
    Run("Стадион", "9 июня", Interval, "6,00", "31:00", "5:10")
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedRun by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var tempo by rememberSaveable { mutableStateOf(initialActive) }
    var filter by rememberSaveable { mutableStateOf(All) }
    val runs = week.mapIndexed { i, run -> if (i == 0 && tempo) run.copy(kind = Tempo) else run }
    val scroll = rememberScrollState()
    val close = { selectedRun = -1 }
    BackHandler(enabled = selectedRun >= 0, onBack = close)
    Box(modifier.fillMaxSize().background(Night)) {
        if (selectedRun == -1) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Masthead()
                Gap(20)
                WeekSummary()
                Gap(18)
                Row(
                    Modifier.fillMaxWidth().height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Label("Журнал", 25, 32, 700, tracking = -0.7f)
                    FilterMenu(filter) { filter = it }
                }
                Gap(12)
                val visible = runs.indices.filter { filter == All || runs[it].kind == filter }
                visible.forEachIndexed { position, i ->
                    if (position > 0) Gap(12)
                    RunCard(runs[i], if (i == 0) Modifier.testTag("open") else Modifier) {
                        selectedRun = i
                    }
                }
                if (visible.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().background(Panel, Round).padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Label("За неделю таких пробежек нет", 16, 23, 500)
                        Gap(8)
                        Box(
                            Modifier.height(48.dp).clip(CircleShape)
                                .clickable(role = Role.Button) { filter = All }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) { Label("Сбросить фильтр", 15, 20, 600, Lime) }
                    }
                }
            }
        } else {
            Detail(runs[selectedRun], selectedRun == 0, close) {
                tempo = !tempo
                if (filter != All) filter = if (tempo) Tempo else Unknown
            }
        }
    }
}

@Composable
private fun Label(
    value: String, size: Int, line: Int, weight: Int = 400, color: Color = Ink,
    modifier: Modifier = Modifier, tracking: Float = 0f
) {
    BasicText(
        text = value, modifier = modifier, maxLines = 1, softWrap = false,
        style = TextStyle(
            color = color, fontFamily = FontFamily.SansSerif,
            fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight(weight),
            letterSpacing = tracking.sp, fontFeatureSettings = "tnum"
        )
    )
}

@Composable
private fun Gap(dp: Int) = Spacer(Modifier.height(dp.dp))

@Composable
private fun Rule() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(Edge))

private enum class Mark { Pulse, Calendar, Down, Next, Back, Check, Distance, Clock, Pace, Bolt, Undo, Tag }

@Composable
private fun Glyph(mark: Mark, color: Color, dp: Int = 20) {
    Canvas(Modifier.size(dp.dp)) {
        val scale = size.minDimension / 24f
        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)
        val pen = Stroke(
            width = scale * if (mark == Mark.Pulse) 2.55f else 1.95f,
            cap = StrokeCap.Round, join = StrokeJoin.Round
        )
        fun line(x: Float, y: Float, xx: Float, yy: Float) =
            drawLine(color, point(x, y), point(xx, yy), pen.width, StrokeCap.Round)
        fun circle(x: Float, y: Float, r: Float) =
            drawCircle(color, r * scale, point(x, y), style = pen)
        fun path(vararg coords: Number, filled: Boolean = false) {
            val p = Path()
            p.moveTo(coords[0].toFloat() * scale, coords[1].toFloat() * scale)
            for (i in 2 until coords.size step 2) {
                p.lineTo(coords[i].toFloat() * scale, coords[i + 1].toFloat() * scale)
            }
            if (filled) { p.close(); drawPath(p, color) } else drawPath(p, color, style = pen)
        }
        when (mark) {
            Mark.Pulse -> path(1.5, 13, 6, 13, 10, 3, 14, 21, 17.5, 11, 22.5, 11)
            Mark.Calendar -> {
                drawRoundRect(color, point(3f, 5f), Size(18 * scale, 16 * scale),
                    androidx.compose.ui.geometry.CornerRadius(3 * scale), style = pen)
                line(3f, 10f, 21f, 10f)
                line(8f, 3f, 8f, 7f)
                line(16f, 3f, 16f, 7f)
            }
            Mark.Down -> path(6, 9, 12, 15, 18, 9)
            Mark.Next -> path(9, 5, 16, 12, 9, 19)
            Mark.Back -> path(11, 4, 3, 12, 11, 20, 3, 12, 21, 12)
            Mark.Check -> path(4, 12, 9, 17, 20, 6)
            Mark.Distance -> {
                circle(5f, 18f, 2.6f)
                circle(19f, 6f, 2.6f)
                val p = Path().apply {
                    moveTo(7.6f * scale, 18 * scale)
                    lineTo(17 * scale, 18 * scale)
                    relativeCubicTo(4 * scale, 0f, 4 * scale, -6 * scale, 0f, -6 * scale)
                    lineTo(7 * scale, 12 * scale)
                    relativeCubicTo(-4 * scale, 0f, -4 * scale, -6 * scale, 0f, -6 * scale)
                    lineTo(16.4f * scale, 6 * scale)
                }
                drawPath(p, color, style = pen)
            }
            Mark.Clock -> {
                circle(12f, 12f, 9.25f)
                path(12, 6.5, 12, 12, 16, 14.5)
            }
            Mark.Pace -> {
                drawArc(color, 150f, 240f, false, point(2.5f, 4f),
                    Size(19 * scale, 19 * scale), style = pen)
                line(12f, 14f, 16.5f, 9.5f)
                drawCircle(color, 1.8f * scale, point(12f, 14f))
            }
            Mark.Bolt -> path(14, 1, 3.5, 14, 11, 14, 9, 23, 20.5, 9, 13, 9, filled = true)
            Mark.Undo -> {
                path(9, 3.5, 3, 9.5, 9, 15.5)
                val p = Path().apply {
                    moveTo(4 * scale, 9.5f * scale)
                    lineTo(15 * scale, 9.5f * scale)
                    relativeCubicTo(5 * scale, 0f, 6 * scale, 4 * scale, 6 * scale, 10 * scale)
                }
                drawPath(p, color, style = pen)
            }
            Mark.Tag -> {
                path(3, 3, 12, 3, 22, 13, 13, 22, 3, 12, 3, 3)
                drawCircle(color, 1.6f * scale, point(8f, 8f))
            }
        }
    }
}

@Composable
private fun Masthead() {
    Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(Mark.Pulse, Lime, 34)
        Spacer(Modifier.width(10.dp))
        Label("Пульс", 32, 40, 750, tracking = -1f)
        Spacer(Modifier.weight(1f))
        Glyph(Mark.Calendar, Quiet, 18)
        Spacer(Modifier.width(8.dp))
        Label("8–14 июня", 15, 22, 500, Quiet)
    }
}

@Composable
private fun WeekSummary() {
    Column(
        Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(Color(0xFF213552), Color(0xFF16243A))), Round
        ).border(1.dp, Color(0xFF304563), Round)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(118.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("Цель недели", 16, 22, 500, Color(0xFFC1CDE0))
                Gap(4)
                Row {
                    Label("18,0", 50, 58, 700, modifier = Modifier.alignByBaseline(), tracking = -2f)
                    Label(" / 25 км", 21, 28, 500, Quiet, Modifier.alignByBaseline())
                }
                Gap(4)
                Label("Осталось 7,0 км", 14, 20, 400, Color(0xFFC1CDE0))
            }
            Box(Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val pen = Stroke(11.dp.toPx(), cap = StrokeCap.Round)
                    val radius = (size.minDimension - pen.width) / 2
                    drawCircle(Color(0xFF354762), radius, style = pen)
                    drawArc(
                        Lime, -90f, 360f * 18 / 25, false,
                        Offset(pen.width / 2, pen.width / 2),
                        Size(2 * radius, 2 * radius), style = pen
                    )
                }
                Label("72%", 27, 36, 700, Lime, tracking = -0.7f)
            }
        }
        Gap(16)
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF354762)))
        Gap(16)
        Metrics(listOf("3" to "Пробежки", "1:38:30" to "Время", "5:28 /км" to "Ср. темп"))
    }
}

@Composable
private fun Metrics(values: List<Pair<String, String>>) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        values.forEachIndexed { i, (value, name) ->
            if (i != 0) {
                Spacer(Modifier.width(1.dp).height(34.dp).background(Color(0xFF354762)))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Label(value, 20, 26, 700, tracking = -0.45f)
                Gap(3)
                Label(name, 13, 19, 400, Quiet)
            }
        }
    }
}

@Composable
private fun FilterMenu(current: String, setFilter: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val dy = with(LocalDensity.current) { 48.dp.roundToPx() }
    Box {
        Box(
            Modifier.height(48.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "Выбрать тип пробежки") { expanded = true },
            contentAlignment = Alignment.Center
        ) {
            Row(
                Modifier.height(38.dp).background(Panel, CircleShape).border(1.dp, Edge, CircleShape)
                    .padding(start = 15.dp, end = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tint = if (current == All) Ink else Lime
                Label(current, 14, 20, 500, tint)
                Spacer(Modifier.width(7.dp))
                Glyph(Mark.Down, tint, 17)
            }
        }
        if (expanded) {
            Popup(
                alignment = Alignment.TopEnd, offset = IntOffset(0, dy),
                onDismissRequest = { expanded = false }, properties = PopupProperties(focusable = true)
            ) {
                Column(
                    Modifier.width(218.dp).shadow(12.dp, Round).background(Color(0xFF202E44), Round)
                        .border(1.dp, Color(0xFF394A64), Round).padding(6.dp)
                ) {
                    types.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().height(49.dp).clip(RoundedCornerShape(15.dp))
                                .semantics { selected = item == current }
                                .clickable(role = Role.RadioButton) {
                                    setFilter(item)
                                    expanded = false
                                }.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Label(item, 16, 22, 500, if (current == item) Lime else Ink)
                            if (item == current) Glyph(Mark.Check, Lime)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Kind(kind: String) {
    val color = when (kind) {
        Easy -> Color(0xFF65DDD1)
        Interval -> Color(0xFFBAA4FF)
        Tempo -> Lime
        else -> Color(0xFFBAC7DA)
    }
    Label(
        kind, 12, 17, 500, color,
        Modifier.background(color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun RunCard(run: Run, modifier: Modifier, open: () -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(Round).background(Panel)
            .clickable(role = Role.Button, onClickLabel = "Открыть пробежку", onClick = open)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
            Label(run.place, 21, 28, 650, tracking = -0.45f)
            Spacer(Modifier.width(11.dp))
            Kind(run.kind)
            Spacer(Modifier.weight(1f))
            Glyph(Mark.Next, Quiet)
        }
        Gap(3)
        Label(run.date, 14, 20, color = Quiet)
        Gap(13)
        Rule()
        Gap(13)
        Row(Modifier.fillMaxWidth().height(25.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Value(Mark.Distance, run.distance, " км", "Дистанция")
            Value(Mark.Clock, run.time, "", "Время")
            Value(Mark.Pace, run.pace, " /км", "Средний темп")
        }
    }
}

@Composable
private fun Value(mark: Mark, value: String, unit: String, name: String) {
    Row(
        Modifier.fillMaxHeight().clearAndSetSemantics { contentDescription = "$name $value$unit" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(mark, Quiet, 18)
        Spacer(Modifier.width(7.dp))
        Row {
            Label(value, 17, 23, 600, modifier = Modifier.alignByBaseline())
            if (unit.isNotEmpty()) Label(unit, 14, 20, 500, Quiet, Modifier.alignByBaseline())
        }
    }
}

@Composable
private fun Detail(run: Run, first: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.align(Alignment.CenterStart).size(48.dp).testTag("back")
                    .clip(CircleShape).background(Panel).semantics { contentDescription = "Назад" }
                    .clickable(role = Role.Button, onClick = back),
                contentAlignment = Alignment.Center
            ) { Glyph(Mark.Back, Ink, 24) }
            Label("Разбор пробежки", 18, 26, 600, tracking = -0.3f)
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Gap(24)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(run.place, 32, 40, 700, tracking = -1f)
                Spacer(Modifier.weight(1f))
                Kind(run.kind)
            }
            Gap(6)
            Label(run.date, 16, 22, 400, Quiet)
            Gap(20)
            Box(
                Modifier.fillMaxWidth().background(Panel, Round)
                    .padding(vertical = 24.dp, horizontal = 8.dp)
            ) {
                Metrics(listOf(
                    run.distance + " км" to "Дистанция",
                    run.time to "Время",
                    run.pace + " /км" to "Ср. темп"
                ))
            }
            Gap(28)
            Label("Темп по километрам", 24, 32, 700, tracking = -0.6f)
            Gap(14)
            if (first) {
                PaceChart()
            } else {
                Box(
                    Modifier.fillMaxWidth().background(Panel, Round).padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) { Label("Нет данных по отрезкам", 16, 22, color = Quiet) }
            }
            Gap(20)
        }
        if (first) {
            val active = run.kind == Tempo
            val tint = if (active) Lime else Night
            Box(
                Modifier.fillMaxWidth().height(58.dp).testTag("action")
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) Lime.copy(alpha = 0.12f) else Lime)
                    .clickable(role = Role.Button, onClick = toggle),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph(if (active) Mark.Undo else Mark.Tag, tint, 21)
                    Spacer(Modifier.width(10.dp))
                    Label(if (active) "Отменить отметку" else "Отметить как темповую", 17, 24, 650, tint)
                }
            }
        }
    }
}

private val splits = listOf(324, 312, 304, 298, 292)
private fun pace(seconds: Int) = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

@Composable
private fun PaceChart() {
    val fastest = splits.indexOf(splits.min())
    Column(Modifier.fillMaxWidth().background(Panel, Round).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Label("Км", 13, 20, 500, Quiet)
            Label("мин/км", 13, 20, 500, Quiet)
        }
        Gap(8)
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.fillMaxWidth().height(245.dp).padding(start = 42.dp, end = 72.dp)) {
                for (i in 0..3) {
                    val x = size.width * i / 3
                    drawLine(Color(0xFF334258), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                }
            }
            Column {
                splits.forEachIndexed { i, seconds ->
                    val best = i == fastest
                    val bar = if (best) Lime else Blue
                    Row(
                        Modifier.fillMaxWidth().height(49.dp).clearAndSetSemantics {
                            contentDescription = "${i + 1}-й километр, ${pace(seconds)}" +
                                if (best) ", самый быстрый" else ""
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Label((i + 1).toString(), 16, 22, 500, if (best) Lime else Quiet, Modifier.width(42.dp))
                        Box(Modifier.weight(1f)) {
                            // The axis runs from 5:30 to 4:45, with faster splits farther right.
                            val fraction = (330 - seconds) / 45f
                            Spacer(
                                Modifier.fillMaxWidth(fraction).height(18.dp)
                                    .background(bar, RoundedCornerShape(5.dp))
                            )
                        }
                        Box(Modifier.width(72.dp), contentAlignment = Alignment.CenterEnd) {
                            Label(pace(seconds), 18, 24, 650, if (best) Lime else Ink)
                        }
                    }
                }
            }
        }
        Gap(5)
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 54.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("5:30", "5:15", "5:00", "4:45").forEach {
                Box(Modifier.width(36.dp), contentAlignment = Alignment.Center) {
                    Label(it, 12, 18, 400, Quiet)
                }
            }
        }
        Gap(19)
        Rule()
        Gap(17)
        Row(Modifier.fillMaxWidth().height(26.dp), verticalAlignment = Alignment.CenterVertically) {
            Glyph(Mark.Bolt, Lime, 19)
            Spacer(Modifier.width(7.dp))
            Label("Самый быстрый", 15, 22, 500)
            Spacer(Modifier.weight(1f))
            Label("${fastest + 1}-й км · ${pace(splits[fastest])}", 16, 22, 650, Lime)
        }
    }
}
