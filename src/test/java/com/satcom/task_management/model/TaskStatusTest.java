package com.satcom.task_management.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("TaskStatus Enum Unit Tests")
class TaskStatusTest {

    @Test
    @DisplayName("Should have exactly three status values")
    void shouldHaveThreeStatusValues() {
        assertEquals(3, TaskStatus.values().length);
    }

    @Test
    @DisplayName("Should contain PENDING, IN_PROGRESS, and DONE")
    void shouldContainExpectedValues() {
        assertEquals(TaskStatus.PENDING, TaskStatus.valueOf("PENDING"));
        assertEquals(TaskStatus.IN_PROGRESS, TaskStatus.valueOf("IN_PROGRESS"));
        assertEquals(TaskStatus.DONE, TaskStatus.valueOf("DONE"));
    }
}
