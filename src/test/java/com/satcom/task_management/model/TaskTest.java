package com.satcom.task_management.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Task Model Unit Tests")
class TaskTest {

    @Test
    @DisplayName("Should create task with builder and default status PENDING")
    void shouldCreateTaskWithDefaultStatus() {
        Task task = Task.builder()
                .title("Test Task")
                .description("Test Description")
                .dueDate(LocalDate.of(2025, 12, 31))
                .build();

        assertEquals("Test Task", task.getTitle());
        assertEquals("Test Description", task.getDescription());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(LocalDate.of(2025, 12, 31), task.getDueDate());
        assertNull(task.getId());
    }

    @Test
    @DisplayName("Should create task with explicit status")
    void shouldCreateTaskWithExplicitStatus() {
        Task task = Task.builder()
                .title("In Progress Task")
                .status(TaskStatus.IN_PROGRESS)
                .dueDate(LocalDate.of(2025, 6, 15))
                .build();

        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    @DisplayName("Should create task with all fields using constructor")
    void shouldCreateTaskWithAllFields() {
        Task task = new Task("id-1", "Title", "Desc", TaskStatus.DONE, LocalDate.of(2025, 1, 1));

        assertEquals("id-1", task.getId());
        assertEquals("Title", task.getTitle());
        assertEquals("Desc", task.getDescription());
        assertEquals(TaskStatus.DONE, task.getStatus());
        assertEquals(LocalDate.of(2025, 1, 1), task.getDueDate());
    }

    @Test
    @DisplayName("Should allow setting fields via setters")
    void shouldAllowSetters() {
        Task task = new Task();
        task.setTitle("Updated Title");
        task.setDescription("Updated Desc");
        task.setStatus(TaskStatus.DONE);
        task.setDueDate(LocalDate.of(2025, 3, 15));

        assertEquals("Updated Title", task.getTitle());
        assertEquals("Updated Desc", task.getDescription());
        assertEquals(TaskStatus.DONE, task.getStatus());
        assertEquals(LocalDate.of(2025, 3, 15), task.getDueDate());
    }
}
