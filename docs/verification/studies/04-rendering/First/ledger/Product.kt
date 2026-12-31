package lab.round

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import kotlin.random.Random

private val Ink = Color(0xff172652)
private val Blue = Color(0xff244cba)
private val Fire = Color(0xfff05633)
private val Brick = Color(0xff9f2d1b)
private val Gold = Color(0xffffc03b)
private val Paper = Color(0xfffff8e5)
private val Sky = Color(0xffcbdff3)
private val Teal = Color(0xff126153)
private val Mono = FontFamily.Monospace
private val Serif = FontFamily.Serif
private val Heavy = FontWeight.Black
private val Bold = FontWeight.Bold

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (!LocalInspectionMode.current && LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail) { detail = false }
    }
    val base = if (detail) Sky else Paper
    BoxWithConstraints(modifier.fillMaxSize().background(base), contentAlignment = Alignment.Center) {
        val scale = minOf(maxWidth.value / 424f, maxHeight.value / 870f)
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density * scale, d.fontScale)) {
            Box(Modifier.size(424.dp, 870.dp)) {
                if (detail) Ticket(active, { detail = false }, { active = !active })
                else Budget(active) { detail = true }
                Print {
                    val rng = Random(137)
                    repeat(20500) {
                        val c = if (rng.nextBoolean()) Ink.copy(.12f) else Paper.copy(.36f)
                        drawCircle(c, .2f + rng.nextFloat() * .65f,
                            Offset(rng.nextFloat() * 424f, rng.nextFloat() * 870f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Type(
    text: String, pt: Int, modifier: Modifier = Modifier, color: Color = Ink,
    weight: FontWeight = Bold, family: FontFamily = FontFamily.SansSerif, spacing: Float = 0f
) {
    BasicText(text, modifier, style = TextStyle(color, pt.sp, weight, fontFamily = family,
        letterSpacing = spacing.sp, fontFeatureSettings = "tnum"), maxLines = 1, softWrap = false)
}

private fun pos(x: Int, y: Int) = Modifier.offset(x.dp, y.dp)

@Composable
private fun Print(width: Int = 424, modifier: Modifier = Modifier.size(424.dp, 870.dp),
                  draw: DrawScope.() -> Unit) {
    Canvas(modifier) { scale(size.width / width, pivot = Offset.Zero) { draw() } }
}

private fun DrawScope.line(c: Color, x: Float, y: Float, x2: Float, y2: Float, w: Float = 1.5f) =
    drawLine(c, Offset(x, y), Offset(x2, y2), w)

private fun DrawScope.rect(c: Color, x: Float, y: Float, w: Float, h: Float) =
    drawRect(c, Offset(x, y), Size(w, h))

private fun DrawScope.poly(c: Color, vararg points: Float) {
    drawPath(Path().apply {
        moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
        close()
    }, c)
}

private fun DrawScope.sheet(c: Color, x: Int, y: Int, w: Int, h: Int, ragged: Int = 5) {
    val rng = Random(w + h)
    val path = Path().apply {
        moveTo(x.toFloat(), y.toFloat())
        for (i in 1..w step 2) lineTo(x + i.toFloat(), y + rng.nextFloat() * ragged)
        for (i in w downTo 0 step 2) lineTo(x + i.toFloat(), y + h - rng.nextFloat() * ragged)
        close()
    }
    drawPath(path, c)
}

private fun DrawScope.arrow(x: Float, y: Float, sign: Int, color: Color) {
    line(color, x - sign * 12, y, x + sign * 12, y, 2.6f)
    for (s in listOf(-1, 1)) line(color, x + sign * 12, y, x + sign * 3, y + 9 * s, 2.6f)
}

private fun DrawScope.barcode(x: Float, y: Float, w: Int, h: Float, c: Color) {
    val rng = Random(4821)
    var i = 0
    while (i < w) {
        val n = rng.nextInt(1, 5)
        rect(c, x+i, y, n.toFloat(), h)
        i += n + rng.nextInt(1, 4)
    }
}

// A cut-out, three-quarter view of the tram. The two print plates are slightly misregistered.
private fun DrawScope.tram() {
    drawCircle(Fire, 77f, Offset(112f, 89f))
    for (i in -18..18) for (j in -18..18) if (i*i + j*j < 345)
        drawCircle(Paper.copy(.48f), .8f, Offset(113f + i*4, 91f + j*4))
    line(Ink,24f,6f,235f,47f,1.4f)
    line(Ink,56f,62f,210f,-9f,1.4f)
    line(Ink,68f,56f,128f,109f,4f)
    line(Ink,57f,61f,79f,51f,4f)
    for (i in 0..2) {
        val x = 151f + i*32
        val y = 128f - i*26
        rect(Sky, x, y, 35f, 165f)
        poly(Blue, x-4,y, x+16,y-17, x+38,y)
        for (j in 0..3) for (k in 0..1) rect(Blue, x+6+k*14, y+9+j*24, 7f,13f)
    }
    for (i in 0..7) line(Blue, -24f + i*11, 307f, 244f, 207f + i*3, if (i%3==0) 4f else 1f)
    poly(Ink,15f,124f,28f,108f,135f,92f,205f,130f,200f,229f,134f,265f,26f,243f)
    poly(Paper,22f,136f,130f,117f,130f,194f,22f,192f)
    poly(Gold,20f,190f,130f,191f,130f,249f,24f,230f)
    poly(Gold,136f,117f,202f,139f,198f,220f,136f,248f)
    for (i in 0..2) {
        val x = 28f + i*34
        val y = 144f - i*5
        poly(Ink, x,y, x+29,y-5, x+29,180f, x,180f)
        poly(Blue, x+2,y+3, x+23,y, x+4,177f)
        line(Paper, x+19,y+4,x+6,y+24,2f)
    }
    for (i in 0..5) {
        val x = 141f + i*10
        val y = 125f + i*3
        poly(Ink,x,y,x+7,y+3,x+7,181f-i,x,181f-i)
        line(Brick,x,190f-i,x,239f-4*i,1.3f)
    }
    poly(Paper,17f,126f,128f,105f,208f,133f,201f,137f,129f,113f,18f,133f)
    poly(Ink,46f,98f,106f,90f,117f,98f,52f,109f)
    poly(Paper,27f,219f,128f,232f,128f,239f,27f,225f)
    line(Ink,24f,198f,127f,201f,3f)
    line(Ink,135f,200f,199f,184f,3f)
    drawCircle(Ink,12f,Offset(77f,213f))
    drawCircle(Paper,8f,Offset(78f,212f))
    drawCircle(Gold,4f,Offset(78f,212f))
    for (x in listOf(34f,115f)) drawCircle(Fire,4f,Offset(x,209f))
    for (i in 0..12) line(Ink,26f+i*8,237f+i,26f+i*8,253f+i,3f)
    line(Ink,23f,251f,126f,267f,4f)
}

@Composable
private fun Budget(active: Boolean, open: () -> Unit) {
    val transport = if (active) 100 else 60
    val spent = 300 + 100 + transport
    val left = 1200 - spent
    Print {
        poly(Blue,27f,28f,52f,28f,52f,48f,40f,56f,27f,48f)
        line(Paper,31f,35f,47f,35f,2f)
        line(Paper,38f,39f,46f,45f,2f)
        translate(207f,64f) { tram() }
        rotate(-3f, Offset(212f,364f)) { sheet(Blue,-20,323,465,93,9) }
        sheet(Sky,-1,329,427,92,8)
        line(Ink.copy(.45f),212f,349f,212f,401f,1f)
    }
    Type("Карман",25,pos(62,26),Blue,Heavy,spacing = -.7f)
    Type("БЮДЖЕТ ПОЕЗДКИ",14,pos(270,33),Blue,Bold,Mono,1f)
    Type("Лиссабон",52,pos(24,79),Ink,Heavy,Serif,-2f)
    Type("Осталось",21,pos(27,183),weight = FontWeight.Medium)
    Type("$left €",77,pos(23,200),Blue,Heavy,spacing = -3.6f)
    Print(175,pos(27,286).size(175.dp,14.dp)) {
        sheet(Ink.copy(.15f),0,0,175,13,2)
        sheet(Blue,0,0,175*left/1200,13,2)
    }
    for (i in 0..1) {
        val x = 28 + 211*i
        Type(if (i == 0) "Потрачено" else "Весь бюджет",17,pos(x,346),weight = FontWeight.Medium)
        Type(if (i == 0) "$spent €" else "1 200 €",30,pos(x,365),weight = Heavy)
    }
    Type("По категориям",31,pos(26,443),Ink,Bold,Serif,-.6f)
    listOf(Triple("Жильё",300,Blue),Triple("Еда",100,Fire),Triple("Транспорт",transport,Teal))
        .forEachIndexed { i, (title,value,color) ->
            Column(pos(28,498+i*57).width(368.dp).semantics(mergeDescendants = true) {}) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
                    Type(title,21,weight = FontWeight.Medium)
                    Type("$value €",21,weight = Heavy)
                }
                Spacer(Modifier.height(6.dp))
                Print(368,Modifier.size(368.dp,12.dp)) {
                    val w = 368 * value / 300
                    sheet(Ink.copy(.1f),0,0,368,12,2)
                    sheet(color,0,0,w,12,2)
                    for (k in 2 until w step 4) for (j in 0..1)
                        drawCircle(Paper.copy(.36f),.64f,Offset(k.toFloat()+j*2,4f+j*4))
                }
            }
        }
    Box(pos(16,690).size(392.dp,155.dp).testTag("open")
        .clickable(role = Role.Button, onClickLabel = "Открыть проездной", onClick = open)) {
        Print(392,Modifier.matchParentSize()) {
            rotate(-3f,Offset(196f,80f)) { sheet(Fire,8,12,370,130) }
            sheet(Gold,4,7,384,134)
            for (i in 0..13) line(Ink,325f,10f+9*i,325f,15f+9*i,1.3f)
            for (y in listOf(9f,139f)) drawCircle(Paper,8f,Offset(325f,y))
            arrow(355f,74f,1,Ink)
            barcode(23f,104f,99,14f,Ink)
        }
        Type(if (active) "Учтено в бюджете" else "Ждёт подтверждения",18,pos(23,27))
        Type("Проездной",31,pos(21,52),Ink,Heavy,Serif,-.8f)
        Type("40 €",31,pos(238,54),weight = Heavy)
        Type("LISBOA  /  08 JUN",14,pos(165,102),Ink,Bold,Mono)
    }
}

@Composable
private fun Ticket(active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    val stamp = if (active) Teal else Brick
    Print {
        for (i in 0..18) for (j in 0..9) {
            val x = 48f*j
            val y = 48f*i
            repeat(4) { rotate(90f*it, Offset(x,y)) {
                poly(Blue.copy(.14f),x,y+2,x-6,y+13,x,y+23,x+6,y+13)
            } }
        }
        rotate(3f,Offset(210f,435f)) { sheet(Blue,22,99,376,685,10) }
        rotate(-3f,Offset(212f,460f)) { sheet(Fire,23,123,376,662,8) }
        sheet(Paper,23,91,378,711,7)
        clipRect(23f,94f,401f,377f) {
            rect(Gold,23f,94f,378f,283f)
            translate(217f,105f) { scale(.95f,pivot = Offset.Zero) { tram() } }
        }
        sheet(Paper,23,349,378,42,11)
        barcode(48f,309f,147,23f,Ink)
        for (i in 0..2) line(Ink.copy(.26f),47f,413f+52*i,377f,413f+52*i,1f)
        for (i in 0..34) line(Ink.copy(.6f),39f+i*10,552f,44f+i*10,552f,1.6f)
        for (x in listOf(23f,401f)) drawCircle(Sky,14f,Offset(x,552f))
        arrow(211f,625f,1,Blue)
    }
    Row(pos(14,16).height(54.dp).testTag("back")
        .clickable(role = Role.Button, onClickLabel = "Назад к бюджету", onClick = back)
        .padding(horizontal = 11.dp),verticalAlignment = Alignment.CenterVertically) {
        Print(34, Modifier.size(34.dp)) { arrow(15f,17f,-1,Ink) }
        Type("К бюджету",20,Modifier.padding(start = 7.dp))
    }
    Type("Лиссабон",22,pos(294,30),Ink,Bold,Serif)
    Type("LISBOA    /    28E",15,pos(47,121),Ink,Bold,Mono,1f)
    Type("Проездной",40,pos(44,157),Ink,Heavy,Serif,-1.4f)
    Type("40 €",81,pos(42,207),Ink,Heavy,spacing = -4f)
    listOf("Дата" to "8 июня", "Категория" to "Транспорт","Карта" to "•• 4821")
        .forEachIndexed { i, (key,value) ->
            Row(pos(47,377+52*i).width(330.dp).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.SpaceBetween) {
                Type(key,20,weight = FontWeight.Normal)
                Type(value,21)
            }
        }
    Box(pos(76,530).size(272.dp,44.dp).rotate(-3f).background(Paper),
        contentAlignment = Alignment.Center) {
        Print(272, Modifier.matchParentSize()) {
            drawRect(stamp,Offset(2f,2f),Size(268f,40f),style=Stroke(2.3f))
            drawRect(stamp,Offset(6f,6f),Size(260f,32f),style=Stroke(1f))
        }
        Type(if (active) "УЧТЕНО В БЮДЖЕТЕ" else "ЖДЁТ ПОДТВЕРЖДЕНИЯ",18,color=stamp,
            family=Mono, spacing = 1.4f)
    }
    Type(if (active) "Было" else "Сейчас",17,pos(48,590),weight=FontWeight.Medium)
    Type(if (active) "Осталось" else "Останется",17,pos(263,590),Blue,FontWeight.Medium)
    Type("740 €",36,pos(46,608),weight=Heavy)
    Type("700 €",36,pos(261,608),Blue,Heavy)
    Box(pos(45,671).size(334.dp,67.dp).background(if (active) Teal else Blue)
        .testTag("action").clickable(role = Role.Button,
            onClickLabel = if (active) "Отменить учёт расхода" else "Учесть расход",onClick = toggle),
        contentAlignment = Alignment.Center) {
        Type(if (active) "Расход учтён" else "Учесть расход",24,color = Paper)
    }
    Box(pos(23,751).width(378.dp),contentAlignment = Alignment.Center) {
        Type(if (active) "Нажмите ещё раз, чтобы отменить" else "С карты ничего не спишется",
            16,weight = FontWeight.Normal)
    }
}
