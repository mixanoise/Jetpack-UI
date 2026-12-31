package lab.round.washb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

private data class Ink(
    val base: Color, val sheet: Color, val text: Color, val quiet: Color,
    val line: Color, val accent: Color, val onAccent: Color, val tint: Color,
    val cancel: Color
)

private val night = Ink(
    Color(0xFF101419), Color(0xFF1C232B), Color(0xFFF4F7F9), Color(0xFFAAB7C4),
    Color(0xFF333E48), Color(0xFF61E4DB), Color(0xFF042A2A), Color(0xFF163638),
    Color(0xFFFFB7A9)
)
private val day = Ink(
    Color(0xFFF4F7FA), Color.White, Color(0xFF111F27), Color(0xFF485C68),
    Color(0xFFCDD9DE), Color(0xFF006D69), Color.White, Color(0xFFD9F4F1),
    Color(0xFF9C352E)
)
private val colors = staticCompositionLocalOf { night }
private val corner = RoundedCornerShape(20.dp)
private val gutter = 20.dp
private val now = LocalTime.of(18, 20)
private val expires = now.plusMinutes(10)
private data class Cycle(val name: String, val degrees: Int, val minutes: Int, val cost: Int) {
    val finish = now.plusMinutes(minutes.toLong())
}
private val cycles = listOf(
    Cycle("Быстрая", 30, 25, 190),
    Cycle("Повседневная", 40, 50, 260),
    Cycle("Хлопок", 60, 80, 320)
)
private data class UnitInfo(val number: String, val kg: Int, val remaining: Int = 0)
private val available = listOf(UnitInfo("02", 9), UnitInfo("03", 6))
private val washing = listOf(UnitInfo("06", 9, 7), UnitInfo("01", 6, 15), UnitInfo("04", 9, 35))

private enum class Type(val size: Int, val height: Int, val weight: FontWeight) {
    Key(38, 46, FontWeight.Medium), Title(29, 36, FontWeight.SemiBold),
    Value(24, 31, FontWeight.Medium), Section(20, 27, FontWeight.Medium),
    Strong(17, 24, FontWeight.Medium), Body(16, 23, FontWeight.Normal),
    Meta(14, 20, FontWeight.Normal), Caption(14, 20, FontWeight.Medium)
}

@Composable
private fun Txt(
    value: String, type: Type = Type.Body, color: Color = colors.current.text,
    modifier: Modifier = Modifier, centered: Boolean = false
) {
    BasicText(
        value, modifier, style = TextStyle(
            color = color, fontSize = type.size.sp, lineHeight = type.height.sp,
            fontWeight = type.weight, fontFeatureSettings = "tnum",
            letterSpacing = (if (type.size >= 24) -0.65f else 0f).sp,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
    )
}

private enum class Mark { Back, Next, Clock, Tick, Service }

@Composable
private fun Glyph(mark: Mark, ink: Color, side: Int = 22) {
    Canvas(Modifier.size(side.dp)) {
        val s = size.width / 24f
        fun line(x: Int, y: Int, u: Int, v: Int) {
            drawLine(ink, Offset(x*s, y*s), Offset(u*s, v*s), 2*s, StrokeCap.Round)
        }
        when (mark) {
            Mark.Back -> {
                line(4, 12, 20, 12)
                line(4, 12, 11, 5)
                line(4, 12, 11, 19)
            }
            Mark.Next -> {
                line(9, 5, 16, 12)
                line(16, 12, 9, 19)
            }
            Mark.Clock -> {
                drawCircle(ink, 9.5f*s, style = Stroke(1.8f*s))
                line(12, 7, 12, 12)
                line(12, 12, 16, 14)
            }
            Mark.Tick -> {
                line(5, 12, 10, 17)
                line(10, 17, 19, 7)
            }
            Mark.Service -> {
                drawCircle(ink, 9.5f*s, style = Stroke(1.8f*s))
                line(8, 12, 16, 12)
            }
        }
    }
}

@Composable
fun Product(
    dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier
) {
    var opened by rememberSaveable { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var draft02 by rememberSaveable { mutableIntStateOf(1) }
    var draft03 by rememberSaveable { mutableIntStateOf(1) }
    var hold02 by rememberSaveable { mutableStateOf(initialActive) }
    var hold03 by rememberSaveable { mutableStateOf(false) }
    val listScroll = rememberScrollState()
    val back = { opened = -1 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = opened >= 0, onBack = back)
    }
    val palette = if (dark) night else day
    CompositionLocalProvider(colors provides palette) {
        Box(modifier.fillMaxSize().background(palette.base), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                val width = maxWidth.value / maxOf(1f, LocalDensity.current.fontScale)
                val id = opened
                if (id < 0) {
                    Column(Modifier.fillMaxSize().verticalScroll(listScroll).padding(gutter)) {
                        Hall(listOf(hold02, hold03), width < 396f) { opened = it }
                    }
                } else {
                    val booked = if (id == 0) hold02 else hold03
                    val choice = if (id == 0) draft02 else draft03
                    Detail(
                        unit = available[id], booked = booked, choice = choice,
                        narrow = width < 404f, onBack = back,
                        onChoose = { if (id == 0) draft02 = it else draft03 = it },
                        onHold = { if (id == 0) hold02 = it else hold03 = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun Hall(holds: List<Boolean>, narrow: Boolean, open: (Int) -> Unit) {
    val p = colors.current
    val count = holds.count { !it }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Txt("Цикл", Type.Value, p.accent)
        Spacer(Modifier.weight(1f))
        Txt("Садовая, 7", Type.Body, p.quiet)
    }
    Spacer(Modifier.height(32.dp))
    Txt("Стиральные машины", Type.Title, modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        val label = when (count) {
            2 -> "Свободны 2 из 6"
            1 -> "Свободна 1 из 6"
            else -> "Свободных нет"
        }
        Txt(label, Type.Strong, p.accent, Modifier.weight(1f).semantics {
            liveRegion = LiveRegionMode.Polite
        })
        Glyph(Mark.Clock, p.quiet, 18)
        Spacer(Modifier.width(6.dp))
        Txt("$now", Type.Body, p.quiet)
    }
    Spacer(Modifier.height(21.dp))
    if (narrow) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            available.forEachIndexed { i, u -> Pick(u, holds[i], Modifier.fillMaxWidth()) { open(i) } }
        }
    } else {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            available.forEachIndexed { i, u ->
                Pick(u, holds[i], Modifier.weight(1f).fillMaxHeight()) { open(i) }
            }
        }
    }
    Spacer(Modifier.height(35.dp))
    Txt("Идёт стирка", Type.Section, modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(10.dp))
    washing.forEachIndexed { index, u ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = 90.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Txt("до ${now.plusMinutes(u.remaining.toLong())}", Type.Section,
                modifier = Modifier.widthIn(min = 90.dp))
            Canvas(Modifier.width(28.dp).height(90.dp)) {
                val r = 4.dp.toPx()
                if (index != 0) drawLine(p.line, Offset(center.x, 0f), Offset(center.x, center.y - r), 1.5.dp.toPx())
                if (index < washing.lastIndex) drawLine(p.line, Offset(center.x, center.y + r), Offset(center.x, size.height), 1.5.dp.toPx())
                drawCircle(p.quiet, r, style = Stroke(1.5.dp.toPx()))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Txt("№ ${u.number}", Type.Strong)
                Txt("${u.kg} кг", Type.Meta, p.quiet)
            }
            val wait = "ещё ${u.remaining} мин"
            Txt(wait, Type.Meta, p.quiet, if (narrow) Modifier.weight(1f) else Modifier)
        }
    }
    Spacer(Modifier.height(16.dp))
    Divider()
    Spacer(Modifier.height(25.dp))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Glyph(Mark.Service, p.quiet)
        Spacer(Modifier.width(12.dp))
        Txt("На обслуживании", Type.Body, p.quiet, Modifier.weight(1f))
        Txt("№ 05  ·  6 кг", Type.Body, p.quiet)
    }
}

@Composable
private fun Pick(unit: UnitInfo, booked: Boolean, modifier: Modifier, open: () -> Unit) {
    val p = colors.current
    val tag = if (unit.number == "02") Modifier.testTag("open") else Modifier
    Column(
        modifier.then(tag).clip(corner).background(if (booked) p.tint else p.sheet)
            .then(if (booked) Modifier.border(1.dp, p.accent, corner) else Modifier)
            .clickable(role = Role.Button, onClickLabel = if (booked) "Открыть бронь" else "Выбрать программу", onClick = open)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt("№ ${unit.number}", Type.Key, modifier = Modifier.weight(1f))
            Box(Modifier.size(32.dp).background(p.accent, CircleShape), contentAlignment = Alignment.Center) {
                Glyph(Mark.Next, p.onAccent, 18)
            }
        }
        Spacer(Modifier.height(3.dp))
        Txt("До ${unit.kg} кг", Type.Body, p.quiet)
        Spacer(Modifier.height(31.dp))
        if (booked) {
            Txt("Ваша бронь", Type.Strong, p.accent)
            Txt("до $expires", Type.Body)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(p.accent, CircleShape))
                Spacer(Modifier.width(8.dp))
                Txt("Свободна", Type.Strong, p.accent)
            }
        }
    }
}

@Composable
private fun Divider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.current.line))
}

@Composable
private fun Detail(
    unit: UnitInfo, booked: Boolean, choice: Int, narrow: Boolean, onBack: () -> Unit,
    onChoose: (Int) -> Unit, onHold: (Boolean) -> Unit
) {
    val p = colors.current
    val selected = cycles[choice]
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 8.dp, end = gutter, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.testTag("back").size(48.dp).clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = "Назад к машинам" },
                contentAlignment = Alignment.Center
            ) { Glyph(Mark.Back, p.text, 25) }
            Spacer(Modifier.width(6.dp))
            Txt("Садовая, 7", Type.Body, p.quiet, Modifier.weight(1f))
            Glyph(Mark.Clock, p.quiet, 18)
            Spacer(Modifier.width(6.dp))
            Txt("$now", Type.Body, p.quiet)
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val bodyHeight = maxHeight
            key(booked) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                        .heightIn(min = bodyHeight).padding(horizontal = gutter, vertical = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Txt("Машина № ${unit.number}", Type.Title, modifier = Modifier.weight(1f).semantics { heading() })
                        Txt("До ${unit.kg} кг", Type.Strong, p.quiet)
                    }
                    Spacer(Modifier.height(34.dp))
                    if (booked) {
                        Confirmation(selected) { onHold(false) }
                    } else {
                        Txt("Программа стирки", Type.Section)
                        Spacer(Modifier.height(5.dp))
                        Txt("Время окончания при старте в $now", Type.Body, p.quiet)
                        Spacer(Modifier.height(22.dp))
                        if (narrow) {
                            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                cycles.forEachIndexed { i, cycle ->
                                    Option(cycle, i == choice, true, Modifier.fillMaxWidth()) { onChoose(i) }
                                }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                cycles.forEachIndexed { i, cycle ->
                                    Option(cycle, i == choice, false, Modifier.weight(1f)) { onChoose(i) }
                                }
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                        Spacer(Modifier.weight(1f))
                        Divider()
                        Spacer(Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                            Column(Modifier.weight(1f)) {
                                Txt(selected.name, Type.Strong)
                                Txt("Окончание в ${selected.finish}", Type.Meta, p.quiet)
                            }
                            Txt("${selected.cost} ₽", Type.Title)
                        }
                        Spacer(Modifier.height(22.dp))
                        Box(
                            Modifier.testTag("action").fillMaxWidth().heightIn(min = 60.dp)
                                .clip(corner).background(p.accent)
                                .clickable(role = Role.Button) { onHold(true) }.padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) { Txt("Забронировать на 10 минут", Type.Strong, p.onAccent, centered = true) }
                        Spacer(Modifier.height(13.dp))
                        Txt("При бронировании деньги не списываются", Type.Meta, p.quiet,
                            Modifier.fillMaxWidth(), centered = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun Option(cycle: Cycle, chosen: Boolean, narrow: Boolean, modifier: Modifier, choose: () -> Unit) {
    val p = colors.current
    val ink = if (chosen) p.accent else p.text
    val frame = modifier.clip(corner).background(if (chosen) p.tint else p.sheet)
        .then(if (chosen) Modifier.border(1.5.dp, p.accent, corner) else Modifier)
        .selectable(selected = chosen, role = Role.RadioButton, onClick = choose)
    if (narrow) {
        Column(frame.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Radio(chosen)
                Spacer(Modifier.width(12.dp))
                Txt(cycle.name, Type.Strong, ink, Modifier.weight(1f))
                Txt("${cycle.cost} ₽", Type.Strong)
            }
            Spacer(Modifier.height(6.dp))
            Txt("${cycle.degrees} °C  ·  ${cycle.minutes} мин  ·  до ${cycle.finish}", Type.Body, p.quiet)
        }
    } else {
        Column(frame.padding(horizontal = 4.dp, vertical = 21.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Radio(chosen)
            Spacer(Modifier.height(13.dp))
            Txt(cycle.name, Type.Caption, ink, centered = true)
            Spacer(Modifier.height(19.dp))
            Txt("${cycle.degrees} °C", Type.Value)
            Txt("${cycle.minutes} мин", Type.Body, p.quiet)
            Spacer(Modifier.height(19.dp))
            Box(Modifier.padding(horizontal = 12.dp)) { Divider() }
            Spacer(Modifier.height(16.dp))
            Txt("Готово в", Type.Meta, p.quiet)
            Txt("${cycle.finish}", Type.Section)
            Spacer(Modifier.height(17.dp))
            Txt("${cycle.cost} ₽", Type.Strong, ink)
        }
    }
}

@Composable
private fun Radio(chosen: Boolean) {
    val p = colors.current
    Canvas(Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        drawCircle(if (chosen) p.accent else p.quiet, size.width / 2 - stroke / 2, style = Stroke(stroke))
        if (chosen) drawCircle(p.accent, 5.5.dp.toPx())
    }
}

@Composable
private fun Confirmation(cycle: Cycle, cancel: () -> Unit) {
    val p = colors.current
    Column(
        Modifier.fillMaxWidth().background(p.tint, corner)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }.padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).background(p.accent, CircleShape), contentAlignment = Alignment.Center) {
                Glyph(Mark.Tick, p.onAccent, 21)
            }
            Spacer(Modifier.width(12.dp))
            Txt("Машина забронирована", Type.Section, p.accent)
        }
        Spacer(Modifier.height(22.dp))
        Txt("Бронь до $expires", Type.Title)
    }
    Spacer(Modifier.height(32.dp))
    Txt(cycle.name, Type.Value)
    Spacer(Modifier.height(4.dp))
    Txt("${cycle.degrees} °C  ·  ${cycle.minutes} мин", Type.Body, p.quiet)
    Spacer(Modifier.height(24.dp))
    Divider()
    Spacer(Modifier.height(20.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Txt("Если начать в $now", Type.Body, modifier = Modifier.weight(1f))
        Txt("до ${cycle.finish}", Type.Strong)
    }
    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Txt("Стоимость стирки", Type.Body, modifier = Modifier.weight(1f))
        Txt("${cycle.cost} ₽", Type.Value)
    }
    Spacer(Modifier.height(10.dp))
    Txt("Деньги не списаны", Type.Body, p.quiet)
    Spacer(Modifier.height(36.dp))
    Box(
        Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(corner).background(p.sheet)
            .clickable(role = Role.Button, onClick = cancel).padding(14.dp),
        contentAlignment = Alignment.Center
    ) { Txt("Отменить бронь", Type.Strong, p.cancel, centered = true) }
}
