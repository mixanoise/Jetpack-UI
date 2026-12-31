package lab.round.cruxb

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val paper = Color(0xFFF7F6EE)
private val ink = Color(0xFF121310)
private val muted = Color(0xFF53544F)
private val paint = Color(0xFFFF5926)
private val line = Color(0xFFCFD0C7)
private val chalk = Color(0xFFFFFDF3)

@Composable
@Suppress("UNUSED_PARAMETER")
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable(initialDetail) { mutableStateOf(initialDetail) }
    var done by rememberSaveable(initialActive) { mutableStateOf(initialActive) }
    val back = { detail = false }
    if (detail && LocalOnBackPressedDispatcherOwner.current != null) BackHandler(onBack = back)
    Box(modifier.fillMaxSize().background(paper), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            if (detail) Route(done, back) { done = !done } else Gym(done) { detail = true }
        }
    }
}

@Composable
private fun Type(value: String, size: Int, color: Color = ink, bold: Int = 900,
                 italic: Boolean = false, spacing: Float = 0f, modifier: Modifier = Modifier) {
    BasicText(value, modifier, style = TextStyle(color = color, fontSize = size.sp,
        fontWeight = FontWeight(bold), fontFamily = FontFamily.SansSerif,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        letterSpacing = spacing.sp), maxLines = 1, softWrap = false)
}

@Composable private fun Gap(n: Int) = Spacer(Modifier.height(n.dp))
@Composable private fun Rule(thin: Boolean = false) =
    Spacer(Modifier.fillMaxWidth().height(if (thin) 1.dp else 2.dp).background(if (thin) line else ink))

@Composable
private fun Modifier.hit(label: String, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return graphicsLayer { alpha = if (pressed) .7f else if (focused) .82f else 1f }
        .clickable(source, indication = null, role = Role.Button, onClickLabel = label, onClick = onClick)
}

private fun path(data: String) = PathParser().parsePathString(data).toPath()
private const val check = "M2 12 L9 19 L23 4"
private const val flag = "M4 24 V2 H14 L15 5 H23 L20 10 L23 15 H12 L11 12 H4"

@Composable
private fun Mark(data: String, color: Color = ink, width: Float = 3f, side: Int = 24) {
    val glyph = remember(data) { path(data) }
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 24f, Offset.Zero) {
            if (width == 0f) drawPath(glyph, color) else drawPath(glyph, color, style = Stroke(width))
        }
    }
}

@Composable
private fun Grade(value: String, bg: Color, fg: Color, big: Boolean = false) {
    Box(Modifier.size(if (big) 72.dp else 51.dp, if (big) 46.dp else 35.dp).background(bg),
        contentAlignment = Alignment.Center) { Type(value, if (big) 34 else 24, fg, italic = true) }
}

@Composable
private fun Gym(done: Boolean, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
        Mark("M0 8 L6 2 H25 L13 14 H5 L11 8 Z M23 10 L11 22 H-2 L4 16 H9 L15 10 Z", paint, 0f, 34)
        Spacer(Modifier.width(7.dp))
        Type("ЗАЦЕП", 32, italic = true, spacing = -1.4f)
        Spacer(Modifier.weight(1f))
        Type("ТРЕНИРОВКА", 15, spacing = 1.4f)
    }
    Rule()
    Gap(16)
    Row(Modifier.fillMaxWidth().height(60.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("ЗАЛ «БЛОК»", 45, spacing = -1.9f)
        Type("СЕКТОР C", 17, paper, spacing = .5f, modifier = Modifier.background(ink).padding(11.dp, 6.dp))
    }
    Gap(7)
    Row(Modifier.fillMaxWidth().height(32.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("Пройдено трасс", 20, bold = 600)
        Type(if (done) "4 из 6" else "3 из 6", 26, spacing = -.7f)
    }
    Gap(10)
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val slant = 6.dp.toPx()
        val gutter = 4.dp.toPx()
        val pitch = (size.width - slant + gutter) / 6
        val h = size.height
        val segment = Path().apply {
            moveTo(slant, 0f); lineTo(pitch - gutter + slant, 0f)
            lineTo(pitch - gutter, h); lineTo(0f, h); close()
        }
        val climbed = if (done) 4 else 3
        repeat(6) { i -> translate(i * pitch, 0f) { drawPath(segment, if (i < climbed) paint else line) } }
    }
    Gap(24)
    Box(Modifier.fillMaxWidth().aspectRatio(384f / 386).testTag("open").hit("Открыть схему трассы", open)
        .background(paint).clipToBounds()) {
        Canvas(Modifier.matchParentSize()) {
            scale(size.width / 384f, Offset.Zero) { poster() }
        }
        Column(Modifier.padding(19.dp)) {
            Row(Modifier.height(23.dp).background(if (done) ink else Color.Transparent)
                .padding(horizontal = if (done) 8.dp else 0.dp), verticalAlignment = Alignment.CenterVertically) {
                if (done) { Mark(check, paint, side = 16); Spacer(Modifier.width(6.dp)) }
                Type(if (done) "ТОП С 3-Й ПОПЫТКИ" else "ГЛАВНОЕ ИСПЫТАНИЕ", 15, if (done) paper else ink, spacing = .7f)
            }
            Type("РАЗЛОМ", 56, italic = true, spacing = -2.2f)
            Gap(2)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Grade("6B", ink, paper)
                Spacer(Modifier.width(12.dp))
                Type("7 зацепов   /   4 м", 18, bold = 700)
            }
        }
        Row(Modifier.align(Alignment.BottomStart).padding(19.dp).height(55.dp)
            .background(ink).padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Type("Схема трассы", 21, paper)
            Spacer(Modifier.width(17.dp))
            Mark("M3 21 L20 4 M4 4 H20 V20", paper, side = 21)
        }
    }
    Gap(26)
    Type("ДРУГИЕ ТРАССЫ", 23, spacing = -.4f)
    Gap(13)
    Rule()
    Other("6A", "Дуга", true)
    Other("6C", "Ветер", false)
    Gap(24)
}

@Composable
private fun Other(grade: String, name: String, passed: Boolean) {
    Row(Modifier.fillMaxWidth().height(74.dp), verticalAlignment = Alignment.CenterVertically) {
        Grade(grade, Color(0xFFE6E6DD), ink)
        Spacer(Modifier.width(16.dp))
        Type(name, 25, spacing = -.5f)
        Spacer(Modifier.weight(1f))
        Canvas(Modifier.size(18.dp)) {
            if (passed) drawCircle(ink)
            else drawCircle(muted, size.width * .44f, style = Stroke(1.8.dp.toPx()))
            if (passed) scale(size.width / 36f, center) {
                translate(center.x - 12, center.y - 12) { drawPath(path(check), chalk, style = Stroke(4f)) }
            }
        }
        Spacer(Modifier.width(8.dp))
        Type(if (passed) "Пройдена" else "В планах", 18, if (passed) ink else muted, 600)
    }
    Rule(true)
}

@Composable
private fun Route(done: Boolean, back: () -> Unit, toggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.height(52.dp).testTag("back").hit("К тренировке", back), verticalAlignment = Alignment.CenterVertically) {
            Mark("M23 12 H2 M12 2 L2 12 L12 22")
            Spacer(Modifier.width(10.dp))
            Type("Тренировка", 20)
        }
        Spacer(Modifier.weight(1f))
        Type("БЛОК   /   СЕКТОР C", 15, spacing = .6f)
    }
    Rule()
    Gap(11)
    Row(Modifier.fillMaxWidth().height(67.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("РАЗЛОМ", 61, italic = true, spacing = -2.4f)
        Grade("6B", paint, ink, true)
    }
    Row(Modifier.fillMaxWidth().height(36.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Type("7 зацепов", 19, bold = 700)
        Type("/", 19, muted)
        Type("4 м", 19, bold = 700)
        Type("/", 19, muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark("M2 21 H21 V2 L16 21", width = 2f, side = 21)
            Spacer(Modifier.width(5.dp))
            Type("Нависание 15°", 19, bold = 700)
        }
    }
    Gap(13)
    MapView(done)
    Row(Modifier.fillMaxWidth().height(91.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column {
            Type("СТАТУС", 14, muted, 700, spacing = 1f)
            Gap(3)
            Type(if (done) "Топ с 3-й попытки" else "В работе", 24, spacing = -.6f)
        }
        Column(horizontalAlignment = Alignment.End) {
            Type("ПОПЫТКИ", 14, muted, 700, spacing = 1f)
            Gap(3)
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(2) { Mark("M4 4 L20 20 M4 20 L20 4", muted, 3.5f, 16) }
                if (done) Mark(check, ink, 4f, 17)
                Spacer(Modifier.width(10.dp))
                Type(if (done) "3" else "2", 24)
            }
        }
    }
    Row(Modifier.fillMaxWidth().height(68.dp).semantics { stateDescription = if (done) "Топ отмечен" else "Без топа" }
        .testTag("action").hit(if (done) "Отменить топ" else "Отметить топ", toggle)
        .background(if (done) ink else paint), Arrangement.Center, Alignment.CenterVertically) {
        Mark(if (done) check else flag, if (done) paint else ink, 2.8f, 26)
        Spacer(Modifier.width(13.dp))
        Type(if (done) "Трасса пройдена" else "Отметить топ", 25, if (done) paper else ink, spacing = -.5f)
    }
    if (done) Box(Modifier.fillMaxWidth().height(39.dp), contentAlignment = Alignment.Center) {
        Type("Нажмите ещё раз, чтобы отменить топ", 15, muted, 500)
    }
}

private class Grip(val x: Int, val y: Int, val dx: Int, val dy: Int, outline: String) {
    val face = path(outline)
}
private val grips = listOf(
    Grip(154, 414, -63, 0, "M-44 5 Q-37 -16 -5 -20 Q35 -26 45 -11 Q49 3 31 6 L-17 21 Q-51 25 -44 5Z"),
    Grip(244, 363, 49, 1, "M-24 -16 Q-11 -37 11 -24 Q39 -4 21 23 Q12 36 -13 21 Q-35 9 -24 -16Z"),
    Grip(174, 306, -59, 1, "M-35 -24 L16 -13 Q44 -9 40 11 L35 19 Q-4 29 -35 -8 Q-49 -22 -35 -24Z"),
    Grip(85, 236, -45, 0, "M-23 -10 Q-27 -47 -8 -43 Q2 -41 4 -18 Q5 -9 18 3 Q34 31 9 40 Q-19 42 -23 -10Z"),
    Grip(188, 197, 1, 44, "M-43 13 L-22 -8 L34 -26 Q49 -27 39 -7 L17 17 L-29 25 Q-49 26 -43 13Z"),
    Grip(285, 126, 52, 0, "M-30 5 Q-32 -9 -14 -14 Q23 -42 29 -24 Q38 -10 20 15 Q-5 51 -30 5Z"),
    Grip(185, 49, 67, 0, "M-48 -5 Q-45 -27 -14 -21 Q13 -17 36 -21 Q58 -13 40 12 Q34 25 6 21 Q-51 20 -48 -5Z")
)

@Composable
private fun MapView(done: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(384f / 466).clipToBounds()
        .clearAndSetSemantics { contentDescription = "Схема снизу вверх. Старт на первом зацепе. Второй справа, третий слева, четвёртый у левого края, пятый по центру, шестой справа, финиш на седьмом по центру." }) {
        val u = maxWidth / 384f
        Canvas(Modifier.matchParentSize()) { scale(size.width / 384f, Offset.Zero) { wall(done) } }
        grips.forEachIndexed { i, g ->
            Box(Modifier.offset(u * (g.x + g.dx - 13), u * (g.y + g.dy - 13)).size(u * 26)
                .background(if (done && i == 6) paint else paper, CircleShape), contentAlignment = Alignment.Center) {
                Type((i + 1).toString(), 19)
            }
        }
        Row(Modifier.offset(u * 14, u * 401).height(u * 26), verticalAlignment = Alignment.CenterVertically) {
            Type("СТАРТ", 15, paper, spacing = .6f)
        }
        Row(Modifier.offset(u * 274, u * 36).height(u * 26), verticalAlignment = Alignment.CenterVertically) {
            Type("ФИНИШ", 15, paper, spacing = .6f)
            if (done) { Spacer(Modifier.width(6.dp)); Mark(check, paint, 4f, 19) }
        }
    }
}

private val rng = Random(692)
private val grain = List(16200) { Offset(rng.nextFloat() * 384, rng.nextFloat() * 466) }
private val spray = List(1800) {
    fun spread() = rng.nextFloat() + rng.nextFloat() + rng.nextFloat() - 1.5f
    Offset(spread() * 59, spread() * 22)
}
private val flakes = spray.take(130)
private fun DrawScope.dust(x: Int, y: Int, angle: Float, k: Float) {
    translate(x.toFloat(), y.toFloat()) {
        rotate(angle, Offset.Zero) {
            scale(k, Offset.Zero) {
                drawPoints(spray, PointMode.Points, chalk.copy(.43f), 1.1f)
                drawPoints(flakes, PointMode.Points, chalk.copy(.44f), 2.3f)
            }
        }
    }
}
private fun DrawScope.grit() {
    drawPoints(grain, PointMode.Points, chalk.copy(.16f), .78f)
    translate(3f, -3f) { drawPoints(grain, PointMode.Points, ink.copy(.24f), .77f) }
}
private fun DrawScope.wall(done: Boolean) {
    drawRect(Color(0xFF383932))
    drawPath(path("M0 0 H332 L0 192 Z M384 178 L128 466 H384Z"), Color(0xFF454641))
    drawPath(path("M0 192 L332 0 L0 64Z M384 178 L128 466 L384 311Z"), Color(0xFF292B28))
    drawPath(path("M0 192 L332 0 M128 466 L384 178 M0 340 L179 410"), ink, style = Stroke(2f))
    for (i in 0..10) for (j in 0..12) {
        val dot = Offset(12f + 36 * i, 17f + 36 * j)
        drawCircle(chalk.copy(.18f), 2.3f, dot + Offset(0f, 1.3f))
        drawCircle(ink, 2.4f, dot)
    }
    val linePath = Path()
    grips.forEachIndexed { i, g ->
        if (i == 0) linePath.moveTo(g.x.toFloat(), g.y.toFloat()) else linePath.lineTo(g.x.toFloat(), g.y.toFloat())
    }
    drawPath(linePath, paper.copy(.9f), style = Stroke(if (done) 3.8f else 2.6f,
        pathEffect = if (done) null else PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
    grips.forEachIndexed { i, g ->
        dust(g.x, g.y - 11, if (i == 3) 75f else if (i == 4) -20f else -7f, 1.12f)
        translate(g.x.toFloat(), g.y.toFloat()) {
            translate(5f, 10f) { drawPath(g.face, Color.Black.copy(.65f)) }
            drawPath(g.face, Color(0xFFAA3017))
            clipPath(g.face) {
                translate(-2f, -6f) { drawPath(g.face, paint) }
                translate(-4f, -16f) { drawPath(g.face, Color(0xFFFF8044)) }
                drawPath(g.face, Color.Black.copy(.22f), style = Stroke(1.6f))
                dust(-8, -17, -15f, .66f)
            }
            drawCircle(Color(0xFF9C2F11), 6f, Offset.Zero)
            drawCircle(ink, 4.7f, Offset(0f, 1f))
            drawCircle(Color(0xFFAAA8A0), 3.3f, Offset(-.5f, 1.6f))
            drawCircle(ink, 1.9f, Offset(-.5f, 1.6f))
        }
    }
    grit()
}

private val graphite = Color(0xFF44443F)
private val grey = Color(0xFF86877F)
private val cloth = Color(0xFFC4C5BC)
private infix fun Color.cut(d: String) = this to path(d)

// Screen print layers, from the wall to the chalk on the climber's hands.
private val print by lazy {
    listOf(
        ink cut "M312 51 Q314 35 335 27 L369 17 Q393 14 390 36 L379 51 L346 63 L319 61Z M91 168 Q99 151 121 155 L142 159 Q163 177 129 186 L105 187 L92 181Z M34 302 Q42 282 69 281 L85 290 Q85 301 51 310Z",
        graphite cut "M313 45 L334 27 L373 16 L382 20 L335 39Z M95 164 L112 155 L135 157 L125 164Z M43 293 L63 282 L72 284Z",
        grey cut "M361 42 L365 36 L370 37 L371 43 L366 46Z M106 176 L110 171 L115 174 L113 179Z M62 295 L66 291 L70 293 L68 298Z",
        ink cut "M365 41 L367 38 L369 42Z M109 175 L112 174 L112 177Z",
        // Reaching arm and grip
        ink cut "M273 157 Q278 143 294 137 L316 109 Q316 95 328 81 L339 61 L336 48 Q330 40 333 34 L339 39 L335 24 Q337 19 341 23 L345 31 L343 20 Q344 14 349 18 L354 29 L353 18 Q356 13 359 17 L362 30 Q366 20 369 24 L368 41 L357 64 Q355 93 347 109 Q344 124 335 132 Q330 153 301 177 L283 190Z",
        graphite cut "M286 151 L318 112 L324 109 L322 103 L341 64 L346 68 L331 106 L334 118 L313 140 L303 165Z M327 138 L343 105 L340 129 L313 160Z",
        cloth cut "M339 62 L339 49 L334 39 L336 38 L342 45 L339 29 L345 35 L344 21 L351 33 L354 23 L359 30 L365 28 L361 44 L355 44 L350 53 L349 45 L344 51 L346 58Z",
        chalk cut "M335 67 L338 61 L357 66 L356 73Z M332 74 L334 70 L342 74Z M324 95 L334 76 L333 84Z",
        // Far arm
        ink cut "M261 162 Q246 137 220 159 L191 180 Q180 171 153 166 L140 157 L134 148 Q130 145 128 150 Q115 144 109 150 L104 158 Q105 164 110 159 L115 155 L114 163 Q116 173 139 179 L154 192 Q170 204 190 205 Q211 203 232 192 L248 183Z",
        graphite cut "M143 171 L148 166 L178 177 L190 186 L219 162 L238 159 L218 181 L203 187 L194 193 L193 190 L178 191 L162 183Z",
        cloth cut "M107 157 L111 150 L123 148 L119 154 L126 150 L132 153 L131 158 L139 158 L143 165 L134 167 L123 162 L117 164 L118 154Z",
        chalk cut "M139 178 L145 162 L151 165 L145 183Z M153 171 L176 177 L185 184Z M200 177 L221 157 L229 156Z",
        // Profile and tied hair
        ink cut "M242 150 L258 146 Q250 139 250 122 Q247 108 258 101 Q278 86 293 108 L294 118 L298 121 L297 126 L302 134 L297 135 L295 142 L291 147 L281 143 L284 151 L301 167 L280 200 L238 187Z",
        ink cut "M260 110 Q232 116 237 97 Q232 91 244 89 Q257 81 259 93 Q269 96 260 110Z M247 110 Q234 117 227 102 Q235 113 247 106Z M253 114 Q234 127 226 119 Q235 124 253 108Z M272 98 Q287 82 301 109 Q290 94 272 98Z",
        graphite cut "M245 92 L255 90 L241 101Z M253 119 Q257 94 284 101 L269 103 L263 108 L273 105Z M264 135 L266 127 L256 123 L268 121 L285 114 L291 111 L293 119 L287 117 L280 123 L286 134 L278 132 L274 142 L280 153 L271 159 L254 151 L264 147Z",
        grey cut "M273 129 Q266 117 275 123 L278 130Z M288 113 L293 118 L288 117Z M293 125 L299 132 L295 132Z M250 150 L261 147 L263 153Z",
        chalk cut "M251 106 Q248 99 258 96 L260 99Z",
        // Torso, bent leg and trailing leg
        ink cut "M226 161 Q246 140 272 154 Q290 138 299 157 Q311 177 284 196 Q267 209 257 235 Q254 247 278 259 Q316 279 324 311 Q332 331 344 347 Q360 364 371 400 H331 Q314 379 296 346 L284 327 Q253 312 215 280 Q190 278 154 250 L135 238 Q125 258 99 270 L88 279 Q83 290 52 284 Q35 281 47 274 L72 265 L88 249 L109 218 Q116 199 135 201 Q151 202 192 224 Q209 230 218 213 Q231 189 226 161Z",
        graphite cut "M61 275 L80 264 L103 236 L109 238 L92 260 L82 268 L85 274Z M88 273 L126 222 L132 237 L115 252Z M138 210 L183 228 L195 239 L164 230 L145 219 L120 218 L116 224 L117 213Z M163 237 Q194 246 201 267Z",
        graphite cut "M221 254 L244 243 L263 254 L301 282 L318 310 L295 293 L263 282Z M235 271 Q275 283 293 322 L260 294Z M308 313 L333 344 L357 383 L332 362 L318 337 L303 323Z",
        grey cut "M89 250 L113 211 L102 237Z M127 205 L144 208 L158 217Z M272 261 L302 283 L310 294Z M334 353 L352 371 L360 387Z",
        paint cut "M60 277 L75 270 L83 272 L71 278Z M80 263 L84 259 L95 265 L92 269Z M243 253 L264 262 L304 292 L265 266Z",
        chalk cut "M47 277 L55 275 L63 277 L52 278Z M84 260 L89 254 L98 261 L94 265Z M91 252 L93 249 L100 257Z",
        graphite cut "M214 219 L234 186 L275 199 L252 221 L244 243 L237 237 L219 230 L200 234Z",
        grey cut "M214 220 L227 211 L220 225 L212 228Z M258 211 L250 230 L245 221Z",
        // Cropped racerback
        cloth cut "M238 151 L249 146 Q269 170 280 144 L288 148 Q278 169 297 182 L268 210 L256 225 Q239 209 212 210 L226 184 Q248 173 238 151Z",
        chalk cut "M239 151 L248 146 Q267 172 281 144 L284 147 Q275 168 287 182 L255 198 L281 189 L254 213 L239 206 L229 200 L251 199 L218 204 L228 184 Q251 176 239 151Z",
        ink cut "M215 205 L233 205 L252 212 L262 216 L256 226 L232 214 L211 212Z M243 187 L261 183 L231 199Z M252 190 L274 183 L256 195 L260 190Z",
        paint cut "M217 208 L236 211 L251 218 L229 212Z"
    )
}

private fun DrawScope.poster() {
    drawPath(path("M382 30 L-4 287 V239Z M384 131 L50 386 H194Z M384 213 L221 386 H390Z"),
        ink.copy(.082f))
    for (i in 0..7) for (j in 0..7) {
        val x = 21 + 49 * i
        val y = 26 + 48 * j
        if (y > 149 || x > 238) drawCircle(ink.copy(.38f), 2.15f, Offset(x.toFloat(), y.toFloat()))
    }
    dust(295, 65, -29f, 2f)
    dust(109, 185, -24f, 1.8f)
    dust(79, 279, -33f, 1.45f)
    dust(327, 251, -53f, 2.3f)
    print.forEach { (c, p) -> drawPath(p, c) }
    dust(344, 43, -49f, .51f)
    dust(126, 158, 16f, .39f)
    grit()
}
