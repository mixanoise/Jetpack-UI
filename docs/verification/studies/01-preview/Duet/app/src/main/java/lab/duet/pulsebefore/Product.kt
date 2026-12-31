package lab.duet.pulsebefore

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val Ink = Color(0xFF10110E)
private val Paper = Color(0xFFF5F4EC)

@Immutable
private class Print(dark: Boolean, saved: Boolean) {
    val background = if (dark) Ink else Paper
    val foreground = if (dark) Paper else Ink
    val secondary = if (dark) Color(0xFFB5B6AD) else Color(0xFF505149)
    val line = foreground.copy(alpha = if (dark) .25f else .33f)
    val stock = if (saved) Color(0xFF58F4D4) else Color(0xFFD5FC36)
    val accent = when {
        dark -> stock
        saved -> Color(0xFF006554)
        else -> Color(0xFF536500)
    }
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var details by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(initialActive) }
    val scheduleScroll = rememberScrollState()
    val print = remember(dark, saved) { Print(dark, saved) }
    BackHandler(enabled = details) { details = false }
    BoxWithConstraints(modifier.fillMaxSize().background(print.background)) {
        val edge = if (maxWidth < 360.dp) 14.dp else 20.dp
        if (details) {
            Performance(print, edge, saved, { details = false }, { saved = !saved })
        } else {
            Schedule(print, edge, saved, scheduleScroll) { details = true }
        }
    }
}

@Composable
private fun Label(
    id: Int,
    color: Color,
    size: Int,
    weight: FontWeight = FontWeight.Medium,
    modifier: Modifier = Modifier,
    tracking: Float = -.025f
) {
    BasicText(
        text = stringResource(id),
        modifier = modifier,
        style = TextStyle(
            color = color, fontSize = size.sp, fontWeight = weight,
            letterSpacing = tracking.em, lineHeight = (size * 1.21f).sp
        )
    )
}

// Set the display type to the actual print width, including the device's font metrics.
@Composable
private fun Headline(id: Int, color: Color, arrowPaper: Color? = null) {
    val stacked = arrowPaper != null
    val title = stringResource(id)
    val first = if (stacked) title.substringBefore(' ') else title
    val measure = rememberTextMeasurer()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val base = TextStyle(
            color = color,
            fontWeight = if (stacked || id == R.string.pulsebefore_impulse_artist) FontWeight.Black else FontWeight.Bold,
            fontSize = 100.sp, letterSpacing = (-.054f).em
        )
        val natural = measure.measure(first, style = base, softWrap = false).size.width
        val scale = (constraints.maxWidth - 2).coerceAtLeast(1).toFloat() / natural
        val type = base.copy(
            fontSize = (100 * scale).sp,
            lineHeight = (if (stacked) .833f else 1.07f).em,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            )
        )
        BasicText(
            text = if (stacked) title.replace(' ', '\n') else title,
            style = type, softWrap = false
        )
        if (arrowPaper != null) {
            val diameter = maxWidth * .18f
            Box(
                Modifier.align(Alignment.BottomEnd).padding(bottom = maxWidth * .018f)
                    .size(diameter).background(Ink, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Glyph(Mark.Open, arrowPaper, diameter * .55f)
            }
        }
    }
}

@Composable
private fun Rule(color: Color) {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
private fun Schedule(
    print: Print, edge: Dp, saved: Boolean, scroll: ScrollState, onOpen: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll)
            .padding(horizontal = edge).padding(bottom = 20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Waveform(print.accent)
            Spacer(Modifier.width(9.dp))
            Label(R.string.pulsebefore_impulse_wordmark, print.foreground, 25, FontWeight.Black,
                tracking = -.045f)
            Spacer(Modifier.weight(1f))
            Glyph(Mark.Pin, print.accent, 20.dp)
            Spacer(Modifier.width(5.dp))
            Label(R.string.pulsebefore_impulse_venue, print.foreground, 20)
        }
        Rule(print.line)
        Spacer(Modifier.height(17.dp))
        Headline(R.string.pulsebefore_impulse_day, print.foreground)
        Spacer(Modifier.height(18.dp))

        val openLabel = stringResource(R.string.pulsebefore_impulse_details)
        Column(
            Modifier.fillMaxWidth().background(print.stock)
                .testTag("open")
                .clickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen)
        ) {
            Orbit(print, saved, closeUp = false)
            Column(Modifier.padding(horizontal = 14.dp)) {
                Headline(R.string.pulsebefore_impulse_artist, Ink, arrowPaper = print.stock)
                Spacer(Modifier.height(9.dp))
                Rule(Ink)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Label(R.string.pulsebefore_impulse_time, Ink, if (edge < 20.dp) 21 else 24, FontWeight.Bold)
                    Label(R.string.pulsebefore_impulse_genre, Ink, if (edge < 20.dp) 17 else 19)
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Label(R.string.pulsebefore_impulse_more, print.foreground, 28, FontWeight.Bold, tracking = -.04f)
        Spacer(Modifier.height(13.dp))
        Rule(print.line)
        Slot(print, R.string.pulsebefore_impulse_early, R.string.pulsebefore_impulse_selva, R.string.pulsebefore_impulse_stage_2)
        Slot(print, R.string.pulsebefore_impulse_late, R.string.pulsebefore_impulse_tide, R.string.pulsebefore_impulse_stage_1)
    }
}

@Composable
private fun Slot(print: Print, time: Int, artist: Int, stage: Int) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 66.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Label(time, print.accent, 22, FontWeight.Medium, Modifier.weight(.235f))
        Label(artist, print.foreground, 24, FontWeight.Bold, Modifier.weight(.515f))
        Label(stage, print.secondary, 17)
    }
    Rule(print.line)
}

@Composable
private fun Performance(
    print: Print, edge: Dp, saved: Boolean, onBack: () -> Unit, onAction: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = edge)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.testTag("back").clickable(role = Role.Button, onClick = onBack)
                    .heightIn(min = 48.dp).padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Glyph(Mark.Back, print.foreground, 25.dp)
                Spacer(Modifier.width(8.dp))
                Label(R.string.pulsebefore_impulse_back, print.foreground, 19)
            }
            Spacer(Modifier.weight(1f))
            Label(R.string.pulsebefore_impulse_day, print.foreground, 19)
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Orbit(print, saved, closeUp = true)
            Spacer(Modifier.height(21.dp))
            Headline(R.string.pulsebefore_impulse_artist, print.foreground)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Waveform(print.accent, 24.dp)
                Spacer(Modifier.width(8.dp))
                Label(R.string.pulsebefore_impulse_genre, print.accent, 19)
            }
            Spacer(Modifier.height(20.dp))
            BasicText(
                stringResource(R.string.pulsebefore_impulse_copy),
                style = TextStyle(
                    color = print.foreground, fontSize = 21.sp,
                    lineHeight = 28.sp, letterSpacing = (-.013f).em
                )
            )
            Spacer(Modifier.height(22.dp))
            Rule(print.line)
            Fact(print, Mark.Clock, R.string.pulsebefore_impulse_time, R.string.pulsebefore_impulse_duration)
            Fact(print, Mark.Pin, R.string.pulsebefore_impulse_venue, R.string.pulsebefore_impulse_address)
            Spacer(Modifier.height(6.dp))
        }

        val action = if (saved) R.string.pulsebefore_impulse_remove else R.string.pulsebefore_impulse_add
        Row(
            Modifier.padding(top = 12.dp, bottom = 18.dp)
                .fillMaxWidth().background(print.stock)
                .testTag("action")
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(action),
                    onClick = onAction
                )
                .heightIn(min = 66.dp).padding(horizontal = 19.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Label(
                if (saved) R.string.pulsebefore_impulse_saved else R.string.pulsebefore_impulse_add,
                Ink, 24, FontWeight.Bold, Modifier.weight(1f)
            )
            Glyph(if (saved) Mark.Check else Mark.Plus, Ink, 30.dp)
        }
    }
}

@Composable
private fun Fact(print: Print, mark: Mark, value: Int, hint: Int) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(mark, print.accent, 23.dp)
        Spacer(Modifier.width(11.dp))
        Label(value, print.foreground, 21, FontWeight.Bold, Modifier.weight(1f))
        Label(hint, print.secondary, 18)
    }
    Rule(print.line)
}

@Composable
private fun Orbit(print: Print, saved: Boolean, closeUp: Boolean) {
    val height = if (closeUp) 324f else 266f
    val engraving = remember(closeUp) { grooves(closeUp) }
    Box(Modifier.fillMaxWidth().aspectRatio(384f / height).background(print.stock)) {
        Canvas(Modifier.matchParentSize()) {
            clipRect {
                scale(size.width / 384f, size.height / height, Offset.Zero) {
                    drawPath(engraving, Ink)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(11.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Ticket(R.string.pulsebefore_impulse_stage_1, print.stock, false)
            if (saved && !closeUp) Ticket(R.string.pulsebefore_impulse_saved, print.stock, true)
        }
    }
}

@Composable
private fun Ticket(label: Int, stock: Color, check: Boolean) {
    Row(
        Modifier.background(stock).padding(3.dp).background(Ink)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (check) {
            Glyph(Mark.Check, stock, 18.dp)
            Spacer(Modifier.width(5.dp))
        }
        Label(label, stock, 17, FontWeight.Bold, tracking = -.01f)
    }
}

// Project a twisted strip onto the visible half of a torus. Its cross-section
// runs from the outside silhouette to the inner rim, following the projected
// normal and tangent of an inclined circle.
private fun grooves(closeUp: Boolean): Path {
    val path = Path()
    val c = .72
    val s = sqrt(1 - c * c)
    val angle = if (closeUp) -.62 else -.32
    val ca = cos(angle)
    val sa = sin(angle)
    val count = if (closeUp) 48 else 56
    val step = 2.0 * PI / count
    val samples = 80
    val radius = 132.0
    val pipe = 63.0
    val w = if (closeUp) 1.39 else 1.135
    val h = if (closeUp) 1.20 else .81
    val cy = if (closeUp) 162.0 else 115.0

    fun edge(index: Int, after: Boolean) {
        val start = step * (index + if (after) .574 else .0)
        for (j in 0..samples) {
            val t = PI * (if (after) samples - j else j) / samples
            val u = start + .43 * t + .12 * sin(2 * start - t)
            val x = cos(u)
            val y = sin(u)
            val d = sqrt(c * c * x * x + y * y)
            val normal = pipe * cos(t) / d
            val tangent = -pipe * sin(t) * s * x / d
            val px = (radius * x + normal * c * x - tangent * y) * w
            val py = (radius * c * y + normal * y + tangent * c * x) * h
            val xx = (192 + px * ca - py * sa).toFloat()
            val yy = (cy + px * sa + py * ca).toFloat()
            if (j == 0 && !after) path.moveTo(xx, yy) else path.lineTo(xx, yy)
        }
    }

    for (i in 0 until count) {
        edge(i, false)
        edge(i, true)
        path.close()
    }
    return path
}

@Composable
private fun Waveform(color: Color, width: Dp = 37.dp) {
    Canvas(Modifier.size(width, width * .72f)) {
        val peaks = floatArrayOf(.38f, .72f, 1f, .50f, .85f, .56f, .32f)
        val pitch = size.width / 8f
        peaks.forEachIndexed { index, value ->
            val x = (index + 1f) * pitch
            val a = size.height * value / 2f
            drawLine(
                color, Offset(x + a * .16f, center.y - a),
                Offset(x - a * .16f, center.y + a), pitch * .72f
            )
        }
    }
}

private enum class Mark { Back, Pin, Open, Clock, Plus, Check }

@Composable
private fun Glyph(mark: Mark, color: Color, side: Dp) {
    Canvas(Modifier.size(side)) {
        val unit = size.minDimension / 24f
        scale(unit, unit, Offset.Zero) {
            val path = Path()
            when (mark) {
                Mark.Back -> {
                    path.moveTo(22f, 12f)
                    path.lineTo(3f, 12f)
                    path.moveTo(11f, 3.5f)
                    path.lineTo(2.5f, 12f)
                    path.lineTo(11f, 20.5f)
                }
                Mark.Pin -> {
                    path.moveTo(12f, 22f)
                    path.cubicTo(9f, 19f, 4f, 14f, 4f, 9.5f)
                    path.cubicTo(4f, -.6f, 20f, -.6f, 20f, 9.5f)
                    path.cubicTo(20f, 14f, 15f, 19f, 12f, 22f)
                    path.close()
                    drawCircle(color, 2.75f, Offset(12f, 9.7f))
                }
                Mark.Open -> {
                    path.moveTo(3f, 21f)
                    path.lineTo(21f, 3f)
                    path.moveTo(4f, 3f)
                    path.lineTo(21f, 3f)
                    path.lineTo(21f, 20f)
                }
                Mark.Clock -> {
                    drawCircle(color, 9.6f, Offset(12f, 12f), style = Stroke(2f))
                    path.moveTo(12f, 5.5f)
                    path.lineTo(12f, 12f)
                    path.lineTo(16.5f, 15f)
                }
                Mark.Plus -> {
                    path.moveTo(12f, 2f)
                    path.lineTo(12f, 22f)
                    path.moveTo(2f, 12f)
                    path.lineTo(22f, 12f)
                }
                Mark.Check -> {
                    path.moveTo(2f, 12f)
                    path.lineTo(9f, 19f)
                    path.lineTo(22f, 5f)
                }
            }
            val thickness = when (mark) {
                Mark.Open, Mark.Check -> 2.8f
                Mark.Plus -> 2.4f
                else -> 2.1f
            }
            drawPath(path, color, style = Stroke(thickness))
        }
    }
}
