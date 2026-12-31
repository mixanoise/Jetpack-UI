package lab.round.sprouta

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private const val Night = 0x19152c
private const val Ink = 0x130f24
private const val Milk = 0xfff2d8
private const val Lilac = 0xc9bcdf
private const val Mint = 0xa2ed97
private const val Peach = 0xffc07c
private const val Fir = 0x173932
private const val Elapsed = (25*60 - 18*60 - 42) / (25*60f)
private fun rgb(c: Int) = Color(0xff000000.toInt() or c)

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    Column(modifier.fillMaxSize().background(rgb(Night)).padding(bottom = 38.dp)) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            Canvas(Modifier.matchParentSize().clipToBounds()) {
                val art = Art(this, size.width / 212f, size.height / 227f)
                if (detail) art.garden(active) else art.desk(active)
            }
            Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 17.dp).height(52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (detail) {
                    Box(Modifier.size(50.dp).frame().testTag("back").semantics { contentDescription = "Назад" }
                        .clickable(role = Role.Button) { detail = false }, Alignment.Center) { Icon("back", 24) }
                    Spacer(Modifier.width(15.dp))
                    Label("Таймер", 29)
                } else {
                    Icon("sprout", 40)
                    Spacer(Modifier.width(9.dp))
                    Label("Росток", 32)
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.frame().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    val tone = if (detail) Lilac else if (active) Peach else Mint
                    if (!detail) {
                        Box(Modifier.size(8.dp).background(rgb(tone)))
                        Spacer(Modifier.width(9.dp))
                    }
                    Label(if (detail) "2 из 4 сеансов" else if (active) "Занято · 18:42" else "Свободно", 17, tone)
                }
            }
            if (detail) Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.weight(0.765f))
                Label("Базилик", 19, Mint)
                Spacer(Modifier.weight(0.235f))
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (detail) Timer(active) else Today(active)
            Spacer(Modifier.height(34.dp))
            val busy = detail && active
            val ink = if (busy) 0x522638 else Fir
            Row(Modifier.fillMaxWidth().height(82.dp).frame(if (busy) Peach else Mint)
                .then(if (detail) Modifier.testTag("action") else Modifier.testTag("open"))
                .clickable(role = Role.Button, onClickLabel = if (busy) "Сбросить таймер" else null) {
                    if (detail) active = !active else detail = true
                }.padding(bottom = 6.dp), Arrangement.Center, Alignment.CenterVertically) {
                if (detail) {
                    Icon(if (active) "pause" else "play", 25, ink)
                    Spacer(Modifier.width(14.dp))
                }
                Label(if (!detail) "Открыть таймер" else if (active) "Сеанс запущен" else "Начать сеанс", 25, ink)
                if (!detail) { Spacer(Modifier.width(14.dp)); Icon("arrow", 25, ink) }
            }
        }
    }
}

@Composable private fun Today(active: Boolean) {
    Spacer(Modifier.height(30.dp))
    Column(Modifier.fillMaxWidth().height(232.dp).frame().padding(horizontal = 24.dp, vertical = 27.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label("ЗАДАЧА НА СЕГОДНЯ", 14, Lilac, tracking = 1.25f)
            Spacer(Modifier.weight(1f))
            Icon("sprout", 23)
            Spacer(Modifier.width(7.dp))
            Label("Базилик", 18, Mint)
        }
        Spacer(Modifier.height(12.dp))
        Label("Эскиз обложки", 35)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label("2 из 4 сеансов", 20)
            Spacer(Modifier.weight(1f))
            Icon("clock", 20, Lilac)
            Spacer(Modifier.width(8.dp))
            Label("по 25 мин", 18, Lilac)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().height(24.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            repeat(4) { i ->
                Box(Modifier.weight(1f).fillMaxHeight().background(rgb(Ink)).padding(3.dp)) {
                    val fraction = if (i < 2) 1f else if (active && i == 2) Elapsed else 0f
                    Box(Modifier.fillMaxSize().background(rgb(0x48395f)))
                    if (fraction > 0f) Column(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(rgb(if (i == 2) Peach else Mint))) {
                        Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = .42f)))
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.fillMaxWidth().height(4.dp).background(Color.Black.copy(alpha = .22f)))
                    }
                }
            }
        }
    }
}

@Composable private fun Timer(active: Boolean) {
    Box(Modifier.height(107.dp), Alignment.Center) {
        Label(if (active) "18:42" else "25:00", 102, if (active) Mint else Milk, mono = true, tracking = -4f)
    }
    Box(Modifier.height(40.dp), Alignment.Center) { Label("Эскиз обложки", 29) }
    Spacer(Modifier.height(25.dp))
    Row(Modifier.fillMaxWidth().height(90.dp).frame(), verticalAlignment = Alignment.CenterVertically) {
        repeat(2) { i ->
            if (i == 1) Box(Modifier.width(2.dp).height(46.dp).background(rgb(0x594971)))
            Row(Modifier.weight(1f), Arrangement.Center, Alignment.CenterVertically) {
                if (i == 0) Icon("clock", 32, Mint) else Icon("cup", 34, Peach)
                Spacer(Modifier.width(12.dp))
                Column {
                    Label(if (i == 0) "Сеанс" else "Затем перерыв", 15, Lilac)
                    Spacer(Modifier.height(4.dp))
                    Label(if (i == 0) "25 минут" else "5 минут", 21)
                }
            }
        }
    }
}

@Composable private fun Label(text: String, size: Int, color: Int = Milk, mono: Boolean = false, tracking: Float = 0f) {
    BasicText(text, maxLines = 1, style = TextStyle(color = rgb(color), fontSize = size.sp, fontWeight = FontWeight.Bold,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif, letterSpacing = tracking.sp))
}

private fun Modifier.frame(button: Int = 0) = drawBehind {
    val step = (if (size.height > 70.dp.toPx()) 4.dp else 2.dp).toPx()
    fun panel(tint: Int, inset: Float, lift: Float) {
        val a = inset.dp.toPx()
        for (i in 0..2) {
            val x = a + i * step
            val y = a + (2 - i) * step
            drawRect(rgb(tint), Offset(x, y), Size(size.width - 2*x, size.height - 2*y - lift.dp.toPx()))
        }
    }
    val key = button != 0
    panel(Ink, 0f, 0f)
    panel(if (!key) 0x65517e else if (button == Mint) 0x42836a else 0xb36156, 2f, 2f)
    panel(if (key) button else 0x302642, 4f, if (key) 7f else 2f)
    if (key) drawRect(Color.White.copy(alpha = .44f), Offset(3*step, step), Size(size.width - 6*step, step))
}

private class Art(val d: DrawScope, val u: Float, val v: Float, val ox: Float = 0f, val oy: Float = 0f) {
    fun at(x: Int, y: Int, k: Float = 1f) = Art(d, u*k, v*k, ox+x*u, oy+y*v)
    fun r(x: Int, y: Int, w: Int, h: Int, c: Int, alpha: Float = 1f) {
        val a = (ox+x*u).roundToInt().toFloat()
        val b = (oy+y*v).roundToInt().toFloat()
        d.drawRect(rgb(c), Offset(a,b), Size((ox+(x+w)*u).roundToInt()-a, (oy+(y+h)*v).roundToInt()-b), alpha)
    }
    fun line(x: Int, y: Int, a: Int, b: Int, c: Int, w: Int = 1) {
        val n = max(abs(a-x),abs(b-y)).coerceAtLeast(1)
        for (i in 0..n) r(x+(a-x)*i/n-w/2, y+(b-y)*i/n-w/2, w,w,c)
    }
    fun disk(x: Int, y: Int, rad: Int, c: Int, alpha: Float = 1f) {
        for (j in -rad..rad) {
            val w = sqrt((rad*rad-j*j).toFloat()).toInt()
            r(x-w,y+j,2*w+1,1,c,alpha)
        }
    }
    fun star(x: Int, y: Int, t: Int, c: Int = Milk) {
        r(x-t,y,2*t+1,1,c); r(x,y-t-1,1,2*t+3,c)
        if (t > 2) r(x-1,y-1,3,3,c)
    }
}

@Composable private fun Icon(name: String, sizeDp: Int, c: Int = Milk) {
    Canvas(Modifier.size(sizeDp.dp)) {
        with(Art(this, size.width/16f, size.height/16f)) {
            when (name) {
                "sprout" -> {
                    r(7,7,2,8,0x72b870); r(1,4,5,4,Mint); r(3,6,5,4,0x70c869); r(3,5,2,2,0xe0ff9d)
                    r(10,1,6,5,Mint); r(8,3,6,5,0x88dc79); r(9,7,3,2,0x55ab6b); r(12,2,3,2,0xe0ff9d)
                }
                "play" -> { for (j in 0..12) r(3,2+j,13-abs(6-j)*2,1,c) }
                "pause" -> { r(3,2,4,12,c); r(10,2,4,12,c) }
                "clock" -> { disk(8,8,7,c); disk(8,8,5,0x302642); r(7,4,2,5,c); r(7,8,5,2,c) }
                "cup" -> { r(1,6,11,6,c); r(3,12,7,2,c); r(12,7,3,5,c); r(12,8,2,2,0x302642)
                    r(3,1,2,3,c); r(7,0,2,4,c); r(0,15,13,1,c) }
                else -> {
                    val a = if (name == "back") 3 else 13
                    if (a == 13) r(1,7,12,3,c)
                    line(8,3,a,8,c,3); line(a,8,8,13,c,3)
                }
            }
        }
    }
}

private val basilLeaf = listOf(
    ".....######......","..###LLLLLL##....","##LLLHHHHBGGG#...","#LLHHHBBBGGGGG#..",
    "#LHHBBBBGGGGBGG#.","#LBBBBGGGGBGGGS#.",".#LBBBGGBBGGGGS#.",".#LBGGGBGGGGSSS#.",
    "..#BGGGGGGGSSSS#.","...#GGGGGSSSSSS#.","....##GSSSSSSS#..","......###SSSSS##.",".........######.#")

private fun Art.basil(grown: Boolean) {
    fun leaf(x: Int, y: Int, k: Float, right: Boolean) = with(at(x,y,k)) {
        val colors = intArrayOf(0x142c32,0x226044,0x41964e,0x75c554,0xb6eb72,0xeafc98)
        basilLeaf.forEachIndexed { j, row -> row.forEachIndexed { i, ch ->
            val t = "#SGBLH".indexOf(ch)
            if (t >= 0) r(if (right) 15-i else i-15, j-12, 1, 1, colors[t])
        } }
    }
    line(0,-23,0,if (grown) -58 else -48,0x163531,5)
    line(-1,-23,-1,if (grown) -58 else -48,0x70ac48,2)
    if (grown) { leaf(0,-56,1.24f,false); leaf(1,-59,1f,true) }
    leaf(0,-44,1.25f,false); leaf(1,-46,1.32f,true)
    for (s in listOf(-1,1)) {
        line(0,-24,s*15,-39,0x163531,4); line(0,-24,s*15,-39,0x79bb51,2)
        leaf(s*13,if (s == 1) -35 else -33,1.25f,s == 1)
    }
    leaf(0,-31,1.16f,true); leaf(-2,-29,.94f,false)
    r(-16,-21,32,14,Ink); r(-15,-7,30,5,Ink); r(-13,-2,26,3,Ink)
    r(-14,-19,28,12,0xb94a43); r(-13,-7,26,4,0xb94a43)
    r(-14,-17,24,10,0xf47749); r(-13,-7,22,3,0xf47749); r(-13,-17,3,9,0xffb966)
    r(-19,-26,38,8,Ink); r(-17,-28,34,4,Ink); r(-16,-26,32,2,0x6f3435)
    r(-2,-28,4,3,0x41964e); r(-12,-26,3,1,0xe68862); r(7,-26,2,1,0xe68862)
    r(-17,-24,34,5,0xea603f); r(-17,-24,30,3,0xff9e55); r(-16,-24,6,2,0xffde8b)
    r(-9,-14,3,4,Ink); r(6,-14,3,4,Ink); r(-9,-14,1,1,Milk); r(6,-14,1,1,Milk)
    r(-3,-11,1,2,Ink); r(2,-11,1,2,Ink); r(-2,-10,4,2,Ink)
    r(-11,-10,4,2,0xffac8b); r(7,-10,4,2,0xffac8b)
}

private fun Art.sky(focus: Boolean) {
    val base = if (focus) 216 else 166
    val top = if (focus) 0 else 47
    val sky = if (focus) listOf(Night,0x332659,0x614487,0xb56590) else listOf(0x382c72,0x734994,0xd87499,0xffb27e)
    for (j in top until base step 2) {
        val t = (j-top)*3.7f/(base-top)
        val i = t.toInt().coerceAtMost(2)
        r(0,j,212,2,lerp(rgb(sky[i]),rgb(sky[i+1]),(t-i).coerceAtMost(1f)).toArgb())
    }
    for (i in 0..83) {
        val x = (i*59+i*i*3)%211
        val y = 48+(i*103+i*i)% (base-85)
        if (i%11 == 0) star(x,y,1) else r(x,y,1,1,Milk,if (i%3 == 0) .52f else .85f)
    }
    if (!focus) {
        disk(126,79,20,Peach,.09f); disk(126,79,15,Peach,.12f)
        for (j in -12..12) for (i in -12..12)
            if (i*i+j*j <= 145 && (i-6)*(i-6)+(j+5)*(j+5) > 109) r(126+i,79+j,1,1,0xffe39b)
        star(141,73,2,0xffffc5); star(83,85,2); star(39,69,1)
    }
    for (i in 0..6) with(at(i*37-31,base-64+(i*17)%29)) {
        val shade = if (focus) 0xb36c9d else 0xf68fa1
        r(0,0,46,2,shade,.62f); r(8,-2,31,3,shade); r(17,-5,17,4,shade)
        r(21,-7,8,3,shade); r(3,2,41,1,Peach,.55f); r(40,5,12,1,Peach,.58f)
    }
    for (layer in 0..2) {
        val step = 9+layer*5
        val wall = if (focus) listOf(0x624271,0x392957,Night)[layer] else listOf(0x90507b,0x55386c,0x322952)[layer]
        for (i in 0..(215/step+1)) {
            val x = step*i-5
            val y = base-18-(i*i*13+i*7+layer*5)%23+layer*5
            r(x,y,step-1,base-y,wall); r(x+3,y-3,step/2,3,wall)
            if (i%3 == 0) { r(x+4,y-11,1,9,wall); r(x+4,y-11,1,1,0xffaea4) }
            for (j in y+3 until base-2 step 5) for (a in 2 until step-2 step 4) {
                val n = (a*i+j*17+x)%11
                if (n < 7) r(x+a,j,2,2,if (n < 3) 0xffca78 else 0xef8597,if (n < 4) .9f else .32f)
            }
        }
    }
}

private fun Art.garden(active: Boolean) {
    sky(true)
    for (j in 0..12) r(0,177+j*3,212,4,Night,j/12f)
    val x = 106
    val y = 120
    disk(x,y,79,Ink,.25f); disk(x,y,76,Ink); disk(x,y,74,0x8771ad); disk(x,y,73,0x3b3058)
    if (active) for (j in 0..72) r(x,y-j,sqrt((73*73-j*j).toFloat()).toInt(),1,0x2d6a60)
    disk(x,y,65,Ink); disk(x,y,63,0x292248); disk(x,y,48,0x382957); disk(x,y,42,0x412d60)
    val progress = if (active) Elapsed else 0f
    for (i in 0 until 60) {
        val a = i*PI/30
        val k = if (i%5 == 0) 66 else 68
        val tone = if (i < progress*60) Mint else if (i%5 == 0) Lilac else 0x756096
        line(x+(sin(a)*k).roundToInt(),y-(cos(a)*k).roundToInt(),
            x+(sin(a)*71).roundToInt(),y-(cos(a)*71).roundToInt(),tone,3)
    }
    val a = x+(sin(progress*2*PI)*69).roundToInt()
    val b = y-(cos(progress*2*PI)*69).roundToInt()
    disk(a,b,8,Mint,.21f); disk(a,b,5,Mint); star(a,b,3)
    star(66,93,3,Peach); star(146,84,1,Mint); star(143,136,3,Peach); star(63,124,1)
    star(83,154,1,Mint); star(55,62,2); star(188,68,2,Peach); star(24,101,2)
    if (active) { star(78,79,2); star(156,109,2); star(74,140,3,Peach) }
    r(81,150,50,5,Ink,.58f); r(87,155,38,2,Ink,.5f)
    at(106,152,1.14f).basil(active)
}

private fun Art.desk(active: Boolean) {
    sky(false)
    r(0,0,212,46,Night); r(0,42,212,5,0x71405d); r(0,44,212,5,0x372440); r(0,47,212,2,Ink)
    for (x in listOf(0,197)) {
        r(x,41,15,126,Ink); r(x+2,44,11,122,0x513050); r(x+5,46,4,117,0x30203e)
    }
    for (x in listOf(56,153)) {
        r(x,49,6,115,0x231b40); r(x+1,49,2,115,0x54305c); r(x+5,49,1,115,0x995072)
    }
    for (i in 0..210) {
        val p = (i%70)-35
        val y = 56-p*p/95
        r(i,y,1,2,Ink)
        if (i%14 == 7) {
            r(i-1,y+1,3,4,Ink); disk(i,y+6,7,0xff904c,.14f); disk(i,y+6,4,0xffab55,.25f)
            disk(i,y+6,2,Peach); r(i-1,y+5,3,3,0xffffbc)
        }
    }
    for (x in listOf(3,13,186,196,207)) {
        val length = if (x == 186 || x == 13) 33 else if (x == 196) 56 else 69
        r(x,40,2,length,0x233142)
        for (j in 0..length-7 step 7) {
            val side = if (j%2 == 0) 1 else -1
            val green = if (j%3 == 0) 0x408356 else 0x276258
            line(x,41+j,x+5*side,46+j,0x182532,7)
            line(x,41+j,x+5*side,46+j,green,5); r(x+side*3,41+j,3,2,0x6db563)
        }
    }
    r(0,162,212,16,Ink); r(0,164,212,8,0x965064); r(0,164,212,2,0xe28a77); r(0,172,212,4,0x572d4d)
    r(0,178,212,40,0x864559); r(0,178,212,18,0x994c55); r(0,178,212,2,0xb9615c)
    for (i in 0..44) r((i*83)%204,182+(i*23)%35,5+i%17,1,if (i%2 == 1) 0xbf665f else 0x673655)
    r(0,195,212,1,0x65334b); r(0,216,212,2,0xd17965); r(0,218,212,4,0x47263e)
    with(at(69,169)) {
        line(0,-10,-6,-21,0x386856,3); line(1,-10,5,-25,0x386856,3)
        line(0,-12,7,-17,0x76ba61,3); line(-2,-13,-8,-16,0x76ba61,3)
        disk(-6,-21,3,0xffb482); disk(5,-25,3,Milk); disk(5,-25,1,0xffac4e)
        r(-8,-11,16,11,Ink); r(-6,-9,12,8,0x387789); r(-8,-10,16,3,0x85bfaa)
    }
    r(76,168,63,4,0x5e3148); at(108,170).basil(active)
    if (active) { star(80,106,2,0xffed93); star(134,112,2); star(77,142,2,Peach) }
    lamp()
    for (j in 0..2) with(at(if (j == 1) 155 else 150,199-j*10)) {
        val cover = listOf(0x547686,0xc65b56,0x7c5ca0)[j]
        r(-2,-1,54,12,Ink); r(0,0,50,9,cover); r(1,2,42,5,0xebac7e); r(1,3,38,1,0xffdb9a)
        r(44,1,2,7,Peach); if (j == 2) r(10,4,4,9,0xe55951)
    }
    with(at(175,177)) {
        for (i in -1..1) {
            val y = if (i == 0) -42 else -32
            r(i*9-6,y,13,-y-14,Ink); disk(i*9,y,6,Ink); disk(i*9,y,4,0x6fbd6d)
            r(i*9-4,y,9,-y-14,0x338462); r(i*9-3,y,3,-y-14,0x83ca71)
            for (j in y..-19 step 6) r(i*9+2,j,1,2,0xd0e77a)
        }
        disk(-1,-49,4,0xe15d76); disk(3,-50,3,0xff96a0); r(-1,-52,3,3,0xffdb7d)
        r(-14,-17,28,18,Ink); r(-16,-20,32,7,Ink); r(-14,-18,28,4,0xc39ab6)
        r(-12,-13,24,11,0x88619d); r(-12,-10,24,2,0xf9b6b7); r(-11,-13,3,10,0xd392b0)
    }
    with(at(39,204)) {
        r(-14,0,33,3,0x613145); r(7,-17,11,13,Ink); r(9,-15,7,9,0xf7ba78); r(11,-13,3,5,0x7f4052)
        r(-12,-21,24,19,Ink); r(-10,-4,20,5,Ink); r(-10,-19,20,16,0xf9c185); r(-8,-6,16,5,0xd67458)
        r(-9,-17,14,13,0xffdc99); r(-9,-19,18,3,0x7c4039); r(-8,-19,14,1,0x432037)
        r(-5,-13,3,4,0xcc5953); r(-1,-13,3,4,0xcc5953); r(-4,-12,5,4,0xcc5953); r(-2,-8,1,1,0xcc5953)
        for (j in 0..12) r((sin(j*.48)*2).toInt(),-24-j,2,1,Milk,.63f)
    }
    r(71,182,66,2,Ink)
    for (j in 0..26) {
        val w = 33+j/3
        r(104-w,184+j,w*2,5,Ink); r(106-w,184+j,w*2-4,3,0xc57b61)
        r(106-w,184+j,w-3,1,0xffdb9e); r(105,184+j,w-3,1,0xf2b985)
    }
    for (j in 0..4) r(78-j,189+j*4,16+j%3*2,1,0xb87462)
    line(113,202,124,190,0x81575a); r(114,193,4,5,0x81575a); r(120,196,5,3,0x81575a)
    line(124,210,144,189,Ink,4); line(125,208,144,189,0xffbb56,3); line(142,191,145,188,0xf58073,3)
}

private fun Art.lamp() {
    for (j in 0..78) r(29-j/3,121+j,29+j*2/3,1,0xffb54e,.29f-j*.002f)
    for (w in listOf(7,3)) {
        val tint = if (w == 7) Ink else 0x96616b
        line(16,187,7,140,tint,w); line(7,140,40,107,tint,w)
    }
    disk(7,140,6,Ink); disk(7,140,4,0xca6653); disk(6,139,2,Peach)
    r(-2,187,33,7,Ink); r(1,186,26,5,0xc95b45); r(3,185,20,3,Peach)
    disk(43,121,18,Peach,.16f); disk(43,121,10,Peach,.29f); disk(43,121,6,0xffef96)
    r(36,98,14,8,Ink); r(38,100,10,5,0xdf7456)
    r(34,102,18,2,Ink)
    for (j in 0..17) {
        val w = 9+j*2/3
        r(43-w,104+j,w*2,1,Ink); r(45-w,104+j,w*2-4,1,if (j > 13) 0xffbd5b else 0xe26745)
        r(47-w,104+j,5,1,0xff9c55); r(36+w,104+j,5,1,0xb94444)
    }
    r(23,120,40,3,0xffce66); r(26,122,34,2,0xfff3a4)
}
