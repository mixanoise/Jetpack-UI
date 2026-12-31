package io.github.mixanoise.jetpackui.lab

import org.junit.Assert.*
import org.junit.Test

class FocusStateTest {
    @Test fun filters() {
        assertEquals(2, filterTasks(sampleTasks, TaskFilter.Open).size)
        assertEquals(1, filterTasks(sampleTasks, TaskFilter.Done).size)
    }
    @Test fun progressAndEmpty() {
        assertEquals(1f / 3f, progress(sampleTasks), 0.001f)
        assertEquals(0f, progress(emptyList()), 0f)
    }
    @Test fun toggleDoesNotMutateInput() {
        val next = toggleTask(sampleTasks, "2")
        assertTrue(next[1].completed)
        assertFalse(sampleTasks[1].completed)
    }
    @Test fun addTrimAndRejectInvalid() {
        assertEquals("New", addTask(sampleTasks, "4", " New ").last().title)
        assertEquals(sampleTasks, addTask(sampleTasks, "4", " "))
        assertEquals(sampleTasks, addTask(sampleTasks, "1", "Duplicate"))
        assertEquals(sampleTasks, addTask(sampleTasks, "4", "x".repeat(81)))
    }
    @Test fun restoreRejectsCorruptSave() {
        assertEquals(sampleTasks, restoreTasks(listOf("1", "Only two")))
        assertEquals(TaskFilter.All, restoreFilter("missing"))
        assertEquals(TaskFilter.Done, restoreFilter("Done"))
    }
}
