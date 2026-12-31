package lab.round.runb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Ink(
    val base: Color, val panel: Color, val text: Color, val muted: Color,
    val line: Color, val accent: Color, val data: Color, val control: Color
)

private val night = Ink(
    Color(0xFF09121F), Color(0xFF15263C), Color(0xFFF5F8FF), Color(0xFFA8B9D1),
    Color(0xFF2D4059), Color(0xFFC0FA52), Color(0xFF89B8F6), Color(0xFF1C2C42)
)
private val day = Ink(
    Color(0xFFF6F9FF), Color(0xFFE5EDF8), Color(0xFF101D30), Color(0xFF495F78),
    Color(0xFFC0CEE0), Color(0xFF416900), Color(0xFF386CAA), Color(0xFFE1EAF5)
)
private val palette = staticCompositionLocalOf { night }
private val lime = Color(0xFFC0FA52)
private val inset = 22.dp
private val rounded = RoundedCornerShape(22.dp)
private val pill = RoundedCornerShape(50)
private val medium = FontWeight.Medium
private val bold = FontWeight.Bold

private enum class Kind(val label: String, val filter: String) {
    Unset("Тип не указан", "Без типа"),
    Easy("Лёгкая", "Лёгкие"),
    Intervals("Интервальная", "Интервальные"),
    Tempo("Темповая", "Темповые")
}

private data class Run(
    val name: String, val date: String, val distance: String,
    val time: String, val pace: String, val type: Kind
)

private val runs = listOf(
    Run("Набережная", "14 июня, 08:15", "5,00", "25:30", "5:06", Kind.Unset),
    Run("Парк", "11 июня", "7,00", "42:00", "6:00", Kind.Easy),
    Run("Стадион", "9 июня", "6,00", "31:00", "5:10", Kind.Intervals)
)
private val splits = listOf(324, 312, 304, 298, 292)

@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    var filter by rememberSaveable { mutableStateOf<Kind?>(null) }
    val journalScroll = rememberScrollState()
    val filterScroll = rememberScrollState()
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail) { detail = false }
    }
    CompositionLocalProvider(palette provides if (dark) night else day) {
        Box(modifier.fillMaxSize().background(palette.current.base), Alignment.TopCenter) {
            val page = Modifier.widthIn(max = 580.dp).fillMaxWidth()
            if (detail) {
                Breakdown(page, active, toggle = {
                    active = !active
                    if (filter != null) filter = if (active) Kind.Tempo else Kind.Unset
                }, back = { detail = false })
            } else {
                Journal(page.verticalScroll(journalScroll), active, filter, filterScroll,
                    onFilter = { filter = it }, onOpen = { detail = true })
            }
        }
    }
}

@Composable
private fun Label(
    text: String, size: Int, color: Color = palette.current.text,
    weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier
) {
    BasicText(
        text, modifier,
        style = TextStyle(
            fontSize = size.sp, color = color, fontWeight = weight,
            lineHeight = (size + if (size > 24) 8 else 5).sp,
            letterSpacing = when {
                size > 40 -> (-2).sp
                size >= 24 -> (-0.7).sp
                size >= 18 -> (-0.3).sp
                else -> 0.sp
            },
            fontFeatureSettings = "tnum"
        )
    )
}

@Composable
private fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

private enum class Icon { Pulse, Calendar, Arrow, Next, Timer, Gauge, Flag, Bolt, Done, Undo }

@Composable
private fun Mark(icon: Icon, color: Color, edge: Int = 20) {
    Canvas(Modifier.size(edge.dp)) {
        val unit = size.width / 24f
        val pen = Stroke(unit * 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(vararg xy: Int) {
            val path = Path()
            path.moveTo(xy[0] * unit, xy[1] * unit)
            for (i in 2 until xy.size step 2) path.lineTo(xy[i] * unit, xy[i+1] * unit)
            drawPath(path, color, style = pen)
        }
        when (icon) {
            Icon.Pulse -> line(1,14, 6,14, 10,3, 14,21, 18,10, 20,14, 23,14)
            Icon.Calendar -> {
                line(4,5, 20,5, 20,21, 4,21, 4,5)
                line(4,10, 20,10)
                line(8,3, 8,7)
                line(16,3, 16,7)
            }
            Icon.Arrow -> { line(11,5, 4,12, 11,19); line(4,12, 21,12) }
            Icon.Next -> line(9,5, 16,12, 9,19)
            Icon.Timer -> {
                drawCircle(color, 8.5f*unit, Offset(12*unit,13*unit), style = pen)
                line(10,1, 14,1)
                line(12,9, 12,13, 15,15)
            }
            Icon.Gauge -> {
                drawArc(color, 145f, 250f, false, Offset(2*unit,4*unit),
                    androidx.compose.ui.geometry.Size(20*unit,20*unit), style = pen)
                line(12,14, 17,9)
                line(4,20, 20,20)
            }
            Icon.Flag -> line(5,21, 5,3, 20,3, 16,8, 20,13, 5,13)
            Icon.Bolt -> line(14,2, 4,14, 11,14, 10,22, 20,10, 13,10, 14,2)
            Icon.Done -> line(4,12, 10,18, 20,6)
            Icon.Undo -> {
                line(9,4, 4,9, 9,14)
                line(4,9, 15,9)
                drawArc(color,-90f,180f,false,Offset(10*unit,9*unit),
                    androidx.compose.ui.geometry.Size(10*unit,10*unit), style = pen)
                line(15,19, 9,19)
            }
        }
    }
}

@Composable
private fun Journal(
    modifier: Modifier, active: Boolean, filter: Kind?, filterScroll: ScrollState,
    onFilter: (Kind?) -> Unit, onOpen: () -> Unit
) {
    val c = palette.current
    val entries = remember(active) {
        runs.mapIndexed { index, run ->
            if (index == 0 && active) run.copy(type = Kind.Tempo) else run
        }
    }
    val visible = entries.filter { filter == null || it.type == filter }
    Column(modifier.padding(vertical = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = inset), verticalAlignment = Alignment.CenterVertically) {
            Mark(Icon.Pulse, c.accent, 32)
            Spacer(Modifier.width(9.dp))
            Label("Пульс", 29, weight = bold, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.weight(1f))
            Mark(Icon.Calendar, c.muted, 19)
            Spacer(Modifier.width(8.dp))
            Label("8–14 июня", 16, weight = medium)
        }
        Gap(23)
        WeeklyGoal()
        Gap(30)
        Row(Modifier.padding(horizontal = inset), verticalAlignment = Alignment.CenterVertically) {
            Label("Журнал", 25, weight = bold, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.weight(1f))
            Label(if (visible.size == 1) "1 пробежка" else "${visible.size} пробежки", 15, c.muted)
        }
        Gap(10)
        val filters = listOf<Kind?>(null) + entries.map { it.type }.distinct()
        Row(
            Modifier.horizontalScroll(filterScroll).selectableGroup().padding(horizontal = inset),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            filters.forEach { kind ->
                val selected = kind == filter
                Box(
                    Modifier.heightIn(min = 48.dp).clip(pill)
                        .selectable(selected, role = Role.RadioButton, onClick = { onFilter(kind) })
                        .padding(vertical = 5.dp)
                        .background(if (selected) lime else c.control, pill)
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Label(kind?.filter ?: "Все", 14, if (selected) night.base else c.text, medium)
                }
            }
        }
        Gap(4)
        visible.forEachIndexed { i, run ->
            if (i > 0) {
                Spacer(Modifier.padding(horizontal = inset).fillMaxWidth().height(1.dp).background(c.line))
            }
            RunEntry(run, if (run == entries.first()) onOpen else null)
        }
    }
}

@Composable
private fun WeeklyGoal() {
    val c = palette.current
    Column(Modifier.padding(horizontal = inset).fillMaxWidth().background(c.panel, rounded)
        .padding(horizontal = 21.dp, vertical = 19.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark(Icon.Flag, c.muted, 19)
            Spacer(Modifier.width(7.dp))
            Label("Цель недели", 16, weight = medium)
        }
        Gap(4)
        Row(verticalAlignment = Alignment.Bottom) {
            Label("18,0", 58, weight = bold, modifier = Modifier.alignByBaseline())
            Spacer(Modifier.width(10.dp))
            Label("из 25 км", 21, c.muted, medium, Modifier.alignByBaseline())
        }
        Gap(15)
        Canvas(Modifier.fillMaxWidth().height(23.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(18f, 0f..25f)
        }) {
            val skew = 5.dp.toPx()
            val space = 3.dp.toPx()
            val step = (size.width - skew + space) / 25f
            repeat(25) { index ->
                val x = index * step
                val path = Path().apply {
                    moveTo(x + skew, 0f)
                    lineTo(x + skew + step - space, 0f)
                    lineTo(x + step - space, size.height)
                    lineTo(x, size.height)
                    close()
                }
                drawPath(path, if (index < 18) c.accent else c.line)
            }
        }
        Gap(13)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Label("Осталось 7,0 км", 15, c.muted)
            Label("72%", 18, c.accent, bold)
        }
    }
}

@Composable
private fun RunEntry(run: Run, open: (() -> Unit)?) {
    val c = palette.current
    val marked = run.type == Kind.Tempo
    val control = if (open == null) Modifier else Modifier.testTag("open")
        .clickable(role = Role.Button, onClickLabel = "Разбор пробежки", onClick = open)
    Column(Modifier.fillMaxWidth().then(control).padding(horizontal = inset, vertical = 19.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(run.name, 20, weight = bold, modifier = Modifier.weight(1f))
            Label(run.date, 14, c.muted)
            if (open != null) {
                Spacer(Modifier.width(6.dp))
                Mark(Icon.Next, c.text, 17)
            }
        }
        Gap(3)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (marked) Mark(Icon.Done, c.accent, 16)
            Label(run.type.label, 15, if (marked) c.accent else c.muted)
        }
        Gap(14)
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = "${run.distance} км, время ${run.time}, средний темп ${run.pace} мин/км"
        }, verticalAlignment = Alignment.CenterVertically) {
            Label(run.distance + " км", 20, weight = medium, modifier = Modifier.weight(1f))
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Mark(Icon.Timer, c.muted, 18)
                Spacer(Modifier.width(7.dp))
                Label(run.time, 17, weight = medium)
            }
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End) {
                Mark(Icon.Gauge, c.muted, 19)
                Spacer(Modifier.width(7.dp))
                Label(run.pace + " /км", 17, weight = medium)
            }
        }
    }
}

@Composable
private fun Breakdown(modifier: Modifier, active: Boolean, toggle: () -> Unit, back: () -> Unit) {
    val c = palette.current
    val run = runs.first()
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = inset)) {
        Gap(12)
        Row(Modifier.testTag("back").clip(pill).clickable(role = Role.Button,
            onClickLabel = "Вернуться в журнал", onClick = back)
            .heightIn(min = 48.dp).padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Mark(Icon.Arrow, c.text, 24)
            Spacer(Modifier.width(10.dp))
            Label("Журнал", 17, weight = medium)
        }
        Gap(14)
        Label(run.name, 34, weight = bold, modifier = Modifier.semantics { heading() })
        Gap(4)
        Label(run.date, 16, c.muted)
        Gap(26)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Metric("Дистанция", run.distance, "км")
            Metric("Время", run.time, "")
            Metric("Ср. темп", run.pace, "/км")
        }
        Gap(26)
        PaceChart()
        Gap(30)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Тип тренировки", 17, weight = medium, modifier = Modifier.weight(1f))
            if (active) {
                Mark(Icon.Done, c.accent, 19)
                Spacer(Modifier.width(6.dp))
            }
            Label(if (active) Kind.Tempo.label else "Не указан", 16, if (active) c.accent else c.muted,
                medium, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        Gap(16)
        Row(Modifier.fillMaxWidth().testTag("action").clip(RoundedCornerShape(16.dp))
            .background(if (active) c.control else lime).clickable(role = Role.Button, onClick = toggle)
            .heightIn(min = 58.dp).padding(14.dp), horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            val ink = if (active) c.text else night.base
            Mark(if (active) Icon.Undo else Icon.Bolt, ink, 21)
            Spacer(Modifier.width(9.dp))
            Label(if (active) "Отменить отметку" else "Отметить как темповую", 17, ink, bold)
        }
        Gap(28)
    }
}

@Composable
private fun Metric(name: String, number: String, unit: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Label(name, 14, palette.current.muted)
        Gap(4)
        Row {
            Label(number, 27, weight = bold, modifier = Modifier.alignByBaseline())
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Label(unit, 16, palette.current.muted, medium, Modifier.alignByBaseline())
            }
        }
    }
}

@Composable
private fun PaceChart() {
    val c = palette.current
    val fastest = splits.indexOf(splits.min())
    Column(Modifier.fillMaxWidth().background(c.panel, rounded).padding(20.dp)) {
        Label("Темп по километрам", 21, weight = bold, modifier = Modifier.semantics { heading() })
        Gap(20)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Км", 13, c.muted, modifier = Modifier.width(32.dp))
            Row(Modifier.weight(1f), Arrangement.SpaceBetween) {
                for (label in listOf("5:30", "5:10", "4:50")) Label(label, 13, c.muted)
            }
            Box(Modifier.width(70.dp), contentAlignment = Alignment.CenterEnd) {
                Label("мин/км", 13, c.muted)
            }
        }
        Gap(6)
        splits.forEachIndexed { index, seconds ->
            val best = index == fastest
            val color = if (best) c.accent else c.text
            val value = (seconds / 60).toString() + ":" + (seconds % 60).toString().padStart(2, '0')
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clearAndSetSemantics {
                contentDescription = "${index+1}-й километр, ${seconds / 60} мин ${seconds % 60} с" +
                    if (best) ", самый быстрый" else ""
            }, verticalAlignment = Alignment.CenterVertically) {
                Label((index + 1).toString(), 16, color, medium, Modifier.width(32.dp))
                // The scale runs from 5:30 down to 4:50. Faster splits extend farther right.
                Box(Modifier.weight(1f).height(15.dp).background(c.line, pill)) {
                    Spacer(Modifier.fillMaxHeight().fillMaxWidth((330 - seconds) / 40f)
                        .background(if (best) c.accent else c.data, pill))
                }
                Box(Modifier.width(70.dp), contentAlignment = Alignment.CenterEnd) {
                    Label(value, 18, color, if (best) bold else medium)
                }
            }
        }
        Gap(12)
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        Gap(16)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark(Icon.Bolt, c.accent, 20)
            Spacer(Modifier.width(8.dp))
            Label("Самый быстрый — 5-й км", 15, c.accent, medium)
        }
    }
}
