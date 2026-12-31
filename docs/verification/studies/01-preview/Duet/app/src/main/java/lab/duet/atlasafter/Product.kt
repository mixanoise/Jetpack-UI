package lab.duet.atlasafter

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import kotlin.random.Random

private data class Ink(
    val paper: Color, val type: Color, val note: Color, val rule: Color,
    val pine: Color, val onPine: Color, val vermilion: Color, val onRed: Color,
    val wash: Color, val night: Boolean
)

private val day = Ink(
    Color(0xFFFBF6E9), Color(0xFF163D35), Color(0xFF4D6259), Color(0xFFB7B9A3),
    Color(0xFF195143), Color(0xFFFFF9E9), Color(0xFFAC4229), Color(0xFFFFF9E9),
    Color(0xFFC8DBC3), false
)
private val dusk = Ink(
    Color(0xFF122826), Color(0xFFFFF3D9), Color(0xFFBDCDC1), Color(0xFF49655D),
    Color(0xFFB0D9BD), Color(0xFF102F29), Color(0xFFFFA779), Color(0xFF3B1E13),
    Color(0xFF29544D), true
)
private val LocalInk = staticCompositionLocalOf { day }
private val ink: Ink @Composable get() = LocalInk.current
private val gutter = 22.dp
private val edge = RoundedCornerShape(6.dp)
private fun face(size: Int, height: Int, weight: FontWeight = FontWeight.Normal,
                 serif: Boolean = false, tracking: Float = 0f) = TextStyle(
    fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
    fontWeight = weight, fontSize = size.sp, lineHeight = height.sp,
    letterSpacing = tracking.sp
)
private val cover = face(52, 55, FontWeight.Bold, true, -1.6f)
private val route = face(35, 42, FontWeight.Bold, true, -0.9f)
private val section = face(25, 32, FontWeight.Bold, true, -0.45f)
private val caption = face(21, 27, FontWeight.Bold, true, -0.3f)
private val body = face(17, 23, FontWeight.Medium)
private val action = face(18, 24, FontWeight.Bold)
private val meta = face(15, 21)
private val small = face(14, 19, FontWeight.Medium)
private val caps = face(13, 18, FontWeight.Bold, tracking = 1.8f)

@Composable
private fun Label(id: Int, font: TextStyle, modifier: Modifier = Modifier,
                  color: Color = ink.type, title: Boolean = false) {
    BasicText(stringResource(id), modifier.then(if (title) Modifier.semantics { heading() } else Modifier),
        style = font.copy(color = color))
}

@Composable
private fun Rule(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(1.dp).background(ink.rule))
}

@Composable
private fun Modifier.press(label: Int, onClick: () -> Unit): Modifier {
    val events = remember { MutableInteractionSource() }
    val down by events.collectIsPressedAsState()
    val focused by events.collectIsFocusedAsState()
    val color = ink.vermilion
    return drawWithContent {
        drawContent()
        if (down) drawRect(color.copy(alpha = .12f))
        if (focused) drawRect(color, style = Stroke(4.dp.toPx()))
    }.clickable(
        interactionSource = events, indication = null, role = Role.Button,
        onClickLabel = stringResource(label), onClick = onClick
    )
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(initialActive) }
    val collectionScroll = rememberScrollState()
    val back = { detail = false }
    BackHandler(enabled = detail, onBack = back)
    CompositionLocalProvider(LocalInk provides if (dark) dusk else day) {
        Box(modifier.fillMaxSize().background(ink.paper), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = 570.dp).fillMaxSize()) {
                val width = maxWidth
                val readable = width.value / LocalDensity.current.fontScale
                val narrow = readable < 386f
                if (detail) {
                    val inline = maxHeight < 410.dp || readable < 260f
                    Column(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                            Masthead(back)
                            val depth = (width * .39f).coerceIn(136.dp, 192.dp)
                            Box(Modifier.fillMaxWidth()) {
                                ViewOfCape(depth, true,
                                    Modifier.matchParentSize())
                                Column(Modifier.padding(top = 12.dp)) {
                                    Place(saved, narrow, true)
                                    Spacer(Modifier.height(depth + 8.dp))
                                }
                            }
                            Facts(narrow)
                            Column(Modifier.padding(horizontal = gutter)) {
                                Row(Modifier.padding(top = 16.dp, bottom = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Label(R.string.atlasafter_atlas_profile, section, Modifier.weight(1f), title = true)
                                    Label(R.string.atlasafter_atlas_schema, small, color = ink.note)
                                }
                                Profile(readable < 340f)
                                Label(R.string.atlasafter_atlas_points, section,
                                    Modifier.padding(top = 14.dp, bottom = 5.dp), title = true)
                                Stop(Mark.Camp, R.string.atlasafter_atlas_start, R.string.atlasafter_atlas_start_at)
                                Stop(Mark.Forest, R.string.atlasafter_atlas_forest, R.string.atlasafter_atlas_forest_at)
                                Stop(Mark.Arch, R.string.atlasafter_atlas_arch, R.string.atlasafter_atlas_arch_at)
                                Stop(Mark.Flag, R.string.atlasafter_atlas_end, R.string.atlasafter_atlas_total)
                                Spacer(Modifier.height(10.dp))
                            }
                            if (inline) Save(saved) { saved = !saved }
                        }
                        if (!inline) Save(saved) { saved = !saved }
                    }
                } else {
                    Collection(width, readable, narrow, collectionScroll, saved) { detail = true }
                }
            }
        }
    }
}

@Composable
private fun Masthead(back: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = gutter)
        .heightIn(min = if (back == null) 66.dp else 55.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (back == null) {
            MarkArt(Mark.Brand, 42.dp)
            Label(R.string.atlasafter_atlas_brand, face(29, 36, FontWeight.Bold, true, -.8f),
                Modifier.weight(1.1f).padding(start = 8.dp))
            Label(R.string.atlasafter_atlas_subtitle, caps.copy(textAlign = TextAlign.End),
                Modifier.weight(1f), ink.note)
        } else {
            Row(Modifier.weight(1f).testTag("back").press(R.string.atlasafter_atlas_back, back)
                .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                MarkArt(Mark.Back, 24.dp)
                Label(R.string.atlasafter_atlas_weekend, body, Modifier.padding(start = 12.dp))
            }
            MarkArt(Mark.Brand, 36.dp)
        }
    }
    Rule(Modifier.padding(horizontal = gutter))
}

@Composable
private fun Collection(width: Dp, readable: Float, narrow: Boolean,
                       scroll: ScrollState, saved: Boolean, open: () -> Unit) {
    val depth = (width * .55f).coerceIn(178.dp, 275.dp)
    Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
        Masthead()
        Column(Modifier.fillMaxWidth().testTag("open").press(R.string.atlasafter_atlas_open, open)) {
            Box(Modifier.fillMaxWidth()) {
                ViewOfCape(depth, false, Modifier.matchParentSize())
                Column(Modifier.fillMaxWidth()) {
                    Label(R.string.atlasafter_atlas_cover,
                        if (readable >= 435f) cover else face(40, 44, FontWeight.Bold, true, -1f),
                        Modifier.padding(start = gutter, end = if (readable > 365) width * .31f else gutter,
                            top = 19.dp, bottom = 6.dp), title = true)
                    Spacer(Modifier.height(depth))
                }
            }
            Box(Modifier.fillMaxWidth()
                .background(if (saved) ink.wash.copy(alpha = .5f) else ink.paper)
                .padding(top = 16.dp, bottom = 15.dp)) {
                Place(saved, narrow, false)
            }
            Rule(Modifier.padding(horizontal = gutter))
            Facts(narrow)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
            Label(R.string.atlasafter_atlas_more, section,
                Modifier.padding(top = 19.dp, bottom = 13.dp), title = true)
            if (readable < 304f) {
                CompanionPrint(false, Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                CompanionPrint(true, Modifier.fillMaxWidth())
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CompanionPrint(false, Modifier.weight(1f))
                    CompanionPrint(true, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Place(saved: Boolean, narrow: Boolean, detail: Boolean) {
    Row(Modifier.fillMaxWidth().padding(horizontal = gutter),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(Modifier.heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                MarkArt(Mark.Pin, 17.dp, ink.vermilion)
                Label(R.string.atlasafter_atlas_island, caps, Modifier.padding(start = 5.dp), ink.vermilion)
                if (saved && !detail && !narrow) Confirmation()
            }
            Label(R.string.atlasafter_atlas_feature,
                if (detail && !narrow) face(40, 47, FontWeight.Bold, true, -1f)
                else if (narrow) face(30, 37, FontWeight.Bold, true, -.7f) else route,
                Modifier.padding(top = 3.dp), title = detail)
            if (saved && !detail && narrow) Confirmation()
        }
        if (!detail) {
            Box(Modifier.size(50.dp).background(ink.pine, CircleShape),
                contentAlignment = Alignment.Center) {
                MarkArt(Mark.Go, 27.dp, ink.onPine)
            }
        } else if (saved && !narrow) {
            Box(Modifier.size(34.dp).background(ink.vermilion, CircleShape),
                contentAlignment = Alignment.Center) {
                MarkArt(Mark.Tick, 22.dp, ink.onRed)
            }
        }
    }
}

@Composable
private fun Confirmation() {
    Row(Modifier.padding(start = 8.dp).background(ink.vermilion, RoundedCornerShape(3.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        MarkArt(Mark.Tick, 16.dp, ink.onRed)
        Label(R.string.atlasafter_atlas_saved, small, Modifier.padding(start = 5.dp), ink.onRed)
    }
}

@Composable
private fun CompanionPrint(beacon: Boolean, modifier: Modifier) {
    val night = ink.night
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.72f).clipToBounds().grain(700)) {
            withTransform({ scale(size.width / 200f, size.height / 116f, Offset.Zero) }) {
                paintMiniature(beacon, night)
            }
        }
        Label(if (beacon) R.string.atlasafter_atlas_beacon else R.string.atlasafter_atlas_bay,
            caption, Modifier.padding(top = 8.dp))
        Label(if (beacon) R.string.atlasafter_atlas_beacon_facts else R.string.atlasafter_atlas_bay_facts,
            meta, Modifier.padding(top = 2.dp), ink.note)
    }
}

@Composable
private fun Facts(narrow: Boolean) {
    Column(Modifier.padding(horizontal = gutter)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Fact(Mark.Trail, R.string.atlasafter_atlas_length, R.string.atlasafter_atlas_total, if (narrow) Modifier.weight(1f) else Modifier)
            Fact(Mark.Time, R.string.atlasafter_atlas_time, R.string.atlasafter_atlas_duration, if (narrow) Modifier.weight(1f) else Modifier)
            if (!narrow) {
                Fact(Mark.Peak, R.string.atlasafter_atlas_level, R.string.atlasafter_atlas_medium)
                Fact(Mark.Up, R.string.atlasafter_atlas_gain, R.string.atlasafter_atlas_ascent)
            }
        }
        if (narrow) {
            Row(Modifier.fillMaxWidth().padding(bottom = 15.dp)) {
                Fact(Mark.Peak, R.string.atlasafter_atlas_level, R.string.atlasafter_atlas_medium, Modifier.weight(1f))
                Fact(Mark.Up, R.string.atlasafter_atlas_gain, R.string.atlasafter_atlas_ascent, Modifier.weight(1f))
            }
        }
        Rule()
    }
}

@Composable
private fun Fact(which: Mark, name: Int, value: Int, modifier: Modifier = Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MarkArt(which, 18.dp, ink.note)
            Label(name, small, Modifier.padding(start = 5.dp), ink.note)
        }
        Label(value, body.copy(fontWeight = FontWeight.Bold), Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Stop(mark: Mark, name: Int, at: Int) {
    val rule = ink.rule
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cap = maxWidth * .57f
        Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
            .heightIn(min = 38.dp).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            MarkArt(mark, 23.dp, ink.vermilion)
            Label(name, body, Modifier.widthIn(max = cap).padding(start = 11.dp))
            Canvas(Modifier.weight(1f).padding(horizontal = 10.dp).height(6.dp)) {
                val step = 5.dp.toPx()
                repeat((size.width / step).toInt()) { i ->
                    drawCircle(rule, .9.dp.toPx(), Offset(step * i, size.height * .8f))
                }
            }
            Label(at, body, color = ink.pine)
        }
    }
}

@Composable
private fun Save(saved: Boolean, onSave: () -> Unit) {
    val foreground = if (saved) ink.onRed else ink.onPine
    Column(Modifier.fillMaxWidth()) {
        Rule()
        Row(Modifier.fillMaxWidth().padding(horizontal = gutter, vertical = 14.dp)
            .background(if (saved) ink.vermilion else ink.pine, edge)
            .testTag("action").semantics { liveRegion = LiveRegionMode.Polite }
            .press(if (saved) R.string.atlasafter_atlas_unsave else R.string.atlasafter_atlas_save, onSave)
            .heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            MarkArt(if (saved) Mark.Tick else Mark.Bookmark, 23.dp, foreground)
            Label(if (saved) R.string.atlasafter_atlas_saved else R.string.atlasafter_atlas_save,
                action, Modifier.padding(start = 10.dp), foreground)
        }
    }
}

@Composable
private fun Profile(compact: Boolean) {
    val colors = ink
    val alt = stringResource(R.string.atlasafter_atlas_profile_alt)
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = alt },
        verticalAlignment = Alignment.Top) {
        val chartHeight = if (compact) 118.dp else 96.dp
        Column(Modifier.height(chartHeight).padding(end = 10.dp),
            horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.SpaceBetween) {
            Label(R.string.atlasafter_atlas_high, small, color = colors.note)
            Label(R.string.atlasafter_atlas_mid, small, color = colors.note)
            Label(R.string.atlasafter_atlas_zero, small, color = colors.note)
        }
        Column(Modifier.weight(1f)) {
            val pad = with(LocalDensity.current) { 9.sp.toDp() }
            Canvas(Modifier.fillMaxWidth().height(chartHeight).padding(vertical = pad, horizontal = 4.dp)) {
                val w = size.width
                val h = size.height
                fun point(km: Float, m: Int) = Offset(w * km / 8.4f, h * (1 - m / 300f))
                // Schematic only. The positive differences add up to the stated 320 m.
                val path = listOf(
                    point(0f,20), point(.42f,50), point(.69f,60), point(1.22f,124),
                    point(1.67f,140), point(1.91f,130), point(2.5f,217),
                    point(2.77f,222), point(3.2f,255), point(3.9f,195), point(4.3f,230),
                    point(4.69f,204), point(5.16f,116), point(5.43f,110), point(6.1f,45),
                    point(6.8f,75), point(7.46f,30), point(8f,40), point(8.4f,15)
                )
                val area = Path().apply {
                    moveTo(0f, h)
                    for (p in path) lineTo(p.x, p.y)
                    lineTo(w, h)
                    close()
                }
                drawPath(area, colors.wash)
                clipPath(area) {
                    val step = 6.dp.toPx()
                    repeat(((w+h)/step).toInt()+1) {
                        drawLine(colors.pine.copy(alpha = .13f), Offset(it*step, 0f),
                            Offset(it*step-h, h), .8.dp.toPx())
                    }
                }
                for (i in 0..2) {
                    drawLine(colors.rule, Offset(0f, i*h/2f), Offset(w, i*h/2f),
                        .8.dp.toPx(), pathEffect = if (i == 2) null else
                            PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
                }
                val ridge = Path().apply {
                    moveTo(0f, path.first().y)
                    for (p in path.drop(1)) lineTo(p.x, p.y)
                }
                drawPath(ridge, colors.pine, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
                for (p in listOf(path[0], path[8], path[14], path.last())) {
                    drawLine(colors.vermilion, p, Offset(p.x, h), 1.dp.toPx())
                    drawCircle(colors.paper, 6.dp.toPx(), p)
                    drawCircle(colors.vermilion, 4.dp.toPx(), p)
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                Label(R.string.atlasafter_atlas_start_at, small, color = colors.note)
                if (!compact && maxWidth.value / LocalDensity.current.fontScale > 248f) {
                    val centered = small.copy(textAlign = TextAlign.Center)
                    val span = maxWidth - 8.dp
                    val column = span * .20f
                    Label(R.string.atlasafter_atlas_forest_at, centered,
                        Modifier.padding(start = 4.dp + span * (3.2f/8.4f) - column/2).width(column),
                        colors.note)
                    Label(R.string.atlasafter_atlas_arch_at, centered,
                        Modifier.padding(start = 4.dp + span * (6.1f/8.4f) - column/2).width(column),
                        colors.note)
                }
                Label(R.string.atlasafter_atlas_total, small, Modifier.align(Alignment.TopEnd), colors.note)
            }
        }
    }
}

private enum class Mark { Brand, Back, Go, Tick, Pin, Trail, Time, Peak, Up, Camp, Forest, Arch, Flag, Bookmark }

@Composable
private fun MarkArt(mark: Mark, diameter: Dp, color: Color = ink.type) {
    val red = ink.vermilion
    Canvas(Modifier.size(diameter)) {
        withTransform({ scale(size.width/24f, size.height/24f, Offset.Zero) }) {
            val width = if (mark == Mark.Brand) 1.4f else 1.85f
            val pen = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun lines(vararg points: Int) {
                drawPath(outline(*points), color, style = pen)
            }
            fun ring(x: Int, y: Int, r: Float) =
                drawCircle(color, r, Offset(x.toFloat(), y.toFloat()), style = pen)
            when (mark) {
                Mark.Brand -> {
                    drawCircle(red, 3.1f, Offset(17.5f, 6f))
                    lines(1,16,9,4,16,16,1,16)
                    lines(13,11,16,10,22,16,15,16)
                    lines(6,9,9,10,11,8)
                    lines(4,19,13,19)
                    lines(16,19,20,19)
                    lines(8,22,17,22)
                }
                Mark.Back -> { lines(21,12,3,12); lines(11,4,3,12,11,20) }
                Mark.Go -> { lines(3,12,21,12); lines(13,4,21,12,13,20) }
                Mark.Tick -> lines(4,12,10,18,21,6)
                Mark.Pin -> {
                    ring(12,10,2.6f)
                    drawPath(Path().apply {
                        moveTo(12f,22f)
                        cubicTo(-14f,-4f,38f,-4f,12f,22f)
                    }, color, style = pen)
                }
                Mark.Time -> { ring(12,12,9.5f); lines(12,6,12,12,16,14) }
                Mark.Peak -> {
                    lines(2,19,10,5,18,19,2,19)
                    lines(13,10,16,7,23,19,18,19)
                    lines(7,11,10,12,13,10)
                }
                Mark.Up -> { lines(3,19,10,12,13,15,21,5); lines(14,5,21,5,21,12) }
                Mark.Trail -> {
                    ring(5,18,2.5f)
                    ring(19,6,2.5f)
                    drawPath(Path().apply {
                        moveTo(8f,18f)
                        lineTo(16f,18f)
                        cubicTo(21f,18f,21f,12f,16f,12f)
                        lineTo(8f,12f)
                        cubicTo(3f,12f,3f,6f,8f,6f)
                        lineTo(16f,6f)
                    }, color, style = pen)
                }
                Mark.Camp -> {
                    lines(10,3,22,20,2,20,14,3)
                    lines(8,20,12,13,16,20)
                }
                Mark.Forest -> {
                    lines(8,21,8,18,2,18,6,12,3,12,8,4,13,12,10,12,14,18,8,18)
                    lines(13,8,17,2,22,11,19,11,23,18,17,18,17,21)
                }
                Mark.Arch -> {
                    drawPath(Path().apply {
                        moveTo(2f,19f); lineTo(4f,7f); lineTo(12f,4f)
                        lineTo(18f,6f); lineTo(22f,19f); lineTo(16f,19f)
                        cubicTo(16f,7f,8f,7f,8f,19f); close()
                    }, color, style = pen)
                }
                Mark.Flag -> { lines(5,21,5,3,20,8,5,13); lines(2,21,10,21) }
                Mark.Bookmark -> lines(5,3,19,3,19,22,12,17,5,22,5,3)
            }
        }
    }
}

private fun outline(vararg points: Int) = Path().apply {
    moveTo(points[0].toFloat(), points[1].toFloat())
    for (i in 2 until points.size step 2) lineTo(points[i].toFloat(), points[i+1].toFloat())
}
private fun DrawScope.cut(c: Color, vararg p: Int) = drawPath(outline(*p), c)
private fun DrawScope.strip(c: Color, x: Int, y: Int, length: Int, height: Int = 1) =
    drawRect(c, Offset(x.toFloat(), y.toFloat()), Size(length.toFloat(), height.toFloat()))

private fun Modifier.grain(count: Int) = drawWithCache {
    val seed = Random(41)
    fun dust() = List(count) { Offset(seed.nextFloat()*size.width, seed.nextFloat()*size.height) }
    val glints = dust()
    val flecks = dust()
    onDrawWithContent {
        drawContent()
        drawPoints(glints, PointMode.Points, Color.White.copy(alpha = .16f), .78.dp.toPx())
        drawPoints(flecks, PointMode.Points, Color.Black.copy(alpha = .1f), .62.dp.toPx())
    }
}

@Composable
private fun ViewOfCape(height: Dp, detail: Boolean, modifier: Modifier) {
    val colors = ink
    Canvas(modifier.clipToBounds().grain(4500)) {
        val h = height.toPx()
        drawRect(Brush.verticalGradient(
            listOf(colors.paper, if (colors.night) Color(0xFF51646B) else Color(0xFFF6CC98)),
            startY = size.height - h * 1.28f, endY = size.height - .63f * h
        ))
        withTransform({
            translate(0f, size.height - h)
            scale(size.width/424f, h/228f, Offset.Zero)
        }) { paintCape(colors.night, detail) }
    }
}

private fun DrawScope.gull(c: Color, x: Int, y: Int, span: Int) {
    val w = span.toFloat()
    val a = x.toFloat()
    val b = y.toFloat()
    drawPath(Path().apply {
        moveTo(a - .53f*w, b-.17f*w)
        quadraticTo(a - .24f*w, b-.22f*w, a, b)
        quadraticTo(a + .16f*w, b-.35f*w, a + .49f*w, b-.38f*w)
        quadraticTo(a + .2f*w, b-.25f*w, a, b+.12f*w)
        quadraticTo(a - .26f*w, b-.13f*w, a - .53f*w, b-.17f*w)
    }, c)
}

private fun DrawScope.fir(c: Color, x: Int, base: Int, h: Int) {
    val y = base - h
    val b = (h * .19f).toInt().coerceAtLeast(1)
    val t = (h * .04f).toInt().coerceAtLeast(1)
    strip(c, x-t/2, y+h/4, t, h*3/4)
    cut(c, x,y, x+b*2/3,y+h*4/10, x+b/4,y+h/3, x+b,y+h*6/10,
        x+b/3,y+h/2, x+b*6/5,y+h*8/10, x,y+h*7/10,
        x-b,y+h*8/10, x-b/3,y+h/2, x-b,y+h*6/10, x-b/3,y+h/3, x-b/2,y+h*4/10)
}

// Unscaled coordinates keep the outlines and their engraved details in register.
private fun DrawScope.paintCape(night: Boolean, detail: Boolean) {
    val seed = Random(8)
    fun pigment(sun: Long, moon: Long) = Color(if (night) moon else sun)
    val light = pigment(0xFFFFF5D9, 0xFFB7D3CD)
    val vapour = pigment(0xFFFFEAC7, 0xFF738485)
    val glow = pigment(0xFFE9864F, 0xFFFFD5A2)
    val foam = pigment(0xFFE6F0D8, 0xFF9BC6BF)
    val sea = pigment(0xFF66B3AD, 0xFF336866)
    val deep = pigment(0xFF1C6869, 0xFF123739)
    val ripple = pigment(0xFF8BD2C3, 0xFF478D8B)
    val distant = pigment(0xFFB0B99E, 0xFF586F76)
    val mist = pigment(0xFF739B91, 0xFF34565D)
    val spruce = pigment(0xFF20534A, 0xFF153B3D)
    val top = pigment(0xFF55764E, 0xFF316058)
    val moss = pigment(0xFF90A258, 0xFF648468)
    val lichen = pigment(0xFFD1C36E, 0xFF9BA571)
    val sand = pigment(0xFFF2C789, 0xFFD18564)
    val umber = pigment(0xFFBE8054, 0xFF965D4C)
    val clay = pigment(0xFF98583D, 0xFF5F4241)
    val shadow = pigment(0xFF455B50, 0xFF343D46)
    val dark = pigment(0xFF103F3E, 0xFF0C292C)
    val black = pigment(0xFF0C322F, 0xFF081E21)
    val birds = pigment(0xFF214F48, 0xFFEBE9CB)
    val cx = if (detail) 330 else 338
    val cy = if (detail) 28 else -26
    val radius = if (detail) 33f else 43f
    val disk = Offset(cx.toFloat(), cy.toFloat())
    if (night) {
        drawCircle(glow.copy(alpha = .06f), radius+15f, disk)
        drawCircle(glow.copy(alpha = .09f), radius+7f, disk)
        repeat(42) {
            val x = seed.nextInt(253, 424)
            val y = seed.nextInt(-82, 48)
            drawCircle(light, seed.nextFloat()*.8f+.3f, Offset(x.toFloat(), y.toFloat()))
        }
    }
    drawCircle(glow, radius, disk)
    if (!night) {
        for (i in 1..7) {
            val dy = (radius*i/8f).toInt()
            val dx = kotlin.math.sqrt(radius*radius - dy*dy).toInt()
            strip(vapour.copy(alpha=.33f), cx-dx, cy+dy, dx*2, if (i < 4) 1 else 2)
        }
    }
    cut(vapour, 350,cy+10, 375,cy+6, 386,cy, 401,cy+1, 425,cy-10, 425,cy+12)
    strip(vapour, 297, cy+10, 117, 2)
    strip(light, 362, cy+15, 42)
    strip(vapour, 260, cy+24, 75, 2)
    strip(vapour, 227, cy+29, 65)
    strip(light, 301, cy+29, 50)
    if (!detail) {
        cut(vapour, 203,27, 237,23, 245,19, 265,22, 285,28)
        strip(light, 264, 31, 54, 2)
        strip(light, 177, 29, 49)
        gull(birds, 249, -11, 21)
        gull(birds, 275, -22, 12)
        gull(birds, 286, -6, 9)
    } else {
        gull(birds, 253, 19, 17)
        gull(birds, 273, 7, 11)
        gull(birds, 288, 23, 10)
    }

    cut(distant, 118,98, 156,81, 164,80, 185,75, 204,85, 223,74, 260,76,
        279,81, 303,77, 328,65, 339,66, 349,60, 359,61, 392,44, 403,49, 426,38, 426,100)
    cut(mist, 239,99, 281,93, 297,88, 323,89, 339,81, 355,79, 365,71, 385,68,
        408,56, 426,57, 426,99)
    cut(spruce, 354,99, 367,94, 377,94, 379,90, 398,88, 407,82, 424,77, 425,100)
    for (i in 389..424 step 2) fir(spruce,i,92-(i-389)/3,seed.nextInt(4,10))

    drawRect(Brush.verticalGradient(listOf(sea, deep), 99f, 230f),
        topLeft = Offset(0f,98f), size = Size(425f,132f))
    strip(light, 269, 98, 86)
    strip(foam, 352, 101, 60)
    repeat(270) {
        val y = seed.nextInt(99,228)
        val x = seed.nextInt(0,424)
        val length = seed.nextInt(2, (y-70)/3+4)
        val tone = if (it % 3 == 0) ripple else if (it%2 == 0) deep else foam
        strip(tone.copy(alpha = .57f), x, y, length, if (y > 156 && it%3 == 0) 2 else 1)
    }
    repeat(48) {
        val k = seed.nextInt(0,94)
        val x = cx+seed.nextInt(-25-k/6,18+k/6)
        strip(if (it%3 == 0) sand else light, x, 99+k, seed.nextInt(2,26))
    }
    // Dark reflections break up into stepping bands offshore.
    cut(deep, 54,131, 155,124, 178,132, 205,130, 228,119, 294,148, 273,151, 316,156,
        289,161, 244,164, 189,171, 213,178, 183,179, 79,197)
    cut(spruce, 78,134, 221,142, 243,135, 286,151, 226,151, 192,160, 106,163)
    cut(foam, 105,143, 162,140, 179,142, 223,139, 228,136, 263,136, 290,141, 278,142,
        305,145, 258,143, 233,146, 213,144, 145,147)
    // Open silhouette of the rock bridge. Sky, sea and hills remain visible through it.
    val bridge = outline(
        -1,32, 28,31, 66,20, 95,18, 120,23, 133,33, 161,41, 180,44,
        204,39, 217,40, 229,46, 237,58, 241,59, 247,74, 254,78, 260,93,
        262,107, 269,117, 267,126, 281,138, 262,143, 218,141, 207,134,
        211,118, 208,103, 201,90, 192,84, 181,82, 171,84, 163,91, 155,107,
        152,127, 160,138, 170,146, 151,153, 108,152, 91,166, -1,192
    )
    drawPath(bridge, shadow)
    clipPath(bridge) {
        cut(clay, -1,16, 259,27, 284,144, 246,137, 228,106, 225,95, 194,80,
            173,70, 162,76, 132,121, 113,144, 75,146, 65,119, -1,137)
        cut(umber, 46,30, 98,18, 162,43, 139,65, 126,95, 125,78, 102,118, 118,81,
            82,102, 92,83, 13,124)
        cut(sand, 34,35, 125,25, 148,42, 126,61, 130,48, 104,74, 115,54, 71,89,
            95,53, 79,59, 51,93, 63,67, 12,97)
        cut(shadow, 79,131, 118,91, 105,117, 126,91, 135,108, 128,134, 96,158)
        cut(umber, 124,36, 222,33, 252,59, 274,133, 246,121, 227,83, 235,90,
            211,64, 192,65, 165,58, 143,78)
        cut(sand, 152,54, 198,41, 234,43, 243,65, 220,49, 232,69, 214,57, 210,59,
            196,53, 167,59)
        cut(sand, 236,62, 279,94, 279,133, 263,119, 252,86, 255,104, 245,91)
        cut(dark, 151,143, 134,133, 136,115, 144,112, 142,102, 158,80, 172,71,
            183,72, 208,83, 224,111, 218,107, 228,132, 219,127, 221,139, 197,143,
            179,98)
        cut(shadow, 224,87, 235,95, 243,115, 253,121, 259,139, 245,130, 235,116)
        cut(light, 103,40, 90,65, 102,52, 96,55)
        // Broken parallel cuts follow the slope on each face.
        repeat(320) {
            val y = seed.nextInt(26,158)
            val x = seed.nextInt(2,274)
            val d = seed.nextInt(3,17)
            val dx = if (x<155) -d*.55f else if (x<220) d*1.55f else d*.36f
            val tone = when (it%5) {
                0 -> light
                1,2 -> dark
                else -> sand
            }
            drawLine(tone.copy(alpha=if (it%3 == 0) .47f else .29f),
                Offset(x.toFloat(), y.toFloat()), Offset(x+dx, y+d.toFloat()),
                if (it%7 == 0) 1.4f else .72f)
        }
        cut(dark, 6,158, 99,125, 85,145, 126,128, 119,135, 153,128, 172,148, 90,183)
        cut(spruce, -1,126, 67,89, 49,128, 108,115, 91,133, 30,170)
        cut(black, 202,135, 233,121, 244,140, 264,131, 281,139, 217,150)
    }
    // Three overprinted forest ridges, scattered trees and yellow grass on the skyline.
    val crest = listOf(0 to 34, 35 to 31, 69 to 21, 93 to 17, 114 to 23, 137 to 35,
        171 to 43, 190 to 42, 208 to 37, 222 to 41, 239 to 58)
    for (i in 1 until crest.size) {
        val (a,b) = crest[i-1]
        val (c,d) = crest[i]
        for (x in a until c step 2) {
            val y = b+(x-a)*(d-b)/(c-a)
            val h = if (x<166) seed.nextInt(11,26) else seed.nextInt(6,14)
            fir(top, x, y+3, h)
            fir(spruce, x+1, y+5, h*3/4)
        }
    }
    cut(top, -1,23, 32,23, 71,15, 96,13, 151,34, 172,39, 214,33,
        227,42, 241,58, 217,49, 194,49, 161,56, 131,41, 114,46, 95,38, 60,51, 0,55)
    cut(moss, -1,40, 72,22, 104,23, 146,41, 112,31, 131,40, 116,38, 108,42,
        89,35, 68,47, 69,41, 43,55, 0,69)
    cut(lichen, 137,41, 171,44, 216,38, 233,52, 205,43, 195,48, 180,47, 159,54)
    cut(spruce, 0,34, 77,25, 59,36, 86,31, 44,53, 49,47, 0,77)
    for (x in 1..123 step 5) fir(spruce, x, 38-x/8, seed.nextInt(7,23))
    repeat(110) {
        val x = seed.nextInt(0,225)
        val y = if (x<109) 44-x/5 else if (x<170) 23+(x-109)*2/5 else 47-(x-170)/8
        strip(if (it%2==0) lichen else spruce, x, y+seed.nextInt(-4,9), seed.nextInt(1,6))
    }
    // Outlying sea stack, with its sunlit edge.
    strip(foam, 283, 133, 69, 2)
    cut(dark, 285,133, 295,123, 297,108, 304,97, 311,96, 317,108, 320,125, 329,132)
    cut(umber, 300,113, 306,97, 312,96, 317,115, 317,126, 307,113, 302,123)
    cut(sand, 309,98, 314,99, 319,119, 311,109)
    cut(shadow, 335,129, 344,121, 352,129)
    cut(foam, 116,154, 157,150, 175,142, 187,147, 185,149, 168,150, 147,156)
    strip(foam, 192, 148, 38, 2)
    strip(ripple, 167, 152, 61)
    strip(foam, 233, 147, 46, 2)
    cut(ripple, 277,169, 355,157, 344,162, 394,151, 425,151, 425,165, 372,162,
        325,169, 294,168)
    cut(foam, 59,176, 117,165, 163,163, 140,167, 205,164, 187,169, 136,171,
        121,176, 101,175, 137,181, 124,185)
    cut(ripple, 128,191, 209,186, 201,182, 275,180, 285,183, 262,186, 218,185,
        222,190, 175,194)
    cut(foam, 217,212, 246,206, 271,207, 266,204, 323,201, 311,204, 365,202,
        331,207, 278,208, 299,212, 262,210)
    cut(spruce, 354,187, 365,177, 383,173, 391,181, 409,184, 400,188)
    cut(umber, 366,178, 384,173, 388,178)
    strip(foam, 339, 188, 65, 2)
    strip(foam, 371, 192, 41)
    strip(ripple, 320, 194, 47)

    // Cliff-edge foreground: cedars, grasses and wildflowers.
    cut(black, -1,94, 16,111, 42,114, 67,154, 79,166, 119,183, 121,193,
        146,192, 173,209, 211,214, 230,229, -1,229)
    cut(top, 0,151, 42,160, 105,179, 65,178, 112,202, 148,209, 166,227, 0,227)
    for (x in 0..81 step 5) {
        fir(if (x%3 == 0) spruce else dark, x,160+x/4,seed.nextInt(30,66))
    }
    fir(black, 10,169,127)
    fir(black, 42,182,111)
    fir(black, 64,176,79)
    cut(dark, 0,169, 61,162, 111,191, 131,211, 159,220, 202,228, 0,228)
    repeat(85) {
        val x = seed.nextInt(2,175)
        val y = seed.nextInt(183,236)+x/6
        val high = seed.nextInt(7,26)
        val lean = seed.nextInt(-9,13)
        val tone = when (it%4) { 0 -> moss; 1 -> top; else -> black }
        cut(tone,x,y,x+lean,y-high,x+3,y)
        if (it%4 == 0) {
            val petals = if (it%3==0) glow else lichen
            drawCircle(petals, 2.1f, Offset((x+lean).toFloat(),(y-high).toFloat()))
            drawCircle(petals, 1.55f, Offset(x+lean+3f,y-high+1f))
        }
    }
}

private fun DrawScope.paintMiniature(beacon: Boolean, night: Boolean) {
    val r = Random(if (beacon) 72 else 15)
    val ink = if (night) Color(0xFF0C2229) else Color(0xFF123C42)
    val bright = if (night) Color(0xFFBDD6CD) else Color(0xFFFFF1CE)
    val sea = if (night) Color(0xFF286064) else if (beacon) Color(0xFF578C99) else Color(0xFF45918B)
    val hill = if (night) Color(0xFF284F4E) else Color(0xFF42756A)
    val sky = if (night) Color(0xFF283D50) else if (beacon) Color(0xFF96C6CC) else Color(0xFFFAD398)
    val rock = if (night) Color(0xFF684F4F) else Color(0xFFA56045)
    val sun = if (night) Color(0xFFFFD8A2) else if (beacon) bright else Color(0xFFE4773F)
    val cloud = bright.copy(alpha = .68f)
    val yellow = if (night) Color(0xFFC88A56) else Color(0xFFFFBD65)
    drawRect(Brush.verticalGradient(listOf(sky,
        if (night) Color(0xFF967475) else if (beacon) Color(0xFFF7D0AB) else bright),
        startY = 0f, endY = 70f), size = Size(201f,116f))
    drawCircle(sun, if (beacon) 15f else 19f, if (beacon) Offset(48f,34f) else Offset(148f,35f))
    cut(cloud, 2,31, 29,27, 46,31, 80,32, 71,33, 0,34)
    strip(cloud, 117,39,67,2)
    strip(cloud, 82,43,54)
    cut(hill.copy(alpha=.55f), 0,60, 30,52, 56,55, 80,47, 116,58, 136,57, 149,65,
        178,55, 200,54, 200,74, 0,74)
    strip(sea, 0,70,201,47)
    repeat(90) {
        val x = r.nextInt(0,200)
        val y = r.nextInt(70,116)
        strip(if (it%3==0) ink.copy(alpha=.28f) else cloud, x,y,r.nextInt(1,20))
    }
    if (beacon) {
        gull(ink,72,22,13)
        gull(ink,83,15,7)
        cut(hill, 0,50, 18,55, 24,61, 59,69, 0,70)
        cut(ink, 38,113, 59,101, 74,96, 86,81, 97,82, 104,69, 135,63, 166,83,
            188,111, 200,116, 38,116)
        cut(rock, 65,102, 106,72, 126,71, 113,78, 85,103, 96,86)
        cut(hill, 92,112, 124,85, 138,84, 154,104, 127,91, 135,104)
        // Keeper's house, tapering masonry, lantern and roof.
        strip(ink,91,58,55,18)
        strip(bright,94,59,41,13)
        cut(rock, 88,59, 99,52, 143,52, 150,59)
        for (i in 0..3) strip(ink,98+6*i,62,3,5)
        cut(ink, 113,77, 117,27, 138,27, 142,78)
        cut(bright, 115,75, 119,27, 132,27, 134,75)
        cut(rock, 117,38, 139,38, 140,47, 116,47)
        strip(ink,122,30,3,5)
        strip(ink,121,49,4,6)
        strip(ink,121,63,5,11)
        strip(ink,112,24,30,4)
        strip(ink,117,12,20,13)
        strip(yellow,119,14,15,9)
        strip(ink,126,13,2,11)
        strip(ink,127,2,1,10)
        cut(ink,113,13,127,6,141,13)
        strip(cloud,26,112,46,2)
        strip(cloud,155,108,30,2)
    } else {
        gull(ink,103,24,12)
        gull(ink,85,17,8)
        cut(hill, 0,22, 15,25, 35,20, 50,38, 59,36, 80,50, 100,55, 128,70, 0,77)
        cut(ink, 0,33, 26,48, 41,48, 50,62, 93,75, 59,89, 0,93)
        cut(rock, 0,54, 19,59, 37,53, 74,75, 57,80, 32,72, 12,74)
        cut(bright, 0,78, 57,78, 90,74, 78,78, 38,84, 24,91, 44,97, 86,105,
            134,106, 200,90, 200,116, 0,116)
        cut(cloud, 84,81, 57,86, 64,92, 99,98, 131,100, 95,100, 56,92, 51,87)
        cut(hill, 200,65, 174,72, 159,89, 145,97, 92,116, 200,116)
        cut(ink, 200,85, 166,98, 111,116, 200,116)
        for (x in 153..201 step 4) fir(ink,x,108-(x-154)/5,r.nextInt(18,55))
        for (x in 0..43 step 5) fir(ink,x,116,r.nextInt(15,32))
    }
}
