package com.satcom.task_management.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.satcom.task_management.dto.TaskRequest;
import com.satcom.task_management.dto.TaskUpdateRequest;
import com.satcom.task_management.model.TaskStatus;
import com.satcom.task_management.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Task API Integration Tests")
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    private String createTaskAndReturnId(String title, String description, LocalDate dueDate) throws Exception {
        return createTaskAndReturnId(title, description, null, dueDate);
    }

    private String createTaskAndReturnId(String title, String description, TaskStatus status, LocalDate dueDate) throws Exception {
        TaskRequest.TaskRequestBuilder builder = TaskRequest.builder()
                .title(title)
                .description(description)
                .dueDate(dueDate);
        if (status != null) {
            builder.status(status);
        }
        TaskRequest request = builder.build();

        MvcResult result = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    @Nested
    @DisplayName("POST /tasks - Create Task")
    class CreateTaskIntegration {

        @Test
        @DisplayName("Should create a task and persist it in database")
        void shouldCreateTaskAndPersist() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .title("Integration Test Task")
                    .description("Integration test description")
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.title", is("Integration Test Task")))
                    .andExpect(jsonPath("$.description", is("Integration test description")))
                    .andExpect(jsonPath("$.status", is("PENDING")));

            assertEquals(1, taskRepository.count());
        }

        @Test
        @DisplayName("Should create a task with explicit status")
        void shouldCreateTaskWithExplicitStatus() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .title("In Progress Task")
                    .description("Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.now().plusMonths(3))
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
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
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", notNullValue()));
        }

        @Test
        @DisplayName("Should return 400 when due date is missing")
        void shouldReturn400WhenDueDateMissing() throws Exception {
            TaskRequest request = TaskRequest.builder()
                    .title("Task Title")
                    .build();

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", notNullValue()));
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
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", notNullValue()));
        }
    }

    @Nested
    @DisplayName("GET /tasks/{id} - Get Task")
    class GetTaskIntegration {

        @Test
        @DisplayName("Should retrieve a task by id")
        void shouldRetrieveTaskById() throws Exception {
            String taskId = createTaskAndReturnId("Fetch Me", "Description", LocalDate.now().plusMonths(4));

            mockMvc.perform(get("/tasks/" + taskId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(taskId)))
                    .andExpect(jsonPath("$.title", is("Fetch Me")));
        }

        @Test
        @DisplayName("Should return 404 for non-existent task")
        void shouldReturn404ForNonExistent() throws Exception {
            mockMvc.perform(get("/tasks/non-existent-id"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", is("Task not found with id: non-existent-id")));
        }
    }

    @Nested
    @DisplayName("PUT /tasks/{id} - Update Task")
    class UpdateTaskIntegration {

        @Test
        @DisplayName("Should update task fields partially")
        void shouldUpdateTaskPartially() throws Exception {
            String taskId = createTaskAndReturnId("Original Title", "Original Desc", LocalDate.now().plusMonths(6));

            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated Title")
                    .status(TaskStatus.DONE)
                    .build();

            mockMvc.perform(put("/tasks/" + taskId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(taskId)))
                    .andExpect(jsonPath("$.title", is("Updated Title")))
                    .andExpect(jsonPath("$.description", is("Original Desc")))
                    .andExpect(jsonPath("$.status", is("DONE")));
        }

        @Test
        @DisplayName("Should update all task fields")
        void shouldUpdateAllFields() throws Exception {
            String taskId = createTaskAndReturnId("Old Title", "Old Desc", LocalDate.now().plusMonths(6));

            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("New Title")
                    .description("New Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.now().plusYears(1))
                    .build();

            mockMvc.perform(put("/tasks/" + taskId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title", is("New Title")))
                    .andExpect(jsonPath("$.description", is("New Description")))
                    .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
        }

        @Test
        @DisplayName("Should return 404 when updating non-existent task")
        void shouldReturn404WhenUpdatingNonExistent() throws Exception {
            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .title("Updated")
                    .build();

            mockMvc.perform(put("/tasks/non-existent-id")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 when update due date is in the past")
        void shouldReturn400WhenUpdateDueDateInPast() throws Exception {
            String taskId = createTaskAndReturnId("Task", "Desc", LocalDate.now().plusMonths(6));

            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .dueDate(LocalDate.of(2020, 1, 1))
                    .build();

            mockMvc.perform(put("/tasks/" + taskId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /tasks/{id} - Delete Task")
    class DeleteTaskIntegration {

        @Test
        @DisplayName("Should delete task and return 204")
        void shouldDeleteTaskAndReturn204() throws Exception {
            String taskId = createTaskAndReturnId("Delete Me", "Description", LocalDate.now().plusMonths(6));

            mockMvc.perform(delete("/tasks/" + taskId))
                    .andExpect(status().isNoContent());

            assertEquals(0, taskRepository.count());
        }

        @Test
        @DisplayName("Should return 404 when deleting non-existent task")
        void shouldReturn404WhenDeletingNonExistent() throws Exception {
            mockMvc.perform(delete("/tasks/non-existent-id"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /tasks - List All Tasks")
    class ListAllTasksIntegration {

        @Test
        @DisplayName("Should return all tasks sorted by due date ascending")
        void shouldReturnTasksSortedByDueDate() throws Exception {
            createTaskAndReturnId("Task B", "Later task", LocalDate.now().plusMonths(12));
            createTaskAndReturnId("Task A", "Earlier task", LocalDate.now().plusMonths(1));
            createTaskAndReturnId("Task C", "Middle task", LocalDate.now().plusMonths(6));

            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].title", is("Task A")))
                    .andExpect(jsonPath("$[1].title", is("Task C")))
                    .andExpect(jsonPath("$[2].title", is("Task B")));
        }

        @Test
        @DisplayName("Should return empty array when no tasks exist")
        void shouldReturnEmptyArrayWhenNoTasks() throws Exception {
            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /tasks?page=&size=&status= - Pagination and Filtering")
    class PaginationAndFilteringIntegration {

        @Test
        @DisplayName("Should return paginated results")
        void shouldReturnPaginatedResults() throws Exception {
            for (int i = 1; i <= 15; i++) {
                createTaskAndReturnId("Task " + i, "Desc", LocalDate.now().plusDays(i));
            }

            mockMvc.perform(get("/tasks")
                            .param("page", "0")
                            .param("size", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(5)))
                    .andExpect(jsonPath("$.totalElements", is(15)))
                    .andExpect(jsonPath("$.totalPages", is(3)))
                    .andExpect(jsonPath("$.page", is(0)));

            mockMvc.perform(get("/tasks")
                            .param("page", "2")
                            .param("size", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(5)))
                    .andExpect(jsonPath("$.page", is(2)));
        }

        @Test
        @DisplayName("Should filter tasks by status")
        void shouldFilterTasksByStatus() throws Exception {
            createTaskAndReturnId("Pending 1", "Desc", TaskStatus.PENDING, LocalDate.now().plusMonths(1));
            createTaskAndReturnId("Pending 2", "Desc", TaskStatus.PENDING, LocalDate.now().plusMonths(2));
            createTaskAndReturnId("Done 1", "Desc", TaskStatus.DONE, LocalDate.now().plusMonths(3));
            createTaskAndReturnId("In Progress 1", "Desc", TaskStatus.IN_PROGRESS, LocalDate.now().plusMonths(4));

            mockMvc.perform(get("/tasks")
                            .param("page", "0")
                            .param("size", "10")
                            .param("status", "PENDING"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(2)))
                    .andExpect(jsonPath("$.totalElements", is(2)));

            mockMvc.perform(get("/tasks")
                            .param("page", "0")
                            .param("size", "10")
                            .param("status", "DONE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].title", is("Done 1")));
        }

        @Test
        @DisplayName("Should return empty page when no tasks match status")
        void shouldReturnEmptyPageWhenNoMatch() throws Exception {
            createTaskAndReturnId("Pending Task", "Desc", TaskStatus.PENDING, LocalDate.now().plusMonths(1));

            mockMvc.perform(get("/tasks")
                            .param("page", "0")
                            .param("size", "10")
                            .param("status", "DONE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(0)))
                    .andExpect(jsonPath("$.totalElements", is(0)));
        }
    }

    @Nested
    @DisplayName("End-to-End Workflow")
    class EndToEndWorkflow {

        @Test
        @DisplayName("Should support full task lifecycle: create -> read -> update -> list -> delete")
        void shouldSupportFullLifecycle() throws Exception {
            // 1. Create a task
            TaskRequest createRequest = TaskRequest.builder()
                    .title("Lifecycle Task")
                    .description("Testing full lifecycle")
                    .dueDate(LocalDate.now().plusMonths(6))
                    .build();

            MvcResult createResult = mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status", is("PENDING")))
                    .andReturn();

            String taskId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

            // 2. Read the task
            mockMvc.perform(get("/tasks/" + taskId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title", is("Lifecycle Task")));

            // 3. Update the task
            TaskUpdateRequest updateRequest = TaskUpdateRequest.builder()
                    .status(TaskStatus.IN_PROGRESS)
                    .description("Updated description")
                    .build();

            mockMvc.perform(put("/tasks/" + taskId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                    .andExpect(jsonPath("$.description", is("Updated description")))
                    .andExpect(jsonPath("$.title", is("Lifecycle Task")));

            // 4. List all tasks
            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));

            // 5. Delete the task
            mockMvc.perform(delete("/tasks/" + taskId))
                    .andExpect(status().isNoContent());

            // 6. Verify task is deleted
            mockMvc.perform(get("/tasks/" + taskId))
                    .andExpect(status().isNotFound());

            // 7. List should be empty
            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }
}
