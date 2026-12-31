package lab.duet.pulseafter

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

private val Carbon = Color(0xFF101111)
private val Paper = Color(0xFFF6F5EF)
private val Signal = Color(0xFFFF592E)

private data class Inks(
    val page: Color,
    val type: Color,
    val secondary: Color,
    val rule: Color,
    val accent: Color
)

private val Night = Inks(Carbon, Paper, Color(0xFFB9BAB7), Color(0xFF474947), Signal)
private val Day = Inks(Paper, Carbon, Color(0xFF50514E), Color(0xFFC6C6BF), Color(0xFFB42907))
private val LocalInks = staticCompositionLocalOf { Day }

private object Type {
    val brand = TextStyle(
        fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Black,
        letterSpacing = (-0.045).em
    )
    val date = TextStyle(
        fontSize = 39.sp, lineHeight = 44.sp, fontWeight = FontWeight.Medium,
        letterSpacing = (-0.045).em
    )
    val title = TextStyle(fontWeight = FontWeight.Black, letterSpacing = (-0.055).em)
    val time = date.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
    val section = TextStyle(
        fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 0.06.em
    )
    val name = TextStyle(
        fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.025).em
    )
    val clock = TextStyle(
        fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum", letterSpacing = (-0.025).em
    )
    val label = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
    val meta = TextStyle(fontSize = 17.sp, lineHeight = 23.sp)
    val prose = TextStyle(fontSize = 19.sp, lineHeight = 27.sp, letterSpacing = (-0.01).em)
}

@Composable
private fun Copy(
    id: Int,
    style: TextStyle,
    modifier: Modifier = Modifier,
    ink: Color = LocalInks.current.type
) {
    BasicText(stringResource(id), modifier = modifier, style = style.copy(color = ink))
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var planned by rememberSaveable { mutableStateOf(initialActive) }
    val lineupScroll = rememberScrollState()
    val close = { detail = false }
    BackHandler(enabled = detail, onBack = close)

    val inks = if (dark) Night else Day
    CompositionLocalProvider(LocalInks provides inks) {
        Box(
            modifier.fillMaxSize().background(inks.page),
            contentAlignment = Alignment.TopCenter
        ) {
            BoxWithConstraints(Modifier.widthIn(max = 540.dp).fillMaxSize()) {
                val gutter = if (maxWidth < 370.dp) 16.dp else 20.dp
                val width = maxWidth - gutter * 2
                val readable = width / LocalDensity.current.fontScale
                val grid = Grid(width, readable)
                val scroll = if (detail) rememberScrollState() else lineupScroll
                Sheet(grid, maxHeight, gutter, scroll) {
                    if (detail) {
                        SetPage(grid, planned, close) { planned = !planned }
                    } else {
                        Lineup(grid, planned) { detail = true }
                    }
                }
            }
        }
    }
}

private data class Grid(val width: Dp, val readable: Dp) {
    val stacked get() = readable < 328.dp
    val largeText get() = readable < 278.dp
}

@Composable
private fun Sheet(
    grid: Grid,
    height: Dp,
    gutter: Dp,
    scroll: ScrollState,
    content: @Composable () -> Unit
) {
    // A short page places its final group at the foot of the sheet. Longer pages scroll whole.
    Column(
        Modifier.fillMaxWidth().verticalScroll(scroll)
            .heightIn(min = height).padding(horizontal = gutter)
            .padding(bottom = if (grid.stacked) 16.dp else 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) { content() }
}

@Composable
private fun Lineup(grid: Grid, planned: Boolean, open: () -> Unit) {
    val inks = LocalInks.current
    Column {
        Masthead(grid)
        Copy(
            R.string.pulseafter_pulse_day,
            if (grid.stacked) Type.date.copy(fontSize = 32.sp, lineHeight = 38.sp) else Type.date,
            Modifier.padding(vertical = 20.dp).semantics { heading() }
        )
        Column(
            Modifier.testTag("open").press(stringResource(R.string.pulseafter_pulse_open), open)
        ) {
            Box {
                Sleeve(grid.width * 0.72f, closeUp = false, planned = planned)
                if (planned) {
                    Row(
                        Modifier.align(Alignment.TopStart).background(Paper)
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Mark(Symbol.Tick, Carbon, Modifier.size(22.dp))
                        Copy(R.string.pulseafter_pulse_added, Type.clock, ink = Carbon)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Artist(grid, detail = false)
            Spacer(Modifier.height(10.dp))
            if (grid.stacked) {
                Copy(R.string.pulseafter_pulse_range, Type.clock, ink = inks.accent)
                Spacer(Modifier.height(4.dp))
                PairOfFacts(grid, R.string.pulseafter_pulse_stage_one, R.string.pulseafter_pulse_genre)
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Copy(R.string.pulseafter_pulse_range, Type.clock, ink = inks.accent)
                    Dot()
                    Copy(R.string.pulseafter_pulse_stage_one, Type.meta)
                    Dot()
                    Copy(R.string.pulseafter_pulse_genre, Type.meta)
                }
            }
        }
    }
    Column(Modifier.padding(top = 32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Copy(R.string.pulseafter_pulse_other, Type.section, ink = inks.secondary)
            Spacer(Modifier.width(14.dp))
            Rule(Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        SetRow(grid, R.string.pulseafter_pulse_early, R.string.pulseafter_pulse_selva, R.string.pulseafter_pulse_stage_two)
        Rule()
        SetRow(grid, R.string.pulseafter_pulse_late, R.string.pulseafter_pulse_tide, R.string.pulseafter_pulse_stage_one)
        Rule()
    }
}

@Composable
private fun SetPage(grid: Grid, planned: Boolean, close: () -> Unit, toggle: () -> Unit) {
    Column {
        Masthead(grid, close)
        Spacer(Modifier.height(12.dp))
        Artist(grid, detail = true)
        Spacer(Modifier.height(16.dp))
        Sleeve(grid.width * 0.47f, closeUp = true, planned = planned)
        Spacer(Modifier.height(20.dp))
        PairOfFacts(grid, R.string.pulseafter_pulse_day, R.string.pulseafter_pulse_duration)
        Spacer(Modifier.height(4.dp))
        PairOfFacts(grid, R.string.pulseafter_pulse_range, R.string.pulseafter_pulse_stage_one, time = true)
        Spacer(Modifier.height(16.dp))
        Rule()
        Venue(grid)
        Rule()
        Copy(R.string.pulseafter_pulse_description, Type.prose, Modifier.padding(top = 18.dp))
    }
    Box(Modifier.padding(top = 24.dp)) {
        PlanAction(planned, toggle)
    }
}

@Composable
private fun Masthead(grid: Grid, close: (() -> Unit)? = null) {
    val inks = LocalInks.current
    if (grid.largeText && close == null) {
        Column(Modifier.padding(vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Logotype(inks.accent)
                Spacer(Modifier.width(9.dp))
                Copy(R.string.pulseafter_pulse_brand, Type.brand)
            }
            Spacer(Modifier.height(8.dp))
            VenueName()
        }
        Rule()
        return
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (close != null) {
            Row(
                Modifier.testTag("back").press(stringResource(R.string.pulseafter_pulse_back), close)
                    .heightIn(min = 48.dp).widthIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Mark(Symbol.Back, inks.type, Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Copy(R.string.pulseafter_pulse_back, Type.label)
            }
        }
        if (close == null || !grid.largeText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Logotype(inks.accent)
                if (close == null || grid.readable >= 300.dp) {
                    Spacer(Modifier.width(9.dp))
                    Copy(R.string.pulseafter_pulse_brand, Type.brand)
                }
            }
        }
        if (close == null) VenueName()
    }
    Rule()
}

@Composable
private fun VenueName() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mark(Symbol.Pin, LocalInks.current.type, Modifier.size(21.dp))
        Spacer(Modifier.width(5.dp))
        Copy(R.string.pulseafter_pulse_place, Type.label)
    }
}

@Composable
private fun Artist(grid: Grid, detail: Boolean) {
    val inks = LocalInks.current
    // The two-line artist lockup scales with the paper width. Other type follows font scale.
    val name = stringResource(R.string.pulseafter_pulse_artist)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val display = remember(measurer, density, grid.width, name) {
        val first = measurer.measure(
            AnnotatedString(name.substringBefore(' ')),
            style = Type.title.copy(fontSize = 96.sp), softWrap = false
        )
        val size = with(density) {
            (96.sp.toPx() * grid.width.toPx() * 0.98f / first.size.width.coerceAtLeast(1)).toSp()
        }
        Type.title.copy(fontSize = size, lineHeight = size * 0.86f)
    }
    val inlineGenre = detail && with(density) {
        val word = measurer.measure(
            AnnotatedString(name.substringAfter(' ')), style = display, softWrap = false
        )
        val genre = measurer.measure(
            AnnotatedString(stringResource(R.string.pulseafter_pulse_genre)), style = Type.label, softWrap = false
        )
        word.size.width + genre.size.width + 12.dp.toPx() < grid.width.toPx()
    }
    Box(Modifier.fillMaxWidth()) {
        Copy(
            R.string.pulseafter_pulse_artist,
            display,
            if (detail) Modifier.semantics { heading() } else Modifier
        )
        if (!detail) {
            Mark(
                Symbol.Open, inks.accent,
                Modifier.align(Alignment.BottomEnd).padding(bottom = 6.dp)
                    .size(grid.width * 0.19f)
            )
        } else if (inlineGenre) {
            Copy(
                R.string.pulseafter_pulse_genre, Type.label,
                Modifier.align(Alignment.BottomEnd).padding(bottom = 9.dp),
                inks.accent
            )
        }
    }
    if (detail && !inlineGenre) {
        Copy(R.string.pulseafter_pulse_genre, Type.label, Modifier.padding(top = 6.dp), inks.accent)
    }
}

@Composable
private fun SetRow(grid: Grid, start: Int, artist: Int, stage: Int) {
    val secondary = LocalInks.current.secondary
    if (grid.largeText) {
        Column(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = 12.dp)
        ) {
            Copy(start, Type.clock)
            Copy(artist, Type.name)
            Copy(stage, Type.meta, ink = secondary)
        }
        return
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp)
            .semantics(mergeDescendants = true) {}.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Copy(start, Type.clock, Modifier.width(if (grid.stacked) 76.dp else grid.width * 0.25f))
        if (grid.stacked) {
            Column(Modifier.weight(1f)) {
                Copy(artist, Type.name)
                Copy(stage, Type.meta, ink = secondary)
            }
        } else {
            Copy(artist, Type.name, Modifier.weight(1f))
            Copy(stage, Type.meta, ink = secondary)
        }
    }
}

@Composable
private fun PairOfFacts(grid: Grid, first: Int, second: Int, time: Boolean = false) {
    val inks = LocalInks.current
    val leading = if (time) Type.time else Type.label
    val leadingColor = if (time) inks.accent else inks.type
    val trailingColor = if (time) inks.type else inks.secondary
    if (grid.largeText || (time && grid.stacked)) {
        Column {
            Copy(first, leading, ink = leadingColor)
            Copy(second, Type.meta, ink = trailingColor)
        }
    } else {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Copy(first, leading, ink = leadingColor)
            Copy(second, Type.meta, ink = trailingColor)
        }
    }
}

@Composable
private fun Venue(grid: Grid) {
    val inks = LocalInks.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Mark(Symbol.Pin, inks.type, Modifier.size(23.dp))
        Spacer(Modifier.width(7.dp))
        if (grid.largeText) {
            Column {
                Copy(R.string.pulseafter_pulse_place, Type.clock)
                Copy(R.string.pulseafter_pulse_address, Type.meta, ink = inks.secondary)
            }
        } else {
            Copy(R.string.pulseafter_pulse_place, Type.clock, Modifier.weight(1f))
            Copy(R.string.pulseafter_pulse_address, Type.meta, ink = inks.secondary)
        }
    }
}

@Composable
private fun PlanAction(planned: Boolean, toggle: () -> Unit) {
    val inks = LocalInks.current
    val label = if (planned) R.string.pulseafter_pulse_added else R.string.pulseafter_pulse_add
    val action = if (planned) R.string.pulseafter_pulse_remove else R.string.pulseafter_pulse_add
    val fg = if (planned) inks.page else Carbon
    val bg = if (planned) inks.type else Signal
    Row(
        Modifier.testTag("action").fillMaxWidth()
            .semantics { selected = planned }
            .press(stringResource(action), toggle, focus = fg)
            .background(bg)
            .heightIn(min = 72.dp).padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Copy(label, Type.name, Modifier.weight(1f), fg)
        Spacer(Modifier.width(10.dp))
        Mark(if (planned) Symbol.Tick else Symbol.Add, fg, Modifier.size(31.dp))
    }
}

@Composable
private fun Modifier.press(
    label: String,
    onClick: () -> Unit,
    focus: Color = LocalInks.current.type
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return this.then(if (focused) Modifier.border(2.dp, focus) else Modifier)
        .alpha(if (pressed) 0.66f else 1f)
        .clickable(
            interactionSource = source, indication = null, onClickLabel = label,
            role = Role.Button, onClick = onClick
        )
}

@Composable
private fun Rule(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(1.dp).background(LocalInks.current.rule))
}

@Composable
private fun Dot() {
    val ink = LocalInks.current.secondary
    Canvas(Modifier.size(4.dp)) { drawCircle(ink) }
}

@Composable
private fun Logotype(ink: Color) {
    Canvas(Modifier.size(36.dp, 26.dp)) {
        val unit = size.width / 36f
        scale(unit, unit, Offset.Zero) {
            val wave = Path()
            val bars = listOf(5f, 9f, 13f, 9f, 5f)
            bars.forEachIndexed { i, half ->
                val x = 3f + i * 6f
                wave.moveTo(x + half * .32f, 13f - half)
                wave.relativeLineTo(4.2f, 0f)
                wave.relativeLineTo(-half * .64f, half * 2f)
                wave.relativeLineTo(-4.2f, 0f)
                wave.close()
            }
            drawPath(wave, ink)
        }
    }
}

private enum class Symbol { Back, Pin, Open, Add, Tick }

@Composable
private fun Mark(symbol: Symbol, ink: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 24f
        scale(unit, unit, Offset.Zero) {
            fun segment(x: Int, y: Int, u: Int, v: Int, width: Float = 2.2f) {
                drawLine(ink, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), width)
            }
            when (symbol) {
                Symbol.Back -> {
                    segment(2, 12, 23, 12)
                    segment(2, 13, 11, 4)
                    segment(2, 11, 11, 20)
                }
                Symbol.Open -> {
                    segment(2, 22, 21, 3, 3.1f)
                    segment(4, 3, 23, 3, 3.1f)
                    segment(21, 2, 21, 20, 3.1f)
                }
                Symbol.Pin -> {
                    val shape = Path().apply {
                        moveTo(12f, 22f)
                        cubicTo(9f, 19f, 4f, 14f, 4f, 10f)
                        cubicTo(4f, -.5f, 20f, -.5f, 20f, 10f)
                        cubicTo(20f, 14f, 15f, 19f, 12f, 22f)
                        close()
                    }
                    drawPath(shape, ink, style = Stroke(2f))
                    drawCircle(ink, 2.5f, Offset(12f, 10f))
                }
                Symbol.Add -> {
                    segment(2, 12, 22, 12)
                    segment(12, 2, 12, 22)
                }
                Symbol.Tick -> {
                    segment(2, 12, 10, 20, 2.8f)
                    segment(8, 20, 22, 5, 2.8f)
                }
            }
        }
    }
}

// The detail page takes a closer crop of the same printing plate.
@Composable
private fun Sleeve(height: Dp, closeUp: Boolean, planned: Boolean) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        drawRect(Signal)
        clipRect {
            val zoom = if (closeUp) 1.22f else 1f
            val unit = size.width / 384f * zoom
            val originX = if (closeUp) -54f else 0f
            val originY = if (closeUp) -58f else 0f
            scale(unit, unit, Offset.Zero) {
                translate(originX, originY) { plate(planned) }
            }
        }
    }
}

private fun DrawScope.plate(planned: Boolean) {
    val axis = Offset(186f, 140f)
    val orbit = Size(382f, 116f)
    val start = axis - Offset(191f, 58f)
    rotate(-24f, axis) {
        drawOval(Paper, start, orbit, style = Stroke(1.65f))
    }
    // Offset elliptical slices narrow in the middle, then open into the face of the record.
    val hub = Offset(235f, 128f)
    for (i in 0..35) {
        val t = i / 35f
        val bend = sin(PI * t).toFloat()
        val center = Offset(-65f + 300f * t, 293f - 165f * t - 53f * bend)
        val a = 150f - 46f * bend
        val b = 88f - 39f * bend
        rotate(42f + 32f * bend, center) {
            val corner = center - Offset(a, b)
            val bounds = Size(2f * a, 2f * b)
            drawOval(Carbon, corner, bounds)
            drawOval(Signal, corner, bounds, style = Stroke(2.2f))
        }
    }
    rotate(42f, hub) {
        fun groove(radius: Float, color: Color, width: Float = 0f) {
            val x = 150f * radius
            val y = 88f * radius
            if (width > 0f) {
                drawOval(color, hub - Offset(x, y), Size(2f * x, 2f * y), style = Stroke(width))
            } else {
                drawOval(color, hub - Offset(x, y), Size(2f * x, 2f * y))
            }
        }
        if (planned) groove(.985f, Paper)
        val etch = if (planned) Carbon else Signal
        for (i in 0..16) {
            groove(.94f - i * .033f, etch, if (i % 5 == 0) 1.4f else .63f)
        }
        groove(.355f, if (planned) Carbon else Paper)
        groove(.285f, if (planned) Paper else Carbon, 1.3f)
        groove(.103f, Signal)
        groove(.046f, Carbon)
    }
    // Return arc and its satellite sit above the vinyl.
    rotate(-24f, axis) {
        drawArc(Paper, -24f, 224f, false, start, orbit, style = Stroke(1.65f))
        val satellite = axis + Offset(-135.06f, 41.01f)
        drawCircle(Paper, 11f, satellite)
        drawCircle(Carbon, 3f, satellite)
    }
    for (corner in listOf(Offset(19f, 19f), Offset(365f, 257f))) {
        drawLine(Carbon, corner - Offset(7f, 0f), corner + Offset(7f, 0f), 1.9f)
        drawLine(Carbon, corner - Offset(0f, 7f), corner + Offset(0f, 7f), 1.9f)
    }
}
