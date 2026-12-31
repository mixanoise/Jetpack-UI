package lab.round.railb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.*
import kotlin.random.Random

private val Paper = Color(0xFFFFF0CE)
private val Ink = Color(0xFF102F39)
private val Deep = Color(0xFF081E28)
private val Teal = Color(0xFF006354)
private val Red = Color(0xFFB9351D)
private val Flame = Color(0xFFEF532B)
private val Gold = Color(0xFFFFBD55)
private val Mist = Color(0xFF9DC8BA)
private val Ridge = Color(0xFF468788)
private val Steel = Color(0xFF245865)
private val Taken = Color(0xFFCBD1BC)
private val Edge = Color(0xFF708681)
private val Black = FontWeight.Black
private val Bold = FontWeight.Bold
private val Gutter = 24.dp

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(detail) { detail = false }
    Column(modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).drawWithCache {
        val random = Random(70)
        fun grain() = List(4200) { Offset(random.nextFloat() * size.width, random.nextFloat() * size.height) }
        val light = grain()
        val darkInk = grain()
        onDrawWithContent {
            drawContent()
            drawPoints(light, PointMode.Points, Paper.copy(alpha = .12f), .75.dp.toPx())
            drawPoints(darkInk, PointMode.Points, Deep.copy(alpha = .085f), .65.dp.toPx())
        }
    }) {
        Masthead(detail) { detail = false }
        if (detail) Coach(active) else Ticket(active)
        val chosen = detail && active
        val label = when {
            chosen -> "Место 12 выбрано"
            detail -> "Выбрать место 12"
            active -> "Посмотреть место"
            else -> "Выбрать место"
        }
        val tag = if (detail) Modifier.testTag("action").semantics { selected = active }
            else Modifier.testTag("open")
        val action = if (chosen) "Отменить выбор места 12" else label
        Control(action, Modifier.padding(horizontal = Gutter).fillMaxWidth().height(72.dp).then(tag),
            if (chosen) Teal else Red, { if (detail) active = !active else detail = true }) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 23.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Print(label, 25, Paper, Bold, -.45f)
                if (chosen) Tick(31, Paper) else SpeedArrow(64, Paper)
            }
        }
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun Print(value: String, sp: Int, ink: Color = Ink, weight: FontWeight = Bold,
                  tracking: Float = 0f, width: Float = 1f, slant: Float = 0f) {
    BasicText(value, modifier = Modifier.wrapContentHeight(unbounded = true),
        style = TextStyle(color = ink, fontSize = sp.sp, fontWeight = weight,
        letterSpacing = tracking.sp, textGeometricTransform = TextGeometricTransform(width, slant),
        fontFeatureSettings = "tnum"))
}

@Composable
private fun Control(action: String, modifier: Modifier, fill: Color,
                    click: () -> Unit, content: @Composable () -> Unit) {
    val input = remember { MutableInteractionSource() }
    val down by input.collectIsPressedAsState()
    val focus by input.collectIsFocusedAsState()
    val shape = RoundedCornerShape(7.dp)
    val color = if (!down) fill else if (fill == Paper) Gold else Ink
    Box(modifier.background(color, shape)
        .then(if (focus) Modifier.border(3.dp, Gold, shape) else Modifier)
        .clickable(input, null, role = Role.Button, onClickLabel = action, onClick = click),
        contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun Masthead(detail: Boolean, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(70.dp).padding(horizontal = Gutter),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        if (detail) Control("Вернуться к билету", Modifier.testTag("back").height(50.dp), Paper, back) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Art(27, 24, Modifier.width(27.dp)) { paint(Ink, "M0 12L11 2H16L7 10H27V14H7L16 22H11Z") }
                Spacer(Modifier.width(10.dp))
                Print("К билету", 20)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Art(50, 30, Modifier.width(50.dp)) {
                paint(Red, "M0 4H34V9H5ZM7 12H34V16H11ZM14 19H34V22H17Z")
                drawCircle(Red, 14f, Offset(34f, 15f))
                drawCircle(Paper, 9f, Offset(34f, 15f))
                paint(Ink, "M25 19L32 10L36 15L39 12L43 19Z")
            }
            Spacer(Modifier.width(6.dp))
            Print("ВОЯЖ", 28, Ink, Black, .7f, 1f, -.19f)
        }
        if (!detail) Print("БЛИЖАЙШАЯ ПОЕЗДКА", 14, Ink, Bold, 1.1f, .96f)
    }
    Spacer(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(2.dp).background(Ink))
}

@Composable
private fun Ticket(active: Boolean) {
    Column(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(117.dp), Arrangement.Center) {
        Row(Modifier.fillMaxWidth().height(51.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Print("КАЗАНЬ", 62, Ink, Black, -1.8f, .85f)
            SpeedArrow(138, Red)
        }
        Box(Modifier.height(51.dp), contentAlignment = Alignment.CenterStart) {
            Print("ЕКАТЕРИНБУРГ", 62, Ink, Black, -1.8f, .85f)
        }
    }
    Art(424, 263, Modifier.fillMaxWidth()) { express() }
    Row(Modifier.fillMaxWidth().background(Deep).height(51.dp).padding(horizontal = Gutter),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Print("ПОЕЗД  № 070", 17, Paper, Bold, 1.4f)
        Art(84, 12, Modifier.width(84.dp)) { paint(Gold, "M0 6L32 4V8ZM84 6L52 4V8ZM35 6L42 0L49 6L42 12Z") }
        Print("«УРАЛ»", 22, Paper, Black, 2f, 1f, -.15f)
    }
    Row(Modifier.fillMaxWidth().height(149.dp).padding(horizontal = Gutter),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Stop("ОТПРАВЛЕНИЕ", "18:15", "18 мая", Alignment.Start)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SpeedArrow(63, Red)
            Spacer(Modifier.height(6.dp))
            Print("Местное", 15, Steel, FontWeight.Medium)
            Print("время", 15, Steel, FontWeight.Medium)
        }
        Stop("ПРИБЫТИЕ", "06:40", "19 мая", Alignment.End)
    }
    Perforation()
    Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).height(116.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Print("ВАГОН", 15, Steel, Bold, 1.5f)
            Spacer(Modifier.height(4.dp))
            Print("04 · Сидячий", 24, Ink, Bold, -.3f)
        }
        Spacer(Modifier.width(1.dp).height(49.dp).background(Edge))
        Column(Modifier.weight(1f).padding(start = 23.dp)) {
            Print("МЕСТО", 15, Steel, Bold, 1.5f)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Print(if (active) "12 · У окна" else "Не выбрано", 24, if (active) Teal else Ink)
                if (active) Tick(24, Teal)
            }
        }
    }
}

@Composable
private fun Stop(label: String, time: String, date: String, edge: Alignment.Horizontal) {
    Column(horizontalAlignment = edge) {
        Print(label, 15, Steel, Bold, 1.1f)
        Print(time, 58, Ink, Black, -1.9f, .93f)
        Print(date, 23, Red)
    }
}

@Composable
private fun Coach(active: Boolean) {
    Column(Modifier.fillMaxWidth().height(116.dp).padding(horizontal = Gutter), Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Print("ВАГОН 04", 53, Ink, Black, -1.4f, .87f)
            Print("№ 070 «УРАЛ»", 18, Red, Black, .3f, .95f, -.1f)
        }
        Print("Казань — Екатеринбург  ·  Сидячий", 20, Steel, FontWeight.Medium)
    }
    Box(Modifier.fillMaxWidth().aspectRatio(424f / 406f)) {
        Art(424, 406, Modifier.fillMaxWidth()) { cabin() }
        Column(Modifier.fillMaxSize().padding(horizontal = 59.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 61.dp).height(48.dp),
                Arrangement.Center, Alignment.CenterVertically) {
                Art(23, 35, Modifier.width(23.dp)) { paint(Red, "M11 0L22 15H15V28H8V15H0ZM8 31H15V35H8Z") }
                Spacer(Modifier.width(9.dp))
                Print("ХОД ПОЕЗДА", 16, Ink, Black, 1.4f)
            }
            repeat(3) { row ->
                Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    repeat(4) { col ->
                        if (col == 2) Spacer(Modifier.weight(1f))
                        if (col % 2 == 1) Spacer(Modifier.width(7.dp))
                        val n = row * 4 + col + 9
                        Seat(if (n != 12) 0 else if (active) 2 else 1, n)
                    }
                }
            }
            Spacer(Modifier.height(17.dp))
        }
    }
    Row(Modifier.fillMaxWidth().height(67.dp).padding(horizontal = Gutter),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        listOf("Занято", "Свободно", "Выбрано").forEachIndexed { index, name ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Seat(index)
                Spacer(Modifier.width(6.dp))
                Print(name, 17, Ink, FontWeight.Medium)
            }
        }
    }
    Perforation()
    Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).height(107.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Art(52, 58, Modifier.width(52.dp)) {
            drawRoundRect(Ink, size = Size(52f, 58f), cornerRadius = CornerRadius(12f))
            clipRect(5f, 7f, 47f, 47f) {
                drawRect(Paper, size = Size(52f, 58f))
                drawCircle(Flame, 10f, Offset(32f, 22f))
                paint(Ridge, "M4 35L20 18L38 39H48V49H4Z")
                paint(Steel, "M4 45L19 35L28 38L49 24V49H4Z")
            }
        }
        Column(Modifier.padding(start = 16.dp)) {
            Print("Место 12 у окна", 26, if (active) Teal else Ink, Black, -.45f)
            Spacer(Modifier.height(3.dp))
            Print(if (active) "Нажмите ещё раз, чтобы снять выбор" else "Единственное свободное место",
                17, Steel, FontWeight.Medium, -.15f)
        }
    }
}

@Composable
private fun Seat(status: Int, number: Int? = null) {
    val small = number == null
    val line = when (status) { 1 -> Red; 2 -> Teal; else -> Edge }
    val base = when (status) { 1 -> Color(0xFFFFE1AC); 2 -> Teal; else -> Taken }
    val desc = when (status) { 1 -> "у окна, свободно"; 2 -> "у окна, выбрано"; else -> "занято" }
    val m = if (small) Modifier else Modifier.clearAndSetSemantics { contentDescription = "Место $number, $desc" }
    Box(m.width(if (small) 23.dp else 62.dp).aspectRatio(62f / 70f), contentAlignment = Alignment.Center) {
        Art(62, 70, Modifier.fillMaxWidth()) {
            paint(line, "M6 30V14Q6 4 16 4H46Q56 4 56 14V30Q61 30 61 36V52Q61 57 56 57V58Q56 68 45 68H17Q6 68 6 58V57Q1 57 1 52V36Q1 30 6 30Z")
            paint(base, "M9 29V15Q9 7 17 7H45Q53 7 53 15V29Q50 30 50 35V49H12V35Q12 30 9 29ZM10 56Q10 52 16 52H46Q52 52 52 56V58Q52 65 44 65H18Q10 65 10 58Z")
            if (status == 0) {
                for (x in 14..44 step 6) drawLine(Edge, Offset(x.toFloat(), 63f), Offset(x + 5f, 54f), 1.6f)
            }
            if (status == 2) {
                if (!small) drawCircle(Gold, 11f, Offset(51f, 11f))
                paint(if (small) Paper else Ink, if (small) "M11 30L18 24L27 33L44 15L51 22L27 47Z"
                    else "M44 11L46 9L50 13L56 6L58 8L50 17Z")
            }
        }
        if (number != null) Box(Modifier.padding(bottom = 11.dp)) {
            Print(number.toString().padStart(2, '0'), if (status == 0) 23 else 26,
                when (status) { 1 -> Red; 2 -> Paper; else -> Ink }, Black)
        }
    }
}

@Composable
private fun Art(w: Int, h: Int, modifier: Modifier, draw: DrawScope.() -> Unit) {
    Canvas(modifier.aspectRatio(w.toFloat() / h).clipToBounds()) {
        scale(size.width / w, pivot = Offset.Zero, block = draw)
    }
}

private fun DrawScope.paint(c: Color, d: String) = drawPath(PathParser().parsePathString(d).toPath(), c)

@Composable
private fun SpeedArrow(w: Int, color: Color) {
    Art(w, 32, Modifier.width(w.dp)) {
        val x = w - 24
        paint(color, "M0 13H$x L${x-9} 1H$x L$w 16L$x 31H${x-9}L$x 19H0Z M9 6H${x-9}V9H9ZM9 23H${x-9}V26H9Z")
    }
}

@Composable
private fun Tick(w: Int, color: Color) = Art(28, 28, Modifier.width(w.dp)) {
    paint(color, "M3 14L6 11L12 17L23 5L26 8L12 23Z")
}

@Composable
private fun Perforation() = Art(424, 4, Modifier.fillMaxWidth()) {
    repeat(47) { drawRect(Edge, Offset(3f + it * 9, 1.25f), Size(5f, 1.5f)) }
}

private fun DrawScope.pine(x: Float, y: Float, s: Float, c: Color) {
    translate(x, y) { scale(s, pivot = Offset.Zero) {
        paint(c, "M0 0L-8 27L-4 25L-13 44L-6 41L-18 62L-9 58L-23 81L-3 75V92H3V75L23 81L9 58L18 62L6 41L13 44L4 25L8 27Z")
    } }
}

private fun DrawScope.express() {
    // High Ural ridges, snow and bands of cloud across the evening sun.
    drawCircle(Flame, 68f, Offset(313f, 73f))
    paint(Paper, "M341 32L411 29V34H325ZM265 46H198V40H274ZM212 49L302 50L212 53Z")
    paint(Mist, "M0 46L31 29L60 50L132 9L174 46L193 33L237 57L257 49L323 92L395 36L424 50V169H0Z")
    paint(Ridge, "M0 64L51 39L72 45L132 9L174 46L193 33L217 64L256 89L424 38V169H0Z")
    paint(Paper, "M77 46L132 9L162 36L140 25L151 43L124 28L118 38L114 32L94 52L99 39ZM171 48L193 33L208 52L194 43L185 51L189 41Z")
    paint(Steel, "M0 38L32 60L56 51L108 85L149 62L190 75L204 69L257 97L424 57V175H0Z")
    paint(Mist, "M0 45L43 78L34 63L97 96L0 71ZM370 83L403 65L424 70V87Z")
    paint(Ink, "M0 94L62 105L175 96L341 123L424 87V232H0Z")
    for (i in 0..9) pine(i * 10f, 66f + i * 4, .55f, Ink)
    pine(404f, 28f, 1.32f, Ink)
    pine(381f, 67f, .93f, Ink)
    pine(424f, 59f, 1.45f, Deep)
    paint(Deep, "M0 162L424 166V264H0Z")
    paint(Steel, "M0 175L424 228V243ZM0 180L424 253V263H352ZM0 188L294 263H0Z")
    paint(Gold, "M0 174L424 226V230ZM0 180L424 249V256Z")
    paint(Paper, "M0 181L391 252L0 185Z")
    paint(Deep, "M0 211L223 263H155L0 221ZM0 231L95 263H0Z")
    paint(Ridge, "M0 195L192 249L0 202Z")

    // Coaches in perspective.
    paint(Deep, "M0 116L175 89V204L0 172Z")
    paint(Paper, "M0 119L162 95V147L0 142Z")
    paint(Flame, "M0 125L163 106V158L0 153Z")
    paint(Ink, "M0 128L160 111V149L0 149Z")
    var start = -3f
    for (i in 0..9) {
        val x = start
        start += 10 + i * 1.1f
        val y = 131 - x * .091f
        drawRoundRect(if (i % 3 == 1) Gold else Paper, Offset(x,y), Size(start - x - 4, 14 + x * .086f), CornerRadius(1.5f))
    }
    paint(Paper, "M0 153L167 160V168L0 156ZM0 161L152 172V174Z")
    paint(Deep, "M63 107L70 106V184L63 182Z")

    // Streamlined diesel. The long belt line turns down around the lamp.
    paint(Deep, "M123 193V108Q123 98 137 94L200 83L210 73L263 63Q291 57 307 70L338 100Q374 109 380 151L378 197L363 216L298 229Z")
    paint(Steel, "M129 169V109Q130 101 142 99L210 87L219 76L272 67Q291 65 303 76L335 104Q375 113 375 158L335 199L277 200Z")
    paint(Paper, "M131 105L213 88L218 79L264 70L223 82L219 93ZM243 81Q279 69 305 79Q286 72 249 88Z")
    paint(Ink, "M129 115L209 103L214 96L236 88Q272 70 307 80L337 103Q383 115 373 180L366 200L304 211L129 184Z")
    paint(Deep, "M243 91Q274 73 309 81L337 105Q380 121 373 173L358 193L321 199L266 157Z")
    paint(Gold, "M222 99L237 92L248 111L222 115ZM249 89Q259 84 279 83L298 106Q281 107 265 113ZM286 83L305 85L325 104L304 105Z")
    paint(Paper, "M249 89L267 84L266 112ZM286 83L305 85L303 103ZM222 99L237 92L222 115Z")
    paint(Steel, "M201 80L211 71Q214 67 231 66L235 69ZM152 91V85L181 80V86Z")
    for (i in 0..4) {
        val y = 118f + i * 4
        drawLine(Ridge, Offset(143f, y), Offset(196f, y - 8), 1.8f)
    }
    paint(Red, "M129 143L259 129Q298 124 340 159Q361 131 373 140L375 172L343 196L129 161Z")
    paint(Flame, "M129 142L262 129Q292 127 339 160Q367 132 374 141L374 153L342 184Q287 153 256 151L129 153Z")
    paint(Paper, "M129 141L247 125Q289 117 338 154Q364 124 373 134L375 143Q363 137 340 166Q284 130 251 133L129 146Z")
    paint(Gold, "M129 158L259 159Q288 160 341 186L375 159V166L342 195Q291 170 255 167L129 161Z")
    paint(Steel, "M129 165L245 174L298 182L258 174L129 165ZM129 171L272 188L129 176Z")
    drawCircle(Deep, 22f, Offset(338f, 136f))
    drawCircle(Ridge, 18f, Offset(338f, 136f))
    drawCircle(Deep, 15f, Offset(338f, 136f))
    drawCircle(Gold, 11f, Offset(338f, 136f))
    drawCircle(Paper, 8f, Offset(337f, 134f))
    paint(Ink, "M196 197L315 210L359 202L364 211L316 223Z")
    paint(Ridge, "M187 193L314 207L369 195L366 202L314 213Z")
    paint(Flame, "M0 174L126 181L180 191ZM0 210L168 241L0 216Z")
}

private fun DrawScope.cabin() {
    drawCircle(Flame, 58f, Offset(68f, 63f))
    paint(Paper, "M0 36L86 39L0 40Z")
    paint(Mist, "M0 95L68 45L300 96L391 26L424 52V330H0Z")
    paint(Ridge, "M0 75L38 102L309 112L390 26L424 77V330H0Z")
    paint(Paper, "M351 68L390 26L413 60L392 44L392 54L381 49Z")
    paint(Steel, "M0 112L310 137L424 77V406H0Z")
    pine(4f, 80f, 1.17f, Ink)
    pine(410f, 112f, 1.3f, Ink)
    paint(Ink, "M0 161L424 192V406H0Z")
    paint(Deep, "M0 227L424 197V406H0Z")
    paint(Gold, "M13 212L17 407H10ZM411 245L415 407H408Z")
    paint(Ink, "M26 407V108Q26 7 212 7Q398 7 398 108V407Z")
    paint(Flame, "M32 108Q32 13 212 13Q392 13 392 108Q381 40 212 40Q43 40 32 108Z")
    paint(Gold, "M40 73Q68 21 212 21Q356 21 384 73Q355 25 212 25Q69 25 40 73Z")
    paint(Steel, "M32 407V111Q32 44 212 44Q392 44 392 111V407Z")
    paint(Paper, "M47 407V113Q47 51 212 51Q377 51 377 113V407Z")
    paint(Red, "M63 94L124 80V85ZM361 94L300 80V85Z")
    for (i in 0..2) {
        val y = 156f + i * 93
        for (x in listOf(34f, 379f)) {
            drawRoundRect(Deep, Offset(x - 2, y - 36), Size(15f, 72f), CornerRadius(6f))
            drawRoundRect(if (x > 360 && i == 0) Gold else Mist,
                Offset(x + 1, y - 33), Size(9f, 66f), CornerRadius(4f))
            drawLine(Paper, Offset(x + 4, y - 27), Offset(x + 4, y + 9), 2f)
        }
        translate(212f, y) {
            paint(Edge, "M-8 3L0 -5L8 3V7L0 -1L-8 7Z")
            if (i != 2) drawLine(Edge, Offset(0f, 20f), Offset(0f, 73f), 1.4f)
        }
    }
    paint(Ink, "M26 393H398V407H26Z")
    paint(Gold, "M43 398H381V400H43Z")
}
