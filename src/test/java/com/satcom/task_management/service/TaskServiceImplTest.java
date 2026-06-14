package com.satcom.task_management.service;

import com.satcom.task_management.dto.PaginatedResponse;
import com.satcom.task_management.dto.TaskRequest;
import com.satcom.task_management.dto.TaskResponse;
import com.satcom.task_management.dto.TaskUpdateRequest;
import com.satcom.task_management.exception.TaskNotFoundException;
import com.satcom.task_management.model.Task;
import com.satcom.task_management.model.TaskStatus;
import com.satcom.task_management.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService Unit Tests")
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = Task.builder()
                .id("test-id-1")
                .title("Sample Task")
                .description("Sample Description")
                .status(TaskStatus.PENDING)
                .dueDate(LocalDate.of(2025, 12, 31))
                .build();
    }

    @Nested
    @DisplayName("Create Task")
    class CreateTaskTests {

        @Test
        @DisplayName("Should create task with default PENDING status when status is null")
        void shouldCreateTaskWithDefaultStatus() {
            TaskRequest request = TaskRequest.builder()
                    .title("New Task")
                    .description("New Description")
                    .dueDate(LocalDate.of(2025, 12, 31))
                    .build();

            when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

            TaskResponse response = taskService.createTask(request);

            assertNotNull(response);
            assertEquals("test-id-1", response.getId());
            assertEquals("Sample Task", response.getTitle());
            assertEquals(TaskStatus.PENDING, response.getStatus());
            verify(taskRepository, times(1)).save(any(Task.class));
        }

        @Test
        @DisplayName("Should create task with provided status")
        void shouldCreateTaskWithProvidedStatus() {
            TaskRequest request = TaskRequest.builder()
                    .title("New Task")
                    .description("Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2025, 12, 31))
                    .build();

            Task savedTask = Task.builder()
                    .id("test-id-2")
                    .title("New Task")
                    .description("Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2025, 12, 31))
                    .build();

            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            TaskResponse response = taskService.createTask(request);

            assertEquals(TaskStatus.IN_PROGRESS, response.getStatus());
        }
    }

    @Nested
    @DisplayName("Get Task By ID")
    class GetTaskByIdTests {

        @Test
        @DisplayName("Should return task when found")
        void shouldReturnTaskWhenFound() {
            when(taskRepository.findById("test-id-1")).thenReturn(Optional.of(sampleTask));

            TaskResponse response = taskService.getTaskById("test-id-1");

            assertNotNull(response);
            assertEquals("test-id-1", response.getId());
            assertEquals("Sample Task", response.getTitle());
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when not found")
        void shouldThrowExceptionWhenNotFound() {
            when(taskRepository.findById("non-existent")).thenReturn(Optional.empty());

            TaskNotFoundException exception = assertThrows(
                    TaskNotFoundException.class,
                    () -> taskService.getTaskById("non-existent")
            );

            assertEquals("Task not found with id: non-existent", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Update Task")
    class UpdateTaskTests {

        @Test
        @DisplayName("Should update only provided fields")
        void shouldUpdateOnlyProvidedFields() {
            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated Title")
                    .status(TaskStatus.DONE)
                    .build();

            Task updatedTask = Task.builder()
                    .id("test-id-1")
                    .title("Updated Title")
                    .description("Sample Description")
                    .status(TaskStatus.DONE)
                    .dueDate(LocalDate.of(2025, 12, 31))
                    .build();

            when(taskRepository.findById("test-id-1")).thenReturn(Optional.of(sampleTask));
            when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

            TaskResponse response = taskService.updateTask("test-id-1", updateRequest);

            assertEquals("Updated Title", response.getTitle());
            assertEquals(TaskStatus.DONE, response.getStatus());
            assertEquals("Sample Description", response.getDescription());
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when updating non-existent task")
        void shouldThrowExceptionWhenUpdatingNonExistent() {
            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated")
                    .build();

            when(taskRepository.findById("non-existent")).thenReturn(Optional.empty());

            assertThrows(
                    TaskNotFoundException.class,
                    () -> taskService.updateTask("non-existent", updateRequest)
            );

            verify(taskRepository, never()).save(any(Task.class));
        }
    }

    @Nested
    @DisplayName("Delete Task")
    class DeleteTaskTests {

        @Test
        @DisplayName("Should delete task when exists")
        void shouldDeleteTaskWhenExists() {
            when(taskRepository.existsById("test-id-1")).thenReturn(true);

            taskService.deleteTask("test-id-1");

            verify(taskRepository, times(1)).deleteById("test-id-1");
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when deleting non-existent task")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            when(taskRepository.existsById("non-existent")).thenReturn(false);

            assertThrows(
                    TaskNotFoundException.class,
                    () -> taskService.deleteTask("non-existent")
            );

            verify(taskRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("Get All Tasks")
    class GetAllTasksTests {

        @Test
        @DisplayName("Should return all tasks sorted by due date")
        void shouldReturnAllTasksSortedByDueDate() {
            Task task1 = Task.builder()
                    .id("id-1")
                    .title("Task 1")
                    .status(TaskStatus.PENDING)
                    .dueDate(LocalDate.of(2025, 1, 15))
                    .build();

            Task task2 = Task.builder()
                    .id("id-2")
                    .title("Task 2")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2025, 6, 20))
                    .build();

            when(taskRepository.findAllByOrderByDueDateAsc()).thenReturn(Arrays.asList(task1, task2));

            List<TaskResponse> tasks = taskService.getAllTasks();

            assertEquals(2, tasks.size());
            assertEquals("Task 1", tasks.get(0).getTitle());
            assertEquals("Task 2", tasks.get(1).getTitle());
        }

        @Test
        @DisplayName("Should return empty list when no tasks exist")
        void shouldReturnEmptyListWhenNoTasks() {
            when(taskRepository.findAllByOrderByDueDateAsc()).thenReturn(List.of());

            List<TaskResponse> tasks = taskService.getAllTasks();

            assertEquals(0, tasks.size());
        }
    }

    @Nested
    @DisplayName("Get All Tasks Paginated")
    class GetAllTasksPaginatedTests {

        @Test
        @DisplayName("Should return paginated tasks without status filter")
        void shouldReturnPaginatedTasks() {
            Task task1 = Task.builder()
                    .id("id-1")
                    .title("Task 1")
                    .status(TaskStatus.PENDING)
                    .dueDate(LocalDate.of(2026, 1, 15))
                    .build();

            Pageable pageable = PageRequest.of(0, 10);
            Page<Task> taskPage = new PageImpl<>(List.of(task1), pageable, 1);

            when(taskRepository.findAllByOrderByDueDateAsc(pageable)).thenReturn(taskPage);

            PaginatedResponse<TaskResponse> result = taskService.getAllTasks(0, 10, null);

            assertEquals(1, result.getTotalElements());
            assertEquals("Task 1", result.getContent().get(0).getTitle());
        }

        @Test
        @DisplayName("Should return paginated tasks filtered by status")
        void shouldReturnPaginatedTasksFilteredByStatus() {
            Task task1 = Task.builder()
                    .id("id-1")
                    .title("Pending Task")
                    .status(TaskStatus.PENDING)
                    .dueDate(LocalDate.of(2026, 1, 15))
                    .build();

            Pageable pageable = PageRequest.of(0, 10);
            Page<Task> taskPage = new PageImpl<>(List.of(task1), pageable, 1);

            when(taskRepository.findByStatusOrderByDueDateAsc(TaskStatus.PENDING, pageable)).thenReturn(taskPage);

            PaginatedResponse<TaskResponse> result = taskService.getAllTasks(0, 10, TaskStatus.PENDING);

            assertEquals(1, result.getTotalElements());
            assertEquals(TaskStatus.PENDING, result.getContent().get(0).getStatus());
        }

        @Test
        @DisplayName("Should return empty page when no tasks match")
        void shouldReturnEmptyPage() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Task> emptyPage = new PageImpl<>(List.of(), pageable, 0);

            when(taskRepository.findByStatusOrderByDueDateAsc(TaskStatus.DONE, pageable)).thenReturn(emptyPage);

            PaginatedResponse<TaskResponse> result = taskService.getAllTasks(0, 10, TaskStatus.DONE);

            assertEquals(0, result.getTotalElements());
        }
    }
}
