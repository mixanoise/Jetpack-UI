package io.github.mixanoise.jetpackui.lab

enum class TaskFilter { All, Open, Done }

data class FocusTask(val id: String, val title: String, val completed: Boolean = false)

val sampleTasks = listOf(
    FocusTask("1", "Review design tokens", true),
    FocusTask("2", "Build custom components"),
    FocusTask("3", "Check accessibility"),
)

fun filterTasks(tasks: List<FocusTask>, filter: TaskFilter): List<FocusTask> =
    when (filter) {
        TaskFilter.All -> tasks
        TaskFilter.Open -> tasks.filterNot { it.completed }
        TaskFilter.Done -> tasks.filter { it.completed }
    }

fun progress(tasks: List<FocusTask>): Float =
    if (tasks.isEmpty()) 0f else tasks.count { it.completed }.toFloat() / tasks.size

fun addTask(tasks: List<FocusTask>, id: String, rawTitle: String): List<FocusTask> {
    val title = rawTitle.trim()
    if (title.isEmpty() || title.length > 80 || tasks.any { it.id == id }) return tasks
    return tasks + FocusTask(id, title)
}

fun toggleTask(tasks: List<FocusTask>, id: String): List<FocusTask> =
    tasks.map { if (it.id == id) it.copy(completed = !it.completed) else it }

fun restoreTasks(fields: List<String>): List<FocusTask> {
    if (fields.isEmpty() || fields.size % 3 != 0) return sampleTasks
    return fields.chunked(3).map { FocusTask(it[0], it[1], it[2].toBoolean()) }
}

fun restoreFilter(name: String): TaskFilter =
    TaskFilter.entries.find { it.name == name } ?: TaskFilter.All
