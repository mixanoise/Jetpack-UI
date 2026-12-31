package lab.duet.lunabefore

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import kotlin.random.Random

private class Optics(val dark: Boolean, val saved: Boolean, val narrow: Boolean) {
    val bg = if (dark) Color(0xFF080E21) else Color(0xFFF3F6FF)
    val surface = if (dark) Color(0xFF121C38) else Color.White
    val ink = if (dark) Color(0xFFF4F7FF) else Color(0xFF101C3E)
    val body = if (dark) Color(0xFFD7E2FC) else Color(0xFF2E4067)
    val dim = if (dark) Color(0xFF9BAED3) else Color(0xFF53678C)
    val ice = if (dark) Color(0xFF9BD8FF) else Color(0xFF235BB2)
    val violet = if (dark) Color(0xFFB2BDFF) else Color(0xFF4149C1)
    val mint = if (dark) Color(0xFF86F2D4) else Color(0xFF006B59)
    val key = if (saved) mint else ice
    val line = dim.copy(alpha = if (dark) .23f else .22f)
    val pad = if (narrow) 16.dp else 22.dp
    val inside = if (narrow) 16.dp else 21.dp
    val filled = if (saved) mint else if (dark) Color(0xFFBDD7FF) else Color(0xFF284FB4)
    val onFilled = if (dark) Color(0xFF081631) else Color.White
}

private val ScopeColors = staticCompositionLocalOf { Optics(true, false, false) }

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var recorded by rememberSaveable { mutableStateOf(initialActive) }
    val listScroll = rememberScrollState()
    val detailScroll = rememberScrollState()
    BackHandler(enabled = detail) { detail = false }
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val narrow = maxWidth < 370.dp
        val p = remember(dark, recorded, narrow) { Optics(dark, recorded, narrow) }
        val width = minOf(maxWidth, 510.dp)
        val height = maxHeight
        Box(Modifier.matchParentSize().background(p.bg))
        CompositionLocalProvider(ScopeColors provides p) {
            if (detail) {
                Column(
                    Modifier.width(width).verticalScroll(detailScroll).heightIn(min = height)
                ) {
                    PlanetScreen(width, height, { detail = false }, { recorded = !recorded })
                }
            } else {
                Column(
                    Modifier.width(width).verticalScroll(listScroll).heightIn(min = height)
                        .padding(horizontal = p.pad)
                ) {
                    NightScreen(width) { detail = true }
                }
            }
        }
    }
}

@Composable
private fun Label(
    id: Int,
    size: Int,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    spacing: Float = 0f,
    modifier: Modifier = Modifier
) {
    BasicText(
        text = stringResource(id),
        modifier = modifier,
        style = TextStyle(
            color = color, fontSize = size.sp, fontWeight = weight,
            letterSpacing = spacing.sp, lineHeight = (size + 5).sp,
            fontFeatureSettings = "tnum"
        )
    )
}

@Composable
private fun Modifier.button(hint: String? = null, click: () -> Unit): Modifier =
    this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null, role = Role.Button, onClickLabel = hint, onClick = click
    )

@Composable
private fun NightScreen(width: Dp, onOpen: () -> Unit) {
    val p = ScopeColors.current
    Row(Modifier.fillMaxWidth().padding(top = 23.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Mark.Phase, 30, p.violet)
        Spacer(Modifier.width(8.dp))
        Label(R.string.lunabefore_phase, 17, p.ink, FontWeight.Bold, 3.1f)
        Spacer(Modifier.weight(1f))
        Icon(Mark.Location, 17, p.ice)
        Spacer(Modifier.width(5.dp))
        Label(R.string.lunabefore_village, 16, p.body, FontWeight.Medium)
    }
    Row(Modifier.fillMaxWidth().padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        Label(
            R.string.lunabefore_night, if (p.narrow) 30 else 37, p.ink,
            FontWeight.SemiBold, -1.1f, Modifier.weight(1f)
        )
        Label(R.string.lunabefore_august, if (p.narrow) 15 else 17, p.dim, FontWeight.Medium)
    }
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Mark.Clear, 24, p.ice)
        Spacer(Modifier.width(9.dp))
        Label(R.string.lunabefore_clear_sky, 17, p.body)
        Canvas(Modifier.weight(1f).padding(horizontal = 15.dp).height(13.dp)) {
            val step = size.width / 28f
            for (i in 0..28) {
                val x = i * step
                val color = if (i < 25) lerp(p.violet, p.ice, i / 24f) else p.dim.copy(.33f)
                drawLine(color, Offset(x, 0f), Offset(x, size.height), 1.7.dp.toPx(), StrokeCap.Round)
            }
        }
        Label(R.string.lunabefore_chance, 19, p.ice, FontWeight.SemiBold)
    }
    Spacer(Modifier.height(24.dp))
    Feature(width - p.pad * 2f, onOpen)
    Spacer(Modifier.height(26.dp))
    Label(R.string.lunabefore_others, 24, p.ink, FontWeight.SemiBold, -.45f)
    Spacer(Modifier.height(7.dp))
    CompanionRow(true)
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(p.line))
    CompanionRow(false)
    Spacer(Modifier.height(21.dp))
    Journal()
    Spacer(Modifier.height(22.dp))
}

@Composable
private fun Feature(width: Dp, onOpen: () -> Unit) {
    val p = ScopeColors.current
    val shape = RoundedCornerShape(27.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .border(1.dp, if (p.saved) p.mint.copy(.75f) else p.violet.copy(.29f), shape)
            .testTag("open").button(click = onOpen)
    ) {
        Sky(Modifier.matchParentSize(), full = false)
        Column(Modifier.fillMaxWidth().padding(horizontal = p.inside)) {
            Box(Modifier.fillMaxWidth().height(width * .68f + if (p.narrow) 10.dp else 0.dp)) {
                Row(
                    Modifier.padding(top = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (p.saved) {
                        Icon(Mark.Done, 21, p.mint)
                        Spacer(Modifier.width(8.dp))
                        Label(R.string.lunabefore_recorded, 17, p.mint, FontWeight.SemiBold)
                    } else {
                        Icon(Mark.Target, 20, p.ice)
                        Spacer(Modifier.width(8.dp))
                        Label(R.string.lunabefore_highlight, 13, p.ice, FontWeight.SemiBold, 1.7f)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(R.string.lunabefore_saturn, 35, p.ink, FontWeight.SemiBold, -.7f)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(44.dp).background(p.filled, CircleShape), Alignment.Center) {
                    Icon(Mark.Open, 24, p.onFilled)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 11.dp, bottom = 21.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val font = if (p.narrow) 15 else 17
                Reading(R.string.lunabefore_saturn_time, Mark.Clock, font)
                DividerTick(15)
                Reading(R.string.lunabefore_southeast, Mark.Direction, font)
                DividerTick(15)
                Reading(R.string.lunabefore_saturn_up, Mark.Angle, font)
            }
        }
    }
}

@Composable
private fun DividerTick(height: Int) {
    Spacer(Modifier.width(1.dp).height(height.dp).background(ScopeColors.current.dim.copy(.36f)))
}

@Composable
private fun Reading(id: Int, mark: Mark, font: Int) {
    val p = ScopeColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(mark, font + 2, p.key)
        Spacer(Modifier.width(if (p.narrow) 4.dp else 7.dp))
        Label(id, font, p.ink, FontWeight.Medium)
    }
}

@Composable
private fun CompanionRow(star: Boolean) {
    val p = ScopeColors.current
    val font = if (p.narrow) 15 else 17
    Row(Modifier.fillMaxWidth().heightIn(min = 86.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(if (p.narrow) 48.dp else 59.dp)) {
            if (star) vega(p) else moon(p)
        }
        Column(Modifier.weight(1f).padding(start = if (p.narrow) 7.dp else 13.dp)) {
            Label(if (star) R.string.lunabefore_vega else R.string.lunabefore_moon, font + 3, p.ink, FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Label(if (star) R.string.lunabefore_star else R.string.lunabefore_satellite, font - 2, p.dim)
        }
        Reading(if (star) R.string.lunabefore_vega_time else R.string.lunabefore_moon_time, Mark.Clock, font)
        Spacer(Modifier.width(if (p.narrow) 12.dp else 23.dp))
        Box(Modifier.width(if (p.narrow) 49.dp else 59.dp)) {
            Reading(if (star) R.string.lunabefore_vega_up else R.string.lunabefore_moon_up, Mark.Angle, font)
        }
    }
}

@Composable
private fun Journal() {
    val p = ScopeColors.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (p.saved) p.mint.copy(.11f) else p.surface)
            .border(1.dp, if (p.saved) p.mint.copy(.39f) else p.line, shape)
            .padding(horizontal = 16.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Mark.Book, 21, if (p.saved) p.mint else p.violet)
        Spacer(Modifier.width(9.dp))
        Label(R.string.lunabefore_journal, 17, p.body, FontWeight.Medium)
        Row(Modifier.weight(1f).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { index ->
                Spacer(Modifier.weight(1f).height(5.dp)
                    .background(if (index == 0 && p.saved) p.mint else p.dim.copy(.25f), CircleShape))
            }
        }
        Label(if (p.saved) R.string.lunabefore_one_done else R.string.lunabefore_none_done, 17,
            if (p.saved) p.mint else p.ink, FontWeight.SemiBold)
    }
}

@Composable
private fun PlanetScreen(width: Dp, height: Dp, onBack: () -> Unit, onAction: () -> Unit) {
    val p = ScopeColors.current
    val backLabel = stringResource(R.string.lunabefore_return_night)
    val breathingRoom = ((height - width * .90f - 454.dp) * .25f).coerceIn(0.dp, 12.dp)
    Box(Modifier.fillMaxWidth().height(width * .90f)) {
        Sky(Modifier.matchParentSize(), full = true)
        Row(
            Modifier.fillMaxWidth().padding(start = p.pad, end = p.pad, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(p.surface.copy(.7f))
                    .border(1.dp, p.dim.copy(.33f), CircleShape)
                    .semantics { contentDescription = backLabel }
                    .testTag("back").button(click = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Mark.Back, 24, p.ink)
            }
            Spacer(Modifier.weight(1f))
            Icon(Mark.Location, 17, p.ice)
            Spacer(Modifier.width(5.dp))
            Label(R.string.lunabefore_village, 16, p.body, FontWeight.Medium)
            Spacer(Modifier.width(11.dp))
            Spacer(Modifier.size(3.dp).background(p.dim, CircleShape))
            Spacer(Modifier.width(11.dp))
            Label(R.string.lunabefore_august, 16, p.body, FontWeight.Medium)
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = p.pad)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(R.string.lunabefore_saturn, 40, p.ink, FontWeight.SemiBold, -1.15f)
            Spacer(Modifier.weight(1f))
            Icon(Mark.Clock, 23, p.key)
            Spacer(Modifier.width(9.dp))
            Label(R.string.lunabefore_saturn_time, 25, p.key, FontWeight.Medium)
        }
        Spacer(Modifier.height(23.dp + breathingRoom))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Metric(R.string.lunabefore_bearing, R.string.lunabefore_southeast, Mark.Direction)
            DividerTick(35)
            Metric(R.string.lunabefore_altitude, R.string.lunabefore_saturn_up, Mark.Angle)
            DividerTick(35)
            Metric(R.string.lunabefore_azimuth, R.string.lunabefore_saturn_az, Mark.Compass)
        }
        Spacer(Modifier.height(26.dp + breathingRoom))
        WindowCard()
        Row(
            Modifier.fillMaxWidth().padding(top = 24.dp + breathingRoom, bottom = 27.dp + breathingRoom),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Mark.Scope, 36, p.violet)
            Spacer(Modifier.width(16.dp))
            Label(R.string.lunabefore_tip, 17, p.body, modifier = Modifier.weight(1f))
        }
        val caption = if (p.saved) R.string.lunabefore_recorded else R.string.lunabefore_record
        Row(
            Modifier.fillMaxWidth().heightIn(min = 62.dp).clip(RoundedCornerShape(20.dp))
                .background(p.filled)
                .testTag("action")
                .button(if (p.saved) stringResource(R.string.lunabefore_undo_record) else null, onAction)
                .padding(vertical = 13.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(if (p.saved) Mark.Done else Mark.Add, 25, p.onFilled)
            Spacer(Modifier.width(11.dp))
            Label(caption, if (p.narrow) 17 else 19, p.onFilled, FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Metric(title: Int, value: Int, mark: Mark) {
    val p = ScopeColors.current
    Column {
        Label(title, if (p.narrow) 14 else 16, p.dim)
        Spacer(Modifier.height(7.dp))
        Reading(value, mark, if (p.narrow) 17 else 20)
    }
}

@Composable
private fun WindowCard() {
    val p = ScopeColors.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(p.surface)
            .border(1.dp, if (p.saved) p.mint.copy(.44f) else p.line, shape)
            .padding(horizontal = p.inside, vertical = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val s = if (p.narrow) 15 else 17
            Label(R.string.lunabefore_window_title, s, p.ink, FontWeight.Medium, modifier = Modifier.weight(1f))
            Label(R.string.lunabefore_window_range, s, p.key, FontWeight.SemiBold)
        }
        Spacer(Modifier.height(16.dp))
        Canvas(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(34.dp)) {
            fun minute(m: Int) = size.width * m / 90f
            val low = minute(20)
            val high = minute(70)
            val observation = Offset(minute(40), center.y)
            drawLine(p.dim.copy(.44f), Offset(0f, center.y), Offset(size.width, center.y), 1.dp.toPx())
            for (m in 0..90 step 2) {
                val major = m % 30 == 0
                val dy = when { major -> 12.dp; m % 10 == 0 -> 8.dp; else -> 4.dp }.toPx()
                val tint = if (m in 20..70) p.key else p.dim
                drawLine(tint.copy(if (major) .95f else .55f),
                    Offset(minute(m), center.y - dy), Offset(minute(m), center.y + dy), 1.dp.toPx())
            }
            drawLine(p.key.copy(.13f), Offset(low, center.y), Offset(high, center.y),
                14.dp.toPx(), StrokeCap.Round)
            drawLine(p.key, Offset(low, center.y), Offset(high, center.y),
                3.dp.toPx(), StrokeCap.Round)
            halo(observation, 18.dp.toPx(), p.key.copy(.72f))
            drawCircle(p.surface, 7.dp.toPx(), observation)
            drawCircle(p.key, 5.dp.toPx(), observation)
            drawCircle(Color.White, 2.dp.toPx(), observation)
        }
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Label(R.string.lunabefore_midnight, 14, p.dim)
            Label(R.string.lunabefore_half_past, 14, p.dim)
            Label(R.string.lunabefore_one, 14, p.dim)
            Label(R.string.lunabefore_one_half, 14, p.dim)
        }
    }
}

private enum class Mark {
    Phase, Location, Clear, Target, Back, Open, Clock, Direction, Angle, Compass, Scope, Book, Add, Done
}

@Composable
private fun Icon(mark: Mark, extent: Int, tint: Color) {
    Canvas(Modifier.size(extent.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            val width = 1.75f
            val pen = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun line(x: Float, y: Float, u: Float, v: Float) =
                drawLine(tint, Offset(x, y), Offset(u, v), width, StrokeCap.Round)
            fun ring(radius: Float) = drawCircle(tint, radius, Offset(12f, 12f), style = pen)
            fun contour(block: Path.() -> Unit) = drawPath(Path().apply(block), tint, style = pen)
            when (mark) {
                Mark.Phase -> {
                    rotate(-27f, Offset(12f, 12f)) {
                        drawCircle(tint, 9.25f, Offset(12f, 12f), style = Stroke(1.35f))
                        drawArc(tint, 90f, 180f, true, Offset(4.7f, 4.7f), Size(14.6f, 14.6f))
                        drawOval(tint, Offset(-.5f, 9.3f), Size(25f, 5.4f), style = Stroke(1.2f))
                    }
                }
                Mark.Location -> {
                    contour {
                        moveTo(12f, 22f)
                        cubicTo(10f, 19.6f, 4.5f, 14.8f, 4.5f, 9.5f)
                        cubicTo(4.5f, -.5f, 19.5f, -.5f, 19.5f, 9.5f)
                        cubicTo(19.5f, 14.8f, 14f, 19.6f, 12f, 22f)
                    }
                    drawCircle(tint, 2.6f, Offset(12f, 9.6f), style = pen)
                }
                Mark.Clear -> {
                    contour {
                        moveTo(14.2f, 3f)
                        cubicTo(6f, 3f, 2.4f, 12.1f, 7.5f, 17.8f)
                        cubicTo(11.4f, 22.3f, 19.1f, 21.6f, 21.6f, 15.1f)
                        cubicTo(13.9f, 16.1f, 9.8f, 8.3f, 14.2f, 3f)
                        close()
                    }
                    line(18.6f, 4.2f, 18.6f, 9.1f)
                    line(16.2f, 6.65f, 21f, 6.65f)
                    drawCircle(tint, 1f, Offset(2.5f, 5f))
                }
                Mark.Target -> {
                    ring(7.7f)
                    ring(2f)
                    repeat(4) { rotate(it * 90f, Offset(12f, 12f)) { line(12f, 1.4f, 12f, 6.3f) } }
                }
                Mark.Back, Mark.Open -> {
                    rotate(if (mark == Mark.Back) 180f else 0f, Offset(12f, 12f)) {
                        line(4f, 12f, 20f, 12f)
                        line(13.5f, 5.5f, 20f, 12f)
                        line(13.5f, 18.5f, 20f, 12f)
                    }
                }
                Mark.Clock -> {
                    ring(9.4f)
                    line(12f, 6.3f, 12f, 12.2f)
                    line(12f, 12.2f, 16f, 14.6f)
                }
                Mark.Direction -> {
                    rotate(132f, Offset(12f, 12f)) {
                        val arrow = Path().apply {
                            moveTo(12f, 1.5f)
                            lineTo(20f, 20.5f)
                            lineTo(12f, 16.5f)
                            lineTo(4f, 20.5f)
                            close()
                        }
                        drawPath(arrow, tint.copy(.24f))
                        drawPath(arrow, tint, style = pen)
                    }
                }
                Mark.Angle -> {
                    line(2.5f, 18.8f, 21.5f, 18.8f)
                    line(2.5f, 18.8f, 19f, 5f)
                    drawArc(tint, -39f, 39f, false, Offset(-8f, 8.3f), Size(21f, 21f), style = pen)
                }
                Mark.Compass -> {
                    ring(9.7f)
                    contour {
                        moveTo(16.5f, 7.5f)
                        lineTo(13.7f, 13.7f)
                        lineTo(7.5f, 16.5f)
                        lineTo(10.3f, 10.3f)
                        close()
                    }
                }
                Mark.Scope -> {
                    rotate(-24f, Offset(12f, 10f)) {
                        drawRect(tint, Offset(7f, 6f), Size(14f, 6f), style = Stroke(1.35f))
                        drawRect(tint, Offset(2f, 7.5f), Size(5f, 3f), style = Stroke(1.35f))
                        line(21f, 5f, 21f, 13f)
                    }
                    line(12f, 12.5f, 7f, 21.5f)
                    line(12f, 12.5f, 17f, 21.5f)
                    line(12f, 12.5f, 12f, 20f)
                }
                Mark.Book -> {
                    drawRoundRect(tint, Offset(4f, 2.5f), Size(16f, 19f),
                        androidx.compose.ui.geometry.CornerRadius(2.5f), style = pen)
                    line(8f, 3f, 8f, 21f)
                    line(11.5f, 8f, 16.5f, 8f)
                    line(11.5f, 12f, 14.5f, 12f)
                }
                Mark.Add -> {
                    ring(9.3f)
                    line(8f, 12f, 16f, 12f)
                    line(12f, 8f, 12f, 16f)
                }
                Mark.Done -> {
                    ring(9.3f)
                    line(7.7f, 12f, 10.7f, 15.1f)
                    line(10.7f, 15.1f, 16.9f, 8.9f)
                }
            }
        }
    }
}

private fun DrawScope.halo(at: Offset, radius: Float, color: Color) {
    drawCircle(Brush.radialGradient(
        listOf(color, color.copy(alpha = 0f)), center = at, radius = radius
    ), radius, at)
}

private fun DrawScope.flare(at: Offset, length: Float, color: Color) {
    repeat(4) { ray ->
        rotate(ray * 90f, at) {
            val end = Offset(at.x, at.y - length)
            drawLine(
                Brush.linearGradient(listOf(color, color.copy(0f)), start = at, end = end),
                at, end, max(.55.dp.toPx(), length * .045f), StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.vega(p: Optics) {
    val r = size.minDimension / 2f
    val at = center
    halo(at, r, if (p.dark) Color(0xDA5867FF) else Color(0xC3456BF4))
    halo(at, .65f * r, Color(0xFF469FFF))
    halo(at, .36f * r, Color(0xFF94EEFF))
    rotate(19f, at) {
        flare(at, r, Color.White)
        rotate(45f, at) { flare(at, r * .57f, Color.White.copy(.7f)) }
    }
    drawCircle(Color.White, .115f * r, at)
    drawCircle(p.ice, .024f * r, at + Offset(.55f * r, -.51f * r))
    drawCircle(p.violet, .03f * r, at + Offset(-.61f * r, -.33f * r))
}

private fun DrawScope.moon(p: Optics) {
    val r = size.minDimension * .355f
    val at = center
    halo(at, 1.45f * r, p.violet.copy(.46f))
    val seed = Random(72)
    translate(at.x, at.y) {
        rotate(-24f, Offset.Zero) {
            clipPath(Path().apply { addOval(Rect(Offset.Zero, r)) }) {
                drawCircle(Brush.radialGradient(
                    listOf(Color(0xFFFFF9E7), Color(0xFFCBCED5), Color(0xFF8E98BA)),
                    Offset(-r * .62f, -r * .32f), r * 1.6f
                ), r, Offset.Zero)
                repeat(115) { n ->
                    val x = (seed.nextFloat() * 2f - 1f) * r
                    val y = (seed.nextFloat() * 2f - 1f) * r
                    val d = (.025f + seed.nextFloat() * if (n < 14) .2f else .083f) * r
                    drawCircle(Color(0x66445278), d, Offset(x, y))
                    drawArc(Color(0xAAFFF9EE), 12f, 105f, false,
                        Offset(x - d, y - d), Size(2f * d, 2f * d), style = Stroke(.32f * d))
                }
                val shade = Path().apply {
                    moveTo(0f, -r)
                    cubicTo(.69f * r, -.96f * r, .69f * r, .96f * r, 0f, r)
                    lineTo(r, r)
                    lineTo(r, -r)
                    close()
                }
                drawPath(shade, Color(0xDF263154))
            }
            drawCircle(Color(0x66DAE8FF), r, Offset.Zero, style = Stroke(.6.dp.toPx()))
        }
    }
}

@Composable
private fun Sky(modifier: Modifier, full: Boolean) {
    val p = ScopeColors.current
    Canvas(modifier.clipToBounds()) {
        val w = size.width
        val h = size.height
        val field = if (full) Offset(.50f * w, .524f * w)
            else Offset(.50f * w, .395f * w + if (p.narrow) 9.dp.toPx() else 0f)
        val edge = if (full) p.bg else if (p.dark) Color(0xFF101932) else Color(0xFFE3ECFF)
        val middle = if (p.dark) Color(0xFF1A2B59) else Color(0xFFCBDAF9)
        drawRect(Brush.verticalGradient(
            0f to edge, .43f to middle, 1f to edge, endY = h
        ))
        halo(field - Offset(.29f * w, .05f * w), .50f * w,
            if (p.dark) Color(0x565246AA) else Color(0x438C83FF))
        halo(field + Offset(.28f * w, -.12f * w), .42f * w,
            if (p.dark) Color(0x552177B8) else Color(0x5861C7E6))
        halo(field, .48f * w,
            if (p.saved) p.mint.copy(.22f) else if (p.dark) Color(0x66507CFC) else Color(0x96FFFFFF))
        val seed = Random(4117)
        val star = if (p.dark) Color(0xFFD6EBFF) else Color(0xFF385DAB)
        repeat(if (full) 280 else 213) {
            val at = Offset(w * seed.nextFloat(), h * seed.nextFloat())
            val brightness = seed.nextFloat().pow(4)
            val alpha = (.15f + brightness * .78f) * if (p.dark) 1f else .66f
            if (brightness > .86f) halo(at, 4.dp.toPx(), star.copy(.32f))
            drawCircle(star.copy(alpha), (.34f + .58f * brightness).dp.toPx(), at)
        }
        fun bright(x: Float, y: Float, power: Float) {
            val at = field + Offset(x * w, y * w)
            val radius = w * power
            halo(at, radius * 1.3f, p.ice.copy(.56f))
            flare(at, radius, star)
            drawCircle(if (p.dark) Color.White else star, radius * .10f, at)
        }
        bright(-.348f, -.153f, .026f)
        bright(.367f, .138f, .019f)
        bright(.202f, -.255f, .016f)
        bright(-.214f, .225f, .014f)
        drawRect(Brush.verticalGradient(
            0f to edge, .26f to edge.copy(0f), .65f to edge.copy(0f),
            .92f to edge, 1f to edge, endY = h
        ))
        val radius = when {
            full && p.narrow -> .28f
            full -> .306f
            p.narrow -> .25f
            else -> .27f
        } * w
        reticle(field, radius, p.key, full)
        val body = (if (full) .211f else .193f) * w
        translate(field.x, field.y) {
            rotate(-21f, Offset.Zero) {
                saturn(body, p.dark)
            }
        }
    }
}

private fun DrawScope.reticle(at: Offset, r: Float, color: Color, full: Boolean) {
    val hair = .62.dp.toPx()
    drawCircle(color.copy(.34f), r, at, style = Stroke(hair))
    if (full) drawCircle(color.copy(.16f), r * 1.12f, at, style = Stroke(hair))
    repeat(120) { i ->
        val angle = i * PI / 60.0
        val ray = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        val span = when {
            i % 30 == 0 -> .095f
            i % 10 == 0 -> .060f
            i % 5 == 0 -> .036f
            else -> .018f
        }
        val opacity = if (i % 10 == 0) .91f else .45f
        drawLine(color.copy(opacity), at + ray * (r * 1.014f),
            at + ray * (r * (1.014f + span)), if (i % 10 == 0) hair * 1.8f else hair)
    }
    repeat(2) { side ->
        rotate(side * 180f, at) {
            val end = at.x + size.width * .436f
            drawLine(color.copy(.60f), Offset(at.x + r * .9f, at.y), Offset(end, at.y), hair)
            drawCircle(color, hair * 2f, Offset(end, at.y))
            for (i in 0..4) {
                val x = end - (.024f * size.width * (i + 1))
                val dy = if (i == 2) .047f * r else .022f * r
                drawLine(color.copy(.62f), Offset(x, at.y - dy), Offset(x, at.y + dy), hair)
            }
        }
    }
}

// All distances here are local to the tilted equatorial plane.
private fun DrawScope.saturn(r: Float, dark: Boolean) {
    val origin = Offset.Zero
    val outer = r * 2.32f
    val tilt = .314f
    val ringLight = if (dark) Color(0xFFF8EFDC) else Color(0xFFFFF7DF)
    val dust = if (dark) Color(0xFFBCB6C8) else Color(0xFF797695)
    val rings = Brush.radialGradient(
        0f to dust.copy(0f),
        .478f to dust.copy(0f),
        .510f to dust.copy(.17f),
        .548f to dust.copy(.23f),
        .562f to dust.copy(.47f),
        .573f to dust.copy(.20f),
        .632f to dust.copy(.35f),
        .651f to dust.copy(.24f),
        .658f to dust.copy(.78f),
        .690f to Color(0xFFC0B3AE),
        .741f to Color(0xFFE4D4BD),
        .765f to Color(0xFFD1C4B4),
        .801f to ringLight,
        .836f to Color(0xFFE2D8CA),
        .840f to Color(0xFF797587),
        .846f to Color(0x9917152D),
        .863f to Color(0x701A1B35),
        .869f to ringLight.copy(.94f),
        .918f to Color(0xFFB6ABAA),
        .953f to dust.copy(.84f),
        .958f to Color(0x55362F46),
        .964f to Color(0xFFBEB9C4),
        .985f to Color(0xFF9C93A5),
        .992f to ringLight.copy(.78f),
        .998f to dust.copy(.1f),
        1f to dust.copy(0f),
        center = origin,
        radius = outer
    )
    fun band(distance: Float, width: Float, color: Color, front: Boolean) {
        val d = distance * outer
        drawArc(color, if (front) 0f else 180f, 180f, false,
            Offset(-d, -d), Size(d * 2f, d * 2f), style = Stroke(width * r))
    }
    fun ringHalf(front: Boolean) {
        scale(1f, tilt, origin) {
            drawArc(rings, if (front) 0f else 180f, 180f, true,
                Offset(-outer, -outer), Size(outer * 2f, outer * 2f))
            val seed = Random(249)
            repeat(116) {
                val q = .524f + .47f * seed.nextFloat()
                val depth = if (q < .66f) .14f else .28f
                val hue = if (seed.nextBoolean()) Color(0xFF3C3241) else Color(0xFFFFF9DE)
                band(q, .0025f + seed.nextFloat() * .009f,
                    hue.copy(seed.nextFloat() * depth), front)
            }
            band(1.023f, .006f, dust.copy(.58f), front)
            band(.643f, .0065f, ringLight.copy(.63f), front)
            if (!front) {
                // The planet cuts off the light on part of the far side of the rings.
                for (i in 0..12) {
                    val median = outer * .823f
                    drawArc(Color(0x1F13152E), 288f + i * .34f, 28f - i * .58f, false,
                        Offset(-median, -median), Size(median * 2f, median * 2f),
                        style = Stroke(.342f * outer))
                }
            }
        }
    }
    halo(origin, r * 1.21f, Color(0x876878B5))
    ringHalf(false)
    val disc = Path().apply { addOval(Rect(origin, r)) }
    clipPath(disc) {
        drawCircle(Brush.verticalGradient(
            listOf(Color(0xFF85777A), Color(0xFFE8D0AD), Color(0xFFB79E83)),
            startY = -r, endY = r
        ), r, origin)
        val layers = listOf(
            -1f to Color(0xFF9F8F8C), -.94f to Color(0xFFB3AA9D),
            -.88f to Color(0xFFB9AA96), -.84f to Color(0xFFD3C1A3),
            -.775f to Color(0xFFCAB7A4), -.755f to Color(0xFFE8D1B0),
            -.685f to Color(0xFFDBBB98), -.627f to Color(0xFFCC9F7C),
            -.592f to Color(0xFFD3AC88), -.568f to Color(0xFFEBD3AF),
            -.478f to Color(0xFFD7BA9C), -.443f to Color(0xFFCD9F81),
            -.373f to Color(0xFFDFB793), -.350f to Color(0xFFF1D8B6),
            -.282f to Color(0xFFEED1AA), -.190f to Color(0xFFFFE5BD),
            -.120f to Color(0xFFF3D3AB), -.103f to Color(0xFFE6BF97),
            -.075f to Color(0xFFF9DFBB), .047f to Color(0xFFE2BFA0),
            .108f to Color(0xFFE6C39B), .176f to Color(0xFFD09F7B),
            .294f to Color(0xFFC99E7F), .348f to Color(0xFFE6C39B),
            .479f to Color(0xFFCA9C79), .538f to Color(0xFFDDB893),
            .616f to Color(0xFFB2957F), .764f to Color(0xFFD4B493),
            .877f to Color(0xFFAD907E), 1f to Color(0xFF786674)
        )
        // Project latitude circles, preserving the curvature and foreshortening of the bands.
        var belt = 1
        val seed = Random(323)
        for (i in -159..152) {
            val y = i / 160f
            val xRadius = sqrt(1f - y * y) * r
            val yRadius = xRadius * tilt
            val corner = Offset(-xRadius, y * r * sqrt(1f - tilt * tilt) - yRadius)
            val extent = Size(xRadius * 2f, yRadius * 2f)
            while (y > layers[belt].first) belt++
            val (a, aColor) = layers[belt - 1]
            val (b, bColor) = layers[belt]
            val pigment = lerp(aColor, bColor, (y - a) / (b - a))
            val contrast = if (seed.nextBoolean()) Color.White else Color(0xFF582A3E)
            val cloud = lerp(pigment, contrast, seed.nextFloat() * .088f)
            drawArc(cloud, 0f, 180f, false, corner, extent, style = Stroke(.018f * r))
            drawArc(contrast.copy(.13f), seed.nextFloat() * 133f, 6f + seed.nextFloat() * 41f,
                false, corner, extent, style = Stroke(.005f * r))
        }
        drawCircle(Brush.radialGradient(
            0f to Color(0xBBFFF9E3),
            .19f to Color(0x79FFEFD3),
            .379f to Color(0x19F8D7B2),
            .48f to Color(0x1C935C53),
            .62f to Color(0x75634146),
            .715f to Color(0xC3332840),
            .781f to Color(0xEF161830),
            .91f to Color(0xFF10182D),
            1f to Color(0xFF2A3856),
            center = Offset(-.48f * r, -.51f * r),
            radius = r * 1.70f
        ), r, origin)
        translate(0f, .105f * r) {
            scale(1f, tilt, origin) {
                band(.77f, .45f, Color(0x951D1B2B), true)
                band(.914f, .155f, Color(0x871A1628), true)
                band(.61f, .09f, Color(0x58433139), true)
            }
        }
        drawCircle(Brush.radialGradient(
            .0f to Color.Transparent, .91f to Color.Transparent,
            .979f to Color(0x224F648D), 1f to Color(0x8892B4DF),
            center = origin, radius = r
        ), r, origin)
    }
    drawArc(Brush.linearGradient(
        listOf(Color(0xDCFFF6CA), Color(0x31FFFFF1)),
        start = Offset(-r * .65f, -r * .72f), end = Offset(.23f * r, .68f * r)
    ), 142f, 180f, false, Offset(-r, -r), Size(2f * r, 2f * r), style = Stroke(.008f * r))
    ringHalf(true)
}
