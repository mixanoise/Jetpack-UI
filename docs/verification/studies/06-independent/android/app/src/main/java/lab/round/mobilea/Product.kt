package lab.round.mobilea

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val background = Color(0xFFF2F4F9)
private val ink = Color(0xFF121B31)
private val muted = Color(0xFF58657D)
private val cobalt = Color(0xFF1349EA)
private val paleBlue = Color(0xFFE6EEFF)
private val white = Color.White
private val hero = Brush.linearGradient(listOf(Color(0xFF215BFF), Color(0xFF0C37C9)))
private val panel = RoundedCornerShape(26.dp)
private const val phone = "+7 900 000-42-16"

private data class Offer(val gb: Int, val cost: Int) {
    val balance get() = "${840 - cost} ₽"
    val available get() = "${gb + 2},4 ГБ"
}

private val offers = listOf(Offer(1, 60), Offer(5, 150), Offer(10, 240))

@Suppress("UNUSED_PARAMETER")
@Composable
fun Product(
    dark: Boolean,
    initialDetail: Boolean,
    initialActive: Boolean,
    modifier: Modifier = Modifier
) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var selected by rememberSaveable { mutableIntStateOf(1) }
    var purchased by rememberSaveable { mutableStateOf(initialActive) }
    val offer = offers[selected]
    val back = { detail = false }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail, onBack = back)
    }
    Box(modifier.fillMaxSize().background(background)) {
        if (detail) {
            OfferScreen(offer, purchased, back, { selected = it }) {
                if (purchased) back() else purchased = true
            }
        } else {
            Overview(if (purchased) offer else null) { detail = true }
        }
    }
}

@Composable
private fun Label(
    value: String,
    size: Int,
    height: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = ink,
    tracking: Float = 0f,
    modifier: Modifier = Modifier
) {
    BasicText(
        text = value,
        modifier = modifier,
        style = TextStyle(
            color = color, fontFamily = FontFamily.SansSerif,
            fontSize = size.sp, lineHeight = height.sp, fontWeight = weight,
            letterSpacing = tracking.sp
        )
    )
}

@Composable
private fun Gap(height: Int) {
    Spacer(Modifier.height(height.dp))
}

@Composable
private fun Page(
    button: String,
    tag: Modifier,
    click: () -> Unit,
    plus: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewport = maxHeight
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = viewport).padding(start = 20.dp, end = 20.dp, top = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                content = content
            )
        }
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth().heightIn(min = 60.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(if (pressed) Color(0xFF092BA7) else cobalt)
                .then(tag)
                .clickable(
                    interactionSource = source, indication = null,
                    role = Role.Button, onClick = click
                ).padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (plus) {
                Canvas(Modifier.size(22.dp)) {
                    val d = size.width / 2.8f
                    drawLine(white, center - Offset(d, 0f), center + Offset(d, 0f), 2.2.dp.toPx(), StrokeCap.Round)
                    drawLine(white, center - Offset(0f, d), center + Offset(0f, d), 2.2.dp.toPx(), StrokeCap.Round)
                }
                Spacer(Modifier.width(9.dp))
            }
            Label(button, 18, 25, FontWeight.Bold, white, -0.2f)
        }
    }
}

@Composable
private fun Overview(added: Offer?, open: () -> Unit) {
    Page(
        button = if (added == null) "Добавить интернет" else "Подключённый пакет",
        tag = Modifier.testTag("open"), click = open, plus = added == null
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(31.dp, 27.dp)) {
                    val u = size.width / 31f
                    for (i in 0..2) {
                        val x = 3f + i * 9.5f
                        drawLine(
                            cobalt, Offset(x * u, 23.5f * u),
                            Offset((x + 2f + 1.8f * i) * u, (16f - 6.3f * i) * u),
                            5.7f * u, StrokeCap.Round
                        )
                    }
                }
                Spacer(Modifier.width(7.dp))
                Label("Линия", 26, 33, FontWeight.ExtraBold, tracking = -1f)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(8.dp).background(Color(0xFF0E9967), CircleShape))
                Spacer(Modifier.width(7.dp))
                Label("Номер активен", 14, 20, FontWeight.Medium, muted)
            }
            Gap(22)
            Label(phone, 31, 39, FontWeight.Bold, tracking = -0.85f)
            Gap(3)
            Label("Личный номер  ·  Тариф «Город 30»", 16, 22, color = muted)
        }
        Column(Modifier.padding(top = 18.dp).fillMaxWidth().background(hero, panel).padding(21.dp)) {
            Label("Баланс", 16, 21, FontWeight.Medium, white)
            Gap(2)
            Label(added?.balance ?: "840 ₽", 48, 56, FontWeight.Bold, white, -1.7f)
            Gap(12)
            Hairline(white.copy(alpha = 0.3f))
            Gap(15)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label("Следующее списание", 15, 21, color = white)
                Spacer(Modifier.weight(1f))
                Label("590 ₽ · 22 июня", 16, 21, FontWeight.Bold, white)
            }
        }
        Column(Modifier.padding(top = 16.dp).fillMaxWidth().background(white, panel).padding(21.dp)) {
            Label("Остатки пакетов", 24, 31, FontWeight.Bold, tracking = -0.55f)
            Gap(2)
            Label("До 21 июня включительно", 15, 21, color = muted)
            Gap(24)
            val extra = added?.gb ?: 0
            Usage(
                Meter.Data, "Интернет", added?.available ?: "2,4 ГБ",
                "${30 + extra} ГБ", "27,6 ГБ", (2.4f + extra) / (30 + extra),
                added?.let { "Подключено ${it.gb} ГБ" }
            )
            Gap(24)
            Usage(Meter.Calls, "Минуты", "186", "500", "314 мин", 186f / 500)
            Gap(24)
            Usage(Meter.Texts, "SMS", "74", "100", "26 SMS", 74f / 100)
        }
    }
}

private enum class Meter { Data, Calls, Texts }

@Composable
private fun Usage(
    meter: Meter,
    title: String,
    left: String,
    total: String,
    spent: String,
    portion: Float,
    extra: String? = null
) {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MeterIcon(meter)
            Spacer(Modifier.width(10.dp))
            Label(title, 17, 24, FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Label(left, 21, 28, FontWeight.Bold, tracking = -0.35f, modifier = Modifier.alignByBaseline())
            Label(" из $total", 15, 21, color = muted, modifier = Modifier.alignByBaseline())
        }
        Gap(11)
        Box(Modifier.fillMaxWidth().height(9.dp).background(Color(0xFFE6EAF3), CircleShape)) {
            Box(Modifier.fillMaxWidth(portion).fillMaxHeight().background(cobalt, CircleShape))
        }
        Gap(7)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Потрачено $spent", 14, 19, color = muted)
            if (extra != null) {
                Spacer(Modifier.weight(1f))
                Label(extra, 14, 19, FontWeight.Medium, cobalt)
            }
        }
    }
}

@Composable
private fun MeterIcon(meter: Meter) {
    Canvas(Modifier.size(23.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 1.85f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (meter) {
            Meter.Data -> {
                drawCircle(cobalt, 9.8f * u, style = stroke)
                drawOval(cobalt, Offset(7.6f * u, 2.2f * u), Size(8.8f * u, 19.6f * u), style = stroke)
                drawLine(cobalt, Offset(2.2f * u, 12 * u), Offset(21.8f * u, 12 * u), stroke.width)
            }
            Meter.Calls -> {
                val path = Path().apply {
                    moveTo(4 * u, 2.7f * u)
                    lineTo(7.3f * u, 2.7f * u)
                    quadraticBezierTo(8.4f * u, 2.7f * u, 8.7f * u, 4 * u)
                    lineTo(9.7f * u, 7.4f * u)
                    quadraticBezierTo(10 * u, 8.4f * u, 9 * u, 9.2f * u)
                    lineTo(7.9f * u, 10.3f * u)
                    quadraticBezierTo(10 * u, 14 * u, 13.7f * u, 16.1f * u)
                    lineTo(15.1f * u, 14.7f * u)
                    quadraticBezierTo(15.8f * u, 14 * u, 16.8f * u, 14.4f * u)
                    lineTo(20 * u, 15.3f * u)
                    quadraticBezierTo(21.4f * u, 15.7f * u, 21.4f * u, 17 * u)
                    lineTo(21.4f * u, 20 * u)
                    quadraticBezierTo(21.4f * u, 21.8f * u, 19.1f * u, 21.5f * u)
                    cubicTo(10.2f * u, 20.3f * u, 3.6f * u, 13.5f * u, 2.5f * u, 5 * u)
                    quadraticBezierTo(2.2f * u, 2.7f * u, 4 * u, 2.7f * u)
                    close()
                }
                drawPath(path, cobalt, style = stroke)
            }
            Meter.Texts -> {
                drawRoundRect(cobalt, Offset(2f * u, 4f * u), Size(20f * u, 16f * u),
                    CornerRadius(3.3f * u), style = stroke)
                val flap = Path().apply {
                    moveTo(2.7f * u, 6.3f * u)
                    lineTo(10.3f * u, 12f * u)
                    quadraticBezierTo(12f * u, 13.2f * u, 13.7f * u, 12f * u)
                    lineTo(21.3f * u, 6.3f * u)
                }
                drawPath(flap, cobalt, style = stroke)
            }
        }
    }
}

@Composable
private fun OfferScreen(
    current: Offer,
    bought: Boolean,
    back: () -> Unit,
    select: (Int) -> Unit,
    action: () -> Unit
) {
    Page(
        button = if (bought) "Вернуться к номеру" else "Подключить за ${current.cost} ₽",
        tag = Modifier.testTag("action"), click = action
    ) {
        Column(Modifier.fillMaxWidth()) {
            Navigation(back)
            if (!bought) {
                Gap(24)
                Label("Добавить интернет", 31, 39, FontWeight.Bold, tracking = -0.85f)
                Gap(6)
                Label("Разовый пакет до 21 июня включительно", 16, 22, color = muted)
            }
        }
        Column(Modifier.padding(top = 24.dp).fillMaxWidth()
                .then(if (bought) Modifier else Modifier.selectableGroup()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (bought) {
                Receipt(current)
            } else {
                offers.forEachIndexed { index, option ->
                    OptionRow(option, option == current) { select(index) }
                }
            }
        }
        Column(
            Modifier.padding(top = 20.dp).fillMaxWidth().background(white, panel)
                .semantics { liveRegion = LiveRegionMode.Polite }.padding(21.dp)
        ) {
            Label(if (bought) "Доступно сейчас" else "После подключения",
                22, 29, FontWeight.Bold, tracking = -0.45f)
            Gap(19)
            ResultRow("Интернет", if (bought) null else "2,4 ГБ", current.available)
            Gap(16)
            Hairline(Color(0xFFE6EAF2))
            Gap(16)
            ResultRow("Баланс", if (bought) null else "840 ₽", current.balance)
        }
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 20.dp)) {
            Canvas(Modifier.padding(top = 1.dp).size(20.dp)) {
                val u = size.width / 20f
                drawCircle(muted, radius = 9f * u, style = Stroke(1.5f * u))
                drawCircle(muted, 1.1f * u, Offset(10f * u, 6f * u))
                drawLine(muted, Offset(10f * u, 9.5f * u), Offset(10f * u, 14f * u),
                    1.8f * u, StrokeCap.Round)
            }
            Spacer(Modifier.width(11.dp))
            Label(
                if (bought) "Пакет без автопродления.\nТариф «Город 30» не изменился."
                else "Пакет без автопродления.\nТариф «Город 30» не изменится.",
                15, 22, color = muted
            )
        }
    }
}

@Composable
private fun Navigation(back: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape)
                .background(if (pressed) paleBlue else white).testTag("back")
                .semantics { contentDescription = "Назад" }
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = back),
            contentAlignment = Alignment.Center
        ) {
            Arrow(ink, true)
        }
        Label(phone, 17, 24, FontWeight.Medium)
    }
}

@Composable
private fun OptionRow(option: Offer, selected: Boolean, select: () -> Unit) {
    val shape = RoundedCornerShape(21.dp)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 84.dp).clip(shape)
            .background(when {
                pressed -> Color(0xFFD6E3FF)
                selected -> paleBlue
                else -> white
            })
            .then(if (selected) Modifier.border(2.dp, cobalt, shape) else Modifier)
            .selectable(
                selected = selected, interactionSource = source, indication = null,
                role = Role.RadioButton, onClick = select
            )
            .padding(horizontal = 21.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(24.dp).border(2.dp, if (selected) cobalt else Color(0xFF939EB3), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Box(Modifier.size(13.dp).background(cobalt, CircleShape))
        }
        Spacer(Modifier.width(15.dp))
        Label("${option.gb} ГБ", 23, 30, FontWeight.Bold, tracking = -0.5f)
        Spacer(Modifier.weight(1f))
        Label("${option.cost} ₽", 20, 28, FontWeight.Bold, if (selected) cobalt else ink, -0.35f)
    }
}

@Composable
private fun Receipt(offer: Offer) {
    Column(
        Modifier.fillMaxWidth().background(hero, panel)
            .semantics { liveRegion = LiveRegionMode.Polite }.padding(horizontal = 21.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.size(62.dp)) {
            drawCircle(white)
            val u = size.width / 62
            val check = Path().apply {
                moveTo(17 * u, 31 * u)
                lineTo(27 * u, 41 * u)
                lineTo(46 * u, 21 * u)
            }
            drawPath(check, cobalt, style = Stroke(4.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Gap(15)
        Label("Пакет подключён", 28, 36, FontWeight.Bold, white, -0.7f)
        Gap(24)
        Hairline(white.copy(alpha = 0.3f))
        Gap(20)
        ReceiptRow("Интернет", "+${offer.gb} ГБ")
        Gap(15)
        ReceiptRow("Действует до", "21 июня включительно")
        Gap(15)
        ReceiptRow("Списано со счёта", "${offer.cost} ₽")
    }
}

@Composable
private fun ReceiptRow(name: String, value: String) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically) {
        Label(name, 16, 24, color = white)
        Spacer(Modifier.weight(1f))
        Label(value, 16, 24, FontWeight.Bold, white)
    }
}

@Composable
private fun ResultRow(title: String, old: String?, value: String) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically) {
        Label(title, 17, 24, FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        if (old != null) {
            Label(old, 16, 22, color = muted)
            Spacer(Modifier.width(11.dp))
            Arrow(muted, false)
            Spacer(Modifier.width(11.dp))
        }
        Label(value, 21, 28, FontWeight.Bold, cobalt, -0.35f)
    }
}

@Composable
private fun Arrow(color: Color, left: Boolean) {
    Canvas(Modifier.size(if (left) 25.dp else 19.dp)) {
        val d = size.width * (if (left) -0.36f else 0.36f)
        val tip = center + Offset(d, 0f)
        val stroke = size.width * 0.09f
        drawLine(color, center - Offset(d, 0f), tip, stroke, StrokeCap.Round)
        drawLine(color, tip, tip - Offset(d * 0.8f, d * 0.8f), stroke, StrokeCap.Round)
        drawLine(color, tip, tip - Offset(d * 0.8f, -d * 0.8f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun Hairline(color: Color) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(color))
}
