package lab.round.stagea

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import kotlin.math.*
import kotlin.random.Random

private val wine = Color(0xff170e16)
private val ink = Color(0xff111322)
private val navy = Color(0xff102333)
private val paper = Color(0xffffefd0)
private val gold = Color(0xffedc47f)
private val bronze = Color(0xff935b32)
private val rose = Color(0xff702335)
private val clear = Color.Transparent
private val metal = Brush.linearGradient(listOf(Color(0xffedbd71), paper, Color(0xffe4b36c)))
private val O = Offset.Zero
private fun path(s: String) = PathParser().parsePathString(s).toPath()
private fun DrawScope.shape(d: String, c: Color, w: Float = 0f) =
    drawPath(path(d), c, style = if (w > 0) Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round) else Fill)
private fun DrawScope.star(x: Float, y: Float, r: Float, c: Color = gold) {
    drawPath(Path().apply {
        moveTo(x, y-r)
        lineTo(x+r*.22f, y-r*.2f); lineTo(x+r*.78f,y); lineTo(x+r*.22f,y+r*.2f)
        lineTo(x,y+r); lineTo(x-r*.22f,y+r*.2f); lineTo(x-r*.78f,y); lineTo(x-r*.22f,y-r*.2f); close()
    }, c)
}
private fun DrawScope.mirror(width: Float, block: DrawScope.() -> Unit) {
    block()
    scale(-1f, 1f, Offset(width/2,0f), block)
}
@Composable private fun Sketch(m: Modifier, width: Int, height: Int, draw: DrawScope.() -> Unit) {
    Canvas(m) {
        scale(size.width/width, size.height/height, O) {
            inset(0f, 0f, size.width-width, size.height-height, draw)
        }
    }
}
@Composable private fun Label(s: String, pt: Int, color: Color = paper, serif: Boolean = false, space: Float = 0f, bold: Boolean = false) {
    BasicText(s, maxLines = 1, style = TextStyle(color = color, fontSize = pt.sp, letterSpacing = space.sp,
        fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal))
}
@Composable private fun Gap(n: Int) = Spacer(Modifier.height(n.dp))
@Composable private fun Header(back: (() -> Unit)?) {
    Box(Modifier.fillMaxWidth().height(70.dp), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Sketch(Modifier.size(32.dp,26.dp),32,26) {
                for (i in -3..3) rotate(i*20f,Offset(16f,23f)) {
                    shape("M16 23 L13.5 8 L16 2 L18.5 8 Z",gold)
                }
                shape("M11 25 H21",gold,1.5f)
            }
            Label("ПАРТЕР",21,paper,true,4f)
        }
        if (back != null) Box(Modifier.align(Alignment.CenterStart).padding(start=12.dp).size(48.dp)
            .testTag("back").semantics { contentDescription = "Назад к афише" }
            .clickable(role = Role.Button, onClick = back), contentAlignment = Alignment.Center) {
            Sketch(Modifier.size(26.dp),26,26) { shape("M12 4 L3 13 L12 22 M3 13 H24", paper, 2f) }
        }
    }
}

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    val back = { detail = false }
    if (!LocalInspectionMode.current && LocalOnBackPressedDispatcherOwner.current != null)
        BackHandler(enabled = detail, onBack = back)
    Box(modifier.fillMaxSize().background(wine),contentAlignment = Alignment.TopCenter) {
        key(detail) {
            Column(Modifier.widthIn(max = 424.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(714.dp)) {
                    Sketch(Modifier.fillMaxWidth().height(494.dp),424,494) {
                        if (!detail) garden()
                        mirror(424f) { curtain() }
                        drawRect(Brush.verticalGradient(0f to wine, .19f to clear, .66f to clear,
                            .83f to wine, 1f to wine))
                    }
                    Header(if (detail) back else null)
                    if (detail) Ticket(active) else Poster(active)
                }
                Gap(25)
                Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(64.dp)
                    .then(if (detail) Modifier.testTag("action") else Modifier.testTag("open")).clickable(role = Role.Button) {
                        if (detail) active = !active else detail = true
                    }, contentAlignment = Alignment.Center) {
                    Sketch(Modifier.fillMaxSize(),376,64) {
                        drawPath(path("M0 8 L8 0 H368 L376 8 V56 L368 64 H8 L0 56 Z"), metal)
                        shape("M5 10 L10 5 H366 L371 10 V54 L366 59 H10 L5 54 Z",bronze.copy(.68f),.8f)
                    }
                    Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (detail && active) Sketch(Modifier.size(22.dp),22,22) { shape("M2 11 L9 18 L20 4",wine,2.5f) }
                        Label(if (!detail) "Открыть билет" else if (active) "Бронь оформлена" else "Забронировать",
                            21, wine, bold = true)
                        if (!detail) Sketch(Modifier.size(22.dp),22,22) { shape("M1 11 H21 M13 3 L21 11 L13 19",wine,2f) }
                    }
                }
                Gap(15)
                Label(if (active && detail) "Демо · Нажмите ещё раз, чтобы снять бронь" else "Демонстрация · Без бронирования и оплаты", 14, Color(0xffc7afb0))
                Gap(18)
            }
        }
    }
}

@Composable private fun Theatre(c: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        repeat(2) { i ->
            Sketch(Modifier.size(40.dp,12.dp),40,12) {
                scale(if (i == 0) 1f else -1f,1f) {
                    shape("M0 6 H31",c,.8f); star(34f,6f,5f,c)
                }
            }
            if (i == 0) Label("ТЕАТР «СФЕРА»", 15, c, space = 2.5f, bold = true)
        }
    }
}
@Composable private fun Poster(active: Boolean) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Gap(393)
        Theatre(gold)
        Gap(4)
        Label("Полночный сад", 46, paper, true, -.8f)
        Spacer(Modifier.weight(1f))
        Sketch(Modifier.fillMaxWidth().height(18.dp),376,18) {
            mirror(376f) {
                shape("M0 9 H170 L178 5 M105 13 H171 L178 17",gold.copy(.7f),.8f)
            }
            star(188f,9f,9f)
        }
        Gap(19)
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Sketch(Modifier.size(26.dp),26,26) {
                drawRoundRect(gold,Offset(2f,5f),Size(22f,19f),CornerRadius(3f),style=Stroke(1.6f))
                shape("M2 11 H24 M8 2 V8 M18 2 V8",gold,1.7f)
                star(13f,17f,4f)
            }
            Label("16 октября",29,serif=true)
            Box(Modifier.width(1.dp).height(24.dp).background(gold.copy(.45f)))
            Sketch(Modifier.size(26.dp),26,26) {
                drawCircle(gold,11f,style = Stroke(1.7f)); shape("M13 6 V13 L18 16",gold,1.7f)
            }
            Label("19:30",29,serif=true)
        }
        Gap(12)
        Label("Большая сцена    ·    2 акта    ·    2 ч 10 мин",18,Color(0xffe8cfc2))
        Gap(28)
        Box(Modifier.fillMaxWidth().height(96.dp)) {
            Sketch(Modifier.fillMaxSize(),376,96) {
                val edge = path("M1 1 H375 V38 C362 38 362 58 375 58 V95 H1 V58 C14 58 14 38 1 38 Z")
                drawPath(edge,Brush.linearGradient(listOf(rose.copy(.85f),Color(0xff311624))))
                drawPath(edge,gold.copy(.65f),style=Stroke(1f))
                for (i in 0..10) drawLine(gold.copy(.6f),Offset(238f,8f+i*8),Offset(238f,12f+i*8),1f)
            }
            Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically) {
                Spacer(Modifier.width(23.dp))
                Sketch(Modifier.size(32.dp),32,32) {
                    shape("M6 14 V7 Q6 2 12 2 H20 Q26 2 26 7 V14 M6 26 V30 M26 26 V30",gold,1.8f)
                    shape("M7 20 H25 V16 C25 12 31 12 31 16 V22 Q31 26 27 26 H5 Q1 26 1 22 V16 C1 12 7 12 7 16 Z",gold,1.8f)
                    if (active) shape("M12 10 L15 13 L21 7",gold,2f)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Label(if (active) "Бронь оформлена" else "Доступно",16,gold)
                    Gap(2)
                    Label(if (active) "Ряд 6 · Место 14" else "1 место",22,bold=true)
                }
                Box(Modifier.width(138.dp),contentAlignment=Alignment.Center) {
                    Label("3 200 ₽",24,paper,true)
                }
            }
        }
    }
}

@Composable private fun Ticket(active: Boolean) {
    Box(Modifier.padding(start=24.dp,end=24.dp,top=84.dp).fillMaxWidth().height(630.dp)) {
        Sketch(Modifier.fillMaxSize(),376,630) {
            val cut = path("M0 18 H9 V9 H18 V0 H358 V9 H367 V18 H376 V612 H367 V621 H358 V630 H18 V621 H9 V612 H0 Z")
            drawPath(cut, Brush.linearGradient(listOf(gold,paper, Color(0xffffe3b5),paper,gold)))
            shape("M7 24 H15 V15 H24 V7 H352 V15 H361 V24 H369 V606 H361 V615 H352 V623 H24 V615 H15 V606 H7 Z",bronze,1f)
            mirror(376f) {
                shape("M12 142 V29 H29 V12 H95 M20 99 V37 H37 V20 H60",bronze.copy(.53f),.85f)
                star(29f,29f,7f,bronze)
                // Fine engraved flourishes on each half of the ticket.
                for (k in 0..12) {
                    val r = 12f+4*k
                    drawArc(bronze.copy(.28f),270f,90f,false,Offset(7f-r,178f-r),Size(2*r,2*r),style=Stroke(.5f))
                    drawArc(bronze.copy(.28f),0f,90f,false,Offset(7f-r,510f-r),Size(2*r,2*r),style=Stroke(.5f))
                }
            }
            drawRect(navy,Offset(0f,178f),Size(376f,326f))
            shape("M7 178 V504 M369 178 V504 M0 184 H376",gold.copy(.64f),.8f)
            for (i in 0..49) drawLine(bronze,Offset(15f+7*i,510f),Offset(18f+7*i,510f),1f)
            mirror(376f) {
                drawCircle(wine,12f,Offset(0f,178f)); drawCircle(wine,12f,Offset(0f,504f))
            }
            seats()
        }
        Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
            Gap(27)
            Theatre(rose)
            Gap(5)
            Label("Полночный сад",36,ink,true,-.5f)
            Gap(6)
            Label("16 октября   ·   19:30",21,ink,bold = true)
            Gap(5)
            Label("Большая сцена   ·   2 акта   ·   2 ч 10 мин",16,rose)
        }
        Box(Modifier.padding(top=193.dp).fillMaxWidth(),contentAlignment=Alignment.Center) {
            Label("СЦЕНА",14,gold,space=4f,bold=true)
        }
        Row(Modifier.padding(top=421.dp).fillMaxWidth().height(74.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
            for ((key,value) in listOf("ЗОНА" to "Партер","РЯД" to "6","МЕСТО" to "14")) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Label(key,13,gold,space=1.9f,bold=true)
                    Gap(1)
                    Label(value,28,paper,true)
                }
                if (key != "МЕСТО") Box(Modifier.width(1.dp).height(37.dp).background(gold.copy(.36f)))
            }
        }
        Row(Modifier.padding(top=511.dp,start=30.dp,end=30.dp).fillMaxWidth().height(108.dp),
            horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label(if (active) "БИЛЕТ НА ИМЯ" else "ПРЕДЛОЖЕНИЕ",13,rose,space=1.3f,bold=true)
                Gap(4)
                Label(if (active) "Анна Л." else "1 место",25,ink,true)
            }
            if (active) Sketch(Modifier.size(56.dp),56,56) {
                repeat(16) { i ->
                    rotate(i*22.5f) {
                        shape("M21 9 L28 1 L35 9 L28 15 Z",rose)
                    }
                }
                drawCircle(rose,22f)
                drawCircle(gold,19f,style=Stroke(1.1f))
                shape("M18 28 L25 35 L38 21",paper,2.7f)
            } else Sketch(Modifier.size(17.dp,52.dp),17,52) {
                shape("M8.5 0 V15 M8.5 37 V52",bronze,.8f)
                star(8.5f,26f,8f,bronze)
            }
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.End) {
                Label(if (active) "КОД БРОНИ" else "СТОИМОСТЬ",13,rose,space=1.3f,bold=true)
                Gap(4)
                Label(if (active) "МС-614" else "3 200 ₽",25,ink,true)
            }
        }
    }
}

private fun DrawScope.seats() {
    drawPath(path("M79 228 Q188 196 297 228 L360 361 H16 Z"),
        Brush.verticalGradient(listOf(gold.copy(.22f),clear),208f,302f))
    shape("M79 228 Q188 196 297 228",gold,2f)
    shape("M65 227 Q44 231 24 239 M311 227 Q332 231 352 239", gold.copy(.5f),1f)
    // Two aisles and a curved front row. Seat numbers increase from left to right.
    for (row in 1..7) for (seat in 1..18) {
        val d = seat-9.5f
        val x = 188f+d*17.5f + if (seat <= 4) -12 else if (seat >= 15) 12 else 0
        val y = 246f+(row-1)*21.5f+18f*(1-d*d/72.25f)
        val selected = row==6 && seat==14
        val c = if (selected) paper else Color(0xff597486)
        if (selected) {
            drawCircle(Brush.radialGradient(listOf(gold.copy(.78f),clear),Offset(x,y),24f),24f,Offset(x,y))
            drawCircle(gold,9.8f,Offset(x,y),style=Stroke(1.6f))
        }
        rotate(-d*1.3f,Offset(x,y)) {
            drawRoundRect(c,Offset(x-5.4f,y-5.7f),Size(10.8f,8.4f),CornerRadius(2.5f))
            drawRoundRect(c,Offset(x-6f,y+4),Size(12f,2.3f),CornerRadius(1f))
        }
    }
    mirror(376f) { shape("M23 415 H174",gold.copy(.55f),.8f) }
    star(188f,415f,7f)
}

private fun DrawScope.garden() {
    val moon = Offset(208f,192f)
    drawRect(Brush.radialGradient(listOf(Color(0xffa8cccc),Color(0xff245260),navy,ink),moon,240f))
    mirror(424f) {
        drawPath(path("M90 25 L101 20 L289 361 H122 Z"),Brush.verticalGradient(listOf(paper.copy(.15f),clear),35f,327f))
        shape("M76 336 V198 A136 136 0 0 1 212 62 M81 336 V198 A131 131 0 0 1 212 67",gold.copy(.4f),.85f)
    }
    val rng = Random(614)
    repeat(215) {
        val x = 50+rng.nextFloat()*324; val y = 56+rng.nextFloat()*284
        if (it%11 == 0) star(x,y,2+rng.nextFloat()*5)
        else drawCircle(paper.copy(rng.nextFloat()*.7f+.18f),rng.nextFloat()*1.2f,Offset(x,y))
    }
    drawCircle(Brush.radialGradient(listOf(paper,Color(0xffffe3aa), Color(0xffedbb78)),Offset(182f,154f),140f),94f,moon)
    drawCircle(paper,94f,moon,style=Stroke(1.3f))
    drawCircle(gold.copy(.68f),102f,moon,style=Stroke(.85f))
    for(i in 0..63) rotate(i*5.625f,moon) {
        drawLine(gold.copy(.58f),Offset(208f,86f),Offset(208f,if (i%4==0) 75f else 82f),.85f)
    }
    for(i in 0..34) {
        val a = rng.nextDouble()*PI*2; val r = rng.nextFloat()*80
        drawCircle(paper.copy(.16f),1f+rng.nextFloat()*7f,moon+Offset(cos(a).toFloat()*r,sin(a).toFloat()*r))
    }
    drawPath(path("M0 274 Q86 231 153 289 Q212 327 277 293 Q367 245 424 262 V430 H0 Z"),
        Brush.verticalGradient(listOf(Color(0xff28515b),ink),265f,357f))
    mirror(424f) {
        for(i in 0..4) translate(73f+i*22,348f) {
            scale(1f,1.3f-.12f*i,O) {
                shape("M-11 0 Q-15 -50 0 -114 Q13 -51 11 0 Z",Color(0xff132936))
            }
        }
        branch(115f,359f,-23f,1.2f,Color(0xff487876))
        branch(135f,363f,13f,.86f,Color(0xff336161))
    }
    drawRect(Brush.verticalGradient(listOf(ink, wine),343f,399f),Offset(0f,343f),Size(424f,151f))
    drawOval(Brush.radialGradient(listOf(gold.copy(.66f), clear),Offset(207f,358f),123f),Offset(84f,349f),Size(246f,19f))
    repeat(22) {
        val x = 140+rng.nextFloat()*113; val y = 349+rng.nextFloat()*20
        drawLine(gold.copy(.43f),Offset(x,y),Offset(x+28*rng.nextFloat(),y),.7f)
    }
    dancer()
    mirror(424f) {
        branch(91f,387f,-13f,1.04f,Color(0xffbf8549))
        branch(113f,400f,37f,.77f,gold)
        branch(79f,401f,14f,.94f,Color(0xff387276))
    }
}

private fun DrawScope.branch(x: Float,y: Float,angle: Float,zoom: Float,c: Color) = translate(x,y) {
    rotate(angle,O) { scale(zoom,zoom,O) {
        shape("M0 0 Q-20 -65 2 -109",c,1.35f)
        for (j in 0..5) {
            val t = .14f+j*.14f
            translate(-40*t*(1-t)+2*t*t,-130*t*(1-t)-109*t*t) {
                mirror(0f) { scale(1.23f-t*.6f,1f,O) {
                    shape("M0 1 Q-20 -8 -24 -32 Q-6 -22 0 1",c)
                    shape("M0 0 L-18 -23",ink.copy(.38f),.7f)
                } }
            }
        }
        star(3f,-114f,6f)
    } }
}

private fun DrawScope.dancer() {
    val black = Color(0xff100f1d)
    // The supporting foot and the lifted leg.
    shape("M215 234 Q204 270 204 290 Q197 309 200 336 C199 344 200 350 205 358 L209 358 Q210 350 207 338 L215 294 Q241 252 239 237 Z",black)
    shape("M206 314 L201 321 L206 327 L200 332 L206 336 M201 342 L208 350",gold,.86f)
    shape("M224 218 C242 206 259 210 279 199 C297 183 310 183 316 173 Q322 159 332 157 C334 161 329 164 326 169 Q325 178 318 181 L286 209 Q250 239 225 242 Z",black)
    shape("M316 173 Q322 159 332 157 M313 176 L316 182 M310 178 L313 185",gold,.8f)
    // Profile, chignon, wrists and torso.
    drawCircle(black,8.4f,Offset(195f,138f))
    shape("M190 173 Q191 167 185 163 Q175 168 175 162 L174 159 L170 157 L174 151 C174 133 199 134 199 152 Q196 166 206 168 C200 171 196 178 190 173",black)
    shape("M179 141 Q195 139 198 155 M189 141 L190 134 M194 145 L202 142",gold,1.2f)
    star(188f,155f,3f); drawCircle(gold,1.6f,Offset(188f,161f))
    shape("M194 170 C171 177 160 183 147 181 Q124 179 114 172 L107 164 L108 171 L95 166 Q97 174 112 178 Q130 187 145 189 C164 193 179 185 190 187 Z",black)
    shape("M96 166 L108 171 L107 164 L114 172 M116 173 L114 178 M252 92 L254 94 L263 79",gold,.8f)
    shape("M189 172 C208 166 221 150 231 138 C245 122 248 109 251 99 L251 90 L254 94 L263 79 Q265 87 257 100 C253 123 246 140 234 151 L209 179 Q218 209 231 215 L213 227 C211 207 181 202 189 172",black)
    shape("M189 181 Q200 186 209 171 M198 186 L215 209 M204 182 Q208 194 217 200 M210 214 Q221 218 227 211",gold,1.1f)
    star(200f,184f,4f)
    // Layers of silk, then the embroidered hem.
    drawPath(path("M212 216 C190 227 150 218 121 257 Q168 242 181 255 Q148 260 127 300 C161 278 181 305 216 282 C250 264 285 318 336 264 C289 275 306 226 229 211 Z"),
        Brush.linearGradient(listOf(Color(0xff153946),black,Color(0xff17404e)),Offset(145f,240f),Offset(287f,284f)))
    shape("M213 217 Q155 223 121 257 Q168 242 181 255 Q148 260 127 300 Q176 279 209 283 M229 211 C306 226 289 275 336 264 Q301 302 254 285",gold,1f)
    shape("M215 220 C196 244 164 221 119 273 M219 218 C205 256 164 246 147 284 M222 218 Q219 254 176 284 M226 218 Q225 261 246 276 M228 217 C254 259 278 290 327 272 M237 219 C271 234 278 274 311 272",gold.copy(.68f),1f)
    for(i in 0..15) star(157f+10*i,263f+sin(i*5f)*11,if (i%3==0) 3f else 1.7f)
}

private fun DrawScope.curtain() {
    val edge = "M127 0 C104 135 78 162 42 233 Q50 315 100 407"
    val fabric = path("$edge H0 V0 Z")
    for(i in 0 until 108) scale(1f-i/108f,1f,O) {
        val shine = sin(PI*i/18).pow(4).toFloat() * (1f - .003f*i)
        drawPath(fabric,lerp(Color(0xff390c1b),Color(0xffc9384a),shine))
    }
    drawPath(fabric,Brush.verticalGradient(listOf(wine.copy(.5f),clear,wine.copy(.53f),clear,wine),0f,410f))
    shape(edge,gold,1.25f)
    scale(.955f,1f,O) { shape(edge,gold.copy(.65f),.9f) }
    shape("M-4 210 Q12 230 48 230 L46 238 Q12 237 -4 219",bronze)
    shape("M-4 210 Q12 230 48 230 M-4 215 Q12 234 47 234 M-4 220 Q12 238 46 238 M42 237 Q53 241 56 266",gold,1.6f)
    drawCircle(gold,5f,Offset(56f,266f))
    drawPath(path("M54 270 L59 270 Q64 283 64 298 Q59 301 51 300 Q55 284 54 270"),metal)
    shape("M56 274 L56 298 M58 274 L60 298",bronze,1f)
}
