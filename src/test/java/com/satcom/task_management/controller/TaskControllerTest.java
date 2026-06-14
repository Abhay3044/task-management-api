package com.satcom.task_management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.satcom.task_management.dto.TaskRequest;
import com.satcom.task_management.dto.TaskResponse;
import com.satcom.task_management.dto.TaskUpdateRequest;
import com.satcom.task_management.exception.GlobalExceptionHandler;
import com.satcom.task_management.exception.TaskNotFoundException;
import com.satcom.task_management.model.TaskStatus;
import com.satcom.task_management.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.satcom.task_management.dto.PaginatedResponse;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.isNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskController Unit Tests")
class TaskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Nested
    @DisplayName("POST /tasks")
    class CreateTaskEndpoint {

        @Test
        @DisplayName("Should create task and return 201")
        void shouldCreateTask() throws Exception {
            TaskResponse response = TaskResponse.builder()
                    .id("generated-id")
                    .title("New Task")
                    .description("Description")
                    .status(TaskStatus.PENDING)
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            when(taskService.createTask(any(TaskRequest.class))).thenReturn(response);

            TaskRequest request = TaskRequest.builder()
                    .title("New Task")
                    .description("Description")
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", is("generated-id")))
                    .andExpect(jsonPath("$.title", is("New Task")))
                    .andExpect(jsonPath("$.status", is("PENDING")));
        }

        @Test
        @DisplayName("Should return 400 when title is missing")
        void shouldReturn400WhenTitleMissing() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .description("Description")
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when due date is missing")
        void shouldReturn400WhenDueDateMissing() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .title("Task Title")
                    .description("Description")
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when due date is in the past")
        void shouldReturn400WhenDueDateInPast() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .title("Past Task")
                    .description("Description")
                    .dueDate(LocalDate.of(2020, 1, 1))
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /tasks/{id}")
    class GetTaskEndpoint {

        @Test
        @DisplayName("Should return task when found")
        void shouldReturnTask() throws Exception {
            TaskResponse response = TaskResponse.builder()
                    .id("test-id")
                    .title("Test Task")
                    .description("Description")
                    .status(TaskStatus.PENDING)
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            when(taskService.getTaskById("test-id")).thenReturn(response);

            mockMvc.perform(get("/tasks/test-id"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is("test-id")))
                    .andExpect(jsonPath("$.title", is("Test Task")));
        }

        @Test
        @DisplayName("Should return 404 when task not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(taskService.getTaskById("non-existent"))
                    .thenThrow(new TaskNotFoundException("non-existent"));

            mockMvc.perform(get("/tasks/non-existent"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", is("Task not found with id: non-existent")));
        }
    }

    @Nested
    @DisplayName("PUT /tasks/{id}")
    class UpdateTaskEndpoint {

        @Test
        @DisplayName("Should update task and return 200")
        void shouldUpdateTask() throws Exception {
            TaskResponse response = TaskResponse.builder()
                    .id("test-id")
                    .title("Updated Title")
                    .description("Description")
                    .status(TaskStatus.DONE)
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            when(taskService.updateTask(eq("test-id"), any(TaskUpdateRequest.class))).thenReturn(response);

            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated Title")
                    .status(TaskStatus.DONE)
                    .build();

            mockMvc.perform(put("/tasks/test-id")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title", is("Updated Title")))
                    .andExpect(jsonPath("$.status", is("DONE")));
        }

        @Test
        @DisplayName("Should return 404 when updating non-existent task")
        void shouldReturn404WhenUpdatingNonExistent() throws Exception {
            when(taskService.updateTask(eq("non-existent"), any(TaskUpdateRequest.class)))
                    .thenThrow(new TaskNotFoundException("non-existent"));

            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated")
                    .build();

            mockMvc.perform(put("/tasks/non-existent")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /tasks/{id}")
    class DeleteTaskEndpoint {

        @Test
        @DisplayName("Should delete task and return 204")
        void shouldDeleteTask() throws Exception {
            doNothing().when(taskService).deleteTask("test-id");

            mockMvc.perform(delete("/tasks/test-id"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Should return 404 when deleting non-existent task")
        void shouldReturn404WhenDeletingNonExistent() throws Exception {
            doThrow(new TaskNotFoundException("non-existent"))
                    .when(taskService).deleteTask("non-existent");

            mockMvc.perform(delete("/tasks/non-existent"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /tasks")
    class GetAllTasksEndpoint {

        @Test
        @DisplayName("Should return all tasks sorted by due date")
        void shouldReturnAllTasks() throws Exception {
            List<TaskResponse> tasks = Arrays.asList(
                    TaskResponse.builder()
                            .id("id-1")
                            .title("Task 1")
                            .status(TaskStatus.PENDING)
                            .dueDate(LocalDate.of(2025, 1, 15))
                            .build(),
                    TaskResponse.builder()
                            .id("id-2")
                            .title("Task 2")
                            .status(TaskStatus.IN_PROGRESS)
                            .dueDate(LocalDate.of(2025, 6, 20))
                            .build()
            );

            when(taskService.getAllTasks()).thenReturn(tasks);

            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].title", is("Task 1")))
                    .andExpect(jsonPath("$[1].title", is("Task 2")));
        }

        @Test
        @DisplayName("Should return empty array when no tasks")
        void shouldReturnEmptyArray() throws Exception {
            when(taskService.getAllTasks()).thenReturn(List.of());

            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /tasks?page=&size=&status=")
    class GetAllTasksPaginatedEndpoint {

        @Test
        @DisplayName("Should return paginated tasks")
        void shouldReturnPaginatedTasks() throws Exception {
            List<TaskResponse> tasks = List.of(
                    TaskResponse.builder()
                            .id("id-1")
                            .title("Task 1")
                            .status(TaskStatus.PENDING)
                            .dueDate(LocalDate.of(2026, 1, 15))
                            .build()
            );
            PaginatedResponse<TaskResponse> response = PaginatedResponse.<TaskResponse>builder()
                    .content(tasks).page(0).size(10).totalElements(1).totalPages(1).build();

            when(taskService.getAllTasks(eq(0), eq(10), isNull())).thenReturn(response);

            mockMvc.perform(get("/tasks").param("page", "0").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].title", is("Task 1")))
                    .andExpect(jsonPath("$.totalElements", is(1)));
        }

        @Test
        @DisplayName("Should return paginated tasks filtered by status")
        void shouldReturnFilteredTasks() throws Exception {
            List<TaskResponse> tasks = List.of(
                    TaskResponse.builder()
                            .id("id-1")
                            .title("Done Task")
                            .status(TaskStatus.DONE)
                            .dueDate(LocalDate.of(2026, 3, 1))
                            .build()
            );
            PaginatedResponse<TaskResponse> response = PaginatedResponse.<TaskResponse>builder()
                    .content(tasks).page(0).size(10).totalElements(1).totalPages(1).build();

            when(taskService.getAllTasks(eq(0), eq(10), eq(TaskStatus.DONE))).thenReturn(response);

            mockMvc.perform(get("/tasks")
                            .param("page", "0")
                            .param("size", "10")
                            .param("status", "DONE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].status", is("DONE")));
        }
    }

    @Nested
    @DisplayName("PUT /tasks/{id} - Date Validation")
    class UpdateTaskDateValidation {

        @Test
        @DisplayName("Should return 400 when update due date is in the past")
        void shouldReturn400WhenUpdateDueDateInPast() throws Exception {
            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .dueDate(LocalDate.of(2020, 1, 1))
                    .build();

            mockMvc.perform(put("/tasks/test-id")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isBadRequest());
        }
    }
}
