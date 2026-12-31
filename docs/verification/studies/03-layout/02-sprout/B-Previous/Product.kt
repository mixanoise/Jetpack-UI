package lab.round.sproutb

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
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import kotlin.random.Random

private const val Night = 0x201D34
private const val Paper = 0xFFF0D6
private const val Gold = 0xFFCA79
private const val Mint = 0xB9EA90
private const val Lilac = 0xCDC0DE
private const val Ink = 0x1B162C
private const val Task = "Эскиз обложки"
private fun rgb(c: Int) = Color(c or 0xFF000000.toInt())

@Composable private fun Type(
    text: String, size: Int, color: Int = Paper, mono: Boolean = true,
    bold: Boolean = true, tracking: Int = 0, modifier: Modifier = Modifier
) {
    BasicText(text, modifier, style = TextStyle(color = rgb(color), fontSize = size.sp,
        lineHeight = (size * 1.2f).sp, letterSpacing = tracking.sp,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal))
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    val time = if (active) "18:42" else "25:00"
    if (detail && LocalOnBackPressedDispatcherOwner.current != null) BackHandler { detail = false }
    BoxWithConstraints(modifier.fillMaxSize().background(rgb(Night)), contentAlignment = Alignment.TopCenter) {
        val fullHeight = maxHeight
        key(detail) {
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = fullHeight), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 24.dp),
                        Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        if (detail) {
                            Row(Modifier.heightIn(min = 48.dp).testTag("back")
                                .clickable(role = Role.Button) { detail = false },
                                verticalAlignment = Alignment.CenterVertically) {
                                Mark("back", 24, Gold); Type(" К столу", 20)
                            }
                            Type("Сеанс 3 из 4", 17, Lilac)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Mark("sprout", 35, Mint); Type(" Росток", 29)
                            }
                            val status = if (active) Gold else Mint
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Mark(if (active) "busy" else "ready", 18, status)
                                Type(if (active) " Занято" else " Свободно", 18, status)
                            }
                        }
                    }
                    val height = if (detail) 119 else 150
                    Box(Modifier.fillMaxWidth().aspectRatio(160f / height)) {
                        Canvas(Modifier.fillMaxSize().semantics {
                            contentDescription = if (active) "Базилик подрос" else "Молодой базилик"
                        }) { Pixels(this, 160, height).room(detail, active) }
                        if (!detail) Column(Modifier.fillMaxSize()) {
                            Spacer(Modifier.weight(120f))
                            Column(Modifier.weight(20f).fillMaxWidth(52f / 160), Arrangement.Center, Alignment.CenterHorizontally) {
                                Type(if (active) "ОСТАЛОСЬ" else "СЕАНС", 12, Lilac, tracking = 1)
                                Type(time, 29, if (active) Gold else Paper)
                            }
                            Spacer(Modifier.weight(10f))
                        }
                    }
                }
                if (detail) {
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Herb(false); Spacer(Modifier.height(8.dp)); Title(31)
                    }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Type(time, 104, if (active) Gold else Paper)
                        Spacer(Modifier.height(12.dp))
                        Meter(25, if (active) 378f / 1500 else 0f)
                        Spacer(Modifier.height(20.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Type("Фокус 25 мин", 18, Lilac)
                            Type("Затем перерыв 5 мин", 18, Lilac)
                        }
                    }
                } else {
                    Column(Modifier.padding(start = 26.dp, top = 12.dp, end = 26.dp)) {
                        Type("ЗАДАЧА НА СЕГОДНЯ", 15, Gold, tracking = 2)
                        Spacer(Modifier.height(8.dp)); Title(37)
                        Spacer(Modifier.height(12.dp)); Herb(true)
                    }
                    Column(Modifier.padding(horizontal = 26.dp, vertical = 14.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Type("Завершено 2 из 4 сеансов", 18)
                            Type("по 25 мин", 18, Lilac)
                        }
                        Spacer(Modifier.height(14.dp))
                        Meter(4, .5f)
                    }
                }
                Footer(detail, active) { if (detail) active = !active else detail = true }
            }
        }
    }
}

@Composable private fun Title(size: Int) =
    Type(Task, size, mono = false, modifier = Modifier.semantics { heading() })

@Composable private fun Herb(full: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mark("leaf", 25, Mint)
        Type(if (full) " Выращиваем базилик" else " Базилик", 18, Mint)
    }
}

@Composable private fun Meter(n: Int, amount: Float) {
    Canvas(Modifier.fillMaxWidth().height(19.dp).semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(amount, 0f..1f)
    }) {
        val p = Pixels(this, 376, 19)
        val gap = if (n == 4) 8 else 3
        val unit = (376f + gap) / n
        repeat(n) { i ->
            val x = round(unit * i).toInt()
            val width = round(unit * (i + 1)).toInt() - gap - x
            val fill = round((amount * n - i).coerceIn(0f, 1f) * width).toInt()
            p.r(x, 0, width, 19, 0x6C607F)
            p.r(x, 0, width, 3, 0x39314D)
            p.r(x, 0, fill, 19, if (n == 4) 0x508465 else 0xC6794A)
            p.r(x, 0, fill, 15, if (n == 4) Mint else Gold)
            p.r(x, 0, fill, 3, 0xFFF9B6)
        }
    }
}

@Composable private fun Footer(detail: Boolean, active: Boolean, tap: () -> Unit) {
    val undo = detail && active
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val label = if (!detail) "Открыть таймер" else if (active) "Сеанс запущен" else "Начать сеанс"
    val control = if (detail) Modifier.testTag("action") else Modifier.testTag("open")
    Column(Modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(control.fillMaxWidth().heightIn(min = 72.dp)
            .clickable(source, null, role = Role.Button, onClickLabel = if (undo) "Отменить сеанс" else label, onClick = tap),
            contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                with(Pixels(this, 94, 18)) {
                    val y = if (pressed) 2 else 0
                    val base = if (undo) 0x50966F else 0xB75D45
                    val face = if (undo) Mint else Gold
                    r(2, y, 90, 18-y, base); r(1, y+1, 92, 16-y, base); r(0, y+2, 94, 14-y, base)
                    r(0, y+2, 94, 12, face); r(1, y+1, 92, 14, face); r(2, y, 90, 16, face)
                    r(2, y, 90, if (focused) 2 else 1, 0xFFF5BA); r(1, y+1, 1, 3, 0xFFF5BA)
                }
            }
            Row(Modifier.padding(top = if (pressed) 8.dp else 0.dp, bottom = 6.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                if (detail) Mark(if (undo) "check" else "play", 24, Night)
                Type(label, 22, Night)
                if (!detail) Mark("next", 24, Night)
            }
        }
        Box(Modifier.heightIn(min = 42.dp), contentAlignment = Alignment.Center) {
            if (undo) Type("Нажмите ещё раз для отмены", 15, Lilac, false, false)
        }
    }
}

@Composable private fun Mark(kind: String, side: Int, color: Int) {
    Canvas(Modifier.size(side.dp)) {
        with(Pixels(this, 12, 12)) {
            when (kind) {
                "back", "next" -> {
                    r(1, 5, 10, 2, color)
                    repeat(5) {
                        val x = if (kind == "back") it else 10-it
                        r(x, 5-it, 2, 2, color); r(x, 5+it, 2, 2, color)
                    }
                }
                "play" -> repeat(5) { r(2 + it * 2, 1 + it, 2, 10 - 2 * it, color) }
                "check" -> {
                    repeat(4) { r(it, 5 + it, 2, 3, color) }
                    repeat(7) { r(4 + it, 8 - it, 2, 3, color) }
                }
                "leaf" -> leaf(0, 1, 1, false)
                "sprout" -> {
                    r(5, 5, 2, 6, color); r(0, 2, 4, 3, 0x74BD72); r(2, 3, 3, 3, 0x74BD72)
                    r(6, 2, 5, 3, color); r(8, 1, 4, 3, color); r(7, 3, 2, 1, 0xFFFDAB)
                    r(2, 10, 8, 2, Gold); r(4, 9, 4, 1, Gold)
                }
                else -> {
                    r(3, 1, 6, 10, color); r(1, 3, 10, 6, color)
                    if (kind == "busy") r(3, 5, 6, 2, Night) else r(3, 3, 3, 2, Paper)
                }
            }
        }
    }
}

// Snap shared edges to the same physical pixel, including at fractional densities.
private class Pixels(private val canvas: DrawScope, width: Int, height: Int) {
    private val dx = canvas.size.width / width
    private val dy = canvas.size.height / height
    private val random = Random(98)
    fun r(x: Int, y: Int, w: Int, h: Int, c: Int, opacity: Float = 1f) {
        if (w <= 0 || h <= 0) return
        val l = round(x * dx); val t = round(y * dy)
        canvas.drawRect(rgb(c).copy(alpha = opacity), Offset(l, t),
            Size(round((x+w)*dx)-l, round((y+h)*dy)-t))
    }
    private fun disk(x: Int, y: Int, radius: Int, c: Int, alpha: Float) {
        for (i in -radius..radius) {
            val d = sqrt((radius*radius-i*i).toFloat()).toInt()
            r(x-d, y+i, d*2+1, 1, c, alpha)
        }
    }
    private fun star(x: Int, y: Int, c: Int = 0xFFF2B7) {
        r(x-2,y,5,1,c); r(x,y-2,1,5,c); r(x,y,1,1,0xFFFFFF)
    }
    private fun skyline(detail: Boolean) {
        val bands = intArrayOf(0x292451,0x383064,0x443977,0x574289,0x754D96,0x97599B,
            0xB6669A,0xD77997,0xEB8993,0xFFA181,0xFFBB88,0xFFCC92,0xFFBB88)
        val moon = if (detail) 120 else 106
        for (i in bands.indices) r(0, i*7, 160, 7, bands[i])
        repeat(85) { r(random.nextInt(160),random.nextInt(55),1,1,Paper,random.nextFloat()*.7f+.25f) }
        star(32,29); star(59,38); star(88,19); star(130,39)
        disk(moon,31,17,Gold,.09f); disk(moon,31,13,Gold,.16f)
        for (i in -10..10) {
            val d = sqrt((105-i*i).toFloat()).toInt()
            val cut = 5 - sqrt((100-(i+4)*(i+4)).coerceAtLeast(0).toFloat()).toInt()
            r(moon-d,31+i,if (i>6) 2*d+1 else minOf(2*d+1,d+cut),1,0xFFF3B2)
        }
        repeat(15) {
            val x = random.nextInt(155); val y = random.nextInt(42,68)
            r(x,y,minOf(160-x,random.nextInt(6,32)),1,0xFFBCAB,.45f)
            r(x+2,y-1,minOf(158-x,random.nextInt(3,12)),1,0xF694AD,.65f)
        }
        for (layer in 0..2) {
            var x = 0
            while (x < 160) {
                val w = minOf(160-x, random.nextInt(7,16) + layer*2)
                val y = random.nextInt(51,75) + layer*6
                val wall = when (layer) { 0 -> 0x9A547C; 1 -> 0x623E72; else -> 0x39335B }
                if (w >= 6) {
                    r(x+2,y-2,w-5,4,wall)
                    if (random.nextBoolean()) { r(x+3,y-8,1,7,wall); r(x+3,y-9,1,1,0xFF9691) }
                }
                r(x,y,w,96-y,wall); r(x,y,1,96-y,0xFFD698,.26f)
                for (a in x+2 until x+w-1 step 4) for (b in y+3 until 93 step 5)
                    if (random.nextInt(3) != 0) r(a,b,2,2,if (a%3 == 0) 0xFFA087 else 0xFFDC94,
                        if (random.nextBoolean()) .27f else .94f)
                x += w
            }
        }
        if (detail) r(0,0,160,96,0x31234D,.32f)
    }
    private fun window(detail: Boolean) {
        for (x in if (detail) listOf(3,149) else listOf(1,46,118,151)) {
            r(x,0,8,99,Ink); r(x+1,0,3,96,0x583150); r(x+4,0,1,96,0x975369)
        }
        if (!detail) {
            r(0,0,160,4,Ink)
            for (x in 0..159) {
                val d = x%80-40; val y = 14-d*d/140
                r(x,y,1,2,Ink)
                if (x%16 == 8) {
                    r(x-1,y,3,4,Ink); disk(x,y+5,6,0xFF7957,.15f); disk(x,y+5,4,Gold,.27f)
                    r(x-1,y+4,3,4,Gold); r(x,y+4,1,3,0xFFFDBE)
                }
            }
        }
        repeat(4) { j ->
            val x = if (j < 2) 4+j*11 else 155-(j-2)*12
            r(x,0,1,40-j*3,Ink)
            repeat(7-j) {
                val a = if (it%2 == 0) x-5 else x
                val y = it*6+1
                r(a,y,6,4,0x254145); r(a+1,y+3,4,3,0x254145); r(a+1,y,4,2,0x518365)
            }
        }
    }
    fun leaf(x: Int, y: Int, k: Int, flip: Boolean) {
        val colors = intArrayOf(0,0x183538,0x246048,0x388550,0x56AE53,0x9CDE54,0xE4FC80)
        val rows = arrayOf(".....#######","...##ddeeec#","..#deeedcca#",".#dedddbcba#",
            ".#eddbccba#.",".#ddbcbbba#.",".#cbcbbb##..",".#bbaa##....","#a####......")
        rows.forEachIndexed { j, row -> row.forEachIndexed { i, p ->
            if (p != '.') r(x + k*(if (flip) 11-i else i),y+j*k,k,k,colors[".#abcde".indexOf(p)])
        } }
    }
    private fun basil(k: Int, b: Int, active: Boolean) {
        fun box(x: Int, y: Int, w: Int, h: Int, color: Int) = r(80+x*k,b+y*k,w*k,h*k,color)
        box(-15,0,32,1,0x482439)
        val tiers = if (active) 3 else 2
        box(-1,-12-tiers*9,3,12+tiers*9,0x163339); box(-1,-11-tiers*9,1,12+tiers*9,0x89B852)
        for (i in 0 until tiers) {
            val spread = 6-i*2; val y = -29-9*i
            for (j in 0..spread) box(-j,y+8+(spread-j)/2,2*j+1,2,0x23573F)
            leaf(80-(spread+11)*k,b+(y+1)*k,k,true)
            leaf(80+(spread-1)*k,b+y*k,k,false)
        }
        box(-11,-15,22,14,Ink); box(-10,-2,20,2,Ink)
        box(-10,-13,20,10,0xB74C40); box(-9,-12,16,11,0xDF6B44); box(-9,-12,13,10,0xFA9453)
        box(-9,-12,2,7,0xFFBF71); box(-13,-18,26,6,Ink); box(-12,-17,24,4,0xD05948)
        box(-12,-17,21,3,0xFF9755); box(-11,-16,5,1,0xFFDA87); box(-8,-18,16,1,0x5A3440)
        for (x in listOf(-5,3)) { box(x,-9,2,3,Ink); box(x-1,-6,3,1,0xFA6355) }
        box(-2,-7,1,1,Ink); box(1,-7,1,1,Ink); box(-1,-6,2,1,Ink)
        if (active) { star(80-19*k,b-39*k); star(80+21*k,b-31*k); star(80+16*k,b-45*k) }
    }
    private fun sill(b: Int) {
        r(0,b-5,160,19,Ink); r(0,b-4,160,11,0x9C5050)
        r(0,b-3,160,7,0xD68359); r(0,b+3,160,1,0xFFBA6B); r(0,b+7,160,3,0x59304B)
        repeat(21) { r(random.nextInt(143),random.nextInt(b-2,b+3),random.nextInt(3,17),1,0xB86550) }
        val cactus = if (b == 95) 133 else 144
        val flowers = if (b == 95) 49 else 15
        for (x in listOf(cactus,flowers)) {
            r(x-11,b-1,25,2,0x793C47)
            if (x == cactus) {
                for (a in listOf(-7,7,0)) {
                    val y = b - if (a == 0) 39 else if (a < 0) 29 else 25
                    r(x+a-3,y,7,b-y-14,Ink); r(x+a-2,y-1,5,b-y-13,0x318065)
                    r(x+a-2,y,2,b-y-15,0x83CB6B)
                    for (j in y+2..b-14 step 4) r(x+a+1,j,1,1,0xB3EE8F)
                }
                r(x-3,b-30,8,15,0x408868); r(x-2,b-43,4,4,0xED6386); r(x-3,b-42,6,2,0xFFB093)
            } else {
                for (a in -8..8 step 4) {
                    val y = b - 24 - random.nextInt(15)
                    r(x+a,y,2,b-y-9,0x245341); disk(x+a,y,3,0xED799E,1f); r(x+a-1,y-1,2,2,Gold)
                }
                leaf(x-13,b-23,1,true); leaf(x+1,b-22,1,false)
            }
            r(x-8,b-13,16,13,Ink); r(x-7,b-12,14,11,0x604075); r(x-7,b-11,11,9,0x9673A3)
            r(x-10,b-16,20,5,Ink); r(x-9,b-15,18,3,0xCC96B3); r(x-7,b-15,6,1,Paper)
        }
    }
    private fun lamp(active: Boolean) {
        r(3,110,27,4,Ink); r(6,108,21,4,0x904348)
        for (i in 0..18) {
            r(4+i/2,72+i*2,6,3,Ink); r(7+i/2,72+i*2,2,3,0xC9774D)
            r(4+i,71-i,5,5,Ink); r(6+i,72-i,3,2,0xD27B4C)
        }
        disk(6,73,5,Ink,1f); disk(6,73,2,Gold,1f)
        for (y in 0..68) r(20-y/4,74+y,25+y,1,0xFFBE5C,if (active) .26f else .17f)
        disk(32,74,18,Gold,.12f); disk(32,74,12,Gold,.21f); disk(32,73,6,0xFFEA91,1f)
        r(25,50,12,8,Ink); r(27,52,8,5,0xCF5D40); r(23,55,16,3,Ink)
        for (i in 0..7) {
            r(22-i,57+i*2,19+i*2,3,Ink); r(24-i,57+i*2,15+i*2,2,0xD45339)
            r(25-i,57+i*2,10+i*2,2,0xF6873F); r(27-i,57+i*2,3,2,0xFFC257)
        }
        r(14,71,35,5,Ink); r(16,72,31,3,0xFFB84D); r(17,73,29,2,0xFFFFAF)
    }
    private fun sketch() {
        r(51,119,66,24,0x673548)
        for (i in 0..6) {
            r(57-i,112+i*4,52+2*i,5,0x6A3544)
            r(58-i,110+i*4,50+2*i,5,0xE79154)
            r(59-i,110+i*4,48+2*i,4,0xFFDC97); r(82,110+i*4,2,4,0xE6AA6D)
        }
        r(84,110,20,28,0xF8CA86); r(86,136,2,8,0xE65542)
        r(64,114,14,19,0xDC9F69); r(65,115,12,17,0xFFECAD)
        leaf(65,117,1,false); r(66,128,9,1,0xB88059)
        repeat(4) { r(88,117+it*4,13-it,1,0xCC9161) }
        repeat(10) { r(91+it*2,138-it,4,4,0xB15647); r(91+it*2,137-it,4,2,Gold) }
        r(89,139,3,2,Ink); r(110,128,4,3,0xEF8573)
    }
    private fun tea() {
        r(118,136,36,3,0x60354A); r(123,134,24,4,0x392742)
        r(143,117,10,14,Ink); r(148,119,5,10,0xE88465); r(145,122,5,5,0x914D4D)
        r(122,112,24,22,Ink); r(123,113,22,20,0xDB7761); r(123,114,17,18,0xFFBA77)
        r(123,112,22,6,0xFFDC8F); r(125,113,18,3,0x763448); r(128,114,9,1,0xA4534F)
        r(128,121,4,4,0xC7434B); r(134,121,4,4,0xC7434B)
        repeat(4) { r(129+it,124+it,8-it*2,1,0xC7434B) }
        repeat(8) { r(129+it%4,94+it*2,2,3,Paper,.55f); r(137-it%4,90+it*2,2,3,Paper,.32f) }
    }
    fun room(detail: Boolean, active: Boolean) {
        skyline(detail); window(detail)
        val base = if (detail) 105 else 95
        sill(base); basil(if (detail) 2 else 1,base,active)
        if (detail) return
        r(0,105,160,45,0x994745)
        for (i in 0..3) {
            val y = 106+i*10
            r(0,y,160,1,0x733746); r(0,y+1,160,1,0xC76847)
            repeat(11) { r(random.nextInt(140),y+2+random.nextInt(7),random.nextInt(5,21),1,0xAE5446) }
        }
        lamp(active); sketch(); tea()
        r(2,139,54,5,0x5E3441); r(10,114,11,4,Ink); r(32,114,9,4,Ink)
        r(2,119,48,22,Ink); r(4,116,44,27,Ink); r(4,118,44,23,0x725067)
        r(5,118,42,2,0xBE7B70); r(6,120,40,19,Night); r(8,122,2,2,if (active) Gold else Mint)
        r(0,146,160,4,Ink); r(0,146,160,1,0xD6704D)
    }
}
