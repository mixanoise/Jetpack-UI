package lab.round.ledgerb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Paper = Color(0xFFF7EFDB)
private val Cream = Color(0xFFFFF9E8)
private val Ink = Color(0xFF17233D)
private val Blue = Color(0xFF204CAB)
private val Red = Color(0xFFF05238)
private val Gold = Color(0xFFFFBF36)
private val Sky = Color(0xFF9FCAD7)
private val Green = Color(0xFF125849)
private val mono = FontFamily.Monospace
private val serif = FontFamily.Serif

@Composable
private fun Print(s: String, pt: Int, color: Color = Ink, face: FontFamily = FontFamily.SansSerif,
                  tracking: Float = 0f, mod: Modifier = Modifier, weight: FontWeight = FontWeight.Bold) {
    BasicText(s, mod, style = TextStyle(color = color, fontSize = pt.sp, fontFamily = face,
        fontWeight = weight, letterSpacing = tracking.sp, lineHeight = (pt * 1.2f).sp,
        fontFeatureSettings = "tnum"))
}

@Composable
private fun Modifier.control(label: String, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return drawWithCache {
        onDrawWithContent {
            drawContent()
            if (pressed) drawRect(Ink.copy(alpha = .18f))
            if (focused) drawRect(Red, style = Stroke(5.dp.toPx()))
        }
    }.clickable(source, indication = null, onClickLabel = label, role = Role.Button, onClick = onClick)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    if (detail && LocalOnBackPressedDispatcherOwner.current != null) BackHandler { detail = false }
    Box(modifier.fillMaxSize().background(if (detail) Blue else Paper).drawWithCache {
        val r = Random(4821)
        fun grain() = List(8200) { Offset(size.width * r.nextFloat(), size.height * r.nextFloat()) }
        val black = grain()
        val white = grain()
        onDrawWithContent {
            drawContent()
            drawPoints(black, PointMode.Points, Ink.copy(.105f), .9.dp.toPx())
            drawPoints(white, PointMode.Points, Cream.copy(.17f), 1.1.dp.toPx())
        }
    }, contentAlignment = Alignment.TopCenter) {
        val page = Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState())
        if (detail) Pass(page, active, { detail = false }, { active = !active })
        else Overview(page, active) { detail = true }
    }
}

@Composable
private fun Brand(ink: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.size(24.dp)) {
            scale(size.width / 24, pivot = Offset.Zero) {
                poly(Red, 4,6, 19,0, 22,8, 5,13)
                poly(ink, 0,7, 23,7, 23,19, 12,24, 0,19)
                segment(if (ink == Cream) Blue else Paper, 4,11, 19,11, 1.6f)
            }
        }
        Print("Карман", 24, ink, serif, -.8f)
    }
}

@Composable
private fun Overview(mod: Modifier, active: Boolean, open: () -> Unit) {
    val transit = if (active) 100 else 60
    val total = 400 + transit
    Column(mod) {
        Box(Modifier.fillMaxWidth().aspectRatio(424f / 400f)) {
            Canvas(Modifier.matchParentSize()) {
                clipRect { scale(size.width / 424f, pivot = Offset.Zero) { lisbon() } }
            }
            Column(Modifier.padding(horizontal = 24.dp, vertical = 23.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Brand(Blue)
                    Print("БЮДЖЕТ ПОЕЗДКИ", 14, face = mono, tracking = 1f)
                }
                Spacer(Modifier.padding(top = 15.dp).fillMaxWidth().height(1.5.dp).background(Ink))
                Print("Лиссабон", 55, face = serif, tracking = -2.3f, mod = Modifier.padding(top = 10.dp))
                Spacer(Modifier.height(27.dp))
                Print("ОСТАЛОСЬ", 16, Blue, mono, 1.3f)
                Print("${1200 - total} €", 72, Blue, tracking = -3.1f, weight = FontWeight.Black)
                Print("из 1 200 €", 21)
            }
        }
        Row(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
            Category("Жильё", 300, Blue, Modifier.weight(1f))
            Column(Modifier.weight(2.14f)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Print("Потрачено", 19)
                    Print("$total €", 40, tracking = -1.3f, weight = FontWeight.Black)
                }
                Spacer(Modifier.padding(top = 9.dp, bottom = 42.dp).height(1.5.dp).fillMaxWidth().background(Ink))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                    Category("Еда", 100, Red, Modifier.weight(1f))
                    Category("Транспорт", transit, Gold, Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.padding(horizontal = 21.dp, vertical = 34.dp).fillMaxWidth().heightIn(min = 137.dp)
            .testTag("open").control("Открыть проездной", open).drawWithCache {
                onDrawBehind {
                    val w = size.width
                    val h = size.height
                    val stub = w - 66.dp.toPx()
                    rotate(-2.2f) { drawRect(Red) }
                    drawRect(Blue)
                    drawRect(Gold, Offset(stub, 0f), Size(w - stub, h))
                    perforate(stub, h, Paper)
                    rotate(-7f, Offset(64.dp.toPx(), 0f)) {
                        drawRect(Gold.copy(.78f), Offset(20.dp.toPx(), -9.dp.toPx()), Size(88.dp.toPx(), 19.dp.toPx()))
                    }
                }
            }.padding(start = 21.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Print("8 ИЮНЯ", 14, Cream, mono, 1.4f)
                Print("Проездной", 27, Cream, serif, -.7f)
                Print(if (active) "Учтён" else "Ожидает учёта", 17, if (active) Cream else Gold)
            }
            Print("40 €", 36, Cream, tracking = -1f, mod = Modifier.padding(end = 21.dp))
            Box(Modifier.width(66.dp), Alignment.Center) { Arrow(Ink) }
        }
    }
}

@Composable
private fun Category(label: String, euros: Int, dye: Color, mod: Modifier) {
    Column(mod.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Print("$euros €", 26, tracking = -.8f)
        Spacer(Modifier.height(7.dp))
        Canvas(Modifier.fillMaxWidth().height((euros * .58f).dp)) {
            val w = size.width
            val h = size.height
            drawRect(dye)
            clipRect {
                scale(w / 114, pivot = Offset.Zero) {
                    if (dye == Blue) {
                        repeat(3) { level ->
                            translate(0f, 14f + level * 48f) {
                                repeat(3) { i ->
                                    val x = 15 + i * 32
                                    block(Sky, x,0, 20,31); block(Ink,x+3,3,14,27)
                                    block(Cream,x+9,3,2,27); block(Cream,x+3,13,14,2)
                                }
                                repeat(18) { block(Cream, 12 + it * 5,24, 1,10) }
                                block(Cream,10,23,94,2); block(Ink,8,34,98,3)
                            }
                        }
                    } else if (dye == Red) {
                        rotate(-8f, Offset(57f, 29f)) {
                            drawOval(Cream, Offset(15f,15f), Size(70f,28f))
                            poly(Cream, 74,29, 99,14, 96,42)
                            drawCircle(Ink,3.2f,Offset(27f,27f))
                            repeat(6) { segment(Red, 41+it*5,22, 45+it*5,33, 2f) }
                        }
                    } else {
                        repeat(20) { segment(Ink, it*9,0, it*9-60,75, 2.3f) }
                        block(Gold,0,8,114,18)
                        repeat(5) { block(Ink, 13 + 19*it, 13, 11,8) }
                    }
                }
            }
            for (x in listOf(0f,w)) drawCircle(Paper, 5.dp.toPx(), Offset(x,h*.5f))
            repeat(12) { drawCircle(Paper, 2.dp.toPx(), Offset((it+.5f)*w/12,h)) }
        }
        Print(label, 18, mod = Modifier.padding(top = 9.dp))
    }
}

@Composable
private fun Arrow(color: Color, angle: Float = 0f) {
    Canvas(Modifier.size(32.dp).rotate(angle)) {
        scale(size.width / 32f, pivot = Offset.Zero) {
            segment(color, 1,16, 30,16, 3f)
            segment(color, 18,4, 30,17, 3f)
            segment(color, 18,28, 30,15, 3f)
        }
    }
}

@Composable
private fun Pass(mod: Modifier, active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    val seal = if (active) Green else Ink
    Column(mod.padding(horizontal = 24.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Row(Modifier.testTag("back").control("К бюджету", back).heightIn(min = 52.dp),
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Arrow(Cream, 180f)
                Print("Лиссабон", 21, Cream)
            }
            Brand(Cream)
        }
        Spacer(Modifier.height(26.dp))
        Column(Modifier.fillMaxWidth().drawWithCache {
            val step = size.width / 34
            onDrawBehind {
                rotate(-2.6f) { drawRect(Red) }
                drawRect(Cream)
                repeat(34) {
                    drawCircle(Blue, step * .32f, Offset(step * (it + .5f), 0f))
                    drawCircle(Blue, step * .32f, Offset(step * (it + .5f), size.height))
                }
            }
        }) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 23.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Print("LISBOA", 23, Blue, mono, 4f)
                Canvas(Modifier.width(142.dp).height(24.dp)) {
                    val r = Random(28)
                    repeat(60) { drawRect(Ink, Offset(it * size.width / 60, 0f),
                        Size(size.width * r.nextInt(1, 5) / 300, size.height)) }
                }
            }
            Row(Modifier.fillMaxWidth().background(Gold), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.weight(1f).aspectRatio(.76f)) {
                    clipRect {
                        scale(size.width / 158, pivot = Offset.Zero) {
                            scale(1.32f, pivot = Offset(66f,96f)) { sun(66f,96f) }
                            segment(Ink,0,6,158,31); segment(Ink,80,60,46,13,4f)
                            segment(Ink,45,160,11,210,4f); segment(Ink,105,160,141,210,4f)
                            translate(19f, 42f) { tram(Blue, Cream) }
                        }
                    }
                }
                Column(Modifier.weight(1.34f).padding(start = 8.dp), Arrangement.spacedBy(5.dp)) {
                    Print("Проездной", 31, face = serif, tracking = -1f)
                    Print("Транспорт", 19)
                    Print("40 €", 67, tracking = -3f, weight = FontWeight.Black)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 21.dp, vertical = 26.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Print("8 июня", 23)
                    Print("Карта •• 4821", 18, face = mono)
                }
                Print(if (active) "РАСХОД УЧТЁН" else "ОЖИДАЕТ УЧЁТА", 16, seal, mono, .6f,
                    Modifier.rotate(-6f).drawWithCache { onDrawBehind {
                        drawRect(seal, style = Stroke(2.3.dp.toPx()))
                    } }.padding(12.dp))
            }
            Canvas(Modifier.fillMaxWidth().height(22.dp)) {
                repeat(32) { drawRect(Ink, Offset(size.width * it / 32, center.y), Size(size.width/56, 1.5.dp.toPx())) }
                for (x in listOf(0f, size.width)) drawCircle(Blue, center.y, Offset(x, center.y))
            }
            Print("Остаток бюджета", 25, face = serif, mod = Modifier.padding(start = 22.dp, top = 14.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp),
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Print(if (active) "Было" else "Сейчас", 17)
                    Print("740 €", 34, if (active) Ink else Blue)
                    Box(Modifier.height(44.dp), Alignment.Center) { Arrow(Ink, 90f) }
                    Print(if (active) "Осталось" else "Останется", 17)
                    Print("700 €", 34, if (active) Green else Ink)
                }
                Column(Modifier.weight(1.48f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.fillMaxWidth().testTag("action")
                        .control(if (active) "Отменить учёт" else "Учесть расход", toggle)
                        .background(if (active) Green else Blue).padding(vertical = 21.dp),
                        Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                        Canvas(Modifier.size(48.dp)) {
                            scale(size.width / 48, pivot = Offset.Zero) {
                                drawCircle(Cream, 22f, Offset(24f,24f), style = Stroke(2.5f))
                                if (active) {
                                    segment(Cream,11,24,21,33,4f); segment(Cream,19,33,37,15,4f)
                                } else {
                                    segment(Cream,12,24,36,24,3f); segment(Cream,24,12,24,36,3f)
                                }
                            }
                        }
                        Print(if (active) "Расход учтён" else "Учесть расход", 21, Cream)
                    }
                    Print(if (active) "Повторите для отмены" else "Можно отменить", 15,
                        mod = Modifier.padding(top = 13.dp), weight = FontWeight.Medium)
                }
            }
        }
    }
}

private fun DrawScope.block(c: Color, x: Int, y: Int, w: Int, h: Int) =
    drawRect(c, Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()))
private fun DrawScope.segment(c: Color, x: Int, y: Int, u: Int, v: Int, stroke: Float = 2f) =
    drawLine(c, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), stroke)
private fun DrawScope.poly(c: Color, vararg xy: Int) = drawPath(Path().apply {
    moveTo(xy[0].toFloat(), xy[1].toFloat())
    for (i in 2 until xy.size step 2) lineTo(xy[i].toFloat(), xy[i+1].toFloat())
    close()
}, c)

private fun DrawScope.perforate(x: Float, h: Float, c: Color) {
    repeat(15) { drawRect(Ink, Offset(x,h*it/15),Size(1.3.dp.toPx(),h/30)) }
    for (y in listOf(0f,h)) drawCircle(c,9.dp.toPx(),Offset(x,y))
}

private fun DrawScope.tram(body: Color, trim: Color) {
    block(Ink,12,116,14,25); block(Ink,86,116,14,25)
    poly(Ink, 2,17, 18,8, 96,8, 110,17, 108,120, 94,134, 15,134, 4,120)
    block(body,6,20,100,100); block(Cream,6,21,100,58)
    poly(Ink,-4,15, 14,6, 95,6, 116,14, 116,21, -4,21)
    block(Cream,31,0,50,17); block(Ink,35,4,42,9)
    repeat(5) { block(trim,39+it*7,6,4,4) }
    repeat(3) {
        val x = 10 + 32*it
        block(Ink,x,25,28,46)
        block(Sky,x+2,28,24,17); block(Blue,x+2,47,24,21)
        poly(Cream.copy(.65f),x+2,42,x+15,28,x+22,28,x+2,51)
        segment(Ink,x+5,68,x+20,51)
    }
    block(Ink,6,75,100,4); block(trim,6,82,100,3)
    for (x in listOf(16,90)) block(Red,x,89,7,5)
    drawCircle(Ink,12f,Offset(56f,98f)); drawCircle(Cream,8f,Offset(56f,98f))
    block(Ink,1,113,110,7); block(trim,12,123,88,3); block(Ink,50,118,12,17)
}

private fun DrawScope.sun(x: Float, y: Float) {
    drawCircle(Red,61f,Offset(x,y))
    repeat(36) { i -> repeat(36) { j ->
        if ((i-18)*(i-18)+(j-18)*(j-18) < 308)
            drawCircle(Ink.copy(.34f),.92f,Offset(x-59f+3.5f*i,y-57f+3.5f*j))
    } }
}

private fun DrawScope.lisbon() {
    val r = Random(8)
    sun(356f,148f)
    block(Ink,221,139,3,180); block(Ink,216,149,18,3)
    segment(Ink,222,149,424,100,1.5f); segment(Ink,222,151,424,183,1.4f)
    segment(Ink,288,217,350,118,4f); segment(Ink,313,216,350,118)
    block(Sky,0,336,424,72)
    repeat(64) { block(Cream,r.nextInt(230),r.nextInt(341,395),r.nextInt(6,40),2) }
    repeat(11) { i ->
        val x = -12+i*24
        val y = 336 - r.nextInt(12,35) - (i*i)/3
        block(if (i%3==0) Sky else Cream,x,y,28,340-y)
        poly(if (i%2==0) Red else Blue,x-1,y,x+9,y-8,x+28,y-5,x+31,y)
        for (dy in y+3..334 step 9) repeat(3) { block(Blue,x+4+it*8,dy,4,6) }
    }
    block(Blue,174,294,32,34)
    poly(Blue,175,294,189,279,202,294)
    drawCircle(Cream,4f,Offset(189f,296f))
    for (x in listOf(166,195)) {
        block(Blue,x,275,17,53); block(Cream,x+4,281,8,15)
        poly(Red,x-2,275,x+8,255,x+19,275); block(Blue,x+7,250,2,10)
    }
    poly(Blue,87,400,284,304,424,268,424,400)
    poly(Ink,146,400,274,326,424,291,424,315)
    segment(Cream,117,400,260,336,4f); segment(Cream,316,400,334,320,4f)
    segment(Ink,138,400,260,340,3f); segment(Ink,330,400,338,328,3f)
    rotate(-6f, Offset(312f,262f)) {
        poly(Ink,317,210,455,174,455,330,317,336)
        poly(Red,329,267,455,238,455,308,329,322)
        repeat(6) { i ->
            val x = 346 + i*17
            block(Gold,x,210-i*4,14,95)
            block(Ink,x+1,215-i*4,12,55)
            block(Sky,x+3,219-i*4,9,19)
            block(Blue,x+3,241-i*4,9,24)
        }
        translate(227f,198f) { tram(Gold,Red) }
    }
    fun torn(y: Int, dye: Color) {
        drawPath(Path().apply {
            moveTo(0f,410f)
            var level = 0
            for (i in 0..220) {
                if (i%8==0) level = r.nextInt(-4,5)
                lineTo(i*2f, y + level + r.nextInt(-2,3) + i*.035f)
            }
            lineTo(440f,410f); close()
        }, dye)
    }
    torn(377,Cream); torn(384,Paper)
}
