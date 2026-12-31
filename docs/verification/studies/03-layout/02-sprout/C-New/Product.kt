package lab.round.sproutb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.round
import kotlin.math.sqrt
import kotlin.random.Random

private const val Ink = 0x211931
private const val Paper = 0xffedc5
private const val Cream = 0xfff3d7
private const val Lime = 0xc4ef86
private const val Amber = 0xffbc7a
private const val Task = "Эскиз обложки"
private fun tone(rgb: Int) = Color(rgb or 0xff000000.toInt())

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var active by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail) { detail = false }
    }
    BoxWithConstraints(modifier.fillMaxSize().background(tone(Ink)), contentAlignment = Alignment.TopCenter) {
        val unit = minOf(maxWidth / 106, 5.dp)
        val room = Room(unit, active)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Box(Modifier.size(unit * 106, unit * 217.5f)) {
                Canvas(Modifier.matchParentSize()) {
                    val art = Tiles(this, size.width / 106f)
                    art.evening(detail)
                    if (detail) art.at(66, 177, 1.85f).basil(active)
                    else {
                        art.sill()
                        art.at(77, 135).basil(active)
                    }
                }
                with(room) {
                    if (detail) Timer({ detail = false }, { active = !active })
                    else Desk { detail = true }
                }
            }
        }
    }
}

private class Room(val u: Dp, val active: Boolean) {
    private val time = if (active) "18:42" else "25:00"
    private fun region(x: Int, y: Int, w: Int, h: Int) =
        Modifier.offset(u * x, u * y).size(u * w, u * h)

    @Composable private fun Label(value: String, s: Int, color: Int = Cream, mono: Boolean = false,
                                  spacing: Float = 0f, left: Boolean = false) {
        val scale = u.value / 4f
        BasicText(value, style = TextStyle(color = tone(color), fontSize = (s * scale).sp,
            fontWeight = FontWeight.Bold, fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            textAlign = if (left) TextAlign.Start else TextAlign.Center,
            lineHeight = (s * 1.07f * scale).sp, letterSpacing = (spacing * scale).sp))
    }

    @Composable private fun Sprite(modifier: Modifier, paint: Tiles.() -> Unit) {
        Canvas(modifier) { Tiles(this, u.toPx()).paint() }
    }

    @Composable private fun PotName(center: Int, y: Int, large: Boolean) {
        val width = if (large) 38 else 21
        Box(region(center - width / 2, y, width, if (large) 11 else 6), contentAlignment = Alignment.Center) {
            Label("Базилик", if (large) 23 else 16, Ink, true)
        }
    }

    @Composable fun Desk(open: () -> Unit) {
        Row(region(7, 6, 49, 11), verticalAlignment = Alignment.CenterVertically) {
            Sprite(Modifier.size(u * 11)) { sprout(0, 1, Lime, 0x60ba7d) }
            Label("Росток", 30, Cream, true)
        }
        Column(region(7, 28, 54, 37), verticalArrangement = Arrangement.spacedBy(u * 2)) {
            Label("ЗАДАЧА НА СЕГОДНЯ", 16, Amber, true, 1.4f)
            Box(Modifier.semantics { heading() }) {
                Label(Task, 54, Cream, spacing = -1f, left = true)
            }
        }
        PotName(77, 124, false)
        Journal()
        Box(region(49, 150, 52, 52).testTag("open").clickable(role = Role.Button, onClick = open)) {
            Sprite(Modifier.matchParentSize()) {
                block(0, 0, 52, 52, Ink, 3)
                block(1, 1, 50, 48, 0x93667a, 2)
                block(1, 2, 50, 46, 0x67435e, 2)
                block(3, 4, 46, 28, Ink, 1)
                block(4, 5, 44, 26, 0x29233d, 1)
                key(2, 34, 48, 16, false)
                arrow(40, 41, Ink)
            }
            Row(region(3, 7, 46, 7), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                val status = if (active) Amber else Lime
                Sprite(Modifier.size(u * 6)) { block(0, 1, 4, 4, status, 1) }
                Label(if (active) "Занято" else "Свободно", 18, status, true)
            }
            Box(region(3, 13, 46, 17), contentAlignment = Alignment.Center) {
                Label(time, 53, Cream, true)
            }
            Box(region(3, 34, 37, 14), contentAlignment = Alignment.Center) { Label("К таймеру", 21, Ink) }
        }
    }

    @Composable private fun Journal() {
        Box(region(5, 147, 41, 55).semantics(mergeDescendants = true) {}) {
            Sprite(Modifier.matchParentSize()) {
                block(0, 3, 41, 52, Ink, 2)
                block(1, 4, 39, 49, 0xb87460, 1)
                block(1, 4, 39, 47, Paper, 1)
                repeat(6) { i ->
                    val x = 5 + i * 6
                    r(x, 6, 3, 3, 0xb87c69)
                    r(x, 0, 2, 8, Ink)
                    r(x, 1, 1, 5, 0xf8b870)
                }
                r(5, 20, 31, 1, 0xe8bf93)
                repeat(4) { i ->
                    val x = 5 + 8 * i
                    block(x, 34, 7, 5, if (i < 2) 0x256753 else 0xb89682, 1)
                    if (i < 2) r(x + 1, 35, 5, 1, 0x63b86e)
                    else r(x + 1, 35, 5, 3, Paper)
                }
            }
            Box(region(0, 10, 41, 9), contentAlignment = Alignment.Center) { Label("Сеансы", 21, Ink, true) }
            Box(region(0, 21, 41, 12), contentAlignment = Alignment.Center) { Label("2 из 4", 33, Ink) }
            Box(region(0, 40, 41, 9), contentAlignment = Alignment.Center) { Label("по 25 мин", 18, 0x704552, true) }
        }
    }

    @Composable fun Timer(back: () -> Unit, toggle: () -> Unit) {
        Row(region(4, 5, 35, 13).testTag("back").clickable(role = Role.Button, onClick = back),
            verticalAlignment = Alignment.CenterVertically) {
            Sprite(Modifier.size(u * 11)) { arrow(2, 5, Cream, -1) }
            Label("На стол", 19)
        }
        Row(region(49, 5, 50, 13), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End) {
            Sprite(Modifier.size(u * 10)) { sprout(0, 1, Lime, 0x60ba7d) }
            Label("2 из 4 сеансов", 16, Cream, true)
        }
        Box(region(3, 23, 100, 11).semantics { heading() }, contentAlignment = Alignment.Center) {
            Label(Task, 32)
        }
        Box(region(2, 32, 102, 31), contentAlignment = Alignment.Center) { Label(time, 114, Cream, true, -3f) }
        Row(region(4, 64, 98, 9), horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            Label("Сеанс 25 мин", 18, Amber, true)
            Sprite(Modifier.size(u * 12, u * 8)) { arrow(3, 4, Amber) }
            Label("Перерыв 5 мин", 18, Amber, true)
        }
        GrowthScale()
        PotName(66, 157, true)
        val verb = if (active) "Остановить сеанс" else "Начать сеанс"
        Box(region(7, 184, 92, 22).testTag("action")
            .clickable(role = Role.Button, onClickLabel = verb, onClick = toggle)) {
            Sprite(Modifier.matchParentSize()) { key(0, 0, 92, 22, active) }
            Row(region(0, 0, 92, 19), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Sprite(Modifier.size(u * 10, u * 7)) {
                    if (active) r(0, 1, 5, 5, Ink)
                    else repeat(5) { i -> r(i, i * 3 / 4, 1, 7 - 2 * (i * 3 / 4), Ink) }
                }
                Label(if (active) "Сеанс запущен" else "Начать сеанс", 25, Ink)
            }
        }
    }

    @Composable private fun GrowthScale() {
        val progress = if (active) (1500 - 1122) / 1500f else 0f
        Box(region(6, 83, 23, 94).progressSemantics(progress).semantics {
            contentDescription = if (active) "Прошло 6 минут 18 секунд" else "Прошло 0 минут"
        }) {
            Sprite(Modifier.matchParentSize()) {
                block(0, 0, 23, 94, Ink, 2)
                block(1, 1, 21, 92, 0x3d2a49, 1)
                r(4, 13, 4, 71, Ink)
                repeat(26) { i -> r(9, 83 - (i * 2.8f).toInt(), if (i % 5 == 0) 3 else 1, 1, 0xb58296) }
                val level = round(progress * 70f).toInt()
                r(4, 83 - level, 4, level + 1, 0x70c879)
                r(3, 82 - level, 6, 2, Lime)
            }
            Box(region(0, 2, 23, 8), contentAlignment = Alignment.Center) { Label("Прошло", 17, Lime) }
            repeat(6) { i ->
                Box(region(12, 9 + i * 14, 10, 9), contentAlignment = Alignment.Center) {
                    Label((25 - 5 * i).toString(), 17, Cream, true)
                }
            }
            Box(region(0, 85, 23, 8), contentAlignment = Alignment.Center) { Label("мин", 15, Amber, true) }
        }
    }
}

private class Tiles(val canvas: DrawScope, val step: Float, val ox: Float = 0f, val oy: Float = 0f) {
    fun at(x: Int, y: Int, scale: Float = 1f) = Tiles(canvas, step * scale, ox + x * step, oy + y * step)
    fun r(x: Int, y: Int, w: Int, h: Int, c: Int) {
        val a = round(ox + x * step)
        val b = round(oy + y * step)
        canvas.drawRect(tone(c), Offset(a, b), Size(round(ox + (x + w) * step) - a, round(oy + (y + h) * step) - b))
    }
    fun block(x: Int, y: Int, w: Int, h: Int, c: Int, cut: Int) {
        r(x + cut, y, w - 2 * cut, h, c)
        r(x, y + cut, w, h - 2 * cut, c)
        if (cut > 1) r(x + 1, y + 1, w - 2, h - 2, c)
    }
    fun key(x: Int, y: Int, w: Int, h: Int, on: Boolean) {
        block(x, y, w, h, Ink, 2)
        block(x + 1, y + 1, w - 2, h - 2, if (on) 0xc47155 else 0x517d4e, 1)
        block(x + 1, y + 1, w - 2, h - 5, if (on) Amber else Lime, 1)
        r(x + 3, y + 1, w - 6, 1, if (on) Paper else 0xecffb0)
    }
    fun arrow(x: Int, y: Int, c: Int, dir: Int = 1) {
        r(x, y, 6, 1, c)
        repeat(4) { i -> r(x + (if (dir == 1) 5 - i else i), y - i, 1, 1, c)
            r(x + (if (dir == 1) 5 - i else i), y + i, 1, 1, c) }
    }
    fun sprout(x: Int, y: Int, c: Int, shadow: Int) {
        r(x + 3, y + 4, 2, 4, shadow)
        r(x, y + 2, 3, 2, c); r(x + 1, y + 4, 3, 1, shadow)
        r(x + 5, y + 1, 3, 3, c); r(x + 6, y, 3, 2, c); r(x + 4, y + 3, 2, 2, shadow)
    }
    private fun star(x: Int, y: Int, c: Int) {
        r(x - 1, y, 3, 1, c); r(x, y - 2, 1, 5, c)
    }

    fun evening(detail: Boolean) {
        val base = if (detail) 169 else 126
        val sky = listOf(0 to 0x191833, base - 85 to 0x342952, base - 67 to 0x553568,
            base - 51 to 0xb05b89, base - 39 to 0xff947c, base - 25 to 0xffce8d, base to 0xe77a77)
        for ((top, bottom) in sky.zipWithNext()) for (y in top.first until bottom.first) {
            val c = lerp(tone(top.second), tone(bottom.second), (y - top.first).toFloat() / (bottom.first - top.first))
            canvas.drawRect(c, Offset(0f, round(y * step)), Size(canvas.size.width, round((y + 1) * step) - round(y * step)))
        }
        val rand = Random(406)
        repeat(75) {
            val x = rand.nextInt(106); val y = rand.nextInt(base - 61)
            if (y < 5 || y > (if (detail) 76 else 61) || x > (if (detail) 95 else 61) || x < 4 ||
                (!detail && x > 45 && y < 22) || (detail && y in 6..18 && x in 41..53))
                r(x, y, 1, 1, if (it % 3 == 0) Paper else 0x917298)
        }
        val mx = if (detail) 89 else 80
        val my = if (detail) 90 else 44
        for (d in -9..9) {
            val dx = sqrt(90f - d * d).toInt()
            r(mx - dx, my + d, dx * 2 + 1, 1, if (d > 6) Amber else Paper)
        }
        r(mx - 7, my + 2, 3, 2, 0xffcf91); r(mx - 4, my + 4, 2, 2, 0xffcf91)
        star(mx - 16, my - 9, Paper); star(mx + 12, my + 11, Amber)
        if (!detail) { star(50, 17, Paper); star(66, 57, Amber) }
        repeat(25) {
            val y = base - rand.nextInt(33, 60); val x = rand.nextInt(-15, 105)
            val width = rand.nextInt(8, 27)
            r(x, y, width, 1, 0xd97a92)
            r(x + 4, y - 2, width / 2, 2, 0xac5d8a)
            r(x + width / 3, y - 3, 4, 1, 0xac5d8a)
        }
        val walls = listOf(0xa35c83, 0x654271, 0x392e56)
        repeat(3) { layer ->
            var x = -2
            while (x < 106) {
                val w = rand.nextInt(5, 13)
                val y = base - rand.nextInt(25, 44) + 8 * layer
                val wall = walls[layer]
                r(x, y, w, base - y, wall); r(x + 1, y - 2, w / 2, 2, wall)
                if (rand.nextBoolean()) { r(x + 2, y - 7, 1, 6, wall); r(x + 2, y - 8, 1, 1, Amber) }
                for (a in x + 1 until x + w - 1 step 3) for (b in y + 2 until base step 4)
                    if (rand.nextInt(3) != 0) r(a, b, 1, 2, if (rand.nextBoolean()) Amber else 0xd47c8c)
                x += w + 1
            }
        }
        r(101, 0, 5, base, Ink); r(101, 0, 1, base, 0x77475f)
        r(0, base, 106, 218 - base, 0x49283f)
        r(0, base, 106, 4, 0xc46f63); r(0, base, 106, 1, 0xffae76)
        r(0, base + 4, 106, 5, 0x8b4850); r(0, base + 9, 106, 2, Ink)
        repeat(86) { r(rand.nextInt(106), rand.nextInt(base + 12, 218), rand.nextInt(2, 20), 1,
            if (it % 3 == 0) 0x663245 else 0x3a233a) }
        if (detail) block(7, 201, 93, 7, 0x321d33, 2)
        if (!detail) repeat(5) { i ->
            val x = 69 + i * 8
            val length = 5 + i * 4 + (i % 2) * 7
            r(x, 0, 1, length, 0x39625d)
            for (y in 0..length step 4) {
                val a = x - if (y % 8 == 0) 4 else 0
                block(a, y, 5, 4, 0x255053, 1); r(a + 1, y, 3, 1, 0x589471); r(a + 2, y + 4, 1, 1, 0x387163)
            }
        }
    }

    fun sill() {
        // Desk shadows and a drawing pencil under the session log.
        block(4, 198, 44, 6, 0x321d33, 2); block(48, 198, 55, 6, 0x321d33, 2)
        block(9, 207, 35, 6, Ink, 1)
        r(10, 208, 28, 3, 0xe99050); r(15, 208, 23, 1, 0xffcf76)
        r(10, 208, 3, 3, 0xdb6570); r(13, 208, 2, 3, 0xba99a3)
        r(38, 208, 2, 3, Paper); r(40, 209, 2, 1, Paper)
        block(-4, 123, 23, 10, Ink, 2); block(-3, 124, 21, 8, 0xae6780, 1)
        for (i in 0..3) {
            val x = i * 4; val y = 106 + (i * 7) % 12
            r(x, y, 2, 17 - (y - 106), 0x28525a)
            sprout(x - 3, y, 0x70b66d, 0x407864)
            block(x - 2, y - 3, 6, 5, 0xff8877, 1); r(x, y - 2, 2, 2, Paper)
        }
        // A tabby asleep on two sketchbooks.
        for (i in 0..1) {
            val x = 19 + i * 3; val y = 130 - i * 6
            block(x, y, 36, 7, Ink, 1); r(x + 1, y + 1, 34, 5, if (i == 0) 0x47717b else 0xbd5865)
            r(x + 6, y + 2, 27, 3, 0xf8c595); r(x + 8, y + 3, 24, 1, 0xcd876e)
        }
        block(30, 110, 25, 15, Ink, 3); block(31, 111, 23, 13, 0xe28755, 2)
        r(35, 111, 15, 2, 0xffb667); r(41, 111, 2, 5, 0xae5548); r(46, 111, 2, 4, 0xae5548)
        for (x in listOf(23, 34)) {
            r(x, 106, 5, 9, Ink); r(x + 1, 108, 3, 6, 0xff9473)
            r(x + (if (x == 23) 0 else 3), 105, 2, 1, Ink)
        }
        block(21, 110, 20, 15, Ink, 2); block(22, 111, 18, 13, 0xffad64, 2)
        r(29, 111, 3, 4, 0xc66248); block(26, 119, 10, 5, Paper, 1)
        r(24, 118, 4, 1, Ink); r(34, 118, 4, 1, Ink); r(30, 120, 2, 1, 0x88404a)
        r(23, 120, 2, 1, 0xe78564); r(37, 120, 2, 1, 0xe78564)
        block(41, 119, 13, 5, 0xffb670, 1); block(40, 120, 5, 4, Paper, 1)
    }

    fun basil(grown: Boolean) {
        val rows = listOf("....#######", "..##444443#", ".#34443332#", "#344333232#",
            "#343332322#", "#33322322#.", "#3322221#..", "#222111#...", ".######....")
        val sun = intArrayOf(Ink, 0x296458, 0x4d9e59, 0x92cf59, 0xd9f478)
        val shade = intArrayOf(Ink, 0x245358, 0x388060, 0x64ad58, 0x94d965)
        fun leaf(x: Int, y: Int, side: Int, light: Boolean) {
            val colors = if (light) sun else shade
            rows.forEachIndexed { j, row -> row.forEachIndexed { i, ch ->
                if (ch != '.') r(x + side * i, y + j, 1, 1, colors[if (ch == '#') 0 else ch - '0'])
            } }
        }
        block(-16, -2, 32, 4, Ink, 2)
        val top = if (grown) -48 else -39
        r(-2, top + 5, 4, -top - 20, Ink); r(-1, top + 5, 2, -top - 20, 0x73ab51)
        leaf(0, top, -1, true); leaf(0, top + 3, 1, true)
        if (grown) {
            star(-15, -44, Paper); star(16, -40, 0xffdf7b)
            r(-6, -34, 5, 3, 0x296458); r(1, -32, 7, 3, 0x296458)
            leaf(-6, -39, -1, false); leaf(7, -37, 1, false)
        }
        leaf(-8, -32, -1, false); leaf(8, -30, 1, false)
        leaf(-1, -32, -1, true); leaf(1, -29, 1, true)
        leaf(-3, -27, -1, false); leaf(1, -24, 1, false)
        block(-14, -19, 28, 19, Ink, 3); block(-13, -18, 26, 17, 0xa74c4c, 2)
        block(-12, -16, 23, 14, 0xe87a51, 2); r(-12, -14, 2, 10, 0xffae67)
        block(-16, -21, 32, 7, Ink, 1); r(-15, -20, 30, 5, 0xd7654e)
        r(-15, -20, 30, 2, 0xffb568); r(-13, -18, 3, 2, 0xf99052)
        block(-11, -12, 22, 8, Paper, 1)
    }
}
