package lab.round.inbox

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class Ink(val dark: Boolean) {
    val paper = if (dark) Color(0xFF171920) else Color.White
    val text = if (dark) Color(0xFFF0F2FB) else Color(0xFF181B28)
    val dim = if (dark) Color(0xFFB2B6C8) else Color(0xFF666B7C)
    val rule = if (dark) Color(0xFF313440) else Color(0xFFE7E8EF)
    val field = if (dark) Color(0xFF262934) else Color(0xFFF3F4F8)
    val blue = if (dark) Color(0xFFA6ADFF) else Color(0xFF484DDB)
    val star = if (dark) Color(0xFFFFCC56) else Color(0xFFF2A516)
    val outline = if (dark) Color(0xFF9A9FB3) else Color(0xFF9096A8)
}

private val LocalInk = staticCompositionLocalOf { Ink(false) }
private data class Note(val time: String, val body: String, val mine: Boolean = false)
private data class Mail(
    val id: Int, val name: String, val address: String, val subject: String,
    val notes: List<Note>, val unread: Boolean = false, val favorite: Boolean = false
)

private val inbox = listOf(
    Mail(0, "Анна Левина", "anna@sever.example", "Айдентика «Севера»", listOf(
        Note("09:15", "Привет! Посмотрели оба варианта знака. Больше нравится второй, но на маленькой бирке буквы стоят слишком близко."),
        Note("09:48", "Привет, Аня! Увеличила расстояние между буквами и обновила макет. На последней странице есть пример в масштабе 1:1.", true),
        Note("10:42", "Теперь всё читается, даже на узкой бирке. Оставляем этот вариант.\n\nСможешь до 16:00 прислать логотип в кривых и отдельно версию для тиснения? Завтра утром отдаём тираж в печать.")
    ), unread = true),
    Mail(1, "Илья Котов", "ilya@forma.example", "Съёмка каталога в пятницу", listOf(
        Note("10:18", "Забронировал белый зал с 9 до 13. Можем приехать за полчаса до начала, чтобы разложить образцы. Кто заберёт реквизит из студии?")
    ), unread = true, favorite = true),
    Mail(2, "Мария Орлова", "maria@forma.example", "Страница студии", listOf(
        Note("09:56", "Внесла правки в раздел с командой. Поменяла портреты и сократила текст про наш подход. Посмотри, пожалуйста, как теперь выглядит первый экран на телефоне.")
    )),
    Mail(3, "Типография Лист", "print@list.example", "Цветопробы готовы", listOf(
        Note("09:24", "Можно забрать образцы до 19:00 в офисе на втором этаже. Сделали два варианта на разной бумаге. На обороте каждого подписали плотность и артикул.")
    ), unread = true),
    Mail(4, "Денис Волков", "denis@forma.example", "Презентация для «Поля»", listOf(
        Note("Вчера", "Добавил слайды с навигацией и вывеской. На встрече покажем сначала фасад, затем перейдём к деталям. Есть ещё что-то, что стоит включить?")
    ), favorite = true),
    Mail(5, "Софья Миронова", "sonya@luna.example", "Тексты для упаковки", listOf(
        Note("Вчера", "Согласовали описание всех пяти вкусов. Обрати внимание, что у лимонного чая поменялся состав. Пришлю финальную версию утром.")
    )),
    Mail(6, "Павел Рыбаков", "pavel@forma.example", "Планёрка по проектам", listOf(
        Note("Вчера", "Начнём в 11:30 в большой переговорной. Предлагаю сначала обсудить сроки по сайту и потом сверить загрузку до конца недели.")
    ), unread = true),
    Mail(7, "Вера Белова", "vera@buro.example", "Фотографии для кейса", listOf(
        Note("Вчера", "Отобрала двенадцать кадров интерьера. В публикации укажите, пожалуйста, автора съёмки — Олега Лукина.")
    )),
    Mail(8, "Илья Котов", "ilya@forma.example", "Аренда света", listOf(
        Note("Вчера", "Нашёл комплект с двумя стойками. Стоимость за смену — 4 500 рублей, доставка уже включена. Подтверждаем?")
    ))
)

private data class Reply(val id: Int, val body: String) : java.io.Serializable
private val filters = listOf("Все", "Непрочитанные", "Избранные")

@Composable
fun Product(dark: Boolean, initialDetail: Boolean, initialActive: Boolean, modifier: Modifier = Modifier) {
    val ink = remember(dark) { Ink(dark) }
    var selected by rememberSaveable(initialDetail) { mutableIntStateOf(if (initialDetail) 0 else -1) }
    var stars by rememberSaveable(initialActive) {
        mutableStateOf(BooleanArray(inbox.size) { if (it == 0) initialActive else inbox[it].favorite })
    }
    var unread by rememberSaveable(initialDetail) {
        mutableStateOf(BooleanArray(inbox.size) { inbox[it].unread && !(it == 0 && initialDetail) })
    }
    var drafts by rememberSaveable { mutableStateOf(Array(inbox.size) { "" }) }
    var replies by rememberSaveable { mutableStateOf(arrayListOf<Reply>()) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val scroll = rememberLazyListState()
    LaunchedEffect(query, filter) {
        if (scroll.firstVisibleItemIndex > 0 || scroll.firstVisibleItemScrollOffset > 0) scroll.scrollToItem(0)
    }
    val focus = LocalFocusManager.current
    fun toggle(id: Int) { stars = stars.copyOf().also { it[id] = !it[id] } }
    fun exitMail() { focus.clearFocus(); selected = -1 }
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = selected >= 0) { exitMail() }
    }
    CompositionLocalProvider(LocalInk provides ink) {
        Column(modifier.fillMaxSize().background(ink.paper).imePadding()) {
            val id = selected
            if (id >= 0) {
                key(id) {
                    Conversation(inbox[id], stars[id], replies.filter { it.id == id }, drafts[id],
                        onDraft = { value -> drafts = drafts.copyOf().also { it[id] = value } },
                        onSend = {
                            val body = drafts[id].trim()
                            if (body.isNotEmpty()) {
                                replies = ArrayList(replies).apply { add(Reply(id, body)) }
                                drafts = drafts.copyOf().also { it[id] = "" }
                                focus.clearFocus()
                            }
                        },
                        onStar = { toggle(id) }, onBack = { exitMail() }
                    )
                }
            } else {
                val count = unread.count { it }
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Copy("Входящие", 28, 36, weight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                    if (count > 0) {
                        Spacer(Modifier.width(9.dp))
                        Copy("$count", 14, 18, ink.blue, FontWeight.Bold,
                            Modifier.background(ink.blue.copy(alpha = .10f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .clearAndSetSemantics { contentDescription = "Непрочитанных писем: $count" })
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = count > 0, role = Role.Button) { unread = BooleanArray(inbox.size) }
                        .padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Copy(if (count > 0) "Прочитать все" else "Все прочитаны", 14, 19,
                            if (count > 0) ink.blue else ink.dim, FontWeight.Medium)
                    }
                }
                Editor(query, { query = it }, "Поиск по почте")
                Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 10.dp, vertical = 0.dp)
                    .padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    filters.forEachIndexed { index, title ->
                        val active = index == filter
                        Box(Modifier.selectable(active, role = Role.Tab) { filter = index; focus.clearFocus() }
                            .heightIn(min = 50.dp).padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Copy(title, 15, 21, if (active) ink.blue else ink.dim, FontWeight.Medium)
                            if (active) Spacer(Modifier.align(Alignment.BottomCenter).matchParentSize()
                                .padding(top = 47.dp).background(ink.blue, RoundedCornerShape(3.dp)))
                        }
                    }
                }
                Rule()
                val needle = query.trim()
                val visible = inbox.filter { m ->
                    (filter == 0 || filter == 1 && unread[m.id] || filter == 2 && stars[m.id]) &&
                        (m.name.contains(needle, true) || m.subject.contains(needle, true) ||
                            m.address.contains(needle, true) || m.notes.any { it.body.contains(needle, true) } ||
                            replies.any { it.id == m.id && it.body.contains(needle, true) })
                }.sortedByDescending { m -> replies.indexOfLast { it.id == m.id } }
                if (visible.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(top = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Copy(when {
                            needle.isNotEmpty() -> "Ничего не найдено"
                            filter == 1 -> "Все письма прочитаны"
                            else -> "Нет избранных писем"
                        }, 18, 26, weight = FontWeight.Medium)
                        Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) {
                            query = ""; filter = 0; focus.clearFocus()
                        }, contentAlignment = Alignment.Center) { Copy("Показать все письма", 15, 21, ink.blue) }
                    }
                } else LazyColumn(Modifier.weight(1f), state = scroll) {
                    items(visible, key = { it.id }) { m ->
                        MailRow(m, unread[m.id], stars[m.id], replies.lastOrNull { it.id == m.id },
                            onStar = { toggle(m.id) },
                            onOpen = {
                                focus.clearFocus()
                                unread = unread.copyOf().also { it[m.id] = false }
                                selected = m.id
                            })
                        Rule(74)
                    }
                }
            }
        }
    }
}

@Composable
private fun MailRow(m: Mail, unread: Boolean, starred: Boolean, reply: Reply?, onStar: () -> Unit, onOpen: () -> Unit) {
    val ink = LocalInk.current
    val tag = if (m.id == 0) Modifier.testTag("open") else Modifier
    Row(tag.fillMaxWidth().clickable(onClickLabel = "Открыть письмо", onClick = onOpen)
        .padding(top = 13.dp, bottom = 11.dp, end = 8.dp)) {
        Box(Modifier.width(20.dp).height(22.dp), contentAlignment = Alignment.Center) {
            if (unread) Spacer(Modifier.size(7.dp).background(ink.blue, CircleShape)
                .semantics { contentDescription = "Непрочитанное" })
        }
        Avatar(m.name)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Copy(m.name, 16, 22, weight = if (unread) FontWeight.Bold else FontWeight.Medium, lines = 1)
            Spacer(Modifier.height(3.dp))
            Copy(m.subject, 15, 21, weight = if (unread) FontWeight.Bold else FontWeight.Normal, lines = 1)
            Spacer(Modifier.height(2.dp))
            Copy((reply?.let { "Вы: " + it.body } ?: m.notes.last().body).replace('\n', ' '), 14, 20, ink.dim, lines = 1)
        }
        Column(Modifier.padding(start = 6.dp), horizontalAlignment = Alignment.End) {
            Copy(if (reply != null) "Сейчас" else m.notes.last().time, 13, 22,
                if (unread) ink.blue else ink.dim, if (unread) FontWeight.Medium else FontWeight.Normal,
                Modifier.padding(end = 11.dp))
            Star(starred, onStar)
        }
    }
}

@Composable
private fun ColumnScope.Conversation(m: Mail, starred: Boolean, replies: List<Reply>, draft: String,
                         onDraft: (String) -> Unit, onSend: () -> Unit, onStar: () -> Unit, onBack: () -> Unit) {
    val ink = LocalInk.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.testTag("back").heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onBack).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Glyph(Symbol.Back, ink.blue)
            Spacer(Modifier.width(8.dp))
            Copy("Входящие", 16, 22, ink.blue, FontWeight.Medium)
        }
        Spacer(Modifier.weight(1f))
        Star(starred, onStar, Modifier.testTag("action"))
    }
    val state = rememberLazyListState()
    LaunchedEffect(replies.size) {
        if (replies.isNotEmpty()) state.scrollToItem(m.notes.size + replies.size)
    }
    LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = state) {
        item(key = "subject") {
            Copy(m.subject, 26, 33, weight = FontWeight.Bold, modifier = Modifier
                .padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 18.dp).semantics { heading() })
            Rule()
        }
        items(m.notes.size + replies.size, key = { it }) { index ->
            val note = m.notes.getOrNull(index) ?: Note("Сейчас", replies[index - m.notes.size].body, true)
            if (index > 0) Rule(20)
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(if (note.mine) "Елена Громова" else m.name)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Copy(if (note.mine) "Вы" else m.name, 16, 22, weight = FontWeight.Medium)
                        Copy(if (note.mine) "Кому: " + m.name else m.address, 13, 19, ink.dim)
                    }
                    Copy(note.time, 13, 22, ink.dim, modifier = Modifier.align(Alignment.Top))
                }
                Spacer(Modifier.height(13.dp))
                Copy(note.body, 16, 24)
            }
        }
    }
    Rule()
    Box(Modifier.padding(vertical = 14.dp)) { Editor(draft, onDraft, "Ответить", onSend) }
}

@Composable
private fun Editor(value: String, update: (String) -> Unit, hint: String, send: (() -> Unit)? = null) {
    val ink = LocalInk.current
    val search = send == null
    val focus = LocalFocusManager.current
    BasicTextField(
        value, update, Modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(14.dp))
            .background(ink.field).semantics { contentDescription = hint },
        singleLine = search, maxLines = if (search) 1 else 5,
        textStyle = TextStyle(color = ink.text, fontSize = 16.sp, lineHeight = 22.sp),
        cursorBrush = SolidColor(ink.blue),
        keyboardOptions = if (search) KeyboardOptions(imeAction = ImeAction.Search)
            else KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        decorationBox = { field ->
            Row(Modifier.fillMaxWidth().heightIn(min = if (search) 48.dp else 54.dp).padding(start = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Glyph(if (search) Symbol.Search else Symbol.Reply, ink.dim)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                    if (value.isEmpty()) Copy(hint, 16, 22, ink.dim, modifier = Modifier.clearAndSetSemantics {})
                    field()
                }
                if (send != null || value.isNotEmpty()) {
                    val enabled = search || value.isNotBlank()
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button) {
                        if (send == null) update("") else send()
                    }.semantics { contentDescription = if (search) "Очистить поиск" else "Отправить ответ" },
                        contentAlignment = Alignment.Center) {
                        Glyph(if (search) Symbol.Clear else Symbol.Send, when {
                            search -> ink.dim
                            enabled -> ink.blue
                            else -> ink.outline
                        })
                    }
                } else Spacer(Modifier.width(14.dp))
            }
        }
    )
}

@Composable
private fun Star(active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val ink = LocalInk.current
    Box(modifier.size(48.dp).clip(CircleShape).toggleable(active, role = Role.Checkbox) { onClick() }
        .semantics { contentDescription = if (active) "Убрать из избранного" else "Добавить в избранное" },
        contentAlignment = Alignment.Center) {
        Glyph(Symbol.Star, if (active) ink.star else ink.outline, active)
    }
}

private enum class Symbol { Search, Clear, Back, Star, Send, Reply }

@Composable
private fun Glyph(symbol: Symbol, color: Color, fill: Boolean = false) {
    val path = remember(symbol) {
        Path().apply {
            when (symbol) {
                Symbol.Search -> { moveTo(16f, 16f); lineTo(21f, 21f) }
                Symbol.Clear -> { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
                Symbol.Back -> {
                    moveTo(20f, 12f); lineTo(4f, 12f); moveTo(11f, 5f); lineTo(4f, 12f); lineTo(11f, 19f)
                }
                Symbol.Star -> {
                    moveTo(12f, 2.4f); lineTo(15.05f, 8.45f); lineTo(21.8f, 9.5f)
                    lineTo(16.95f, 14.2f); lineTo(18.05f, 21f); lineTo(12f, 17.82f)
                    lineTo(5.95f, 21f); lineTo(7.05f, 14.2f); lineTo(2.2f, 9.5f)
                    lineTo(8.95f, 8.45f); close()
                }
                Symbol.Send -> {
                    moveTo(21f, 3f); lineTo(2f, 10.5f); lineTo(10f, 14f); lineTo(13.5f, 22f)
                    close(); moveTo(10f, 14f); lineTo(21f, 3f)
                }
                Symbol.Reply -> {
                    moveTo(9f, 5f); lineTo(3f, 10.5f); lineTo(9f, 16f)
                    moveTo(3f, 10.5f); lineTo(13f, 10.5f); cubicTo(19f, 10.5f, 21f, 14f, 21f, 19f)
                }
            }
        }
    }
    Canvas(Modifier.size(22.dp)) {
        val factor = size.width / 24f
        withTransform({ scale(factor, factor, Offset.Zero) }) {
            val stroke = Stroke(if (symbol == Symbol.Star) 1.65f else 1.9f,
                cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (symbol == Symbol.Search) drawCircle(color, 7f, Offset(10.5f, 10.5f), style = stroke)
            if (fill) drawPath(path, color)
            drawPath(path, color, style = stroke)
        }
    }
}

@Composable
private fun Avatar(name: String) {
    val ink = LocalInk.current
    val tone = when (name) {
        "Анна Левина" -> Color(0xFF6745AE)
        "Илья Котов" -> Color(0xFF246299)
        "Мария Орлова" -> Color(0xFFAD4B5D)
        "Типография Лист" -> Color(0xFF206F5D)
        "Денис Волков" -> Color(0xFF9D5421)
        "Софья Миронова" -> Color(0xFF78529E)
        "Елена Громова" -> Color(0xFF4251B5)
        else -> Color(0xFF376878)
    }
    Box(Modifier.size(42.dp).background(tone.copy(alpha = if (ink.dark) .46f else .14f), CircleShape)
        .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Copy(name.split(' ').joinToString("") { it.take(1) }, 15, 20,
            if (ink.dark) ink.text else tone, FontWeight.Medium)
    }
}

@Composable
private fun Rule(start: Int = 0) {
    Spacer(Modifier.fillMaxWidth().padding(start = start.dp).height(1.dp).background(LocalInk.current.rule))
}

@Composable
private fun Copy(value: String, size: Int, height: Int, color: Color = LocalInk.current.text,
                 weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier, lines: Int = Int.MAX_VALUE) {
    BasicText(value, modifier, style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight,
        lineHeight = height.sp), maxLines = lines, overflow = TextOverflow.Ellipsis)
}
