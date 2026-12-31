package lab.duet.lunaafter

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class Palette(
    val paper: Color, val ink: Color, val muted: Color, val rule: Color,
    val accent: Color, val success: Color, val onButton: Color,
    val dark: Boolean
)

private val Night = Palette(
    Color(0xFF090E20), Color(0xFFF4F7FF), Color(0xFFA7B6D5), Color(0xFF293651),
    Color(0xFF96D6FF), Color(0xFF74E9C7), Color(0xFF061A2B), true
)
private val Day = Palette(
    Color(0xFFF1F5FC), Color(0xFF101D3C), Color(0xFF4D6081), Color(0xFFCED8E8),
    Color(0xFF1559AC), Color(0xFF006B5C), Color.White, false
)
private val Colors = staticCompositionLocalOf { Night }
private val Stacked = staticCompositionLocalOf { false }
private val Plate = RoundedCornerShape(24.dp)
private val Button = RoundedCornerShape(17.dp)

private enum class Type(val size: Int, val line: Int, val weight: FontWeight, val tracking: Float = 0f) {
    Logo(19, 24, FontWeight.Bold, 3f),
    Title(43, 52, FontWeight.Medium, -1.35f),
    Object(39, 46, FontWeight.Medium, -1f),
    Section(23, 30, FontWeight.Medium, -.4f),
    Number(30, 36, FontWeight.Medium, -.6f),
    Name(21, 27, FontWeight.Medium, -.25f),
    Action(19, 24, FontWeight.SemiBold),
    Body(18, 25, FontWeight.Normal),
    Data(17, 23, FontWeight.Medium),
    Label(16, 22, FontWeight.Normal),
    Overline(13, 20, FontWeight.SemiBold, 1.7f)
}

@Composable
private fun Label(
    text: String, type: Type, color: Color = Colors.current.ink,
    modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start
) {
    BasicText(
        text, modifier,
        style = TextStyle(
            color = color, fontSize = type.size.sp, fontWeight = type.weight,
            lineHeight = type.line.sp, letterSpacing = type.tracking.sp,
            fontFeatureSettings = "tnum", textAlign = align
        )
    )
}

@Composable
private fun Gap(h: Int) = Spacer(Modifier.height(h.dp))

@Composable
private fun Space(w: Int) = Spacer(Modifier.width(w.dp))

@Composable
private fun Rule() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(Colors.current.rule))

@Composable
private fun Modifier.control(
    shape: Shape, focusColor: Color, onClick: () -> Unit, clickLabel: String? = null
): Modifier {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    return clip(shape)
        .then(if (focused) Modifier.border(3.dp, focusColor, shape) else Modifier)
        .then(if (down) Modifier.background(focusColor.copy(alpha = .18f)) else Modifier)
        .clickable(
            interactionSource = source, indication = null, role = Role.Button,
            onClickLabel = clickLabel, onClick = onClick
        )
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var details by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(initialActive) }
    val planScroll = rememberScrollState()
    val palette = if (dark) Night else Day
    BackHandler(enabled = details) { details = false }
    Box(modifier.fillMaxSize().background(palette.paper), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 540.dp).fillMaxSize()) {
            val edge = if (maxWidth < 375.dp) 16.dp else 22.dp
            val stack = (maxWidth - edge * 2).value / LocalDensity.current.fontScale < 331f
            CompositionLocalProvider(Colors provides palette, Stacked provides stack) {
                if (details) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Details(saved, edge, onBack = { details = false }, onToggle = { saved = !saved })
                    }
                } else {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(planScroll).padding(horizontal = edge)
                    ) {
                        Plan(saved) { details = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun Place() {
    val c = Colors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Mark.Pin, c.accent, 18.dp)
        Space(5)
        Label(stringResource(R.string.lunaafter_phase_place), Type.Data)
        Space(10)
        Spacer(Modifier.size(3.dp).background(c.muted, CircleShape))
        Space(10)
        Label(stringResource(R.string.lunaafter_phase_date), Type.Label, c.muted)
    }
}

@Composable
private fun Plan(saved: Boolean, open: () -> Unit) {
    val c = Colors.current
    Gap(22)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Mark.Brand, c.accent, 34.dp)
        Space(9)
        Label(stringResource(R.string.lunaafter_phase_brand), Type.Logo)
        if (!Stacked.current) {
            Spacer(Modifier.weight(1f))
            Place()
        }
    }
    if (Stacked.current) {
        Gap(10)
        Place()
    }
    Gap(22)
    Label(
        stringResource(R.string.lunaafter_phase_tonight), Type.Title,
        modifier = Modifier.semantics { heading() }
    )
    Gap(10)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Mark.Clear, c.accent, 25.dp)
        Space(8)
        Label(stringResource(R.string.lunaafter_phase_forecast), Type.Body)
        Space(16)
        Canvas(Modifier.weight(1f).height(16.dp)) {
            val pitch = size.width / 28
            repeat(28) { i ->
                val x = (i + .5f) * pitch
                drawLine(
                    if (i < 24) c.accent else c.rule,
                    Offset(x, size.height * .86f), Offset(x, size.height * .14f),
                    minOf(2.dp.toPx(), pitch * .52f), StrokeCap.Round
                )
            }
        }
        Space(14)
        Label(stringResource(R.string.lunaafter_phase_clear), Type.Section, c.accent)
    }
    Gap(24)
    Rule()
    Gap(23)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label(
            stringResource(R.string.lunaafter_phase_plan), Type.Section,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        Space(8)
        if (!Stacked.current) {
            repeat(3) { n ->
                Spacer(
                    Modifier.size(17.dp, 5.dp)
                        .background(if (n == 0 && saved) c.success else c.rule, CircleShape)
                )
                Space(4)
            }
            Space(6)
        }
        Label(
            stringResource(R.string.lunaafter_phase_count, if (saved) 1 else 0),
            Type.Data, if (saved) c.success else c.muted
        )
    }
    Gap(16)
    Feature(saved, open)
    Gap(5)
    Reference(star = true)
    Rule()
    Reference(star = false)
    Gap(18)
}

@Composable
private fun Feature(saved: Boolean, open: () -> Unit) {
    val tone = if (saved) Night.success else Night.accent
    val line = if (saved) tone.copy(.8f) else Color(0xFF384D78)
    val nav = stringResource(R.string.lunaafter_phase_open)
    Column(
        Modifier.fillMaxWidth().testTag("open").clip(Plate)
            .background(Film)
            .border(if (saved) 1.5.dp else 1.dp, line, Plate)
            .control(Plate, tone, open, nav)
    ) {
        Row(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp).heightIn(min = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (saved) Mark.Done else Mark.Spark, tone, 21.dp)
            Space(9)
            if (saved) {
                Label(stringResource(R.string.lunaafter_phase_saved), Type.Action, tone)
            } else {
                Label(stringResource(R.string.lunaafter_phase_lead).uppercase(), Type.Overline, tone)
            }
        }
        Sky(saved, large = false)
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label(stringResource(R.string.lunaafter_phase_saturn), Type.Object, Night.ink, Modifier.weight(1f))
                Space(8)
                Box(Modifier.size(48.dp).background(tone, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Mark.Forward, Night.onButton, 26.dp)
                }
            }
            Gap(10)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Instrument(Mark.Clock, R.string.lunaafter_phase_time_value, tone, Night.ink)
                Space(20)
                Instrument(Mark.Altitude, R.string.lunaafter_phase_alt_value, tone, Night.ink)
                if (!Stacked.current) {
                    Space(20)
                    Instrument(Mark.Direction, R.string.lunaafter_phase_direction, tone, Night.ink)
                }
            }
            if (Stacked.current) {
                Gap(8)
                Instrument(Mark.Direction, R.string.lunaafter_phase_direction, tone, Night.ink)
            }
        }
    }
}

@Composable
private fun Instrument(mark: Mark, id: Int, tint: Color, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(mark, tint, 19.dp)
        Space(6)
        Label(stringResource(id), Type.Data, color)
    }
}

@Composable
private fun Reference(star: Boolean) {
    val c = Colors.current
    val stacked = Stacked.current
    val name = if (star) R.string.lunaafter_phase_vega else R.string.lunaafter_phase_moon
    val kind = if (star) R.string.lunaafter_phase_star else R.string.lunaafter_phase_moon_type
    val time = if (star) R.string.lunaafter_phase_vega_time else R.string.lunaafter_phase_moon_time
    val height = if (star) R.string.lunaafter_phase_vega_alt else R.string.lunaafter_phase_moon_alt
    Row(
        Modifier.fillMaxWidth().padding(vertical = 19.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(48.dp)) { thumbnail(star, c.dark) }
        Space(14)
        Column(Modifier.weight(1f)) {
            Label(stringResource(name), Type.Name)
            Gap(2)
            Label(stringResource(kind), Type.Label, c.muted)
            if (stacked) {
                Gap(6)
                Instrument(Mark.Clock, time, c.muted, c.ink)
                Instrument(Mark.Altitude, height, c.muted, c.ink)
            }
        }
        if (!stacked) {
            Instrument(Mark.Clock, time, c.muted, c.ink)
            Space(24)
            Instrument(Mark.Altitude, height, c.muted, c.ink)
        }
    }
}

@Composable
private fun Details(saved: Boolean, edge: Dp, onBack: () -> Unit, onToggle: () -> Unit) {
    val c = Colors.current
    val tone = if (saved) c.success else c.accent
    val description = stringResource(R.string.lunaafter_phase_back)
    val inset = Modifier.fillMaxWidth().padding(horizontal = edge)
    Gap(12)
    Row(inset, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).testTag("back").semantics { contentDescription = description }
                .background(c.rule.copy(.5f), CircleShape).control(CircleShape, tone, onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Mark.Back, c.ink, 25.dp)
        }
        Spacer(Modifier.weight(1f))
        if (!Stacked.current) Place()
    }
    if (Stacked.current) {
        Gap(8)
        Box(inset) { Place() }
    }
    Gap(14)
    Row(inset, verticalAlignment = Alignment.CenterVertically) {
        Label(
            stringResource(R.string.lunaafter_phase_saturn), Type.Title,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        if (!Stacked.current) Instrument(Mark.Direction, R.string.lunaafter_phase_direction, tone, c.ink)
    }
    if (Stacked.current) {
        Box(inset) { Instrument(Mark.Direction, R.string.lunaafter_phase_direction, tone, c.ink) }
    }
    Sky(saved, large = true)
    Column(inset) {
        val stats = listOf(
            Triple(Mark.Clock, R.string.lunaafter_phase_time, R.string.lunaafter_phase_time_value),
            Triple(Mark.Altitude, R.string.lunaafter_phase_altitude, R.string.lunaafter_phase_alt_value),
            Triple(Mark.Compass, R.string.lunaafter_phase_bearing, R.string.lunaafter_phase_bearing_value)
        )
        if (Stacked.current) {
            for ((icon, name, value) in stats) {
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Instrument(icon, name, tone, c.muted)
                    Spacer(Modifier.weight(1f))
                    Label(stringResource(value), Type.Section)
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                stats.forEachIndexed { i, (icon, name, value) ->
                    if (i > 0) Spacer(Modifier.width(1.dp).height(46.dp).background(c.rule))
                    Column(
                        Modifier.weight(1f).semantics(mergeDescendants = true) {},
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(icon, tone, 23.dp)
                        Gap(5)
                        Label(stringResource(name), Type.Label, c.muted)
                        Gap(2)
                        Label(stringResource(value), Type.Number)
                    }
                }
            }
        }
        Gap(21)
        Rule()
        Gap(20)
        if (!Stacked.current) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(stringResource(R.string.lunaafter_phase_window), Type.Body, modifier = Modifier.weight(1f))
                Label(stringResource(R.string.lunaafter_phase_interval), Type.Name, tone)
            }
        } else {
            Label(stringResource(R.string.lunaafter_phase_window), Type.Body)
            Label(stringResource(R.string.lunaafter_phase_interval), Type.Name, tone)
        }
        Gap(9)
        // One minute per tick. The highest mark is 20 minutes into the window.
        Canvas(Modifier.fillMaxWidth().height(28.dp)) {
            repeat(51) { n ->
                val x = 1.dp.toPx() + (size.width - 2.dp.toPx()) * (n / 50f)
                val height = when {
                    n == 20 -> 1f
                    n % 10 == 0 -> .68f
                    n % 5 == 0 -> .48f
                    else -> .28f
                }
                drawLine(
                    if (n == 20) tone else c.muted.copy(if (n % 5 == 0) .85f else .48f),
                    Offset(x, size.height), Offset(x, size.height * (1f - height)),
                    if (n == 20) 2.5.dp.toPx() else 1.dp.toPx()
                )
            }
        }
        Gap(24)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Mark.Scope, tone, 35.dp)
            Space(14)
            Label(stringResource(R.string.lunaafter_phase_hint), Type.Body, c.muted)
        }
        Gap(26)
        val action = stringResource(if (saved) R.string.lunaafter_phase_saved else R.string.lunaafter_phase_record)
        val hint = if (saved) stringResource(R.string.lunaafter_phase_undo) else null
        Row(
            Modifier.fillMaxWidth().heightIn(min = 65.dp).testTag("action")
                .semantics {
                    selected = saved
                    liveRegion = LiveRegionMode.Polite
                }
                .background(tone, Button).control(Button, c.onButton, onToggle, hint)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (saved) Mark.Done else Mark.Plus, c.onButton, 25.dp)
            Space(10)
            Label(action, Type.Action, c.onButton, align = TextAlign.Center)
        }
        if (saved) {
            Gap(10)
            Label(
                stringResource(R.string.lunaafter_phase_repeat), Type.Label, c.muted,
                Modifier.fillMaxWidth(), TextAlign.Center
            )
        }
        Gap(20)
    }
}

private enum class Mark {
    Brand, Pin, Clear, Spark, Clock, Altitude, Direction, Forward, Back, Done,
    Compass, Scope, Plus
}

@Composable
private fun Icon(mark: Mark, ink: Color, side: Dp) {
    Canvas(Modifier.size(side)) {
        val unit = size.width / 24f
        scale(unit, unit, Offset.Zero) {
            val pen = Stroke(1.7f, cap = StrokeCap.Round)
            val mid = Offset(12f, 12f)
            fun line(x: Float, y: Float, xx: Float, yy: Float, width: Float = 1.7f) {
                drawLine(ink, Offset(x, y), Offset(xx, yy), width, StrokeCap.Round)
            }
            when (mark) {
                Mark.Brand -> rotate(-33f, mid) {
                    drawCircle(ink, 8.25f, mid, style = Stroke(1.25f))
                    drawArc(ink, 0f, 180f, true, Offset(5.5f, 5.5f), Size(13f, 13f))
                    line(.5f, 12f, 23.5f, 12f, 1.2f)
                    drawCircle(ink, 1.5f, Offset(17.7f, 6f))
                }
                Mark.Pin -> {
                    drawPath(Path().apply {
                        moveTo(12f, 22f)
                        cubicTo(11f, 21f, 4.25f, 14.5f, 4.25f, 9.8f)
                        cubicTo(4.25f, -.4f, 19.75f, -.4f, 19.75f, 9.8f)
                        cubicTo(19.75f, 14.5f, 13f, 21f, 12f, 22f)
                        close()
                    }, ink, style = pen)
                    drawCircle(ink, 2.6f, Offset(12f, 9.8f), style = pen)
                }
                Mark.Clear -> {
                    drawPath(Path().apply {
                        moveTo(10f, 3f)
                        cubicTo(-1f, 4f, -.5f, 21f, 11.4f, 21f)
                        cubicTo(15.8f, 21f, 19.5f, 18.5f, 20.5f, 14.6f)
                        cubicTo(13f, 17.8f, 6.2f, 10f, 10f, 3f)
                        close()
                    }, ink, style = pen)
                    flare(Offset(17.5f, 6.4f), 4.8f, ink)
                }
                Mark.Spark -> {
                    flare(mid, 11.6f, ink)
                    flare(Offset(20f, 4f), 3.2f, ink)
                }
                Mark.Clock -> {
                    drawCircle(ink, 9.4f, mid, style = pen)
                    line(12f, 6.8f, 12f, 12f)
                    line(12f, 12f, 15.5f, 14.1f)
                }
                Mark.Altitude -> {
                    line(2f, 19f, 21.5f, 19f)
                    line(2f, 19f, 17.5f, 4.5f)
                    drawArc(ink, -43f, 43f, false, Offset(-9f, 8f), Size(22f, 22f), style = pen)
                }
                Mark.Direction -> {
                    line(5f, 5f, 18.5f, 18.5f, 2f)
                    line(7.5f, 18.5f, 18.5f, 18.5f, 2f)
                    line(18.5f, 7.5f, 18.5f, 18.5f, 2f)
                }
                Mark.Forward, Mark.Back -> rotate(if (mark == Mark.Back) 180f else 0f, mid) {
                    line(3f, 12f, 21f, 12f, 2f)
                    line(13f, 4f, 21f, 12f, 2f)
                    line(13f, 20f, 21f, 12f, 2f)
                }
                Mark.Plus, Mark.Done -> {
                    drawCircle(ink, 9.5f, mid, style = pen)
                    if (mark == Mark.Done) {
                        line(7.5f, 12f, 10.5f, 15f, 2f)
                        line(10.5f, 15f, 16.8f, 8.8f, 2f)
                    } else {
                        line(7.8f, 12f, 16.2f, 12f)
                        line(12f, 7.8f, 12f, 16.2f)
                    }
                }
                Mark.Compass -> {
                    drawCircle(ink, 9.7f, mid, style = pen)
                    drawPath(Path().apply {
                        moveTo(7.1f, 7.1f)
                        lineTo(14f, 10f)
                        lineTo(16.9f, 16.9f)
                        lineTo(10f, 14f)
                        close()
                    }, ink, style = pen)
                    line(10f, 14f, 14f, 10f, 1.3f)
                }
                Mark.Scope -> {
                    line(12f, 13f, 7f, 22f, 1.35f)
                    line(12f, 13f, 17f, 22f, 1.35f)
                    line(12f, 13f, 12f, 20f, 1.35f)
                    rotate(-25f, Offset(12f, 9f)) {
                        drawRect(ink, Offset(7f, 6f), Size(15f, 6f), style = Stroke(1.4f))
                        drawRect(ink, Offset(2f, 7.4f), Size(5f, 3.2f), style = Stroke(1.4f))
                        line(19f, 6f, 19f, 12f, 1.3f)
                        line(22f, 5f, 22f, 13f, 1.6f)
                    }
                }
            }
        }
    }
}

private fun DrawScope.flare(at: Offset, r: Float, color: Color) {
    translate(at.x, at.y) {
        drawPath(Path().apply {
            val s = r * .13f
            moveTo(0f, -r)
            cubicTo(s, -s, s, -s, r, 0f)
            cubicTo(s, s, s, s, 0f, r)
            cubicTo(-s, s, -s, s, -r, 0f)
            cubicTo(-s, -s, -s, -s, 0f, -r)
        }, color)
    }
}

private fun DrawScope.glow(at: Offset, radius: Float, tint: Color) {
    val brush = Brush.radialGradient(
        listOf(tint, tint.copy(alpha = tint.alpha * .33f), tint.copy(alpha = 0f)),
        center = at, radius = radius
    )
    drawCircle(brush, radius, at)
}

private fun DrawScope.thumbnail(star: Boolean, dark: Boolean) {
    val u = size.width
    if (star) {
        glow(center, u * .5f, if (dark) Color(0xFF358FFF) else Color(0xFF4699FF))
        glow(center, u * .26f, Color(0xFFB1E4FF))
        rotate(45f) { flare(center, u * .27f, Color(0xFFC9E7FF)) }
        flare(center, u * .48f, if (dark) Color.White else Color(0xFF1B55AB))
        drawCircle(Color.White, u * .066f)
    } else {
        val r = .37f * u
        glow(center, u * .5f, Color(0x6E8EA9F9))
        drawCircle(
            Brush.radialGradient(
                listOf(Color.White, Color(0xFFCCD8ED), Color(0xFF7A8CAD), Color(0xFF23314D)),
                center - Offset(.56f * r, .46f * r), r * 1.65f
            ), r
        )
        val random = Random(87)
        repeat(62) {
            val a = 2.0 * PI * random.nextDouble()
            val point = center + Offset(cos(a).toFloat(), sin(a).toFloat()) * (sqrt(random.nextFloat()) * .83f * r)
            val crater = r * (.03f + random.nextFloat() * .12f)
            drawCircle(Color(0x22273454), crater, point)
            drawArc(Color(0x42FFFFFF), 35f, 80f, false,
                point - Offset(crater, crater), Size(2 * crater, 2 * crater), style = Stroke(r * .022f))
        }
        drawCircle(Color(0x99A7BCEA), r, style = Stroke(.65.dp.toPx()))
    }
}

private val Film = Color(0xFF111D3A)

@Composable
private fun Sky(saved: Boolean, large: Boolean) {
    val colors = Colors.current
    val film = if (large) colors.paper else Film
    val negative = !large || colors.dark
    val dial = if (saved) {
        if (negative) Night.success else Day.success
    } else {
        if (negative) Night.accent else Day.accent
    }
    Canvas(Modifier.fillMaxWidth().aspectRatio(if (large) 1.30f else 1.5f).clipToBounds()) {
        val w = size.width
        val h = size.height
        val r = h * .445f
        val light = if (negative) Color(0xFFE9F6FF) else Color(0xFF264F9B)
        glow(center, w * .63f, if (negative) Color(0xDB4255AF) else Color(0xF983B2F1))
        glow(center - Offset(r * .54f, r * .18f), r * 1.03f, Color(0x805CB7F9))
        glow(center + Offset(r * .52f, r * .24f), r, Color(0x6C7F64DD))
        if (saved) glow(center, r * 1.35f, Color(0xAB24CFA5))

        val stars = Random(143)
        repeat(if (large) 370 else 225) {
            val position = Offset(stars.nextFloat() * w, stars.nextFloat() * h)
            val k = stars.nextFloat()
            drawCircle(
                light.copy(.16f + .7f * k * k),
                (.25f + k * k * k * .73f).dp.toPx(), position
            )
        }
        fun beacon(x: Float, y: Float, radius: Float) {
            val p = Offset(w * x, h * y)
            glow(p, radius * w * 2f, dial.copy(.52f))
            flare(p, radius * w, light)
            drawCircle(light, w * radius * .19f, p)
        }
        beacon(.12f, .215f, .016f)
        beacon(.82f, .815f, .021f)
        beacon(.18f, .81f, .0075f)
        beacon(.925f, .49f, .011f)
        beacon(.695f, .13f, .009f)

        // Feather only the margin of the optical field into the surrounding surface.
        drawRect(Brush.verticalGradient(
            0f to film, .10f to film.copy(0f), .90f to film.copy(0f), 1f to film
        ))
        reticle(r, dial, saved, large)
        translate(center.x, center.y) {
            rotate(-19.5f, Offset.Zero) {
                saturn(w * if (large) .213f else .186f)
            }
        }
    }
}

private fun DrawScope.reticle(r: Float, ink: Color, saved: Boolean, large: Boolean) {
    val thin = .7.dp.toPx()
    val p = center
    fun point(angle: Float, length: Float): Offset {
        val a = PI * angle / 180.0
        return p + Offset(cos(a).toFloat(), sin(a).toFloat()) * length
    }
    drawCircle(ink.copy(.26f), r, style = Stroke(thin))
    drawCircle(ink.copy(.18f), r * .86f, style = Stroke(thin))
    if (large) drawCircle(ink.copy(.11f), r * .76f, style = Stroke(thin))
    for (i in 0 until 144) {
        val major = i % 12 == 0
        val length = when {
            major -> .087f
            i % 3 == 0 -> .051f
            else -> .023f
        }
        drawLine(
            ink.copy(if (major) .86f else .44f),
            point(i * 2.5f, r * (1 - length)), point(i * 2.5f, r),
            if (major) thin * 1.6f else thin
        )
    }
    for (n in 0..3) {
        val a = n * 90f
        val sweep = if (saved) 67f else 19f
        drawArc(
            ink.copy(if (saved) .95f else .62f), a - sweep / 2, sweep,
            false, p - Offset(r, r), Size(2 * r, 2 * r),
            style = Stroke(if (saved) 2.dp.toPx() else thin * 1.6f)
        )
        rotate(a, p) {
            val tip = p.x + r + thin * 3
            val d = r * .045f
            drawPath(Path().apply {
                moveTo(tip, p.y)
                lineTo(tip + d, p.y + d * .65f)
                lineTo(tip + d, p.y - d * .65f)
                close()
            }, ink)
        }
    }
    for (n in listOf(0f, 180f)) {
        drawLine(ink.copy(.48f), point(n, r * 1.115f), point(n, size.width * .46f), thin)
        val marker = point(n, size.width * .46f)
        drawLine(ink.copy(.78f), marker - Offset(0f, r * .027f), marker + Offset(0f, r * .027f), thin)
    }
}

// Draw in equatorial coordinates. The near and far ring halves sandwich the globe.
private fun DrawScope.saturn(radius: Float) {
    val origin = Offset.Zero
    glow(Offset(-.5f * radius, -.48f * radius), radius * 1.24f, Color(0x9982CFFF))
    scale(radius / 100f, radius / 100f, origin) {
        rings(near = false)
        scale(1f, .915f, origin) {
            val globe = Path().apply { addOval(androidx.compose.ui.geometry.Rect(origin, 100f)) }
            clipPath(globe) {
                drawCircle(
                    Brush.verticalGradient(
                        0f to Color(0xFF9D9BC2), .12f to Color(0xFFD1C4BA),
                        .24f to Color(0xFFF2DBB6), .33f to Color(0xFFCC9988),
                        .38f to Color(0xFFE9C4A0), .54f to Color(0xFFFFE5B4),
                        .58f to Color(0xFFDAA688), .72f to Color(0xFFD1A79A),
                        .92f to Color(0xFF9786A2), 1f to Color(0xFF48466E),
                        startY = -100f, endY = 100f
                    ), 100f, origin
                )
                // Latitude bands bow toward the observer at the rings' inclination.
                val rng = Random(548)
                for (i in -103..98) {
                    val y = i.toFloat()
                    val offset = 23f * (1f - .53f * y * y / 10000f)
                    val color = if (rng.nextBoolean()) Color(0xFFFFEFBE) else Color(0xFF61405C)
                    val stripe = Path().apply {
                        moveTo(-102f, y)
                        cubicTo(-61f, y + offset, 61f, y + offset, 102f, y)
                    }
                    val strength = when (i) {
                        -80, -65, -50, -36, -30, -11, 14, 49, 52 -> .28f
                        else -> rng.nextFloat() * .14f
                    }
                    drawPath(stripe, color.copy(strength), style = Stroke(.5f + rng.nextFloat() * 1.9f))
                }
                drawCircle(
                    Brush.radialGradient(
                        0f to Color(0xADFFF7D6), .28f to Color(0x60FFE7CA),
                        .54f to Color(0x16412D54), .70f to Color(0x98302B54),
                        .85f to Color(0xF2141A3B), 1f to Color(0xFF0B1736),
                        center = Offset(-56f, -55f), radius = 172f
                    ), 100f, origin
                )
                drawCircle(
                    Brush.radialGradient(
                        0f to Color.Transparent, .90f to Color.Transparent,
                        .98f to Color(0x2961AFF0), 1f to Color(0x88BBDDFF),
                        center = origin, radius = 100f
                    ), 100f, origin
                )
                // Shadow of the ring system on the lower atmosphere.
                translate(6f, 14f) {
                    scale(1f, .285f, origin) {
                        drawArc(Color(0x8016173A), 0f, 180f, false,
                            Offset(-166f, -166f), Size(332f, 332f), style = Stroke(58f))
                        drawArc(Color(0x66221A35), 0f, 180f, false,
                            Offset(-204f, -204f), Size(408f, 408f), style = Stroke(7f))
                    }
                }
            }
            drawArc(
                Brush.linearGradient(
                    listOf(Color(0x00FFFEE3), Color(0xFFFFF8DB), Color(0x00FFFBE5)),
                    Offset(-100f, 0f), Offset(0f, -100f)
                ), 165f, 139f, false, Offset(-100f, -100f), Size(200f, 200f), style = Stroke(1.35f)
            )
        }
        rings(near = true)
    }
}

private fun DrawScope.rings(near: Boolean) {
    val start = if (near) 0f else 180f
    val shade = if (near) Color(0xFF7E80AB) else Color(0xFF484A76)
    val warm = Brush.linearGradient(
        0f to Color(0xFFE6E8FF), .12f to Color(0xFFFFE7BE),
        .45f to Color(0xFFFED8AA), .76f to shade, 1f to Color(0xFFBDD6FE),
        start = Offset(-222f, 0f), end = Offset(222f, 0f)
    )
    val ice = Brush.linearGradient(
        listOf(Color(0xFFBDD6FF), Color(0xFFFFF7E8), Color(0xFF929AC2), Color(0xFFAEC7EA)),
        Offset(-219f, 0f), Offset(219f, 0f)
    )
    scale(1f, .265f, Offset.Zero) {
        fun band(inner: Float, outer: Float, alpha: Float, cool: Boolean = false) {
            val r = (inner + outer) * .5f
            drawArc(
                if (cool) ice else warm, start, 180f, false, Offset(-r, -r),
                Size(2 * r, 2 * r), alpha = alpha, style = Stroke(outer - inner)
            )
        }
        band(116f, 132f, .28f, true)
        band(131f, 142f, .49f)
        band(142f, 178f, .87f)
        band(179f, 184f, .94f, true)
        band(190f, 209f, .68f, true)
        band(210f, 215f, .79f, true)
        band(220f, 221.4f, .88f, true)
        val random = Random(71)
        for (i in 126..214 step 2) {
            if (i in 184..189) continue
            val r = i.toFloat()
            val shadeLine = if (random.nextBoolean()) Color(0xFFFFF7E5) else Color(0xFF171537)
            drawArc(
                shadeLine.copy(.16f + random.nextFloat() * .42f), start, 180f, false,
                Offset(-r, -r), Size(r * 2, r * 2), style = Stroke(.7f + random.nextFloat() * .8f)
            )
        }
    }
}
