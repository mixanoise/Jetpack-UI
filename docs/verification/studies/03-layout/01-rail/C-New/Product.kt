package lab.round.railb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Paper = Color(0xFFFFF0D1)
private val Ink = Color(0xFF0C3339)
private val Red = Color(0xFFB9311B)
private val Flame = Color(0xFFEB5325)
private val Gold = Color(0xFFFBC172)
private val Sea = Color(0xFF186567)
private val Blue = Color(0xFF6DA49D)
private val Mist = Color(0xFFA9C7B4)
private val Sand = Color(0xFFE8D8B8)
private val Muted = Color(0xFF536361)

@Composable
private fun Print(
    text: String, size: Int, color: Color = Ink, weight: Int = 800,
    tracking: Float = 0f, width: Float = 1f, slant: Float = 0f,
    modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start
) = BasicText(text, modifier, style = TextStyle(
    color = color, fontWeight = FontWeight(weight), fontSize = size.sp,
    letterSpacing = tracking.sp, textAlign = align, fontFeatureSettings = "tnum",
    textGeometricTransform = TextGeometricTransform(width, slant)
))

@Composable
private fun Modifier.press(label: String, click: () -> Unit): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    return drawWithContent {
        drawContent()
        if (pressed) drawRect(Ink.copy(alpha = .2f))
        if (focused) drawRect(Gold, style = Stroke(5.dp.toPx()))
    }.clickable(interactions, null, onClickLabel = label, role = Role.Button, onClick = click)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(enabled = detail) { detail = false }
    Box(modifier.fillMaxSize().background(Paper).drawWithCache {
        val seed = Random(70)
        val specks = List(12000) { Offset(seed.nextFloat() * size.width, seed.nextFloat() * size.height) }
        onDrawWithContent {
            drawContent()
            drawPoints(specks, PointMode.Points, Color(0x120F2121), .86.dp.toPx())
        }
    }, contentAlignment = Alignment.TopCenter) {
        key(detail) {
            Column(Modifier.widthIn(max = 530.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                Masthead(detail) { detail = false }
                if (detail) Coach(active) { active = !active }
                else Ticket(active) { detail = true }
            }
        }
    }
}

@Composable
private fun Masthead(detail: Boolean, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 76.dp).drawBehind {
        for (dy in listOf(1, 5)) {
            val y = size.height - dy.dp.toPx()
            drawLine(Ink, Offset(0f, y), Offset(size.width, y), if (dy == 1) 1.dp.toPx() else 2.dp.toPx())
        }
    }, Arrangement.SpaceBetween, Alignment.CenterVertically) {
        if (detail) Row(Modifier.testTag("back").heightIn(min = 48.dp).press("Вернуться к билету", back),
            verticalAlignment = Alignment.CenterVertically) {
            Arrow(Ink, true)
            Print("К билету", 19, modifier = Modifier.padding(start = 10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(45.dp, 30.dp)) {
                val u = size.width / 45
                scale(u, u, Offset.Zero) {
                    repeat(3) { i -> drawRect(Red, Offset(i * 6f, 5f + i * 6), Size(30f - i * 6, 4f)) }
                    val c = Offset(32f, 15f)
                    drawCircle(Red, 13f, c)
                    drawCircle(Paper, 8f, c)
                    drawCircle(Red, 4.5f, c)
                }
            }
            Print("ВОЯЖ", 31, Ink, 900, 1f, .93f, -.20f, Modifier.padding(start = 7.dp))
        }
        if (!detail) Print("БЛИЖАЙШАЯ ПОЕЗДКА", 14, Ink, 800, 1.2f, .91f)
    }
}

@Composable
private fun Arrow(color: Color, left: Boolean = false) = Canvas(Modifier.size(30.dp, 22.dp)) {
    rotate(if (left) 180f else 0f) {
        val tip = Offset(size.width - 3.dp.toPx(), center.y)
        drawLine(color, Offset(0f, center.y), tip, 3.dp.toPx())
        for (sign in listOf(-1, 1)) drawLine(color, tip,
            tip + Offset(-9.dp.toPx(), sign * 9.dp.toPx()), 3.dp.toPx(), StrokeCap.Square)
    }
}

@Composable
private fun Ticket(active: Boolean, open: () -> Unit) {
    Stop(true)
    Box(Modifier.fillMaxWidth().aspectRatio(424f / 370f)) {
        Canvas(Modifier.matchParentSize().clipToBounds()) {
            val u = size.width / 424
            scale(u, u, Offset.Zero) { mountains(); express() }
        }
        Column(Modifier.padding(start = 21.dp, top = 16.dp)) {
            Print("ПОЕЗД № 070", 15, Red, 900, 1.4f)
            Print("«Урал»", 41, Ink, 900, -.6f, .94f, -.14f)
        }
    }
    Stop(false)
    Row(Modifier.fillMaxWidth().background(Ink).heightIn(min = 48.dp).padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.weight(1f).height(1.dp).background(Blue))
        Print("Время местное", 17, Paper, 500, .6f, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.weight(1f).height(1.dp).background(Blue))
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 174.dp).padding(horizontal = 21.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(90.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Print("ВАГОН", 15, Ink, 800, 2f)
            Print("04", 62, Ink, 900, -1f, .88f)
        }
        Canvas(Modifier.padding(horizontal = 18.dp).width(2.dp).height(122.dp)) {
            repeat(12) { drawRect(Muted, Offset(0f, it * size.height / 12), Size(1.3.dp.toPx(), size.height / 23)) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Print(if (active) "Место 12 у окна" else "Место не выбрано", 23, if (active) Sea else Ink, 800)
            val label = if (active) "К схеме вагона" else "Выбрать место"
            Row(Modifier.testTag("open").fillMaxWidth().heightIn(min = 62.dp)
                .background(if (active) Sea else Red).press(label, open).padding(horizontal = 17.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Print(label, 21, Paper, 800, modifier = Modifier.weight(1f))
                Arrow(Paper)
            }
        }
    }
}

@Composable
private fun Stop(departure: Boolean) {
    val color = if (departure) Ink else Paper
    Row(Modifier.fillMaxWidth().heightIn(min = 98.dp).background(if (departure) Paper else Ink)
        .semantics(mergeDescendants = true) {}.drawBehind {
            val c = Offset(size.width * .4f, center.y)
            drawLine(color, c, Offset(c.x, if (departure) size.height else 0f), size.width / 106)
            drawCircle(color, 10.dp.toPx(), c)
            drawCircle(if (departure) Paper else Ink, 6.8.dp.toPx(), c)
            drawCircle(if (departure) Red else Gold, 4.4.dp.toPx(), c)
        }, verticalAlignment = Alignment.CenterVertically) {
        Print(if (departure) "18:15" else "06:40", 59, color, 900, -1.9f, .94f,
            modifier = Modifier.fillMaxWidth(.4f).padding(start = 18.dp))
        Column(Modifier.weight(1f).padding(start = 23.dp, end = 10.dp)) {
            Print(if (departure) "Казань" else "Екатеринбург", 35, color, 900, -.6f, .88f)
            Print(if (departure) "18 мая  ·  Отправление" else "19 мая  ·  Прибытие", 17, color, 500)
        }
    }
}

private fun DrawScope.shape(color: Color, vararg p: Int) {
    drawPath(Path().apply {
        moveTo(p[0].toFloat(), p[1].toFloat())
        for (i in 2 until p.size step 2) lineTo(p[i].toFloat(), p[i + 1].toFloat())
        close()
    }, color)
}

private fun DrawScope.mountains(route: Boolean = true) {
    if (route) drawPath(Path().apply {
        moveTo(169.6f, 0f); lineTo(169.6f, 10f)
        cubicTo(169.6f, 36f, 185f, 52f, 212f, 52f); lineTo(336f, 52f)
    }, Ink, style = Stroke(4f))
    repeat(2) { drawRect(Ink, Offset((if (route) 208f else 252f) + it * 25, 41f - it * 8), Size(120f, 2.5f)) }
    drawCircle(Flame, 61f, Offset(337f, 69f))
    repeat(4) { drawRect(Paper, Offset(283f - it * 15, 75f + it * 7), Size(152f, 1.4f + it)) }
    val peak = if (route) 69 else 97
    shape(Mist, 0,150, 55,116, 92,126, 170,peak, 195,peak+20, 215,peak+14, 241,116, 350,84, 424,56, 424,230, 0,230)
    shape(Paper, 114,peak+45, 170,peak, 194,peak+21, 170,peak+15, 162,peak+25, 161,peak+17)
    shape(Blue, 0,108, 58,133, 126,117, 226,135, 298,58, 320,77, 330,74, 391,121, 424,109, 424,250, 0,250)
    shape(Sea, 298,58, 320,77, 330,74, 393,121, 395,190, 268,184, 305,136, 290,139, 315,102, 294,116, 303,96, 289,102)
    shape(Paper, 230,131, 298,58, 320,77, 330,74, 358,98, 329,85, 331,94, 308,80, 304,88, 298,73, 273,109, 277,95)
    shape(Sea, 0,123, 80,162, 211,132, 265,159, 335,139, 424,82, 424,276, 0,276)
    shape(Ink, 0,173, 100,194, 385,154, 424,130, 424,370, 0,370)
    repeat(27) { i ->
        val x = 262 + i * 7
        val y = 175 - i * i / 15
        val h = 13 + i * 17 % 23
        shape(Ink, x-6,y, x,y-h, x+6,y)
    }
}

private fun DrawScope.express() {
    // The railway and the two ends of the itinerary share the same gauge line.
    shape(Sea, 0,307, 424,207, 424,243, 0,370)
    shape(Ink, 0,328, 424,216, 424,235, 0,364)
    shape(Gold, 0,350, 424,228, 424,230, 0,357)
    shape(Paper, 0,323, 424,215, 424,217, 0,329)
    drawPath(Path().apply {
        moveTo(169.6f, 370f); cubicTo(169.6f, 339f, 191f, 327f, 225f, 314f); lineTo(424f, 239f)
    }, Paper, style = Stroke(4f))
    repeat(3) { i -> shape(Blue, 244+i*25,319-i*3, 424,247+6*i, 424,249+6*i) }
    // Coaches recede to the pass.
    shape(Ink, 132,131, 424,183, 424,219, 132,295)
    shape(Mist, 154,136, 424,183, 424,186, 154,147)
    shape(Flame, 142,156, 424,188, 424,207, 142,239)
    shape(Paper, 147,166, 424,190, 424,200, 147,210)
    repeat(16) { i ->
        val a = 1f / (1f + .25f * i)
        val x = (486 - 264 * a).toInt()
        val w = (33 * a * a).toInt().coerceAtLeast(2)
        val y = (195 - 20 * a).toInt()
        val b = (195 + 11 * a).toInt()
        shape(Ink, x,y, x+w,y+1, x+w,b-1, x,b)
        if (i % 4 == 0) shape(Ink, x-5,y-12, x-3,y-12, x-3,b+24, x-5,b+24)
    }
    for (x in listOf(62, 135, 172, 217, 245, 310, 330, 375, 392)) {
        val r = (475 - x) / 15f
        val c = Offset(x.toFloat(), 322f - .25f * x - r)
        drawCircle(Ink, r, c); drawCircle(Blue, r * .75f, c); drawCircle(Ink, r * .6f, c); drawCircle(Gold, r * .2f, c)
    }
    // Rounded streamliner, low viewpoint, vanishing fins and a chrome headlamp.
    drawPath(Path().apply {
        moveTo(20f, 300f); cubicTo(-4f, 252f, 46f, 163f, 85f, 132f)
        cubicTo(112f, 108f, 157f, 116f, 214f, 142f)
        lineTo(219f, 255f); lineTo(49f, 310f); close()
    }, Ink)
    drawPath(Path().apply {
        moveTo(29f, 236f); cubicTo(88f, 97f, 110f, 109f, 213f, 144f)
        lineTo(216f, 175f); cubicTo(117f, 157f, 88f, 202f, 29f, 236f)
    }, Blue)
    shape(Paper, 55,186, 87,144, 116,130, 165,132, 120,137, 95,151)
    shape(Ink, 62,190, 88,155, 116,145, 103,179)
    shape(Ink, 113,178, 125,144, 151,145, 147,173)
    shape(Ink, 159,173, 162,146, 184,149, 184,174)
    shape(Sea, 88,160, 101,154, 76,181, 71,182)
    shape(Red, 18,251, 64,210, 216,191, 219,248, 24,301)
    drawPath(Path().apply {
        moveTo(17f, 267f); cubicTo(10f, 206f, 67f, 176f, 127f, 177f)
        lineTo(216f, 179f); lineTo(217f, 202f)
        cubicTo(120f, 205f, 73f, 235f, 48f, 284f); close()
    }, Flame)
    shape(Paper, 83,188, 110,181, 207,182, 118,186)
    repeat(3) { i ->
        shape(Paper, 71,227+11*i, 217,211+6*i, 217,214+6*i, 71,234+11*i)
        shape(Gold, 25,250+10*i, 43,234+11*i, 44,242+11*i, 24,256+10*i)
    }
    shape(Ink, 46,268, 105,251, 94,287, 42,300)
    repeat(4) { i -> shape(Blue, 51,271+i*6, 98-i*2,257+i*6, 97-i*2,259+i*6, 51,273+i*6) }
    val lamp = Offset(57f, 226f)
    drawCircle(Ink, 26f, lamp); drawCircle(Gold, 21f, lamp); drawCircle(Red, 18f, lamp)
    drawCircle(Paper, 14f, lamp); drawCircle(Color.White, 8f, lamp - Offset(3f, 3f))
    shape(Paper, 14,296, 41,304, 218,250, 218,254, 42,312, 14,304)
}

private enum class Place(val label: String, val fill: Color, val line: Color) {
    Free("Свободно", Paper, Red), Taken("Занято", Sand, Muted), Chosen("Выбрано", Sea, Paper)
}

@Composable
private fun Coach(active: Boolean, change: () -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(424f / 184f)) {
        Canvas(Modifier.matchParentSize().clipToBounds()) {
            val u = size.width / 424
            scale(u, u, Offset.Zero) { mountains(false) }
        }
        Column(Modifier.padding(start = 21.dp, top = 14.dp)) {
            Print("Вагон 04", 49, Ink, 900, -1f, .94f, -.13f)
            Print("Сидячий  ·  № 070 «Урал»", 18, Ink, 700)
        }
    }
    Row(Modifier.background(Ink).fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 20.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        for (place in Place.entries) Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(23.dp)) {
                drawRoundRect(place.fill, cornerRadius = CornerRadius(4.dp.toPx()))
                if (place != Place.Taken) selectionMark(place)
                else drawRoundRect(place.line, Offset(3.dp.toPx(), 3.dp.toPx()),
                    Size(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()),
                    CornerRadius(2.dp.toPx()), style = Stroke(2.dp.toPx()))
                if (place == Place.Taken) stripes()
            }
            Print(place.label, 16, Paper, 600, modifier = Modifier.padding(start = 7.dp))
        }
    }
    Windows(false, active)
    for (r in 0..3) {
        if (r == 2) Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 33.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Arrow(Red, true)
            Print("ХОД ПОЕЗДА", 15, Red, 900, 2f, modifier = Modifier.padding(horizontal = 13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(3) { Spacer(Modifier.fillMaxWidth(1f - .14f * it).height(2.dp).background(Red)) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            repeat(3) { i ->
                val n = 9 + i * 4 + r
                val state = if (n != 12) Place.Taken else if (active) Place.Chosen else Place.Free
                Seat(n, state, Modifier.weight(1f))
            }
        }
    }
    Windows(true, active)
    Row(Modifier.fillMaxWidth().background(Ink).padding(horizontal = 20.dp).heightIn(min = 160.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Print("МЕСТО", 14, Paper, 800, 2f)
            Print("12", 52, Gold, 900, -1f)
            Print("У окна", 19, Paper, 700)
        }
        Column(Modifier.weight(2f), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(11.dp)) {
            val label = if (active) "Место 12 выбрано" else "Выбрать место 12"
            Row(Modifier.testTag("action").fillMaxWidth().heightIn(min = 64.dp)
                .background(if (active) Sea else Red).border(1.5.dp, if (active) Mist else Gold)
                .semantics { selected = active }
                .press(if (active) "Отменить выбор места" else label, change).padding(horizontal = 10.dp),
                Arrangement.Center, Alignment.CenterVertically) {
                if (active) Canvas(Modifier.padding(end = 8.dp).size(24.dp)) { selectionMark(Place.Chosen) }
                Print(label, 21, Paper, 800, width = .95f, align = TextAlign.Center)
            }
            Print(if (active) "Нажмите ещё раз для отмены" else "Осталось одно место",
                16, Paper, 500, align = TextAlign.Center)
        }
    }
}

@Composable
private fun Windows(bottom: Boolean, active: Boolean) {
    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
        val u = 1.dp.toPx()
        val span = (size.width - 40*u) / 3
        val y = if (bottom) size.height - 10*u else 0f
        drawRect(Ink, Offset(0f, y), Size(size.width, 10*u))
        repeat(3) { i ->
            val x = 20*u + span * (i + .5f)
            val choice = bottom && i == 0
            drawRoundRect(if (choice) Gold else Mist, Offset(x - span * .33f, y + 2*u),
                Size(span * .66f, 6*u), CornerRadius(3*u))
            if (choice) drawPath(Path().apply {
                moveTo(x, y - 12*u); lineTo(x - 11*u, y); lineTo(x + 11*u, y); close()
            }, if (active) Sea else Red)
        }
    }
}

@Composable
private fun Seat(n: Int, place: Place, modifier: Modifier) {
    val number = n.toString().padStart(2, '0')
    Row(modifier.padding(horizontal = 12.dp, vertical = 6.dp).heightIn(min = 62.dp)
        .clearAndSetSemantics {
            contentDescription = "Место " + n + (if (n == 12) " у окна, " else ", ") + place.label
        }.drawBehind {
            val u = 1.dp.toPx()
            val radius = CornerRadius(10*u)
            val edge = if (place == Place.Chosen) Ink else place.line
            drawRoundRect(place.fill, cornerRadius = radius)
            drawRoundRect(edge, cornerRadius = radius, style = Stroke(if (place == Place.Free) 3*u else 1.6f*u))
            for (y in listOf(0f, size.height - 6*u)) drawRoundRect(edge,
                Offset(8*u, y), Size(size.width - 16*u, 6*u), CornerRadius(3*u))
            drawRoundRect(edge, Offset(size.width - 13*u, 0f), Size(13*u, size.height), CornerRadius(6*u))
            if (place == Place.Taken) stripes()
        }.padding(end = 10.dp), Arrangement.Center, Alignment.CenterVertically) {
        if (place != Place.Taken) Canvas(Modifier.padding(end = 4.dp).size(20.dp)) { selectionMark(place) }
        Print(number, 26, place.line, 900)
    }
}

private fun DrawScope.stripes() {
    val s = size.height / 8
    repeat(6) { i ->
        val y = (i + 1.5f) * s
        drawLine(Sand, Offset(size.width - s * 1.4f, y + s * .6f), Offset(size.width - s * .3f, y), s * .22f)
    }
}

private fun DrawScope.selectionMark(place: Place) {
    val w = size.width
    if (place == Place.Free) {
        drawCircle(Red, w * .3f, style = Stroke(w * .12f))
        return
    }
    drawPath(Path().apply {
        moveTo(.14f*w, .5f*w); lineTo(.4f*w, .75f*w); lineTo(.86f*w, .24f*w)
    }, Paper, style = Stroke(w * .14f, cap = StrokeCap.Square))
}
