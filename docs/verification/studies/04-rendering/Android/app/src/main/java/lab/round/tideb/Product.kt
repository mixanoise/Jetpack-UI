package lab.round.tideb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Sand = Color(0xFFFFF4DB)
private val Ink = Color(0xFF102F46)
private val Muted = Color(0xFF53615F)
private val Surf = Color(0xFF006B73)
private val Paper = Color(0xFFFFFCF3)
private val Orange = Color(0xFFFF6539)
private val PeakShape = RoundedCornerShape(20.dp)
private const val LowY = 216
private const val Hour = 84
private const val LowX = 116
private const val HighX = 356

@Composable
private fun Type(
    text: String, size: Int, color: Color = Ink, weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier, serif: Boolean = false, tracked: Boolean = false,
    center: Boolean = false
) {
    BasicText(text, modifier, style = TextStyle(
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        fontSize = size.sp, fontWeight = weight, color = color,
        letterSpacing = (if (tracked) 1.6f else if (size > 38) -1.4f else 0f).sp,
        lineHeight = (size * if (serif) 1.06f else 1.24f).sp,
        fontFeatureSettings = "tnum", textAlign = if (center) TextAlign.Center else TextAlign.Start
    ))
}

@Composable
private fun Modifier.press(shape: Shape, label: String, click: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return clip(shape).then(if (focused) Modifier.border(3.dp, Orange, shape) else Modifier)
        .clickable(source, null, onClickLabel = label, role = Role.Button, onClick = click)
        .drawWithContent {
            drawContent()
            if (pressed) drawRect(Orange.copy(alpha = .24f))
        }
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    val back = { detail = false }
    if (!LocalInspectionMode.current && LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail, onBack = back)
    }
    Box(modifier.fillMaxSize().background(Sand), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 550.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            val scale = maxWidth / 424.dp
            Box(Modifier.fillMaxWidth().height(870.dp * scale)) {
                Seascape(detail, Modifier.matchParentSize())
                if (detail) Reminder(scale, active, back) { active = !active }
                else TidePlot(scale, active) { detail = true }
            }
        }
    }
}

@Composable
private fun TidePlot(s: Float, active: Boolean, open: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.width(104.dp * s).padding(top = 44.dp * s),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(44.dp, 32.dp)) {
                scale(size.width / 44f, pivot = Offset.Zero) {
                    drawArc(Orange, 180f, 180f, true, Offset(9f, 1f), Size(26f, 26f))
                    repeat(2) { i ->
                        val y = 19f + i * 7
                        val wave = Path().apply {
                            moveTo(2f, y)
                            cubicTo(15f, y-8, 27f, y+8, 42f, y)
                        }
                        drawPath(wave, Paper, style = Stroke(2.6f, cap = StrokeCap.Round))
                    }
                }
            }
            Type("ОТЛИВ", 15, Paper, FontWeight.Bold, Modifier.padding(top = 6.dp), tracked = true)
        }
        Column(Modifier.padding(start = 142.dp * s, top = 44.dp * s, end = 8.dp)) {
            Type("Сегодня, 12 июня", 19, Surf, FontWeight.Medium)
            Type("Бухта Лисья", 43, modifier = Modifier.padding(top = 8.dp).semantics { heading() }, serif = true)
            Type("Вода прибывает", 18, Muted, modifier = Modifier.padding(top = 8.dp))
        }
        for (i in 0..6) {
            val major = i % 3 == 0
            val y = LowY + Hour * i
            Box(Modifier.offset(x = 20.dp * s, y = (y - 18).dp * s).height(36.dp * s),
                contentAlignment = Alignment.CenterStart) {
                Type("${11+i}:00", if (major) 21 else 16, if (major) Paper else Color(0xFFC2DFE7),
                    if (major) FontWeight.Bold else FontWeight.Normal)
            }
            if (major) {
                val x = LowX + (HighX - LowX) * i / 6
                if (i == 6) {
                    Peak(Modifier.offset(108.dp * s, (y-66).dp * s).width((x-132).dp * s), active, open)
                } else {
                    val now = i == 3
                    Column(Modifier.offset((x+24).dp * s, (y-42).dp * s).height(84.dp * s)
                        .semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.Center) {
                        Type(if (now) "СЕЙЧАС" else "МИНИМУМ", 15, Surf, FontWeight.Bold, tracked = true)
                        Type(if (now) "1,7 м" else "0,6 м", if (now) 61 else 48, Ink, FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun Peak(modifier: Modifier, active: Boolean, open: () -> Unit) {
    Column(modifier.testTag("open").background(Paper, PeakShape)
        .press(PeakShape, "Открыть напоминание", open).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Type("МАКСИМУМ", 15, Surf, FontWeight.Bold, tracked = true)
                Type("2,8 м", 48, Ink, FontWeight.Medium)
            }
            Arrow(false)
        }
        Spacer(Modifier.padding(vertical = 11.dp).fillMaxWidth().height(1.dp).background(Ink.copy(.18f)))
        Type("Съёмка в 17:00", 20, Ink, FontWeight.Bold)
        Type(if (active) "Напоминание на 16:30" else "Настроить напоминание", 16, Surf,
            FontWeight.Medium, Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Arrow(back: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(48.dp).background(if (back) Paper else Orange, CircleShape)) {
        val v = size.width * (if (back) -1 else 1) / 5f
        val tip = center + Offset(v, 0f)
        drawLine(Ink, center - Offset(v, 0f), tip, 2.4.dp.toPx(), StrokeCap.Round)
        for (side in listOf(-1, 1)) {
            drawLine(Ink, tip, center + Offset(.22f * v, side * .78f * v), 2.4.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
private fun Reminder(s: Float, active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 26.dp * s)) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp * s), Arrangement.SpaceBetween,
            Alignment.CenterVertically) {
            Arrow(true, Modifier.testTag("back").semantics { contentDescription = "Назад" }
                .press(CircleShape, "Вернуться к уровню воды", back))
            Type("Сегодня, 12 июня", 19, Surf, FontWeight.Medium)
        }
        Type("Бухта Лисья", 61, modifier = Modifier.width(210.dp * s).padding(top = 28.dp * s)
            .semantics { heading() }, serif = true)
        Type("Максимум прилива · 2,8 м", 19, Muted, modifier = Modifier.padding(top = 16.dp * s))
        Row(Modifier.fillMaxWidth().padding(top = 48.dp * s), verticalAlignment = Alignment.CenterVertically) {
            Moment("Напоминание", "16:30", Modifier.weight(1f), Surf)
            Column(Modifier.width(90.dp * s), horizontalAlignment = Alignment.CenterHorizontally) {
                Type("30 мин", 16, Muted, FontWeight.Medium)
                Canvas(Modifier.fillMaxWidth().padding(8.dp).height(16.dp)) {
                    val end = Offset(size.width, center.y)
                    drawLine(Ink, Offset(0f, center.y), end, 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
                    for (side in listOf(-1, 1)) {
                        drawLine(Ink, end, end + Offset(-7.dp.toPx(), side * 6.dp.toPx()), 2.dp.toPx())
                    }
                }
            }
            Moment("Съёмка", "17:00", Modifier.weight(1f), Ink)
        }
        val status = if (active) "Запланировано на 16:30" else "Напоминание выключено"
        Row(Modifier.padding(top = 34.dp * s).testTag("action").fillMaxWidth().heightIn(min = 68.dp)
            .semantics { stateDescription = status; toggleableState = ToggleableState(active) }
            .background(if (active) Surf else Ink, CircleShape)
            .press(CircleShape, if (active) "Отменить напоминание" else "Включить напоминание", toggle),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (active) Canvas(Modifier.size(24.dp)) {
                val p = Path().apply {
                    moveTo(2.dp.toPx(), center.y)
                    lineTo(9.dp.toPx(), 19.dp.toPx())
                    lineTo(22.dp.toPx(), 5.dp.toPx())
                }
                drawPath(p, Paper, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
            }
            Type(if (active) "Напоминание включено" else "Напомнить", 21, Paper,
                FontWeight.Bold, Modifier.padding(horizontal = 8.dp), center = true)
        }
        Type(status, 18, if (active) Surf else Ink, FontWeight.Medium, Modifier.fillMaxWidth()
            .padding(top = 18.dp).semantics { liveRegion = LiveRegionMode.Polite }, center = true)
        Type(if (active) "Нажмите ещё раз, чтобы отменить" else "За 30 минут до максимума", 17, Muted,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp), center = true)
    }
}

@Composable
private fun Moment(label: String, time: String, modifier: Modifier, color: Color) {
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Type(label, 19, color, FontWeight.Medium)
        Type(time, 51, color, FontWeight.Medium)
    }
}

// A 424 × 870 drawing plane shares the seven time positions with the native labels.
@Composable
private fun Seascape(detail: Boolean, modifier: Modifier) {
    Canvas(modifier) {
        scale(size.width / 424f, pivot = Offset.Zero) {
            val shore = Path().apply {
                moveTo(-110f, 1010f)
                if (detail) {
                    lineTo(-110f, 605f)
                    cubicTo(112f, 780f, 239f, 498f, 540f, 610f)
                } else {
                    lineTo(-110f, -110f)
                    lineTo(72f, -110f)
                    val low = LowX.toFloat()
                    val high = HighX.toFloat()
                    cubicTo(112f, 88f, low, 98f, low, LowY.toFloat())
                    cubicTo(low, LowY + 2f*Hour, high, LowY + 4f*Hour, high, LowY + 6f*Hour)
                    cubicTo(high, 815f, 407f, 824f, 390f, 910f)
                    lineTo(390f, 1010f)
                }
                lineTo(540f, 1010f)
                close()
            }
            val random = Random(214)
            repeat(650) {
                drawCircle(Color(0x22C78643), random.nextFloat() * 1.1f,
                    Offset(random.nextFloat() * 424, random.nextFloat() * 870))
            }
            drawPath(shore, Brush.linearGradient(
                listOf(Color(0xFF102F51), Color(0xFF095A7B), Color(0xFF009B9C)),
                start = Offset(36f, 610f), end = Offset(369f, 596f)))
            clipPath(shore) {
                for ((width, color) in listOf(126f to 0x3036DACA, 62f to 0x447FFAD4, 28f to 0x7AC5FFE1)) {
                    drawPath(shore, Color(color), style = Stroke(width))
                }
                repeat(320) {
                    val p = Offset(random.nextFloat() * 424, random.nextFloat() * 870)
                    val w = random.nextFloat() * 13 + 2
                    drawLine(Paper.copy(random.nextFloat() * .25f), p, p + Offset(w, -w*.4f),
                        random.nextFloat() * 1.6f + .4f, StrokeCap.Round)
                }
            }
            drawPath(shore, Paper, style = Stroke(5f))
            drawPath(shore, Surf, style = Stroke(1.5f))
            if (detail) {
                beach(334f, 150f, 1.66f)
                sailboat(257f, 720f, 1.8f, 48f)
                gull(69f, 742f, -17f, .85f)
                gull(105f, 710f, 32f, 1.14f)
                gull(359f, 807f, -43f, .7f)
            } else {
                beach(338f, 307f, .98f)
                sailboat(149f, 561f, 1f, 24f)
                gull(132f, 377f, 32f, .78f)
                gull(108f, 356f, 62f, .56f)
                tideScale()
            }
        }
    }
}

private fun DrawScope.gull(x: Float, y: Float, angle: Float, k: Float) {
    translate(x, y) {
        rotate(angle, Offset.Zero) {
            scale(k, pivot = Offset.Zero) {
                val bird = Path().apply {
                    moveTo(-18f, 3f)
                    quadraticBezierTo(-9f, -6f, -2f, -2f)
                    lineTo(0f, -7f)
                    lineTo(2f, -2f)
                    quadraticBezierTo(9f, -6f, 18f, 3f)
                    quadraticBezierTo(5f, -3f, 2f, 2f)
                    lineTo(3f, 7f)
                    lineTo(-3f, 7f)
                    lineTo(-2f, 2f)
                    quadraticBezierTo(-5f, -3f, -18f, 3f)
                    close()
                }
                translate(4f, 6f) { drawPath(bird, Ink.copy(.33f)) }
                drawPath(bird, Paper)
            }
        }
    }
}

private fun DrawScope.tideScale() {
    for (tick in 0..36) {
        val y = LowY + tick * Hour / 6f
        drawLine(Paper.copy(if (tick % 6 == 0) .88f else .45f), Offset(0f, y),
            Offset(if (tick % 6 == 0) 12f else 5f, y), 1.4f)
        if (tick % 18 != 0) continue
        val x = LowX + (HighX - LowX) * tick / 36f
        val point = Offset(x, y)
        drawLine(Paper.copy(.72f), Offset(84f, y), point, 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
        drawCircle(Ink, if (tick == 18) 15f else 10f, point)
        drawCircle(Paper, if (tick == 18) 13f else 8f, point)
        drawCircle(if (tick == 18) Orange else Ink, if (tick == 18) 9f else 4f, point)
    }
}

private fun DrawScope.beach(x: Float, y: Float, k: Float) {
    translate(x, y) {
        scale(k, pivot = Offset.Zero) {
            rotate(-24f, Offset.Zero) {
                drawRect(Color(0xFFD9BC8C), Offset(-62f, 6f), Size(31f, 59f))
                drawRect(Paper, Offset(-63f, 3f), Size(31f, 59f))
                repeat(7) { drawRect(Surf, Offset(-63f, 6f + it * 8), Size(31f, 4f)) }
            }
            drawCircle(Color(0x3C90652F), 36f, Offset(6f, 9f))
            drawCircle(Color(0x448B532E), 36f, Offset(3f, 4f))
            repeat(12) { i ->
                rotate(30f * i + 10f, Offset.Zero) {
                    val panel = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(-9.5f, -35f)
                        quadraticBezierTo(0f, -32f, 9.5f, -35f)
                        close()
                    }
                    drawPath(panel, if (i % 2 == 0) Orange else Paper)
                    drawLine(Ink.copy(.13f), Offset.Zero, Offset(-9.5f, -35f), .7f)
                }
            }
            drawCircle(Ink, 2.5f, Offset.Zero)
            drawCircle(Paper, 1.6f, Offset(-.4f, -.5f))
        }
    }
}

private fun DrawScope.sailboat(x: Float, y: Float, k: Float, angle: Float) {
    translate(x, y) {
        scale(k, pivot = Offset.Zero) {
            rotate(angle, Offset.Zero) {
                for (side in listOf(-1f, 1f)) {
                    for (j in 1..5) {
                        val wake = Path().apply {
                            moveTo(7f * side, -14f + j*4)
                            quadraticBezierTo(14f * side, 22f, side * (17f + j*4), 130f - j*14)
                        }
                        drawPath(wake, Paper.copy(.55f - .08f*j), style = Stroke(1.5f))
                    }
                }
                val hull = Path().apply {
                    moveTo(0f, -49f)
                    cubicTo(15f, -24f, 14f, 17f, 7f, 43f)
                    lineTo(-7f, 43f)
                    cubicTo(-14f, 17f, -15f, -24f, 0f, -49f)
                    close()
                }
                translate(5f, 4f) { drawPath(hull, Ink.copy(.55f)) }
                drawPath(hull, Paper)
                drawPath(hull, Ink, style = Stroke(1f))
                drawRect(Ink, Offset(-6f, 19f), Size(12f, 19f))
                drawRect(Orange, Offset(-4f, 22f), Size(8f, 10f))
                val sail = Path().apply {
                    moveTo(0f, -15f)
                    quadraticBezierTo(-30f, -5f, -29f, 33f)
                    lineTo(0f, 15f)
                    close()
                }
                drawPath(sail, Orange)
                drawPath(sail, Ink, style = Stroke(.8f))
                drawLine(Ink, Offset(0f,-48f), Offset(0f,16f), 1.3f)
                val jib = Path().apply {
                    moveTo(0f, -46f)
                    quadraticBezierTo(19f, -28f, 22f, 1f)
                    lineTo(0f, -12f)
                    close()
                }
                drawPath(jib, Paper)
                drawPath(jib, Ink, style = Stroke(.8f))
            }
        }
    }
}
