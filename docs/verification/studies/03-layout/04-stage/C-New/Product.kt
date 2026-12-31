package lab.round.stageb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val Night = Color(0xFF06181E)
private val Enamel = Color(0xFF0E2A30)
private val Gold = Color(0xFFF1C780)
private val Ivory = Color(0xFFFFEED1)
private val Mint = Color(0xFFA5E6CA)
private val Brass = Brush.linearGradient(listOf(Color(0xFFE2AC65), Ivory, Gold, Color(0xFFDBA15E)))
private val Edge = CutCornerShape(10.dp)

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var booked by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(detail) { detail = false }
    BoxWithConstraints(modifier.fillMaxSize().background(if (dark) Night else Enamel), Alignment.TopCenter) {
        val height = maxHeight
        val narrow = maxWidth < 365.dp || LocalDensity.current.fontScale > 1.12f
        val scroll = key(detail) { rememberScrollState() }
        val page = Modifier.widthIn(max = 460.dp).fillMaxWidth().verticalScroll(scroll)
            .heightIn(min = height)
        if (detail) Admission(page, narrow, booked, { detail = false }) { booked = it }
        else {
            val pageHeight = maxOf(height, if (narrow) 900.dp else 780.dp)
            Poster(page.height(pageHeight), narrow, booked) { detail = true }
        }
    }
}

@Composable
private fun Type(text: String, pt: Int, color: Color = Ivory, serif: Boolean = false,
                 tracking: Float = 0f, modifier: Modifier = Modifier, bold: Boolean = false) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = pt.sp,
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center, letterSpacing = tracking.sp, lineHeight = (pt * 1.18f).sp))
}

@Composable
private fun Wings(title: String, pt: Int = 17, tracking: Float = 4f, color: Color = Gold) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (side in 0..1) {
            Canvas(Modifier.width(45.dp).height(17.dp)) {
                scale(if (side == 0) 1f else -1f, 1f) {
                    repeat(3) {
                        val y = center.y + (it - 1) * 4.dp.toPx()
                        drawLine(color, Offset(it * 9.dp.toPx(), y),
                            Offset(size.width - (it + 1) * 5.dp.toPx(), y), 1.dp.toPx())
                    }
                }
            }
            if (side == 0) Type(title, pt, color, serif = true, tracking = tracking)
        }
    }
}

@Composable
private fun Poster(page: Modifier, narrow: Boolean, booked: Boolean, open: () -> Unit) {
    Column(page.padding(horizontal = 18.dp, vertical = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Wings("ПАРТЕР")
        Spacer(Modifier.height(19.dp))
        Type("Полночный сад", if (narrow) 34 else 49, serif = true, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(12.dp))
        Type("Театр «Сфера»   ·   Большая сцена", 18, Gold)
        Spacer(Modifier.height(26.dp))
        Row(Modifier.fillMaxWidth().weight(1f).clip(Edge).border(1.dp, Gold, Edge)) {
            Programme(Modifier.fillMaxHeight().fillMaxWidth(if (narrow) .30f else .27f), narrow)
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                    val zoom = min(size.height / 440f, size.width / 279f)
                    if (zoom > 0f) {
                        val aperture = (size.width / (424f * zoom)).coerceAtMost(1f)
                        translate(center.x - zoom * 212f, 0f) {
                            scale(zoom, Offset.Zero) { garden(aperture) }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().heightIn(min = 204.dp).padding(horizontal = 15.dp, vertical = 20.dp),
                    Arrangement.Center, Alignment.CenterHorizontally) {
                    Type(if (booked) "Бронь оформлена" else "Доступно 1 место", 18, if (booked) Mint else Gold)
                    Box(Modifier.heightIn(min = 58.dp), Alignment.Center) {
                        if (booked) Type("Ряд 6 · Место 14", if (narrow) 20 else 26, serif = true)
                        else Type("3 200 ₽", 36, serif = true)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth().heightIn(min = 62.dp).clip(Edge)
                        .background(Brush.linearGradient(listOf(Color(0xFF75233A), Color(0xFF391120))))
                        .border(1.dp, Gold, Edge).testTag("open").clickable(role = Role.Button, onClick = open),
                        Arrangement.Center, Alignment.CenterVertically) {
                        Type("Открыть билет", if (narrow) 16 else 19, Gold, bold = true)
                        Arrow(false)
                    }
                }
            }
        }
    }
}

@Composable
private fun Programme(modifier: Modifier, narrow: Boolean) {
    Column(modifier.background(Brass).padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Finial(Modifier.weight(1f))
        Type("16", if (narrow) 47 else 60, Night, true)
        Type("ОКТЯБРЯ", 14, Night, tracking = 1.5f, bold = true)
        Spacer(Modifier.padding(vertical = 32.dp).size(55.dp, 1.dp).background(Night))
        Type("НАЧАЛО", 14, Night, tracking = 1.5f, bold = true)
        Spacer(Modifier.height(6.dp))
        Type("19:30", if (narrow) 23 else 30, Night, true)
        Finial(Modifier.weight(1f))
        Type("2 акта", 20, Night, true)
        Spacer(Modifier.height(8.dp))
        Type("2 ч 10 мин", 16, Night)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Finial(modifier: Modifier) {
    Canvas(modifier.width(42.dp).padding(vertical = 20.dp)) {
        if (size.height > 0f) {
            for (side in -1..1) {
                val dx = side * 6.dp.toPx()
                val dy = abs(side) * size.height * .17f
                drawLine(Night.copy(.6f), Offset(center.x + dx, dy),
                    Offset(center.x + dx, size.height - dy), 1.dp.toPx())
            }
            val d = min(size.height * .35f, 19.dp.toPx())
            val diamond = Path().apply {
                moveTo(center.x, center.y - d)
                lineTo(center.x + d * .6f, center.y)
                lineTo(center.x, center.y + d)
                lineTo(center.x - d * .6f, center.y)
                close()
            }
            drawPath(diamond, Night)
            drawCircle(Gold, 3.dp.toPx(), center)
        }
    }
}

@Composable
private fun Arrow(back: Boolean) {
    Canvas(Modifier.padding(start = if (back) 0.dp else 12.dp).size(25.dp)) {
        scale(if (back) -1f else 1f, 1f) {
            val end = Offset(size.width, center.y)
            drawLine(Gold, Offset(0f, center.y), end, 2.dp.toPx())
            for (i in listOf(-1, 1)) drawLine(Gold, end, end + Offset(-8.dp.toPx(), i * 8.dp.toPx()), 2.dp.toPx())
        }
    }
}

@Composable
private fun Admission(page: Modifier, narrow: Boolean, booked: Boolean, back: () -> Unit, set: (Boolean) -> Unit) {
    Box(page) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(424f / 500f).clipToBounds()) {
            scale(size.width / 424f, Offset.Zero) { curtains() }
        }
        Column(Modifier.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(88.dp), Alignment.Center) {
                Box(Modifier.align(Alignment.CenterStart).size(52.dp).testTag("back")
                    .clickable(role = Role.Button, onClick = back)
                    .semantics { contentDescription = "Вернуться к афише" }, Alignment.Center) { Arrow(true) }
                Wings("ПАРТЕР")
            }
            Column(Modifier.fillMaxWidth().clip(Edge).background(Enamel).border(1.dp, Gold, Edge)
                .padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Type("ТЕАТР «СФЕРА»", 15, Gold, tracking = 3f)
                Spacer(Modifier.height(11.dp))
                Type("Полночный сад", if (narrow) 30 else 40, serif = true, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(8.dp))
                Type("Большая сцена   ·   2 акта   ·   2 ч 10 мин", 16)
                Spacer(Modifier.height(22.dp))
                Wings("16 октября   ·   19:30", if (narrow) 18 else 22, 0f)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Plan(Modifier.weight(1f), booked)
                    Column(Modifier.fillMaxWidth(.25f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Type("РЯД", 14, Gold, tracking = 2f)
                        Type("6", 45, serif = true)
                        Spacer(Modifier.height(24.dp))
                        Type("МЕСТО", 14, Gold, tracking = 2f)
                        Type("14", 45, if (booked) Mint else Gold, true)
                    }
                }
                Canvas(Modifier.fillMaxWidth().height(24.dp)) {
                    drawLine(Gold.copy(.65f), Offset(0f, center.y), Offset(size.width, center.y), 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())))
                    for (x in listOf(0f, size.width)) {
                        drawCircle(Night, center.y, Offset(x, center.y))
                        drawCircle(Gold, center.y, Offset(x, center.y), style = Stroke(1.dp.toPx()))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 20.dp).heightIn(min = 76.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.4f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Type(if (booked) "ИМЕННОЙ БИЛЕТ" else "ПРЕДЛОЖЕНИЕ", 14, Gold, tracking = 1.3f)
                        Spacer(Modifier.height(7.dp))
                        Type(if (booked) "Анна Л." else "Доступно 1 место", if (narrow) 18 else 23, serif = true)
                        if (booked) Type("Код брони МС-614", 16, Mint, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Type("ЦЕНА", 14, Gold, tracking = 1.3f)
                        Spacer(Modifier.height(7.dp))
                        Type("3 200 ₽", 23, serif = true)
                    }
                }
                Box(Modifier.padding(horizontal = 22.dp).fillMaxWidth().heightIn(min = 62.dp).clip(Edge)
                    .then(if (booked) Modifier.background(Mint) else Modifier.background(Brass))
                    .testTag("action").toggleable(booked, role = Role.Button, onValueChange = set)
                    .semantics { stateDescription = if (booked) "Нажмите для отмены" else "Свободно" }, Alignment.Center) {
                    Type(if (booked) "Бронь оформлена" else "Забронировать", 20, Night, bold = true)
                }
            }
            Spacer(Modifier.height(20.dp))
            Type(if (booked) "Нажмите ещё раз, чтобы отменить бронь" else "Демонстрация без оплаты и реальной брони", 15)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Plan(modifier: Modifier, booked: Boolean) {
    Box(modifier.aspectRatio(1.04f), Alignment.TopCenter) {
        Canvas(Modifier.matchParentSize().semantics {
            contentDescription = "Партер, шестой ряд от сцены, место 14 справа от прохода"
        }) {
            scale(size.width / 264f, Offset.Zero) {
                val arc = Path().apply {
                    moveTo(13f, 29f); cubicTo(72f, 53f, 192f, 53f, 251f, 29f)
                }
                drawPath(arc, Gold, style = Stroke(2f))
                translate(top = 5f) { drawPath(arc, Gold.copy(.55f), style = Stroke(1f)) }
                for (row in 1..8) for (seat in 1..18) {
                    val x = 19f + (seat - 1) * 12f + when (seat) { in 1..5 -> 0f; in 6..13 -> 11f; else -> 22f }
                    val y = 55f + row * 19f - (x - 132f).pow(2) / 820f
                    val c = Offset(x, y)
                    if (row == 6 && seat == 14) {
                        val light = if (booked) Mint else Gold
                        val marker = c - Offset(4f, 0f)
                        drawCircle(Brush.radialGradient(listOf(light.copy(.8f), Color.Transparent), marker, 21f), 21f, marker)
                        drawCircle(Night, 11f, marker)
                        drawCircle(light, 10f, marker, style = Stroke(1.6f))
                        drawCircle(light, 6f, marker)
                    } else {
                        val seatColor = if (row == 6) Gold else Color(0xFF719698)
                        drawRoundRect(seatColor, c - Offset(4.1f, 4.5f), Size(8.2f, 7f), CornerRadius(2f))
                        drawLine(seatColor, c + Offset(-3f, 5f), c + Offset(3f, 5f), 1.6f)
                    }
                }
            }
        }
        Type("СЦЕНА", 15, Gold, tracking = 3f, modifier = Modifier.padding(top = 9.dp))
        Type("Партер", 21, serif = true, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

private fun DrawScope.garden(aperture: Float) {
    val moon = Offset(212f, 184f)
    drawRect(Brush.radialGradient(listOf(Color(0xFF3E8084), Night), moon, 201f), size = Size(424f, 500f))
    for (i in 0..88) {
        val p = Offset((i * 137 % 424).toFloat(), 72f + i * 57 % 240)
        drawCircle(Ivory, .35f + (i % 4) * .28f, p)
        if (i % 9 == 0) drawLine(Gold, p - Offset(0f, 6f), p + Offset(0f, 6f), .8f)
    }
    for (x in listOf(52f, 372f)) drawPath(Path().apply {
        moveTo(x, 0f); lineTo(100f, 400f); lineTo(324f, 400f); close()
    }, Brush.verticalGradient(listOf(Ivory.copy(.31f), Color.Transparent), 0f, 394f))
    for (r in listOf(102f, 106f, 127f)) drawCircle(Gold.copy(.66f), r, moon, style = Stroke(.8f))
    drawCircle(Brush.linearGradient(listOf(Ivory, Gold, Color(0xFFC77839)), Offset(183f, 112f),
        Offset(243f, 270f)), 95f, moon)
    for (i in 0..47) rotate(i * 7.5f, moon) {
        drawLine(Gold, Offset(212f, 76f), Offset(212f, if (i % 3 == 0) 59f else 68f), 1.2f)
    }
    translate(212f, 380f) {
        for (layer in 0..2) {
            val n = 6 - layer
            for (i in -n..n) rotate(i * (86f / n), Offset.Zero) {
                val len = 186f - layer * 36f - abs(i) * 2f
                val plume = Path().apply {
                    moveTo(0f, 0f); cubicTo(-6f, -87f, -52f, -len + 30f, 0f, -len)
                    cubicTo(52f, -len + 30f, 6f, -87f, 0f, 0f)
                }
                drawPath(plume, Brush.verticalGradient(listOf(Color(0xFF43ADA2), Color(0xFF095658), Night), -len, -10f))
                drawPath(plume, Gold, style = Stroke(1.2f))
                drawLine(Gold.copy(.74f), Offset.Zero, Offset(0f, 30f - len), .85f)
                drawOval(Gold, Offset(-13f, 9f - len), Size(26f, 36f))
                drawOval(Night, Offset(-9f, 15f - len), Size(18f, 22f))
                drawCircle(Color(0xFF54B6AF), 5f, Offset(0f, 21f - len))
                drawCircle(Ivory, 1.8f, Offset(0f, 49f - len))
            }
        }
    }
    val bird = Path().apply {
        moveTo(185f, 382f); cubicTo(82f, 295f, 258f, 258f, 206f, 180f)
        cubicTo(180f, 142f, 230f, 127f, 246f, 152f)
        lineTo(240f, 166f); cubicTo(193f, 171f, 310f, 268f, 237f, 359f)
        lineTo(221f, 387f); close()
    }
    drawPath(bird, Brush.horizontalGradient(listOf(Night, Color(0xFF004862), Color(0xFF049BA2)), 165f, 261f))
    drawPath(bird, Gold, style = Stroke(1.8f))
    drawPath(Path().apply {
        moveTo(241f, 151f); lineTo(259f, 166f); lineTo(238f, 163f); close()
    }, Night)
    drawOval(Ivory, Offset(217f, 149f), Size(21f, 10f))
    drawCircle(Night, 4f, Offset(229f, 154f))
    for (i in -2..2) {
        val tip = Offset(202f + i * 10f, 116f + i * i * 1.6f)
        drawLine(Night, Offset(214f, 145f), tip, 1.35f)
        drawCircle(Night, 4.4f, tip)
        drawCircle(Color(0xFF30AAA5), 2.4f, tip)
    }
    for (i in 0..5) drawPath(Path().apply {
        val y = 257f + 8f * i
        moveTo(221f, y); cubicTo(224f, y + 44f, 164f, 318f + 9f * i, 180f, 366f)
    }, Gold, style = Stroke(1.25f))
    for (side in listOf(1f, -1f)) scale(side, 1f, Offset(212f, 0f)) {
        for (i in 0..12) rotate(-16f + 7f * i, Offset(52f, 422f)) {
            val length = 160f - 6f * i
            val leaf = Path().apply {
                moveTo(52f, 422f); cubicTo(18f, 372f, 64f, 332f, 52f, 422f - length)
                cubicTo(105f, 412f - length, 76f, 362f, 52f, 422f)
            }
            drawPath(leaf, if (i % 2 == 0) Color(0xFF226960) else Color(0xFF0E4349))
            drawPath(leaf, Gold, style = Stroke(.86f))
        }
    }
    scale(aperture, 1f, Offset(212f, 0f)) { curtains() }
}

private fun DrawScope.curtains() {
    for (side in listOf(1f, -1f)) scale(side, 1f, Offset(212f, 0f)) {
        for (i in 0..5) {
            val x = 164f - 26f * i
            val edge = 46f - 8f * i
            val silk = Path().apply {
                moveTo(x, 0f); cubicTo(x * .89f, 130f, edge + 20f, 233f, edge, 274f)
                cubicTo(edge - 6f, 312f, edge + 41f, 355f, edge + 36f, 460f)
                lineTo(-10f, 460f); lineTo(-10f, 0f); close()
            }
            val shine = Brush.linearGradient(listOf(Color(0xFF270919), Color(0xFF75172E),
                Color(0xFFB03740), Color(0xFF600D25), Color(0xFF290919)),
                Offset(x - 48f, 0f), Offset(x, 18f), TileMode.Mirror)
            drawPath(silk, shine)
            if (i == 0) drawPath(silk, Gold, style = Stroke(2f))
        }
        for (i in 0..2) drawLine(Gold, Offset(0f, 259f + 4f * i), Offset(47f, 270f + 4f * i), 3f)
        drawLine(Gold, Offset(45f, 271f), Offset(52f, 312f), 2f)
        drawCircle(Gold, 5f, Offset(52f, 312f))
        for (i in -3..3) drawLine(Gold, Offset(52f, 317f), Offset(52f + i * 2f, 343f), 1.45f)
    }
    drawRect(Brush.verticalGradient(listOf(Night.copy(.88f), Color.Transparent), 0f, 85f), size = Size(424f, 90f))
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Night, Night), 336f, 490f),
        topLeft = Offset(0f, 336f), size = Size(424f, 164f))
}
