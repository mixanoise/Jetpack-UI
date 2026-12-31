package lab.round.mobileb

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Palette(
    val page: Color, val ink: Color, val secondary: Color, val accent: Color,
    val wash: Color, val track: Color, val rule: Color, val radio: Color
)

private val Day = Palette(
    Color.White, Color(0xFF10172C), Color(0xFF57627A), Color(0xFF1749E7),
    Color(0xFFEEF3FF), Color(0xFFE6EBF6), Color(0xFFDCE2EE), Color(0xFF818DA3)
)
private val Night = Palette(
    Color(0xFF101526), Color(0xFFF4F6FF), Color(0xFFB1BED8), Color(0xFF99B8FF),
    Color(0xFF1B2947), Color(0xFF303D57), Color(0xFF34425F), Color(0xFFA7B4CD)
)
private val Theme = staticCompositionLocalOf { Day }
private val Cobalt = Color(0xFF1646E5)
private val OnBlue = Color(0xFFDEEAFF)
private const val Number = "+7 900 000-42-16"
private const val Expiry = "До 21 июня включительно"

private data class Pack(val gb: Int, val price: Int) {
    val amount get() = "$gb ГБ"
    val available get() = "${2 + gb},4 ГБ"
    val balance get() = "${840 - price} ₽"
}
private val Packs = listOf(Pack(1, 60), Pack(5, 150), Pack(10, 240))

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    var detail by rememberSaveable { mutableStateOf(initialDetail) }
    var choice by rememberSaveable { mutableIntStateOf(1) }
    var purchase by rememberSaveable { mutableIntStateOf(if (initialActive) 1 else -1) }
    val homeScroll = rememberScrollState()
    val back = { detail = false }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = detail, onBack = back)
    }
    CompositionLocalProvider(Theme provides if (dark) Night else Day) {
        Box(modifier.fillMaxSize().background(Theme.current.page), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                if (detail) {
                    Details(
                        pack = Packs[if (purchase >= 0) purchase else choice],
                        active = purchase >= 0,
                        choose = { if (purchase < 0) choice = it },
                        confirm = { if (purchase < 0) purchase = choice },
                        back = back
                    )
                } else {
                    Overview(Packs.getOrNull(purchase), homeScroll) { detail = true }
                }
            }
        }
    }
}

private enum class Type(val size: Int, val height: Int, val weight: FontWeight, val tracking: Float = 0f) {
    Balance(50, 58, FontWeight.Bold, -1.8f),
    Title(32, 39, FontWeight.Bold, -1f),
    Heading(26, 33, FontWeight.Bold, -.7f),
    Figure(22, 28, FontWeight.Bold, -.5f),
    Label(18, 25, FontWeight.Medium, -.25f),
    Button(17, 24, FontWeight.Bold, -.15f),
    Body(16, 23, FontWeight.Normal),
    Hint(14, 20, FontWeight.Normal),
    Note(13, 18, FontWeight.Medium)
}

@Composable
private fun Text(
    value: String,
    type: Type,
    color: Color = Theme.current.ink,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start
) {
    BasicText(
        value, modifier,
        style = TextStyle(
            color = color, fontSize = type.size.sp, lineHeight = type.height.sp,
            fontWeight = type.weight, letterSpacing = type.tracking.sp,
            fontFeatureSettings = "tnum", textAlign = align
        )
    )
}

private enum class Icon { Brand, Globe, Call, Sms, Calendar, Add, Back, Next, Check, Arrow }

@Composable
private fun Mark(icon: Icon, color: Color, side: Int = 24) {
    Canvas(Modifier.size(side.dp)) {
        val weight = 1.9f
        val outline = Stroke(weight, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float = weight) =
            drawLine(color, Offset(x1, y1), Offset(x2, y2), w, StrokeCap.Round)
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            when (icon) {
                Icon.Brand -> {
                    line(2f, 18.5f, 5.5f, 10f, 3.7f)
                    line(9f, 18.5f, 15f, 4f, 3.7f)
                    line(16f, 18.5f, 22f, 4f, 3.7f)
                }
                Icon.Globe -> {
                    drawCircle(color, 9.5f, Offset(12f, 12f), style = outline)
                    drawOval(color, Offset(8f, 2.5f), Size(8f, 19f), style = outline)
                    line(3f, 12f, 21f, 12f)
                }
                Icon.Call -> drawPath(Path().apply {
                    moveTo(4.4f, 3f)
                    lineTo(7.6f, 3f)
                    quadraticBezierTo(8.5f, 3f, 8.9f, 4.2f)
                    lineTo(10f, 8f)
                    lineTo(7.7f, 10.5f)
                    quadraticBezierTo(9.7f, 14.3f, 13.5f, 16.3f)
                    lineTo(16f, 14f)
                    lineTo(19.8f, 15.1f)
                    quadraticBezierTo(21f, 15.5f, 21f, 16.4f)
                    lineTo(21f, 19.6f)
                    quadraticBezierTo(21f, 21.6f, 18f, 21.1f)
                    cubicTo(10f, 19.9f, 4.1f, 14f, 2.9f, 6f)
                    quadraticBezierTo(2.4f, 3f, 4.4f, 3f)
                    close()
                }, color, style = outline)
                Icon.Sms -> {
                    drawPath(Path().apply {
                        moveTo(6f, 3.5f)
                        lineTo(18f, 3.5f)
                        quadraticBezierTo(21.5f, 3.5f, 21.5f, 7f)
                        lineTo(21.5f, 14f)
                        quadraticBezierTo(21.5f, 17.5f, 18f, 17.5f)
                        lineTo(10f, 17.5f)
                        lineTo(4.5f, 21f)
                        lineTo(4.5f, 17.2f)
                        quadraticBezierTo(2.5f, 16.5f, 2.5f, 14f)
                        lineTo(2.5f, 7f)
                        quadraticBezierTo(2.5f, 3.5f, 6f, 3.5f)
                        close()
                    }, color, style = outline)
                    for (x in 8..16 step 4) drawCircle(color, 1.1f, Offset(x.toFloat(), 10.5f))
                }
                Icon.Calendar -> {
                    drawRoundRect(color, Offset(3f, 5f), Size(18f, 16f), CornerRadius(3f), style = outline)
                    line(8f, 3f, 8f, 7f)
                    line(16f, 3f, 16f, 7f)
                    line(3f, 10.5f, 21f, 10.5f)
                }
                Icon.Add -> {
                    line(4.5f, 12f, 19.5f, 12f, 2.3f)
                    line(12f, 4.5f, 12f, 19.5f, 2.3f)
                }
                Icon.Back -> {
                    line(4f, 12f, 20f, 12f)
                    line(4f, 12f, 11f, 5f)
                    line(4f, 12f, 11f, 19f)
                }
                Icon.Arrow, Icon.Next -> {
                    if (icon == Icon.Arrow) line(3f, 12f, 18f, 12f)
                    val x = if (icon == Icon.Next) 15f else 19f
                    line(x, 12f, x - 6f, 6f)
                    line(x, 12f, x - 6f, 18f)
                }
                Icon.Check -> {
                    line(4.5f, 12f, 10f, 17.5f, 2.6f)
                    line(10f, 17.5f, 20f, 6.5f, 2.6f)
                }
            }
        }
    }
}

@Composable
private fun Gap(n: Int) = Spacer(Modifier.height(n.dp))

@Composable
private fun Rule(color: Color = Theme.current.rule) =
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(color))

@Composable
private fun Footer(
    text: String, modifier: Modifier, lead: Icon? = null, connected: Boolean = false,
    onTap: () -> Unit
) {
    val c = Theme.current
    val fg = if (connected) c.accent else Color.White
    Box(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 26.dp)) {
        Row(
            modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(if (connected) c.wash else Cobalt)
                .clickable(role = Role.Button, onClick = onTap)
                .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            if (lead != null) Mark(lead, fg, 22)
            Text(text, Type.Button, fg, Modifier.weight(1f, fill = connected),
                if (connected) TextAlign.Start else TextAlign.Center)
            if (connected) Mark(Icon.Next, fg, 20)
        }
    }
}

@Composable
private fun Identity(onBlue: Boolean) {
    val c = Theme.current
    Column(horizontalAlignment = Alignment.End, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(7.dp).background(if (onBlue) Color(0xFF77F0C1) else c.accent, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text("Личный номер", Type.Note, if (onBlue) OnBlue else c.secondary)
        }
        Gap(2)
        Text(Number, Type.Button, if (onBlue) Color.White else c.ink, align = TextAlign.End)
    }
}

@Composable
private fun Account(active: Pack?) {
    Column(
        Modifier.fillMaxWidth().background(Cobalt, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .padding(horizontal = 24.dp, vertical = 26.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Mark(Icon.Brand, Color.White, 32)
            Spacer(Modifier.width(8.dp))
            Text("Линия", Type.Heading, Color.White)
            Spacer(Modifier.weight(1f))
            Identity(true)
        }
        Gap(32)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text("Баланс", Type.Body, OnBlue)
                Gap(2)
                Text(active?.balance ?: "840 ₽", Type.Balance, Color.White)
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.semantics(mergeDescendants = true) {}) {
                Text("Тариф", Type.Body, OnBlue)
                Gap(14)
                Text("Город 30", Type.Heading, Color.White)
            }
        }
        Gap(20)
        Rule(Color.White.copy(alpha = .26f))
        Gap(18)
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(Icon.Calendar, OnBlue, 20)
            Spacer(Modifier.width(9.dp))
            Text("Следующее списание", Type.Hint, OnBlue, Modifier.weight(1f))
            Text("22 июня  ·  590 ₽", Type.Button, Color.White)
        }
    }
}

@Composable
private fun Resource(
    icon: Icon, name: String, left: String, total: String, used: String, fraction: Float
) {
    val c = Theme.current
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Mark(icon, c.accent, 23)
            Spacer(Modifier.width(10.dp))
            Text(name, Type.Label, modifier = Modifier.weight(1f))
            Row {
                Text(left, Type.Figure, modifier = Modifier.alignByBaseline())
                Spacer(Modifier.width(6.dp))
                Text("из $total", Type.Body, c.secondary, Modifier.alignByBaseline())
            }
        }
        Gap(13)
        Box(Modifier.fillMaxWidth().height(10.dp).background(c.track, CircleShape)) {
            Spacer(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(c.accent, CircleShape))
        }
        Gap(9)
        Text("Потрачено $used", Type.Hint, c.secondary)
    }
}

@Composable
private fun ColumnScope.Overview(active: Pack?, scroll: ScrollState, open: () -> Unit) {
    val c = Theme.current
    Column(Modifier.weight(1f).verticalScroll(scroll)) {
        Account(active)
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Gap(30)
            Text("Остатки", Type.Heading, modifier = Modifier.semantics { heading() })
            Gap(3)
            Text(Expiry, Type.Body, c.secondary)
            Gap(30)
            val extra = active?.gb ?: 0
            Resource(Icon.Globe, "Интернет", active?.available ?: "2,4 ГБ", "${30 + extra} ГБ",
                "27,6 ГБ", (2.4f + extra) / (30 + extra))
            Gap(20)
            Rule()
            Gap(20)
            Resource(Icon.Call, "Минуты", "186", "500", "314 минут", 186f / 500)
            Gap(20)
            Rule()
            Gap(20)
            Resource(Icon.Sms, "SMS", "74", "100", "26 SMS", .74f)
            Gap(16)
        }
    }
    Footer(
        text = if (active == null) "Добавить интернет" else "Пакет ${active.amount} подключён",
        modifier = Modifier.testTag("open"),
        lead = if (active == null) Icon.Add else Icon.Check,
        connected = active != null,
        onTap = open
    )
}

@Composable
private fun Option(pack: Pack, chosen: Boolean, choose: () -> Unit) {
    val c = Theme.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (chosen) c.wash else c.page)
            .border(if (chosen) 2.dp else 1.dp, if (chosen) c.accent else c.rule, shape)
            .selectable(selected = chosen, role = Role.RadioButton, onClick = choose)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(22.dp).border(2.dp, if (chosen) c.accent else c.radio, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (chosen) Spacer(Modifier.size(12.dp).background(c.accent, CircleShape))
        }
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(pack.amount, Type.Figure)
            Gap(2)
            Text("${pack.price / pack.gb} ₽ за ГБ", Type.Hint, c.secondary)
        }
        Text("${pack.price} ₽", Type.Figure, if (chosen) c.accent else c.ink)
    }
}

@Composable
private fun Amount(label: String, value: String, old: String? = null) {
    val c = Theme.current
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Type.Body, c.secondary, Modifier.weight(1f))
        if (old != null) {
            Text(old, Type.Body, c.secondary)
            Spacer(Modifier.width(10.dp))
            Mark(Icon.Arrow, c.secondary, 18)
            Spacer(Modifier.width(10.dp))
        }
        Text(value, Type.Label, modifier = Modifier.widthIn(min = 66.dp), align = TextAlign.End)
    }
}

@Composable
private fun Totals(pack: Pack, active: Boolean) {
    val c = Theme.current
    Column(
        Modifier.fillMaxWidth().background(c.wash, RoundedCornerShape(20.dp)).padding(19.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Text(if (active) "Сейчас доступно" else "После подключения", Type.Label)
        Gap(15)
        Amount("Интернет", pack.available, if (active) null else "2,4 ГБ")
        Gap(12)
        Amount("Баланс", pack.balance, if (active) null else "840 ₽")
    }
}

@Composable
private fun Receipt(pack: Pack) {
    val c = Theme.current
    Gap(10)
    Box(Modifier.size(64.dp).background(Cobalt, CircleShape), contentAlignment = Alignment.Center) {
        Mark(Icon.Check, Color.White, 36)
    }
    Gap(20)
    Text("Пакет подключён", Type.Title, modifier = Modifier.semantics {
        heading()
        liveRegion = LiveRegionMode.Polite
    })
    Gap(8)
    Text(Expiry, Type.Body, c.secondary)
    Gap(32)
    Amount("Разовый пакет", pack.amount)
    Gap(18)
    Rule()
    Gap(18)
    Amount("Списано с баланса", "${pack.price} ₽")
    Gap(18)
    Rule()
    Gap(18)
    Amount("Тариф", "Город 30")
}

@Composable
private fun ColumnScope.Details(
    pack: Pack, active: Boolean, choose: (Int) -> Unit, confirm: () -> Unit, back: () -> Unit
) {
    key(active) {
    val c = Theme.current
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 24.dp, top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).testTag("back")
                .semantics { contentDescription = "Назад" }
                .clickable(role = Role.Button, onClick = back),
            contentAlignment = Alignment.Center
        ) {
            Mark(Icon.Back, c.ink, 26)
        }
        Spacer(Modifier.weight(1f))
        Identity(false)
    }
    val scroll = rememberScrollState()
    Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = 24.dp)) {
        Gap(18)
        if (active) {
            Receipt(pack)
        } else {
            Text("Добавить интернет", Type.Title, modifier = Modifier.semantics { heading() })
            Gap(8)
            Text(Expiry, Type.Body, c.secondary)
            Gap(26)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Packs.forEachIndexed { index, option ->
                    Option(option, option == pack) { choose(index) }
                }
            }
        }
        Gap(28)
        Totals(pack, active)
        Gap(20)
        Text("Разовый пакет без автопродления.", Type.Body, c.secondary)
        Text(if (active) "Тариф «Город 30» не изменился." else "Тариф «Город 30» не изменится.",
            Type.Body, c.secondary)
        Gap(16)
    }
    if (active) {
        Footer("К моему номеру", Modifier, onTap = back)
    } else {
        Footer("Подключить за ${pack.price} ₽", Modifier.testTag("action"), onTap = confirm)
    }
}
}
