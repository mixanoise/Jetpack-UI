package lab.round.cruxa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Paper = Color(0xFFF8F7F1)
private val Ink = Color(0xFF191A18)
private val Fire = Color(0xFFFF571F)
private val Steel = Color(0xFF5C5D58)
private val Ash = Color(0xFFD6D6CE)

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var done by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    Column(modifier.fillMaxSize().background(Paper).padding(horizontal = 20.dp)) {
        if (detail) Route(done, { detail = false }, { done = !done })
        else Hall(done) { detail = true }
    }
}

@Composable
private fun Modifier.tap(label: String, run: () -> Unit) = clickable(
    interactionSource = remember { MutableInteractionSource() }, indication = null,
    role = Role.Button, onClickLabel = label, onClick = run
)

@Composable
private fun Type(value: String, size: Int, color: Color = Ink, bold: Int = 700,
                 fit: Float = 1f, slant: Float = 0f, mono: Boolean = false) {
    BasicText(value, maxLines = 1, softWrap = false, style = TextStyle(
        color = color, fontSize = size.sp, fontWeight = FontWeight(bold),
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
        letterSpacing = (if (mono) 0.55f else -size * (if (size >= 28) .037f else .012f)).sp,
        textGeometricTransform = TextGeometricTransform(fit, slant)
    ))
}

@Composable
private fun Small(value: String, color: Color = Ink) = Type(value, 15, color, mono = true)
@Composable
private fun Gap(n: Int) = Spacer(Modifier.size(n.dp))
@Composable
private fun Rule(thickness: Int = 1, color: Color = Ink) =
    Spacer(Modifier.fillMaxWidth().height(thickness.dp).background(color))

private fun path(data: String) = PathParser().parsePathString(data).toPath()
private fun DrawScope.paint(data: String, c: Color = Paper) = drawPath(path(data), c)
private fun DrawScope.line(data: String, c: Color, w: Float) =
    drawPath(path(data), c, style = Stroke(w, join = StrokeJoin.Round))

@Composable
private fun Print(m: Modifier, w: Float, h: Float, art: DrawScope.() -> Unit) {
    Canvas(m.clipToBounds()) { scale(size.width / w, size.height / h, Offset.Zero, art) }
}

@Composable
private fun Logo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Print(Modifier.size(38.dp, 31.dp), 38f, 31f) {
            paint("M0 11L8 0H38L29 13L14 20H31L23 31H0L8 18L24 11Z", Fire)
            paint("M26 31L34 20H38L30 31Z", Ink)
        }
        Gap(6)
        Type("ЗАЦЕП", 32, Ink, 900, .91f, -.13f)
    }
}

@Composable
private fun Mark(d: String, n: Int = 22, c: Color = Ink, width: Float = 2f) =
    Print(Modifier.size(n.dp), 24f, 24f) { line(d, c, width) }

private const val Stone = "M3 11L9 4L19 5L22 10L18 19L7 21L2 16ZM10 11L13 9L15 12L12 14Z"
private const val Height = "M5 2H19M5 22H19M12 5V19M8 9L12 5L16 9M8 15L12 19L16 15"
private const val Tick = "M3 12L9 18L21 5"

@Composable
private fun Grade() {
    Box(Modifier.size(77.dp, 52.dp), contentAlignment = Alignment.Center) {
        Print(Modifier.matchParentSize(), 77f, 52f) { paint("M7 0H77L70 52H0Z", Fire) }
        Type("6B", 40, Ink, 900, .94f, -.10f)
    }
}

@Composable
private fun Specs(wall: Boolean = false) {
    val c = if (wall) Ink else Paper
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mark(Stone, 21, c)
        Gap(7)
        Type("7 зацепов", 18, c)
        Gap(14)
        Spacer(Modifier.size(1.dp, 16.dp).background(c.copy(alpha = .5f)))
        Gap(12)
        Mark(Height, 21, c)
        Gap(5)
        Type("4 м", 18, c)
        if (wall) {
            Gap(14)
            Spacer(Modifier.size(1.dp, 16.dp).background(Steel))
            Gap(14)
            Mark("M2 20H22M5 20L10 2H5M10 20Q12 13 8 11", 22)
            Gap(5)
            Type("Нависание 15°", 18)
        }
    }
}

@Composable
private fun ColumnScope.Hall(done: Boolean, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(74.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Logo()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Small("ТРЕНИРОВКА")
            Gap(12)
            Print(Modifier.size(49.dp, 22.dp), 49f, 22f) {
                var x = 0f
                for (w in listOf(3,1,4,2,1,5,1,3,2,1,4,2)) {
                    drawLine(Ink, Offset(x, 0f), Offset(x, 22f), w.toFloat())
                    x += w + 2
                }
            }
        }
    }
    Rule(2)
    Gap(20)
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Small("ЗАЛ «БЛОК»")
        Small("ПРОЙДЕНО")
    }
    Row(Modifier.fillMaxWidth().height(72.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("СЕКТОР C", 64, Ink, 900, .83f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Type(if (done) "4" else "3", 64, Ink, 900, .88f)
            Type("/", 48, Steel, 500)
            Type("6", 64, Ink, 900, .88f)
        }
    }
    Gap(8)
    Print(Modifier.fillMaxWidth().height(12.dp), 384f, 12f) {
        repeat(6) { i ->
            translate(i * 64f) { paint("M5 0H64L59 12H0Z", if (i < (if (done) 4 else 3)) Fire else Ash) }
        }
    }
    Gap(24)
    Box(Modifier.fillMaxWidth().weight(1f).background(Ink).testTag("open").tap("Открыть схему", open)) {
        Print(Modifier.matchParentSize(), 384f, 360f) { poster() }
        Column(Modifier.padding(20.dp)) {
            Small("ГЛАВНОЕ ИСПЫТАНИЕ", Paper)
            Gap(30)
            Grade()
            Gap(14)
            Type(if (done) "3 попытки" else "2 попытки", 18, Paper)
            if (done) {
                Gap(6)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mark(Tick, 20, Fire, 3.4f)
                    Gap(5)
                    Type("Пройдена", 18, Paper)
                }
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 19.dp, bottom = 23.dp)) {
            Type("РАЗЛОМ", 57, Paper, 900, .83f)
            Gap(9)
            Specs()
        }
        Box(Modifier.align(Alignment.BottomEnd).size(70.dp).background(Fire), Alignment.Center) {
            Mark("M4 20L20 4M4 4H20V20", 40, Ink, 2.5f)
        }
    }
    Gap(26)
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("ДРУГИЕ ТРАССЫ", 26, Ink, 900, .93f)
        Print(Modifier.size(55.dp, 16.dp), 55f, 16f) {
            repeat(6) { translate(it * 8f) { paint("M9 0H14L5 16H0Z", Fire) } }
        }
    }
    Gap(14)
    Rule(2)
    Summary("6A", "Дуга", true)
    Rule(1, Color(0xFFB1B1AA))
    Summary("6C", "Ветер", false)
    Rule()
    Gap(32)
}

@Composable
private fun Summary(grade: String, name: String, climbed: Boolean) {
    Row(Modifier.fillMaxWidth().height(81.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(55.dp, 42.dp).border(2.dp, Ink), Alignment.Center) {
            Type(grade, 26, Ink, 900, .94f, -.08f)
        }
        Gap(15)
        Type(name, 26, Ink, 800)
        Spacer(Modifier.weight(1f))
        if (climbed) {
            Box(Modifier.size(20.dp).background(Ink, CircleShape), Alignment.Center) {
                Mark(Tick, 14, Paper, 3.5f)
            }
        } else Spacer(Modifier.size(19.dp).border(2.dp, Steel, CircleShape))
        Gap(8)
        Type(if (climbed) "Пройдена" else "В планах", 18, if (climbed) Ink else Steel)
    }
}

@Composable
private fun ColumnScope.Route(done: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(74.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Row(Modifier.height(54.dp).testTag("back").tap("Вернуться в зал", back), verticalAlignment = Alignment.CenterVertically) {
            Mark("M22 12H2M11 3L2 12L11 21", 28, Ink, 2.4f)
            Gap(11)
            Small("СЕКТОР C")
        }
        Logo()
    }
    Rule(2)
    Gap(12)
    Row(Modifier.fillMaxWidth().height(75.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("РАЗЛОМ", 66, Ink, 900, .85f)
        Grade()
    }
    Gap(5)
    Specs(true)
    Gap(20)
    Diagram(Modifier.fillMaxWidth().weight(1f))
    Row(Modifier.fillMaxWidth().height(86.dp), verticalAlignment = Alignment.CenterVertically) {
        Print(Modifier.size(31.dp, 24.dp), 31f, 24f) {
            repeat(if (done) 3 else 2) { translate(it * 9f) { paint("M7 0H12L5 24H0Z", Ink) } }
        }
        Gap(7)
        Type(if (done) "3 попытки" else "2 попытки", 23, Ink, 800)
        Spacer(Modifier.weight(1f))
        if (done) Mark(Tick, 22, Ink, 3f)
        else Spacer(Modifier.size(11.dp).background(Fire, CircleShape))
        Gap(8)
        Type(if (done) "Пройдена" else "В работе", 19)
    }
    Row(Modifier.fillMaxWidth().height(72.dp).background(if (done) Ink else Fire)
        .testTag("action").tap(if (done) "Отменить топ" else "Отметить топ", toggle)
        .padding(horizontal = 22.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type(if (done) "Трасса пройдена" else "Отметить топ", 26, if (done) Paper else Ink, 900)
        if (done) Mark(Tick, 33, Fire, 3f)
        else Mark("M4 22V3H13L14 6H21V16H12L11 13H4", 31, Ink, 2.3f)
    }
    Gap(26)
}

private data class Grip(val x: Int, val y: Int, val angle: Float, val shape: String, val dx: Int, val dy: Int)
private val grips = listOf(
    Grip(145, 406, -10f, "M-45 1Q-46 -18 -13 -20Q29 -23 42 -11Q52 3 33 14L-20 19Q-41 17 -45 1Z", -65, 6),
    Grip(262, 366, 19f, "M-32 -6Q-14 -14 5 -18Q23 -19 31 0Q33 14 15 14L-25 10Q-39 7 -32 -6Z", 52, 12),
    Grip(211, 295, -40f, "M-35 -10Q-26 -17 0 -14L35 -10Q43 -2 21 12Q8 21 -31 7Z", 44, -4),
    Grip(98, 242, 26f, "M-29 -16Q-15 -27 18 -23L29 -8L20 13Q6 25 -18 22L-27 8Z", -49, -14),
    Grip(160, 173, 6f, "M-40 -7Q-26 -21 2 -14Q20 -10 39 -13Q47 -4 23 11L-18 15Q-43 15 -40 -7Z", -59, -10),
    Grip(280, 114, -34f, "M-32 -11L12 -19Q35 -15 32 3L15 19Q9 25 -16 11L-34 3Z", 55, -13),
    Grip(211, 44, 4f, "M-46 -7Q-47 -22 -7 -21L39 -19Q57 -14 45 6Q19 25 0 18L-34 16Z", 67, 0)
)

private fun DrawScope.grip(g: Grip, x: Float = g.x.toFloat(), y: Float = g.y.toFloat(), k: Float = 1f) {
    val p = path(g.shape)
    translate(x, y) {
        scale(k, k, Offset.Zero) {
            translate(3f, 7f) { rotate(g.angle, Offset.Zero) { drawPath(p, Ink.copy(.32f)) } }
            rotate(g.angle, Offset.Zero) {
                translate(0f, 4f) { drawPath(p, Color(0xFF782710)) }
                drawPath(p, Fire)
                clipPath(p) {
                    paint("M-50 -5Q-10 -24 50 -10V-30H-50Z", Color(0xFFFF9860))
                    paint("M-50 -11Q-23 25 47 -6L50 25H-50Z", Color(0xFFC7370C))
                    line("M-35 -9Q-19 -15 0 -14", Paper.copy(.6f), 1.7f)
                    val r = Random(g.x)
                    repeat(240) { drawCircle(if (it % 3 == 0) Paper.copy(.48f) else Ink.copy(.2f),
                        r.nextFloat() * .9f, Offset(r.nextFloat() * 90 - 45, r.nextFloat() * 35 - 20)) }
                }
                drawCircle(Color(0xFFFF9262), 5f, Offset(0f, 1.2f))
                drawCircle(Ink, 4.5f, Offset.Zero)
                drawCircle(Color(0xFF96918A), 2.8f, Offset.Zero)
                drawCircle(Ink, 1.6f, Offset.Zero)
            }
        }
    }
}

@Composable
private fun Diagram(modifier: Modifier) {
    BoxWithConstraints(modifier.border(1.5.dp, Ink).clipToBounds()) {
        val w = maxWidth
        val h = maxHeight
        Print(Modifier.matchParentSize().background(Color(0xFFD3D2CB)), 384f, 450f) {
            paint("M0 0H293L112 291L0 248Z", Color(0xFFDFDED6))
            paint("M384 144L112 291L384 348Z", Color(0xFFC4C4BE))
            paint("M0 248L112 291L184 450H0Z", Color(0xFFCBCBC4))
            line("M293 0L112 291L184 450M0 248L112 291L384 144M112 291L384 348", Ink.copy(.4f), 1.25f)
            texture(false)
            for (i in 0..8) {
                val y = 44f + 45.25f * i
                drawLine(Ink, Offset(0f, y), Offset(if (i % 2 == 0) 19f else 10f, y), 2f)
            }
            val track = Path().apply { grips.forEachIndexed { i, g ->
                if (i == 0) moveTo(g.x.toFloat(), g.y.toFloat()) else lineTo(g.x.toFloat(), g.y.toFloat())
            } }
            drawPath(track, Ink, style = Stroke(2.3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))))
            grips.forEach { grip(it) }
        }
        grips.forEachIndexed { i, g ->
            Box(Modifier.offset(w * ((g.x + g.dx) / 384f) - 12.dp, h * ((g.y + g.dy) / 450f) - 12.dp)
                .size(24.dp).background(Ink, CircleShape), Alignment.Center) { Type("${i+1}", 17, Paper, 900) }
        }
        for (top in listOf(true, false)) {
            Box(Modifier.offset(w * (if (top) .157f else .565f), h * ((if (top) 44f else 406f) / 450f) - 13.dp)
                .background(Ink).padding(horizontal = 10.dp, vertical = 5.dp)) {
                Small(if (top) "ФИНИШ" else "СТАРТ", Paper)
            }
        }
    }
}

private fun DrawScope.texture(night: Boolean) {
    val r = Random(71)
    for (x in 38..380 step 44) for (y in 23..450 step 44) {
        drawCircle(Paper.copy(if (night) .1f else .6f), 2.5f, Offset(x.toFloat(), y + 1f))
        drawCircle(Ink.copy(if (night) 1f else .68f), 2.4f, Offset(x.toFloat(), y.toFloat()))
    }
    repeat(12500) {
        val c = if (it % 2 == 0) Ink else Paper
        drawCircle(c.copy(r.nextFloat() * .24f), r.nextFloat() * 1.05f, Offset(r.nextFloat()*384, r.nextFloat()*450))
    }
    if (!night) for (g in grips) repeat(490) {
        val x = r.nextFloat() - r.nextFloat()
        val y = r.nextFloat() - r.nextFloat()
        drawCircle(Paper.copy(r.nextFloat() * .54f), r.nextFloat() * 3f, Offset(g.x + x * 65, g.y + y * 48 - 9))
    }
}

private fun DrawScope.poster() {
    paint("M68 360L331 0H384V193L144 360Z", Color(0xFF2E302D))
    val r = Random(57)
    repeat(4500) {
        val x = r.nextFloat() * 310f + 99f
        val y = 345f - .78f*x + (r.nextFloat() - r.nextFloat()) * 154f
        val len = r.nextFloat() * 18f
        drawLine(Paper.copy(.04f + r.nextFloat() * .25f), Offset(x, y), Offset(x + len, y - len * .87f), r.nextFloat()*2)
    }
    texture(true)
    grip(grips[0], 323f, 36f, .58f)
    grip(grips[5], 162f, 75f, .61f)
    grip(grips[1], 341f, 231f, .61f)
    grip(grips[4], 265f, 316f, .55f)
    climber()
}

private fun DrawScope.climber() {
    // Cut paper limbs, dark keylines and screen-printed shadows.
    fun cut(d: String, fill: Color = Paper, edge: Color = Ink) {
        val p = path(d)
        drawPath(p, edge, style = Stroke(3.6f, join = StrokeJoin.Round))
        drawPath(p, fill)
    }
    cut("M247 181L289 155Q307 146 313 165L329 211L319 217Q305 201 298 179L269 208Z")
    paint("M283 168L301 161L301 175L310 179L304 181L318 210L296 179L270 205Z", Ink)
    cut("M208 208L242 216L231 250Q248 268 250 296L240 303L215 265Q207 255 210 241Z")
    paint("M213 219L233 226L216 249L226 252L220 255L241 299L210 257Z", Ink)
    cut("M234 110Q209 108 195 111L174 83L171 68L166 65L156 68L151 75L160 73L162 86Q175 116 191 127L231 131Z")
    paint("M163 85L176 103L193 119L214 119L195 123L219 131L190 127Z", Ink)
    cut("M264 110Q280 95 292 81L310 48L313 33L322 27L332 32L333 39L327 36L322 50Q317 77 304 93L280 129Z")
    paint("M282 120L302 85L314 68L307 84L319 64L303 95Z", Ink)
    cut("M237 91Q242 74 264 77L273 86L272 94L276 100L271 101L267 110L258 110L254 122L235 115L242 105Z")
    cut("M241 105L233 99L231 88L227 89L234 82L230 80L240 79L238 74L248 76Q265 68 273 82L270 90L263 85L261 99L256 94L252 100L257 105L249 110Z", Ink, Paper)
    cut("M240 106L260 112L273 99L293 120L273 142L263 137L248 170L259 183L211 193L205 180L218 172L214 169L222 134L211 137L216 105Z")
    paint("M216 131L237 124L226 136L243 134L226 148L235 146L217 168L223 134ZM273 111L288 122L275 122L276 128L264 128L260 133ZM251 153L222 177L247 167L230 179L251 173L245 164Z", Ink)
    cut("M211 178L239 181L255 174L274 169L286 195L257 213L242 212L240 234L204 228L207 195Z", Ink, Paper)
    paint("M209 187L244 190L251 184L243 201L245 192L225 193ZM214 201L211 224L209 206ZM252 207L273 188L266 199Z")
    cut("M208 182L225 188L218 209L201 207L198 201Z", Steel, Paper)
    line("M205 190L223 196M235 297L250 292L258 300L269 303M317 213L330 209L338 217L349 220", Ink, 4f)
    cut("M235 295L250 292Q255 301 270 303Q277 310 267 310L241 310L235 306ZM316 213L329 207Q332 216 347 219Q356 226 348 227L323 225Z", Ink, Paper)
    line("M239 299L250 302L246 305M322 215L331 218L327 221", Paper, 2f)
    paint("M264 93L272 91L268 95ZM259 104L268 109L260 109ZM163 86L174 80L177 84L165 90ZM308 48L322 53L320 57L306 52Z", Ink)
    line("M236 86L249 80M241 87L261 78M242 92L252 86M217 216L230 207M221 218L233 210", Paper, 1f)
    line("M255 153L239 162M255 149L243 154M258 142L249 146M269 113L276 121M216 123L221 108M240 110Q252 121 261 114M310 169L306 165", Ink, 1.3f)
}
