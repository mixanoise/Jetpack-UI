package lab.round.ledger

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

private val Ink = Color(0xff381835)
private val Plum = Color(0xff672d61)
private val Peach = Color(0xffffad89)
private val Ice = Color(0xff90d4f0)
private val Paper = Color(0xffeffaff)
private val Mono = FontFamily.Monospace
private val Heavy = FontWeight.Black
private val Bold = FontWeight.Bold

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (!LocalInspectionMode.current && LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail) { detail = false }
    }
    val base = if (detail) Ice else Paper
    BoxWithConstraints(modifier.fillMaxSize().background(base), contentAlignment = Alignment.Center) {
        val scale = minOf(maxWidth.value / 424f, maxHeight.value / 870f)
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density * scale, d.fontScale)) {
            Box(Modifier.size(424.dp, 870.dp)) {
                if (detail) Ticket(active, { detail = false }, { active = !active })
                else Budget(active) { detail = true }
                Print {
                    val rng = Random(137)
                    repeat(15200) {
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

// Reverse of the pass. A torn magnetic strip, punch marks and overprinted security lines.
private fun DrawScope.track(x: Int) {
    val rng = Random(42)
    val edge = Path().apply {
        moveTo(430f,-4f)
        for (i in -4..874 step 2) {
            val drift = kotlin.math.sin(i * .024f) * 5 + kotlin.math.sin(i * .061f) * 3
            lineTo(x + drift + rng.nextFloat()*8f, i.toFloat())
        }
        lineTo(430f,875f)
        close()
    }
    translate(-7f, 3f) { drawPath(edge,Ice) }
    drawPath(edge,Ink)
    clipPath(edge) {
        for (i in -10..69) {
            val y = i*14f
            drawCircle(Peach.copy(.46f),54f,Offset(429f,y),style = Stroke(.9f))
        }
        rect(Ink,378f,0f,26f,870f)
        for (i in 0..30) {
            val y = i*29f
            drawCircle(Peach,7f,Offset(390f,y))
            drawCircle(Paper,7f,Offset(392f,y+1))
        }
    }
}

private fun DrawScope.seal(x: Float,y: Float,r: Float, ink: Color) {
    val center = Offset(x,y)
    repeat(38) { i ->
        rotate(i*360f/38f,center) {
            drawOval(ink,Offset(x-r,y-r*.31f),Size(r*2,r*.62f),style=Stroke(.75f))
        }
    }
    drawCircle(ink,r*.77f,center,style=Stroke(1.8f))
    drawCircle(ink,r*.72f,center,style=Stroke(.9f))
}

private fun DrawScope.pictogram(i: Int,x: Float,y: Float,c: Color) {
    translate(x,y) {
        when(i) {
            0 -> {
                line(c,-14f,-12f,-14f,10f,3f)
                line(c,-14f,5f,14f,5f,3f)
                line(c,14f,0f,14f,10f,3f)
                drawCircle(c,3.4f,Offset(-8f,-3f))
                rect(c,-2f,-6f,17f,8f)
            }
            1 -> {
                for (k in 0..2) line(c,-11f+k*4,-12f,-11f+k*4,-2f,2.4f)
                line(c,-11f,-2f,-3f,-2f,3f)
                line(c,-7f,-2f,-7f,13f,3f)
                drawOval(c,Offset(3f,-13f),Size(11f,15f))
                line(c,8.5f,0f,8.5f,13f,3f)
            }
            else -> {
                drawRect(c,Offset(-11f,-12f),Size(22f,18f),style=Stroke(3f))
                line(c,-11f,0f,11f,0f,2f)
                line(c,0f,-12f,0f,0f,2f)
                for (s in listOf(-1,1)) {
                    line(c,s*6f,7f,s*11f,13f,3f)
                    drawCircle(c,1.4f,Offset(s*7f,3f))
                }
            }
        }
    }
}

@Composable
private fun Budget(active: Boolean, open: () -> Unit) {
    val transport = if (active) 100 else 60
    val spent = 400 + transport
    val left = 1200 - spent
    Print {
        track(356)
        poly(Plum,25f,30f,52f,30f,52f,49f,39f,57f,25f,49f)
        line(Paper,30f,39f,47f,39f,3f)
        line(Ink,25f,79f,333f,79f,2f)
        for (i in 0 until 60) {
            val y = if(i%5==0) 11 else 5
            val x = 26f+i*5.14f
            line(if(i*20<spent) Plum else Ice,x,268f,x,272f+y,3f)
        }
        rotate(4f,Offset(190f,394f)) { sheet(Ice,-8,329,393,130,8) }
        rotate(-4f,Offset(190f,394f)) { sheet(Plum,40,330,357,135,6) }
        line(Ink.copy(.45f),24f,777f,333f,777f,1f)
    }
    Type("Карман",28,pos(63,25),weight=Heavy,spacing=-1.2f)
    Type("ЛИССАБОН",18,pos(224,34),Plum,Bold,Mono,2f)
    Type("Осталось на поездку",22,pos(25,105),weight=FontWeight.Medium)
    Type("$left €",116,pos(18,119),Plum,Heavy,spacing=-6f)
    Type("Потрачено $spent € из 1 200 €",22,pos(25,230),weight=FontWeight.Medium)
    Box(pos(7,310).size(392.dp,160.dp).rotate(-2f).testTag("open")
        .clickable(role=Role.Button,onClickLabel="Открыть проездной",onClick=open)) {
        Print(392,Modifier.matchParentSize()) {
            sheet(Peach,0,4,390,151,8)
            clipRect(0f,11f,390f,147f) { seal(282f,81f,92f,Plum.copy(.19f)) }
            for (i in 0..14) line(Ink,318f,15f+i*9,318f,20f+i*9,1.4f)
            for (y in listOf(10f,148f)) drawCircle(Plum,8f,Offset(318f,y))
            drawCircle(Ink,23f,Offset(353f,80f))
            arrow(353f,80f,1,Paper)
            barcode(21f,109f,97,17f,Ink)
        }
        Type(if(active) "Учтено в бюджете" else "Ждёт подтверждения",18,pos(21,24))
        Type("Проездной",31,pos(19,54),weight=Heavy,spacing=-.9f)
        Type("40 €",31,pos(231,54),weight=Heavy)
        Type("LISBOA   08 JUN",15,pos(158,109),family=Mono,spacing=1f)
    }
    Type("По категориям",29,pos(23,500),weight=Heavy,spacing=-.9f)
    val labels = listOf("Жильё","Еда","Транспорт")
    listOf(300,100,transport).forEachIndexed { i, value ->
        val h = value / 2
        val color = listOf(Plum,Peach,Ice)[i]
        Box(pos(21+i*108,539).size(99.dp,302.dp).semantics(mergeDescendants=true) {}) {
            Print(99,Modifier.matchParentSize()) {
                for(j in 0 until (178-h)/7) line(Ink.copy(.24f),49f,j*7f+8,49f,j*7f+11,1f)
                val top = 230 - h
                sheet(color,4,top,92,h+3,3)
                for (k in 0..20) for (j in 1 until h/5) {
                    drawCircle(Ink.copy(.21f),.83f,Offset(9f+k*4,top+j*5f))
                }
                if (h>44) barcode(13f,211f,72,12f,Ink.copy(.51f))
                if (i==0) seal(50f,152f,38f,Paper.copy(.28f))
                pictogram(i,50f,if(h>44) top+19f else top+15f,if(i==0) Paper else Ink)
                for(y in listOf(220f, 230f)) for(x in listOf(4f,96f))
                    drawCircle(Paper,3f,Offset(x,y))
            }
            Box(pos(0,189-h).fillMaxWidth(),contentAlignment=Alignment.Center) {
                Type("$value €",26,weight=Heavy,spacing=-.7f)
            }
            Box(pos(0,251).fillMaxWidth(),contentAlignment=Alignment.Center) {
                Type(labels[i],19,weight=FontWeight.Medium,spacing=-.35f)
            }
        }
    }
}

@Composable
private fun Ticket(active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Print {
        rotate(-4f,Offset(208f,480f)) { sheet(Peach,17,109,390,701,8) }
        sheet(Paper,0,88,424,748,8)
        track(337)
        clipRect(0f,100f,330f,432f) {
            seal(114f,298f,155f,Ice.copy(.55f))
            seal(117f,296f,154f,Plum.copy(.13f))
        }
        rotate(5f, Offset(341f,265f)) {
            sheet(Peach,275,176,160,181,9)
            seal(354f,264f,70f,Plum.copy(.47f))
            drawCircle(Peach,42f,Offset(354f,264f))
            drawCircle(Ink,42f,Offset(354f,264f),style=Stroke(2f))
            pictogram(2,354f,264f,Ink)
        }
        barcode(24f,391f,129,24f,Ink)
        for (j in 0..2) line(Ink.copy(.32f),24f,442f+56*j,314f,442f+56*j,1.2f)
        for (i in 0..39) line(Ink.copy(.7f),9f+8*i,579f,13f+8*i,579f,1.5f)
        drawCircle(Ice,12f,Offset(0f,579f))
        drawCircle(Ice,12f,Offset(339f,579f))
        arrow(164f,649f,1,Plum)
    }
    Row(pos(12,15).height(52.dp).testTag("back")
        .clickable(role=Role.Button,onClickLabel="Назад к бюджету",onClick=back)
        .padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically) {
        Print(34,Modifier.size(34.dp)) { arrow(14f,17f,-1,Ink) }
        Type("К бюджету",21,Modifier.padding(start=6.dp))
    }
    Type("ЛИССАБОН",16,pos(218,32),family=Mono,spacing=1.5f)
    Type("LISBOA   /   PASSE",16,pos(24,122),Plum,Bold,Mono,1.8f)
    Type("Проездной",42,pos(22,158),weight=Heavy,spacing=-1.4f)
    Type("40 €",110,pos(18,206),weight=Heavy,spacing=-5f)
    Box(pos(23,331).size(241.dp,40.dp).rotate(-3f)
        .background(if(active) Plum else Peach),contentAlignment=Alignment.Center) {
        Type(if(active) "УЧТЕНО В БЮДЖЕТЕ" else "ЖДЁТ ПОДТВЕРЖДЕНИЯ",18,
            color=if(active) Paper else Ink,family=Mono,spacing=.9f)
    }
    Type("8 июня",24,pos(236,388))
    listOf("Категория" to "Транспорт","Карта" to "•• 4821").forEachIndexed { i, (key,value) ->
        Row(pos(24,459+56*i).width(290.dp).semantics(mergeDescendants=true) {},
            horizontalArrangement=Arrangement.SpaceBetween) {
            Type(key,21,weight=FontWeight.Normal)
            Type(value,21)
        }
    }
    Type(if(active) "Было" else "Сейчас",18,pos(25,604),weight=FontWeight.Medium)
    Type(if(active) "Осталось" else "Останется",18,pos(204,604),Plum,FontWeight.Medium)
    Type("740 €",38,pos(23,627),weight=Heavy)
    Type("700 €",38,pos(202,627),Plum,Heavy)
    Box(pos(23,696).size(365.dp,74.dp).background(if(active) Peach else Plum)
        .testTag("action").clickable(role=Role.Button,
            onClickLabel=if(active) "Отменить учёт расхода" else "Учесть расход",onClick=toggle),
        contentAlignment=Alignment.Center) {
        Type(if(active) "Расход учтён" else "Учесть расход",25,color=if(active) Ink else Paper)
    }
    Type(if(active) "Нажмите ещё раз, чтобы отменить" else "С карты ничего не спишется",
        16,pos(24,786),weight=FontWeight.Medium)
}
