package lab.round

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

private val ink = Color(0xFF110E16)
private val wine = Color(0xFF381625)
private val cream = Color(0xFFFFF0D5)
private val gold = Color(0xFFEAC185)
private val bronze = Color(0xFFA56840)
private val blush = Color(0xFFE7BFB2)
private val brass = Brush.horizontalGradient(listOf(Color(0xFFD8A365), Color(0xFFFFE2AA), Color(0xFFE4AE6C)))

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
private fun Rule(width: Int) {
    Canvas(Modifier.width(width.dp).height(14.dp)) {
        drawLine(bronze, Offset(0f, center.y), Offset(size.width, center.y), 0.85.dp.toPx())
        rotate(45f) { drawRect(gold, center - Offset(3.dp.toPx(), 3.dp.toPx()), Size(6.dp.toPx(), 6.dp.toPx())) }
    }
}

@Composable
private fun Playbill(active: Boolean, open: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(wine, ink)))) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(424f / 550f)) {
            val unit = size.width / 424f
            scale(unit, unit, Offset.Zero) { portrait() }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Strip(70) {
                Rule(45)
                Spacer(Modifier.width(15.dp))
                Type("ПАРТЕР", 17, gold, tracking = 5f, bold = true)
                Spacer(Modifier.width(10.dp))
                Rule(45)
            }
            Spacer(Modifier.height(316.dp))
            Strip(64) { Type("Полночный", 58, serif = true, tracking = -1.5f) }
            Strip(64) {
                Rule(69)
                Spacer(Modifier.width(20.dp))
                Type("сад", 59, serif = true)
                Spacer(Modifier.width(20.dp))
                Rule(69)
            }
            Strip(56) { Type("Театр «Сфера»   ·   Большая сцена", 18, gold) }
        }
    }
    Row(Modifier.padding(horizontal = 27.dp).fillMaxWidth().heightIn(min = 123.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        Type("16", 60, cream, true)
        Type("октября", 23, cream, true)
        Box(Modifier.width(1.dp).height(42.dp).background(bronze))
        Type("19:30", 35, cream, true)
    }
    Strip(30) { Type("Два акта     /     2 ч 10 мин", 17, blush, tracking = 0.6f) }
    Spacer(Modifier.height(27.dp))
    Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().heightIn(min = 93.dp)
        .testTag("open").clickable(role = Role.Button, onClick = open)) {
        Stub(true)
        Column(Modifier.align(Alignment.CenterStart).padding(start = 22.dp, end = 90.dp)) {
            Type(if (active) "Бронь оформлена" else "Открыть билет", 24, ink, true, bold = true)
            Spacer(Modifier.height(4.dp))
            Type(if (active) "Ряд 6   ·   Место 14" else "1 место   ·   3 200 ₽", 17, wine, bold = true)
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
        val line = if (light) wine.copy(alpha = .5f) else bronze
        drawRect(if (light) brass else Brush.horizontalGradient(listOf(Color(0xFF52202D), wine)))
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
        Type(if (active) "МОЙ БИЛЕТ" else "БРОНИРОВАНИЕ", 15, gold, tracking = 3f, bold = true)
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp).heightIn(min = 140.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Type("Полночный сад", 32, serif = true, tracking = -.8f)
            Spacer(Modifier.height(10.dp))
            Type("Театр «Сфера»", 18, gold)
            Type("Большая сцена", 16, blush)
        }
        Box(Modifier.padding(horizontal = 14.dp).width(1.dp).height(86.dp).background(bronze))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Type("16", 40, serif = true)
            Type("октября", 16, blush)
            Type("19:30", 23, gold, true)
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(424f / 278f)) {
        Canvas(Modifier.matchParentSize()) {
            val unit = size.width / 424f
            scale(unit, unit, Offset.Zero) { auditorium() }
        }
        Strip(53) { Type("СЦЕНА", 15, gold, tracking = 4f, bold = true) }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 96.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        Type("Партер", 25, serif = true)
        Rule(25)
        Type("Ряд 6", 22, serif = true)
        Rule(25)
        Type("Место 14", 22, serif = true)
    }
    Spacer(Modifier.height(9.dp))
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
        .background(brass).testTag("action").semantics {
            stateDescription = if (active) "Бронь оформлена" else "Место свободно"
        }.clickable(role = Role.Button, onClickLabel = if (active) "Отменить бронь" else "Забронировать",
            onClick = act), contentAlignment = Alignment.Center) {
        Type(if (active) "Бронь оформлена" else "Забронировать", 21, ink, bold = true)
    }
    Strip(53) { Type("Демонстрация без оплаты", 15, blush) }
}

private fun DrawScope.curtains() {
    for (side in listOf(1f, -1f)) scale(side, 1f, Offset(212f, 0f)) {
        for (i in 0..6) {
            val x = 108f - 18f * i
            val t = 28f - 5.5f * i
            val fold = Path().apply {
                moveTo(-6f, 0f); lineTo(x, 0f)
                cubicTo(x - 4f, 125f, t + 25f, 174f, t, 207f)
                cubicTo(t + 23f, 251f, x - 35f, 355f, x - 42f, 460f)
                lineTo(-6f, 460f); close()
            }
            drawPath(fold, Brush.verticalGradient(listOf(Color(0xFF3D0B1A), Color(0xFF981F39),
                Color(0xFF510B21), Color(0xFFA3253B), Color(0xFF260D1B)), 0f, 460f))
            drawPath(fold, Color(0xFF35091B), style = Stroke(10f))
            drawPath(fold, if (i == 0) gold else Color(0xFFC3454D), style = Stroke(1.4f))
        }
        drawLine(brush = brass, start = Offset(0f, 218f), end = Offset(32f, 205f), strokeWidth = 7f)
        drawLine(gold, Offset(29f, 205f), Offset(40f, 231f), 1.7f)
        drawCircle(gold, 4f, Offset(40f, 232f))
        for (x in 35..45 step 2) drawLine(gold, Offset(40f, 237f), Offset(x.toFloat(), 256f), 1.1f)
    }
}

private fun DrawScope.portrait() {
    val moon = Offset(212f, 213f)
    drawRect(Brush.radialGradient(listOf(Color(0xFFB06050), wine, ink), moon, 245f))
    drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFEAB7), Color(0xFFF2AC6E), Color(0xFFB55846)), 80f, 345f), 122f, moon)
    for (r in listOf(128f, 134f, 151f)) drawCircle(gold, r, moon, style = Stroke(.8f))
    for (j in 0..71) rotate(j * 5f, moon) {
        drawLine(gold, Offset(212f, 79f), Offset(212f, if (j % 3 == 0) 62f else 72f), .8f)
    }
    curtains()
    // A cut-paper profile against the moon.
    val head = Path().apply {
        moveTo(86f, 379f); cubicTo(111f, 326f, 219f, 344f, 202f, 269f)
        cubicTo(197f, 251f, 164f, 272f, 164f, 252f)
        lineTo(166f, 244f); lineTo(161f, 241f); lineTo(164f, 237f)
        lineTo(158f, 234f); lineTo(161f, 226f)
        cubicTo(160f, 222f, 141f, 224f, 151f, 213f)
        lineTo(165f, 193f); cubicTo(166f, 188f, 159f, 184f, 164f, 171f)
        cubicTo(190f, 107f, 273f, 114f, 289f, 176f)
        cubicTo(340f, 183f, 336f, 248f, 294f, 247f)
        cubicTo(243f, 279f, 271f, 304f, 320f, 323f)
        lineTo(350f, 390f); close()
    }
    drawPath(head, ink)
    drawPath(head, Color(0xFF592233), style = Stroke(1.2f))
    drawPath(Path().apply {
        moveTo(170f, 192f); lineTo(155f, 184f); lineTo(178f, 190f); close()
    }, ink)
    for (i in 0..6) {
        val z = i * 5f
        drawPath(Path().apply {
            moveTo(173f + z, 155f - z * .4f)
            cubicTo(216f + z, 131f, 226f + z, 237f, 291f + z * .6f, 203f - z * .5f)
        }, if (i == 1) bronze else wine, style = Stroke(1.5f))
    }
    drawLine(gold, Offset(236f, 212f), Offset(236f, 271f), 1.4f)
    for (y in listOf(214f, 224f, 234f)) drawCircle(gold, 3f, Offset(236f, y))
    translate(236f, 266f) { scale(1f, 2.5f, Offset.Zero) {
        rotate(45f, Offset.Zero) { drawRect(gold, Offset(-5f, -5f), Size(10f, 10f)) }
    } }
    for (s in listOf(-1f, 1f)) scale(s, 1f, Offset(212f, 0f)) {
        for (j in 0..7) {
            val k = j * 12f
            drawPath(Path().apply {
                moveTo(161f, 397f)
                cubicTo(160f, 352f, 47f + k, 333f, 58f + k, 219f + k)
                cubicTo(64f + k, 318f + k * .4f, 199f, 322f, 161f, 397f)
            }, if (j % 2 == 0) Color(0xFF226060) else Color(0xFF103138))
        }
    }
    flower(278f, 172f, .56f)
    flower(100f, 299f, .89f)
    flower(154f, 349f, .49f)
    flower(305f, 320f, 1.12f)
    flower(346f, 265f, .39f)
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, ink), 326f, 395f), Offset(0f, 326f), Size(424f, 224f))
}

private fun DrawScope.flower(x: Float, y: Float, radius: Float) = translate(x, y) {
    scale(radius, radius, Offset.Zero) {
        val petal = Path().apply {
            moveTo(0f, 0f); cubicTo(-4f, -18f, -29f, -33f, 0f, -48f)
            cubicTo(29f, -33f, 4f, -18f, 0f, 0f)
        }
        for (i in 0..7) rotate(i * 45f + 17f, Offset.Zero) {
            drawPath(petal, Brush.verticalGradient(listOf(Color(0xFFFFBA92), Color(0xFFCA4451), wine), -48f, -2f))
            drawPath(petal, gold, style = Stroke(.9f))
            drawLine(blush, Offset.Zero, Offset(0f, -37f), .75f)
        }
        drawCircle(gold, 8f, Offset.Zero)
        drawCircle(wine, 4f, Offset.Zero)
    }
}

private fun DrawScope.auditorium() {
    clipRect(0f, 0f, 424f, 278f) {
        drawRect(Brush.radialGradient(listOf(wine, ink), Offset(212f, 40f), 229f))
        scale(.57f, .54f, Offset(0f, 0f)) {
            clipRect(0f, 0f, 210f, 460f) { curtains() }
        }
        scale(-.57f, .54f, Offset(0f, 0f)) {
            translate(-424f / .57f, 0f) { clipRect(0f, 0f, 210f, 460f) { curtains() } }
        }
        for (y in listOf(39f, 46f)) drawPath(Path().apply {
            moveTo(68f, y); cubicTo(140f, y + 24f, 284f, y + 24f, 356f, y)
        }, gold, style = Stroke(if (y == 39f) 2.5f else .8f))
        drawPath(Path().apply {
            moveTo(190f, 57f); lineTo(234f, 57f); lineTo(313f, 202f); lineTo(279f, 206f); close()
        }, Brush.verticalGradient(listOf(gold.copy(alpha = .04f), gold.copy(alpha = .34f)), 57f, 206f))
        for (row in 1..8) for (seat in 1..18) {
            val dx = (seat - 9.5f) * 16f + if (seat < 10) -12f else 12f
            val p = Offset(212f + dx, 94f + (row - 1) * 22f - dx * dx * .00091f)
            if (row == 6 && seat == 14) {
                drawCircle(gold, 10f, p, style = Stroke(1.5f))
                drawCircle(cream, 6f, p)
            } else {
                drawCircle(Color(0xFF9E5962), 4.8f, p)
                drawArc(blush.copy(alpha = .75f), 0f, 180f, false, p - Offset(5f, 5f), Size(10f, 10f), style = Stroke(1.2f))
            }
        }
    }
}
