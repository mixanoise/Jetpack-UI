package lab.round.stageb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val Ink = Color(0xFF120F17)
private val Cream = Color(0xFFFFEFD3)
private val Gold = Color(0xFFF3CB85)
private val Brass = Color(0xFFBC834F)
private val Silk = Color(0xFFDCC8BE)
private val Mint = Color(0xFF9FE2C8)
private val axis = Offset(212f, 0f)
private fun path(block: Path.() -> Unit) = Path().apply(block)
private fun DrawScope.paint(c: Color, block: Path.() -> Unit) = drawPath(path(block), c)
private fun DrawScope.wire(c: Color, w: Float, block: Path.() -> Unit) = drawPath(path(block), c, style = Stroke(w))
private fun DrawScope.star(x: Float, y: Float, r: Float, color: Color = Gold) = paint(color) {
    moveTo(x, y-r); lineTo(x+r*.14f, y-r*.19f); lineTo(x+r*.67f, y)
    lineTo(x+r*.14f, y+r*.19f); lineTo(x, y+r); lineTo(x-r*.14f, y+r*.19f)
    lineTo(x-r*.67f, y); lineTo(x-r*.14f, y-r*.19f); close()
}
private fun DrawScope.light(x: Float, y: Float, r: Float, c: Color) {
    val p = Offset(x, y)
    drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), p, r), r, p)
}
private fun DrawScope.pair(art: DrawScope.() -> Unit) {
    art()
    scale(-1f, 1f, axis, art)
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(enabled = detail) { detail = false }
    Box(modifier.fillMaxSize().background(Ink), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 424.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                if (!detail) Canvas(Modifier.fillMaxWidth().aspectRatio(424f / 432f)) {
                    scale(size.width / 424f, Offset.Zero) { garden() }
                }
                Row(Modifier.height(76.dp), verticalAlignment = Alignment.CenterVertically) {
                    Wing(); Type("ПАРТЕР", 18, Gold, track = 5f, strong = true); Wing(true)
                }
                if (detail) Box(Modifier.align(Alignment.CenterStart).padding(start = 12.dp).size(52.dp)
                    .testTag("back").semantics { contentDescription = "К афише" }
                    .clickable(role = Role.Button) { detail = false }, contentAlignment = Alignment.Center) {
                    Arrow(back = true)
                }
            }
            if (detail) Ticket(active) { active = !active } else Poster(active) { detail = true }
        }
    }
}

@Composable private fun Type(t: String, s: Int, c: Color = Cream, serif: Boolean = false,
                             track: Float = 0f, strong: Boolean = false, line: Int = s + 7) {
    BasicText(t, style = TextStyle(color = c, fontSize = s.sp, textAlign = TextAlign.Center,
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif, lineHeight = line.sp,
        fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal, letterSpacing = track.sp))
}
@Composable private fun Gap(h: Int) = Spacer(Modifier.height(h.dp))
@Composable private fun Wing(right: Boolean = false) {
    Canvas(Modifier.size(76.dp, 24.dp)) {
        val u = size.width / 76
        scale(if (right) -u else u, u, Offset.Zero) {
            translate(if (right) -76f else 0f) {
                for (j in -1..1) drawLine(Brass, Offset(2f+18*abs(j), 12f+4*j), Offset(46f-5*abs(j), 12f+4*j), 1f)
                star(52f, 12f, 8f)
            }
        }
    }
}
@Composable private fun Arrow(back: Boolean = false) {
    Canvas(Modifier.size(26.dp)) {
        val k = size.width / 26
        scale(k, Offset.Zero) {
            rotate(if (back) 180f else 0f, Offset(13f, 13f)) {
                wire(if (back) Cream else Ink, 1.9f) {
                    moveTo(2f, 13f); lineTo(24f, 13f); moveTo(16f, 5f); lineTo(24f, 13f); lineTo(16f, 21f)
                }
            }
        }
    }
}
@Composable private fun DateLine(compact: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Type("16 октября", if (compact) 25 else 31, serif = true)
        Canvas(Modifier.size(14.dp)) { star(center.x, center.y, center.y) }
        Type("19:30", if (compact) 25 else 31, serif = true)
    }
}
@Composable private fun Venue() = Type("Театр «Сфера»   ·   Большая сцена", 18, Silk)

@Composable private fun Poster(active: Boolean, open: () -> Unit) {
    Type("ПОЛНОЧНЫЙ", 45, serif = true, track = 2.4f, line = 54)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Wing(); Type("САД", 52, serif = true, track = 6f); Wing(true)
    }
    Gap(10); Venue(); Gap(22); DateLine(); Gap(4)
    Type("Два акта   ·   2 ч 10 мин", 17, Silk)
    Gap(24)
    Canvas(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(14.dp)) {
        drawLine(Brass.copy(.7f), Offset(0f, center.y), Offset(size.width, center.y), 1.dp.toPx())
        drawCircle(Ink, 14.dp.toPx()); star(center.x, center.y, center.y)
    }
    Gap(16)
    Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp).heightIn(min = 42.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        if (active) {
            Type("Бронь оформлена", 19, Mint, strong = true)
            Type("Ряд 6, место 14", 19, strong = true)
        } else {
            Type("Доступно 1 место", 19, Gold)
            Type("3 200 ₽", 26, strong = true)
        }
    }
    Gap(16); Button(false, false, open); Gap(26)
}

@Composable private fun Button(detail: Boolean, active: Boolean, onTap: () -> Unit) {
    val label = if (!detail) "Открыть билет" else if (active) "Бронь оформлена" else "Забронировать"
    val target = if (detail) Modifier.testTag("action").semantics {
        stateDescription = if (active) "Оформлено" else "Свободно"
        liveRegion = LiveRegionMode.Polite
    } else Modifier.testTag("open")
    Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().heightIn(min = 64.dp).then(target)
        .clickable(role = Role.Button, onClickLabel = if (active) "Снять бронь" else label, onClick = onTap),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val fill = if (active) listOf(Mint, Color(0xFFC2F2D9), Mint)
                else listOf(Color(0xFFE5AE69), Color(0xFFFFE5A9), Gold)
            fun corners(d: Float) = path {
                val w = size.width-d; val h = size.height-d; val a = 10.dp.toPx() - d*.5f
                moveTo(d+a, d); lineTo(w-a, d); lineTo(w, d+a); lineTo(w, h-a)
                lineTo(w-a, h); lineTo(d+a, h); lineTo(d, h-a); lineTo(d, d+a); close()
            }
            drawPath(corners(0f), Brush.horizontalGradient(fill))
            drawPath(corners(4.dp.toPx()), Ink.copy(.4f), style = Stroke(.8.dp.toPx()))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (active) Canvas(Modifier.size(21.dp)) { checkMark(center, center.x, Ink) }
            Type(label, 21, Ink, strong = true)
            if (!detail) Arrow()
        }
    }
}
private fun DrawScope.checkMark(o: Offset, r: Float, c: Color) = wire(c, r*.24f) {
    moveTo(o.x-r*.85f, o.y); lineTo(o.x-r*.26f, o.y+r*.6f); lineTo(o.x+r*.9f, o.y-r*.64f)
}

@Composable private fun Ticket(active: Boolean, action: () -> Unit) {
    Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF601F32), Color(0xFF221522), Color(0xFF391822))))
            for (j in listOf(1, 6)) {
                val d = j.dp.toPx()
                drawRect(Brass.copy(if (j == 1) 1f else .55f), Offset(d,d),
                    Size(size.width-2*d,size.height-2*d), style = Stroke(1.dp.toPx()))
            }
            for (x in listOf(0f, size.width)) for (y in listOf(0f, size.height)) {
                drawCircle(Ink, 15.dp.toPx(), Offset(x,y))
                star(if (x == 0f) 19.dp.toPx() else x-19.dp.toPx(),
                    if (y == 0f) 19.dp.toPx() else y-19.dp.toPx(), 9.dp.toPx())
            }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Gap(27)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Wing(); Type(if (active) "ИМЕННОЙ БИЛЕТ" else "БРОНИРОВАНИЕ", 15, Gold, track = 2f, strong = true); Wing(true)
            }
            Gap(12); Type("Полночный сад", 37, serif = true); Gap(4); Venue(); Gap(15); DateLine(true)
            Gap(16); Hall(active); Gap(8)
            Row(Modifier.fillMaxWidth().padding(horizontal = 34.dp), Arrangement.SpaceBetween) {
                Field("СЕКТОР", "Партер"); Field("РЯД", "6"); Field("МЕСТО", "14", if (active) Mint else Gold)
            }
            Gap(22)
            Canvas(Modifier.fillMaxWidth().height(26.dp)) {
                val y = center.y
                for (i in 2..48) drawLine(Brass, Offset((i-.35f)*size.width/50, y), Offset((i+.35f)*size.width/50,y), .9.dp.toPx())
                for (x in listOf(0f, size.width)) drawCircle(Ink, y, Offset(x, y))
            }
            Gap(15)
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (active) Field("ЗРИТЕЛЬ", "Анна Л.") else Field("ДОСТУПНО", "1 место")
                }
                Canvas(Modifier.size(54.dp)) {
                    val c = if (active) Mint else Gold
                    repeat(24) { rotate(it*15f) { drawLine(c, Offset(center.x,0f), Offset(center.x,center.y*.25f), 1.dp.toPx()) } }
                    drawCircle(c, center.x*.69f, style = Stroke(1.dp.toPx()))
                    if (active) checkMark(center, center.x*.45f, c) else star(center.x,center.y,center.y*.5f)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (active) Field("КОД БРОНИ", "МС-614", Mint) else Field("СТОИМОСТЬ", "3 200 ₽")
                }
            }
            Gap(30)
        }
    }
    Gap(24); Button(true, active, action); Gap(16)
    Type(if (active) "Демо · нажмите ещё раз, чтобы снять бронь" else "Демо · без оплаты и реальной брони", 16, Silk)
    Gap(16)
}
@Composable private fun Field(label: String, value: String, c: Color = Cream) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Type(label, 14, Gold, track = 1.6f); Gap(5); Type(value, 29, c, serif = true)
    }
}

@Composable private fun Hall(active: Boolean) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).aspectRatio(336f/204f), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.matchParentSize().semantics { contentDescription = "Схема партера. Ряд 6, место 14, справа от центра" }) {
            scale(size.width / 336f, Offset.Zero) {
                val arc = path { moveTo(38f,37f); cubicTo(103f,23f,233f,23f,298f,37f) }
                for (w in 1..9) drawPath(arc, Gold.copy(.04f), style = Stroke(w*2f))
                drawPath(arc, Gold, style = Stroke(2.4f))
                val accent = if (active) Mint else Gold
                for (row in 1..8) for (seat in 1..18) {
                    val dx = (seat-9.5f)*15 + when { seat <= 4 -> -15; seat > 14 -> 15; else -> 0 }
                    val x = 168+dx; val y = 50+16f*row - .00084f*dx*dx
                    if (row == 6 && seat == 14) continue
                    val c = if (row == 6) accent.copy(.81f) else Color(0xFF896776)
                    drawRoundRect(c, Offset(x-4.5f,y-4), Size(9f,7f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawLine(c, Offset(x-4,y+5f), Offset(x+4,y+5f), 1.5f)
                }
                val p = Offset(235.5f, 146f-.00084f*67.5f*67.5f)
                light(p.x,p.y,26f,accent.copy(.38f)); drawCircle(Ink,12f,p); drawCircle(accent,10f,p)
                if (active) checkMark(p,6f,Ink) else drawCircle(Ink,4f,p)
            }
        }
        Type("СЦЕНА", 14, Gold, track = 3.5f)
    }
}

// Poster artwork in a 424 × 432 viewport.
private fun DrawScope.garden() {
    val moon = Offset(212f, 203f)
    drawRect(Brush.verticalGradient(listOf(Ink, Color(0xFF102A35), Color(0xFF246461), Ink), 0f,415f), size = Size(424f,427f))
    light(212f,205f,164f,Color(0xA963AC90))
    for (r in listOf(151f,156f,167f)) drawCircle(Brass.copy(.85f), r, Offset(212f,229f), style = Stroke(if (r == 156f) 2f else .8f))
    repeat(60) {
        rotate(it*6f, moon) {
            drawLine(Gold.copy(.42f), Offset(212f,91f), Offset(212f,if (it%2 == 0) 60f else 78f), .75f)
        }
    }
    pair {
        paint(Color(0x24FFF3C4)) { moveTo(110f,67f); lineTo(266f,408f); lineTo(102f,408f); close() }
        paint(Color(0x16FFEFA9)) { moveTo(103f,67f); lineTo(215f,408f); lineTo(171f,408f); close() }
    }
    light(212f,203f,143f,Color(0x9FFFF3AD))
    for (r in listOf(101f,108f)) drawCircle(Gold, r, moon, style = Stroke(.9f))
    drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFF4CF), Gold, Color(0xFFE99159)),110f,300f),95f,moon)
    val grain = kotlin.random.Random(42)
    repeat(500) {
        val x = 50+grain.nextFloat()*324; val y = 66+grain.nextFloat()*317
        val lunar = (Offset(x,y)-moon).getDistance() < 94f
        drawCircle(if (lunar) Cream.copy(.19f) else Gold.copy(.64f),grain.nextFloat()*1.1f,Offset(x,y))
    }
    pair { star(105f,141f,10f); star(125f,276f,7f); star(94f,217f,5f); star(165f,100f,4f) }
    drawOval(Brush.horizontalGradient(listOf(Ink,Color(0xFFAA714D),Ink),93f,331f), Offset(93f,395f),Size(238f,16f))
    drawOval(Gold.copy(.55f),Offset(136f,402f),Size(152f,2f))
    pair { curtain() }
    dancer()
    pair {
        for (i in 0..8) {
            val x = 103f+5*i
            rotate((i-6)*11f, Offset(x,410f)) {
                val h = 69f+((i*37)%61)
                val leaf = path {
                    moveTo(x,410f); cubicTo(x-27,389f,x-25,430f-h,x,410f-h)
                    cubicTo(x-5,439f-h,x+31,380f,x,410f)
                }
                drawPath(leaf,Brush.verticalGradient(listOf(if (i%2 == 0) Color(0xFF50998A) else Color(0xFF23625F),Ink),410f-h,410f))
                wire(Gold.copy(.7f),.8f) { moveTo(x,410f); cubicTo(x+1,379f,x-12,438f-h,x,410f-h) }
            }
        }
        for (i in 0..4) {
            val end = Offset(46f+26*i,337f+((i*53)%36))
            wire(Brass,1.3f) { moveTo(119f,421f); cubicTo(130f,388f,end.x,end.y+23,end.x,end.y) }
            star(end.x,end.y,10f); light(end.x,end.y,14f,Gold.copy(.34f))
        }
    }
    drawRect(Brush.verticalGradient(listOf(Ink.copy(0f),Ink),400f,429f),Offset(0f,400f),Size(424f,32f))
}

private fun DrawScope.curtain() {
    val velvet = listOf(Color(0xFF270918),Color(0xFF8B1535),Color(0xFFCE4350),Color(0xFF700D2D),Color(0xFF31091F))
    val cloth = path {
        moveTo(142f,0f); cubicTo(132f,88f,98f,185f,49f,238f)
        cubicTo(72f,296f,93f,352f,93f,423f); lineTo(0f,423f); lineTo(0f,0f); close()
    }
    drawPath(cloth,Color(0xFF480B26))
    clipPath(cloth) {
        for (i in 0..5) {
            val x = 27f*i
            val fold = path {
                moveTo(x,0f); cubicTo(x*.98f,80f,x*.55f,207f,x*.36f,239f)
                cubicTo(x*.42f,285f,x*.71f,333f,x*.78f,434f)
            }
            for (j in velvet.indices) drawPath(fold, velvet[j], style = Stroke(27f-j*6f))
        }
        drawRect(Brush.verticalGradient(listOf(Ink.copy(.9f),Ink.copy(.15f),Ink.copy(.52f),Ink.copy(.1f)),0f,323f),size = Size(148f,426f))
    }
    wire(Brass,2f) { moveTo(142f,0f); cubicTo(132f,88f,98f,185f,49f,238f); cubicTo(72f,296f,93f,352f,93f,423f) }
    for (i in 0..2) {
        val h = 235f+i*4
        wire(if (i==1) Gold else Brass,3f) { moveTo(0f,h+8); cubicTo(14f,h+10,40f,h+6,51f,h) }
    }
    wire(Gold,1.6f) { moveTo(45f,244f); cubicTo(47f,256f,67f,271f,68f,286f) }
    drawCircle(Gold,4f,Offset(68f,285f))
    for (i in -3..3) drawLine(if (i%2 == 0) Gold else Brass,Offset(68f+i,290f),Offset(68f+2*i,310f),2f)
}

private fun DrawScope.dancer() {
    val dark = Color(0xFF210F1C)
    // Pointe, supporting leg and trailing leg.
    paint(dark) {
        moveTo(195f,252f); cubicTo(204f,291f,211f,306f,212f,329f)
        cubicTo(211f,345f,223f,371f,217f,383f); lineTo(224f,404f); lineTo(228f,404f)
        cubicTo(226f,377f,227f,352f,227f,339f); cubicTo(224f,313f,232f,284f,225f,263f)
        lineTo(195f,252f); moveTo(199f,265f); lineTo(144f,279f)
        cubicTo(124f,272f,98f,270f,85f,256f); lineTo(66f,242f)
        cubicTo(65f,249f,74f,252f,81f,265f); cubicTo(111f,278f,139f,301f,153f,302f); lineTo(201f,286f)
    }
    for (i in 0..2) drawLine(Gold,Offset(219f,366f+i*6),Offset(226f,373f+i*6),1f)
    // Bun, profile and uninterrupted contours of both arms.
    drawCircle(dark,10f,Offset(200f,157f))
    paint(dark) {
        moveTo(195f,252f); cubicTo(199f,227f,183f,207f,170f,191f)
        cubicTo(156f,171f,140f,157f,146f,147f); cubicTo(154f,134f,179f,125f,187f,112f)
        lineTo(208f,105f); lineTo(200f,111f); lineTo(190f,115f); lineTo(199f,116f)
        lineTo(184f,121f); cubicTo(177f,129f,158f,145f,155f,152f)
        cubicTo(166f,165f,188f,190f,201f,192f); cubicTo(212f,194f,209f,182f,201f,172f)
        cubicTo(193f,155f,221f,145f,227f,162f); lineTo(229f,167f); lineTo(234f,172f)
        lineTo(230f,173f); lineTo(229f,181f); cubicTo(226f,185f,217f,177f,216f,188f)
        cubicTo(216f,196f,231f,194f,250f,186f); cubicTo(268f,181f,282f,164f,291f,156f)
        lineTo(301f,144f); lineTo(298f,153f); lineTo(310f,146f); lineTo(301f,156f)
        lineTo(290f,162f); cubicTo(268f,190f,255f,195f,226f,207f)
        cubicTo(222f,211f,233f,217f,224f,224f); cubicTo(216f,233f,214f,244f,225f,263f); close()
    }
    drawCircle(Gold,2f,Offset(215f,171f)); star(215f,177f,4f)
    wire(Gold,1.4f) { moveTo(196f,162f); lineTo(193f,151f); lineTo(201f,156f); lineTo(202f,145f); lineTo(207f,153f) }
    val rose = Color(0xFFB51D43)
    paint(rose) { moveTo(188f,202f); lineTo(214f,217f); lineTo(226f,205f); cubicTo(225f,218f,206f,229f,222f,254f); lineTo(195f,254f); close() }
    wire(Gold,1.3f) { moveTo(192f,211f); lineTo(211f,226f); lineTo(223f,213f); moveTo(211f,226f); lineTo(209f,246f) }
    paint(Color(0xFF741435)) {
        moveTo(85f,217f); cubicTo(146f,215f,172f,252f,218f,246f)
        cubicTo(269f,248f,280f,276f,338f,306f)
        cubicTo(287f,353f,96f,314f,85f,217f)
    }
    for (i in 0..7) {
        val x = 77f+i*32f; val y = 220f+109*sin(i*.32f)
        val petal = path {
            moveTo(195f,244f); cubicTo(172f,249f,x+30,y-47,x,y)
            cubicTo(x+25,y-12,x+27,y+26,x+57,y+10); cubicTo(x+13,y-5,237f,240f,217f,244f); close()
        }
        drawPath(petal,Brush.linearGradient(listOf(Color(0xFF670D32),rose,Color(0xFFFF7958),Gold),Offset(206f,242f),Offset(x,y+20)))
        drawPath(petal,Gold.copy(.65f),style = Stroke(.8f))
    }
    wire(Gold,2f) { moveTo(194f,244f); lineTo(208f,250f); lineTo(218f,244f) }
    star(208f,250f,6f)
}
