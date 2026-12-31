package lab.round.reserve

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.GregorianCalendar

private class Ink(val dark: Boolean) {
    val page = if (dark) Color(0xff16161c) else Color.White
    val text = if (dark) Color(0xfff5f4fc) else Color(0xff191927)
    val sub = if (dark) Color(0xffbabacb) else Color(0xff666779)
    val line = if (dark) Color(0xff383843) else Color(0xffe6e6ef)
    val field = if (dark) Color(0xff252530) else Color(0xfff4f5f9)
    val primary = if (dark) Color(0xffbeb3ff) else Color(0xff5943da)
    val solid = Color(0xff5c45dc)
    val tint = if (dark) Color(0xff292442) else Color(0xfff6f4ff)
    val red = if (dark) Color(0xffff8982) else Color(0xffcd3735)
    val green = if (dark) Color(0xff7bdfb4) else Color(0xff087552)
    val colors = listOf(Color(0xff5285df), Color(0xff24ab8c), Color(0xffeb9249), solid)
    fun wash(i: Int) = lerp(page, colors[i], if (dark) .19f else .13f)
}

private val Theme = staticCompositionLocalOf { Ink(false) }
private val semibold = FontWeight.SemiBold
private val medium = FontWeight.Medium
private val shape = RoundedCornerShape(14.dp)

@Composable
private fun Label(
    value: String, size: Int = 16, weight: FontWeight = FontWeight.Normal,
    color: Color = Theme.current.text, modifier: Modifier = Modifier, lines: Int = 1
) {
    BasicText(value, modifier, maxLines = lines, overflow = TextOverflow.Ellipsis,
        style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight,
            lineHeight = (size + 5).sp, letterSpacing = when {
                size >= 24 -> (-.65).sp
                size >= 17 -> (-.25).sp
                else -> 0.sp
            }, fontFeatureSettings = "tnum"))
}

private enum class Mark { Back, Prev, Next, Plus, Minus, Check, Door, Time, Pen, People }

@Composable
private fun Icon(mark: Mark, ink: Color = Theme.current.text, side: Int = 22) {
    Canvas(Modifier.size(side.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Int, y: Int) = Offset(x * u, y * u)
        fun line(vararg xy: Int) {
            val path = Path().apply {
                moveTo(xy[0] * u, xy[1] * u)
                for (i in 2 until xy.size step 2) lineTo(xy[i] * u, xy[i+1] * u)
            }
            drawPath(path, ink, style = stroke)
        }
        when (mark) {
            Mark.Prev -> line(15,6,9,12,15,18)
            Mark.Next -> line(9,6,15,12,9,18)
            Mark.Back -> { line(11,5,4,12,11,19); line(4,12,21,12) }
            Mark.Plus -> { line(5,12,19,12); line(12,5,12,19) }
            Mark.Minus -> line(5,12,19,12)
            Mark.Check -> line(4,12,10,18,20,6)
            Mark.Door -> {
                line(2,21,22,21); line(5,21,5,4,15,2,15,21); line(16,5,19,5,19,21)
                drawCircle(ink, 1.2f*u, p(12,13))
            }
            Mark.Time -> {
                drawCircle(ink, 9.5f*u, center, style = stroke)
                line(12,6,12,12,16,14)
            }
            Mark.Pen -> { line(4,16,17,3,21,7,8,20,3,21,4,16); line(14,6,18,10) }
            Mark.People -> {
                drawCircle(ink, 3.6f*u, p(9,8), style = stroke)
                drawArc(ink, 180f, 180f, false, p(2,14), Size(14*u,12*u), style = stroke)
                drawArc(ink, -75f, 150f, false, p(12,5), Size(7*u,7*u), style = stroke)
                drawArc(ink, -75f, 75f, false, p(10,14), Size(12*u,12*u), style = stroke)
            }
        }
    }
}

@Composable
private fun Tool(mark: Mark, description: String, modifier: Modifier = Modifier,
                 enabled: Boolean = true, click: () -> Unit) {
    val c = Theme.current
    Box(modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button,
        onClick = click).semantics { contentDescription = description }, Alignment.Center) {
        Icon(mark, if (enabled) c.text else c.sub.copy(alpha = .35f), 24)
    }
}

private data class Room(val name: String, val floor: Int, val seats: Int, val tools: String)
private val rooms = listOf(Room("Нева", 4, 4, "Экран"), Room("Ладога", 4, 6, "Экран и камера"),
    Room("Онега", 5, 8, "Видеосвязь и доска"))
private val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
private val fullDays = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
private val months = "января февраля марта апреля мая июня июля августа сентября октября ноября декабря".split(" ")
private fun calendar(day: Int) = GregorianCalendar(2026, Calendar.SEPTEMBER, 14).apply {
    add(Calendar.DAY_OF_MONTH, day)
}
private fun weekday(day: Int) = (day % 7 + 7) % 7
private fun date(day: Int): String {
    val d = calendar(day)
    return "${fullDays[weekday(day)]}, ${d.get(Calendar.DAY_OF_MONTH)} ${months[d.get(Calendar.MONTH)]}"
}
private fun time(minutes: Int) = (minutes / 60).toString().padStart(2, '0') + ":" +
    (minutes % 60).toString().padStart(2, '0')
private const val slot = 690
private const val today = 2
private data class Event(val start: Int, val length: Int, val title: String, val room: String,
                         val color: Int, val people: List<String> = emptyList()) {
    val range get() = "${time(start)} – ${time(start + length)}"
}
private val meetings = listOf(
    Event(540,60,"Планирование спринта","Волга · 5 этаж",0,listOf("АК","ИМ","ЕЛ","+3")),
    Event(630,60,"Ревью прототипа","Нева · 4 этаж",1,listOf("МВ","АС","НК")),
    Event(750,90,"Интервью с кандидатом","Ладога · 4 этаж",2,listOf("ИМ","КВ","ДА")),
    Event(870,60,"Демо для поддержки","Онега · 5 этаж",0,listOf("ЕЛ","МВ","+5")),
    Event(990,60,"Планы на квартал","Нева · 4 этаж",1,listOf("НК","ИМ"))
)
private fun events(day: Int) = when (weekday(day)) {
    2 -> meetings
    0, 3 -> listOf(meetings[0].copy(title = "Статус по проекту"), meetings[3])
    1, 4 -> listOf(meetings[1].copy(title = "Разбор обратной связи"), meetings[4])
    else -> emptyList()
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    val ink = remember(dark) { Ink(dark) }
    var day by rememberSaveable { mutableIntStateOf(today) }
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(if (initialActive) arrayListOf(today) else arrayListOf<Int>()) }
    val scroll = rememberScrollState()
    val holder = rememberSaveableStateHolder()
    if (androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail) { detail = false }
    }
    CompositionLocalProvider(Theme provides ink) {
        Box(modifier.fillMaxSize().background(ink.page).imePadding(), Alignment.TopCenter) {
            holder.SaveableStateProvider(day) {
                var name by rememberSaveable { mutableStateOf("Обсуждение релиза") }
                var room by rememberSaveable { mutableIntStateOf(1) }
                var duration by rememberSaveable { mutableIntStateOf(60) }
                var count by rememberSaveable { mutableIntStateOf(4) }
                val booked = day in saved
                val event = Event(slot, duration, name.trim(),
                    "${rooms[room].name} · ${rooms[room].floor} этаж", 3)
                Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                    if (detail) {
                        Reservation(day, event, booked, { detail = false }, name, { name = it },
                            room, { room = it }, { duration = it }, count, {
                                count = it
                                if (it > rooms[room].seats) room = rooms.indexOfFirst { r -> r.seats >= it }
                            }) {
                            saved = ArrayList(if (booked) saved - day else saved + day)
                        }
                    } else {
                        Week(day, saved) { day = it }
                        Agenda(day, scroll, if (booked) event else null, count) { detail = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun Week(day: Int, saved: List<Int>, select: (Int) -> Unit) {
    val c = Theme.current
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, top = 20.dp, end = 6.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Label("Мой день", 29, FontWeight.Bold, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(4.dp))
            Label(date(day), 15, color = c.sub, lines = 2)
        }
        Tool(Mark.Prev, "Предыдущая неделя") { select(day - 7) }
        Box(Modifier.heightIn(min = 48.dp).clip(shape).clickable(role = Role.Button) { select(today) },
            Alignment.Center) {
            Label("Сегодня", 14, semibold, c.primary,
                Modifier.background(c.tint, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 9.dp))
        }
        Tool(Mark.Next, "Следующая неделя") { select(day + 7) }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).selectableGroup()) {
        days.forEachIndexed { i, label ->
            val index = day - weekday(day) + i
            val selected = day == index
            val color = when {
                selected -> Color.White
                index == today -> c.primary
                i > 4 -> c.sub
                else -> c.text
            }
            Column(Modifier.weight(1f).padding(horizontal = 3.dp).clip(shape)
                .background(if (selected) c.solid else Color.Transparent)
                .selectable(selected, role = Role.Tab) { select(index) }
                .semantics { contentDescription = date(index) }
                .padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Label(label, 13, medium, if (selected) Color.White else c.sub)
                Spacer(Modifier.height(3.dp))
                Label(calendar(index).get(Calendar.DAY_OF_MONTH).toString(), 19, semibold, color)
                Spacer(Modifier.height(5.dp))
                Spacer(Modifier.size(4.dp).background(if (events(index).isEmpty() && index !in saved)
                    Color.Transparent else if (selected) Color.White else c.primary.copy(alpha = .6f), CircleShape))
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
}

@Composable
private fun Agenda(day: Int, scroll: ScrollState, booking: Event?, count: Int, open: () -> Unit) {
    val c = Theme.current
    val hour = (106 * LocalDensity.current.fontScale.coerceAtLeast(1f)).dp
    val gutter = (70 * LocalDensity.current.fontScale.coerceAtLeast(1f)).dp
    Box(Modifier.verticalScroll(scroll).fillMaxWidth().padding(end = 16.dp)) {
        Spacer(Modifier.height(hour * 9 + 52.dp))
        for (i in 0..9) {
            val y = hour * i + 26.dp
            Label(time((9+i)*60), 13, medium, c.sub, Modifier.offset(17.dp, y - 9.dp))
            Spacer(Modifier.offset(y = y).padding(start = gutter).fillMaxWidth().height(1.dp).background(c.line))
        }
        if (day == today) {
            val y = hour * 1.25f + 26.dp
            Label("10:15", 13, semibold, c.red, Modifier.offset(17.dp, y - 9.dp))
            Spacer(Modifier.offset(y = y - 1.dp).padding(start = gutter).fillMaxWidth().height(2.dp).background(c.red))
            Spacer(Modifier.offset(gutter - 4.dp, y - 4.5.dp).size(9.dp).background(c.red, CircleShape))
        }
        val entries = events(day) + (booking ?: Event(slot,60,"Свободно","",3))
        entries.sortedBy { it.start }.forEach { item ->
            val own = item.start == slot
            val height = hour * (item.length / 60f) - 8.dp
            val y = hour * ((item.start - 540) / 60f) + 30.dp
            val bounds = Modifier.offset(y = y).padding(start = gutter).fillMaxWidth().height(height)
            if (own && booking == null && day >= today) {
                Row(bounds.clip(shape).background(c.tint).drawBehind {
                    val w = 1.4.dp.toPx()
                    drawRoundRect(c.primary.copy(alpha = .7f), Offset(w,w),
                        Size(size.width - 2*w, size.height - 2*w), CornerRadius(13.dp.toPx()),
                        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(),4.dp.toPx()))))
                }.testTag("open").clickable(role = Role.Button, onClick = open)
                    .padding(start = 16.dp, end = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label(item.title, 17, semibold, c.primary)
                        Spacer(Modifier.height(4.dp))
                        Label(item.range, 14, medium, c.sub)
                    }
                    Row(Modifier.background(c.solid, RoundedCornerShape(11.dp))
                        .padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Mark.Plus, Color.White, 18)
                        Spacer(Modifier.width(5.dp))
                        Label("Забронировать", 14, semibold, Color.White)
                    }
                }
            } else if (!own || booking != null) {
                val bg = c.wash(item.color)
                val card = bounds.clip(RoundedCornerShape(12.dp)).background(bg)
                Row(if (own) card.testTag("open").clickable(role = Role.Button, onClick = open) else card) {
                    Spacer(Modifier.fillMaxHeight().width(4.dp).background(c.colors[item.color]))
                    Column(Modifier.weight(1f).padding(horizontal = 13.dp, vertical = if (item.length < 60) 3.dp else 11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Label(item.title, 17, semibold, modifier = Modifier.weight(1f))
                            if (own) Icon(Mark.Check, c.primary, 19)
                        }
                        if (item.length >= 60) {
                            Spacer(Modifier.height(4.dp))
                            Label(item.range, 14, medium, c.sub)
                            Spacer(Modifier.weight(1f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Mark.Door, c.sub, 16)
                            Spacer(Modifier.width(6.dp))
                            Label(if (item.length < 60) "${item.room} · ${item.range}" else item.room,
                                14, color = c.sub, modifier = Modifier.weight(1f))
                            if (own && item.length >= 60) {
                                Icon(Mark.People, c.sub, 17)
                                Label(" $count", 14, medium, c.sub)
                            } else if (!own) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
                                    item.people.forEach { person ->
                                        val avatar = when (person) {
                                            "АК","АС","ДА" -> Color(0xffffd2af)
                                            "ИМ","МВ" -> Color(0xffcbc4fc)
                                            "ЕЛ","НК","КВ" -> Color(0xffb0dddd)
                                            else -> Color.White
                                        }
                                        Box(Modifier.size(29.dp).background(avatar, CircleShape)
                                            .border(1.5.dp, bg, CircleShape), Alignment.Center) {
                                            Label(person, 11, semibold, Color(0xff373448))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomPlan(seats: Int, color: Color) {
    Canvas(Modifier.size(50.dp,44.dp)) {
        val u = size.width / 50
        drawRoundRect(color.copy(alpha = .13f), Offset(6*u,12*u), Size(38*u,20*u), CornerRadius(5*u))
        drawRoundRect(color, Offset(6*u,12*u), Size(38*u,20*u), CornerRadius(5*u), style = Stroke(1.6f*u))
        val cols = seats / 2
        repeat(cols) { i ->
            val x = 25f + (i - (cols - 1) / 2f) * (if (cols == 2) 15f else 10f)
            for (y in listOf(6,38)) drawCircle(color, 3*u, Offset(x*u,y*u))
        }
    }
}

@Composable
private fun ColumnScope.Reservation(
    day: Int, event: Event, booked: Boolean, back: () -> Unit, name: String, edit: (String) -> Unit,
    room: Int, pick: (Int) -> Unit, duration: (Int) -> Unit, count: Int, adjust: (Int) -> Unit,
    confirm: () -> Unit
) {
    val c = Theme.current
    val valid = name.isNotBlank()
    Row(Modifier.fillMaxWidth().padding(start = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Tool(Mark.Back, "Назад к расписанию", Modifier.testTag("back"), click = back)
        Label(if (booked) "Моя бронь" else "Новая бронь", 24, semibold,
            modifier = Modifier.padding(start = 6.dp).semantics { heading() })
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
        if (booked) {
            Row(Modifier.fillMaxWidth().background(c.green.copy(alpha = .09f), shape)
                .padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Mark.Check, c.green)
                Label("Переговорная забронирована",16,semibold,c.green,Modifier.padding(start = 10.dp),2)
            }
            Spacer(Modifier.height(22.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label(date(day), 15, medium, c.sub, lines = 2)
                Spacer(Modifier.height(4.dp))
                Label(event.range, 27, semibold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Mark.Time, c.primary, 18)
                Label(" ${event.length} мин", 15, medium, c.primary)
            }
        }
        if (!booked) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().background(c.field, shape).padding(4.dp).selectableGroup()) {
                listOf(30,45,60).forEach { minutes ->
                    val selected = minutes == event.length
                    Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (selected) c.page else Color.Transparent)
                        .selectable(selected, role = Role.RadioButton) { duration(minutes) }, Alignment.Center) {
                        Label("$minutes мин", 15, semibold, if (selected) c.primary else c.sub)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Label("Название встречи", 15, medium, c.sub)
        Spacer(Modifier.height(8.dp))
        if (booked) Label(event.title, 20, semibold, lines = 3)
        else BasicTextField(value = name, onValueChange = { if (it.length <= 55) edit(it) },
            modifier = Modifier.fillMaxWidth().border(1.dp, if (valid) c.line else c.red, shape)
                .semantics { contentDescription = "Название встречи" }.padding(16.dp),
            textStyle = TextStyle(color = c.text, fontSize = 17.sp), singleLine = true,
            cursorBrush = SolidColor(c.primary), decorationBox = { input ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (!valid) Label("Укажите название", 16, color = c.red)
                        input()
                    }
                    Icon(Mark.Pen, c.sub, 19)
                }
            })
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.People, c.sub)
            Label("Участники", 17, medium, modifier = Modifier.weight(1f).padding(start = 10.dp))
            if (!booked) Tool(Mark.Minus,"Уменьшить число участников", Modifier.background(c.field,CircleShape),
                enabled = count > 1) { adjust(count - 1) }
            Box(Modifier.width(48.dp), Alignment.Center) { Label(count.toString(),18,semibold) }
            if (!booked) Tool(Mark.Plus,"Увеличить число участников", Modifier.background(c.field,CircleShape),
                enabled = count < 8) { adjust(count + 1) }
        }
        Spacer(Modifier.height(18.dp))
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        Spacer(Modifier.height(20.dp))
        Label(if (booked) "Переговорная" else "Свободные переговорные", 20, semibold)
        Spacer(Modifier.height(14.dp))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rooms.forEachIndexed { i, r ->
                val chosen = room == i
                val fits = r.seats >= count
                if (!booked || chosen) {
                    val row = Modifier.fillMaxWidth().clip(shape)
                        .background(if (chosen) c.tint else c.page)
                        .border(if (chosen) 1.6.dp else 1.dp, if (chosen) c.primary else c.line, shape)
                    Row((if (booked) row else row.selectable(chosen, enabled = fits, role = Role.RadioButton) { pick(i) })
                        .padding(horizontal = 15.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoomPlan(r.seats, if (chosen) c.primary else c.sub)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Label("${r.name}  ·  ${r.floor} этаж", 17, semibold, if (fits) c.text else c.sub)
                            Spacer(Modifier.height(3.dp))
                            val places = if (r.seats == 4) "4 места" else "${r.seats} мест"
                            Label("$places · " + if (fits) r.tools else "Мало мест", 14, color = c.sub, lines = 2)
                        }
                        if (!booked) Box(Modifier.size(23.dp).background(if (chosen) c.solid else c.page, CircleShape)
                            .border(1.6.dp, if (chosen) c.solid else c.sub.copy(alpha = .6f), CircleShape),
                            Alignment.Center) {
                            if (chosen) Icon(Mark.Check, Color.White, 16)
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
    Box(Modifier.padding(horizontal = 20.dp, vertical = 16.dp).fillMaxWidth().heightIn(min = 56.dp)
        .clip(shape).background(when { booked -> c.red.copy(alpha = .09f); valid -> c.solid; else -> c.field })
        .testTag("action").clickable(enabled = valid, role = Role.Button, onClick = confirm), Alignment.Center) {
        Label(if (booked) "Отменить бронь" else "Забронировать", 17, semibold,
            when { booked -> c.red; valid -> Color.White; else -> c.sub })
    }
}
