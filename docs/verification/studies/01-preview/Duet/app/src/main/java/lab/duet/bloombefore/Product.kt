package lab.duet.bloombefore

import lab.duet.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private class Paper(dark: Boolean) {
    val page = if (dark) Color(0xFF241C20) else Color(0xFFFFF9ED)
    val ink = if (dark) Color(0xFFFFF3DE) else Color(0xFF402323)
    val muted = if (dark) Color(0xFFDCBDB3) else Color(0xFF80574A)
    val jam = if (dark) Color(0xFFFF938B) else Color(0xFFB52C41)
    val button = if (dark) Color(0xFFE34958) else Color(0xFFC72F45)
    val saved = if (dark) Color(0xFF24796D) else Color(0xFF15695F)
    val sun = if (dark) Color(0xFF61392F) else Color(0xFFFFD598)
    val rose = if (dark) Color(0xFF602D3C) else Color(0xFFFFC9BC)
    val herb = if (dark) Color(0xFF314B3C) else Color(0xFFDAEAB9)
    val lilac = if (dark) Color(0xFF47364E) else Color(0xFFEADAF3)
    val bread = if (dark) Color(0xFF433039) else Color(0xFFF7EAD6)
    val caption = if (dark) Color(0xFFFFDEC1) else Color(0xFF603932)
}

private val vanilla = Color(0xFFFFFAEB)

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var recipe by rememberSaveable { mutableStateOf(initialDetail) }
    var favorite by rememberSaveable { mutableStateOf(initialActive) }
    val indexScroll = rememberScrollState()
    val paper = remember(dark) { Paper(dark) }
    BackHandler(enabled = recipe) { recipe = false }
    Box(modifier.fillMaxSize().background(paper.page), contentAlignment = Alignment.TopCenter) {
        if (recipe) {
            Recipe(paper, favorite, { recipe = false }, { favorite = !favorite })
        } else {
            Column(Modifier.widthIn(max = 550.dp).fillMaxWidth().verticalScroll(indexScroll)
                .padding(horizontal = 20.dp).padding(top = 17.dp, bottom = 26.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Logo(paper)
                    Spacer(Modifier.weight(1f))
                    Label(R.string.bloombefore_homemade, paper.muted, 11.5f, FontWeight.Bold, tracking = 1.3f)
                }
                Spacer(Modifier.height(17.dp))
                BoxWithConstraints(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { heading() }) {
                    val em = min(47f, maxWidth.value / 8.15f)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Label(R.string.bloombefore_breakfast, paper.ink, em * 1.09f, FontWeight.Bold, book = true)
                            Canvas(Modifier.padding(start = 10.dp).size((em * 1.48f).dp, em.dp)) {
                                fit(76f, 50f) { sunrise(paper.ink, paper.jam) }
                            }
                        }
                        Label(R.string.bloombefore_weekend, paper.jam, em, FontWeight.Bold, true, italic = true)
                    }
                }
                Spacer(Modifier.height(21.dp))
                Cover(paper, favorite) { recipe = true }
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(R.string.bloombefore_other_ideas, paper.ink, 28f, FontWeight.Bold, true,
                        modifier = Modifier.semantics { heading() })
                    Canvas(Modifier.padding(start = 9.dp).size(31.dp, 26.dp)) {
                        fit(31f, 26f) {
                            glint(10f, 15f, 10f, paper.jam)
                            glint(24f, 6f, 5f, paper.jam)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Idea(paper, true, Modifier.weight(1f))
                    Idea(paper, false, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Label(
    id: Int, color: Color, sz: Float, weight: FontWeight = FontWeight.Normal,
    book: Boolean = false, italic: Boolean = false, tracking: Float = if (book) -sz * .038f else 0f,
    modifier: Modifier = Modifier, leading: Float = sz * (if (book) 1.17f else 1.31f)
) {
    BasicText(stringResource(id), modifier, style = TextStyle(
        color = color, fontSize = sz.sp, fontWeight = weight, lineHeight = leading.sp,
        fontFamily = if (book) FontFamily.Serif else FontFamily.SansSerif,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal, letterSpacing = tracking.sp
    ))
}

@Composable
private fun Logo(p: Paper) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(49.dp, 45.dp)) { fit(54f, 50f) { mascot() } }
        Spacer(Modifier.width(5.dp))
        Label(R.string.bloombefore_moti, p.jam, 33f, FontWeight.Black, book = true, italic = true)
    }
}

@Composable
private fun Cover(p: Paper, saved: Boolean, open: () -> Unit) {
    val bg = if (saved) p.rose else p.sun
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(bg)
        .testTag("open").clickable(role = Role.Button, onClick = open)) {
        Box {
            Plate(bg)
            if (saved) {
                Row(Modifier.padding(12.dp).clip(CircleShape).background(p.saved)
                    .padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Glyph(Symbol.Full, vanilla, 17)
                    Spacer(Modifier.width(6.dp))
                    Label(R.string.bloombefore_saved_dish, vanilla, 14.5f, FontWeight.Bold)
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val small = maxWidth < 350.dp
            val edge = if (small) 14.dp else 20.dp
            val titleSize = min(30.5f, (maxWidth.value - 82f) / 10f).coerceAtLeast(19f)
            Row(Modifier.padding(start = edge, end = edge, top = 6.dp, bottom = 23.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Label(R.string.bloombefore_pancakes, p.ink, titleSize, FontWeight.Bold, true)
                    Spacer(Modifier.height(10.dp))
                    Stats(p.caption, if (small) 13f else 15f)
                }
                Spacer(Modifier.width(5.dp))
                Box(Modifier.size(if (small) 47.dp else 55.dp).background(if (saved) p.saved else p.button,
                    CircleShape), contentAlignment = Alignment.Center) { Glyph(Symbol.Next, vanilla, 30) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Stats(tint: Color, font: Float) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(if (font < 14f) 9.dp else 15.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Fact(Symbol.Clock, R.string.bloombefore_time_main, tint, font)
        Fact(Symbol.Person, R.string.bloombefore_portions, tint, font)
        Fact(Symbol.Hat, R.string.bloombefore_easy, tint, font)
    }
}

@Composable
private fun Fact(sign: Symbol, id: Int, color: Color, font: Float) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Glyph(sign, color, font.toInt() + 3)
        Label(id, color, font, FontWeight.Medium)
    }
}

@Composable
private fun Idea(p: Paper, toast: Boolean, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.49f).clip(RoundedCornerShape(24.dp))
            .background(if (toast) p.herb else p.lilac)) {
            fit(210f, 141f) {
                if (toast) avocado() else oatmeal()
            }
        }
        Spacer(Modifier.height(10.dp))
        Label(if (toast) R.string.bloombefore_avocado else R.string.bloombefore_porridge, p.ink, 19f, FontWeight.Bold, tracking = -.28f)
        Spacer(Modifier.height(4.dp))
        Fact(Symbol.Clock, if (toast) R.string.bloombefore_time_toast else R.string.bloombefore_time_oats, p.muted, 15f)
    }
}

@Composable
private fun Recipe(p: Paper, saved: Boolean, close: () -> Unit, toggle: () -> Unit) {
    val back = stringResource(R.string.bloombefore_go_back)
    Column(Modifier.widthIn(max = 550.dp).fillMaxSize().padding(horizontal = 20.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 11.dp)) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(p.bread).testTag("back")
                .semantics { contentDescription = back }.clickable(role = Role.Button, onClick = close),
                contentAlignment = Alignment.Center) {
                Glyph(Symbol.Previous, p.ink, 27)
            }
            Box(Modifier.align(Alignment.Center)) { Logo(p) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.clip(RoundedCornerShape(30.dp))) { Plate(if (saved) p.rose else p.sun) }
            Spacer(Modifier.height(16.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                Label(R.string.bloombefore_pancakes, p.ink, min(38f, maxWidth.value / 10.15f), FontWeight.Bold, true,
                    modifier = Modifier.semantics { heading() })
            }
            Spacer(Modifier.height(9.dp))
            Stats(p.muted, 16f)
            Spacer(Modifier.height(24.dp))
            Label(R.string.bloombefore_ingredients, p.jam, 26f, FontWeight.Bold, true,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(8.dp))
            Item(p, R.string.bloombefore_flour, R.string.bloombefore_flour_qty)
            Item(p, R.string.bloombefore_milk, R.string.bloombefore_milk_qty)
            Item(p, R.string.bloombefore_egg, R.string.bloombefore_egg_qty)
            Item(p, R.string.bloombefore_berries, R.string.bloombefore_berries_qty)
            Item(p, R.string.bloombefore_baking_powder, R.string.bloombefore_powder_qty)
            Spacer(Modifier.height(17.dp))
            Label(R.string.bloombefore_directions, p.jam, 26f, FontWeight.Bold, true,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(7.dp))
            Label(R.string.bloombefore_recipe, p.ink, 18f, leading = 26f)
            Spacer(Modifier.height(12.dp))
        }
        Row(Modifier.padding(top = 10.dp, bottom = 15.dp).fillMaxWidth().heightIn(min = 60.dp)
            .clip(CircleShape).background(if (saved) p.saved else p.button)
            .testTag("action").clickable(role = Role.Button, onClick = toggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Glyph(if (saved) Symbol.Full else Symbol.Heart, vanilla, 26)
            Spacer(Modifier.width(10.dp))
            Label(if (saved) R.string.bloombefore_saved_dish else R.string.bloombefore_save_dish, vanilla, 20f, FontWeight.Bold)
        }
    }
}

@Composable
private fun Item(p: Paper, name: Int, qty: Int) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Label(name, p.ink, 18f)
        Canvas(Modifier.weight(1f).padding(horizontal = 9.dp).height(9.dp)) {
            val step = 6.dp.toPx()
            for (i in 0 until (size.width / step).toInt()) {
                drawCircle(p.muted.copy(alpha = .51f), .87.dp.toPx(), Offset((i + .5f) * step, size.height))
            }
        }
        Label(qty, p.ink, 18f, FontWeight.Bold)
    }
}

private enum class Symbol { Clock, Person, Hat, Next, Previous, Heart, Full }

@Composable
private fun Glyph(type: Symbol, tint: Color, side: Int) {
    Canvas(Modifier.size(side.dp)) {
        fit(24f, 24f) {
            val stroke = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (type) {
                Symbol.Clock -> {
                    drawCircle(tint, 9.5f, Offset(12f, 12f), style = stroke)
                    trace(tint, 2f) { moveTo(12f, 6f); lineTo(12f, 12f); lineTo(16f, 14.5f) }
                }
                Symbol.Person -> {
                    drawCircle(tint, 4.3f, Offset(12f, 7f), style = stroke)
                    trace(tint, 2f) {
                        moveTo(4f, 21f); cubicTo(4f, 11f, 20f, 11f, 20f, 21f); close()
                    }
                }
                Symbol.Hat -> trace(tint, 2f) {
                    moveTo(6f, 21f); lineTo(6f, 14f)
                    cubicTo(-1f, 13f, 1f, 4f, 7.2f, 6f)
                    cubicTo(8f, 1f, 16f, 1f, 16.8f, 6f)
                    cubicTo(23f, 4f, 25f, 13f, 18f, 14f)
                    lineTo(18f, 21f); close()
                    moveTo(6f, 17f); lineTo(18f, 17f)
                }
                Symbol.Previous, Symbol.Next -> rotate(if (type == Symbol.Next) 0f else 180f, Offset(12f, 12f)) {
                    trace(tint, 2.2f) {
                        moveTo(3f, 12f); lineTo(20f, 12f)
                        moveTo(13f, 5f); lineTo(20f, 12f); lineTo(13f, 19f)
                    }
                }
                Symbol.Heart, Symbol.Full -> {
                    val heart = Path().apply {
                        moveTo(12f, 21f)
                        cubicTo(9f, 19f, 2f, 14f, 2f, 8.7f)
                        cubicTo(2f, 2.3f, 9f, 1.5f, 12f, 6.5f)
                        cubicTo(15f, 1.5f, 22f, 2.3f, 22f, 8.7f)
                        cubicTo(22f, 14f, 15f, 19f, 12f, 21f); close()
                    }
                    if (type == Symbol.Full) drawPath(heart, tint) else drawPath(heart, tint, style = stroke)
                }
            }
        }
    }
}

// Every illustration has its own coordinates. Strokes scale with the drawing.
private val outline = Color(0xFF542924)
private val crimson = Color(0xFFF04046)
private val apricot = Color(0xFFFFAA53)
private val leaf = Color(0xFF629147)

private fun DrawScope.fit(w: Float, h: Float, draw: DrawScope.() -> Unit) {
    val s = min(size.width / w, size.height / h)
    val padX = (size.width - w * s) / 2f
    val padY = (size.height - h * s) / 2f
    withTransform({
        translate(padX, padY)
        scale(s, s, Offset.Zero)
    }, draw)
}

private fun DrawScope.stamp(
    x: Float, y: Float, scaleBy: Float = 1f, tilt: Float = 0f, draw: DrawScope.() -> Unit
) {
    withTransform({
        translate(x, y)
        rotate(tilt, Offset.Zero)
        scale(scaleBy, scaleBy, Offset.Zero)
    }, draw)
}

private fun DrawScope.spot(
    x: Float, y: Float, rx: Float, ry: Float, color: Color, width: Float = 0f, rim: Color = outline
) {
    val p = Offset(x - rx, y - ry)
    val d = Size(rx * 2f, ry * 2f)
    drawOval(color, p, d)
    if (width > 0f) drawOval(rim, p, d, style = Stroke(width))
}

private fun DrawScope.piece(
    color: Color, width: Float = 0f, edge: Color = outline, path: Path.() -> Unit
) {
    val shape = Path().apply(path).also { it.close() }
    drawPath(shape, color)
    if (width > 0f) drawPath(shape, edge, style = Stroke(width, join = StrokeJoin.Round))
}

private fun DrawScope.trace(color: Color, width: Float, path: Path.() -> Unit) {
    drawPath(Path().apply(path), color,
        style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.glint(x: Float, y: Float, radius: Float, color: Color) {
    stamp(x, y, radius / 10f) {
        piece(color) {
            moveTo(0f, -11f)
            cubicTo(1.8f, -3f, 2f, -2f, 9f, 0f)
            cubicTo(2f, 1.7f, 1.4f, 3f, 0f, 11f)
            cubicTo(-1.9f, 3f, -2f, 2f, -9f, 0f)
            cubicTo(-2f, -2f, -1.8f, -3f, 0f, -11f)
        }
    }
}

private fun DrawScope.mascot() {
    piece(Color(0xFFFFDEB9), 2.6f) {
        moveTo(4f, 35f)
        cubicTo(5f, 18f, 22f, 11f, 36f, 18f)
        cubicTo(46f, 22f, 54f, 37f, 47f, 42f)
        cubicTo(40f, 49f, 14f, 49f, 7f, 43f)
        cubicTo(3f, 41f, 3f, 38f, 4f, 35f)
    }
    piece(vanilla) {
        moveTo(5.5f, 36f)
        cubicTo(8f, 14f, 37f, 10f, 45f, 30f)
        cubicTo(51f, 47f, 10f, 47f, 5.5f, 36f)
    }
    stamp(23f, 17f, 1f, -13f) {
        piece(vanilla, 2.4f) {
            moveTo(-11f, 4f); lineTo(-11f, -1f)
            cubicTo(-21f, -5f, -14f, -16f, -7f, -12f)
            cubicTo(-5f, -20f, 7f, -19f, 8f, -11f)
            cubicTo(17f, -14f, 20f, -2f, 11f, -1f)
            lineTo(11f, 4f); quadraticBezierTo(0f, 2f, -11f, 4f)
        }
        trace(outline, 1.8f) {
            moveTo(-4f, -2f); lineTo(-3f, 2f)
            moveTo(5f, -3f); lineTo(4f, 2f)
        }
    }
    for (x in listOf(17f, 36f)) {
        spot(x, 31f, 2f, 2.7f, outline)
        spot(if (x < 20f) 12.5f else 40.5f, 36f, 3.2f, 2.1f, Color(0xFFF59083))
    }
    trace(outline, 2f) { moveTo(23f, 34f); cubicTo(24f, 38f, 29f, 38f, 30f, 34f) }
}

private fun DrawScope.sunrise(ink: Color, tint: Color) {
    piece(Color(0xFFFFBF36), 2.5f, ink) {
        moveTo(13f, 39f); cubicTo(12f, 8f, 60f, 6f, 60f, 38f)
        quadraticBezierTo(37f, 40f, 13f, 39f)
    }
    trace(outline, 2.2f) {
        moveTo(23f, 31f); quadraticBezierTo(26f, 26f, 29f, 31f)
        moveTo(44f, 31f); quadraticBezierTo(47f, 26f, 50f, 31f)
        moveTo(34f, 33f); quadraticBezierTo(37f, 37f, 40f, 33f)
    }
    spot(23f, 34f, 3f, 1.6f, crimson)
    spot(51f, 34f, 3f, 1.6f, crimson)
    for (i in -3..3) {
        rotate(i * 25f, Offset(37f, 39f)) {
            trace(tint, 3f) {
                moveTo(37f, 10f)
                lineTo(37f, if (i % 2 == 0) 2f else 5f)
            }
        }
    }
    trace(ink, 2.5f) {
        moveTo(6f, 39f); lineTo(68f, 38f)
        moveTo(23f, 45f); quadraticBezierTo(38f, 46f, 51f, 44f)
    }
}

@Composable
private fun Plate(bg: Color) {
    Canvas(Modifier.fillMaxWidth().aspectRatio(400f / 272f).background(bg)) {
        fit(400f, 272f) {
            // Woven tablecloth
            val thread = vanilla.copy(alpha = .12f)
            for (i in -6..13) {
                val x = i * 52f
                drawLine(thread, Offset(x, 0f), Offset(x + 272f, 272f), 18f)
                drawLine(thread, Offset(x, 0f), Offset(x - 272f, 272f), 18f)
            }
            drawRect(Brush.verticalGradient(listOf(bg.copy(alpha = 0f), bg), 160f, 270f),
                size = Size(400f, 272f))
            glint(56f, 85f, 17f, vanilla)
            glint(77f, 62f, 7f, vanilla)
            glint(335f, 58f, 13f, vanilla)
            glint(354f, 82f, 7f, vanilla)
            glint(30f, 125f, 6f, vanilla)
            glint(367f, 136f, 12f, vanilla)
            saucer()
            spot(206f, 183f, 120f, 35f, Color(0x30723019))
            spot(205f, 182f, 106f, 28f, Color(0x526B351F))
            stamp(204f, 165f) { flapjack(0) }
            stamp(198f, 142f, .99f) { flapjack(1) }
            stamp(202f, 119f) { flapjack(2) }
            stamp(198f, 96f, .99f) { flapjack(3) }
            syrup()
            starDust()
            // The fruit nearest the front rim overlaps the cake.
            spot(99f, 207f, 39f, 8f, Color(0x363C2219))
            stamp(79f, 185f, .88f, -40f) { strawberry(false) }
            stamp(104f, 202f, .9f, 14f) { blueberry() }
            stamp(125f, 209f, .73f, -15f) { blueberry() }
            spot(303f, 208f, 30f, 7f, Color(0x363C2219))
            stamp(322f, 179f, .78f, 25f) { blueberry() }
            stamp(305f, 195f, .91f, 62f) { strawberry(true) }
            stamp(274f, 206f, .7f) { blueberry() }
            // Crown of fruit and cream.
            stamp(156f, 66f, 1.13f, -33f) { strawberry(false) }
            stamp(183f, 49f, .92f, -12f) { blueberry() }
            stamp(244f, 63f, 1.23f, 24f) { strawberry(true) }
            stamp(264f, 79f, .93f, 30f) { blueberry() }
            stamp(201f, 82f) { cream() }
            stamp(133f, 87f, .96f, -8f) { blueberry() }
            stamp(152f, 94f, .75f, -18f) { blueberry() }
            stamp(229f, 85f, .91f, 33f) { strawberry(false) }
            stamp(205f, 98f, .92f, -23f) { blueberry() }
            stamp(251f, 100f, .84f, 18f) { blueberry() }
        }
    }
}

private fun DrawScope.saucer() {
    spot(209f, 202f, 169f, 59f, Color(0x2667331F))
    spot(203f, 203f, 157f, 54f, Color(0x2167331F))
    spot(200f, 206f, 120f, 43f, Color(0xFF80B4B2), 2.5f)
    piece(Color(0xFFB8D8CF), 2.8f) {
        moveTo(32f, 181f)
        cubicTo(33f, 259f, 359f, 276f, 368f, 181f)
    }
    spot(200f, 181f, 168f, 60f, vanilla, 3f)
    spot(200f, 181f, 157f, 53f, vanilla, 2.4f, Color(0xFF368C8F))
    spot(200f, 180f, 137f, 43f, Color(0xFFDFE5D6))
    spot(200f, 183f, 133f, 41f, Color(0xFFFFF0CE))
    trace(Color(0xFF73A7A5), 2f) {
        moveTo(67f, 180f)
        cubicTo(66f, 161f, 124f, 138f, 200f, 139f)
        cubicTo(270f, 137f, 330f, 155f, 334f, 180f)
    }
    for (i in 0 until 52) {
        val a = i * 2f * PI.toFloat() / 52f
        spot(200f + 148f * cos(a), 181f + 48f * sin(a), 2.8f, 1.6f, Color(0xFF5CA5A2))
    }
}

private fun DrawScope.flapjack(layer: Int) {
    val side = Color(0xFFFFCA73)
    val crust = Color(0xFFB95120)
    val curve = Path().apply {
        moveTo(-104f, -2f)
        cubicTo(-112f, 17f, -100f, 33f, -77f, 40f)
        cubicTo(-40f, 55f, 31f, 59f, 78f, 40f)
        cubicTo(99f, 31f, 109f, 24f, 105f, -3f)
        close()
    }
    drawPath(curve, Brush.horizontalGradient(
        listOf(Color(0xFFF79E49), side, Color(0xFFFFDE8C), side, Color(0xFFDF7329)), -105f, 105f))
    clipPath(curve) {
        piece(Color(0xFFF5923B)) {
            moveTo(-112f, 3f)
            cubicTo(-88f, 55f, 96f, 55f, 105f, 2f)
            lineTo(112f, -9f); lineTo(-112f, -8f)
        }
        trace(Color(0xFFDC6527), 5f) {
            moveTo(-101f, 25f)
            cubicTo(-76f, 53f, 28f, 60f, 76f, 40f)
            quadraticBezierTo(102f, 31f, 108f, 16f)
        }
        for (i in 0..30) {
            val x = (i * 83 + layer * 17) % 195 - 98f
            val y = 39f - x * x / 395f + ((i * 29 + layer) % 7)
            spot(x, y, if (i % 4 == 0) 2.4f else 1f, 1.1f,
                if (i % 3 == 0) Color(0xFFF08C37) else Color(0xFFFFECAA))
        }
    }
    drawPath(curve, outline, style = Stroke(2.7f))
    spot(0f, -2f, 106f, 37f, Color(0xFFFFB74B), 2.6f)
    piece(Color(0xFFE27B23), 1.6f, crust) {
        moveTo(-98f, -3f)
        cubicTo(-92f, -42f, 95f, -46f, 99f, -3f)
        cubicTo(100f, 35f, -96f, 42f, -98f, -3f)
    }
    trace(Color(0xFFFFD375), 3f) {
        moveTo(-97f, 9f); quadraticBezierTo(-82f, 22f, -54f, 26f)
        moveTo(-45f, 28f); lineTo(-41f, 29f)
    }
}

private fun DrawScope.syrup() {
    val shape = Path().apply {
        moveTo(113f, 99f)
        cubicTo(91f, 74f, 171f, 66f, 199f, 69f)
        cubicTo(231f, 63f, 296f, 79f, 282f, 101f)
        cubicTo(279f, 108f, 298f, 105f, 295f, 126f)
        cubicTo(294f, 133f, 284f, 133f, 282f, 124f)
        cubicTo(278f, 115f, 263f, 121f, 268f, 140f)
        cubicTo(273f, 153f, 265f, 158f, 266f, 179f)
        cubicTo(268f, 196f, 248f, 197f, 248f, 181f)
        cubicTo(246f, 162f, 256f, 157f, 249f, 144f)
        cubicTo(242f, 131f, 224f, 136f, 220f, 141f)
        cubicTo(213f, 148f, 203f, 144f, 200f, 136f)
        cubicTo(196f, 124f, 165f, 128f, 162f, 136f)
        cubicTo(158f, 143f, 167f, 165f, 151f, 165f)
        cubicTo(136f, 165f, 148f, 135f, 138f, 125f)
        cubicTo(131f, 117f, 118f, 125f, 113f, 117f)
        cubicTo(107f, 109f, 119f, 106f, 113f, 99f)
        close()
    }
    drawPath(shape, Brush.verticalGradient(
        listOf(Color(0xFFAB321A), Color(0xFFE35719), Color(0xFFB43611), Color(0xFFDD5616)), 70f, 190f))
    drawPath(shape, Color(0xFF772616), style = Stroke(2f))
    trace(Color(0xFFF99022), 5f) {
        moveTo(126f, 109f)
        cubicTo(143f, 113f, 148f, 121f, 170f, 120f)
        cubicTo(209f, 118f, 252f, 131f, 276f, 108f)
        moveTo(263f, 137f); cubicTo(266f, 145f, 261f, 155f, 261f, 159f)
        moveTo(148f, 134f); lineTo(148f, 152f)
    }
    trace(Color(0xFFFFD574), 2.7f) {
        moveTo(168f, 119f); quadraticBezierTo(178f, 117f, 189f, 119f)
        moveTo(234f, 122f); quadraticBezierTo(252f, 121f, 263f, 116f)
        moveTo(149f, 146f); lineTo(149f, 154f)
        moveTo(253f, 170f); quadraticBezierTo(251f, 178f, 254f, 183f)
    }
    spot(154f, 157f, 2.7f, 2.4f, apricot)
    spot(258f, 186f, 2f, 1.5f, apricot)
    spot(211f, 139f, 3f, 1.6f, apricot)
}

private fun DrawScope.starDust() {
    for (i in 0..113) {
        val x = (i * 73 % 196) - 98f
        val y = (i * 31 % 53) - 26f
        if (x * x / 10000f + y * y / 990f < 1f) {
            spot(199f + x, 96f + y, if (i % 5 == 1) 1.7f else .9f, .97f, vanilla)
        }
    }
}

private fun DrawScope.cream() {
    val shade = Color(0xFFFFE3A8)
    piece(vanilla, 2.5f) {
        moveTo(-36f, -10f)
        cubicTo(-42f, 8f, 4f, 18f, 37f, 4f)
        cubicTo(51f, -2f, 46f, -14f, 30f, -21f)
        cubicTo(34f, -29f, 24f, -35f, 13f, -39f)
        cubicTo(17f, -51f, 1f, -53f, 6f, -63f)
        cubicTo(-8f, -61f, -17f, -56f, -16f, -44f)
        cubicTo(-29f, -43f, -32f, -31f, -26f, -24f)
        quadraticBezierTo(-36f, -20f, -36f, -10f)
    }
    piece(shade) {
        moveTo(-14f, -44f)
        cubicTo(-8f, -40f, 8f, -41f, 11f, -44f)
        cubicTo(9f, -36f, -12f, -35f, -14f, -44f)
    }
    piece(shade) {
        moveTo(-25f, -25f)
        cubicTo(-10f, -14f, 23f, -18f, 29f, -24f)
        cubicTo(29f, -14f, 1f, -5f, -21f, -13f)
        cubicTo(-10f, -14f, -11f, -18f, -25f, -25f)
    }
    piece(shade) {
        moveTo(-34f, -8f)
        cubicTo(-26f, 4f, 36f, 5f, 43f, -8f)
        cubicTo(49f, 11f, -31f, 17f, -34f, -8f)
    }
    trace(Color(0xFF9C5731), 2f) {
        moveTo(-16f, -44f); quadraticBezierTo(-9f, -39f, 2f, -41f)
        moveTo(-26f, -24f); cubicTo(-16f, -18f, 15f, -16f, 24f, -26f)
    }
}

private fun DrawScope.blueberry() {
    spot(0f, 0f, 14f, 13.4f, Color(0xFF403663), 2.4f)
    spot(-1f, -2f, 12f, 9.8f, Color(0xFF6064A3))
    spot(2f, -6f, 8f, 5f, Color(0xFF9295C9))
    piece(Color(0xFF272343)) {
        moveTo(2f, -11f); lineTo(4f, -9f); lineTo(8f, -9f)
        lineTo(6f, -6f); lineTo(8f, -3f); lineTo(3f, -4f)
        lineTo(0f, -2f); lineTo(0f, -5f); lineTo(-4f, -7f)
        lineTo(0f, -8f)
    }
    spot(-7f, -4f, 2.9f, 2.2f, Color(0xFFD4DBFF))
    spot(-9.4f, .8f, 1.2f, 1.3f, Color(0xFFAFB5EB))
}

private fun DrawScope.strawberry(cut: Boolean) {
    piece(if (cut) crimson else Color(0xFFCF1C35), 2.4f) {
        moveTo(0f, -20f)
        cubicTo(-16f, -25f, -27f, -13f, -18f, 4f)
        cubicTo(-12f, 16f, -4f, 24f, 1f, 24f)
        cubicTo(8f, 24f, 20f, 6f, 21f, -4f)
        cubicTo(23f, -18f, 13f, -24f, 0f, -20f)
    }
    if (cut) {
        piece(Color(0xFFFFC4A8)) {
            moveTo(0f, -16f)
            cubicTo(-12f, -19f, -22f, -11f, -12f, 4f)
            quadraticBezierTo(1f, 27f, 13f, 4f)
            cubicTo(20f, -12f, 12f, -21f, 0f, -16f)
        }
        piece(Color(0xFFFF6F62)) {
            moveTo(0f, -14f)
            cubicTo(-8f, -16f, -21f, -11f, -5f, 8f)
            cubicTo(2f, 15f, 7f, 7f, 11f, -2f)
            quadraticBezierTo(15f, -15f, 0f, -14f)
        }
        piece(Color(0xFFFFE6CB)) {
            moveTo(-6f, -14f)
            quadraticBezierTo(-1f, -9f, 0f, 4f)
            quadraticBezierTo(3f, -7f, 6f, -14f)
        }
    } else {
        spot(-3f, -4f, 15.5f, 15.3f, crimson)
        spot(-6f, -8f, 10f, 8f, Color(0xFFFF5D58))
        spot(-11f, -9f, 3f, 3.5f, Color(0xFFFFC7A6))
    }
    for (i in 0..3) {
        val y = -10f + i * 7.8f
        val span = if (cut) 13f - i * i * .99f else 14f - i * i * .93f
        for (sign in listOf(-1f, 1f)) {
            spot(sign * span, y, 1.05f, 1.6f, Color(0xFFFFE4A0))
            if (!cut && i < 3) spot(sign * (span - 7f), y + 2f, 1.1f, 1.6f, Color(0xFFFFE4A0))
        }
    }
    piece(leaf, 2f) {
        moveTo(-3f, -22f)
        quadraticBezierTo(-10f, -28f, -17f, -26f)
        lineTo(-9f, -21f); quadraticBezierTo(-16f, -20f, -19f, -15f)
        quadraticBezierTo(-11f, -17f, -5f, -16f)
        lineTo(-3f, -11f); lineTo(3f, -17f)
        quadraticBezierTo(14f, -13f, 18f, -16f)
        lineTo(10f, -21f); lineTo(16f, -26f)
        quadraticBezierTo(10f, -27f, 4f, -23f)
        lineTo(2f, -31f); lineTo(-2f, -30f)
    }
}

private fun DrawScope.avocado() {
    glint(30f, 39f, 10f, vanilla)
    glint(44f, 25f, 5f, vanilla)
    glint(181f, 95f, 11f, vanilla)
    spot(108f, 111f, 66f, 14f, Color(0x327D4E18))
    stamp(106f, 69f, 1f, -14f) {
        fun bread(dy: Float, color: Color, thick: Float) {
            stamp(0f, dy) {
                piece(color, thick) {
                    moveTo(-56f, -12f)
                    cubicTo(-83f, -27f, -60f, -48f, -29f, -48f)
                    cubicTo(1f, -51f, 48f, -42f, 61f, -33f)
                    cubicTo(75f, -22f, 68f, -10f, 56f, -5f)
                    lineTo(54f, 33f)
                    quadraticBezierTo(51f, 43f, 39f, 42f)
                    lineTo(-45f, 36f); quadraticBezierTo(-59f, 34f, -58f, 27f)
                }
            }
        }
        bread(12f, Color(0xFFBA5426), 3f)
        bread(6f, Color(0xFFE78337), 2f)
        bread(0f, Color(0xFFFFC25A), 2.4f)
        piece(Color(0xFFFFE2A1)) {
            moveTo(-46f, -17f)
            cubicTo(-72f, -34f, -25f, -47f, 18f, -37f)
            cubicTo(51f, -35f, 75f, -22f, 47f, -10f)
            lineTo(44f, 30f); lineTo(-49f, 25f)
        }
        piece(leaf, 2f) {
            moveTo(-38f, -28f)
            cubicTo(-20f, -44f, 39f, -31f, 43f, -10f)
            quadraticBezierTo(48f, 3f, 40f, 18f)
            cubicTo(27f, 41f, -41f, 31f, -49f, 13f)
            quadraticBezierTo(-55f, -14f, -38f, -28f)
        }
        for (i in 0..5) {
            stamp(-35f + i * 12f, -2f + i * 1.3f, .93f, 17f) {
                piece(Color(0xFFBEDB55), 2f, Color(0xFF436233)) {
                    moveTo(-10f, -27f)
                    cubicTo(0f, -12f, -22f, 19f, -12f, 31f)
                    cubicTo(17f, 18f, 14f, -18f, -5f, -31f)
                    quadraticBezierTo(-13f, -36f, -10f, -27f)
                }
                trace(Color(0xFFF6F396), 4f) {
                    moveTo(-5f, -17f); cubicTo(2f, -5f, -2f, 9f, -9f, 20f)
                }
            }
        }
        spot(22f, -3f, 40f, 24f, Color(0x455A330D))
        piece(vanilla, 2.4f) {
            moveTo(0f, -30f)
            cubicTo(8f, -51f, 52f, -41f, 50f, -24f)
            cubicTo(71f, -10f, 51f, 13f, 40f, 9f)
            cubicTo(29f, 24f, 8f, 15f, 4f, 9f)
            cubicTo(-23f, 8f, -25f, -24f, 0f, -30f)
        }
        spot(21f, -12f, 19.5f, 15.5f, Color(0xFFFF8712), 2f, Color(0xFFA94413))
        spot(20f, -15f, 16.5f, 12f, Color(0xFFFFC727))
        spot(15f, -20f, 5f, 2.7f, vanilla)
        spot(9f, -15f, 1.5f, 1.5f, vanilla)
        for (i in 0..26) {
            val dx = (i * 43 % 93) - 47f
            val dy = (i * 29 % 50) - 26f
            if ((dx - 20f).pow(2) + (dy + 12f).pow(2) > 380f) {
                stamp(dx, dy, 1f, i * 55f) {
                    spot(0f, 0f, if (i % 3 == 0) 2.4f else 1.3f, 1f,
                        if (i % 3 == 0) Color(0xFFB83018) else outline)
                }
            }
        }
    }
    spot(38f, 111f, 3.2f, 2.2f, apricot, 1f)
    spot(29f, 105f, 1.7f, 1.4f, apricot, 1f)
}

private fun DrawScope.oatmeal() {
    glint(27f, 49f, 10f, vanilla)
    glint(181f, 74f, 8f, vanilla)
    glint(169f, 27f, 5f, vanilla)
    spot(110f, 120f, 57f, 10f, Color(0x33623131))
    spot(104f, 116f, 35f, 9f, Color(0xFFE46041), 2.5f)
    piece(Color(0xFFFF9574), 2.7f) {
        moveTo(36f, 60f)
        cubicTo(40f, 140f, 164f, 142f, 172f, 60f)
    }
    piece(Color(0xFFE56852)) {
        moveTo(49f, 94f)
        cubicTo(83f, 119f, 149f, 107f, 170f, 65f)
        cubicTo(163f, 123f, 83f, 136f, 49f, 94f)
    }
    trace(vanilla, 2.6f) {
        moveTo(42f, 77f); cubicTo(65f, 102f, 142f, 105f, 166f, 78f)
    }
    for (i in -4..4) {
        stamp(104f + i * 11.3f, 108f - i * i * .81f, .9f, i * -12f) {
            glint(0f, 0f, 5f, vanilla)
        }
    }
    spot(104f, 59f, 68.5f, 29f, vanilla, 2.6f)
    spot(104f, 59f, 61.5f, 24f, Color(0xFFDF995A), 1.7f)
    spot(104f, 61f, 59f, 21f, Color(0xFFFFDC93))
    for (i in 0 until 94) {
        val x = (i * 29 % 112) - 56f
        val y = (i * 67 % 36) - 18f
        if (x * x / 3249f + y * y / 380f < 1f) {
            stamp(104f + x, 62f + y, 1f, (i % 7 - 3) * 16f) {
                spot(0f, 0f, 3f, 1.7f,
                    if (i % 2 == 0) Color(0xFFCF8948) else Color(0xFFFFF1C1))
            }
        }
    }
    stamp(70f, 53f, .88f, -16f) { blueberry() }
    stamp(96f, 42f, .73f, -24f) { blueberry() }
    for (i in 0..2) {
        stamp(107f + i * 11f, 47f + i * 5f, .96f, -21f + 37f * i) {
            piece(Color(0xFF94B33E), 2.5f) {
                moveTo(-8f, -21f)
                cubicTo(-9f, -3f, -26f, -6f, -23f, 10f)
                cubicTo(-20f, 28f, 20f, 31f, 22f, 10f)
                cubicTo(24f, -6f, 12f, -9f, 10f, -21f)
                cubicTo(9f, -36f, -6f, -35f, -8f, -21f)
            }
            piece(Color(0xFFFFF1A7), 1.4f, Color(0xFF9D963D)) {
                moveTo(-5f, -21f)
                cubicTo(-7f, -6f, -22f, -5f, -19f, 10f)
                cubicTo(-16f, 23f, 16f, 25f, 19f, 9f)
                cubicTo(20f, -2f, 8f, -10f, 7f, -20f)
                cubicTo(6f, -30f, -3f, -29f, -5f, -21f)
            }
            spot(0f, 6f, 9f, 8f, Color(0xFFFFDE82))
            spot(-3f, 5f, 1.8f, 3f, outline)
            spot(3f, 5f, 1.8f, 3f, outline)
            if (i == 0) {
                trace(outline, 3f) { moveTo(0f, -30f); quadraticBezierTo(-2f, -33f, 3f, -39f) }
                piece(leaf, 1.6f) {
                    moveTo(1f, -34f); quadraticBezierTo(11f, -44f, 21f, -33f)
                    quadraticBezierTo(12f, -25f, 1f, -34f)
                }
            }
        }
    }
    stamp(83f, 65f, .8f, 17f) { blueberry() }
    stamp(102f, 71f, .63f, -5f) { blueberry() }
    spot(164f, 118f, 13f, 4f, Color(0x29623131))
    stamp(165f, 108f, .87f, 24f) { blueberry() }
}
