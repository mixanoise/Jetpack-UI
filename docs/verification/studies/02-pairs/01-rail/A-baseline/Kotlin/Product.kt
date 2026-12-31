package lab.round.raila

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val ink = Color(0xff10343b)
private val coal = Color(0xff09262f)
private val pine = Color(0xff236263)
private val jade = Color(0xff6b9e91)
private val mist = Color(0xffaac4ad)
private val stock = Color(0xfffaedcf)
private val light = Color(0xfffff7e1)
private val sun = Color(0xffec5835)
private val red = Color(0xffc63d28)
private val green = Color(0xff21745e)
private val muted = Color(0xff49625f)
private val occupied = Color(0xffced2bd)
private val grain = Random(70).let { r -> List(32000) { Offset(r.nextFloat()*424, r.nextFloat()*870) } }

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    BackHandler(enabled = detail) { detail = false }
    BoxWithConstraints(modifier.fillMaxSize().background(ink)) {
        val sheet = Sheet(maxWidth.value/424, maxHeight.value/870)
        Canvas(Modifier.fillMaxSize()) {
            scale(size.width/424f, size.height/870f, Offset.Zero) {
                landscape(detail)
                if (!detail) locomotive()
                wing(if (detail) 292 else 50, 34)
                line(ink, 25, 64, 399, 64, 1.3f)
                ticket(if (detail) 201 else 399, if (detail) 638 else 622)
                if (detail) coach(active) else journey()
                drawPoints(grain.subList(0,22000), PointMode.Points, ink.copy(alpha=.085f), .93f)
                drawPoints(grain.subList(22000,32000), PointMode.Points, light.copy(alpha=.10f), .75f)
            }
        }
        with(sheet) {
            label("ВОЯЖ", if (detail) 326 else 84, 34, 82, 25, 900, italic = true, spacing = .6f)
            if (detail) {
                detailText(active) { detail = false }
                button(if (active) "Место 12 выбрано" else "Выбрать место 12", true, active) { active = !active }
            } else {
                ticketText(active)
                button(if (active) "Изменить место" else "Выбрать место", false, false) { detail = true }
            }
        }
    }
}

private class Sheet(val sx: Float, val sy: Float) {
    fun area(x: Int, y: Int, w: Int, h: Int) = Modifier.offset((x*sx).dp,(y*sy).dp).size((w*sx).dp,(h*sy).dp)
    private fun style(size: Int, weight: Int, color: Color, italic: Boolean = false, spacing: Float = 0f) =
        TextStyle(color = color, fontSize = (size*sx).sp, fontWeight = FontWeight(weight),
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal, letterSpacing = (spacing*sx).sp)

    @Composable fun label(text: String, x: Int, cy: Int, w: Int, size: Int, weight: Int = 700, color: Color = ink,
                          align: Alignment = Alignment.CenterStart, spacing: Float = 0f, italic: Boolean = false,
                          status: String? = null) {
        val bounds = area(x,cy-size,w,2*size)
        Box(if (status == null) bounds else bounds.semantics(mergeDescendants = true) { stateDescription = status },
            contentAlignment = align) {
            BasicText(text, style = style(size,weight,color,italic,spacing), softWrap = false, maxLines = 1)
        }
    }

    @Composable fun ticketText(active: Boolean) {
        label("БЛИЖАЙШАЯ ПОЕЗДКА",171,34,228,14,700,ink,Alignment.CenterEnd,1.25f)
        label("ПОЕЗД № 070",27,92,201,18,900,red,spacing = 2.1f)
        label("Урал",18,138,233,94,900,ink,spacing = -4.5f,italic = true)
        repeat(2) { i ->
            val a = if (i == 0) Alignment.CenterStart else Alignment.CenterEnd
            val x = if (i == 0) 43 else 210
            label(if (i == 0) "18 МАЯ" else "19 МАЯ",x,437,171,17,900,red,a,1.5f)
            label(if (i == 0) "18:15" else "06:40",x-2,480,175,59,900,ink,a,-2.3f)
            label(if (i == 0) "Казань" else "Екатеринбург",x,528,171,24,700,ink,a,-.5f)
        }
        label("Время местное",171,576,150,17,500,muted)
        label("ВАГОН",91,669,82,14,700,muted,spacing = 1.45f)
        label("04",90,699,82,31,900)
        label("МЕСТО",238,669,134,14,700,muted,spacing = 1.45f)
        label(if (active) "12 · у окна" else "Не выбрано",238,699,160,23,700,if (active) green else ink)
    }

    @Composable fun detailText(active: Boolean, back: () -> Unit) {
        Box(area(13,7,157,54).testTag("back").clickable(remember { MutableInteractionSource() },null,
            role = Role.Button, onClick = back), contentAlignment = Alignment.CenterStart) {
            BasicText("К поездке",Modifier.offset(x = (52*sx).dp),style = style(18,700,ink))
        }
        label("Выбор места",22,102,320,48,900,spacing = -1.6f,italic = true)
        label("«Урал» № 070   /   Вагон 04",26,144,282,19,700)
        label("ХОД ПОЕЗДА",175,237,127,15,900,ink,spacing = 1.5f)
        repeat(12) { i ->
            val target = i == 3
            val c = if (!target) muted else if (active) light else red
            val status = if (!target) "Занято" else if (active) "Выбрано, у окна" else "Свободно, у окна"
            label((i+9).toString().padStart(2,'0'),seatX(i)-30,300+99*(i/4),60,24,900,c,Alignment.Center,status = status)
        }
        label("Занято",68,592,75,16,600)
        label("Свободно",174,592,90,16,600)
        label("Выбрано",301,592,90,16,600)
        label("Место 12",115,684,151,25,900)
        label("У окна",115,713,150,18,500,muted)
        label(if (active) "Выбрано" else "Свободно",266,699,111,18,700,if (active) green else red,Alignment.CenterEnd)
    }

    @Composable fun button(title: String, action: Boolean, done: Boolean, onClick: () -> Unit) {
        val bounds = area(18,782,388,64)
        val target = if (action) bounds.testTag("action") else bounds.testTag("open")
        Box(target.background(if (done) green else red,RoundedCornerShape(6.dp))
            .semantics { if (action) stateDescription = if (done) "Выбрано" else "Свободно" }
            .clickable(remember { MutableInteractionSource() },null,role = Role.Button,
                onClickLabel = if (done) "Отменить выбор места 12" else title, onClick = onClick),
            contentAlignment = Alignment.CenterStart) {
            BasicText(title,Modifier.offset(x = (26*sx).dp),style = style(23,700,light))
            Canvas(Modifier.fillMaxSize()) {
                scale(size.width/388f,size.height/64f,Offset.Zero) {
                    if (done) check(345,32,light) else arrow(323,32,light)
                }
            }
        }
    }
}

private fun DrawScope.line(c: Color,x: Int,y: Int,u: Int,v: Int,t: Float = 2f) =
    drawLine(c,Offset(x.toFloat(),y.toFloat()),Offset(u.toFloat(),v.toFloat()),t)
private fun DrawScope.dot(c: Color,x: Int,y: Int,r: Int) = drawCircle(c,r.toFloat(),Offset(x.toFloat(),y.toFloat()))
private fun DrawScope.box(c: Color,x: Int,y: Int,w: Int,h: Int,r: Int = 0) =
    drawRoundRect(c,Offset(x.toFloat(),y.toFloat()),Size(w.toFloat(),h.toFloat()),CornerRadius(r.toFloat()))
private inline fun DrawScope.shape(c: Color, f: Path.() -> Unit) = drawPath(Path().apply(f),c)
private fun DrawScope.poly(c: Color,vararg a: Int) = shape(c) {
    moveTo(a[0].toFloat(),a[1].toFloat())
    for (i in 2 until a.size step 2) lineTo(a[i].toFloat(),a[i+1].toFloat())
    close()
}

private fun DrawScope.wing(x: Int, y: Int) {
    for (s in listOf(-1,1)) repeat(3) { i -> line(ink,x+s*10,y-5+i*5,x+s*(26-5*i),y-5+i*5,3f) }
    dot(ink,x,y,11); dot(stock,x,y,8); dot(red,x,y,5)
}
private fun DrawScope.arrow(x: Int,y: Int,c: Color) {
    line(c,x,y,x+36,y,3f)
    poly(c,x+25,y-10,x+43,y,x+25,y+10,x+30,y)
    line(c,x+5,y-5,x+21,y-5,1.6f); line(c,x+5,y+5,x+21,y+5,1.6f)
}
private fun DrawScope.check(x: Int,y: Int,c: Color) {
    poly(c,x-13,y,x-10,y-3,x-3,y+4,x+10,y-10,x+13,y-7,x-3,y+10)
}

private fun DrawScope.ticket(y: Int, tear: Int) {
    box(stock,18,y,388,760-y,5)
    for (x in listOf(18,406)) {
        dot(ink,x,tear,11)
        dot(ink,x,y,7); dot(ink,x,760,7)
    }
    repeat(33) { i -> line(ink.copy(alpha=.46f),33+i*11,tear,39+i*11,tear,1.4f) }
}

private fun DrawScope.journey() {
    arrow(190,481,red)
    line(jade,43,576,119,576,1f); line(jade,305,576,381,576,1f)
    dot(muted,154,576,9); dot(stock,154,576,7)
    line(muted,154,571,154,576); line(muted,154,576,158,578)
    line(jade,175,658,175,722,1f)
    box(ink,43,673,36,26,5); box(stock,45,675,32,19,3)
    repeat(3) { box(ink,48+it*9,679,7,10,1) }
    dot(ink,51,701,4); dot(ink,71,701,4)
    line(ink,42,708,80,708)
    box(ink,197,669,22,28,8); box(stock,199,671,18,23,6)
    box(ink,192,685,7,17,3); box(ink,217,685,7,17,3)
    box(ink,195,696,26,8,3); box(ink,199,703,3,5); box(ink,214,703,3,5)
}

private fun seatX(i: Int) = 87 + i%4*70 + (i%4/2)*40
private fun DrawScope.coach(active: Boolean) {
    line(jade,42,237,118,237,1f); line(jade,306,237,382,237,1f)
    poly(ink,152,237,160,225,168,237,162,234,162,248,158,248,158,234)
    for (x in listOf(35,389)) {
        line(pine,x,266,x,548,2.4f)
        repeat(3) { i ->
            val t = 275+i*99
            box(pine,x-5,t,10,65,4); box(mist,x-3,t+2,6,61,3)
            line(light,x-3,t+22,x+3,t+12); line(light,x-3,t+29,x+3,t+19)
        }
    }
    repeat(3) { row ->
        val y = 269+row*99
        poly(jade,206,y+41,212,y+34,218,y+41,218,y+44,212,y+38,206,y+44)
        repeat(4) { col ->
            val special = row == 0 && col == 3
            val edge = if (!special) Color(0xff889e91) else if (active) pine else red
            val cloth = if (!special) occupied else if (active) green else light
            val x = seatX(col)
            box(ink.copy(alpha=.14f),x-28,y+53,56,24,8)
            box(edge,x-27,y,54,73,10); box(cloth,x-25,y+2,50,60,8)
            box(edge,x-31,y+25,7,37,3); box(edge,x+24,y+25,7,37,3)
            box(edge,x-28,y+54,56,20,7); box(cloth,x-26,y+56,52,15,6)
            box(edge.copy(alpha=.54f),x-15,y+63,30,2,1)
            if (special && active) {
                dot(stock,x+23,y+3,14); dot(green,x+23,y+3,12)
                scale(.60f,pivot = Offset(x+23f,y+3f)) { check(x+23,y+3,light) }
            }
        }
    }
    box(Color(0xff889e91),43,583,18,18,4); box(occupied,45,585,14,14,3)
    box(red,149,583,18,18,4); box(light,151,585,14,14,3)
    box(green,276,583,18,18,4)
    scale(.5f,pivot = Offset(285f,592f)) { check(285,592,light) }
    box(ink,43,665,54,68,12); box(light,46,668,48,62,10)
    clipRect(48f,671f,92f,722f) {
        dot(sun,78,686,10); poly(jade,44,706,64,683,94,715,94,729,44,729)
        poly(pine,46,720,87,694,97,704,97,726,46,726)
        poly(ink,42,700,100,721,100,730,42,730)
    }
    line(ink,45,721,94,721,3f)
}

private fun DrawScope.fir(x: Int, y: Int, h: Int, c: Color) {
    for (i in 1..3) {
        val d = h*i/17
        poly(c,x-d,y-h+(i+1)*h/4,x,y-h+(i-1)*h/4,x+d,y-h+(i+1)*h/4)
    }
}

private fun DrawScope.landscape(detail: Boolean) {
    box(stock,0,0,424,if (detail) 188 else 298)
    if (detail) {
        line(ink,27,34,52,34,2.6f); line(ink,26,35,37,24,2.6f); line(ink,26,33,37,44,2.6f)
        dot(sun,357,139,55)
        poly(stock,355,108,425,101,425,108); box(stock,377,113,48,2)
        poly(mist,0,178,67,164,122,172,207,158,235,165,267,146,293,159,377,123,424,150,424,190,0,190)
        poly(jade,216,184,276,152,319,111,369,153,401,119,424,138,424,194,216,194)
        poly(light,277,152,319,111,348,136,326,125,334,139,314,127,306,140,305,131)
        poly(pine,319,112,370,153,395,145,424,152,424,200,209,190,253,167,295,161,333,139)
        poly(pine,0,167,97,189,161,173,191,179,256,166,289,196,0,210)
        poly(ink,0,184,87,179,181,195,311,169,365,177,424,140,424,205,0,205)
        repeat(9) { fir(357+it*9,190,25+it*4+(it%3)*6,ink) }
        return
    }
    dot(sun,325,163,80)
    poly(stock,332,119,424,111,424,119); box(stock,358,123,66,2)
    poly(stock,203,102,305,104,205,107)
    poly(mist,0,200,23,189,68,207,106,187,127,197,176,175,202,185,258,150,288,169,313,136,
        343,162,399,111,424,128,424,300,0,300)
    poly(jade,0,205,40,184,107,224,165,190,182,195,254,117,322,182,383,132,424,165,424,300,0,300)
    poly(light,190,186,254,117,300,161,270,145,279,165,253,142,229,165,236,148)
    poly(pine,254,117,319,178,344,170,383,132,424,165,424,246,233,209,252,181,270,164,264,148,279,165)
    poly(light,346,167,383,132,411,155,387,144,391,154,380,146,366,159,372,148)
    poly(pine,0,218,38,201,76,222,107,215,135,221,177,195,206,201,267,173,268,294,0,294)
    repeat(19) { fir(it*7-2,254-it,28+(it*13)%22,if (it < 10) ink else pine) }
    repeat(10) { fir(359+it*8,244,42+(it*17)%47,ink) }
    poly(ink,0,254,49,222,120,246,349,221,424,184,424,310,0,310)
}

private fun DrawScope.locomotive() {
    // Rails and running gear converge behind the coaches.
    poly(coal,0,270,424,318,424,363,324,397,0,283)
    poly(jade,343,334,424,355,424,361); poly(pine,0,286,302,397,239,397)
    poly(stock,0,277,297,399,273,399); poly(jade,0,281,258,399,244,399)
    poly(pine,0,292,170,389,136,363); poly(pine,0,314,98,385,72,358)
    poly(coal,0,261,237,251,318,365,217,350,0,277)
    for (x in intArrayOf(40,63,89,119,150,184,226)) {
        val r = x*.085f+4
        val y = 274+x*.345f
        for ((f,c) in listOf(1f to coal,.79f to jade,.65f to ink,.25f to stock)) {
            drawOval(c,Offset(x-r*f*.72f,y-r*f),Size(1.44f*r*f,2*r*f))
        }
    }
    line(pine,110,314,226,354,7f); line(stock,110,312,226,352,2.6f)

    // Roof, shoulder of the engine and passenger cars.
    shape(light) {
        moveTo(0f,252f); lineTo(105f,224f); lineTo(215f,181f)
        cubicTo(319f,141f,352f,170f,378f,245f); lineTo(0f,264f)
    }
    shape(ink) {
        moveTo(0f,254f); lineTo(105f,226f); lineTo(216f,184f)
        cubicTo(318f,145f,351f,172f,378f,245f)
        lineTo(398f,326f); quadraticTo(371f,353f,317f,367f)
        lineTo(0f,276f)
    }
    poly(pine,0,255,109,226,122,233,0,260)
    for (x in intArrayOf(1,8,16,25,35,47,60,75,92)) {
        val u = x+4+x/11
        poly(stock,x,260-x/5,u,260-u/5,u,266-u/12,x,266-x/12)
    }
    line(coal,43,246,43,287,2.5f); line(coal,109,228,109,302,5f)
    shape(pine) {
        moveTo(109f,226f); lineTo(216f,184f)
        cubicTo(318f,145f,351f,172f,378f,245f)
        lineTo(337f,294f); lineTo(232f,244f); lineTo(211f,202f); lineTo(113f,232f)
    }
    shape(jade) {
        moveTo(120f,223f); lineTo(216f,184f); cubicTo(279f,161f,320f,160f,344f,192f)
        quadraticTo(304f,155f,206f,197f)
    }
    shape(stock) {
        moveTo(122f,230f); lineTo(224f,195f); quadraticTo(303f,169f,347f,193f)
        quadraticTo(316f,180f,228f,200f)
    }
    poly(coal,115,236,177,220,184,242,115,252)
    repeat(4) { i -> line(jade,120,238+i*4,172+i*2,224+i*5,1.2f) }
    poly(jade,187,214,221,204,232,235,194,241)
    poly(coal,189,216,219,207,228,232,195,238)
    poly(mist,191,217,219,209,220,212,193,225)

    // Split windscreen and a flash of sky in the glass.
    shape(coal) {
        moveTo(232f,202f); quadraticTo(274f,190f,305f,191f)
        lineTo(314f,224f); quadraticTo(282f,219f,243f,228f)
    }
    poly(coal,314,191,347,197,362,224,323,224)
    poly(jade,236,204,280,195,248,224,244,224)
    poly(mist,236,204,266,198,240,214)
    poly(pine,282,195,296,194,264,220,254,222)
    poly(jade,318,195,345,200,324,217)
    poly(ink,245,230,318,226,369,229,375,253,261,255)

    // Continuous enamel bands wrap around the bow.
    shape(stock) {
        moveTo(0f,267f); lineTo(221f,241f); cubicTo(283f,233f,333f,277f,373f,234f)
        lineTo(376f,241f); cubicTo(335f,288f,280f,244f,221f,248f); lineTo(0f,269f)
    }
    shape(sun) {
        moveTo(0f,270f); lineTo(220f,253f); cubicTo(286f,248f,337f,296f,377f,245f)
        lineTo(383f,267f); quadraticTo(370f,293f,334f,293f); lineTo(0f,273f)
    }
    shape(stock) {
        moveTo(0f,274f); lineTo(334f,299f); quadraticTo(368f,299f,384f,272f)
        lineTo(386f,278f); quadraticTo(370f,306f,334f,306f)
    }
    repeat(3) { i -> line(stock,262+i*9,259+i*7,326,269+i*6,2f) }
    dot(coal,331,253,24); dot(stock,331,253,21); dot(ink,331,253,18)
    dot(Color(0xffffc76e),331,253,14); dot(light,329,251,11)
    dot(light,248,267,6); dot(red,248,267,4)
    poly(coal,242,302,333,312,369,306,388,289,398,327,365,349,317,367,256,349)
    repeat(5) { n ->
        val y = 305 + n*8
        line(pine,248+n*3,y,340+n,y+12,3f)
        line(pine,340+n,y+12,387+n*2,y-10,3f)
    }
    line(jade,336,307,344,353,3f)
    poly(sun,255,343,344,357,397,321,400,330,346,366,256,349)
    poly(coal,256,349,345,366,399,330,397,338,346,375,273,359)
}
