package lab.round.cruxb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val Paper = Color(0xFFF6F5ED)
private val Ink = Color(0xFF171815)
private val PaintOrange = Color(0xFFFF5D28)
private val Wall = Color(0xFFDAD9CF)
private val Unfinished = Color(0xFFCDCDC4)

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var topped by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    val back = { detail = false }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(enabled = detail, onBack = back)
    BoxWithConstraints(modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
        val h = if (constraints.hasBoundedHeight) maxHeight else 870.dp
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().heightIn(min = 74.dp).padding(horizontal = 20.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                if (detail) Row(
                    Modifier.testTag("back").press("К тренировке", back).heightIn(min = 50.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Symbol("back", 26)
                    Type("К тренировке", 18, Modifier.padding(start = 10.dp), weight = 700)
                } else Brand()
                if (detail) Brand() else Caption("ТРЕНИРОВКА")
            }
            Rule(2)
            if (detail) {
                Row(Modifier.fillMaxWidth().heightIn(min = 106.dp).padding(horizontal = 20.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Type("РАЗЛОМ", 58, Modifier.semantics { heading() }, tight = true)
                    Type("6B", 40, Modifier.background(PaintOrange).padding(horizontal = 14.dp, vertical = 1.dp))
                }
                RouteWall(topped, Modifier.fillMaxWidth().height((h - 316.dp).coerceAtLeast(494.dp)))
                Record(topped) { topped = !topped }
            } else {
                Row(Modifier.fillMaxWidth().heightIn(min = 110.dp).padding(horizontal = 20.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Type("БЛОК", 79, Modifier.clearAndSetSemantics {
                        heading()
                        contentDescription = "Зал «Блок»"
                    }, tight = true)
                    Type("Сектор C", 25, weight = 700)
                }
                Row(Modifier.fillMaxWidth().height((h - 424.dp).coerceAtLeast(410.dp))) {
                    Tally(if (topped) 4 else 3, Modifier.fillMaxHeight().fillMaxWidth(.255f))
                    Challenge(topped, Modifier.weight(1f).fillMaxHeight()) { detail = true }
                }
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Box(Modifier.heightIn(min = 68.dp), contentAlignment = Alignment.CenterStart) {
                        Caption("ЕЩЁ В СЕКТОРЕ")
                    }
                    Rule(2)
                    Other("6A", "Дуга", true)
                    Rule(1)
                    Other("6C", "Ветер", false)
                    Rule(2)
                }
            }
        }
    }
}

@Composable
private fun Type(text: String, pt: Int, mod: Modifier = Modifier, ink: Color = Ink,
                 weight: Int = 900, tight: Boolean = false) {
    BasicText(text, mod, style = TextStyle(color = ink, fontSize = pt.sp, fontWeight = FontWeight(weight),
        fontFamily = FontFamily.SansSerif, letterSpacing = (if (tight) -.048f * pt else 0f).sp))
}

@Composable
private fun Caption(text: String, color: Color = Ink) {
    BasicText(text, style = TextStyle(color = color, fontFamily = FontFamily.Monospace,
        fontSize = 15.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold))
}

@Composable
private fun Rule(dp: Int) = Spacer(Modifier.fillMaxWidth().height(dp.dp).background(Ink))

@Composable
private fun Modifier.press(label: String, onTap: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return this.then(if (focused) Modifier.border(3.dp, Color(0xFF376AFF)) else Modifier)
        .clickable(source, null, role = Role.Button, onClickLabel = label, onClick = onTap)
        .graphicsLayer { alpha = if (down) .75f else 1f }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(41.dp, 28.dp)) {
            val u = size.width / 41f
            repeat(3) { i ->
                val x = (i * 11 + 4) * u
                drawLine(PaintOrange, Offset(x, size.height), Offset(x + 12 * u, 0f), 8 * u)
            }
        }
        Type("ЗАЦЕП", 30, Modifier.padding(start = 8.dp), tight = true)
    }
}

@Composable
private fun Symbol(id: String, side: Int, color: Color = Ink) {
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 24f, Offset.Zero) {
            fun line(x: Int, y: Int, a: Int, b: Int) = drawLine(color,
                Offset(x.toFloat(), y.toFloat()), Offset(a.toFloat(), b.toFloat()), 2.5f, StrokeCap.Square)
            when (id) {
                "back" -> { line(3, 12, 22, 12); line(3, 12, 11, 4); line(3, 12, 11, 20) }
                "open" -> { line(4, 20, 20, 4); line(4, 4, 20, 4); line(20, 4, 20, 20) }
                "done" -> { line(3, 12, 9, 18); line(9, 18, 21, 5) }
                "plan" -> drawCircle(color, 8f, Offset(12f, 12f), style = Stroke(2.5f))
                "flag" -> { line(5, 3, 5, 21); drawPath(poly(5, 2, 21, 2, 17, 8, 21, 14, 5, 14), color) }
                "undo" -> {
                    line(3, 8, 9, 2); line(3, 8, 9, 14)
                    drawPath(Path().apply { moveTo(3f, 8f); lineTo(14f, 8f)
                        cubicTo(24f, 8f, 24f, 21f, 14f, 21f); lineTo(8f, 21f) }, color, style = Stroke(2.5f))
                }
            }
        }
    }
}

@Composable
private fun Tally(n: Int, modifier: Modifier) {
    Column(modifier.padding(top = 8.dp).clearAndSetSemantics { contentDescription = "Пройдено $n из 6 трасс" },
        horizontalAlignment = Alignment.CenterHorizontally) {
        Type("Пройдено", 16, weight = 700)
        Row(verticalAlignment = Alignment.Bottom) {
            Type("$n", 67, tight = true)
            Type("/ 6", 23, Modifier.padding(bottom = 10.dp, start = 2.dp))
        }
        Canvas(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 21.dp).padding(top = 12.dp)) {
            val w = size.width
            val dy = (size.height + 7.dp.toPx()) / 6
            repeat(6) { i ->
                val y = size.height - i * dy
                val h = dy - 7.dp.toPx()
                val dx = w * .21f
                drawPath(Path().apply {
                    moveTo(0f, y); lineTo(dx, y - h); lineTo(w, y - h); lineTo(w - dx, y); close()
                }, if (i < n) PaintOrange else Unfinished)
            }
        }
    }
}

@Composable
private fun Challenge(done: Boolean, modifier: Modifier, open: () -> Unit) {
    Column(modifier.testTag("open").press("Открыть схему трассы", open)) {
        Box(Modifier.fillMaxWidth().weight(1f).clipToBounds().background(Ink)) {
            CloseUp(Modifier.matchParentSize())
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Type("6B", 56, ink = Paper, tight = true)
                Status(done, Paper, "В работе")
            }
            Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Type("РАЗЛОМ", 49, ink = Paper, tight = true)
                Type("7 зацепов   /   4 м", 19, ink = Paper, weight = 600)
            }
        }
        Row(Modifier.fillMaxWidth().background(PaintOrange).heightIn(min = 66.dp).padding(horizontal = 20.dp),
            Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Type("Схема трассы", 23)
            Symbol("open", 27)
        }
    }
}

@Composable
private fun Status(done: Boolean, ink: Color, pending: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Symbol(if (done) "done" else "plan", 18, if (ink == Paper) PaintOrange else ink)
        Type(if (done) "Пройдена" else pending, 17, Modifier.padding(start = 8.dp), ink, 700)
    }
}

@Composable
private fun Other(grade: String, name: String, done: Boolean) {
    Row(Modifier.fillMaxWidth().heightIn(min = 70.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically) {
        Type(grade, 29, Modifier.width(88.dp), tight = true)
        Type(name, 25, Modifier.weight(1f), weight = 700)
        Status(done, Ink, "В планах")
    }
}

@Composable
private fun Record(done: Boolean, toggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 134.dp).background(Paper).padding(horizontal = 20.dp),
        Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Type(if (done) "3 попытки" else "2 попытки", 25, tight = true)
            Status(done, Ink, "В работе")
        }
        val undo = "Отменить отметку"
        Row(Modifier.fillMaxWidth(.615f).heightIn(min = 76.dp).testTag("action")
            .semantics { stateDescription = if (done) "Топ с третьей попытки" else "В работе" }
            .press(if (done) undo else "Отметить топ", toggle)
            .background(if (done) Ink else PaintOrange).padding(horizontal = 12.dp),
            Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            Symbol(if (done) "undo" else "flag", 23, if (done) PaintOrange else Ink)
            Type(if (done) "Трасса пройдена" else "Отметить топ", 21, ink = if (done) Paper else Ink)
        }
    }
}

private fun poly(vararg p: Int) = Path().apply {
    moveTo(p[0].toFloat(), p[1].toFloat())
    for (i in 2 until p.size step 2) lineTo(p[i].toFloat(), p[i + 1].toFloat())
    close()
}

private class Grip(val x: Int, val y: Int, val w: Int, val h: Int, val tilt: Int, val labelX: Int, vararg p: Int) {
    val center = Offset(x.toFloat(), y.toFloat())
    val face = Path().apply {
        fun pt(i: Int) = Offset(p[i % p.size].toFloat(), p[(i + 1) % p.size].toFloat())
        val start = pt(0) * .68f + pt(2) * .32f
        moveTo(start.x, start.y)
        for (i in 2..p.size step 2) {
            val v = pt(i)
            val a = v * .68f + pt(i - 2) * .32f
            val b = v * .68f + pt(i + 2) * .32f
            lineTo(a.x, a.y)
            cubicTo(v.x, v.y, v.x, v.y, b.x, b.y)
        }
        close()
    }
}

private val route = listOf(
    Grip(151, 483, 102, 52, -8, 75, -51,-32, -14,-46, 29,-33, 54,-51, 45,18, 10,40, -47,28),
    Grip(258, 420, 69, 47, 26, 318, -46,-28, 0,-48, 51,-18, 46,35, -32,26, -54,8),
    Grip(220, 337, 62, 73, -15, 277, -51,11, -26,-52, 33,-25, 51,6, 16,41, -29,27),
    Grip(125, 275, 68, 53, 35, 69, -57,15, -19,-43, 52,-34, 41,16, 15,42, -3,13),
    Grip(190, 207, 88, 40, -21, 121, -54,-26, -12,-53, 51,-41, 38,44, -29,26),
    Grip(284, 135, 66, 69, 14, 340, -44,-26, 1,-55, 51,-30, 21,1, 30,42, -35,23),
    Grip(174, 61, 110, 66, -16, 92, -52,15, -33,-35, 9,-49, 49,-31, 44,21, 21,39, -13,17, -40,41)
)

@Composable
private fun RouteWall(done: Boolean, modifier: Modifier) {
    BoxWithConstraints(modifier.clipToBounds().background(Wall).clearAndSetSemantics {
        contentDescription = "Разлом, 7 зацепов от старта до финиша, высота 4 метра, нависание 15 градусов"
    }, contentAlignment = Alignment.Center) {
        val k = minOf(maxWidth / 424.dp, maxHeight / 546.dp)
        fun at(x: Int, y: Int) = Modifier.absoluteOffset(((x - 212) * k).dp, ((y - 273) * k).dp)
        Canvas(Modifier.matchParentSize()) {
            texture(false)
            val s = minOf(size.width / 424f, size.height / 546f)
            translate(center.x - 212 * s, center.y - 273 * s) {
                scale(s, Offset.Zero) {
                    drawPath(poly(0, 0, 90, 0, 0, 325), Ink.copy(.08f))
                    drawPath(poly(0, 325, 424, 505, 424, 546, 0, 546), Ink.copy(.065f))
                    drawLine(Ink.copy(.27f), Offset(0f, 325f), Offset(424f, 505f), 1f)
                    drawLine(Ink, Offset(24f, 61f), Offset(24f, 483f), 1.5f)
                    repeat(17) {
                        val y = 61f + it * (422f / 16)
                        drawLine(Ink, Offset(19f, y), Offset(if (it % 4 == 0) 38f else 28f, y), 1.5f)
                    }
                    val dashes = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    drawLine(Ink, Offset(331f, 270f), Offset(331f, 207f), 1.6f, pathEffect = dashes)
                    drawLine(Ink, Offset(331f, 270f), Offset(348f, 207f), 5f)
                    drawLine(Ink, Offset(320f, 271f), Offset(353f, 271f), 2f)
                    for (i in 1 until route.size) {
                        drawLine(Ink, route[i - 1].center, route[i].center, if (done) 4f else 2.6f,
                            pathEffect = if (done) null else dashes)
                    }
                    route.forEach { g -> translate(g.center.x, g.center.y) { hold(g) } }
                }
            }
        }
        route.forEachIndexed { i, g -> Type((i + 1).toString(), 23, at(g.labelX, g.y)) }
        Type("4 м", 18, at(24, 272).background(Wall).padding(4.dp))
        Type("15°", 27, at(375, 238))
        Type("Нависание", 16, at(353, 290), weight = 700)
        for ((label, x, g) in listOf(Triple("СТАРТ", 265, route.first()), Triple("ФИНИШ", 295, route.last()))) {
            val reached = done && g === route.last()
            Row(at(x, g.y).background(if (reached) PaintOrange else Ink)
                .padding(horizontal = 10.dp, vertical = 5.dp),
                Arrangement.spacedBy(5.dp), Alignment.CenterVertically) {
                if (reached) Symbol("done", 16)
                Caption(label, if (reached) Ink else Paper)
            }
        }
    }
}

@Composable
private fun CloseUp(modifier: Modifier) {
    Canvas(modifier) {
        texture(true)
        val s = minOf(size.width / 120f, size.height / 150f)
        translate(size.width * .545f, size.height * .46f) {
            scale(s, Offset.Zero) { hold(route.last()) }
        }
    }
}

private val specks = Random(130).let { rng -> List(6200) { Offset(rng.nextFloat(), rng.nextFloat()) } }
private val chalk = Random(38).let { rng -> List(2400) {
    fun scatter() = rng.nextFloat() + rng.nextFloat() + rng.nextFloat() - 1.5f
    val x = scatter()
    Offset(36 * x, 14 * scatter() + 12 * x * x)
} }

private fun DrawScope.texture(black: Boolean) {
    val w = size.width
    val h = size.height
    scale(w, h, Offset.Zero) {
        drawPoints(specks, PointMode.Points, if (black) Paper.copy(.11f) else Ink.copy(.09f), .0024f)
    }
    val u = w / (if (black) 5 else 10)
    val s = minOf(w / 424f, h / 546f)
    if (s <= 0f) return
    for (r in 0..(h / u).toInt()) for (c in 0..10) {
        val p = Offset((c + if (r % 2 == 0) .28f else .78f) * u, (r + .42f) * u)
        if (!black) {
            val x = (p.x - w / 2) / s + 212
            val y = (p.y - h / 2) / s + 273
            if (x < 39 || (x > 307 && y in 197f..305f)) continue
            if (route.any { abs(it.labelX - x) < 14 && abs(it.y - y) < 17 }) continue
        }
        drawCircle(Paper.copy(.35f), u * .05f, p + Offset(0f, u * .022f))
        drawCircle(if (black) Color.Black else Ink.copy(.44f), u * .047f, p)
    }
}

private fun DrawScope.hold(g: Grip) {
    val shape = g.face
    rotate(g.tilt.toFloat(), Offset.Zero) {
        scale(g.w / 100f, g.h / 100f, Offset.Zero) {
            translate(0f, -39f) {
                drawPoints(chalk, PointMode.Points, Paper.copy(.38f), 1.3f)
                drawPoints(chalk, PointMode.Points, Paper.copy(.11f), 3.1f)
            }
            translate(4f, 17f) { drawPath(shape, Color.Black.copy(.23f)) }
            translate(2f, 10f) { drawPath(shape, Color(0xFF852214)) }
            drawPath(shape, Brush.linearGradient(listOf(Color(0xFFFFB282), PaintOrange, Color(0xFFBF2D0F)),
                Offset(-16f, -44f), Offset(13f, 33f)))
            clipPath(shape) {
                drawPath(poly(-51, 16, -33, -33, 17, -55, 26, -25, -14, -19), Color(0xFFFF9759))
                drawPath(poly(38, -42, 22, -12, 4, 28, 41, 47, 55, -7), Ink.copy(.15f))
                drawPath(poly(-56, 21, -14, 7, 29, 45, -40, 48), Color(0xFFC92D0A))
                translate(0f, -37f) { drawPoints(chalk, PointMode.Points, Paper.copy(.53f), 1.2f) }
                translate(-50f, -50f) {
                    scale(100f, Offset.Zero) { drawPoints(specks, PointMode.Points, Ink.copy(.22f), .006f) }
                }
            }
            drawPath(shape, Color(0xFF81230A).copy(.42f), style = Stroke(1.1f))
        }
        val r = g.w * .055f
        drawCircle(Color(0xFFFF9A61), r * 1.5f, Offset(0f, .32f * r))
        drawCircle(Color(0xFF6F1D0B), r * 1.45f, Offset.Zero)
        drawCircle(Ink, r * 1.15f, Offset.Zero)
        drawCircle(Unfinished, r * .86f, Offset.Zero)
        drawPath(Path().apply {
            for (i in 0..6) {
                val a = i * 1.047198f
                if (i == 0) moveTo(r * .58f, 0f) else lineTo(r * .58f * cos(a), r * .58f * sin(a))
            }
        }, Ink)
        drawCircle(Ink, r * .36f, Offset(g.w * .31f, -g.h * .14f))
    }
}
