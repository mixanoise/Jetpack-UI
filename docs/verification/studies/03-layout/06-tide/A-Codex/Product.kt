package lab.round.tidea

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.random.Random

private val Paper = Color(0xFFFFFDF7)
private val Ink = Color(0xFF103C40)
private val Muted = Color(0xFF536D6C)
private val Sea = Color(0xFF007B78)
private val Foam = Color(0xFFDDF1E8)
private val Ember = Color(0xFFBC4B27)
private val Apricot = Color(0xFFFFB578)
private val Rule = Color(0xFFD7E2DC)

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var active by rememberSaveable { mutableStateOf(initialActive) }
    Column(modifier.fillMaxSize().background(Paper)) {
        Bay(detail) { detail = false }
        if (detail) Reminder(active) { active = !active }
        else Forecast(active) { detail = true }
    }
}

@Composable
private fun Type(value: String, size: Int, weight: Int = 500, color: Color = Ink, spacing: Float = 0f) {
    BasicText(value, style = TextStyle(color = color, fontSize = size.sp,
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight(weight),
        letterSpacing = spacing.sp), maxLines = 1)
}

private enum class Mark { Wave, Back, Date, Rise, Next, Bell, Camera, Check }

@Composable
private fun Sign(mark: Mark, side: Int, color: Color = Ink) {
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            val pen = Stroke(1.8f, cap = StrokeCap.Round)
            fun line(x: Int, y: Int, u: Int, v: Int) =
                drawLine(color, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), 1.8f, StrokeCap.Round)
            when (mark) {
                Mark.Wave -> {
                    for (j in 0..2) {
                        val y = 7f + j * 5
                        drawPath(Path().apply {
                            moveTo(1f, y)
                            cubicTo(9f, y - 7f, 14f, y + 7f, 23f, y - 1f)
                        }, color, style = pen)
                    }
                }
                Mark.Back -> { line(3,12,21,12); line(3,12,11,4); line(3,12,11,20) }
                Mark.Next -> { line(3,12,21,12); line(13,4,21,12); line(13,20,21,12) }
                Mark.Rise -> { line(2,18,10,10); line(10,10,14,14); line(14,14,22,6); line(16,6,22,6); line(22,6,22,12) }
                Mark.Check -> { line(3,12,9,18); line(9,18,21,5) }
                Mark.Date -> {
                    drawRoundRect(color, Offset(3f,5f), Size(18f,16f), CornerRadius(3f), style = pen)
                    line(8,3,8,7); line(16,3,16,7); line(3,10,21,10)
                }
                Mark.Camera -> {
                    drawPath(Path().apply {
                        moveTo(4f,7f); lineTo(8f,7f); lineTo(10f,4f); lineTo(14f,4f); lineTo(16f,7f)
                        lineTo(20f,7f); quadraticTo(22f,7f,22f,9f); lineTo(22f,18f)
                        quadraticTo(22f,20f,20f,20f); lineTo(4f,20f); quadraticTo(2f,20f,2f,18f)
                        lineTo(2f,9f); quadraticTo(2f,7f,4f,7f); close()
                    }, color, style = pen)
                    drawCircle(color, 3.7f, Offset(12f,13f), style = pen)
                }
                Mark.Bell -> {
                    drawPath(Path().apply {
                        moveTo(3f,18f); cubicTo(8f,12f,2f,4f,12f,4f)
                        cubicTo(22f,4f,16f,12f,21f,18f); close()
                        moveTo(10f,21f); quadraticTo(12f,23f,14f,21f)
                    }, color, style = pen)
                    line(12,2,12,4)
                }
            }
        }
    }
}

@Composable
private fun Bay(detail: Boolean, back: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(350.dp)) {
        Canvas(Modifier.matchParentSize().clip(RoundedCornerShape(0.dp))) {
            scale(size.width / 424, size.height / 350, Offset.Zero) { shoreline() }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                if (detail) {
                    Row(Modifier.fillMaxHeight().testTag("back").clickable(role = Role.Button, onClick = back),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Sign(Mark.Back, 23)
                        Type("Назад", 18, 600)
                    }
                } else {
                    Sign(Mark.Wave, 30, Sea)
                    Spacer(Modifier.width(9.dp))
                    Type("ОТЛИВ", 17, 800, Ink, 2.3f)
                }
                Spacer(Modifier.weight(1f))
                Sign(Mark.Date, 19)
                Spacer(Modifier.width(8.dp))
                Type("12 июня", 18, 600)
            }
            Spacer(Modifier.height(9.dp))
            Type("Бухта Лисья", 44, 750, Ink, -1.5f)
            Spacer(Modifier.height(14.dp))
            Type(if (detail) "Время съёмки" else "Сейчас, 14:00", 18, 550)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Type(if (detail) "17:00" else "1,7", 64, 600, Ink, -2.6f)
                if (!detail) {
                    Spacer(Modifier.width(9.dp))
                    Box(Modifier.offset(y = 9.dp)) { Type("м", 37, 550) }
                }
            }
        }
    }
}

@Composable
private fun Forecast(active: Boolean, open: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Type("Уровень воды", 27, 700, Ink, -.65f)
            Spacer(Modifier.weight(1f))
            Sign(Mark.Rise, 21, Sea)
            Spacer(Modifier.width(7.dp))
            Type("Прилив", 18, 600, Sea)
        }
        TideCurve()
        Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(25.dp)).background(Ink)
            .testTag("open").clickable(role = Role.Button, onClickLabel = "Открыть напоминание", onClick = open)) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                repeat(18) {
                    val x = w - (it * 9).dp.toPx()
                    drawPath(Path().apply {
                        moveTo(x + 24.dp.toPx(), -2f)
                        cubicTo(x - h * .54f, h * .46f, x + h * .32f, h * .55f, x - h * .24f, h + 2f)
                    }, Foam.copy(alpha = .12f), style = Stroke(1.dp.toPx()))
                }
            }
            Column(Modifier.fillMaxSize().padding(21.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Sign(Mark.Camera, 22, Apricot)
                    Spacer(Modifier.width(9.dp))
                    Type("СЪЁМКА НА МАКСИМУМЕ", 14, 650, Apricot, 1.3f)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Type("17:00", 45, 650, Paper, -1.2f)
                    Box(Modifier.padding(horizontal = 15.dp).size(5.dp).background(Apricot, CircleShape))
                    Type("2,8 м", 24, 500, Paper)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Sign(Mark.Bell, 19, if (active) Apricot else Foam)
                    Spacer(Modifier.width(9.dp))
                    Type(if (active) "Напоминание в 16:30" else "Напоминание выключено", 17, 500, Foam)
                }
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(54.dp)
                .background(Paper, CircleShape), contentAlignment = Alignment.Center) { Sign(Mark.Next, 25) }
        }
    }
}

@Composable
private fun TideCurve() {
    Box(Modifier.fillMaxWidth().height(226.dp)) {
        Canvas(Modifier.matchParentSize()) {
            val left = 39.dp.toPx()
            val span = size.width - 2 * left
            val floor = 169.dp.toPx()
            fun point(t: Float) = Offset(left + span * t, (93f + 51f * cos(t * Math.PI).toFloat()).dp.toPx())
            val curve = Path().apply {
                moveTo(left, point(0f).y)
                for (i in 1..96) { val p = point(i / 96f); lineTo(p.x, p.y) }
            }
            val water = Path().apply {
                addPath(curve); lineTo(left + span, floor); lineTo(left, floor); close()
            }
            drawPath(water, Brush.verticalGradient(listOf(Color(0xFF84CEC4), Foam.copy(.25f)), 35.dp.toPx(), floor))
            drawLine(Rule, Offset(left, floor), Offset(left + span, floor), 1.dp.toPx())
            for (i in 0..6) {
                val p = point(i / 6f)
                drawLine(if (i == 3) Sea else Sea.copy(alpha = .21f), p, Offset(p.x, floor), 1.dp.toPx())
            }
            drawPath(curve, Sea, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
            for (i in 0..2) {
                val p = point(i * .5f)
                val color = if (i == 2) Ember else Sea
                if (i == 1) drawCircle(Sea.copy(.17f), 15.dp.toPx(), p)
                drawCircle(Paper, (if (i == 1) 9 else 8).dp.toPx(), p)
                drawCircle(color, (if (i == 1) 6 else 5).dp.toPx(), p)
            }
        }
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Минимум", "Сейчас", "Максимум").forEachIndexed { i, name ->
                val color = listOf(Ink, Sea, Ember)[i]
                Column(Modifier.width(78.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height(178.dp)) {
                        Box(Modifier.offset(y = (107 - i * 51).dp)) { Type(listOf("0,6 м","1,7 м","2,8 м")[i], 19, 700, color) }
                    }
                    Type(listOf("11:00","14:00","17:00")[i], 18, 650, color)
                    Spacer(Modifier.height(4.dp))
                    Type(name, 15, 500, if (i == 0) Muted else color)
                }
            }
        }
    }
}

@Composable
private fun Reminder(active: Boolean, toggle: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Type("Напоминание", 29, 700, Ink, -.7f)
            Spacer(Modifier.weight(1f))
            Row(Modifier.background(if (active) Foam else Color(0xFFEFEFE7), CircleShape)
                .padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val color = if (active) Sea else Muted
                Box(Modifier.size(7.dp).background(color, CircleShape))
                Spacer(Modifier.width(7.dp))
                Type(if (active) "Включено" else "Выключено", 16, 600, color)
            }
        }
        Box(Modifier.fillMaxWidth().height(212.dp)) {
            Canvas(Modifier.matchParentSize()) {
                for (y in listOf(0f, size.height)) drawLine(Rule, Offset(0f,y), Offset(size.width,y), 1.dp.toPx())
                val x = 131.dp.toPx()
                drawLine(Rule, Offset(x, size.height * .25f), Offset(x, size.height * .75f), 2.dp.toPx())
            }
            Column {
                repeat(2) { i ->
                    val bell = i == 0
                    Row(Modifier.fillMaxWidth().height(106.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(108.dp)) { Type(if (bell) "16:30" else "17:00", 37, 650,
                            if (bell && active) Sea else Ink, -1.1f) }
                        Box(Modifier.size(46.dp).background(if (bell) Foam else Color(0xFFFFE7CF), CircleShape),
                            contentAlignment = Alignment.Center) {
                            Sign(if (bell) Mark.Bell else Mark.Camera, 24, if (bell) Sea else Ember)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Type(if (!bell) "Съёмка" else if (active) "Запланировано" else "Напоминание", 20, 650)
                            Spacer(Modifier.height(5.dp))
                            Type(if (bell) "За 30 минут до съёмки" else "Максимум воды · 2,8 м", 16, 450, Muted)
                        }
                    }
                }
            }
        }
        Type("Без уведомлений на устройстве", 17, 450, Muted)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(67.dp).clip(RoundedCornerShape(22.dp)).background(if (active) Sea else Ink)
                .testTag("action").clickable(role = Role.Button, onClick = toggle),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Sign(if (active) Mark.Check else Mark.Bell, 24, Paper)
                Spacer(Modifier.width(11.dp))
                Type(if (active) "Напоминание включено" else "Напомнить", 21, 650, Paper)
            }
            Spacer(Modifier.height(14.dp))
            Type(if (active) "Нажмите ещё раз, чтобы отменить" else "12 июня в 16:30", 16, 500, Muted)
        }
    }
}

private fun DrawScope.shoreline() {
    val rand = Random(652)
    val cream = Color(0xFFFFF4D5)
    val rust = Color(0xFFD45732)
    val pine = Color(0xFF184C48)
    val rock = Color(0xFF325F59)
    val moss = Color(0xFF80935C)
    val amber = Color(0xFFFFDC97)
    fun poly(c: Color, vararg v: Int) {
        val p = Path()
        p.moveTo(v[0].toFloat(),v[1].toFloat())
        for (i in 2 until v.size step 2) p.lineTo(v[i].toFloat(),v[i+1].toFloat())
        p.close()
        drawPath(p,c)
    }
    fun bar(c: Color, x: Int, y: Int, w: Int, h: Int) =
        drawRect(c, Offset(x.toFloat(),y.toFloat()), Size(w.toFloat(),h.toFloat()))
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE4F0E9),Color(0xFFFFEBCD),Color(0xFFFFCC92)),0f,239f),
        size = Size(424f,240f))
    drawCircle(Color(0xFFFF9057), 46f, Offset(283f,183f))
    poly(cream, 300,104,335,100,347,96,381,95,409,90,424,92,424,101)
    poly(cream, 193,188,222,185,233,182,247,182,269,185,236,186)
    poly(cream, 0,143,34,146,0,146)
    poly(cream, 262,209,325,205,312,209)
    for ((x,y,s) in listOf(Triple(209f,147f,6f),Triple(229f,134f,9f),Triple(242f,154f,4f))) {
        drawPath(Path().apply {
            moveTo(x-s,y); quadraticTo(x-s*.3f,y,x,y+s*.35f)
            quadraticTo(x+s*.3f,y-s*.35f,x+s,y-s*.4f)
        }, Ink, style = Stroke(1.5f, cap = StrokeCap.Round))
    }
    poly(Color(0xFFE3AE81), 0,210,18,216,46,225,92,232,132,223,153,224,167,221,195,230,215,231,247,239,0,239)
    poly(Color(0xFF99A99A), 0,217,27,224,79,228,94,234,136,230,165,235,184,239,0,240)
    drawRect(Brush.verticalGradient(listOf(Color(0xFF93C8B7),Color(0xFF319D94),Color(0xFF0B5863)),239f,350f),
        Offset(0f,239f),Size(424f,112f))
    repeat(210) {
        val x = rand.nextInt(-25,424)
        val y = rand.nextInt(239,350)
        bar(if (it % 3 == 0) cream.copy(.35f) else pine.copy(.27f), x,y,rand.nextInt(3,46),if (y > 309) 2 else 1)
    }
    repeat(92) {
        val d = rand.nextInt(0,98)
        val spread = 14 + d / 3
        val x = 278 + rand.nextInt(-spread,spread)
        bar((if (it % 2 == 0) cream else amber).copy(1f - d / 116f), x,239+d,rand.nextInt(3,24),rand.nextInt(1,3))
    }
    poly(rock, 0,211,15,219,37,225,40,231,66,232,99,245,0,245)
    poly(pine, 0,220,18,225,27,233,50,234,57,240,75,241,83,247,0,249)
    // Lantern, gallery and tapered tower.
    bar(Ink,364,112,2,10)
    poly(rust, 354,128,365,118,376,128)
    bar(Ink,357,128,16,11)
    bar(amber,359,129,8,9)
    bar(Ink,362,129,1,9)
    bar(Ink,353,138,24,3)
    poly(cream, 358,141,372,141,379,202,351,202)
    poly(rust, 356,154,374,154,375,165,355,165)
    poly(rust, 353,180,376,180,377,191,352,191)
    poly(Ink.copy(.25f), 368,141,372,141,379,202,369,202)
    for (y in listOf(145,170,192)) bar(Ink,362,y,3,6)
    bar(cream,381,181,25,18)
    poly(rust, 377,182,384,172,402,172,410,182)
    bar(Ink,387,186,4,9)
    bar(Ink,397,186,4,5)
    for ((x,y,h) in listOf(Triple(315,212,20),Triple(324,210,29),Triple(337,210,40),
        Triple(344,208,24),Triple(410,202,51),Triple(422,199,60))) {
        for (j in 0..3) {
            val t = y - h + j * h / 6
            val w = h / 11 + j
            poly(pine, x,t,x-w,t+h/2,x+w,t+h/2)
        }
    }
    poly(rock, 249,242,276,233,287,220,312,211,352,196,388,195,424,181,424,267,382,259,314,251)
    poly(moss, 266,236,287,220,313,208,350,195,390,194,424,182,424,192,392,207,348,202,315,218,291,222)
    poly(Color(0xFFDB9D64), 263,238,292,223,322,216,307,225,301,238,283,243)
    poly(Color(0xFFA97C57), 314,246,332,215,353,207,349,228,341,233,341,251)
    poly(pine, 301,247,327,238,335,219,352,207,341,225,346,230,338,248,372,222,383,215,403,211,424,196,424,267)
    poly(Ink, 331,251,380,236,385,225,396,224,406,212,424,207,424,268)
    poly(cream, 242,243,260,241,286,245,273,246,329,252,269,247)
    poly(cream, 348,256,397,260,424,264,424,267,392,262,365,262,381,260)
    poly(pine, 125,265,138,260,151,262,157,265)
    poly(cream, 106,266,143,264,174,266)
    // Long foam crests and dark, angular rocks in the foreground.
    poly(Foam, 0,281,29,282,76,287,114,286,159,292,114,288,69,289,47,286,0,286)
    poly(Foam, 424,294,378,292,354,295,286,294,327,292,371,288,424,292)
    poly(Foam, 75,318,143,312,177,316,232,313,175,318,138,316)
    poly(Foam, 235,348,312,339,362,324,389,323,424,312,424,318,380,327,361,327,313,342)
    poly(rock, 0,302,18,295,47,300,65,314,87,309,115,312,131,332,168,336,191,350,0,350)
    poly(Ink, 0,316,24,300,38,313,58,315,52,334,84,319,104,321,121,342,145,339,164,350,0,350)
    poly(pine, 204,336,217,328,241,330,250,337)
    poly(cream, 85,309,113,308,133,317,154,320,129,319,110,312)
    poly(Foam, 179,339,203,334,217,338,260,337,240,340,209,340,201,337)
    repeat(2400) {
        drawCircle(if (it % 2 == 0) Ink.copy(.065f) else Paper.copy(.20f), .62f,
            Offset(rand.nextFloat() * 424, rand.nextFloat() * 350))
    }
}
