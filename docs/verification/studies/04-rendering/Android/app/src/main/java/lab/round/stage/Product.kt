package lab.round.stage

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val ink = Color(0xFF12190F)
private val olive = Color(0xFF27351D)
private val cream = Color(0xFFFFF6E6)
private val gold = Color(0xFFEDBD75)
private val bronze = Color(0xFFC48A48)
private val blush = Color(0xFFFFBFD1)
private val orange = Color(0xFFFF8A42)
private val tangerine = Brush.horizontalGradient(listOf(Color(0xFFFF9951), Color(0xFFFF853C)))

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(enabled = detail) { detail = false }
    Box(modifier.fillMaxSize().background(ink), contentAlignment = Alignment.TopCenter) {
        key(detail) {
            Column(Modifier.widthIn(max = 424.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (detail) Ticket(active, { detail = false }, { active = !active })
                else Playbill(active) { detail = true }
            }
        }
    }
}

@Composable
private fun Type(value: String, pt: Int, color: Color = cream, serif: Boolean = false,
                 tracking: Float = 0f, bold: Boolean = false) {
    BasicText(value, style = TextStyle(color = color, fontSize = pt.sp, letterSpacing = tracking.sp,
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal))
}

@Composable
private fun Strip(h: Int, content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = h.dp), horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
private fun Playbill(active: Boolean, open: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 749.dp)) {
        Canvas(Modifier.matchParentSize()) {
            val u = size.width / 424f
            scale(u, u, Offset.Zero) { velvet() }
        }
        Row(Modifier.padding(start = 27.dp, top = 26.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(25.dp)) {
                for (i in -4..4) rotate(i * 15f, Offset(center.x, size.height)) {
                    drawLine(orange, Offset(center.x, size.height), Offset(center.x, 0f), 1.7.dp.toPx())
                }
            }
            Spacer(Modifier.width(12.dp))
            Type("ПАРТЕР", 17, cream, tracking = 4f, bold = true)
        }
        Row(Modifier.padding(start = 11.dp, top = 29.dp), verticalAlignment = Alignment.CenterVertically) {
            Type("16", 226, blush, true, -12f)
            Column(Modifier.padding(start = 22.dp, top = 8.dp)) {
                Type("октября", 24, cream, true)
                Type("19:30", 32, orange, true)
            }
        }
        Canvas(Modifier.fillMaxWidth().aspectRatio(424f / 730f)) {
            val u = size.width / 424f
            clipRect { scale(u, u, Offset.Zero) { fan() } }
        }
        Column(Modifier.padding(start = 25.dp, top = 523.dp, end = 20.dp)) {
            Type("Полночный", 57, cream, true, -1.3f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Type("сад", 64, blush, true, -1.5f)
                Spacer(Modifier.width(30.dp))
                Column {
                    Type("Театр «Сфера»", 21, cream, bold = true)
                    Type("Большая сцена", 18, gold)
                }
            }
            Spacer(Modifier.height(13.dp))
            Type("Два акта     /     2 ч 10 мин", 17, cream, tracking = .6f)
        }
    }
    Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().heightIn(min = 93.dp)
        .testTag("open").clickable(role = Role.Button, onClick = open)) {
        Stub(true)
        Column(Modifier.align(Alignment.CenterStart).padding(start = 22.dp, end = 90.dp)) {
            Type(if (active) "Бронь оформлена" else "Открыть билет", 24, ink, true, bold = true)
            Spacer(Modifier.height(4.dp))
            Type(if (active) "Ряд 6   ·   Место 14" else "1 место   ·   3 200 ₽", 17, olive, bold = true)
        }
        Arrow(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp), false)
    }
}

@Composable
private fun Arrow(modifier: Modifier, back: Boolean) {
    Canvas(modifier.size(48.dp)) {
        val c = if (back) cream else ink
        val r = 12.dp.toPx() * if (back) -1f else 1f
        val end = center + Offset(r, 0f)
        drawLine(c, center - Offset(r, 0f), end, 2.dp.toPx())
        for (i in listOf(-1, 1)) drawLine(c, end, end - Offset(r * .7f, r * .7f * i), 2.dp.toPx())
    }
}

@Composable
private fun BoxScope.Stub(light: Boolean) {
    Canvas(Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        val fold = w - 78.dp.toPx()
        val line = if (light) olive.copy(alpha = .5f) else bronze
        drawRect(if (light) tangerine else Brush.horizontalGradient(listOf(Color(0xFF414A25), olive)))
        val d = 5.dp.toPx()
        drawRect(line, Offset(d, d), Size(w - d * 2, h - d * 2), style = Stroke(.8.dp.toPx()))
        drawLine(line, Offset(fold, 0f), Offset(fold, h), 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(d, d * .7f)))
        for (x in listOf(0f, fold, w)) for (y in listOf(0f, h)) drawCircle(ink, 8.dp.toPx(), Offset(x, y))
    }
}

@Composable
private fun Ticket(active: Boolean, back: () -> Unit, act: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 74.dp), contentAlignment = Alignment.Center) {
        Arrow(Modifier.align(Alignment.CenterStart).padding(start = 12.dp).testTag("back")
            .semantics { contentDescription = "Назад к афише" }.clickable(role = Role.Button, onClick = back), true)
        Type(if (active) "МОЙ БИЛЕТ" else "БРОНИРОВАНИЕ", 15, blush, tracking = 3f, bold = true)
    }
    Box(Modifier.fillMaxWidth().heightIn(min = 190.dp)) {
        Canvas(Modifier.matchParentSize()) {
            val u = size.width / 424f
            clipRect { scale(u, u, Offset.Zero) {
                velvet()
                translate(164f, -196f) { scale(.77f, .77f, Offset.Zero) { fan() } }
            } }
        }
        Column(Modifier.padding(start = 25.dp, top = 21.dp)) {
            Type("Полночный сад", 32, cream, true, -.9f)
            Spacer(Modifier.height(9.dp))
            Type("16 октября   /   19:30", 21, blush, bold = true)
            Spacer(Modifier.height(16.dp))
            Type("Театр «Сфера»", 17, cream)
            Type("Большая сцена", 17, gold)
        }
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 312.dp).padding(horizontal = 23.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(133.dp)) {
            Type("МЕСТО", 15, orange, tracking = 3f, bold = true)
            Type("14", 110, blush, true, -6f)
            Type("Партер", 24, cream, true)
            Type("Ряд 6", 23, gold, true)
        }
        Box(Modifier.weight(1f).aspectRatio(246f / 260f)) {
            Canvas(Modifier.matchParentSize()) {
                val u = size.width / 246f
                scale(u, u, Offset.Zero) { auditorium() }
            }
            Strip(45) { Type("СЦЕНА", 14, cream, tracking = 3f, bold = true) }
        }
    }
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 124.dp)) {
        Stub(false)
        Column(Modifier.align(Alignment.CenterStart).padding(start = 21.dp, end = 85.dp)) {
            Type(if (active) "Анна Л." else "Доступно 1 место", 23, serif = true, bold = true)
            Spacer(Modifier.height(8.dp))
            Type(if (active) "Бронь МС-614   ·   3 200 ₽" else "Стоимость   ·   3 200 ₽", 17, gold)
        }
        Canvas(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp).size(48.dp)) {
            for (i in -5..5) rotate(i * 13f, Offset(center.x, size.height * .84f)) {
                drawLine(gold, Offset(center.x, size.height * .84f),
                    Offset(center.x, size.height * (.12f + abs(i) * .05f)), 2.dp.toPx())
            }
        }
    }
    Spacer(Modifier.height(33.dp))
    Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().heightIn(min = 66.dp)
        .background(tangerine).testTag("action").semantics {
            stateDescription = if (active) "Бронь оформлена" else "Место свободно"
        }.clickable(role = Role.Button, onClickLabel = if (active) "Отменить бронь" else "Забронировать",
            onClick = act), contentAlignment = Alignment.Center) {
        Type(if (active) "Бронь оформлена" else "Забронировать", 21, ink, bold = true)
    }
    Strip(53) { Type("Демонстрация без оплаты", 15, blush) }
}

private fun DrawScope.velvet() {
    drawRect(Brush.radialGradient(listOf(Color(0xFF4D5A29), olive, ink), Offset(115f, 150f), 412f),
        size = Size(424f, 580f))
    for (i in 0..6) {
        val x = 305f + i * 18f
        val fold = Path().apply {
            moveTo(x, 0f)
            cubicTo(x + 1f, 115f, x + 42f, 188f, 442f, 237f)
            lineTo(445f, 0f); close()
        }
        drawPath(fold, Brush.horizontalGradient(listOf(ink, Color(0xFF667038), olive, ink), x, x + 49f))
        drawPath(fold, if (i == 0) gold else Color(0xFF717646), style = Stroke(if (i == 0) 3f else .7f))
    }
    val beam = Path().apply {
        moveTo(22f, 0f); lineTo(95f, 0f); lineTo(453f, 353f); lineTo(182f, 433f); close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(gold.copy(alpha = 0f), gold.copy(alpha = .14f)), 0f, 324f))
}

private fun point(degrees: Float, radius: Float): Offset {
    val a = degrees * PI / 180
    return Offset(cos(a).toFloat() * radius, sin(a).toFloat() * radius)
}

private fun DrawScope.fan() = translate(378f, 489f) {
    // Each pleat has a lit and a shaded side, with the same printed motif across both.
    val rib = 6.5f
    val first = 176f
    val n = 20
    val length = 294f
    val lacquer = Color(0xFF422A15)
    val coral = Color(0xFFB04F32)
    fun band(a: Float, b: Float, inner: Float, outer: Float): Path {
        val p = point(a, inner); val q = point(a, outer)
        val r = point(b, outer); val s = point(b, inner)
        return Path().apply {
            moveTo(p.x, p.y); lineTo(q.x, q.y); lineTo(r.x, r.y); lineTo(s.x, s.y); close()
        }
    }
    for (i in 0..n) {
        val a = first + rib * i
        drawLine(lacquer, Offset.Zero, point(a, 151f), 7f)
        drawLine(gold, Offset.Zero, point(a, 151f), 2.3f)
        if (i == n) break
        val b = a + rib
        val m = a + rib / 2
        val edge = length - if (i % 2 == 0) 0f else 3f
        drawPath(band(a, b, 131f, edge), Brush.linearGradient(
            listOf(Color(0xFF7D3520), orange, Color(0xFFFFB874), coral),
            point(a, 242f), point(b, 242f)))
        drawPath(band(a, b, 154f, 209f), if (i % 2 == 0) olive else Color(0xFF354322))
        drawPath(band(a, b, 263f, 279f), ink)
        drawPath(band(a, b, 281f, edge), blush)
        for (r in listOf(134f, 151f, 161f, 201f, 211f, 261f, 269f, 281f, edge))
            drawLine(gold, point(a, r), point(b, r), 1.1f)
        val tip = point(m, if (i % 2 == 0) 257f else 240f)
        val root = point(m, 173f)
        val l = point(a, 214f); val r = point(b, 214f)
        val plume = Path().apply {
            moveTo(root.x, root.y); lineTo(l.x, l.y); lineTo(tip.x, tip.y); lineTo(r.x, r.y); close()
        }
        drawPath(plume, if (i % 2 == 0) blush else gold)
        drawPath(plume, lacquer, style = Stroke(.8f))
        drawLine(coral, root, tip, .9f)
        drawCircle(ink, 3.4f, point(m, 215f))
        drawLine(lacquer.copy(alpha = .5f), point(a, 131f), point(a, edge), .9f)
        drawLine(cream.copy(alpha = .5f), point(m, 131f), point(m, edge), .9f)
    }
    for (a in listOf(first, first + rib * n)) {
        drawLine(lacquer, Offset.Zero, point(a, length + 3f), 15f)
        drawLine(gold, Offset.Zero, point(a, length + 3f), 11f)
        drawLine(olive, Offset.Zero, point(a, length + 3f), 6f)
        for (r in 30..290 step 16) drawCircle(gold, 1.5f, point(a, r.toFloat()))
    }
    val cord = Path().apply {
        moveTo(0f, 0f); cubicTo(-15f, 50f, -25f, 38f, -15f, 59f)
    }
    drawPath(cord, gold, style = Stroke(3f))
    for (i in -10..10) drawLine(if (i % 3 == 0) gold else orange,
        Offset(-15f + i * .26f, 65f), Offset(-15f + i, 117f - abs(i) * .4f), 1.5f)
    drawCircle(gold, 7f, Offset(-15f, 62f))
    drawCircle(gold, 15f, Offset.Zero)
    drawCircle(ink, 10f, Offset.Zero)
    drawCircle(blush, 5.5f, Offset.Zero)
}

private fun DrawScope.auditorium() {
    for (y in listOf(36f, 42f)) drawPath(Path().apply {
        moveTo(11f, y); cubicTo(75f, y + 19f, 171f, y + 19f, 235f, y)
    }, gold, style = Stroke(if (y == 36f) 2.2f else .8f))
    drawPath(Path().apply {
        moveTo(90f, 53f); lineTo(151f, 53f); lineTo(194f, 193f); lineTo(166f, 193f); close()
    }, Brush.verticalGradient(listOf(orange.copy(alpha = .03f), orange.copy(alpha = .32f)), 53f, 195f))
    for (row in 1..8) for (seat in 1..18) {
        val dx = (seat - 9.5f) * 12f + if (seat < 10) -4f else 4f
        val p = Offset(123f + dx, 90f + (row - 1) * 21f - dx * dx * .00164f)
        if (row == 6 && seat == 14) {
            drawCircle(ink, 10f, p)
            drawCircle(orange, 9f, p, style = Stroke(1.4f))
            drawCircle(blush, 5.4f, p)
        } else {
            drawCircle(Color(0xFF76814B), 3.9f, p)
            drawArc(gold, 0f, 180f, false, p - Offset(4f, 4f), Size(8f, 8f), style = Stroke(1f))
        }
    }
}
