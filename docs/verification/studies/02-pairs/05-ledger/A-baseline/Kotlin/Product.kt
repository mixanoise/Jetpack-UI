package lab.round.ledgera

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val paper = Color(0xFFF8F1DF)
private val white = Color(0xFFFFFAEA)
private val navy = Color(0xFF11254A)
private val blue = Color(0xFF153FB3)
private val sun = Color(0xFFFFCD37)
private val red = Color(0xFFF65330)
private val brick = Color(0xFFA73322)
private val green = Color(0xFF00634F)
private val sky = Color(0xFF9ACBDC)
private val end = TextAlign.End
private val mid = TextAlign.Center

@Composable
private fun Type(s: String, x: Int, y: Int, pt: Int, w: Int = 385, color: Color = navy,
                 align: TextAlign = TextAlign.Start, mono: Boolean = false, bold: Boolean = true) {
    Box(Modifier.offset(x.dp, (y - pt * .65f).dp).size(w.dp, (pt * 1.3f).dp), Alignment.CenterStart) {
        BasicText(s, Modifier.fillMaxWidth(), maxLines = 1, softWrap = false, style = TextStyle(
            color = color, fontSize = pt.sp, textAlign = align,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            fontWeight = if (!bold) FontWeight.Medium else if (mono || pt < 24) FontWeight.Bold else FontWeight.Black,
            letterSpacing = (if (mono) .8f else if (pt < 24) -.3f else -.042f * pt).sp))
    }
}

@Composable
private fun BoxScope.Plate(draw: DrawScope.() -> Unit) {
    Canvas(Modifier.matchParentSize()) { scale(density, density, Offset.Zero) { draw() } }
}
private fun at(x: Int, y: Int) = Offset(x.toFloat(), y.toFloat())
private fun DrawScope.box(c: Color, x: Int, y: Int, w: Int, h: Int) =
    drawRect(c, at(x,y), Size(w.toFloat(),h.toFloat()))
private fun DrawScope.rule(c: Color, x: Int, y: Int, u: Int, v: Int, t: Float = 2f) =
    drawLine(c, at(x,y), at(u,v), t, StrokeCap.Round)
private fun DrawScope.poly(c: Color, vararg xy: Int) {
    drawPath(Path().apply {
        moveTo(xy[0].toFloat(), xy[1].toFloat())
        for (i in 2 until xy.size step 2) lineTo(xy[i].toFloat(), xy[i+1].toFloat())
        close()
    }, c)
}
private fun DrawScope.screen(c: Color, x: Int, y: Int, w: Int, h: Int, pitch: Int = 4) {
    for (i in 0 until h step pitch) for (j in 0 until w step pitch)
        drawCircle(c, pitch * .245f, at(x + j + (i / pitch % 2) * (pitch / 2), y + i))
}
private fun DrawScope.code(x: Int, y: Int, w: Int, h: Int, c: Color = navy) {
    val r = Random(37)
    var a = 0
    while (a < w) {
        val b = r.nextInt(1, 5)
        box(c,x+a,y,b,h)
        a += b + r.nextInt(1,4)
    }
}
private fun DrawScope.tear(c: Color, x: Int, y: Int, w: Int, h: Int, depth: Int = 4) {
    val random = Random(w)
    drawPath(Path().apply {
        moveTo(x.toFloat(),y.toFloat())
        for (b in 0..1) {
            var drift = 0
            for (j in 0..w step 2) {
                drift = (drift + random.nextInt(-1,2)).coerceIn(-depth,depth)
                val dy = drift + random.nextFloat() * depth
                lineTo((x + if (b == 0) j else w-j).toFloat(), y + b*h + dy)
            }
        }
        close()
    }, c)
}

// Two plates of ink on the same paper. Keep the speckle pattern fixed on each page.
@Composable
private fun BoxScope.Fibres() {
    val flecks = remember {
        val rand = Random(163)
        List(2) { List(21800) { Offset(rand.nextFloat()*424, rand.nextFloat()*870) } }
    }
    Plate {
        drawPoints(flecks[0], PointMode.Points, navy.copy(.105f), .88f)
        drawPoints(flecks[1], PointMode.Points, white.copy(.20f), 1.06f)
    }
}

private fun DrawScope.tram() {
    // Collector, curved roof, receding wooden body.
    rule(navy,56,20,118,-27,3f)
    rule(navy,62,19,118,-22,1.5f)
    rule(navy,111,-27,124,-27,4f)
    poly(navy,6,31,14,13,32,7,91,4,108,7,208,39,212,47,208,119,95,153,9,146)
    poly(white,11,29,17,16,34,10,92,7,108,11,198,39,100,22)
    poly(red,18,18,28,13,91,10,103,13,184,35,91,18)
    poly(sun,12,38,99,31,98,135,11,129)
    poly(sun,103,32,207,52,204,109,102,134)
    poly(red,103,105,205,99,204,110,102,134)
    poly(navy,104,41,207,57,205,88,104,92)
    var a = 106
    for (b in listOf(127,145,161,175,187,197,206)) {
        poly(white,a,42+(a-106)/6,b-2,42+(b-106)/6,b-2,87,a,88)
        poly(sky,a+1,45+(a-106)/6,b-3,45+(b-106)/6,b-3,78,a+1,85)
        rule(navy,a,64,b,64,2.5f)
        a = b+1
    }
    poly(navy,104,40,126,43,125,130,104,135)
    for (x in listOf(107,116)) {
        box(sky,x,46,6,38)
        box(sun,x,87,6,38)
        box(red,x+1,90,3,29)
    }
    rule(navy,126,98,205,94,3f)
    rule(navy,130,116,202,105,1.4f)
    poly(white,12,38,98,31,98,93,12,94)
    for (x in listOf(15,42,70)) {
        val y = 46 - x/14
        poly(navy,x,y,x+25,y-2,x+25,89,x,89)
        poly(sky,x+3,y+4,x+22,y+3,x+22,79,x+3,83)
        poly(white,x+5,y+4,x+14,y+4,x+4,76)
        rule(navy,x,58-x/15,x+25,57-x/15)
    }
    rule(navy,2,36,99,27,6f)
    rule(navy,99,27,211,49,6f)
    box(navy,37,16,36,25)
    box(white,40,18,30,20)
    rule(navy,8,94,99,92,3f)
    for (x in listOf(20,89)) {
        drawCircle(navy,6f,at(x,108))
        drawCircle(red,3.5f,at(x,108))
        rule(navy,x-6,120,x+6,120)
        rule(navy,x-6,124,x+6,124)
    }
    drawCircle(navy,12f,at(54,112))
    drawCircle(white,8f,at(54,112))
    rule(navy,6,132,99,139,7f)
    rule(white,7,136,94,143,1.4f)
    box(navy,44,134,19,17)
    screen(navy.copy(.45f),132,101,33,9,3)
}

private fun DrawScope.hills() {
    drawCircle(red,64f,at(335,124))
    screen(blue.copy(.46f),374,87,60,76)
    poly(sky,0,156,41,177,91,166,139,187,196,153,254,201,291,262,0,264)
    screen(blue.copy(.67f),0,175,242,87)
    for (i in 0..6) {
        val x = i * 36 - 8
        val y = listOf(176,198,188,210,176,190,172)[i]
        box(if (i%2==0) white else sun,x,y,34,264-y)
        box(blue,x+27,y,10,264-y)
        poly(red,x-4,y+2,x+8,y-11,x+30,y-11,x+39,y+2)
        box(red,x+19,y-17,5,11)
        for (a in 0..1) for (b in 0..2) {
            box(blue,x+4+a*12,y+7+b*19,7,12)
            rule(navy,x+3+a*12,y+18+b*19,x+12+a*12,y+18+b*19,1.5f)
        }
    }
    for (x in listOf(65,113)) {
        box(white,x,162,18,72)
        box(blue,x+13,162,6,70)
        poly(blue,x-2,163,x+8,144,x+20,163)
        rule(blue,x+8,141,x+8,151)
        box(navy,x+4,167,6,11)
        rule(blue,x,182,x+15,182)
    }
    poly(white,82,223,82,184,97,171,114,184,115,224)
    drawCircle(blue,6f,at(98,187))
    poly(blue,0,213,44,235,117,208,202,240,258,218,289,269,0,270)
    screen(white.copy(.42f),40,238,99,20)
    drawPath(Path().apply { moveTo(209f,49f); quadraticTo(320f,107f,439f,83f) },navy,style=Stroke(1.7f))
    rule(navy,246,50,424,119,1.4f)
    rule(navy,332,84,335,103,1.6f)
}

@Composable
private fun BoxScope.CityPassArt(x: Int, y: Int, k: Float) {
    Plate { translate(x.toFloat(), y.toFloat()) { scale(k,k,Offset.Zero) { tram() } } }
    Type("28", x+(37*k).toInt(),y+(28*k).toInt(), (19*k).toInt(),(36*k).toInt(),navy,mid)
}

@Composable
private fun Seal() {
    val c = white.copy(.8f)
    Box(Modifier.offset(280.dp,275.dp).size(104.dp).rotate(-14f)) {
        Plate {
            for (r in listOf(46f,42f)) drawCircle(c,r,at(52,52),style=Stroke(if(r==46f) 2f else 1f))
            for (i in 0..2) {
                val y = 42f+i*8
                drawPath(Path().apply { moveTo(99f,y); cubicTo(118f,y-14,136f,y+12,164f,y) },c,style=Stroke(2f))
            }
            for (i in listOf(35,69)) rule(c,20,i,84,i,1.5f)
            for (i in -1..1) drawCircle(c,if(i==0) 3f else 1.8f,at(52+i*12,24))
        }
        Type("LISBOA",0,52,21,104,c,mid,true)
        Type("PT",0,81,12,104,c,mid,true)
    }
}

private fun DrawScope.category(id: Int) {
    rotate(if(id==1) 5f else -5f,at(18,18)) {
        tear(listOf(sun,Color(0xFFFFAE91),sky)[id],0,1,36,33,1)
    }
    when(id) {
        0 -> {
            rule(navy,7,10,7,26,2.5f)
            rule(navy,7,21,29,21,3f)
            rule(navy,29,18,29,26,2.5f)
            drawCircle(navy,3f,at(13,15))
            box(navy,18,14,11,6)
        }
        1 -> {
            for(x in listOf(8,12,16)) rule(navy,x,8,x,15)
            rule(navy,8,15,16,15,3f)
            rule(navy,12,15,12,28,2.6f)
            poly(navy,21,20,23,11,27,7,27,29,24,29,24,20)
        }
        else -> {
            box(navy,9,10,18,15)
            box(white,11,12,14,6)
            for(x in listOf(13,23)) {
                drawCircle(white,1.4f,at(x,22))
                rule(navy,x,25,x,28,3f)
            }
            rule(navy,14,7,22,7)
        }
    }
}

@Composable
private fun Overview(active: Boolean, open: () -> Unit) {
    val spent = if(active) 500 else 460
    val amounts = listOf(300,100,spent-400)
    Box(Modifier.fillMaxSize()) {
        Plate {
            hills()
            poly(blue,24,20,51,20,51,40,37,48,24,40)
            rule(paper,27,27,37,33,2.5f)
            rule(paper,37,33,48,27,2.5f)
        }
        Type("Карман",59,33,25)
        Type("БЮДЖЕТ ПОЕЗДКИ",24,80,15,235,brick,mono=true)
        Type("Лиссабон",21,119,50,230)
        CityPassArt(212,111,1f)
        Plate {
            tear(white,0,240,424,208,7)
            tear(blue,0,247,424,195,6)
            box(white,25,375,374,11)
            box(sun,25,375,374*spent/1200,11)
            for (i in 0..2) {
                val y = 540 + i*56
                translate(25f,y-18f) { category(i) }
                screen(navy.copy(.30f),186,y-5,129,12)
                tear(listOf(Color(0xFFF6AD0A),red,blue)[i],185,y-6,130*amounts[i]/300,12,1)
            }
        }
        Type("ОСТАЛОСЬ",26,287,16,235,white,mono=true)
        Type("${1200-spent} €",22,332,67,249,white)
        Seal()
        Type("Потрачено $spent €",25,410,18,190,white)
        Type("Бюджет 1 200 €",214,410,18,185,white,end)
        Type("Расходы по категориям",24,487,26)
        listOf("Жильё","Еда","Транспорт").forEachIndexed { i, label ->
            Type(label,73,540+i*56,19,111)
            Type("${amounts[i]} €",319,540+i*56,21,80,navy,end)
        }
        Box(Modifier.offset(22.dp,707.dp).size(380.dp,126.dp).rotate(-1.4f)
            .testTag("open").clickable(role=Role.Button, onClick=open)) {
            Plate {
                tear(navy.copy(.22f),2,4,380,125,2)
                tear(sun,0,0,380,124,2)
                for (i in 10..118 step 8) rule(navy,292,i,292,i+3,1.3f)
                for (i in listOf(0,126)) drawCircle(paper,9f,at(292,i))
                drawCircle(navy,24f,at(336,64))
                rule(white,326,64,346,64,2.8f)
                for(i in listOf(56,72)) rule(white,338,i,346,64,2.8f)
                drawCircle(if(active) green else brick,4f,at(25,28))
            }
            Type(if(active) "РАСХОД УЧТЁН" else "ЖДЁТ ПРОВЕРКИ",38,28,15,250,if(active) green else brick,mono=true)
            Type("Проездной",20,64,28,194)
            Type("40 €",199,64,28,72,navy,end)
            Type("8 июня   /   Транспорт",21,98,17,258,bold=false)
        }
    }
}

@Composable
private fun Pass(active: Boolean) {
    val stamp = if (active) green else brick
    Box(Modifier.offset(22.dp,156.dp).size(380.dp,410.dp).rotate(-1.6f)) {
        Plate {
            tear(navy.copy(.18f),3,5,380,410,3)
            tear(white,0,0,380,410,3)
            tear(sun,0,0,380,219,3)
            drawCircle(red,57f,at(300,98))
            screen(navy.copy(.46f),336,68,44,95)
            rule(navy,186,13,378,61,1.5f)
            rule(navy,283,37,300,50)
            poly(red,62,219,380,156,380,218)
            poly(navy,100,218,380,164,380,167,128,219)
            poly(navy,180,219,380,173,380,176,199,219)
            screen(sun.copy(.62f),268,195,112,20)
            for(i in 12..365 step 9) rule(navy,i,220,i+4,220,1.5f)
            for(x in listOf(0,380)) drawCircle(paper,11f,at(x,220))
            code(23,362,134,29)
            rotate(7f,at(184,0)) { tear(white.copy(.67f),131,-11,106,24,2) }
        }
        Type("LISBOA • PASSE",22,39,15,205,navy,mono=true)
        Type("Проездной",20,84,34,178)
        Type("40 €",19,137,59,165)
        CityPassArt(189,67,.87f)
        listOf("Дата","Категория","Способ оплаты").forEachIndexed { i, s ->
            Type(s,23,255+i*37,18,148,bold=false)
            Type(listOf("8 июня","Транспорт","Карта •• 4821")[i],175,255+i*37,20,182,navy,end)
        }
        Box(Modifier.offset(182.dp,357.dp).size(176.dp,38.dp).rotate(-3f)) {
            Plate {
                drawRect(stamp,size=Size(176f,38f),style=Stroke(2.5f))
                drawRect(stamp,at(4,4),Size(168f,30f),style=Stroke(.8f))
            }
            Type(if(active) "РАСХОД УЧТЁН" else "ЖДЁТ ПРОВЕРКИ",0,19,16,176,stamp,mid,true)
        }
    }
}

@Composable
private fun Detail(active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(14.dp,8.dp).size(122.dp,50.dp).testTag("back").clickable(role=Role.Button, onClick=back)) {
            Plate {
                rule(navy,11,25,32,25,2.7f)
                for(i in listOf(16,34)) rule(navy,11,25,20,i,2.7f)
            }
            Type("Назад",44,25,20,72)
        }
        Type("Проверка расхода",22,97,40)
        Plate {
            rotate(5f,at(200,318)) {
                tear(blue,10,188,404,280,5)
                screen(white,15,210,394,230,6)
            }
            rotate(-3f,at(309,686)) { tear(sun,264,683,138,16,2) }
            rule(blue,160,676,252,676,3f)
            for(i in listOf(666,686)) rule(blue,239,i,252,676,3f)
        }
        Pass(active)
        Type(if(active) "Остаток изменился" else "Остаток после учёта",25,620,24,282)
        Type("−40 €",310,620,23,89,brick,end)
        Type("740 €",23,675,43,135)
        Type("700 €",254,675,43,144,blue,end)
        Box(Modifier.offset(24.dp,742.dp).size(376.dp,68.dp).testTag("action").clickable(role=Role.Button, onClick=toggle)) {
            Plate {
                tear(navy,2,4,376,68,1)
                tear(if(active) green else blue,0,0,376,68,1)
                if(active) {
                    rule(white,86,35,93,42,3f)
                    rule(white,93,42,106,27,3f)
                } else {
                    rule(white,87,34,105,34,3f)
                    rule(white,96,25,96,43,3f)
                }
            }
            Type(if(active) "Расход учтён" else "Учесть расход",35,34,24,341,white,mid)
        }
        Type(if(active) "Нажмите ещё раз, чтобы отменить" else "Пока в бюджете осталось 740 €",0,839,16,424,navy,mid,bold=false)
    }
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(enabled = detail) { detail = false }
    Box(modifier.fillMaxSize().background(paper)) {
        if (detail) Detail(active, { detail = false }, { active = !active })
        else Overview(active) { detail = true }
        Type("LIS / PT",240,33,14,86,navy,end,true)
        Plate { code(338,24,60,19) }
        Fibres()
    }
}
