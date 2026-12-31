package lab.round.sprout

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

private const val Ink = 0x1c0a13
private const val Plum = 0x29101c
private const val Cream = 0xffefcc
private const val Coral = 0xff8166
private const val Honey = 0xffca82
private const val Rose = 0xe9b7ab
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

private val greens = intArrayOf(Ink,0x28322a,0x566239,0x9e9b49,0xf5c36c,0xffefb2)
private fun Pixels.leaf(x: Int,y: Int,s: Int,side: Int) {
    sprite(x,y-8*s,s,greens,"....000000..","..003444440.",".03445543330",
        ".03443333220","033333322220","03223322210.","0122222110..",
        "011111100...","0000000.....",dir=side)
}

// From behind the herbs, across the slanting sill to the illustrator's desk.
private fun Pixels.room(detail: Boolean, active: Boolean) {
    val o = if(detail) 59 else 0
    val rng = Random(721)
    fun block(x:Int,y:Int,w:Int,h:Int,c:Int) = r(x,y+o,w,h,c)
    fun oval(x:Int,y:Int,w:Int,h:Int,c:Int) {
        for(j in -h..h) {
            val a=(w*kotlin.math.sqrt(1.0-j*j.toDouble()/(h*h))).roundToInt()
            block(x-a,y+j,a*2+1,1,c)
        }
    }
    fun stroke(x:Int,y:Int,u:Int,v:Int,s:Int,c:Int) {
        val count=maxOf(kotlin.math.abs(u-x),kotlin.math.abs(v-y),1)
        for(i in 0..count) block(x+(u-x)*i/count,y+(v-y)*i/count,s,s,c)
    }
    r(0,0,212,435,Plum)
    val sky=intArrayOf(0x351423,0x431926,0x54202c,0x702b36,0x943845,0xb74c4b)
    for(i in sky.indices) block(0,(if(detail) 80 else 38)+i*(if(detail) 5 else 10),212,110,sky[i])
    // Rain, roof outlines and progressively denser rows of illuminated windows.
    for(layer in 0..2) {
        var x=0
        val wall=intArrayOf(0x873440,0x602334,0x341522)[layer]
        while(x<212) {
            val w=rng.nextInt(13,27)
            val y=rng.nextInt(75,106)+layer*16-x/10+(if(detail) 16 else 0)
            block(x,y,w,188-y,wall)
            block(x+3,y-4,6,4,wall)
            if(rng.nextBoolean()) {
                block(x+5,y-11,1,10,wall)
                block(x+5,y-12,1,1,Coral)
            }
            block(x,y,w,1,0xd65b55)
            for(j in y+4..174 step 6) for(i in x+2 until x+w-2 step 5)
                if(rng.nextInt(6)<=layer+1) block(i,j,2,3,
                    if(rng.nextInt(4)==0) 0xffc37e else 0xe26553)
            x+=w+1
        }
    }
    repeat(105) {
        val x=rng.nextInt(212)
        val y=rng.nextInt(if(detail) 88 else 38,148)
        val l=rng.nextInt(2,8)
        stroke(x,y,x-l/3,y+l,1,if(it%6==0) 0xed9077 else 0x9e5657)
    }
    for(x in listOf(117,196)) {
        block(x,if(detail) 84 else 0,7,160,Ink)
        block(x,if(detail) 84 else 0,1,160,0x833b40)
    }
    for(x in 0..211) {
        val y=186-x/5
        block(x,y-9,1,90,Ink); block(x,y-5,1,6,0xb55744)
        block(x,y-5,1,1,0xee9564); block(x,y+2,1,7,0x602533)
        block(x,y+11,1,104,0x672435)
        for(j in 0..5) {
            block(x,y+11+j*17,1,2,0x3b1626)
            block(x,y+13+j*17,1,1,0x963936)
        }
    }
    for(x in listOf(131,161,193)) {
        val y=186-x/5
        block(x-6,y-19,14,17,Ink)
        block(x-4,y-18,10,15,0xb44939)
        block(x-8,y-19,18,4,0xfe9060)
        for(j in 0..2) {
            val a=x-5+j*6
            block(a,y-29-j,2,10+j,0x455330)
            oval(a,y-28-j,4,6,0x475134)
            oval(a-1,y-31-j,2,2,0xb9a458)
            if(x==161) oval(a,y-34-j,3,3,Coral)
        }
    }
    // Pooled light and a jointed enamel lamp.
    for(i in 0..3) oval(64,213,98-12*i,32-i*4,intArrayOf(0x873631,0xb84b32,0xdb663b,0xf9934d)[i])
    for(i in 0..95) {
        val l=50-i/2
        val w=35+i
        block(l,111+i,w,1,if(i<40) 0xfda358 else 0xfcaa5d)
        block(l+7,111+i,w-14,1,if(i<57) 0xffc266 else 0xffb459)
        if(i<45) block(l+12,111+i,w-24,1,0xffdd87)
        repeat(i/20+1) {
            block(l+rng.nextInt(w),111+i,1,1,if(it%2==0) 0xffda80 else 0xf49a4b)
        }
    }
    oval(12,209,24,7,Ink); oval(12,207,22,5,0x9d3030)
    oval(13,205,18,3,Coral)
    stroke(10,201,-5,98,8,Ink); stroke(14,201,-1,98,2,0xb24740)
    stroke(-4,99,54,75,7,Ink); stroke(-4,99,54,75,2,0xf87c51)
    oval(57,81,9,9,Ink); oval(57,81,5,5,0xe3583e)
    for(i in 0..26) {
        val w=10+i*3/4
        val x=58+i/3
        block(x-w,83+i,w*2,1,Ink)
        if(i>1) {
            block(x-w+3,83+i,w*2-6,1,0xac2f31)
            block(x-w+11,83+i,w*2-14,1,0xf1533d)
            block(x+w-10,83+i,4,1,0xff9960)
        }
    }
    oval(66,110,33,7,Ink); oval(66,110,30,5,0xff914f)
    oval(66,110,26,3,Cream); oval(66,113,9,5,0xfff7d1)
    repeat(48) {
        val x=rng.nextInt(35,101); val y=rng.nextInt(121,187)
        block(x,y,1,1,0xfff8c7)
    }
    // Cover proof and pencil, foreshortened on the desk.
    fun page(x:Int,y:Int,w:Int,h:Int,c:Int) {
        for(j in 0 until h) for(i in 0 until w step 2)
            block(x+i+j/2,y+j-i/6,2,1,c)
    }
    page(26,198,78,47,Ink); page(29,199,72,42,0xcb643f)
    page(29,196,72,42,Cream)
    page(36,199,60,3,0x7f3234); page(38,204,30,1,0xa75339)
    oval(85,211,13,10,0xfa6443)
    for(i in 0..49) {
        val h=if(i<26) 3+minOf(i,26-i) else 3+minOf(i-26,49-i)*2
        block(55+i,226-i/6-h,1,h,0x6e3731)
    }
    stroke(49,228,105,219,1,Ink)
    stroke(108,227,146,200,4,Ink); stroke(108,227,146,200,2,0xffba52)
    stroke(108,227,103,232,2,Cream)
    // The basil cuts into the pool of light from the near right edge.
    val x=if(active) 160 else 174
    val y=if(active) 132 else 167
    stroke(x,y,193,248,8,Ink); stroke(x,y,193,248,3,0x808344)
    if(active) {
        leaf(158,139+o,4,-1); leaf(161,134+o,4,1)
        star(139,93+o,Cream); star(179,87+o,Honey)
    }
    leaf(171,177+o,5,1); leaf(169,181+o,5,-1)
    leaf(186,225+o,6,-1); leaf(188,211+o,5,1)
    leaf(204,252+o,6,-1)
    for(i in 0..211) {
        val a=246-i/24
        block(i,a,1,6,Ink); block(i,a+6,1,180,Plum); block(i,a+4,1,1,0xb2534c)
    }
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
        fontFamily=if(mono) FontFamily.Monospace else if(size>=29) FontFamily.Serif else FontFamily.SansSerif,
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
                cut(2,b+2,w-4,h-4-b,if(active) 0xc07855 else 0xb03e3a,3)
                cut(2,b+2,w-4,h-8,if(active) Honey else Coral,3)
                r(5,b+2,w-10,2,if(active) Cream else 0xffba8c)
            } else cut(0,0,w,h,if(pressed) 0x743041 else Plum)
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
    Tile(14,14,17,14) { leaf(7,10,1,-1); leaf(7,8,1,1); r(7,7,2,7,Coral) }
    Box(Modifier.area(37,8,75,25),contentAlignment=Alignment.CenterStart) { Label("Росток",32,Cream,false,true) }
    val color=if(active) Honey else Coral
    Tile(117,10,84,21) { cut(0,0,84,21,Ink,3); cut(6,8,5,5,color,1) }
    Box(Modifier.area(129,10,70,21),contentAlignment=Alignment.Center) {
        Label(if(active) "Занято  18:42" else "Свободно",17,color,true)
    }
    Tile(16,259,180,12) {
        r(57,6,122,1,0x7e3641); r(175,5,4,3,Coral)
    }
    Box(Modifier.area(16,257,62,17),contentAlignment=Alignment.CenterStart) { Label("СЕГОДНЯ",17,Coral,true) }
    Box(Modifier.area(15,275,182,35),contentAlignment=Alignment.CenterStart) { Label("Эскиз обложки",40) }
    Row(Modifier.area(16,314,180,21),horizontalArrangement=Arrangement.SpaceBetween,
        verticalAlignment=Alignment.CenterVertically) {
        Label("2 из 4 сеансов",20,Cream); Label("25 мин",20,Honey,true)
    }
    Tile(16,342,180,12) {
        for(i in 0..3) {
            val x=i*46
            cut(x,0,41,12,Ink); cut(x+2,2,37,8,if(i<2) 0xb43435 else 0x603041)
            if(i<2) {r(x+2,2,37,5,Coral); r(x+4,2,7,1,0xffcf9b)}
        }
    }
    Key("open","Открыть таймер",15,377,182,false,open)
}

@Composable
private fun Timer(active: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Key("back","На стол",12,9,67,false,back)
    Box(Modifier.area(98,9,102,26),contentAlignment=Alignment.CenterEnd) { Label("2 из 4 сеансов",18,Rose,true) }
    Box(Modifier.area(0,39,212,28),contentAlignment=Alignment.Center) { Label("Эскиз обложки",29,Cream,false,true) }
    Box(Modifier.area(0,63,212,60),contentAlignment=Alignment.Center) { Label(if(active) "18:42" else "25:00",100,Cream,true,true) }
    Tile(25,126,162,10) {
        cut(0,0,162,10,Ink); r(2,2,158,6,0x773543)
        if(active) {r(2,2,40,6,0xb7443d); r(2,2,40,4,Coral)}
        repeat(4) { r(33+it*32,2,1,6,Ink) }
    }
    Tile(105,328,2,28) { r(0,0,1,28,0x803944) }
    for(i in 0..1) {
        Box(Modifier.area(12+i*94,319,94,16),contentAlignment=Alignment.Center) {
            Label(if(i==0) "Сеанс" else "Затем перерыв",17,Rose)
        }
        Box(Modifier.area(12+i*94,335,94,24),contentAlignment=Alignment.Center) {
            Label(if(i==0) "25 мин" else "5 мин",26,if(i==0) Coral else Honey,true)
        }
    }
    Key("action",if(active) "Сеанс запущен" else "Начать сеанс",15,377,182,active,toggle)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    val marker = if(detail) 274 else 215
    Box(modifier.fillMaxSize().background(rgb(Ink)),contentAlignment=Alignment.Center) {
        Box(Modifier.size(424.dp,870.dp)) {
            Tile(0,0,212,435) {
                room(detail,active)
                cut(132,marker,70,20,Ink,3)
                cut(134,marker+2,66,16,0x602730)
                r(137,marker+9,2,2,Honey); r(195,marker+9,2,2,Honey)
            }
            Box(Modifier.area(132,marker,70,20).semantics {
                contentDescription = if(active) "Базилик подрос" else "Растёт базилик"
            },contentAlignment=Alignment.Center) { Label("Базилик",19,Cream,true) }
            if(detail) Timer(active,{detail=false},{active=!active})
            else Desk(active) { detail=true }
        }
    }
}
