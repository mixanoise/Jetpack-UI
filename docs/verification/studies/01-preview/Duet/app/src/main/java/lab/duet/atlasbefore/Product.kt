package lab.duet.atlasbefore

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import kotlin.random.Random

private class Inks(val night: Boolean) {
    fun mix(day: Long, dark: Long) = Color(if (night) dark else day)
    val page = mix(0xFFF6F2E6, 0xFF112421)
    val panel = mix(0xFFFFFCF3, 0xFF1D3531)
    val main = mix(0xFF173C33, 0xFFF8F1DA)
    val second = mix(0xFF52695F, 0xFFB3C6B9)
    val sea = mix(0xFF246C5C, 0xFF8BC8AC)
    val rule = mix(0xFFD1D2C1, 0xFF3B5249)
    val hot = mix(0xFFAF4121, 0xFFFF996D)
    val button = mix(0xFFC44923, 0xFFFF986D)
    val confirm = mix(0xFF155E4E, 0xFFA6D9B6)
    val inverse = mix(0xFFFFFFFF, 0xFF132522)
}
private val Palette = staticCompositionLocalOf { Inks(false) }

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var inside by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(initialActive) }
    val collectionScroll = rememberScrollState()
    val inks = remember(dark) { Inks(dark) }
    BackHandler(enabled = inside) { inside = false }
    CompositionLocalProvider(Palette provides inks) {
        BoxWithConstraints(modifier.fillMaxSize().background(inks.page), contentAlignment = Alignment.TopCenter) {
            val narrow = maxWidth < 388.dp
            val inset = if (narrow) 16.dp else 22.dp
            val column = Modifier.widthIn(max = 530.dp).fillMaxSize().padding(horizontal = inset)
            if (inside) {
                Detail(column, narrow, saved, { inside = false }, { saved = !saved })
            } else {
                Collection(column.verticalScroll(collectionScroll), narrow, saved) { inside = true }
            }
        }
    }
}

@Composable
private fun Type(
    text: String, size: Int, color: Color = Palette.current.main,
    weight: FontWeight = FontWeight.Normal, serif: Boolean = false,
    tracking: Float = 0f, modifier: Modifier = Modifier
) {
    BasicText(text, modifier, style = TextStyle(
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        color = color, fontSize = size.sp, lineHeight = (size * 1.24f).sp,
        fontWeight = weight, letterSpacing = tracking.sp
    ))
}

@Composable
private fun Title(id: Int, size: Int) = Type(
    stringResource(id), size, weight = FontWeight.Bold, serif = true, tracking = -0.7f
)

@Composable
private fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

@Composable
private fun Rule(modifier: Modifier = Modifier) =
    Spacer(modifier.fillMaxWidth().height(1.dp).background(Palette.current.rule))

@Composable
private fun Modifier.press(label: String, perform: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return alpha(if (pressed) .74f else 1f).clickable(
        interactionSource = source, indication = null, role = Role.Button,
        onClickLabel = label, onClick = perform
    )
}

@Composable
private fun Masthead(back: (() -> Unit)? = null) {
    val p = Palette.current
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back == null) {
            Canvas(Modifier.size(40.dp)) {
                frame(40, 40) {
                    drawCircle(p.main, 19.8f, Offset(20f, 20f))
                    drawCircle(p.page, 3.5f, Offset(25f, 10.5f))
                    ink(p.page, "M3 26 L14 10 20 19 23 15 36 27 27 23 23 20 17 26 21 20 19 21 14 15 11 22 Z")
                    ink(p.page, "M6 30 Q13 24 23 27 Q28 29 19 31 Q14 33 24 38 Q11 34 17 30 Q22 28 17 28 Z")
                }
            }
            Spacer(Modifier.width(10.dp))
            Title(R.string.atlasbefore_tr_brand, 29)
        } else {
            Row(Modifier.testTag("back").heightIn(min = 48.dp).press(stringResource(R.string.atlasbefore_tr_back), back),
                verticalAlignment = Alignment.CenterVertically) {
                Mark(Icon.Arrow, p.main, 23, flip = true)
                Spacer(Modifier.width(8.dp))
                Type(stringResource(R.string.atlasbefore_tr_back), 17, weight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.weight(1f))
        Mark(Icon.Pin, p.hot, 19)
        Spacer(Modifier.width(5.dp))
        Type(stringResource(R.string.atlasbefore_tr_region), 16, p.main, FontWeight.Medium)
    }
    Rule()
}

@Composable
private fun Chapter(label: Int) {
    val p = Palette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Type(stringResource(label), 13, p.hot, FontWeight.Bold, tracking = 1.75f)
        Spacer(Modifier.width(13.dp))
        Rule(Modifier.weight(1f))
        Canvas(Modifier.size(12.dp)) {
            frame(12, 12) { ink(p.hot, "M6 0 L7.4 4.6 12 6 7.4 7.4 6 12 4.6 7.4 0 6 4.6 4.6 Z") }
        }
    }
}

@Composable
private fun Collection(modifier: Modifier, narrow: Boolean, saved: Boolean, open: () -> Unit) {
    val p = Palette.current
    Column(modifier) {
        Masthead()
        Gap(24)
        Chapter(R.string.atlasbefore_tr_chapter)
        Gap(7)
        Title(R.string.atlasbefore_tr_weekend, if (narrow) 31 else 39)
        Gap(20)
        val card = RoundedCornerShape(18.dp)
        Column(Modifier.testTag("open").fillMaxWidth().clip(card).background(p.panel)
            .border(1.dp, p.main.copy(alpha = .14f), card)
            .press(stringResource(R.string.atlasbefore_tr_open), open)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.46f)) {
                val label = stringResource(R.string.atlasbefore_tr_scene)
                Canvas(Modifier.matchParentSize().semantics { contentDescription = label }) {
                    frame(600, 410) { coast(p) }
                }
                Row(
                    Modifier.padding(14.dp).background(p.panel, RoundedCornerShape(30.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Mark(Icon.Level, p.hot, 17)
                    Type(stringResource(R.string.atlasbefore_tr_level), 14, p.main, FontWeight.SemiBold)
                }
                if (saved) {
                    Row(
                        Modifier.align(Alignment.BottomStart).padding(bottom = 14.dp)
                            .background(p.confirm, RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                            .padding(horizontal = 15.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Mark(Icon.Check, p.inverse, 20)
                        Spacer(Modifier.width(8.dp))
                        Type(stringResource(R.string.atlasbefore_tr_saved), 16, p.inverse, FontWeight.Bold)
                    }
                }
            }
            Column(Modifier.padding(horizontal = if (narrow) 14.dp else 19.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Title(R.string.atlasbefore_tr_cape, if (narrow) 27 else 32) }
                    Box(Modifier.size(43.dp).background(p.button, CircleShape), contentAlignment = Alignment.Center) {
                        Mark(Icon.Arrow, p.inverse, 25)
                    }
                }
                Gap(10)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Feature(Icon.Trail, R.string.atlasbefore_tr_length, narrow)
                    Feature(Icon.Clock, R.string.atlasbefore_tr_time, narrow)
                    Feature(Icon.Mountain, R.string.atlasbefore_tr_gain, narrow)
                }
            }
        }
        Gap(30)
        Chapter(R.string.atlasbefore_tr_further)
        Gap(17)
        Reference(true, narrow)
        Gap(15)
        Rule()
        Gap(15)
        Reference(false, narrow)
        Gap(22)
    }
}

@Composable
private fun Feature(icon: Icon, value: Int, compact: Boolean) {
    val p = Palette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mark(icon, p.sea, if (compact) 16 else 19)
        Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        Type(stringResource(value), if (compact) 14 else 16, p.second, FontWeight.Medium)
    }
}

@Composable
private fun Reference(bay: Boolean, narrow: Boolean) {
    val p = Palette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(if (narrow) 86.dp else 115.dp).aspectRatio(1.36f)
            .clip(RoundedCornerShape(11.dp))) {
            frame(300, 220) { vignette(p, bay) }
        }
        Spacer(Modifier.width(if (narrow) 13.dp else 18.dp))
        Column {
            Title(if (bay) R.string.atlasbefore_tr_bay else R.string.atlasbefore_tr_light, if (narrow) 20 else 23)
            Gap(9)
            Row {
                Feature(Icon.Trail, if (bay) R.string.atlasbefore_tr_bay_length else R.string.atlasbefore_tr_light_length, narrow)
                Spacer(Modifier.width(if (narrow) 10.dp else 17.dp))
                Feature(Icon.Clock, if (bay) R.string.atlasbefore_tr_bay_time else R.string.atlasbefore_tr_light_time, narrow)
            }
        }
    }
}

private enum class Icon { Arrow, Pin, Level, Trail, Clock, Mountain, Bookmark, Check }

@Composable
private fun Mark(icon: Icon, color: Color, side: Int, flip: Boolean = false) {
    Canvas(Modifier.size(side.dp)) {
        frame(24, 24) {
            when (icon) {
                Icon.Arrow -> scale(if (flip) -1f else 1f, 1f, Offset(12f, 12f)) {
                    ink(color, "M3 12 L21 12 M13 4 L21 12 13 20", 2.1f)
                }
                Icon.Pin -> {
                    ink(color, "M12 22 Q4 14 4 9 A8 8 0 0 1 20 9 Q20 14 12 22 Z", 2f)
                    drawCircle(color, 3f, Offset(12f, 9f))
                }
                Icon.Level -> {
                    ink(color, "M4 19 L4 14 M11.5 19 L11.5 9", 3.6f)
                    ink(color.copy(alpha = .35f), "M19 19 L19 4", 3.6f)
                }
                Icon.Trail -> {
                    drawCircle(color, 2.6f, Offset(5f, 18f), style = Stroke(2f))
                    drawCircle(color, 2.6f, Offset(19f, 5f), style = Stroke(2f))
                    ink(color, "M8 18 L17 18 A3.3 3.3 0 0 0 17 11.4 L7 11.4 A3.2 3.2 0 0 1 7 5 L16 5", 2f)
                }
                Icon.Clock -> {
                    drawCircle(color, 9.5f, Offset(12f, 12f), style = Stroke(2f))
                    ink(color, "M12 6 L12 12 16 14", 2f)
                }
                Icon.Mountain -> ink(color, "M1 20 L10 4 15 13 18 9 23 20 Z M7 10 L10 12 13 10", 2f)
                Icon.Bookmark -> ink(color, "M5 3 L19 3 19 22 12 17 5 22 Z", 2f)
                Icon.Check -> {
                    drawCircle(color, 10f, Offset(12f, 12f), style = Stroke(2f))
                    ink(color, "M7 12 L10.5 15.5 17 8.5", 2.3f)
                }
            }
        }
    }
}

@Composable
private fun Detail(modifier: Modifier, narrow: Boolean, saved: Boolean, back: () -> Unit, save: () -> Unit) {
    val p = Palette.current
    Column(modifier) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Masthead(back)
            Gap(14)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Title(R.string.atlasbefore_tr_cape, if (narrow) 32 else 38) }
                if (saved) {
                    Box(Modifier.size(38.dp).background(p.confirm, CircleShape),
                        contentAlignment = Alignment.Center) { Mark(Icon.Bookmark, p.inverse, 22) }
                }
            }
            Gap(15)
            MapPlate()
            Gap(18)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Stat(R.string.atlasbefore_tr_length_label, R.string.atlasbefore_tr_length, narrow, .86f)
                Divider()
                Stat(R.string.atlasbefore_tr_time_label, R.string.atlasbefore_tr_time, narrow, 1.15f)
                Divider()
                Stat(R.string.atlasbefore_tr_gain_label, R.string.atlasbefore_tr_gain, narrow, .91f)
                Divider()
                Stat(R.string.atlasbefore_tr_level_label, R.string.atlasbefore_tr_level, narrow, 1.08f)
            }
            Gap(18)
            Rule()
            Gap(16)
            Title(R.string.atlasbefore_tr_profile, 24)
            Gap(12)
            Profile()
            Gap(16)
            Title(R.string.atlasbefore_tr_stops, 24)
            Gap(8)
            Stop(1, R.string.atlasbefore_tr_start, R.string.atlasbefore_tr_km0)
            Stop(2, R.string.atlasbefore_tr_forest, R.string.atlasbefore_tr_km1)
            Stop(3, R.string.atlasbefore_tr_arch, R.string.atlasbefore_tr_km2)
            Stop(4, R.string.atlasbefore_tr_end, R.string.atlasbefore_tr_length)
            Gap(12)
        }
        Rule()
        Gap(13)
        val action = if (saved) R.string.atlasbefore_tr_saved else R.string.atlasbefore_tr_save
        val hint = if (saved) R.string.atlasbefore_tr_unsave else R.string.atlasbefore_tr_save
        Row(
            Modifier.testTag("action").fillMaxWidth().heightIn(min = 58.dp)
                .clip(RoundedCornerShape(15.dp)).background(if (saved) p.confirm else p.button)
                .press(stringResource(hint), save)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(if (saved) Icon.Check else Icon.Bookmark, p.inverse, 22)
            Spacer(Modifier.width(10.dp))
            Type(stringResource(action), 18, p.inverse, FontWeight.Bold)
        }
        Gap(16)
    }
}

@Composable
private fun RowScope.Stat(name: Int, value: Int, narrow: Boolean, share: Float) {
    Column(Modifier.weight(share), horizontalAlignment = Alignment.CenterHorizontally) {
        Type(stringResource(name), if (narrow) 12 else 14, Palette.current.second)
        Gap(4)
        Type(stringResource(value), if (narrow) 14 else 17, weight = FontWeight.Bold)
    }
}

@Composable
private fun Divider() = Spacer(Modifier.width(1.dp).height(35.dp).background(Palette.current.rule))

@Composable
private fun Point(number: Int, map: Boolean) {
    val p = Palette.current
    val ink = if (map) Color(0xFFB1411D) else p.hot
    val light = if (map) Color(0xFFFFF8DC) else p.page
    val ring = if (map) Modifier.size(26.dp).border(2.dp, light, CircleShape) else Modifier.size(23.dp)
    Box(ring.background(ink, CircleShape), contentAlignment = Alignment.Center) {
        Type(number.toString(), 14, light, FontWeight.Bold)
    }
}

@Composable
private fun Stop(number: Int, name: Int, km: Int) {
    val p = Palette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 35.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.width(23.dp).height(35.dp)) {
                drawLine(p.hot.copy(alpha = .48f), Offset(center.x, if (number == 1) center.y else 0f),
                    Offset(center.x, if (number == 4) center.y else size.height), 1.6.dp.toPx())
            }
            Point(number, false)
        }
        Spacer(Modifier.width(12.dp))
        Type(stringResource(name), 17, p.main, FontWeight.Medium)
        Canvas(Modifier.padding(horizontal = 12.dp).weight(1f).height(4.dp)) {
            drawLine(p.second.copy(alpha = .45f), Offset(0f, center.y), Offset(size.width, center.y),
                strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(.2.dp.toPx(), 5.dp.toPx())))
        }
        Type(stringResource(km), 16, p.second, FontWeight.Medium)
    }
}

private val elevation = listOf(
    0 to 0, 64 to 38, 91 to 27, 188 to 116, 218 to 99, 320 to 164, 375 to 123,
    408 to 147, 449 to 108, 477 to 118, 514 to 80, 552 to 95, 610 to 57,
    659 to 16, 719 to 62, 744 to 45, 781 to 78, 840 to 12
)

@Composable
private fun Profile() {
    val p = Palette.current
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.height(94.dp).padding(end = 11.dp), verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End) {
            for (label in listOf(R.string.atlasbefore_tr_h2, R.string.atlasbefore_tr_h1, R.string.atlasbefore_tr_h0)) {
                Type(stringResource(label), 12, p.second)
            }
        }
        Column(Modifier.weight(1f)) {
            AltitudeCurve(p)
            Gap(2)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                Type(stringResource(R.string.atlasbefore_tr_km0), 12, p.second)
                Type(stringResource(R.string.atlasbefore_tr_length), 12, p.second, modifier = Modifier.align(Alignment.TopEnd))
                for ((distance, id) in listOf(320 to R.string.atlasbefore_tr_km1, 610 to R.string.atlasbefore_tr_km2)) {
                    val x = 5.dp + (maxWidth - 10.dp) * (distance / 840f)
                    Box(Modifier.offset(x = x - 23.dp).width(46.dp), contentAlignment = Alignment.Center) {
                        Type(stringResource(id), 12, p.second)
                    }
                }
            }
        }
    }
}

@Composable
private fun AltitudeCurve(p: Inks) {
        Canvas(Modifier.fillMaxWidth().height(94.dp).padding(vertical = 8.dp, horizontal = 5.dp)) {
            val h = size.height
            val w = size.width
            for (level in 0..2) {
                val y = h * level / 2
                drawLine(p.rule, Offset(0f, y), Offset(w, y), 1.dp.toPx())
            }
            val points = elevation.map { (distance, height) ->
                Offset(w * distance / 840f, h * (1f - height / 160f))
            }
            val line = Path().apply {
                moveTo(0f, h)
                points.zipWithNext().forEach { (a, b) ->
                    val half = (b.x - a.x) * .25f
                    cubicTo(a.x + half, a.y, b.x - half, b.y, b.x, b.y)
                }
            }
            val fill = Path().apply { addPath(line); lineTo(w, h); close() }
            drawPath(fill, Brush.verticalGradient(listOf(p.sea.copy(alpha = .42f), p.sea.copy(alpha = .08f))))
            clipPath(fill) {
                for (i in 0..90) {
                    val start = i * 6.dp.toPx()
                    drawLine(p.sea.copy(alpha = .14f), Offset(start, 0f), Offset(start - h * .4f, h), .8.dp.toPx())
                }
            }
            drawPath(line, p.sea, style = Stroke(2.4.dp.toPx(), join = StrokeJoin.Round))
            for (i in listOf(0, 5, 12, 17)) {
                val pos = points[i]
                drawLine(p.sea, pos, Offset(pos.x, h), 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
                drawCircle(p.page, 5.9.dp.toPx(), pos)
                drawCircle(p.hot, 3.9.dp.toPx(), pos)
            }
        }
}

private val sites = listOf(Offset(68f, 235f), Offset(197f, 146f), Offset(359f, 172f), Offset(497f, 65f))

@Composable
private fun MapPlate() {
    val p = Palette.current
    val desc = stringResource(R.string.atlasbefore_tr_map)
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(2.04f)
        .clip(RoundedCornerShape(14.dp)).semantics { contentDescription = desc }) {
        Canvas(Modifier.matchParentSize()) { frame(600, 294) { mapDrawing(p) } }
        sites.forEachIndexed { index, pos ->
            Box(Modifier.offset(maxWidth * (pos.x / 600f) - 13.dp, maxHeight * (pos.y / 294f) - 13.dp)) {
                Point(index + 1, true)
            }
        }
    }
}

private fun DrawScope.frame(w: Int, h: Int, art: DrawScope.() -> Unit) {
    clipRect { scale(size.width / w, size.height / h, Offset.Zero, art) }
}

private fun DrawScope.ink(color: Color, data: String, width: Float = 0f) {
    drawPath(PathParser().parsePathString(data).toPath(), color,
        style = if (width == 0f) Fill else Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.wash(w: Int, h: Int, top: Color, middle: Color, bottom: Color) {
    drawRect(Brush.verticalGradient(listOf(top, middle, bottom), endY = h.toFloat()), size = Size(w.toFloat(), h.toFloat()))
}

private fun DrawScope.grain(w: Int, h: Int) {
    val random = Random(274)
    val dark = ArrayList<Offset>()
    val light = ArrayList<Offset>()
    repeat(w * h / 18) {
        val speck = Offset(random.nextFloat() * w, random.nextFloat() * h)
        if (it % 2 == 0) dark.add(speck) else light.add(speck)
    }
    drawPoints(dark, PointMode.Points, Color(0x170E271E), 1.2f)
    drawPoints(light, PointMode.Points, Color(0x20FFF6DA), 1.2f)
}

private fun DrawScope.pine(x: Float, y: Float, h: Float, c: Color, lean: Float = 0f) {
    val tree = Path()
    tree.moveTo(x + lean * h, y - h)
    for (sign in listOf(1, -1)) {
        val tiers = if (sign == 1) 1..6 else 6 downTo 1
        for (i in tiers) {
            val depth = .10f + .132f * i
            val mid = x + lean * h * (1 - depth)
            val edge = mid + h * sign * (.027f + .024f * i)
            val low = y - h + h * depth
            if (sign < 0) tree.lineTo(mid - i * h * .010f, low - h * .03f)
            tree.lineTo(edge, low)
            if (sign > 0) tree.lineTo(mid + i * h * .010f, low - h * .03f)
        }
        if (sign > 0) {
            tree.lineTo(x + .022f * h, y)
            tree.lineTo(x - .022f * h, y)
        }
    }
    tree.close()
    drawPath(tree, c)
}

private fun DrawScope.flora(
    start: Int, end: Int, base: (Float) -> Float, step: Int, low: Int, high: Int, c: Color
) {
    val rng = Random(start + high)
    for (i in start..end step step) {
        val x = i + rng.nextFloat() * 3f
        pine(x, base(x), rng.nextInt(low, high).toFloat(), c, rng.nextFloat() * .15f - .07f)
    }
}

private fun DrawScope.gull(x: Float, y: Float, factor: Float, color: Color) {
    translate(x, y) {
        scale(factor, factor, Offset.Zero) {
            ink(color, "M-21 -4 Q-9 -7 0 0 Q5 -12 21 -12 Q7 -9 1 6 Q-10 -3 -21 -4 Z")
        }
    }
}

private fun DrawScope.coast(p: Inks) {
    val paper = p.mix(0xFFFFF6D7, 0xFFA5D0C9)
    val sun = p.mix(0xFFEF7E45, 0xFFFFE2A9)
    val near = p.mix(0xFF123E37, 0xFF091F25)
    val dark = p.mix(0xFF28534D, 0xFF132D35)
    val deep = p.mix(0xFF1C595A, 0xFF112E40)
    val mist = p.mix(0xFF9CAF9C, 0xFF315364)
    val foam = p.mix(0xFFF8F4D9, 0xFF96C9C7)
    val fir = p.mix(0xFF3B6550, 0xFF214443)
    val moss = p.mix(0xFF9FA857, 0xFF5F805C)
    val high = p.mix(0xFFF4CB86, 0xFFBBA979)
    val russet = p.mix(0xFFBE7642, 0xFF67575A)
    val cloud = paper.copy(alpha = if (p.night) .16f else .76f)
    wash(600, 230, p.mix(0xFFA2D0CD, 0xFF122A45),
        p.mix(0xFFFBE8BE, 0xFF2D526A), p.mix(0xFFF8C688, 0xFFCE8762))
    val rng = Random(185)
    if (p.night) repeat(65) {
        drawCircle(Color(0xBDFFF4CC), .5f + rng.nextFloat() * 1.4f, Offset(rng.nextFloat() * 600, rng.nextFloat() * 155))
    }
    drawCircle(sun.copy(alpha = .19f), 60f, Offset(153f, 134f))
    drawCircle(sun, 51f, Offset(153f, 134f))
    ink(cloud, "M-8 95 L75 94 Q94 80 111 91 L131 95 86 97 -8 97 Z")
    ink(cloud, "M-10 127 Q8 107 34 119 Q68 86 94 124 Q112 116 129 131 L182 134 69 139 -10 138 Z")
    ink(cloud, "M175 156 L205 153 Q227 126 247 148 Q272 110 299 145 Q328 133 349 156 Z")
    ink(cloud, "M267 43 Q298 34 317 39 Q359 -4 389 35 Q424 14 448 42 Q470 37 485 48 L574 55 383 55 392 48 Z")
    ink(cloud, "M225 60 L360 60 M42 146 L119 146 M183 165 L277 165 M428 64 L575 64", 2.3f)
    ink(mist, "M0 147 L20 138 37 148 57 145 90 165 110 159 167 192 178 188 206 199 214 198 276 219 298 227 0 230 Z")
    ink(p.mix(0xFF638F83, 0xFF214559), "M0 171 L46 165 68 181 109 190 125 203 186 213 196 222 230 228 0 229 Z")
    flora(0, 124, { 170f + it * .3f }, 4, 7, 19, p.mix(0xFF638F83, 0xFF214559))
    translate(0f, 223f) {
        wash(600, 187, p.mix(0xFF79BFB1, 0xFF407485), p.mix(0xFF2B9491, 0xFF235669), deep)
    }
    ink(deep, "M0 197 L46 201 75 213 85 226 117 233 0 235 Z")
    ink(foam, "M105 224 L284 224 M216 227 L312 227 M357 224 L483 224", 1.5f)
    ink(foam.copy(alpha = .3f), "M-5 244 L216 238 156 244 352 248 82 251 Z M360 325 L590 313 625 314 625 333 506 329 Z")
    ink(deep.copy(alpha = .62f), "M176 276 L451 269 408 291 589 292 599 347 470 349 493 344 305 342 355 331 235 323 313 314 165 302 245 293 Z")
    for (i in 0..163) {
        val x = rng.nextFloat() * 600f
        val y = 225f + rng.nextFloat() * 178f
        val gleam = if (i % 3 == 0) deep else foam
        drawLine(gleam.copy(alpha = .1f + rng.nextFloat() * .34f),
            Offset(x, y), Offset(x + rng.nextFloat() * 51f + 3, y), .8f + rng.nextFloat() * 1.7f)
    }
    repeat(49) {
        val depth = rng.nextFloat()
        val y = 226f + depth * 142f
        val x = 153f + (rng.nextFloat() - .5f) * (47f + depth * 137f)
        drawLine(p.mix(0xFFFFE2A6, 0xFFF8BD88).copy(alpha = .81f - depth * .34f), Offset(x, y),
            Offset(x + 2f + rng.nextFloat() * 32f, y), .9f + rng.nextFloat() * 2.5f)
    }

    // A small sea stack beyond the main arch.
    ink(dark, "M157 278 L168 255 177 250 181 220 197 201 210 211 216 243 225 259 239 276 Z")
    ink(high, "M157 278 L168 255 177 250 181 220 197 201 193 230 185 260 175 261 171 276 Z")
    ink(russet, "M190 237 L197 202 199 232 188 264 194 244 184 256 Z")
    ink(near, "M204 220 L209 254 215 250 231 272 212 267 211 275 180 275 199 259 Z")
    ink(moss, "M177 227 Q180 201 197 200 L207 206 212 219 196 211 186 220 Z")
    ink(foam, "M136 278 Q167 270 177 277 L206 276 217 279 253 277 M150 284 L204 284", 2.4f)

    // The outer silhouette doubles back under the stone bridge.
    val arch = PathParser().parsePathString(
        "M212 302 L232 276 236 253 253 241 263 194 274 184 274 161 291 150 299 137 331 136 354 109 371 108 387 93 415 99 441 91 452 105 469 99 501 123 547 95 613 45 619 323 534 318 490 302 453 304 431 286 439 264 438 236 428 213 423 191 407 179 385 181 368 193 362 207 351 219 350 240 341 252 346 276 362 288 344 299 298 297 273 303 Z"
    ).toPath()
    drawPath(arch, dark)
    clipPath(arch) {
        ink(p.mix(0xFF8C7151, 0xFF484952), "M202 307 L283 115 419 79 502 119 589 71 508 219 488 269 472 233 467 155 423 163 388 149 351 185 329 237 334 277 309 264 289 299 Z")
        ink(russet, "M203 310 L243 155 458 71 464 128 435 159 431 138 402 152 385 146 346 190 319 244 317 223 285 276 279 263 251 293 Z")
        ink(high, "M216 308 L255 171 332 120 320 159 295 182 276 240 285 196 265 245 249 262 244 283 Z")
        ink(high, "M263 259 L266 241 289 196 286 216 328 157 320 183 282 250 265 269 270 250 Z M323 159 L350 117 387 102 366 125 362 143 343 149 329 176 337 151 Z")
        ink(high, "M346 187 L371 140 403 118 419 117 395 137 380 139 Z M401 132 L437 96 447 115 425 116 424 123 Z")
        ink(near, "M296 295 L312 274 306 249 352 177 341 210 363 180 371 163 392 159 389 171 418 165 436 178 439 172 457 216 475 247 459 288 519 328 313 314 Z")
        ink(dark, "M423 153 L448 147 464 168 469 219 490 203 484 262 471 288 455 264 459 227 440 186 438 161 Z")
        ink(russet, "M489 165 L500 125 536 113 511 160 502 229 495 247 500 199 489 215 Z M534 182 L564 118 610 69 610 227 574 268 589 209 572 220 581 169 529 261 536 223 517 243 Z")
        ink(high, "M498 173 L516 121 527 136 Z M537 194 L561 133 592 115 556 172 570 138 Z")
        ink(near, "M476 309 L511 256 512 226 538 210 532 238 577 210 563 253 590 224 609 156 609 334 Z")
        for (i in 0..158) {
            val x = 211f + rng.nextFloat() * 421f
            val y = 117f + rng.nextFloat() * 190f
            val rise = 6f + rng.nextFloat() * 40f
            val slope = if (x < 394) .44f else if (x < 491) -.21f else .30f
            drawLine((if (i % 3 == 0) high else near).copy(alpha = .34f), Offset(x, y),
                Offset(x + rise * slope, y - rise), .8f + rng.nextFloat() * 1.5f)
        }
        ink(near, "M268 192 L298 180 306 164 M283 232 L305 192 312 195 347 145 M365 132 L379 129 387 110 M351 183 L379 146 399 145 M410 136 L434 126 446 148 M517 179 L526 143 548 135 M543 210 L564 171 570 141", 2f)
    }
    ink(dark, "M262 198 L272 162 296 152 305 135 332 132 342 114 374 100 390 87 416 88 438 84 471 95 503 113 561 55 606 54 606 135 575 130 562 141 553 119 524 138 495 139 467 125 449 131 440 112 408 121 403 110 374 125 357 121 343 143 318 148 288 167 Z")
    val skyline: (Float) -> Float = { x ->
        when {
            x < 400f -> 98f + (400f - x) * .53f
            x < 500f -> 98f + (x - 400f) * .25f
            else -> 124f - (x - 500f) * .64f
        }
    }
    flora(283, 610, skyline, 5, 19, 55, fir)
    flora(302, 610, { skyline(it) + 10f }, 8, 19, 57, near)
    pine(401f, 110f, 85f, near, .085f)
    pine(420f, 102f, 66f, near, .04f)
    pine(579f, 79f, 92f, near, -.03f)
    ink(moss, "M262 193 Q275 149 299 151 Q312 128 335 137 L335 144 351 122 379 110 374 118 407 105 400 112 417 111 397 122 372 124 367 118 352 133 341 153 323 144 313 157 308 151 293 166 285 163 Z M423 106 L438 103 459 115 445 114 441 121 437 112 Z")
    ink(fir, "M444 118 Q457 91 486 105 Q510 86 526 100 Q535 75 570 90 L606 57 608 96 564 109 538 126 532 110 501 141 484 132 465 137 Z")
    ink(moss, "M479 124 L503 116 526 102 534 113 575 92 544 119 528 114 512 123 503 134 493 124 Z")
    ink(near, "M202 302 L218 289 233 291 245 272 262 275 277 298 302 280 318 283 355 300 Z M395 301 L416 284 430 285 441 265 456 269 471 299 Z M497 317 L526 285 543 282 554 269 572 277 606 256 606 331 Z")
    ink(russet, "M219 291 L246 272 235 298 232 286 Z M416 284 L445 264 435 277 Z M516 296 L543 282 555 269 563 276 549 275 539 289 Z")
    ink(foam, "M182 304 L222 301 245 305 271 300 279 303 310 298 359 302 322 305 267 305 255 310 217 306 Z M390 303 L414 298 422 301 447 300 474 305 450 308 Z M468 317 L507 311 524 316 574 317 586 321 608 317 609 324 551 323 509 318 Z")
    ink(foam, "M235 319 Q287 314 308 318 L359 314 M401 314 L443 314 M466 326 L521 326 M317 355 Q358 348 383 352 T463 349 M263 375 L344 374 M501 391 L574 385", 2f)
    ink(near, "M365 343 L380 331 400 330 408 335 417 334 428 344 Z M478 356 L499 344 513 347 530 355 Z")
    ink(foam, "M355 344 L387 346 412 342 437 345 M468 356 L540 357", 2.8f)
    gull(251f, 84f, 1f, near)
    gull(209f, 66f, .65f, near)
    gull(277f, 110f, .55f, near)

    // Foreground silhouettes and seed heads.
    ink(fir, "M-10 285 L99 320 127 352 199 364 247 402 307 416 -10 415 Z")
    flora(0, 190, { 303f + it * .45f }, 8, 30, 80, fir)
    ink(near, "M-10 307 L40 308 88 346 111 344 179 374 221 379 237 393 312 407 315 418 -10 419 Z")
    pine(33f, 373f, 190f, near, .08f)
    pine(76f, 370f, 123f, near, -.035f)
    pine(118f, 378f, 96f, near, .12f)
    flora(0, 206, { 327f + it * .39f }, 10, 35, 66, near)
    repeat(49) {
        val x = rng.nextFloat() * 253f
        val y = 355f + .28f * x + rng.nextFloat() * 22f
        val d = 8f + rng.nextFloat() * 30f
        val dx = rng.nextFloat() * 28f - 14f
        drawLine(moss, Offset(x, y), Offset(x + dx, y - d), 1.6f)
        if (it % 3 != 0) drawCircle(if (it % 3 == 1) high else sun, 2.8f, Offset(x + dx, y - d))
    }
    grain(600, 410)
}

private fun DrawScope.vignette(p: Inks, bay: Boolean) {
    val cream = p.mix(0xFFFFF1C6, 0xFFC5DCD4)
    val far = p.mix(0xFF7D9D8D, 0xFF426878)
    val green = p.mix(0xFF336457, 0xFF27434B)
    val near = p.mix(0xFF173F39, 0xFF0C242B)
    val yellow = p.mix(0xFFEBBD71, 0xFFBE996A)
    val coral = p.mix(0xFFCB4A2C, 0xFFF87547)
    val sky = if (bay) p.mix(0xFF83B9C4, 0xFF173659) else p.mix(0xFFED9168, 0xFF413956)
    wash(300, 151, sky, p.mix(0xFFFFDFAC, 0xFF526683), p.mix(0xFFFFECC0, 0xFFC98B80))
    drawCircle(if (bay) cream else Color(0xFFFFE8B0), 30f, Offset(if (bay) 224f else 87f, 61f))
    ink(cream.copy(alpha = .62f), "M0 39 Q19 41 29 31 Q52 10 82 41 L138 44 0 47 Z M154 76 L298 73 305 83 197 81 Z")
    translate(0f, 128f) { wash(300, 92, far, p.mix(0xFF348F93, 0xFF32607B), near) }
    val r = Random(80)
    repeat(45) {
        val x = r.nextFloat() * 300f
        val y = 128 + r.nextFloat() * 92f
        drawLine(cream.copy(alpha = .55f), Offset(x, y), Offset(x + 8 + r.nextFloat() * 36f, y), 1.7f)
    }
    if (bay) {
        ink(far, "M0 59 L59 47 92 77 109 67 167 102 182 96 217 121 250 125 257 131 0 131 Z")
        ink(cream, "M19 62 L59 47 92 77 58 59 69 74 53 65 Z M91 79 L109 67 146 91 106 77 Z")
        ink(green, "M-10 94 L47 70 90 86 120 114 148 114 204 137 0 148 Z")
        flora(0, 150, { 78f + it * .34f }, 5, 9, 31, green)
        ink(near, "M0 104 L72 106 118 132 122 142 174 152 0 156 Z")
        ink(yellow, "M0 146 Q242 147 225 178 Q215 197 124 221 L68 227 Q276 150 0 146 Z")
        ink(cream, "M73 150 Q319 165 143 220 L117 222 Q324 164 73 150 Z")
        ink(green, "M0 146 Q104 144 161 175 L79 223 -5 225 Z")
        flora(0, 156, { 164f + it * .19f }, 8, 20, 56, near)
        ink(near, "M0 148 Q49 157 170 213 L200 223 0 223 Z M229 197 L252 180 268 187 273 198 Z")
        pine(23f, 200f, 120f, near)
        pine(67f, 218f, 89f, near)
        gull(137f, 45f, .66f, near)
        gull(173f, 57f, .52f, near)
    } else {
        ink(far, "M0 105 L54 115 70 123 124 127 142 134 0 134 Z M241 132 L297 114 310 115 310 133 Z")
        ink(cream, "M29 152 L122 152 M71 161 L134 161 M61 171 L93 171", 2f)
        ink(near, "M74 192 L103 182 119 149 143 139 154 112 200 102 240 140 258 146 266 178 302 192 Z")
        ink(yellow, "M86 190 L105 181 119 149 147 140 167 112 174 113 151 177 149 157 116 187 127 164 Z M172 172 L193 139 207 134 197 158 Z")
        ink(green, "M127 149 L150 121 204 117 239 143 182 135 Z")
        ink(cream, "M159 122 L165 52 201 52 206 124 Z M139 126 L139 101 172 101 172 126 Z")
        ink(coral, "M162 91 L164 75 202 75 204 91 Z M131 102 L142 89 164 89 171 102 Z")
        ink(near, "M148 125 L148 111 157 111 157 125 Z M151 55 L151 48 216 48 216 55 Z M162 31 L182 17 204 31 Z")
        ink(near.copy(alpha = .36f), "M187 55 L201 55 207 125 186 123 Z")
        ink(near, "M168 31 L168 49 M198 31 L198 48 M183 8 L183 19 M184 107 L184 115 M182 61 L182 69", 4f)
        drawCircle(Color(0xFFFFD065), 7f, Offset(183f, 39f))
        if (p.night) ink(Color(0x52FFE6AC), "M181 38 L-5 9 -5 67 Z")
        ink(near, "M0 207 L45 199 65 208 151 208 174 201 191 204 232 180 267 174 305 149 305 226 0 226 Z")
        ink(cream, "M30 196 L94 191 112 195 142 192 218 194 M259 174 L278 168", 3f)
        gull(237f, 51f, .64f, near)
        gull(270f, 35f, .42f, near)
    }
    grain(300, 220)
}

private fun DrawScope.mapDrawing(p: Inks) {
    val paper = p.mix(0xFFF5E6BC, 0xFFC6BC90)
    val shore = p.mix(0xFFCCCF98, 0xFF839471)
    val forest = p.mix(0xFF96B083, 0xFF557960)
    val pine = p.mix(0xFF416D55, 0xFF214942)
    val dark = p.mix(0xFF254D43, 0xFF0B3634)
    val hill = p.mix(0xFF6F9267, 0xFF446957)
    val land = p.mix(0xFFEAE0AE, 0xFF92A37E)
    val beach = p.mix(0xFFFFF4CF, 0xFFD8CCA7)
    val waves = p.mix(0xFFE9F4DD, 0xFF95C2BE)
    val rock = p.mix(0xFFA16A45, 0xFF795E4E)
    val amber = p.mix(0xFFECB971, 0xFFC29A68)
    wash(600, 294, p.mix(0xFF509E9E, 0xFF316067), p.mix(0xFF87C6BF, 0xFF346D78), p.mix(0xFF63AAA9, 0xFF21536B))
    val coast = PathParser().parsePathString(
        "M-34 -38 L605 -37 535 6 Q508 20 523 36 L548 63 540 91 502 103 484 93 463 97 Q414 96 406 138 L409 158 426 175 414 197 393 201 373 220 342 211 325 225 Q308 244 275 241 C188 238 230 298 111 326 L-34 329 Z"
    ).toPath()
    drawPath(coast, waves.copy(alpha = .42f), style = Stroke(57f, join = StrokeJoin.Round))
    drawPath(coast, waves.copy(alpha = .55f), style = Stroke(72f, join = StrokeJoin.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.8f, 8f))))
    drawPath(coast, waves, style = Stroke(15f, join = StrokeJoin.Round))
    drawPath(coast, beach)
    clipPath(coast) {
        drawRect(land, size = Size(600f, 294f))
        drawPath(coast, beach, style = Stroke(30f))
        ink(shore, "M-10 -10 L562 -10 Q479 30 493 66 Q446 53 405 109 Q368 147 388 184 Q315 171 285 207 Q258 228 237 221 Q165 232 155 302 L-8 301 Z")
        ink(forest, "M-10 -10 L501 -10 Q449 8 423 44 Q405 72 331 93 C303 108 331 143 296 154 Q256 175 228 141 Q153 102 135 172 Q130 219 83 195 Q46 177 31 227 Q19 264 -10 260 Z")
        ink(forest, "M99 294 Q94 271 131 253 Q154 232 179 226 L186 251 136 304 Z M203 202 C211 170 235 183 255 196 Q281 219 235 221 Q207 224 203 202 Z")
        for (i in 0..12) {
            translate(-14f * i, -14f * i) {
                drawPath(coast, dark.copy(alpha = .18f), style = Stroke(1.2f, join = StrokeJoin.Round))
            }
        }
        for (i in 0..6) {
            drawOval(pine.copy(alpha = .26f), Offset(52f + i * 14, -49f + i * 12),
                Size(256f - i * 28, 174f - i * 23), style = Stroke(1.4f))
        }
        ink(hill, "M57 91 L107 35 131 61 182 8 210 44 223 29 266 83 214 62 197 75 151 66 115 90 88 83 Z")
        ink(paper, "M57 91 L107 35 96 66 102 64 86 84 Z M115 85 L182 8 157 53 165 49 151 67 Z M175 39 L182 8 191 47 186 41 184 61 Z M201 57 L223 29 218 49 Z")
        ink(pine, "M57 91 L107 35 131 61 182 8 210 44 223 29 266 83 M119 58 L112 60 104 81 M180 68 L175 46 M231 52 L240 71", 2f)
        // The separate headlands have ochre cliff faces along their seaward edges.
        ink(rock, "M313 225 L337 194 359 206 392 173 415 159 430 177 428 225 Z M431 105 L472 79 508 88 519 68 536 58 553 48 555 105 Z")
        ink(amber, "M319 220 L337 194 342 197 334 216 Z M371 209 L393 172 405 167 386 199 395 190 381 210 Z M476 95 L487 81 499 84 492 97 Z M502 103 L520 76 539 65 524 97 Z")
        ink(hill, "M305 224 Q312 187 343 187 L362 198 382 179 384 155 402 148 410 164 389 180 364 208 336 199 Z M447 93 L466 68 511 72 529 48 541 56 519 79 506 92 473 84 Z")
        val groups = listOf(
            Triple(19, 112, 4), Triple(74, 133, 4), Triple(155, 109, 3), Triple(244, 90, 3),
            Triple(305, 26, 5), Triple(384, 32, 3), Triple(320, 98, 2), Triple(216, 197, 2),
            Triple(108, 270, 3), Triple(15, 269, 2), Triple(462, 36, 2), Triple(311, 201, 2)
        )
        for ((x, y, count) in groups) {
            flora(x, x + count * 13, { y + 8f + sin(it / 12f) * 6f }, 13, 23, 41, pine)
            flora(x + 8, x + count * 13, { y + 23f + sin(it / 13f) * 5f }, 15, 24, 40, dark)
        }
    }
    ink(waves, "M210 290 C258 234 290 278 336 240 M445 204 Q467 192 435 149 M451 131 Q476 108 507 124 T572 91", 2.1f)
    for ((x, y) in listOf(526f to 158f, 452f to 242f, 274f to 281f, 552f to 213f)) {
        translate(x, y) {
            ink(waves, "M0 0 Q7 8 15 0 Q22 8 30 0 Q37 8 45 0 M8 12 Q15 20 23 12 Q30 20 37 12", 2.5f)
        }
    }
    ink(rock, "M363 249 L374 231 398 229 390 245 Z M546 107 L561 87 579 101 574 113 Z")
    ink(amber, "M366 243 L374 231 385 230 375 242 Z M555 100 L561 88 564 101 Z")
    ink(waves, "M356 251 L390 249 401 243 M548 112 L572 118", 2f)
    // A small compass rose is printed in the lower right of the plate.
    translate(550f, 252f) {
        drawCircle(beach, 27f, Offset.Zero)
        drawCircle(dark, 23f, Offset.Zero, style = Stroke(1.2f))
        ink(dark, "M0 -34 L6 -6 22 0 6 5 0 25 -5 5 -22 0 -5 -6 Z")
        ink(Color(0xFFC44523), "M0 -34 L6 -6 0 0 -5 -6 Z")
        ink(beach, "M-18 0 L0 0 0 17 -4 4 Z M0 0 L0 -23 4 -5 Z")
    }
    grain(600, 294)
    val trail = PathParser().parsePathString(
        "M68 235 C80 206 133 227 137 197 C142 158 177 176 197 146 C216 119 240 143 261 165 C288 192 321 135 359 172 C388 139 342 110 394 91 C416 82 402 49 440 54 Q465 62 497 65"
    ).toPath()
    drawPath(trail, Color(0xFFFFF9DA), style = Stroke(10.8f, cap = StrokeCap.Round))
    drawPath(trail, Color(0xFFBB3C18), style = Stroke(6f, cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))))
}
