package lab.duet.formaafter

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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Paper(
    val dark: Boolean, val page: Color, val ink: Color, val muted: Color, val hairline: Color,
    val clay: Color, val positive: Color, val onPositive: Color, val confirmation: Color,
    val guide: Color
)

private val Chalk = Paper(
    false, Color(0xFFF9F7F2), Color(0xFF302B24), Color(0xFF6D645A), Color(0xFFD8D1C5),
    Color(0xFF974A30), Color(0xFF405435), Color(0xFFF8FCED), Color(0xFFE0E9D5),
    Color(0xFF33291F)
)
private val Coal = Paper(
    true, Color(0xFF1D1B18), Color(0xFFF5EEDF), Color(0xFFC8BDAF), Color(0xFF4D473F),
    Color(0xFFF0AC88), Color(0xFFC4DCB0), Color(0xFF22341B), Color(0xFF34472E),
    Color(0xFFF9F3E9)
)
private val LocalPaper = staticCompositionLocalOf { Chalk }
private val PrintCorner = RoundedCornerShape(5.dp)

private object Type {
    private fun serif(size: Int, line: Int) = TextStyle(
        fontFamily = FontFamily.Serif, fontSize = size.sp, lineHeight = line.sp,
        letterSpacing = (-0.35).sp
    )
    private fun sans(size: Int, line: Int, medium: Boolean = false) = TextStyle(
        fontFamily = FontFamily.SansSerif, fontSize = size.sp, lineHeight = line.sp,
        fontWeight = if (medium) FontWeight.Medium else FontWeight.Normal
    )
    val logo = sans(21, 27, true).copy(letterSpacing = 3.1.sp)
    val folio = sans(12, 17, true).copy(letterSpacing = 2.35.sp)
    val display = serif(46, 54).copy(letterSpacing = (-1.2).sp)
    val title = serif(38, 47)
    val lead = serif(29, 35)
    val caption = serif(22, 27)
    val price = sans(20, 26, true)
    val body = sans(17, 25)
    val value = sans(16, 22, true)
    val meta = sans(15, 21)
    val note = sans(15, 21, true)
    val action = sans(18, 24, true).copy(textAlign = TextAlign.Center)
}

@Composable
private fun Label(
    text: String, style: TextStyle, color: Color = LocalPaper.current.ink,
    modifier: Modifier = Modifier
) = BasicText(text, modifier, style.copy(color = color))

@Composable
private fun Rule() = Spacer(
    Modifier.fillMaxWidth().height(1.dp).background(LocalPaper.current.hairline)
)

@Composable
private fun Modifier.control(label: String, accent: Color, onClick: () -> Unit): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val down by interactions.collectIsPressedAsState()
    val focus by interactions.collectIsFocusedAsState()
    return this.drawWithContent {
        drawContent()
        if (down) drawRect(accent.copy(alpha = 0.15f))
        if (focus) drawRect(accent, style = Stroke(5.dp.toPx()))
    }.clickable(
        interactionSource = interactions, indication = null, role = Role.Button,
        onClickLabel = label, onClick = onClick
    )
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var added by rememberSaveable { mutableStateOf(initialActive) }
    val listingScroll = rememberScrollState()
    val up = { detail = false }
    BackHandler(enabled = detail, onBack = up)
    val colors = if (dark) Coal else Chalk
    CompositionLocalProvider(LocalPaper provides colors) {
        Box(
            modifier.fillMaxSize().background(colors.page),
            contentAlignment = Alignment.TopCenter
        ) {
            BoxWithConstraints(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                val margin = if (maxWidth < 360.dp) 16.dp else 22.dp
                val measure = maxWidth.value / LocalDensity.current.fontScale
                val stacked = measure < 340f
                val photoWidth = (maxWidth - margin * 2).coerceAtLeast(1.dp)
                val hero = (maxHeight * 0.42f).coerceIn(photoWidth * 0.8f, photoWidth * 1.08f)
                val plate = (maxHeight * 0.49f).coerceIn(maxWidth * 0.80f, maxWidth * 1.15f)
                if (detail) {
                    Details(added, stacked, plate, margin, up) { added = !added }
                } else {
                    Index(added, stacked, hero, margin, listingScroll) { detail = true }
                }
            }
        }
    }
}

@Composable
private fun Masthead(added: Boolean, stacked: Boolean, margin: Dp, up: (() -> Unit)? = null) {
    val p = LocalPaper.current
    val leading: @Composable () -> Unit = {
        if (up == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Mark(Symbol.Kiln, p.clay, 33.dp)
                Spacer(Modifier.width(10.dp))
                Label(stringResource(R.string.formaafter_forma_brand), Type.logo)
            }
        } else {
            Row(
                Modifier.testTag("back").clip(PrintCorner)
                    .control(stringResource(R.string.formaafter_forma_return), p.clay, up)
                    .heightIn(min = 48.dp).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Mark(Symbol.Back, p.ink, 25.dp)
                Spacer(Modifier.width(10.dp))
                Label(stringResource(R.string.formaafter_forma_title), Type.value)
            }
        }
    }
    val basket: @Composable () -> Unit = {
        val ink = if (added) p.positive else p.muted
        Row(
            Modifier.semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(if (added) Symbol.Full else Symbol.Bag, ink, 22.dp)
            Spacer(Modifier.width(8.dp))
            Label(
                if (added) stringResource(R.string.formaafter_forma_amount, stringResource(R.string.formaafter_forma_price))
                else stringResource(R.string.formaafter_forma_empty),
                if (added) Type.note else Type.meta, ink
            )
        }
    }
    if (stacked) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = margin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            leading()
            basket()
        }
    } else {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = margin).heightIn(min = 62.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            leading()
            basket()
        }
    }
}

@Composable
private fun Index(
    added: Boolean, stacked: Boolean, photo: Dp, margin: Dp, scroll: ScrollState,
    open: () -> Unit
) {
    val p = LocalPaper.current
    Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
        Masthead(added, stacked, margin)
        Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {
            Rule()
            Spacer(Modifier.height(21.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(27.dp).height(1.dp).background(p.clay))
                Spacer(Modifier.width(10.dp))
                Label(stringResource(R.string.formaafter_forma_collection), Type.folio, p.clay)
            }
            Spacer(Modifier.height(3.dp))
            Label(stringResource(R.string.formaafter_forma_title), Type.display,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.testTag("open").fillMaxWidth().clip(PrintCorner)
                    .control(stringResource(R.string.formaafter_forma_read), p.clay, open)
            ) {
                Box {
                    StillLife(Piece.Dune, Modifier.fillMaxWidth().height(photo))
                    if (added) {
                        Row(
                            Modifier.align(Alignment.BottomStart).padding(13.dp)
                                .background(p.positive, PrintCorner)
                                .padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Mark(Symbol.Tick, p.onPositive, 18.dp)
                            Spacer(Modifier.width(7.dp))
                            Label(stringResource(R.string.formaafter_forma_added), Type.note, p.onPositive)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 13.dp, bottom = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Label(stringResource(R.string.formaafter_forma_vase), Type.lead)
                        Spacer(Modifier.height(3.dp))
                        Label(stringResource(
                            R.string.formaafter_forma_summary, stringResource(R.string.formaafter_forma_clay),
                            stringResource(R.string.formaafter_forma_high)
                        ), Type.meta, p.muted)
                        if (stacked) Label(stringResource(R.string.formaafter_forma_price), Type.price)
                    }
                    if (!stacked) {
                        Label(stringResource(R.string.formaafter_forma_price), Type.price)
                        Spacer(Modifier.width(16.dp))
                    }
                    Box(
                        Modifier.size(44.dp).background(p.ink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Mark(Symbol.Open, p.page, 24.dp) }
                }
            }
            Rule()
            Spacer(Modifier.height(19.dp))
            if (stacked) {
                ReferencePiece(Piece.Flax, Modifier.fillMaxWidth(), true)
                Spacer(Modifier.height(20.dp))
                ReferencePiece(Piece.Silt, Modifier.fillMaxWidth(), true)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ReferencePiece(Piece.Flax, Modifier.weight(1f), false)
                    ReferencePiece(Piece.Silt, Modifier.weight(1f), false)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ReferencePiece(piece: Piece, modifier: Modifier, wide: Boolean) {
    val flax = piece == Piece.Flax
    Column(modifier.semantics(mergeDescendants = true) {}) {
        StillLife(piece, Modifier.fillMaxWidth().aspectRatio(if (wide) 1.75f else 1.24f))
        Spacer(Modifier.height(10.dp))
        Label(stringResource(if (flax) R.string.formaafter_forma_bowl else R.string.formaafter_forma_jug), Type.caption)
        Spacer(Modifier.height(2.dp))
        Label(stringResource(if (flax) R.string.formaafter_forma_bowl_price else R.string.formaafter_forma_jug_price),
            Type.meta, LocalPaper.current.muted)
    }
}

@Composable
private fun Details(
    added: Boolean, stacked: Boolean, photo: Dp, margin: Dp, up: () -> Unit, toggle: () -> Unit
) {
    val p = LocalPaper.current
    val cta: @Composable () -> Unit = {
        val fg = if (added) p.positive else p.page
        val bg = if (added) p.confirmation else p.ink
        val label = stringResource(if (added) R.string.formaafter_forma_added else R.string.formaafter_forma_add)
        Row(
            Modifier.testTag("action").fillMaxWidth().clip(PrintCorner)
                .background(bg).border(1.dp, if (added) fg else bg, PrintCorner)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .control(if (added) stringResource(R.string.formaafter_forma_remove) else label, fg, toggle)
                .heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Mark(if (added) Symbol.Tick else Symbol.Bag, fg, 24.dp)
            Spacer(Modifier.width(12.dp))
            Label(label, Type.action, fg)
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Masthead(added, stacked, margin, up)
        Box(Modifier.fillMaxWidth().height(photo)) {
            StillLife(Piece.Study, Modifier.fillMaxSize(), guide = !stacked)
            if (!stacked) HeightGuide(Modifier.align(Alignment.CenterEnd))
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(stringResource(R.string.formaafter_forma_vase), Type.title,
                    modifier = Modifier.weight(1f).semantics { heading() })
                if (!stacked) Label(stringResource(R.string.formaafter_forma_price), Type.price)
            }
            if (stacked) Label(stringResource(R.string.formaafter_forma_price), Type.price)
            Spacer(Modifier.height(12.dp))
            Label(stringResource(R.string.formaafter_forma_description), Type.body, p.muted)
            Spacer(Modifier.height(21.dp))
            Rule()
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                Attribute(R.string.formaafter_forma_material, R.string.formaafter_forma_clay, Modifier.weight(1f))
                Attribute(R.string.formaafter_forma_color, R.string.formaafter_forma_sand, Modifier.weight(1.15f), true)
                if (!stacked) {
                    Attribute(R.string.formaafter_forma_diameter, R.string.formaafter_forma_width, Modifier.weight(0.72f))
                }
            }
            if (stacked) {
                Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Attribute(R.string.formaafter_forma_height, R.string.formaafter_forma_high, Modifier.weight(1f))
                    Attribute(R.string.formaafter_forma_diameter, R.string.formaafter_forma_width, Modifier.weight(1.15f))
                }
            }
            Rule()
            Row(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Mark(Symbol.Parcel, p.clay, 22.dp)
                Spacer(Modifier.width(10.dp))
                Label(stringResource(R.string.formaafter_forma_ship), Type.meta)
            }
            cta()
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun Attribute(name: Int, value: Int, modifier: Modifier, swatch: Boolean = false) {
    val p = LocalPaper.current
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Label(stringResource(name), Type.meta, p.muted)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (swatch) {
                Spacer(Modifier.size(14.dp).background(Color(0xFFCBAF89), CircleShape))
                Spacer(Modifier.width(6.dp))
            }
            Label(stringResource(value), Type.value)
        }
    }
}

@Composable
private fun HeightGuide(modifier: Modifier) {
    val ink = LocalPaper.current.guide
    val height = stringResource(R.string.formaafter_forma_high)
    val heightLabel = stringResource(R.string.formaafter_forma_height_readout, height)
    val hair = Modifier.width(1.dp).background(ink.copy(alpha = 0.62f))
    val cap = Modifier.width(12.dp).height(1.dp).background(ink.copy(alpha = 0.8f))
    Column(
        modifier.fillMaxHeight(0.76f).fillMaxWidth(0.23f)
            .semantics(mergeDescendants = true) { contentDescription = heightLabel },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(cap)
        Spacer(hair.weight(1f))
        Label(height, Type.note, ink, Modifier.padding(vertical = 9.dp))
        Spacer(hair.weight(1f))
        Spacer(cap)
    }
}


private enum class Symbol { Kiln, Bag, Full, Parcel, Open, Back, Tick }

@Composable
private fun Mark(icon: Symbol, ink: Color, side: Dp) {
    Canvas(Modifier.size(side)) {
        val mirrored = (icon == Symbol.Open || icon == Symbol.Back) &&
            layoutDirection == LayoutDirection.Rtl
        scale(if (mirrored) -1f else 1f, 1f, center) {
            scale(size.width / 24f, size.height / 24f, Offset.Zero) {
                val pen = Stroke(1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val check = Path().apply { moveTo(4f, 12f); lineTo(9.5f, 17.5f); lineTo(20f, 6.5f) }
                when (icon) {
                    Symbol.Kiln -> {
                        // The two cut-outs echo the profile of a turned bowl.
                        drawPath(Path().apply {
                            moveTo(1f, 9.6f)
                            cubicTo(1.3f, 5.2f, 5.6f, 1.8f, 12f, 1.8f)
                            lineTo(12f, 9.6f)
                            close()
                            moveTo(13.6f, 2f)
                            cubicTo(18.9f, 2.6f, 22.7f, 5.9f, 23f, 9.6f)
                            lineTo(13.6f, 9.6f)
                            close()
                            moveTo(0.9f, 11.1f); lineTo(23.1f, 11.1f)
                            cubicTo(22.6f, 15.7f, 18f, 19.1f, 12f, 19.1f)
                            cubicTo(6f, 19.1f, 1.4f, 15.7f, 0.9f, 11.1f)
                            close()
                            moveTo(6.8f, 20.4f); lineTo(17.2f, 20.4f)
                            lineTo(18.7f, 22.4f); lineTo(5.3f, 22.4f); close()
                        }, ink)
                    }
                    Symbol.Bag, Symbol.Full -> {
                        val outline = Path().apply {
                            moveTo(4.4f, 7.5f); lineTo(19.6f, 7.5f)
                            lineTo(20.9f, 20.5f)
                            quadraticBezierTo(21f, 21.6f, 19.6f, 21.6f)
                            lineTo(4.4f, 21.6f)
                            quadraticBezierTo(3f, 21.6f, 3.1f, 20.5f)
                            close()
                        }
                        drawPath(outline, ink, style = pen)
                        if (icon == Symbol.Full) drawPath(outline, ink)
                        drawPath(Path().apply {
                            moveTo(8f, 10f); lineTo(8f, 6.6f)
                            cubicTo(8f, 0.5f, 16f, 0.5f, 16f, 6.6f)
                            lineTo(16f, 10f)
                        }, ink, style = pen)
                    }
                    Symbol.Parcel -> drawPath(Path().apply {
                        moveTo(12f, 1.5f); lineTo(21f, 6.5f); lineTo(21f, 17f)
                        lineTo(12f, 22f); lineTo(3f, 17f); lineTo(3f, 6.5f); close()
                        moveTo(3f, 6.5f); lineTo(12f, 11.5f); lineTo(21f, 6.5f)
                        moveTo(12f, 11.5f); lineTo(12f, 22f)
                        moveTo(7.5f, 4f); lineTo(16.5f, 9f); lineTo(16.5f, 13f)
                    }, ink, style = pen)
                    Symbol.Open, Symbol.Back -> {
                        val arrow = Path().apply {
                            moveTo(2.5f, 12f); lineTo(21.5f, 12f)
                            moveTo(13.5f, 4.5f); lineTo(21.5f, 12f); lineTo(13.5f, 19.5f)
                        }
                        scale(if (icon == Symbol.Back) -1f else 1f, 1f, Offset(12f, 12f)) {
                            drawPath(arrow, ink, style = pen)
                        }
                    }
                    Symbol.Tick -> drawPath(check, ink, style = Stroke(
                        2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

private enum class Piece { Dune, Study, Flax, Silt }

// Dimensions below are local drawing units. Each vessel has one uniform scale.
// The wall and the slab have their own projection, independent of the vessel.
@Composable
private fun StillLife(piece: Piece, modifier: Modifier, guide: Boolean = false) {
    val dark = LocalPaper.current.dark
    val vase = piece == Piece.Study || piece == Piece.Dune
    val texture = remember(piece) { Grit(if (vase) 1 else 3) }
    val pot = remember(vase) { if (vase) Relief() else null }
    val alt = stringResource(R.string.formaafter_forma_vase_alt)
    val frame = if (piece == Piece.Study) modifier.clipToBounds() else modifier.clip(PrintCorner)
    Canvas(if (vase) frame.semantics { contentDescription = alt } else frame) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        scale(w / 400f, h / 400f, Offset.Zero) {
            studio(piece, dark, texture)
        }
        val centerX = w * when (piece) {
            Piece.Dune -> 0.548f
            Piece.Study -> if (guide) 0.467f else 0.5f
            Piece.Flax -> 0.49f
            Piece.Silt -> 0.454f
        }
        val base = h * when (piece) {
            Piece.Flax -> 0.802f
            Piece.Silt -> 0.855f
            else -> 0.88f
        }
        val unit = when (piece) {
            Piece.Dune -> h * 0.617f / 240f
            Piece.Study -> h * 0.76f / 240f
            Piece.Flax -> minOf(w * 0.71f / 258f, h * 0.57f / 111f)
            Piece.Silt -> h * 0.73f / 230f
        }
        translate(centerX, base) {
            scale(unit, unit, Offset.Zero) {
                castShadow(piece, dark)
                when (piece) {
                    Piece.Dune, Piece.Study -> translate(0f, -240f) {
                        if (pot != null) dune(pot, texture, piece == Piece.Dune, dark)
                    }
                    Piece.Flax -> translate(0f, -111f) { flax(texture) }
                    Piece.Silt -> translate(0f, -230f) { silt(texture) }
                }
            }
        }
    }
}

private val Burnt = Color(0xFF402210)
private val Cream = Color(0xFFFFF6DA)
private val Night = Color(0xFF170F0A)

private class Grit(private val divisor: Int) {
    private val seed = Random(803)
    private fun scatter(count: Int, side: Float) = List(count / divisor) {
        Offset(seed.nextFloat() * side, seed.nextFloat() * side)
    }
    val wall = scatter(17300, 400f)
    val tooth = scatter(15100, 256f)
    val flecks = scatter(1400, 256f)
    val pits = scatter(460, 256f)
    val highlights = scatter(8800, 256f)
}

private fun DrawScope.grains(texture: Grit, scaleX: Float = 1f, scaleY: Float = 1f) {
    scale(scaleX, scaleY, Offset.Zero) {
        translate(-128f, 0f) {
            drawPoints(texture.tooth, PointMode.Points, Burnt.copy(alpha = 0.23f), 0.64f, StrokeCap.Round)
            drawPoints(texture.highlights, PointMode.Points, Cream.copy(alpha = 0.37f), 0.77f, StrokeCap.Round)
            drawPoints(texture.flecks, PointMode.Points, Night.copy(alpha = 0.37f), 0.98f, StrokeCap.Round)
            translate(-0.32f, 0.72f) {
                drawPoints(texture.pits, PointMode.Points, Cream.copy(alpha = 0.5f), 1.4f, StrokeCap.Round)
            }
            drawPoints(texture.pits, PointMode.Points, Burnt.copy(alpha = 0.72f), 1.33f, StrokeCap.Round)
        }
    }
}

// A soft elliptical pool of light or shade, with no platform blur dependency.
private fun DrawScope.pool(x: Float, y: Float, rx: Float, ry: Float, ink: Color) {
    scale(1f, ry / rx, Offset(x, y)) {
        val gradient = Brush.radialGradient(
            0f to ink, 0.48f to ink.copy(alpha = ink.alpha * 0.54f),
            1f to ink.copy(alpha = 0f), center = Offset(x, y), radius = rx
        )
        drawCircle(gradient, rx, Offset(x, y))
    }
}

private fun DrawScope.studio(piece: Piece, dark: Boolean, texture: Grit) {
    val wall = when {
        dark && piece == Piece.Silt ->
            listOf(Color(0xFF958571), Color(0xFF897865), Color(0xFF735F4A))
        dark -> listOf(Color(0xFF75685A), Color(0xFF51483F), Color(0xFF352F2A))
        piece == Piece.Flax -> listOf(Color(0xFFE3D6C5), Color(0xFFC1AC94), Color(0xFFB39C85))
        piece == Piece.Silt -> listOf(Color(0xFFF2E6D4), Color(0xFFE3D2BC), Color(0xFFDAC3A8))
        else -> listOf(Color(0xFFE1D5C2), Color(0xFFF0E6D5), Color(0xFFCAB59C))
    }
    val seam = when (piece) {
        Piece.Dune -> 282f
        Piece.Study -> 287f
        Piece.Flax -> 231f
        Piece.Silt -> 266f
    }
    drawRect(
        Brush.linearGradient(wall, Offset(15f, 210f), Offset(390f, 40f)),
        size = Size(400f, 400f)
    )
    // Diffuse daylight, broken by a window reveal at the right edge.
    val shade = if (dark) Night.copy(alpha = 0.45f) else Color(0x3F76533B)
    val clear = shade.copy(alpha = 0f)
    drawRect(
        Brush.linearGradient(
            0f to shade.copy(alpha = 0.09f), 0.24f to clear, 0.62f to clear,
            0.68f to shade, 1f to shade,
            start = Offset(0f, 0f),
            end = if (piece == Piece.Flax) Offset(355f, -119f) else Offset(342f, 167f)
        ), size = Size(400f, seam)
    )
    val sun = if (dark) Color(0x29FFDAA5) else Color(0x64FFF9EA)
    pool(48f, 125f, 226f, 220f, sun)
    val slab = if (dark) listOf(Color(0xFF716454), Color(0xFF51483D), Color(0xFF302B25))
        else listOf(Color(0xFFF3EBDE), Color(0xFFE9DCC7), Color(0xFFD3C0A8))
    drawRect(
        Brush.linearGradient(slab, Offset(20f, 380f), Offset(391f, seam)),
        topLeft = Offset(0f, seam), size = Size(400f, 400f - seam)
    )
    drawLine(Color(0x11836549), Offset(0f, seam), Offset(400f, seam), 1f)
    pool(31f, 335f, 235f, 70f, sun.copy(alpha = 0.26f))
    val pores = Random(161)
    repeat(120) {
        val x = 400f * pores.nextFloat()
        val y = seam + (400f - seam) * pores.nextFloat()
        drawOval(Burnt.copy(alpha = pores.nextFloat() * 0.16f), Offset(x, y),
            Size(0.8f + pores.nextFloat() * 4f, 0.38f + pores.nextFloat() * 0.8f))
    }
    drawPoints(texture.wall, PointMode.Points, Night.copy(alpha = 0.075f), 0.84f, StrokeCap.Round)
    translate(1.85f, -3.6f) {
        drawPoints(texture.wall, PointMode.Points, Cream.copy(alpha = 0.14f), 0.87f, StrokeCap.Round)
    }
}

private fun DrawScope.castShadow(piece: Piece, dark: Boolean) {
    val shadow = if (dark) Color(0xFF110B07) else Color(0xFF58351D)
    val wide = if (piece == Piece.Flax) 1.52f else 1f
    pool(98f * wide, -17f, 176f * wide, 33f, shadow.copy(alpha = 0.42f))
    pool(63f * wide, -8f, 103f * wide, 17f, shadow.copy(alpha = 0.56f))
    pool(4f, -4f, 82f * wide, 15f, shadow.copy(alpha = 0.64f))
    pool(0f, -3f, 55f * wide, 8f, Night.copy(alpha = 0.87f))
}


// Sample a potter's profile once. The warp is the angle by which each
// horizontal ring turns from the lip down to the foot.
private class Relief {
    private data class Ring(val radius: Float, val y: Float, val warp: Float, val bow: Float) {
        fun point(angle: Float): Offset {
            val a = (angle + warp).coerceIn(-1.5707964f, 1.5707964f)
            return Offset(sin(a) * radius, y + cos(a) * bow)
        }
    }

    private val rings = mutableListOf<Ring>()
    val shell: Path
    val grooves: List<Path>
    val facets: List<Path>
    val ridges: List<Path>
    val glints: List<Path>

    init {
        var x = 27f
        var y = 3f
        fun ring(r: Float, h: Float) {
            val t = h / 236f
            rings += Ring(
                r, h, 0.41f * cos(t * 4.2f - 0.45f) + 0.08f * sin(t * 7.5f),
                2.9f + t + 1.85f * sin(t * 3.14159f)
            )
        }
        fun arc(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
            for (i in 1..14) {
                val t = i / 14f
                val u = 1f - t
                fun curve(a: Float, b: Float, c: Float, d: Float): Float =
                    u*u*u*a + 3f*u*u*t*b + 3f*u*t*t*c + t*t*t*d
                ring(curve(x, x1, x2, x3), curve(y, y1, y2, y3))
            }
            x = x3
            y = y3
        }
        ring(x, y)
        arc(26.8f, 12f, 25.2f, 23f, 27.2f, 35f)
        arc(29.6f, 52f, 39.2f, 59.4f, 52.7f, 72f)
        arc(68.9f, 87.4f, 80.1f, 107.3f, 80.1f, 137.1f)
        arc(80.1f, 174.5f, 64.3f, 204.2f, 46f, 224.6f)
        arc(42.2f, 228.6f, 43.8f, 230.8f, 43.3f, 234.2f)
        arc(43.2f, 235.2f, 42.3f, 236f, 41.5f, 236f)
        shell = Path().apply {
            moveTo(-27f, 3f)
            for (r in rings) lineTo(-r.radius, r.y)
            cubicTo(-38f, 241.2f, 38f, 241.2f, 41.5f, 236f)
            for (r in rings.asReversed()) lineTo(r.radius, r.y)
            close()
        }
        fun stripe(start: Float, end: Float) = Path().apply {
            val first = rings.first().point(start)
            moveTo(first.x, first.y)
            for (r in rings) {
                val point = r.point(start)
                lineTo(point.x, point.y)
            }
            for (r in rings.asReversed()) {
                val point = r.point(end)
                lineTo(point.x, point.y)
            }
            close()
        }
        val ribs = (-8..8).map { it * (PI.toFloat() / 12f) + 0.016f * sin(it * 13.4f) }
        facets = ribs.map { stripe(it - 0.094f, it) }
        grooves = ribs.map { stripe(it - 0.033f, it + 0.007f) }
        ridges = ribs.map { stripe(it + 0.006f, it + 0.109f) }
        glints = ribs.map { stripe(it + 0.011f, it + 0.039f) }
    }
}

private fun DrawScope.dune(pot: Relief, grit: Grit, bouquet: Boolean, dark: Boolean) {
    val slip = Brush.linearGradient(
        0f to Color(0xFFDABF9A), 0.15f to Color(0xFFEFDBBC),
        0.31f to Color(0xFFF0DEBF), 0.49f to Color(0xFFCFB18B),
        0.68f to Color(0xFFAC845D), 0.86f to Color(0xFF876141),
        1f to Color(0xFFAE8965),
        start = Offset(-82f, 105f), end = Offset(78f, 145f)
    )
    drawPath(pot.shell, slip)
    clipPath(pot.shell) {
        pool(24f, 17f, 28f, 71f, Color(0xCB65482F))
        pool(-13f, 14f, 21f, 70f, Color(0x91FFEDCA))
        pool(-33f, 88f, 94f, 58f, Color(0x96FFF4D9))
        pool(-40f, 160f, 111f, 110f, Color(0x31FFEECC))
        pool(51f, 176f, 67f, 110f, Color(0x4F49290F))
        drawRect(
            Brush.verticalGradient(
                0f to Color(0x00644123), 0.42f to Color(0x05644123),
                0.79f to Color(0x35644123), 0.985f to Color(0x9339210C),
                1f to Color(0xBB371D08), startY = 104f, endY = 240f
            ), Offset(-82f, 104f), Size(164f, 138f)
        )
        pool(-69f, 222f, 58f, 70f, Color(0x55FFD89F))
        pool(78.8f, 157f, 14f, 76f, Color(0x43FFE1B7))
        fun relief(paths: List<Path>, color: Color, strength: Float) {
            val paint = Brush.verticalGradient(
                0f to color.copy(alpha = 0f), 0.17f to color.copy(alpha = strength * 0.12f),
                0.4f to color.copy(alpha = strength * 0.86f), 0.65f to color.copy(alpha = strength),
                0.9f to color.copy(alpha = strength * 0.8f), 1f to color.copy(alpha = 0f),
                startY = 20f, endY = 230f
            )
            paths.forEach { drawPath(it, paint) }
        }
        relief(pot.facets, Burnt, 0.105f)
        relief(pot.grooves, Burnt, 0.15f)
        relief(pot.ridges, Cream, 0.105f)
        relief(pot.glints, Cream, 0.20f)
        grains(grit)
        if (dark) {
            drawRect(Brush.horizontalGradient(
                listOf(Color(0x07825C46), Color(0x3618110A)), -80f, 80f
            ), Offset(-82f, 0f), Size(164f, 241f))
        }
        drawOval(Night.copy(alpha = 0.13f), Offset(-27f, 0.8f), Size(54f, 6.6f))
    }
    drawOval(
        Brush.horizontalGradient(
            listOf(Color(0xFFFFEBCD), Color(0xFFEFD5B4), Color(0xFFAA875B)), -27f, 27f
        ), Offset(-27f, -0.1f), Size(54f, 6.4f)
    )
    drawOval(
        Brush.horizontalGradient(
            listOf(Color(0xFF46301E), Color(0xFF291E13), Color(0xFF937251)), -23f, 23f
        ), Offset(-23.5f, 1.15f), Size(47f, 3.8f)
    )
    if (bouquet) sprigs(dark)
}

// Three cut olive sprigs. Each leaf is split along the vein to catch light
// differently on the rolled edge.
private fun DrawScope.sprigs(dark: Boolean) {
    val stem = if (dark) Color(0xFFE0B47D) else Color(0xFF645038)
    val olive = if (dark) listOf(
        Color(0xFFADA26E), Color(0xFFB3AD83), Color(0xFFC7B889),
        Color(0xFF939664), Color(0xFFD1BC8D), Color(0xFF968055)
    ) else listOf(
        Color(0xFF79713F), Color(0xFF69673D), Color(0xFF91804F),
        Color(0xFF49492B), Color(0xFF9E8C5C), Color(0xFF766235)
    )
    fun twig(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float,
             ex: Float, ey: Float, weight: Float) {
        val line = Path().apply { moveTo(x, y); cubicTo(ax, ay, bx, by, ex, ey) }
        drawPath(line, stem, style = Stroke(weight, cap = StrokeCap.Round))
        translate(-0.4f, -0.2f) {
            drawPath(line, Color(0x6FF7CA83), style = Stroke(weight * 0.35f))
        }
    }
    fun leaf(x: Float, y: Float, dx: Float, dy: Float, width: Float, index: Int) {
        val len = kotlin.math.sqrt(dx*dx + dy*dy)
        val ax = -dy / len * width
        val ay = dx / len * width
        fun blade(b: Float) = Path().apply {
            moveTo(x, y)
            cubicTo(x + dx*0.3f + ax*b, y + dy*0.3f + ay*b,
                x + dx*0.55f + ax*b, y + dy*0.55f + ay*b, x + dx, y + dy)
            quadraticBezierTo(x + dx*0.57f + ax*0.24f, y + dy*0.57f + ay*0.24f, x, y)
            close()
        }
        drawPath(blade(1.26f), olive[index % olive.size])
        drawPath(blade(-0.7f), olive[(index + 2) % olive.size])
        drawPath(Path().apply {
            moveTo(x, y)
            quadraticBezierTo(x + dx*0.57f + ax*0.24f, y + dy*0.57f + ay*0.24f, x + dx, y + dy)
        }, Color(0x82E2C590), style = Stroke(0.4f))
    }
    twig(-8f, 3.8f, -44f, -39f, -93f, -34f, -148f, -24f, 1.7f)
    twig(-55f, -25.7f, -79f, -42f, -87f, -53f, -116f, -56f, 0.9f)
    twig(-86f, -30.8f, -99f, -29f, -122f, -13f, -127f, -4f, 0.75f)
    leaf(-143f, -25f, -27f, 14f, 4.5f, 3)
    leaf(-133f, -26f, -28f, -8f, 4.7f, 1)
    leaf(-116f, -29f, -21f, 14f, 5.1f, 2)
    leaf(-107f, -30f, -21f, -16f, 5.2f, 0)
    leaf(-124f, -8f, -17f, 19f, 5.8f, 1)
    leaf(-112f, -18f, -1f, 22f, 5f, 3)
    leaf(-114f, -56f, -21f, -1f, 3.9f, 0)
    leaf(-94f, -51f, -23f, 4f, 4.5f, 1)
    leaf(-78f, -43f, -8f, -21f, 5.8f, 5)
    leaf(-75f, -30f, -26f, 17f, 5.5f, 3)
    leaf(-58f, -25f, -19f, 25f, 6.5f, 2)
    leaf(-29f, -14f, -35f, 1.5f, 6.6f, 1)

    twig(2.3f, 4f, -7f, -35f, -27f, -66f, -49f, -74f, 1.5f)
    twig(-17f, -43f, -19f, -58f, -13f, -65f, -17f, -79f, 0.82f)
    leaf(-44f, -71f, -23f, -7f, 4f, 1)
    leaf(-38f, -67f, -11f, -22f, 5f, 0)
    leaf(-27f, -57f, -28f, 2f, 5f, 3)
    leaf(-16f, -77f, -8f, -13f, 3.4f, 2)
    leaf(-16f, -62f, 11f, -23f, 4.4f, 4)
    leaf(-12f, -33f, -19f, -11f, 4.5f, 1)
    leaf(-5f, -20f, 5f, -23f, 4f, 5)

    twig(10f, 3.7f, 28f, -23f, 38f, -25f, 61f, -56f, 1.1f)
    leaf(58f, -52f, 10f, -21f, 4.2f, 3)
    leaf(52f, -45f, 23f, -7f, 4.4f, 1)
    leaf(41f, -33f, -1f, -26f, 5.2f, 2)
    leaf(32f, -23f, 28f, -3f, 5.7f, 3)
    leaf(22f, -12f, 0f, -23f, 5.1f, 5)
}


private fun DrawScope.flax(grit: Grit) {
    val wheel = Path().apply {
        moveTo(-59f, 95f)
        lineTo(-57f, 106f)
        cubicTo(-47f, 113f, 49f, 113f, 57f, 106f)
        lineTo(59f, 95f); close()
    }
    drawPath(wheel, Brush.horizontalGradient(
        listOf(Color(0xFFBC9F7E), Color(0xFF907255), Color(0xFF553A23)), -58f, 58f))
    val bowl = Path().apply {
        moveTo(-129f, 22f)
        cubicTo(-120f, 66f, -86f, 94f, -54f, 99f)
        cubicTo(-26f, 104f, 22f, 104f, 54f, 99f)
        cubicTo(89f, 91f, 122f, 65f, 129f, 22f)
        close()
    }
    drawPath(bowl, Brush.horizontalGradient(
        0f to Color(0xFFF2EDD8), 0.26f to Color(0xFFFFFBEC),
        0.49f to Color(0xFFEAE0CC), 0.89f to Color(0xFFAB977B),
        1f to Color(0xFFBDAD94), startX = -129f, endX = 129f
    ))
    clipPath(bowl) {
        drawRect(
            Brush.verticalGradient(listOf(Color(0x00634223), Color(0x92634223)), 42f, 103f),
            Offset(-130f, 42f), Size(260f, 63f)
        )
        grains(grit, 1.02f, 0.51f)
        for (i in 0..1) {
            val shift = if (i == 0) 0f else 8.5f
            val stripe = Path().apply {
                moveTo(-129f, 32f + shift)
                cubicTo(-77f, 63f + shift, 82f, 62f + shift, 129f, 32f + shift)
            }
            drawPath(stripe, Color(0xDF82462C), style = Stroke(if (i == 0) 4.5f else 1.4f))
        }
    }
    drawOval(Color(0xFFFFF8DB), Offset(-129f, 0f), Size(258f, 44f))
    drawOval(
        Brush.horizontalGradient(
            listOf(Color(0xFFAE926E), Color(0xFFDDCCB2), Color(0xFFFFFBE7)), -125f, 125f
        ), Offset(-124f, 2.6f), Size(248f, 38f)
    )
    pool(34f, 27f, 70f, 12f, Color(0x68FFFFF4))
}

private fun DrawScope.silt(grit: Grit) {
    val handle = Path().apply {
        moveTo(36f, 43f)
        cubicTo(93f, 14f, 134f, 46f, 110f, 110f)
        cubicTo(103f, 127f, 87f, 149f, 60f, 169f)
    }
    drawPath(handle, Color(0xFF302219), style = Stroke(23f, cap = StrokeCap.Round))
    translate(-1.8f, -1.7f) {
        drawPath(handle, Brush.verticalGradient(
            listOf(Color(0xFF8E775B), Color(0xFF564535), Color(0xFF34251D)), 21f, 137f
        ), style = Stroke(18.1f, cap = StrokeCap.Round))
    }
    val jug = Path().apply {
        moveTo(-77f, 1f)
        cubicTo(-55f, 8f, -6f, 0.9f, 33f, 5f)
        quadraticBezierTo(46f, 6f, 46f, 12f)
        cubicTo(42f, 37f, 39f, 60f, 51f, 84f)
        cubicTo(70f, 122f, 72f, 160f, 61f, 208f)
        lineTo(58f, 222f)
        cubicTo(50f, 232f, -47f, 232f, -58f, 222f)
        cubicTo(-72f, 180f, -75f, 137f, -55f, 89f)
        cubicTo(-42f, 57f, -39f, 39f, -77f, 7f)
        close()
    }
    drawPath(jug, Brush.horizontalGradient(
        0f to Color(0xFF564A3A), 0.23f to Color(0xFF8F7E68),
        0.41f to Color(0xFF655445), 0.72f to Color(0xFF3A3028),
        0.91f to Color(0xFF2E241E), 1f to Color(0xFF4C4030), startX = -73f, endX = 70f
    ))
    clipPath(jug) {
        pool(-29f, 20f, 20f, 84f, Color(0x60FFEBBB))
        pool(-55f, 120f, 23f, 62f, Color(0x39FFE9C9))
        pool(0f, 224f, 120f, 39f, Color(0xC12D170B))
        for (i in 1..24) {
            val y = i * 8.7f
            drawPath(Path().apply {
                moveTo(-71f, y)
                cubicTo(-51f, y + 16f, 47f, y + 14f, 72f, y)
            }, Color(0x37614E3B), style = Stroke(2.2f))
        }
        grains(grit)
    }
    drawPath(Path().apply {
        moveTo(-77f, 1f)
        cubicTo(-59f, 5f, 29f, -5f, 45f, 9f)
        cubicTo(57f, 22f, -59f, 21f, -77f, 1f)
        close()
    }, Color(0xFFA8967C))
    drawPath(Path().apply {
        moveTo(-66f, 4.3f)
        cubicTo(-35f, 5f, 21f, 0f, 37f, 9f)
        cubicTo(44f, 17f, -44f, 18f, -66f, 4.3f)
        close()
    }, Color(0xFF251B16))
}
