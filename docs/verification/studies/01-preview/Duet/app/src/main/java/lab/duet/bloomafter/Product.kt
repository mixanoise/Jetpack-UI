package lab.duet.bloomafter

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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private data class Palette(
    val page: Color, val ink: Color, val quiet: Color, val accent: Color, val onAccent: Color,
    val card: Color, val cloth: Color, val check: Color, val stitch: Color,
    val sage: Color, val honey: Color, val savedCloth: Color, val savedCheck: Color, val savedHeart: Color
)

private val Morning = Palette(
    Color(0xFFFFF9ED), Color(0xFF401F23), Color(0xFF705051), Color(0xFFBD2842), Color(0xFFFFFCF2),
    Color(0xFFFFE7D9), Color(0xFFFFEDD8), Color(0xFFFF9D85), Color(0xFFC99077),
    Color(0xFFDFEBBE), Color(0xFFFFE4A7), Color(0xFFFFE7ED), Color(0xFFF97192), Color(0xFFFF98A4)
)
private val Evening = Palette(
    Color(0xFF251920), Color(0xFFFFF2D9), Color(0xFFE6C5C4), Color(0xFFFF98A4), Color(0xFF491023),
    Color(0xFF42252D), Color(0xFF64383F), Color(0xFFD9806B), Color(0xFFAB7875),
    Color(0xFF444833), Color(0xFF5A392C), Color(0xFF662443), Color(0xFFF26092), Color(0xFFB71A42)
)
private val Book = staticCompositionLocalOf { Morning }
private val Serif = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
    letterSpacing = (-0.65).sp, textAlign = TextAlign.Center)
private val Cover = Serif.copy(fontSize = 46.sp, lineHeight = 49.sp, letterSpacing = (-1.4).sp)
private val Title = Serif.copy(fontSize = 32.sp, lineHeight = 39.sp)
private val Section = Serif.copy(fontSize = 27.sp, lineHeight = 34.sp, textAlign = TextAlign.Start)
private val Body = TextStyle(fontSize = 18.sp, lineHeight = 26.sp)
private val Small = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium)
private val Label = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center)
private val CardShape = RoundedCornerShape(32.dp)
private val ButtonShape = RoundedCornerShape(22.dp)

@Composable
fun Product(dark: Boolean, modifier: Modifier = Modifier, initialDetail: Boolean = false, initialActive: Boolean = false) {
    var recipe by rememberSaveable { mutableStateOf(initialDetail) }
    var saved by rememberSaveable { mutableStateOf(initialActive) }
    val indexScroll = rememberScrollState()
    BackHandler(enabled = recipe) { recipe = false }
    CompositionLocalProvider(Book provides if (dark) Evening else Morning) {
        Box(modifier.fillMaxSize().background(Book.current.page), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = 530.dp).fillMaxSize()) {
                val compact = maxWidth.value / LocalDensity.current.fontScale < 396f
                if (recipe) {
                    Recipe(saved, compact, { recipe = false }, { saved = !saved })
                } else {
                    Collection(saved, compact, indexScroll) { recipe = true }
                }
            }
        }
    }
}

@Composable
private fun Copy(id: Int, style: TextStyle, modifier: Modifier = Modifier, color: Color = Book.current.ink) {
    BasicText(stringResource(id), modifier, style.copy(color = color))
}

@Composable
private fun Modifier.press(shape: Shape, label: String, onClick: () -> Unit, ring: Color = Book.current.ink): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val pressed by interactions.collectIsPressedAsState()
    return clip(shape).then(if (focused) Modifier.border(3.dp, ring, shape) else Modifier)
        .drawWithContent {
            drawContent()
            if (pressed) drawRect(Color.Black.copy(alpha = .12f))
        }
        .clickable(interactions, indication = null, role = Role.Button, onClickLabel = label, onClick = onClick)
}

@Composable
private fun Collection(saved: Boolean, compact: Boolean, scroll: ScrollState, open: () -> Unit) {
    val p = Book.current
    val stack = LocalDensity.current.fontScale > 1.4f
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = if (compact) 16.dp else 22.dp)
            .padding(top = 19.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Canvas(Modifier.size(44.dp, 38.dp)) { frame(44, 38) { mochi() } }
            Copy(R.string.bloomafter_moti, Title.copy(fontStyle = FontStyle.Italic), color = p.accent)
        }
        val title = stringResource(R.string.bloomafter_collection)
        val style = if (compact) Cover.copy(fontSize = 36.sp, lineHeight = 40.sp) else Cover
        Column(Modifier.padding(vertical = 18.dp).clearAndSetSemantics { heading(); text = AnnotatedString(title) },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!stack) Rays(false)
                BasicText(title.substringBefore(' '), style = style.copy(color = p.ink))
                if (!stack) Rays(true)
            }
            BasicText(title.substringAfter(' '), style = style.copy(color = p.accent, fontStyle = FontStyle.Italic))
        }
        Column(Modifier.fillMaxWidth().testTag("open").press(CardShape, stringResource(R.string.bloomafter_open_recipe), open)
            .background(p.card)) {
            Picture(saved, detail = false)
            Row(Modifier.fillMaxWidth().padding(horizontal = if (compact) 14.dp else 20.dp)
                .padding(top = 14.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Copy(R.string.bloomafter_pancakes, Title.copy(fontSize = if (compact) 27.sp else 30.sp,
                        lineHeight = if (compact) 32.sp else 39.sp, textAlign = TextAlign.Start))
                    Facts(compact)
                }
                Spacer(Modifier.width(6.dp))
                Box(Modifier.size(50.dp).background(p.accent, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Mark.Next, p.onAccent, 27)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 27.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Stitches(Modifier.weight(1f))
            Copy(R.string.bloomafter_other_ideas, Section, Modifier.semantics { heading() })
            Stitches(Modifier.weight(1f))
        }
        if (stack) {
            Idea(true, Modifier.widthIn(max = 200.dp))
            Spacer(Modifier.height(20.dp))
            Idea(false, Modifier.widthIn(max = 200.dp))
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Idea(true, Modifier.weight(1f))
                Idea(false, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Idea(toast: Boolean, modifier: Modifier) {
    val p = Book.current
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(180f / 136)) {
            frame(180, 136) { if (toast) avocado(p.sage) else porridge(p.honey) }
        }
        Copy(if (toast) R.string.bloomafter_toast else R.string.bloomafter_oatmeal, Label, Modifier.padding(top = 6.dp, bottom = 5.dp))
        Fact(Mark.Time, if (toast) R.string.bloomafter_toast_duration else R.string.bloomafter_oatmeal_duration)
    }
}

@Composable
private fun Fact(mark: Mark, id: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(mark, Book.current.accent, 18)
        Copy(id, Small, color = Book.current.quiet)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Facts(compact: Boolean) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(if (compact) 11.dp else 17.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Fact(Mark.Time, R.string.bloomafter_duration)
        Fact(Mark.People, R.string.bloomafter_servings)
        Fact(Mark.Easy, R.string.bloomafter_difficulty)
    }
}

@Composable
private fun Recipe(saved: Boolean, compact: Boolean, back: () -> Unit, toggle: () -> Unit) {
    val p = Book.current
    val pad = if (compact) 18.dp else 26.dp
    val stackedMeasures = LocalDensity.current.fontScale > 1.25f
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Picture(saved, detail = true, onBack = back)
            Column(Modifier.fillMaxWidth().padding(horizontal = pad).padding(top = 10.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Copy(R.string.bloomafter_pancakes, Title.copy(fontSize = if (compact) 31.sp else 37.sp, lineHeight = 45.sp),
                    Modifier.semantics { heading() })
                Spacer(Modifier.height(9.dp))
                Facts(compact)
                Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Copy(R.string.bloomafter_ingredients, Section, Modifier.weight(1f).semantics { heading() })
                    if (!compact) Copy(R.string.bloomafter_quantity, Small, color = p.accent)
                }
                Produce.entries.forEach { ingredient ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 39.dp).semantics(mergeDescendants = true) {},
                        verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.size(31.dp)) { frame(32, 32) { food(ingredient) } }
                        Spacer(Modifier.width(11.dp))
                        val amountStyle = Body.copy(fontWeight = FontWeight.Bold)
                        if (stackedMeasures) {
                            Column(Modifier.weight(1f).padding(vertical = 5.dp)) {
                                Copy(ingredient.title, Body)
                                Copy(ingredient.amount, amountStyle, color = p.accent)
                            }
                        } else {
                            Copy(ingredient.title, Body)
                            Stitches(Modifier.weight(1f).padding(horizontal = 9.dp, vertical = 2.dp), true)
                            Copy(ingredient.amount, amountStyle)
                        }
                    }
                }
                Copy(R.string.bloomafter_method, Section, Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp)
                    .semantics { heading() })
                Copy(R.string.bloomafter_instructions, Body, Modifier.fillMaxWidth())
            }
        }
        val foreground = if (saved) p.page else p.onAccent
        Row(Modifier.padding(horizontal = pad).padding(top = 12.dp, bottom = 18.dp).fillMaxWidth()
            .heightIn(min = 60.dp).testTag("action").semantics { selected = saved }
            .press(ButtonShape, stringResource(if (saved) R.string.bloomafter_remove_recipe else R.string.bloomafter_save_recipe),
                toggle, if (saved) p.savedHeart else p.ink)
            .background(if (saved) p.ink else p.accent).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(if (saved) Mark.Loved else Mark.Heart, if (saved) p.savedHeart else foreground, 26)
            Copy(if (saved) R.string.bloomafter_saved_recipe else R.string.bloomafter_save_recipe, Label.copy(fontSize = 20.sp),
                color = foreground)
        }
    }
}

@Composable
private fun Stitches(modifier: Modifier, dots: Boolean = false) {
    val color = Book.current.stitch
    Canvas(modifier.height(2.dp)) {
        val step = (if (dots) 6.dp else 10.dp).toPx()
        var x = 1.dp.toPx()
        while (x < size.width) {
            if (dots) drawCircle(color, .95.dp.toPx(), Offset(x, center.y))
            else drawLine(color, Offset(x, center.y), Offset(x + step * .46f, center.y), 1.6.dp.toPx(), StrokeCap.Round)
            x += step
        }
    }
}

private enum class Produce(val title: Int, val amount: Int) {
    Flour(R.string.bloomafter_flour, R.string.bloomafter_flour_amount), Milk(R.string.bloomafter_milk, R.string.bloomafter_milk_amount),
    Egg(R.string.bloomafter_egg, R.string.bloomafter_egg_amount), Berries(R.string.bloomafter_berries, R.string.bloomafter_berries_amount),
    Powder(R.string.bloomafter_baking_powder, R.string.bloomafter_powder_amount)
}

@Composable
private fun Picture(saved: Boolean, detail: Boolean, onBack: () -> Unit = {}) {
    val p = Book.current
    val paper = if (detail) p.page else p.card
    Box(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(if (detail) 1.69f else 1.42f).clipToBounds()) {
            drawRect(if (saved) p.savedCloth else p.cloth)
            val stripe = (if (saved) p.savedCheck else p.check).copy(alpha = .35f)
            val step = size.width / 18f
            repeat(10) {
                val pos = step * (it * 2 - .45f)
                drawRect(stripe, Offset(pos, 0f), Size(step, size.height))
                drawRect(stripe, Offset(0f, pos), Size(size.width, step))
            }
            frame(380, 268) { breakfast(saved) }
            val radius = size.width / 32f
            repeat(16) {
                drawCircle(paper, radius * 1.12f, Offset((it * 2 + 1) * radius, size.height + radius * .14f))
            }
        }
        if (detail) {
            val label = stringResource(R.string.bloomafter_back_to_collection)
            Box(Modifier.padding(16.dp).size(50.dp).testTag("back")
                .semantics { contentDescription = label }.press(CircleShape, label, onBack)
                .background(p.page), contentAlignment = Alignment.Center) {
                Icon(Mark.Back, p.ink, 26)
            }
            if (saved) {
                Canvas(Modifier.align(Alignment.TopEnd).padding(end = 24.dp).size(47.dp, 68.dp)) {
                    frame(47, 68) {
                        fill(Berry) { m(0,0); l(47,0); l(47,67); l(24,55); l(0,67); close() }
                        translate(11.5f, 15f) { heart(Cream, true) }
                    }
                }
            }
        } else if (saved) {
            Row(Modifier.padding(top = 16.dp).background(Berry, RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp))
                .padding(start = 16.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Mark.Loved, Cream, 19)
                Copy(R.string.bloomafter_saved_recipe, Small.copy(fontWeight = FontWeight.Bold), color = Cream)
            }
        }
    }
}

private enum class Mark { Time, People, Easy, Next, Back, Heart, Loved }

@Composable
private fun Icon(mark: Mark, color: Color, edge: Int) {
    Canvas(Modifier.size(edge.dp)) {
        frame(24, 24) {
            when (mark) {
                Mark.Time -> {
                    drawCircle(color, 9.5f, Offset(12f, 12f), style = Stroke(2.2f))
                    line(color, 2.2f) { m(12,6); l(12,12); l(16,14) }
                }
                Mark.People -> {
                    drawCircle(color, 3.6f, Offset(9f, 7f), style = Stroke(2f))
                    line(color, 2f) {
                        m(2,20); c(2,12,16,12,16,20)
                        m(16,4); c(20,4,21,10,16,11)
                        m(18,14); c(21,15,22,17,22,20)
                    }
                }
                Mark.Easy -> line(color, 2f) {
                    m(5,16); c(-1,15,0,6,7,6); c(9,1,15,1,17,6)
                    c(24,6,25,15,19,16); l(19,21); l(5,21); close()
                    m(6,17); l(18,17)
                }
                Mark.Next, Mark.Back -> {
                    val reverse = (mark == Mark.Back) != (layoutDirection == LayoutDirection.Rtl)
                    rotate(if (reverse) 180f else 0f, Offset(12f, 12f)) {
                        line(color, 2.45f) { m(3,12); l(21,12); m(13,4); l(21,12); l(13,20) }
                    }
                }
                Mark.Heart, Mark.Loved -> heart(color, mark == Mark.Loved)
            }
        }
    }
}

private fun DrawScope.heart(color: Color, filled: Boolean) {
    val path = Path().apply {
        m(12,21); c(9,19,1,13,2,7); c(3,2,9,1,12,6); c(15,1,21,2,22,7)
        c(23,13,15,19,12,21); close()
    }
    drawPath(path, color, style = if (filled) Fill else Stroke(2.1f, join = StrokeJoin.Round))
}

@Composable
private fun Rays(reverse: Boolean) {
    val accent = Book.current.accent
    Canvas(Modifier.padding(horizontal = 12.dp).size(31.dp)) {
        frame(31,31) {
            scale(if (reverse) -1f else 1f, 1f, Offset(15.5f, 15.5f)) {
                line(accent, 3.8f) { m(19,3); l(25,10); m(4,11); l(17,16); m(10,26); l(21,23) }
            }
        }
    }
}

// A common set of inks for the food prints. Their paper and cloth follow the theme.
private val Chocolate = Color(0xFF57282A)
private val Crust = Color(0xFF85391A)
private val Honey = Color(0xFFFCAA27)
private val Cream = Color(0xFFFFFAE6)
private val Berry = Color(0xFFB71A42)
private val Red = Color(0xFFF73E48)
private val Green = Color(0xFF346345)
private val Lime = Color(0xFF96C943)
private val Plate = Color(0xFF326474)
private val Aqua = Color(0xFF95D7CC)
private val Shade = Color(0x414E1825)

private fun DrawScope.frame(w: Int, h: Int, draw: DrawScope.() -> Unit) {
    val factor = minOf(size.width / w, size.height / h)
    if (factor <= 0f) return
    translate((size.width - w * factor) / 2, (size.height - h * factor) / 2) {
        scale(factor, factor, Offset.Zero) { draw() }
    }
}

private fun Path.m(x: Int, y: Int) = moveTo(x.toFloat(), y.toFloat())
private fun Path.l(x: Int, y: Int) = lineTo(x.toFloat(), y.toFloat())
private fun Path.c(x1: Int, y1: Int, x2: Int, y2: Int, x: Int, y: Int) =
    cubicTo(x1.toFloat(), y1.toFloat(), x2.toFloat(), y2.toFloat(), x.toFloat(), y.toFloat())

private fun DrawScope.fill(color: Color, stroke: Color = Color.Unspecified, width: Float = 2f,
                           block: Path.() -> Unit) {
    val path = Path().apply(block)
    drawPath(path, color)
    if (stroke != Color.Unspecified) drawPath(path, stroke, style = Stroke(width, join = StrokeJoin.Round))
}

private fun DrawScope.line(color: Color, width: Float, block: Path.() -> Unit) {
    drawPath(Path().apply(block), color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.oval(color: Color, x: Int, y: Int, rx: Int, ry: Int,
                           stroke: Color = Color.Unspecified, width: Float = 2f) {
    val origin = Offset((x-rx).toFloat(), (y-ry).toFloat())
    val area = Size(rx*2f, ry*2f)
    drawOval(color, origin, area)
    if (stroke != Color.Unspecified) drawOval(stroke, origin, area, style = Stroke(width))
}

private fun DrawScope.at(x: Int, y: Int, scaleBy: Float = 1f, angle: Float = 0f,
                         block: DrawScope.() -> Unit) {
    translate(x.toFloat(), y.toFloat()) {
        rotate(angle, Offset.Zero) {
            scale(scaleBy, scaleBy, Offset.Zero) { block() }
        }
    }
}

private fun DrawScope.mochi() {
    fill(Cream, Chocolate, 2.1f) {
        m(2,25); c(2,6,20,6,29,10); c(40,12,46,29,37,33)
        c(27,37,1,38,2,25); close()
    }
    oval(Chocolate, 14,21,2,3); oval(Chocolate, 29,21,2,3)
    line(Chocolate,1.8f) { m(19,24); c(20,27,23,27,24,24) }
    oval(Color(0xFFFF9C95),9,26,3,2); oval(Color(0xFFFF9C95),34,26,3,2)
    fill(Lime, Chocolate, 1.7f) {
        m(20,10); c(18,4,12,1,9,3); c(10,8,15,10,20,10)
        c(19,3,28,1,32,2); c(31,8,24,10,20,10); close()
    }
}

private fun DrawScope.spark(x: Int, y: Int, radius: Float, color: Color) {
    at(x,y,radius / 14f) {
        fill(color) {
            m(0,-15); c(1,-6,3,-2,12,0); c(3,2,1,6,0,15)
            c(-1,6,-3,2,-12,0); c(-3,-2,-1,-6,0,-15); close()
        }
    }
}

private fun DrawScope.blue(x: Int, y: Int, r: Int, angle: Float) {
    at(x,y,r / 12f,angle) {
        oval(Color(0xFF4E478F),0,0,12,12,Color(0xFF2B244D),1.65f)
        oval(Color(0xFF736AC1),-2,-3,9,8)
        fill(Color(0xFF24204E)) {
            m(0,-10); l(3,-8); l(7,-9); l(6,-5); l(9,-2)
            l(4,-2); l(2,1); l(0,-3); l(-4,-4); l(0,-6); close()
        }
        oval(Color(0xFFC8C7F7),-6,-4,2,3)
        oval(Color(0xFFA39BDD),-5,3,1,1)
    }
}

private fun DrawScope.leaf(x: Int, y: Int, factor: Float, angle: Float) {
    at(x,y,factor,angle) {
        fill(Lime, Green, 2f) {
            m(0,0); c(-15,-11,-13,-25,1,-39); c(17,-25,13,-9,0,0); close()
        }
        fill(Color(0xFF53A24C)) { m(0,-1); l(1,-37); c(15,-22,11,-10,0,-1); close() }
        line(Green,1.4f) {
            m(0,0); l(1,-30); m(0,-9); l(-7,-18); m(1,-18); l(-6,-26)
            m(1,-13); l(8,-22); m(1,-23); l(6,-28)
        }
    }
}

private fun DrawScope.strawberry(x: Int, y: Int, factor: Float, angle: Float) {
    at(x,y,factor,angle) {
        fill(Red,Berry,2.3f) {
            m(0,24); c(-8,24,-24,5,-23,-7); c(-21,-24,-8,-23,0,-18)
            c(9,-23,25,-20,23,-5); c(23,6,8,24,0,24); close()
        }
        fill(Color(0xFFD61537)) {
            m(-9,18); c(8,19,21,-9,11,-18); c(37,-11,10,36,-9,18); close()
        }
        fill(Color(0xFFFF8380)) { m(-20,-3); c(-20,-16,-9,-18,-9,-11); c(-14,-8,-18,7,-20,-3) }
        repeat(4) { row ->
            val count = 5-row
            repeat(count) { j ->
                val dx = j*8 - (count-1)*4
                val dy = row*7-6
                at(dx, dy, 1f, dx.toFloat() * .85f) {
                    line(Color(0xFFFFDF89),2.1f) { m(0,-1); l(0,1) }
                }
            }
        }
        fill(Color(0xFF6EB442),Green,1.75f) {
            m(-2,-19); c(-5,-25,-17,-25,-18,-23); l(-8,-17)
            l(-16,-11); c(-10,-11,-5,-13,-3,-14); l(0,-7); l(5,-15)
            l(16,-12); l(10,-19); l(17,-23); c(12,-25,7,-24,3,-21)
            l(6,-28); l(2,-29); close()
        }
    }
}

private fun DrawScope.breakfast(saved: Boolean) {
    oval(Shade,199,199,158,57)
    oval(Shade,186,197,161,53)
    // A rim of turquoise porcelain with hand-painted blue dabs.
    oval(Aqua,190,187,157,62,Plate,2.4f)
    oval(Cream,190,180,160,61,Plate,2.6f)
    oval(Color(0xFFCAE9DA),190,180,132,49,Color(0xFF5EA99E),1.9f)
    oval(Color(0xFFFFF6D7),190,183,129,46)
    repeat(38) { n ->
        val a = n * Math.PI / 19
        val x = (190 + 146*cos(a)).toInt()
        val y = (180 + 54*sin(a)).toInt()
        at(x,y,1f,(27*sin(a-Math.PI/2)).toFloat()) {
            oval(Color(0xFF52A299),0,0,5,2)
        }
    }
    oval(Shade,192,183,119,42)
    fill(Color(0xFFDD641C), Crust,1.75f) {
        m(90,163); c(41,176,101,190,76,197)
        c(54,213,120,201,127,213); c(136,228,158,213,182,221)
        c(216,231,236,212,250,219); c(264,224,286,214,273,206)
        c(267,195,333,203,305,179); l(283,148); close()
    }
    line(Honey,3.2f) { m(137,215); c(146,219,152,216,163,217); m(181,218); l(194,220) }
    at(189,161) { cake(3) }
    at(193,139) { cake(2) }
    at(186,117) { cake(1) }
    at(191,95) { cake(0) }
    // Syrup follows the top ellipse and drips across several separate layers.
    fill(Color(0xFFD34C13), Crust,2f) {
        m(96,95); c(106,72,157,72,192,76); c(235,73,279,74,286,97)
        c(295,107,291,115,290,128); c(287,141,276,137,277,126)
        c(281,107,264,107,256,120); c(246,133,257,165,244,166)
        c(228,167,246,123,221,130); c(189,135,214,152,199,156)
        c(185,159,196,132,180,131); c(158,128,157,131,159,147)
        c(166,173,157,193,145,189); c(129,186,151,158,140,135)
        c(134,120,123,121,123,134); c(121,151,108,148,111,130)
        c(115,111,89,112,96,95); close()
    }
    fill(Color(0xFFF68114)) {
        m(98,95); c(127,72,238,66,280,94); c(294,112,243,108,223,120)
        c(194,135,86,117,98,95); close()
    }
    line(Color(0xFFFFBE36),4f) {
        m(100,98); c(110,107,130,105,140,115); m(150,119); c(175,128,207,118,212,119)
        m(248,111); l(269,105); m(146,138); c(151,149,146,159,146,165)
        m(242,137); l(242,149); m(282,123); l(282,128)
    }
    line(Cream,3.5f) {
        m(104,98); l(115,102); m(146,170); l(145,177); m(242,154); l(242,157)
        m(155,119); l(165,121); m(193,145); l(194,150); m(116,136); l(116,139)
    }
    oval(Shade,191,95,70,21)
    leaf(182,69,1.08f,-45f); leaf(183,65,1.3f,5f); leaf(203,71,1.2f,43f)
    blue(140,77,14,-61f); blue(242,81,13,17f)
    blue(213,62,14,52f); blue(175,58,13,-38f)
    // Whipped cream.
    fill(Cream, Crust,2f) {
        m(134,99); c(127,89,142,76,154,77); c(153,60,170,63,185,51)
        c(193,45,190,39,185,34); c(202,33,210,48,206,58)
        c(235,57,220,74,234,76); c(270,88,240,106,229,100)
        c(222,114,177,109,164,103); c(154,108,139,106,134,99); close()
    }
    val vanilla = Color(0xFFFFD48D)
    fill(vanilla) {
        m(141,101); c(183,105,210,85,221,75)
        c(257,79,241,103,229,98); c(212,115,186,96,165,101); close()
    }
    line(vanilla,4f) {
        m(162,76); c(174,67,204,73,205,51)
        m(167,85); c(192,82,208,80,214,67)
    }
    strawberry(153,82,1.09f,-28f)
    strawberry(224,86,1.04f,26f)
    blue(179,98,14,22f); blue(202,105,11,105f)
    blue(124,97,11,-55f); blue(255,99,10,35f)
    // Loose fruit on the plate.
    oval(Shade,84,194,29,9)
    leaf(80,188,.85f,-47f)
    strawberry(88,179,.86f,-31f)
    blue(63,189,11,-37f); blue(111,198,12,-14f)
    oval(Shade,290,200,32,9)
    blue(304,179,13,47f)
    leaf(287,199,.8f,57f); leaf(279,202,.74f,104f)
    strawberry(277,186,.96f,40f)
    blue(249,208,12,15f); blue(227,214,9,-52f)
    blue(319,197,8,19f)
    repeat(29) { i ->
        val x = 116 + (i*79)%151
        val y = 112 + (i*7)%19
        drawCircle(Cream, if (i%3 == 0) 1.6f else 1f, Offset(x.toFloat(),y.toFloat()))
    }
    spark(52,112,12f,Cream); spark(316,94,14f,Cream); spark(277,42,7f,Cream)
    if (saved) {
        at(62,63,1.36f,-19f) { heart(Berry,true) }
        at(301,45,1.28f,14f) { heart(Berry,true) }
    } else {
        line(Berry,4f) {
            m(65,68); l(80,77); m(80,49); l(91,64); m(100,42); l(104,56)
            m(289,63); l(298,49); m(301,75); l(317,66)
        }
    }
}

private fun DrawScope.cake(layer: Int) {
    val base = if (layer%2==0) Color(0xFFFFC967) else Color(0xFFFFB841)
    val dough = Path().apply {
        m(-108,0); c(-107,-48,108,-48,108,0)
        c(114,41,64,51,6,53); c(-51,55,-117,42,-108,0); close()
    }
    drawPath(dough, Brush.horizontalGradient(
        listOf(Color(0xFFDA681E), base, Color(0xFFFFD37A), base, Color(0xFFD3601B)), -109f,109f))
    drawPath(dough, Crust, style = Stroke(2.7f))
    line(Color(0xFFAC4617),2.3f) {
        m(-105,15); c(-99,36,-46,39,-15,39)
        m(20,39); c(50,38,97,33,106,13)
    }
    line(Color(0xFFFFE292),3.5f) {
        m(-95,28); c(-91,33,-75,37,-65,38)
        m(-29,45); c(-18,47,7,48,20,46)
        m(64,40); l(75,37)
    }
    repeat(17) { n ->
        val x = (n*73 + layer*11)%193 - 96
        val y = 42 - (x*x / 463) + (n*7+layer)%7
        drawCircle(Crust.copy(alpha = .5f), if (n%3 == 1) 1.55f else .95f, Offset(x.toFloat(), y.toFloat()))
    }
    oval(Color(0xFFFFCE62),0,0,108,36,Crust,2.2f)
    oval(Color(0xFFE47B20),0,1,102,31)
    line(Color(0xFFFFE7A3),2.6f) { m(-98,7); c(-95,15,-80,19,-67,21); m(61,24); l(80,18) }
}

private fun DrawScope.avocado(paper: Color) {
    fill(paper) {
        m(6,64); c(11,28,40,38,58,21); c(87,-6,133,8,139,30)
        c(183,38,184,96,145,104); c(136,130,94,137,75,122)
        c(29,141,0,103,6,64); close()
    }
    oval(Shade,93,105,58,12)
    at(90,65,1f,-14f) {
        fill(Color(0xFFC46721), Crust,2.5f) {
            m(-63,-24); c(-61,-48,61,-62,63,-26)
            l(61,-9); l(54,0); l(54,35); c(55,43,48,46,37,46)
            l(-39,46); c(-51,46,-56,42,-56,33); l(-56,-5)
            c(-61,-9,-65,-16,-63,-24); close()
        }
        fill(Color(0xFFFFAE3C), Crust,2f) {
            m(-64,-27); c(-63,-52,-27,-50,-4,-47)
            c(43,-56,83,-36,54,-11); l(54,26)
            c(55,35,49,38,38,38); l(-39,38)
            c(-51,38,-56,35,-56,25); l(-56,-10)
            c(-62,-15,-64,-19,-64,-27); close()
        }
        fill(Color(0xFFFFE495),Color(0xFFE38B2B),2f) {
            m(-50,-31); c(-39,-48,39,-47,51,-31)
            c(59,-14,44,-18,46,-7); l(46,23)
            c(47,33,-46,33,-47,24); l(-47,-10)
            c(-48,-16,-58,-20,-50,-31); close()
        }
        // Fanned avocado, with the dark edge of each slice facing the crust.
        repeat(6) { i ->
            at(-42+i*14,-9+(i%2)*3,1f,17f) {
                fill(Lime,Green,1.75f) {
                    m(0,-29); c(-14,-20,-14,19,4,35)
                    c(14,43,27,30,19,24); c(3,16,4,1,12,-15)
                    c(19,-26,9,-34,0,-29); close()
                }
                fill(Color(0xFFDAEA76)) {
                    m(5,-28); c(-6,-9,-6,26,13,34)
                    c(19,35,22,29,17,25); c(3,17,2,-1,12,-18)
                    c(16,-24,11,-29,5,-28); close()
                }
            }
        }
        fill(Cream, Chocolate,1.8f) {
            m(-8,-5); c(-15,-35,9,-26,16,-36); c(30,-47,46,-38,46,-25)
            c(75,-11,50,15,36,13); c(29,25,-4,22,-8,-5); close()
        }
        oval(Honey,24,-12,17,16,Color(0xFFE87910),2f)
        oval(Color(0xFFFFDC44),23,-15,14,11)
        oval(Cream,16,-19,4,3)
        repeat(13) { n ->
            at(-44 + (n*31)%88, -26 + (n*7)%51, 1f,n*66f) {
                oval(if (n%3==0) Berry else Chocolate,0,0,2,1)
            }
        }
    }
    leaf(132,111,.58f,68f); leaf(132,111,.52f,116f)
    spark(23,40,8f,Cream); spark(155,76,9f,Cream)
}

private fun DrawScope.porridge(paper: Color) {
    fill(paper) {
        m(10,56); c(16,22,43,6,73,17); c(105,-7,140,10,145,33)
        c(179,42,177,88,151,94); c(145,130,112,136,79,124)
        c(51,135,17,119,21,94); c(3,89,-1,73,10,56); close()
    }
    oval(Shade,92,114,49,9)
    oval(Aqua,91,111,28,7,Plate)
    fill(Color(0xFF65B8BA),Plate,2.5f) {
        m(25,58); c(25,132,155,132,155,58); close()
    }
    fill(Aqua) {
        m(27,60); l(116,60); c(111,108,44,131,27,60); close()
    }
    line(Cream,2.8f) { m(40,84); c(46,92,55,98,64,101) }
    repeat(10) {
        val x = 36 + it*12
        val y = 94 - ((90-x)*(90-x)/196)
        at(x,y,.9f,(x-90)*(-.5f)) { oval(Cream,0,0,2,4) }
    }
    oval(Cream,90,58,65,25,Plate,2.4f)
    oval(Color(0xFFF1BB78),90,59,58,20,Crust,1.45f)
    oval(Color(0xFFFFE6B7),89,61,55,17)
    repeat(29) { i ->
        val x = 45 + (i*31)%91
        val y = 50 + (i*37)%22
        at(x,y,.89f,i*41f) { oval(Color(0xFFD39B59),0,0,3,2); oval(Cream,0,-1,2,1) }
    }
    repeat(3) { i ->
        at(70+i*16,53+i*2,1f,-31f+i*26f) {
            fill(Color(0xFFE3C441), Green,1.7f) {
                m(0,-37); c(-11,-37,-9,-20,-17,-11)
                c(-28,6,-12,15,2,15); c(25,15,24,-3,15,-12)
                c(7,-21,10,-37,0,-37); close()
            }
            fill(Cream) {
                m(0,-34); c(-8,-34,-6,-19,-13,-10)
                c(-24,5,-11,12,0,12); c(21,11,18,0,11,-12)
                c(6,-20,8,-34,0,-34); close()
            }
            if (i == 2) {
                line(Crust,2.6f) { m(0,-36); c(-1,-40,1,-45,4,-48) }
                leaf(0,-40,.52f,72f)
                at(-3,-3,1f,16f) { oval(Crust,0,0,2,4) }
                at(4,-4,1f,-18f) { oval(Crust,0,0,2,4) }
            }
        }
    }
    blue(68,62,8,-14f); blue(82,69,7,51f); blue(130,61,7,23f)
    spark(24,26,9f,Cream); spark(158,40,7f,Cream)
}

private fun DrawScope.food(item: Produce) {
    when (item) {
        Produce.Flour -> at(16,16,1f,-7f) {
            fill(Color(0xFFFFD685),Chocolate,1.65f) {
                m(-9,-12); l(9,-12); l(8,-7); l(11,-1); l(10,13)
                l(-11,13); l(-11,-1); l(-8,-7); close()
            }
            line(Crust,1.7f) { m(-8,-8); l(8,-8) }
            oval(Cream,0,3,8,8)
            line(Crust,1.6f) {
                m(0,9); l(0,-3); m(-4,0); l(0,3); l(4,0); m(-4,4); l(0,7); l(4,4)
            }
        }
        Produce.Milk -> at(16,16,1f,7f) {
            fill(Cream,Plate,1.7f) {
                m(-4,-11); l(4,-11); l(4,-6); l(8,-1); l(8,11)
                c(8,14,-8,14,-8,11); l(-8,-1); l(-4,-6); close()
            }
            fill(Aqua,Plate,1.4f) { m(-8,0); l(8,0); l(8,9); l(-8,9); close() }
            fill(Red,Chocolate,1.45f) { m(-5,-13); l(5,-13); l(5,-10); l(-5,-10); close() }
            oval(Cream,0,4,3,3)
        }
        Produce.Egg -> at(16,16,1f,22f) {
            fill(Color(0xFFEFA561),Crust,1.75f) {
                m(0,-12); c(-8,-12,-17,12,0,12); c(17,12,8,-12,0,-12); close()
            }
            oval(Color(0xFFFFDA96),-1,-1,7,9)
            oval(Cream,-4,-3,2,3)
            oval(Crust,4,5,1,1)
        }
        Produce.Berries -> {
            strawberry(17,16,.44f,20f); blue(8,21,6,-48f); blue(23,23,5,32f)
        }
        Produce.Powder -> at(16,16,1f,-37f) {
            fill(Aqua,Plate,1.8f) {
                m(-15,-2); l(10,-2); c(15,-2,15,2,10,2); l(-15,2); close()
            }
            oval(Cream,-8,-1,8,5,Plate,1.7f)
            line(Plate,1.6f) { m(-15,-3); c(-11,-11,-5,-10,-1,-4) }
        }
    }
}
