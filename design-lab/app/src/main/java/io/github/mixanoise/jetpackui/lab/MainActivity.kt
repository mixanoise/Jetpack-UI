package io.github.mixanoise.jetpackui.lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.mixanoise.jetpackui.designsystem.*
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FocusLab() }
    }
}

private val tasksSaver = listSaver<List<FocusTask>, String>(
    save = { tasks -> tasks.flatMap { listOf(it.id, it.title, it.completed.toString()) } },
    restore = { fields -> fields.chunked(3).map { FocusTask(it[0], it[1], it[2].toBoolean()) } }
)

@Composable
fun FocusLab() {
    var tasks by rememberSaveable(stateSaver = tasksSaver) { mutableStateOf(sampleTasks) }
    var filter by rememberSaveable { mutableStateOf(TaskFilter.All.name) }
    var draft by rememberSaveable { mutableStateOf("") }
    var theme by rememberSaveable { mutableStateOf("System") }
    var reducedMotion by rememberSaveable { mutableStateOf(false) }
    val dark = when (theme) { "Dark" -> true; "Light" -> false; else -> isSystemInDarkTheme() }
    AppTheme(darkTheme = dark) {
        val c = AppTokens.colors
        val s = AppTokens.spacing
        val t = AppTokens.typography
        BoxWithConstraints(
            Modifier.fillMaxSize().background(c.background)
                .windowInsetsPadding(WindowInsets.safeDrawing).imePadding()
                .padding(s.xl)
        ) {
            val wide = maxWidth >= 700.dp
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(s.xl)) {
                Column(verticalArrangement = Arrangement.spacedBy(s.xs)) {
                    AppText("JETPACK-UI / DESIGN LAB", style = t.labelMedium, color = c.primary)
                    AppText("Make space for focus.", style = t.headlineLarge.copy(fontWeight = FontWeight.Bold), color = c.onBackground)
                    AppText("A small workspace for today’s priorities.", color = c.onBackground)
                }
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(s.xl)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(s.lg)) {
                            Summary(tasks, reducedMotion)
                            Preferences(theme, { theme = it }, reducedMotion, { reducedMotion = it })
                        }
                        Column(Modifier.weight(1.4f)) {
                            TaskPanel(tasks, TaskFilter.valueOf(filter), { filter = it.name }, draft, { draft = it },
                                { tasks = addTask(tasks, UUID.randomUUID().toString(), draft); draft = ""; filter = TaskFilter.All.name },
                                { tasks = toggleTask(tasks, it) })
                        }
                    }
                } else {
                    Summary(tasks, reducedMotion)
                    TaskPanel(tasks, TaskFilter.valueOf(filter), { filter = it.name }, draft, { draft = it },
                        { tasks = addTask(tasks, UUID.randomUUID().toString(), draft); draft = ""; filter = TaskFilter.All.name },
                        { tasks = toggleTask(tasks, it) })
                    Preferences(theme, { theme = it }, reducedMotion, { reducedMotion = it })
                }
                AppText("Local demo data · no account or network", style = t.bodySmall, color = c.onBackground)
            }
        }
    }
}

@Composable
private fun Summary(tasks: List<FocusTask>, reducedMotion: Boolean) {
    val c = AppTokens.colors
    val t = AppTokens.typography
    val s = AppTokens.spacing
    val fraction = progress(tasks)
    val animated by animateFloatAsState(fraction,
        animationSpec = if (reducedMotion) snap() else tween(AppTokens.motion.normal),
        label = "task progress")
    Column(Modifier.fillMaxWidth().background(c.primaryContainer, AppTokens.shapes.large).padding(s.xl),
        verticalArrangement = Arrangement.spacedBy(s.sm)) {
        AppText("TODAY’S PROGRESS", style = t.labelMedium, color = c.onPrimaryContainer)
        AppText("${tasks.count { it.completed }} of ${tasks.size} complete", style = t.headlineMedium, color = c.onPrimaryContainer)
        Canvas(Modifier.fillMaxWidth().height(12.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
        }) {
            val radius = CornerRadius(size.height / 2)
            drawRoundRect(c.onPrimaryContainer.copy(alpha = 0.16f), cornerRadius = radius)
            if (animated > 0) drawRoundRect(c.onPrimaryContainer,
                size = Size(size.width * animated.coerceIn(0f, 1f), size.height), cornerRadius = radius)
        }
        AppText(if (fraction == 1f) "All clear. Take a break." else "One thing at a time.", color = c.onPrimaryContainer)
    }
}

@Composable
private fun TaskPanel(tasks: List<FocusTask>, filter: TaskFilter, onFilter: (TaskFilter) -> Unit,
                      draft: String, onDraft: (String) -> Unit, onAdd: () -> Unit, onToggle: (String) -> Unit) {
    val s = AppTokens.spacing
    val c = AppTokens.colors
    val t = AppTokens.typography
    val visible = filterTasks(tasks, filter)
    Column(verticalArrangement = Arrangement.spacedBy(s.md)) {
        AppText("Your tasks", style = t.headlineSmall)
        Column(verticalArrangement = Arrangement.spacedBy(s.xs)) {
            TaskFilter.entries.forEach { item ->
                AppButton("Show ${item.name.lowercase()}" + if (filter == item) " (selected)" else "",
                    onClick = { onFilter(item) }, secondary = filter != item, modifier = Modifier.fillMaxWidth())
            }
        }
        AppCard(Modifier.fillMaxWidth()) {
            if (visible.isEmpty()) AppEmptyState("Nothing here", "Try another filter or add a task.")
            visible.forEach { task ->
                key(task.id) {
                    AppToggleRow(task.title, task.completed, { onToggle(task.id) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        AppField(draft, { onDraft(it.take(81)) }, "New task",
            errorText = if (draft.trim().length > 80) "Use 80 characters or fewer." else null)
        AppButton("Add task", onAdd, enabled = draft.trim().length in 1..80, modifier = Modifier.fillMaxWidth())
        AppText("Changes are kept for this activity session.", color = c.onSurfaceVariant, style = t.bodySmall)
    }
}

@Composable
private fun Preferences(theme: String, onTheme: (String) -> Unit, reduced: Boolean, onReduced: (Boolean) -> Unit) {
    val s = AppTokens.spacing
    Column(verticalArrangement = Arrangement.spacedBy(s.sm)) {
        AppText("Appearance", style = AppTokens.typography.titleLarge)
        listOf("System", "Light", "Dark").forEach { option ->
            AppButton("$option theme" + if (theme == option) " (selected)" else "", { onTheme(option) },
                secondary = theme != option, modifier = Modifier.fillMaxWidth())
        }
        AppToggleRow("Reduce motion", reduced, onReduced, Modifier.fillMaxWidth())
    }
}

@Preview(widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun CompactPreview() { FocusLab() }

@Preview(widthDp = 840, heightDp = 900, showBackground = true)
@Composable
private fun ExpandedPreview() { FocusLab() }
