package lab.round.ledgerb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val paper = Color(0xFFF7F0DD)
private val stock = Color(0xFFFFFAEC)
private val ink = Color(0xFF151D34)
private val blue = Color(0xFF1648BE)
private val sky = Color(0xFF91C8E2)
private val orange = Color(0xFFFF5530)
private val amber = Color(0xFFFFC12C)
private val seal = Color(0xFFAD301F)
private val valid = Color(0xFF006557)

@Composable
private fun Type(s: String, n: Int, weight: Int = 700, color: Color = ink,
                 mod: Modifier = Modifier, tracking: Float = 0f, mono: Boolean = false) {
    BasicText(s, mod, style = TextStyle(color, n.sp, FontWeight(weight),
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
        fontFeatureSettings = "tnum", letterSpacing = tracking.sp, lineHeight = (n * 1.18f).sp))
}

@Composable
private fun Modifier.press(verb: String, click: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return alpha(if (pressed || focused) .72f else 1f)
        .clickable(source, null, role = Role.Button, onClickLabel = verb, onClick = click)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(detail) { detail = false }
    Box(modifier.fillMaxSize().background(if (detail) amber else paper), Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 440.dp).fillMaxSize()) {
            key(detail) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    if (detail) Receipt(active, { detail = false }) { active = !active }
                    else Overview(active) { detail = true }
                }
            }
            val grain = remember {
                val r = Random(28)
                List(2) { List(19000) { Offset(r.nextFloat() * 424, r.nextFloat() * 870) } }
            }
            Print(424, 870, Modifier.matchParentSize()) {
                drawPoints(grain[0], PointMode.Points, ink.copy(alpha = .13f), .82f)
                drawPoints(grain[1], PointMode.Points, stock.copy(alpha = .29f), 1.04f)
            }
        }
    }
}

@Composable
private fun Print(w: Int, h: Int, m: Modifier, art: DrawScope.() -> Unit) {
    Canvas(m.clipToBounds()) {
        scale(size.width / w, size.height / h, Offset.Zero) { art() }
    }
}

private fun DrawScope.block(c: Color, x: Int, y: Int, w: Int, h: Int, r: Int = 0) =
    drawRoundRect(c, Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()), CornerRadius(r.toFloat()))
private fun DrawScope.cut(c: Color, vararg xy: Int) = drawPath(Path().apply {
    moveTo(xy[0].toFloat(), xy[1].toFloat())
    for (i in 2 until xy.size step 2) lineTo(xy[i].toFloat(), xy[i+1].toFloat())
    close()
}, c)
private fun DrawScope.line(c: Color, x: Int, y: Int, u: Int, v: Int, stroke: Float = 2f) =
    drawLine(c, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), stroke)

// Two scales of variation along a torn paper edge.
private fun DrawScope.rip(c: Color, w: Int, y: Int, end: Int, toward: Int, seed: Int = 7) {
    val random = Random(seed)
    val p = Path().apply {
        moveTo(0f, toward.toFloat())
        var kink = 0
        for (x in 0..w step 2) {
            if (random.nextInt(8) == 0) kink = random.nextInt(-3, 4)
            lineTo(x.toFloat(), y + (end - y) * x.toFloat() / w + random.nextFloat() * 4 - 2 + kink)
        }
        lineTo(w.toFloat(), toward.toFloat())
        close()
    }
    drawPath(p, c)
}

private fun DrawScope.sun(x: Int, y: Int, r: Int) {
    drawCircle(orange, r.toFloat(), Offset(x.toFloat(), y.toFloat()))
    val dots = mutableListOf<Offset>()
    for (i in -r..r step 4) for (j in -r..r step 4)
        if (i*i+j*j < r*r && j > -i/2) dots.add(Offset((x+i+3).toFloat(), (y+j).toFloat()))
    drawPoints(dots, PointMode.Points, seal.copy(alpha = .5f), 1.7f, StrokeCap.Round)
}

private fun DrawScope.gull(x: Int, y: Int) {
    cut(ink, x-13,y-3, x-4,y-3, x,y, x+6,y-6, x+14,y-7, x+7,y-4, x,y+4, x-6,y-1)
}

private fun DrawScope.street() {
    rotate(12f, Offset(305f, 0f)) {
        block(sky,305,-60,240,390)
        rotate(90f, Offset(305f,0f)) { translate(267f,0f) { rip(sky,380,0,0,-8) } }
    }
    sun(351,102,82)
    gull(257,66)
    gull(223,48)
    for (i in 0..11) {
        val x = i*38-10
        val y = if (i < 6) 300-i*5 else 215-(i-6)*16
        block(if (i%2 == 0) sky else stock,x,y,42,98)
        block(blue,x+26,y-13,5,15)
        cut(if (i%3 == 1) orange else blue,x-3,y,x+7,y-10,x+32,y-11,x+43,y+1)
        repeat(3) { col -> repeat(4) { row -> block(blue,x+5+col*11,y+6+row*15,5,9) } }
    }
    rip(blue,424,318,249,350)
    cut(ink,0,337,424,259,424,347,0,347)
    line(stock,55,350,423,268,3f)
    line(amber,268,355,423,279,4f)
    repeat(24) { line(blue,it*20,350,it*20+64,326-it*2,2f) }
    rip(stock,424,342,325,354)
    rip(paper,424,346,330,354,22)
    line(ink,163,-3,440,90,1.5f)
    line(ink,270,-2,444,127,1.1f)
    line(ink,238,22,297,138,4f)
    line(ink,222,13,250,23,5f)
    rotate(-4f, Offset(290f,220f)) { tram() }
}

private fun DrawScope.tram() {
    // Receding side, overhead vent and wooden window frames.
    cut(stock,219,129,339,129,420,167,420,282,342,313,219,313)
    cut(ink,309,134,417,170,417,278,331,310)
    cut(amber,336,228,417,221,417,264,336,287)
    cut(stock,336,148,413,176,413,218,336,224)
    for (i in 0..5) {
        val x = 343 + 16*i - i*i/2
        val y = 161 + 5*i
        block(ink,x,y,13-i,217-y)
        block(sky,x+2,y+2,8-i,19-i)
        line(ink,x,218,x,282-4*i,1.4f)
    }
    line(ink,334,241,417,231,3f)
    line(stock,349,287,414,268)
    block(ink,247,121,72,19,5)
    block(amber,251,125,62,6)
    block(ink,222,131,120,178,17)
    block(stock,226,138,111,124,14)
    block(ink,253,139,55,26,4)
    block(ink,216,130,129,8,4)
    for (i in 0..2) {
        val x = 231+35*i
        block(ink,x,168,31,57,6)
        block(sky,x+3,172,25,42,4)
        cut(blue,x+3,213,x+28,184+i*8,x+28,221,x+3,221)
        line(stock,x+4,193,x+19,174,2f)
        line(ink,x,182,x+31,182)
    }
    block(amber,221,230,116,60,4)
    block(ink,223,237,116,3)
    repeat(15) { block(ink,230+it*7,291,3,12) }
    block(ink,216,282,129,9,4)
    line(stock,225,284,338,284)
    for (x in listOf(235,280,325)) {
        val r = if (x==280) 15f else 6f
        drawCircle(ink,r,Offset(x.toFloat(),260f))
        drawCircle(stock,r*.68f,Offset(x+1f,259f))
    }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Print(30,30,Modifier.size(30.dp)) {
            cut(orange,2,7,20,0,24,13,5,17)
            cut(blue,1,8,28,8,28,22,15,30,1,22)
            line(stock,6,17,14,22)
            line(stock,14,22,23,17)
        }
        Type("КАРМАН",16,900,mod = Modifier.padding(start = 8.dp),tracking = 1.4f)
    }
}

@Composable
private fun Arrow(back: Boolean = false, color: Color = ink) {
    Print(32,24,Modifier.size(32.dp,24.dp).rotate(if (back) 180f else 0f)) {
        line(color,1,12,29,12,3f)
        line(color,19,2,29,13,3f)
        line(color,19,22,29,11,3f)
    }
}

@Composable
private fun Overview(active: Boolean, open: () -> Unit) {
    val spent = if (active) 500 else 460
    Box(Modifier.fillMaxWidth().height(354.dp)) {
        Print(424,354,Modifier.matchParentSize()) { street() }
        Column(Modifier.padding(start = 24.dp, top = 24.dp)) {
            Brand()
            Type("Лиссабон",39,900,mod = Modifier.padding(top = 19.dp),tracking = -1.3f)
            Type("Осталось",21,500,mod = Modifier.padding(top = 28.dp))
            Type("${1200-spent} €",84,900,blue,Modifier.offset(x = (-3).dp),-3.8f)
            Type("из 1 200 €",21,600)
        }
        Type("28",19,800,stock,Modifier.align(Alignment.Center).offset(64.dp,(-24).dp).rotate(-4f),mono = true)
    }
    Column(Modifier.padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().height(70.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Type("Потрачено",28,900,tracking = -.5f)
            Type("$spent €",30,900)
        }
        Spacer(Modifier.fillMaxWidth().height(2.dp).background(ink))
        Spacer(Modifier.height(7.dp))
        Category("Жильё",300,blue)
        Category("Еда",100,orange)
        Category("Транспорт",spent-400,amber)
        Spacer(Modifier.height(7.dp))
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = .3f)))
        Type(if (active) "Учтено" else "На проверке",28,900,if (active) valid else ink,Modifier.padding(top = 30.dp,bottom = 15.dp),-.5f)
        Box(Modifier.fillMaxWidth().height(143.dp).testTag("open").press("Открыть проездной",open)) {
            Print(376,143,Modifier.matchParentSize()) {
                cut(blue,10,17,360,0,368,126,15,143)
                repeat(26) { line(sky,20+it*13,18-it/2,25+it*13,141-it/2,2f) }
                block(amber,0,15,376,112)
                rip(amber,376,13,15,22)
                rip(amber,376,126,128,119,15)
                repeat(14) { block(ink,311,18+it*8,2,4) }
                for (x in listOf(0f,376f)) drawCircle(paper,10f,Offset(x,71f))
                repeat(10) { block(ink,21+it*3,31,if (it%3==0) 2 else 1,79) }
            }
            Row(Modifier.fillMaxSize().padding(start = 65.dp,end = 81.dp),Arrangement.SpaceBetween,Alignment.CenterVertically) {
                Column {
                    Type("Проездной",24,900,tracking = -.6f)
                    Type("8 июня · Транспорт",16,500,mod = Modifier.padding(top = 6.dp))
                }
                Type("40 €",25,900)
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)) { Arrow() }
        }
    }
}

@Composable
private fun Category(name: String, value: Int, color: Color) {
    Row(Modifier.fillMaxWidth().height(56.dp).semantics(mergeDescendants = true) {},verticalAlignment = Alignment.CenterVertically) {
        Type(name,20,600,mod = Modifier.width(114.dp))
        Box(Modifier.weight(1f).padding(end = 12.dp),Alignment.CenterStart) {
            Print(180,28,Modifier.fillMaxWidth().height(28.dp)) {
                repeat(30) { block(ink.copy(alpha = .36f),it*6,13,2,2) }
                val len = value*180/300
                block(color,0,6,len,16)
                rip(color,len,5,4,12,value)
                rip(color,len,22,23,15,value+1)
                repeat(len/6) { line(ink.copy(alpha = .38f),it*6,22,it*6+5,8,1.4f) }
            }
        }
        Box(Modifier.width(71.dp),Alignment.CenterEnd) { Type("$value €",22,800) }
    }
}

private fun DrawScope.tejo() {
    rip(sky,376,92,18,173)
    sun(288,91,68)
    gull(186,41)
    gull(164,58)
    cut(orange,0,148,0,131,48,117,71,119,118,136,216,115,263,137,376,109,376,153)
    rip(blue,376,146,138,173)
    rip(blue,376,170,181,160)
    val random = Random(30)
    repeat(67) {
        block(if (it%4==0) stock else sky,random.nextInt(376),random.nextInt(148,169),random.nextInt(3,18),1)
    }
    // Suspension bridge, both spans and their vertical hangers.
    var previous = 116
    for (x in 0..376 step 4) {
        val u = (x-173)/84f
        val y = when {
            x < 89 -> 116-x*x/230
            x > 257 -> 115-(376-x)*(376-x)/170
            else -> (106-49*u*u-25*u).toInt()
        }
        line(ink,x-4,previous,x,y,2.7f)
        previous = y
        if (x%8==0) line(ink,x,y,x,130-x/15,1f)
    }
    for ((x,k) in listOf(89 to 1,257 to 2)) {
        val top = 124-50*k
        for (i in 0..1) block(ink,x-7*k+i*10*k,top,4*k,150-top)
        repeat(5) {
            val y = top+(it*10+4)*k
            block(ink,x-4*k,y,9*k,2*k)
            line(ink,x-4*k,y,x+4*k,y+10*k,k.toFloat())
            line(ink,x+4*k,y,x-4*k,y+10*k,k.toFloat())
        }
        block(ink,x-10*k,145,20*k,6)
    }
    cut(ink,0,128,376,100,376,110,0,133)
    line(stock,0,130,376,103,1f)
    cut(stock,28,153,47,116,47,153)
    cut(amber,51,127,68,153,51,153)
    cut(ink,21,155,76,155,68,161,29,161)
}

@Composable
private fun Stamp(active: Boolean) {
    val c = if (active) valid else seal
    Box(Modifier.size(134.dp,112.dp).rotate(-10f),Alignment.Center) {
        Print(134,112,Modifier.matchParentSize()) {
            drawOval(c,Offset(3f,3f),Size(128f,106f),style = Stroke(3f))
            drawOval(c,Offset(8f,8f),Size(118f,96f),style = Stroke(1.4f))
            if (active) {
                line(c,52,35,63,45,5f)
                line(c,60,45,82,22,5f)
            } else {
                drawCircle(c,13f,Offset(67f,35f),style = Stroke(2.8f))
                line(c,67,26,67,36,2.6f)
                line(c,66,35,74,39,2.6f)
            }
            repeat(3) { drawCircle(c,2.5f,Offset(55f+12*it,85f)) }
        }
        Type(if (active) "УЧТЕНО" else "ОЖИДАЕТ",18,900,c,Modifier.offset(y = 8.dp),.8f)
    }
}

@Composable
private fun Receipt(active: Boolean, back: () -> Unit, change: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(85.dp),Arrangement.SpaceBetween,Alignment.CenterVertically) {
        Row(Modifier.height(52.dp).testTag("back").press("К бюджету поездки",back),verticalAlignment = Alignment.CenterVertically) {
            Arrow(true)
            Type("Лиссабон",21,800,mod = Modifier.padding(start = 10.dp))
        }
        Brand()
    }
    Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(613.dp)) {
        Print(376,613,Modifier.matchParentSize()) {
            block(ink.copy(alpha = .34f),4,13,372,594)
            block(stock,0,9,376,589)
            rip(stock,376,6,7,20)
            rip(stock,376,598,602,589)
            for (x in listOf(0f,376f)) drawCircle(amber,13f,Offset(x,468f))
            repeat(37) { block(ink.copy(alpha = .56f),16+it*9,467,5,2) }
            tejo()
        }
        Type("LISBOA",39,900,blue,Modifier.padding(start = 22.dp,top = 26.dp),-1.4f)
        Type("PASSE",15,800,blue,Modifier.padding(start = 24.dp,top = 66.dp),1.4f,mono = true)
        Column(Modifier.padding(start = 22.dp,end = 22.dp,top = 198.dp)) {
            Row(Modifier.fillMaxWidth().height(125.dp),Arrangement.SpaceBetween,Alignment.CenterVertically) {
                Column {
                    Type("Проездной",29,900,tracking = -.7f)
                    Type("40 €",72,900,mod = Modifier.offset(x = (-2).dp),tracking = -3f)
                }
                Stamp(active)
            }
            Spacer(Modifier.height(11.dp))
            for ((name,value) in listOf("Дата" to "8 июня","Категория" to "Транспорт","Оплата" to "Карта •• 4821")) {
                Row(Modifier.fillMaxWidth().height(37.dp).semantics(mergeDescendants = true) {},Arrangement.SpaceBetween,Alignment.CenterVertically) {
                    Type(name,19,400)
                    Type(value,19,700)
                }
            }
            Row(Modifier.padding(top = 26.dp).fillMaxWidth().height(121.dp),Arrangement.SpaceBetween,Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Type(if (active) "Было" else "Остаток сейчас",17,500)
                    Type("740 €",35,800)
                }
                Arrow(color = blue)
                Column(Modifier.weight(1f),horizontalAlignment = Alignment.End) {
                    Type(if (active) "Осталось" else "После учёта",17,500)
                    Type("700 €",35,900,blue)
                }
            }
        }
    }
    val verb = if (active) "Отменить учёт расхода" else "Учесть расход"
    Box(Modifier.padding(horizontal = 24.dp,vertical = 21.dp).fillMaxWidth().height(68.dp)
        .semantics { stateDescription = if (active) "Учтён" else "Ожидает подтверждения" }
        .testTag("action").press(verb,change).background(if (active) valid else ink),Alignment.Center) {
        Type(if (active) "Расход учтён" else "Учесть расход",23,800,stock)
    }
    Box(Modifier.fillMaxWidth(),Alignment.Center) {
        Type(if (active) "Нажмите ещё раз, чтобы отменить" else "Изменится только бюджет поездки",17,500)
    }
}
