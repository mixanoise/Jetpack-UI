package lab.round

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.random.Random

private const val Ink = 0x1d152f
private const val Plum = 0x342744
private const val Cream = 0xffefcc
private const val Mint = 0xb8f49a
private const val Honey = 0xffca82
private const val Lilac = 0xdac5e7
private fun rgb(c: Int) = Color(0xff000000.toInt() or c)

// One logical pixel is the shared unit for the room, the sprites and the controls.
private class Pixels(val d: DrawScope, val width: Int, val height: Int) {
    fun r(x: Int, y: Int, w: Int, h: Int, c: Int) {
        val a = d.size.width / width
        val b = d.size.height / height
        val l = (x*a).roundToInt().toFloat()
        val t = (y*b).roundToInt().toFloat()
        d.drawRect(rgb(c), Offset(l,t), Size(((x+w)*a).roundToInt()-l, ((y+h)*b).roundToInt()-t))
    }
    fun cut(x: Int, y: Int, w: Int, h: Int, c: Int, s: Int = 2) {
        r(x+s,y,w-2*s,h,c)
        r(x,y+s,w,h-2*s,c)
        if (s>1) r(x+1,y+1,w-2,h-2,c)
    }
    fun star(x: Int, y: Int, c: Int = Cream) {
        r(x-2,y,5,1,c); r(x,y-2,1,5,c)
    }
    fun sprite(x: Int, y: Int, scale: Int, colors: IntArray, vararg rows: String, dir: Int = 1) {
        rows.forEachIndexed { j, row ->
            row.forEachIndexed { i, ch ->
                if (ch != '.') r(x+dir*i*scale,y+j*scale,scale,scale,colors[ch-'0'])
            }
        }
    }
}

private fun Pixels.sky(detail: Boolean) {
    val rand = Random(35)
    val sill = if (detail) 226 else 173
    val sky = intArrayOf(0x241c47,0x30245c,0x463173,0x604187,0x7f5094,0xa05d9b,
        0xc7709c,0xe28299,0xf99793,0xffad8e,0xffc993,0xffd59a)
    val top = if(detail) 126 else 30
    val step = if(detail) 6 else 9
    r(0,0,212,sill,sky[0])
    for(i in 1..sky.lastIndex) {
        val y = top+i*step
        r(0,y,212,sill-y,sky[i])
        repeat(20) { r(rand.nextInt(212),y-rand.nextInt(1,3),rand.nextInt(1,6),1,sky[i]) }
    }
    repeat(65) {
        val x = rand.nextInt(212); val y = rand.nextInt(top+step*4)
        if (!detail || x<25 || x>187 || y<40) r(x,y,1,1,if(it%3==0) Cream else 0xaf83c9)
    }
    if (!detail) {
        star(101,52); star(68,77); star(171,80); star(131,70)
        for(i in -11..11) {
            val w = kotlin.math.sqrt(130.0-i*i).toInt()
            val end = if(i in -11..4) 5-kotlin.math.sqrt(99.0-(i+5)*(i+5)).toInt() else w
            r(152-w,59+i,(w+end+1).coerceAtLeast(1),1,0xffe7a8)
        }
    }
    repeat(17) {
        val x = rand.nextInt(200)-10; val y = sill-rand.nextInt(41,if(detail) 73 else 88)
        val c = if(y<sill-64) 0xdc809f else 0xffac9d
        val w = rand.nextInt(12,38)
        r(x,y,w,2,c); r(x+w/3,y-2,w/3,2,c); r(x-5,y+3,w/2,1,0xffb49c)
    }
    for(layer in 0..2) {
        var x = -4
        while(x<212) {
            val w = rand.nextInt(9,20)+layer*3
            val h = rand.nextInt(21,57)-layer*8
            val y = sill-h
            val c = intArrayOf(0xae638a,0x744a7c,0x483665)[layer]
            r(x,y,w,h,c); r(x,y,2,h,if(layer==0) 0xe78695 else 0x965783)
            if(rand.nextBoolean()) {
                r(x+3,y-3,6,3,c); r(x+5,y-10,1,8,c); r(x+5,y-11,1,1,Cream)
            }
            for(j in y+3 until sill step 5) for(i in x+4 until x+w-2 step 4) {
                if(rand.nextInt(4)==0) r(i,j,2,2,if(rand.nextBoolean()) Honey else 0xed8e98)
            }
            x+=w+1
        }
    }
    for(x in if(detail) listOf(1,203) else listOf(1,45,184,203)) {
        r(x,0,8,sill,Ink); r(x+2,0,3,sill,0x493053); r(x+6,0,1,sill,0x935170)
    }
    if(!detail) {
        for(x in 0..211) {
            val y = 45-(x-106)*(x-106)/520
            r(x,y,1,2,Ink)
            if(x%24==10) {
                r(x-1,y+1,3,3,Ink); cut(x-3,y+4,7,7,0xc77779)
                cut(x-2,y+4,5,6,Honey,1); r(x-1,y+5,3,3,Cream)
            }
        }
    }
    for(side in listOf(1,-1)) repeat(if(detail) 1 else 3) { k ->
        val x = (if(side==1) 4 else 207)+side*k*9
        val n = if(detail) 7 else (if(side==1) 17 else 13)-k*4
        r(x,0,1,n*6,Ink)
        repeat(n) { j ->
            val a = x + (if(j%2==0) 0 else -5)
            val b = j*6
            cut(a,b,6,7,Ink); cut(a+1,b+1,4,5,if(j%3==0) 0x529175 else 0x32605e,1)
            r(a+1,b+1,2,1,0x96be6c)
        }
    }
    r(0,sill,212,435-sill,Ink)
    r(0,sill+2,212,5,0xe08b70); r(0,sill+3,212,1,0xffbc81)
    r(0,sill+7,212,6,0x733e5b)
    r(0,sill+15,212,435-sill-15,0x56314b)
    for(y in sill+15..434 step 20) {
        r(0,y,212,1,0xb66260); r(0,y+1,212,2,0x864359); r(0,y+19,212,1,0x321e39)
        repeat(26) { r(rand.nextInt(212),y+rand.nextInt(3,19),rand.nextInt(2,27),1,
            if(it%2==0) 0x693951 else 0x482a44) }
    }
}

private val greens = intArrayOf(Ink,0x215251,0x41865a,0x78c55a,0xc0ed77,0xf6ffac)
private fun Pixels.leaf(x: Int, y: Int, s: Int, side: Int) {
    sprite(x,y-8*s,s,greens,"....000000..","..003444440.",".03445543330",
        ".03443333220","033333322220","03223322210.","0122222110..",
        "011111100...","0000000.....",dir=side)
}

private fun Pixels.basil(bottom: Int, large: Boolean, active: Boolean) {
    val s = if(large) 4 else 3
    val y = bottom-11*s
    cut(106-11*s,bottom-2*s,22*s,3*s,0x321e39,5)
    val t = y-(if(active) 13 else 8)*s
    r(106-s,t,2*s,y-t+5,Ink); r(106-s+2,t,s-1,y-t+5,0x87b74e)
    if(active) {
        leaf(106-s,t+1,s-1,-1); leaf(106,t-4,s-1,1)
        star(68,t-7); star(148,t-15,Honey)
    }
    val a = y-8*s
    leaf(106,a,s,1); leaf(106-s,a+3,s,-1)
    leaf(106-s,y-2*s,s-1,-1); leaf(106,y-s,s-1,1)
    sprite(106-8*s,y,s,intArrayOf(Ink,0x873d4b,0xc95f4e,0xf98e5f,0xffc17a,0x542d3f,0xffaa91),
        ".00000000000000.","0444444444433330","0433333333333220","0122222222222110",
        ".05555555555550.",".04333333333210.",".04330333303210.",".03663300336610.",
        "..033333333210..","..022222222110..","...0000000000...")
}

private fun Pixels.props() {
    // A cactus, a small flowering plant, and a stack of books with tea.
    for(x in listOf(18,162)) {
        if(x==18) {
            cut(12,136,12,26,Ink); cut(14,138,8,24,0x38896c)
            r(15,140,2,18,0x87c669); cut(6,145,6,11,0x41865a); r(8,153,8,4,0x41865a)
            cut(26,141,5,10,0x41865a); r(22,149,8,4,0x41865a)
            cut(15,133,6,5,0xf98094); r(16,134,2,2,Honey)
        } else {
            repeat(4) { j ->
                val a=x-10+j*7; val b=137+(j*7)%11
                r(a,b,2,161-b,0x306158); cut(a-4,b,9,5,0xff9497); cut(a-2,b-2,5,9,0xff9497)
                r(a-1,b+1,3,3,Honey); cut(a-4,b+8,5,4,0x7ca05a,1)
            }
        }
        cut(x-11,159,22,17,Ink); cut(x-9,161,18,13,0x816dab)
        r(x-6,163,12,11,0xba8bba); r(x-11,160,22,3,0xffc1b3)
    }
    repeat(3) { i ->
        val x = 158+i%2*5; val y=223-i*10
        cut(x,y,53,12,Ink); cut(x+2,y+2,51,8,intArrayOf(0xbe5661,0x658986,0x9870a7)[i])
        r(x+8,y+4,44,4,0xffc18b); r(x+9,y+5,36,1,0xdc896f)
    }
    sprite(170,179,2,intArrayOf(Ink,0xed9269,0xffd995,0xfff0c0,0x6c3d48),
        ".0000000000...","032222222210..","034444444410..","03222222221000","03222222221220",
        "03222222221020","03222222221020","03222222221220","03222222221000",".0222222210...",
        ".0111111110...","..00000000....")
    for(j in 0..1) repeat(5) { r(176+j*7+it%2*2,174-it*3-j*2,2,4,0xffdbb2) }
    cut(-8,203,59,36,Ink); cut(-8,205,57,32,0xc78172)
    r(0,205,45,27,0xffc590); r(0,206,42,25,0xffdfa8)
    repeat(5) { r(0,211+it*4,28+it%2*9,1,0xebae87) }
    repeat(17) { r(10+it*2,238-it*2,5,4,Ink); r(11+it*2,238-it*2,3,3,0xe48c4f) }
}

@Composable
private fun Tile(x: Int, y: Int, w: Int, h: Int, painter: Pixels.() -> Unit) {
    Canvas(Modifier.offset((x*2).dp,(y*2).dp).size((w*2).dp,(h*2).dp)) {
        Pixels(this,w,h).painter()
    }
}

@Composable
private fun Label(value: String, size: Int, color: Int = Cream, mono: Boolean = false, shade: Boolean = false) {
    BasicText(value,style=TextStyle(color=rgb(color),fontWeight=FontWeight.Bold,fontSize=size.sp,
        fontFamily=if(mono) FontFamily.Monospace else FontFamily.SansSerif,
        shadow=if(shade) Shadow(rgb(Ink),Offset(0f,size*0.09f),0f) else null),maxLines=1)
}

private fun Modifier.area(x: Int,y: Int,w: Int,h: Int) =
    offset((2*x).dp,(2*y).dp).size((2*w).dp,(2*h).dp)

@Composable
private fun Key(tag: String, title: String, x: Int, y: Int, w: Int, active: Boolean, click: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val back = tag=="back"
    val h = if(back) 26 else 37
    Box(Modifier.area(x,y,w,h).testTag(tag).clickable(interactionSource=src, indication=null,
        role=Role.Button, onClick=click, onClickLabel=if(active) "Сбросить таймер" else title),
        contentAlignment=Alignment.Center) {
        Tile(0,0,w,h) {
            val b = if(pressed) 2 else 0
            if(!back) {
                cut(0,0,w,h,Ink,4)
                cut(2,b+2,w-4,h-4-b,if(active) 0xc07855 else 0x51956a,3)
                cut(2,b+2,w-4,h-8,if(active) Honey else Mint,3)
                r(5,b+2,w-10,2,if(active) Cream else 0xe0ffbf)
            } else cut(0,0,w,h,if(pressed) 0x66507f else Plum)
        }
        Row(Modifier.offset(y=(if(pressed) 2 else if(back) 0 else -3).dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
            Tile(0,0,10,10) {
                when {
                    back -> {r(0,4,10,2,Cream); repeat(4){ r(4-it,it+1,2,2,Cream); r(4-it,7-it,2,2,Cream) }}
                    active -> {repeat(4){ r(it,4+it,2,2,Ink) }; repeat(6){ r(3+it,7-it,2,2,Ink) }}
                    else -> repeat(5){ r(1,it,2+it*2,1,Ink); r(1,9-it,2+it*2,1,Ink) }
                }
            }
            Label(title,if(back) 18 else 23,if(back) Cream else Ink)
        }
    }
}

@Composable
private fun Desk(active: Boolean, open: () -> Unit) {
    Tile(14,14,17,14) { leaf(7,10,1,-1); leaf(7,8,1,1); r(7,7,2,7,Mint) }
    Box(Modifier.area(37,8,75,25),contentAlignment=Alignment.CenterStart) { Label("Росток",31,Cream,true,true) }
    val color=if(active) Honey else Mint
    Tile(117,10,84,21) { cut(0,0,84,21,Ink,3); cut(6,8,5,5,color,1) }
    Box(Modifier.area(129,10,70,21),contentAlignment=Alignment.Center) {
        Label(if(active) "Занято  18:42" else "Свободно",17,color,true)
    }
    Tile(9,261,194,164) {
        cut(0,5,194,159,Ink,5); cut(2,7,190,153,0x976594,4)
        cut(3,8,188,150,Plum,3); r(5,8,184,1,0xd498ac)
        cut(10,0,64,17,Ink,3); cut(12,2,60,13,Honey)
        for(i in 0..3) {
            val x=13+i*43
            cut(x,64,39,12,Ink); cut(x+2,66,35,8,if(i<2) 0x65925f else 0x574566)
            if(i<2) {r(x+2,66,35,5,Mint); r(x+4,66,7,1,0xe9ffbd)}
        }
        cut(119,89,10,10,Lilac,3); cut(120,90,8,8,Plum); r(123,91,1,4,Lilac); r(124,94,2,1,Lilac)
    }
    Box(Modifier.area(20,261,62,17),contentAlignment=Alignment.Center) { Label("СЕГОДНЯ",16,Ink,true) }
    Box(Modifier.area(23,284,168,32),contentAlignment=Alignment.CenterStart) { Label("Эскиз обложки",35) }
    Row(Modifier.area(23,344,166,21),horizontalArrangement=Arrangement.SpaceBetween,
        verticalAlignment=Alignment.CenterVertically) {
        Label("2 из 4 сеансов",20,Mint); Label("25 мин",19,Lilac,true)
    }
    Key("open","Открыть таймер",21,375,170,false,open)
}

@Composable
private fun Timer(active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Key("back","На стол",12,9,67,false,back)
    Box(Modifier.area(98,9,102,26),contentAlignment=Alignment.CenterEnd) { Label("2 из 4 сеансов",18,Lilac,true) }
    Box(Modifier.area(0,44,212,28),contentAlignment=Alignment.Center) { Label("Эскиз обложки",29,Cream,false,true) }
    Box(Modifier.area(0,68,212,60),contentAlignment=Alignment.Center) { Label(if(active) "18:42" else "25:00",100,Cream,true,true) }
    Tile(25,134,162,10) {
        cut(0,0,162,10,Ink); r(2,2,158,6,0x66527e)
        if(active) {r(2,2,40,6,0x78bf75); r(2,2,40,4,Mint)}
        repeat(4) { r(33+it*32,2,1,6,Ink) }
    }
    Tile(10,309,192,115) {
        cut(0,0,192,115,Ink,4); cut(2,2,188,109,0x976594,3); cut(3,3,186,107,Plum)
        r(95,13,1,34,0x735577)
    }
    for(i in 0..1) {
        Box(Modifier.area(12+i*94,319,94,16),contentAlignment=Alignment.Center) {
            Label(if(i==0) "Сеанс" else "Затем перерыв",17,Lilac)
        }
        Box(Modifier.area(12+i*94,335,94,24),contentAlignment=Alignment.Center) {
            Label(if(i==0) "25 мин" else "5 мин",26,if(i==0) Mint else Honey,true)
        }
    }
    Key("action",if(active) "Сеанс запущен" else "Начать сеанс",21,371,170,active,toggle)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    val bottom = if(detail) 268 else 214
    Box(modifier.fillMaxSize().background(rgb(Ink)),contentAlignment=Alignment.Center) {
        Box(Modifier.size(424.dp,870.dp)) {
            Tile(0,0,212,435) {
                sky(detail)
                if(!detail) props()
                basil(bottom,detail,active)
                cut(70,bottom+9,72,20,Ink,3)
                cut(72,bottom+11,68,16,0x4a3247)
                r(75,bottom+18,2,2,Honey); r(135,bottom+18,2,2,Honey)
            }
            Box(Modifier.area(70,bottom+9,72,20).semantics {
                contentDescription = if(active) "Базилик подрос" else "Растёт базилик"
            },contentAlignment=Alignment.Center) { Label("Базилик",19,Honey,true) }
            if(detail) Timer(active,{detail=false},{active=!active})
            else Desk(active) { detail=true }
        }
    }
}
