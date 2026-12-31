package lab.duet.formabefore

import lab.duet.R

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*
import kotlin.random.Random

private class Palette(val dark: Boolean) {
    val paper = if (dark) Color(0xFF1C1B18) else Color(0xFFFAF8F3)
    val ink = if (dark) Color(0xFFF8F3E9) else Color(0xFF26231D)
    val grey = if (dark) Color(0xFFC0B8AC) else Color(0xFF6E685E)
    val hair = ink.copy(alpha = .16f)
    val clay = if (dark) Color(0xFFF3AE88) else Color(0xFF974927)
    val moss = if (dark) Color(0xFFBDD0AA) else Color(0xFF39573E)
    val onFill = if (dark) Color(0xFF201F19) else Color(0xFFFFFCF5)
}

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    val p = remember(dark) { Palette(dark) }
    var details by rememberSaveable { mutableStateOf(initialDetail) }
    var added by rememberSaveable { mutableStateOf(initialActive) }
    val catalogScroll = rememberScrollState()
    val back = { details = false }
    BackHandler(enabled = details, onBack = back)

    Box(modifier.fillMaxSize().background(p.paper), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 550.dp).fillMaxSize()) {
            val inset = if (maxWidth >= 390.dp) 21.dp else 16.dp
            val width = maxWidth - inset * 2
            val compact = width.value / LocalDensity.current.fontScale < 324f
            if (details) {
                val portrait = (maxHeight - 424.dp).coerceIn(width * .86f, width * 1.12f)
                Detail(
                    p, inset, compact, portrait, added,
                    onBack = back, onToggle = { added = !added }
                )
            } else {
                Collection(
                    p, inset, compact, added, catalogScroll,
                    open = { details = true }
                )
            }
        }
    }
}

@Composable
private fun Type(
    id: Int, color: Color, size: Int,
    modifier: Modifier = Modifier,
    line: Int = size + 4,
    medium: Boolean = false,
    serif: Boolean = false,
    spacing: Float = 0f
) {
    BasicText(
        stringResource(id),
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size.sp,
            lineHeight = line.sp,
            fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
            fontWeight = if (medium) FontWeight.Medium else FontWeight.Normal,
            letterSpacing = spacing.sp
        )
    )
}

@Composable
private fun Modifier.tap(label: Int, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    return alpha(if (down) .78f else 1f)
        .clickable(
            interactionSource = source, indication = null, role = Role.Button,
            onClickLabel = stringResource(label), onClick = onClick
        )
}

@Composable
private fun Line(p: Palette) {
    Spacer(Modifier.fillMaxWidth().height(1.dp / LocalDensity.current.density).background(p.hair))
}

@Composable
private fun Basket(p: Palette, added: Boolean) {
    val c = if (added) p.moss else p.ink
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Mark(Sign.Bag, c, 22)
        Type(if (added) R.string.formabefore_forma_total else R.string.formabefore_forma_empty, c, 16, medium = added)
    }
}

@Composable
private fun Collection(
    p: Palette, inset: Dp, compact: Boolean, added: Boolean, scroll: ScrollState, open: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = inset)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                if (!compact) {
                    Mark(Sign.Brand, p.clay, 34)
                    Spacer(Modifier.width(9.dp))
                }
                Type(R.string.formabefore_forma_brand, p.ink, if (compact) 18 else 23, medium = true, spacing = 2.6f)
            }
            Basket(p, added)
        }
        Line(p)
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(24.dp).height(1.dp).background(p.clay))
            Spacer(Modifier.width(10.dp))
            Type(R.string.formabefore_forma_series, p.clay, 12, line = 16, medium = true, spacing = 2.2f)
        }
        Spacer(Modifier.height(2.dp))
        Type(R.string.formabefore_forma_name, p.ink, if (compact) 43 else 52, serif = true, spacing = -1.5f)
        Spacer(Modifier.height(16.dp))

        Column(Modifier.fillMaxWidth().testTag("open").tap(R.string.formabefore_forma_open, open)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.085f)) {
                StillLife(Piece.Dune, p.dark, Modifier.matchParentSize())
                if (added) {
                    Row(
                        Modifier.padding(14.dp).background(p.moss, CircleShape)
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Mark(Sign.Tick, p.onFill, 17)
                        Spacer(Modifier.width(6.dp))
                        Type(R.string.formabefore_forma_added, p.onFill, 16, medium = true)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Type(R.string.formabefore_forma_dune, p.ink, 28, serif = true, spacing = -.6f)
                    Spacer(Modifier.height(3.dp))
                    Type(R.string.formabefore_forma_dune_note, p.grey, 17)
                    if (compact) Type(R.string.formabefore_forma_dune_price, p.ink, 19, medium = true)
                }
                if (!compact) {
                    Type(R.string.formabefore_forma_dune_price, p.ink, 21, medium = true)
                    Spacer(Modifier.width(15.dp))
                }
                Box(Modifier.size(46.dp).background(p.ink, CircleShape), contentAlignment = Alignment.Center) {
                    Mark(Sign.Go, p.paper, 24)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Reference(Piece.Flax, p, R.string.formabefore_forma_bowl, R.string.formabefore_forma_bowl_price, Modifier.weight(1f))
            Reference(Piece.Silt, p, R.string.formabefore_forma_jug, R.string.formabefore_forma_jug_price, Modifier.weight(1f))
        }
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun Reference(piece: Piece, p: Palette, name: Int, price: Int, modifier: Modifier) {
    Column(modifier) {
        StillLife(piece, p.dark, Modifier.fillMaxWidth().aspectRatio(1.26f))
        Spacer(Modifier.height(10.dp))
        Type(name, p.ink, 19, medium = true, spacing = -.2f)
        Spacer(Modifier.height(2.dp))
        Type(price, p.grey, 17)
    }
}

@Composable
private fun Detail(
    p: Palette, inset: Dp, compact: Boolean, portrait: Dp, added: Boolean,
    onBack: () -> Unit, onToggle: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = inset)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 66.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier.testTag("back").tap(R.string.formabefore_forma_return, onBack).heightIn(min = 48.dp)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Mark(Sign.Back, p.ink, 23)
                Spacer(Modifier.width(8.dp))
                Type(R.string.formabefore_forma_name, p.ink, 17, medium = true)
            }
            Basket(p, added)
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            StillLife(Piece.Dune, p.dark, Modifier.fillMaxWidth().height(portrait), close = true)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Type(R.string.formabefore_forma_dune, p.ink, if (compact) 33 else 39, Modifier.weight(1f),
                    serif = true, spacing = -1f)
                if (!compact) Type(R.string.formabefore_forma_dune_price, p.ink, 24, medium = true)
            }
            if (compact) Type(R.string.formabefore_forma_dune_price, p.ink, 21, medium = true)
            Spacer(Modifier.height(11.dp))
            Type(R.string.formabefore_forma_description, p.grey, 18, line = 26)
            Spacer(Modifier.height(21.dp))
            Line(p)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                Fact(p, R.string.formabefore_forma_material, R.string.formabefore_forma_grog, Modifier.weight(1.08f))
                Fact(p, R.string.formabefore_forma_color, R.string.formabefore_forma_sand, Modifier.weight(1.35f), true)
                if (!compact) {
                    Fact(p, R.string.formabefore_forma_height, R.string.formabefore_forma_height_value, Modifier.weight(.89f))
                    Fact(p, R.string.formabefore_forma_diameter, R.string.formabefore_forma_diameter_value, Modifier.weight(.9f))
                }
            }
            if (compact) {
                Spacer(Modifier.height(15.dp))
                Row(Modifier.fillMaxWidth()) {
                    Fact(p, R.string.formabefore_forma_height, R.string.formabefore_forma_height_value, Modifier.weight(1.08f))
                    Fact(p, R.string.formabefore_forma_diameter, R.string.formabefore_forma_diameter_value, Modifier.weight(1.35f))
                }
            }
            Spacer(Modifier.height(16.dp))
            Line(p)
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(Sign.Parcel, p.grey, 21)
            Spacer(Modifier.width(9.dp))
            Type(R.string.formabefore_forma_dispatch, p.grey, 16)
        }
        val fill = if (added) p.moss else p.clay
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(fill)
                .testTag("action").tap(if (added) R.string.formabefore_forma_remove else R.string.formabefore_forma_add, onToggle)
                .heightIn(min = 60.dp).padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(if (added) Sign.Tick else Sign.Bag, p.onFill, 23)
            Spacer(Modifier.width(11.dp))
            Type(if (added) R.string.formabefore_forma_added else R.string.formabefore_forma_add, p.onFill, 19, medium = true)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Fact(p: Palette, label: Int, value: Int, modifier: Modifier, swatch: Boolean = false) {
    Column(modifier) {
        Type(label, p.grey, 14)
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (swatch) {
                Box(Modifier.size(14.dp).background(Color(0xFFD1B493), CircleShape))
                Spacer(Modifier.width(5.dp))
            }
            Type(value, p.ink, 16, medium = true)
        }
    }
}

private enum class Sign { Brand, Bag, Go, Back, Tick, Parcel }

@Composable
private fun Mark(sign: Sign, color: Color, side: Int) {
    Canvas(Modifier.size(side.dp)) {
        val unit = size.width / 24f
        scale(unit, unit, Offset.Zero) {
            val outline = Stroke(width = 1.55f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val path = Path()
            when (sign) {
                Sign.Brand -> {
                    drawOval(color, Offset(6.3f, 1.8f), Size(11.4f, 4.8f), style = Stroke(1.35f))
                    for (i in 0..3) {
                        val half = floatArrayOf(8.4f, 10.4f, 10.1f, 7.3f)[i]
                        val y = 7.1f + i * 3.55f
                        path.moveTo(12f - half, y)
                        path.cubicTo(12f - half, y + 5.4f, 12f + half, y + 5.4f, 12f + half, y)
                    }
                }
                Sign.Bag -> {
                    path.moveTo(4.6f, 7.4f)
                    path.lineTo(19.4f, 7.4f)
                    path.lineTo(20.7f, 19.4f)
                    path.quadraticBezierTo(20.8f, 21.4f, 18.5f, 21.4f)
                    path.lineTo(5.5f, 21.4f)
                    path.quadraticBezierTo(3.2f, 21.4f, 3.3f, 19.4f)
                    path.close()
                    path.moveTo(8.1f, 10f)
                    path.lineTo(8.1f, 6f)
                    path.cubicTo(8.1f, 1f, 15.9f, 1f, 15.9f, 6f)
                    path.lineTo(15.9f, 10f)
                }
                Sign.Go, Sign.Back -> {
                    val d = if (sign == Sign.Go) 1f else -1f
                    path.moveTo(12f - d * 9f, 12f)
                    path.lineTo(12f + d * 8.5f, 12f)
                    path.moveTo(12f + d * 2f, 5.5f)
                    path.lineTo(12f + d * 8.5f, 12f)
                    path.lineTo(12f + d * 2f, 18.5f)
                }
                Sign.Tick -> {
                    path.moveTo(3.4f, 12.4f)
                    path.lineTo(9.3f, 18.1f)
                    path.lineTo(20.6f, 6.3f)
                }
                Sign.Parcel -> {
                    path.moveTo(2.8f, 6.8f)
                    path.lineTo(12f, 2.1f)
                    path.lineTo(21.2f, 6.8f)
                    path.lineTo(21.2f, 17.2f)
                    path.lineTo(12f, 21.9f)
                    path.lineTo(2.8f, 17.2f)
                    path.close()
                    path.moveTo(2.8f, 6.8f)
                    path.lineTo(12f, 11.6f)
                    path.lineTo(21.2f, 6.8f)
                    path.moveTo(12f, 11.6f)
                    path.lineTo(12f, 21.9f)
                    path.moveTo(7.4f, 4.5f)
                    path.lineTo(16.6f, 9.2f)
                    path.lineTo(16.6f, 12.1f)
                }
            }
            drawPath(path, color, style = outline)
        }
    }
}

// Radii are measured in thousandths of the vessel height. Each pair is
// (distance down from the rim, radius). The potter's profile also drives
// the opening, support ellipse, surface normals and contact shadows.
private enum class Piece(
    val profile: IntArray, val depth: Float, val resolution: Int,
    val umber: Int, val light: Int
) {
    Dune(
        intArrayOf(
            0, 124, 7, 128, 21, 127, 35, 123, 115, 119, 167, 120,
            196, 125, 220, 138, 253, 170, 307, 229, 360, 273, 411, 301,
            466, 321, 535, 333, 592, 335, 650, 331, 725, 318, 815, 289,
            905, 247, 974, 207, 984, 199, 991, 199, 1000, 194
        ),
        .16f, 740, 0x765941, 0xF8E6C7
    ),
    Flax(
        intArrayOf(
            0, 1250, 24, 1260, 74, 1249, 192, 1217, 365, 1150, 516, 1068,
            649, 954, 765, 800, 839, 635, 872, 486, 893, 466, 973, 460, 1000, 447
        ),
        .255f, 184, 0x8E775E, 0xFFF8E6
    ),
    Silt(
        intArrayOf(
            0, 209, 15, 214, 51, 205, 155, 190, 218, 193, 278, 214,
            352, 273, 425, 339, 502, 382, 590, 401, 675, 399, 785, 371,
            886, 325, 965, 278, 1000, 254
        ),
        .18f, 382, 0x2A1B15, 0xA76543
    );

    val surface by lazy { claySurface(this) }
    val rim get() = profile[1] / 1000f
    val foot get() = profile.last() / 1000f

    // A monotone Hermite spline keeps even a very short lip or foot smooth.
    fun radius(t: Float): Float {
        val a = profile
        fun slope(i: Int) = (a[i + 3] - a[i + 1]).toFloat() / (a[i + 2] - a[i])
        fun tangent(i: Int): Float {
            if (i == 0) return slope(i)
            if (i == a.size - 2) return slope(i - 2)
            val u = slope(i - 2)
            val v = slope(i)
            return if (u * v <= 0f) 0f else 2 * u * v / (u + v)
        }
        val y = t.coerceIn(0f, 1f) * 1000f
        var i = 0
        while (i < a.size - 4 && y > a[i + 2]) i += 2
        val h = a[i + 2] - a[i]
        val s = (y - a[i]) / h
        val z = 1f - s
        return (a[i + 1] * z * z * (1 + 2 * s) + a[i + 3] * s * s * (1 + 2 * z) +
            h * s * z * (tangent(i) * z - tangent(i + 2) * s)) / 1000f
    }
}

// A small cached material map for each silhouette. Project each ring into
// the image, shading the curved clay from a high window to the left.
private fun claySurface(item: Piece): ImageBitmap {
    val n = item.resolution
    val width = (n * (if (item == Piece.Flax) 2.64f else .90f)).roundToInt()
    val height = (n * 1.16f).roundToInt()
    val pixels = IntArray(width * height)
    val last = IntArray(width) { -1 }
    val grit = Random(904 + item.ordinal)
    val pale = item == Piece.Flax
    val porous = item == Piece.Dune
    val low = item.umber
    val high = item.light
    val r0 = low shr 16
    val g0 = low shr 8 and 255
    val b0 = low and 255
    val dr = (high shr 16) - r0
    val dg = (high shr 8 and 255) - g0
    val db = (high and 255) - b0

    for (row in 0..n) {
        val t = row.toFloat() / n
        val r = n * (item.radius(t) + .00065f * sin(43f * t) + .00045f * sin(116f * t))
        val axis = width * .5f + n * (.004f * sin(9f * t) - .002f * sin(19f * t))
        val slope = (item.radius(t + .003f) - item.radius(t - .003f)) / .006f
        val norm = 1f / sqrt(1f + slope * slope)
        val groove = .010f * sin(t * 195f) + .005f * sin(t * 370f) + .006f * sin(t * 93f)
        val baseShade = ((t - .96f).coerceAtLeast(0f) * 5.3f)
        val start = ceil(axis - r).toInt().coerceAtLeast(0)
        val end = floor(axis + r).toInt().coerceAtMost(width - 1)
        for (x in start..end) {
            val u = (x - axis) / r
            val z = sqrt((1f - u * u).coerceAtLeast(0f))
            val y = (row + item.depth * z * r).roundToInt().coerceAtMost(height - 1)
            if (y <= last[x]) continue
            val facing = (-.785f * u + .51f * slope + .35f * z) * norm
            val sun = (facing + sqrt(facing * facing + .022f)) * .5f
            val edge = 1f - z
            val bounce = .24f * edge * edge + .06f * z + .08f * max(0f, -slope * norm)
            val shine = if (pale) .035f * max(0f, 1f - abs(u + .68f) * 9f) else 0f
            val brightness = (.955f * sun + bounce + groove + shine - baseShade).coerceIn(-.25f, 1.04f)
            val from = if (last[x] < 0) y else last[x] + 1
            for (v in from..y) {
                val chance = grit.nextFloat()
                val grain = (grit.nextFloat() + grit.nextFloat() - 1f) *
                    (if (porous) 49f else 24f)
                val pore = when {
                    chance < .008f -> -85f
                    chance < .029f -> -42f
                    chance < .059f -> 36f
                    else -> 0f
                }
                val speck = grain + pore * (if (porous) 1f else .55f)
                val rr = (r0 + dr * brightness + speck).toInt().coerceIn(0, 255)
                val gg = (g0 + dg * brightness + speck).toInt().coerceIn(0, 255)
                val bb = (b0 + db * brightness + speck).toInt().coerceIn(0, 255)
                pixels[v * width + x] = (255 shl 24) or (rr shl 16) or (gg shl 8) or bb
            }
            last[x] = y
        }
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private val plaster by lazy {
    val grain = Random(324)
    val pixels = IntArray(768 * 768) {
        val c = grain.nextInt(-32, 32)
        val opacity = (c * c / 42) shl 24
        if (c < 0) opacity or 0x241606 else opacity or 0xFFF9E2
    }
    Bitmap.createBitmap(pixels, 768, 768, Bitmap.Config.ARGB_8888).asImageBitmap()
}

@Composable
private fun StillLife(piece: Piece, dark: Boolean, modifier: Modifier, close: Boolean = false) {
    val body = piece.surface
    val plasterTexture = plaster
    Canvas(modifier.clip(RoundedCornerShape(if (piece == Piece.Dune) 19.dp else 15.dp))) {
        val unit = size.width / 1000f
        val h = size.height / unit
        val scaleY = when (piece) {
            Piece.Dune -> if (close) .804f else .762f
            Piece.Flax -> .315f
            Piece.Silt -> .665f
        }
        val pot = h * scaleY
        val x = when (piece) {
            Piece.Dune -> if (close) 493f else 486f
            Piece.Flax -> 488f
            Piece.Silt -> 440f
        }
        val base = h * when (piece) {
            Piece.Dune -> if (close) .887f else .861f
            Piece.Flax -> .776f
            Piece.Silt -> .816f
        }
        scale(unit, unit, Offset.Zero) {
            studio(piece, h, dark, close)
            drawImage(plasterTexture, dstSize = IntSize(1000, h.roundToInt()))
            val foot = piece.foot * pot
            val e = piece.depth * foot
            val elongated = if (piece == Piece.Flax) 260f else 350f
            val earth = Color(0xFF281807)
            haze(x + elongated, base - h * .043f, elongated * 1.53f, e * 2.5f, earth, .42f)
            haze(x + foot * .58f, base, foot * 1.94f, e * 2.15f, earth, .54f)
            haze(x, base + 2f, foot * 1.19f, e * 1.34f, earth, .95f)
            translate(x, base - pot) {
                scale(pot, pot, Offset.Zero) {
                    if (piece == Piece.Silt) jugHandle()
                    val factor = 1f / piece.resolution
                    scale(factor, factor, Offset.Zero) {
                        drawImage(body, topLeft = Offset(-body.width / 2f, 0f))
                    }
                    minerals(piece)
                    aperture(piece)
                    if (piece == Piece.Silt) spout()
                }
            }
            if (dark) drawRect(Color(0x142A180B), size = Size(1000f, h))
        }
    }
}

private fun DrawScope.haze(
    x: Float, y: Float, rx: Float, ry: Float, color: Color, alpha: Float
) {
    translate(x, y) {
        scale(rx, ry, Offset.Zero) {
            drawCircle(
                Brush.radialGradient(
                    0f to color.copy(alpha = alpha),
                    .48f to color.copy(alpha = alpha * .86f),
                    .78f to color.copy(alpha = alpha * .38f),
                    1f to color.copy(alpha = 0f),
                    center = Offset.Zero, radius = 1f
                ),
                radius = 1f, center = Offset.Zero
            )
        }
    }
}

// Sunlight on plaster, a stone shelf with a rough front edge, and a soft
// window jamb across one corner. One coordinate system for all crops.
private fun DrawScope.studio(item: Piece, h: Float, dark: Boolean, zoom: Boolean) {
    val bowl = item == Piece.Flax
    val jug = item == Piece.Silt
    val horizon = h * when {
        bowl -> .606f
        jug -> .654f
        zoom -> .696f
        else -> .66f
    }
    val shadow = when {
        dark && bowl -> Color(0xFF653D2F)
        dark -> Color(0xFF433E35)
        bowl -> Color(0xFFA3664C)
        jug -> Color(0xFFAD9D83)
        else -> Color(0xFF998C73)
    }
    val light = when {
        dark && bowl -> Color(0xFFAC7759)
        dark -> Color(0xFF9C876B)
        bowl -> Color(0xFFE0A37D)
        jug -> Color(0xFFF2E2C8)
        else -> Color(0xFFEBD9BC)
    }
    drawRect(
        Brush.linearGradient(
            listOf(shadow, if (dark) Color(0xFF292820) else Color(0xFF726853)),
            Offset(180f, 140f), Offset(1150f, horizon + 130f)
        ),
        size = Size(1000f, h)
    )
    val glow = Brush.linearGradient(
        listOf(light, lerp(light, shadow, .35f)),
        Offset(125f, 50f), Offset(610f, horizon)
    )
    val edge = when {
        jug -> 350f
        zoom -> 600f
        else -> 550f
    }
    val arch = Path().apply {
        moveTo(-350f, horizon + 45f)
        lineTo(-350f, -.4f * h)
        if (bowl) {
            lineTo(790f, -.4f * h)
            lineTo(155f, horizon + 45f)
        } else {
            lineTo(edge - 400f, -.4f * h)
            cubicTo(edge + 110f, -.18f * h, edge + 365f, .02f * h, edge + 185f, .354f * h)
            lineTo(edge - 25f, horizon + 45f)
        }
        close()
    }
    for (i in -5..5) {
        translate(i * (if (zoom) 5.5f else 3f), 0f) {
            drawPath(arch, glow, alpha = .29f)
        }
    }
    if (!bowl && !jug) {
        val smoke = Color(0xFF372D21)
        drawRect(
            Brush.linearGradient(
                .0f to smoke.copy(alpha = .04f),
                .21f to smoke.copy(alpha = .04f),
                .27f to smoke.copy(alpha = .19f),
                .40f to smoke.copy(alpha = .19f),
                .46f to smoke.copy(alpha = 0f),
                1f to smoke.copy(alpha = 0f),
                start = Offset(-64f, 0f), end = Offset(566f, 330f)
            ),
            size = Size(1000f, horizon)
        )
    }

    val stone = if (dark) Color(0xFFAF977C) else Color(0xFFF0DDC3)
    val shade = if (dark) Color(0xFF625345) else Color(0xFFBFAC92)
    val plane = Path().apply {
        moveTo(0f, horizon)
        lineTo(1000f, horizon)
        lineTo(1000f, h * .934f)
        lineTo(0f, h * .954f)
        close()
    }
    drawRect(
        Brush.verticalGradient(listOf(shade, lerp(shade, Color.Black, .24f)), .935f * h, h),
        topLeft = Offset(0f, horizon), size = Size(1000f, h - horizon)
    )
    drawPath(
        plane, Brush.linearGradient(listOf(stone, shade), Offset(50f, h), Offset(1030f, horizon))
    )
    val cut = Path().apply {
        moveTo(if (bowl) 182f else edge, horizon)
        lineTo(1000f, horizon)
        lineTo(1000f, h * .934f)
        lineTo(if (bowl) 310f else edge + 125f, h * .948f)
        close()
    }
    drawPath(cut, Color(0x18352312))
    drawLine(Color(0x50FFF3DF), Offset(0f, h * .954f), Offset(1000f, h * .934f), 2f)
    val rock = Random(478)
    repeat(730) {
        val x = 1000f * rock.nextFloat()
        val front = it < 285
        val y = if (front) h * (.957f + .05f * rock.nextFloat() - .018f * x / 1000f)
            else horizon + rock.nextFloat() * (h * .935f - horizon)
        val r = .45f + rock.nextFloat() * if (front) 3.2f else 2.3f
        drawOval(
            if (it % 4 == 0) Color(0x36FFF6E5) else Color(0x232E1809),
            Offset(x, y), Size(2.5f * r, if (front) r * 1.83f else r)
        )
    }
}

private fun DrawScope.minerals(item: Piece) {
    val rng = Random(575)
    val large = item == Piece.Dune
    repeat(if (large) 830 else 220) {
        val y = .008f + rng.nextFloat() * .98f
        val r = item.radius(y)
        val u = (rng.nextFloat() - .5f) * 1.91f
        val x = r * u + .004f * sin(9f * y) - .002f * sin(19f * y)
        val pos = Offset(x, y + r * item.depth * sqrt(1f - u * u))
        val radius = (.00055f + .00165f * rng.nextFloat()) * if (large) 1f else 2.1f
        if (it % 4 == 0) {
            drawCircle(Color(0x6EFFEFCE), radius, pos)
        } else {
            drawCircle(Color(0x52FFF8D9), radius, pos + Offset(0f, radius))
            drawCircle(if (it % 7 == 0) Color(0xA2442514) else Color(0x672C170B), radius, pos)
        }
    }
}

private fun DrawScope.aperture(item: Piece) {
    val rim = item.rim + .001f
    val ry = rim * item.depth
    val bowl = item == Piece.Flax
    val thickness = if (bowl) .936f else .765f
    val border = when (item) {
        Piece.Dune -> listOf(Color(0xFFFFEDCB), Color(0xFFE5C399), Color(0xFFAC8B6A))
        Piece.Flax -> listOf(Color(0xFFFFF9E6), Color(0xFFF7EAD4), Color(0xFFDBC5AA))
        Piece.Silt -> listOf(Color(0xFFE09A6C), Color(0xFFA96743), Color(0xFF76452E))
    }
    scale(rim, ry, Offset.Zero) {
        drawCircle(
            Brush.horizontalGradient(border, -1f, 1f),
            radius = 1f, center = Offset.Zero
        )
        val inside = if (bowl) {
            Brush.radialGradient(
                listOf(Color(0xFFF3E4CA), Color(0xFFD9C5AA), Color(0xFF9E8569)),
                center = Offset(.58f, .11f), radius = 1.61f
            )
        } else {
            Brush.linearGradient(
                listOf(Color(0xFF27180F), Color(0xFF513426), Color(0xFF93603F)),
                Offset(-.3f, .43f), Offset(.72f, -.59f)
            )
        }
        drawCircle(inside, radius = thickness, center = Offset.Zero)
    }
    if (bowl) {
        drawArc(
            Color(0xA5FFFEF0), 214f, 67f, false,
            topLeft = Offset(-rim * .90f, -ry * .9f), size = Size(rim * 1.8f, ry * 1.8f),
            style = Stroke(width = .013f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.jugHandle() {
    val ear = Path().apply {
        moveTo(.14f, .136f)
        cubicTo(.385f, -.04f, .73f, .073f, .711f, .355f)
        cubicTo(.691f, .602f, .475f, .612f, .357f, .779f)
        lineTo(.329f, .637f)
        cubicTo(.417f, .527f, .577f, .506f, .592f, .346f)
        cubicTo(.618f, .137f, .362f, .115f, .163f, .279f)
        close()
    }
    drawPath(
        ear, Brush.linearGradient(
            0f to Color(0xFF352115), .29f to Color(0xFFA96746),
            .44f to Color(0xFF6C3922), 1f to Color(0xFF281B15),
            start = Offset(.15f, .12f), end = Offset(.56f, .60f)
        )
    )
    val glint = Path().apply {
        moveTo(.22f, .135f)
        cubicTo(.452f, .022f, .651f, .104f, .67f, .312f)
    }
    drawPath(glint, Color(0x40FFD0A0), style = Stroke(.014f, cap = StrokeCap.Round))
}

private fun DrawScope.spout() {
    val shape = Path().apply {
        moveTo(-.187f, -.009f)
        lineTo(-.356f, -.052f)
        cubicTo(-.333f, .005f, -.214f, .098f, -.183f, .154f)
        lineTo(-.137f, .018f)
        close()
    }
    drawPath(
        shape, Brush.linearGradient(
            listOf(Color(0xFF773F27), Color(0xFFAF6A48), Color(0xFF904F2E)),
            start = Offset(-.33f, -.03f), end = Offset(-.18f, .145f)
        )
    )
    val top = Path().apply {
        moveTo(-.354f, -.052f)
        lineTo(-.139f, -.018f)
        lineTo(-.126f, .015f)
        close()
    }
    drawPath(top, Color(0xFF502C1E))
    drawLine(
        Color(0xFFDEA274), Offset(-.355f, -.052f), Offset(-.13f, .016f),
        strokeWidth = .012f, cap = StrokeCap.Round
    )
}
