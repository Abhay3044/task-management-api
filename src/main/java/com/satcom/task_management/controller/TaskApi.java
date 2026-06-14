package com.satcom.task_management.controller;

import com.satcom.task_management.dto.PaginatedResponse;
import com.satcom.task_management.dto.TaskRequest;
import com.satcom.task_management.dto.TaskResponse;
import com.satcom.task_management.dto.TaskUpdateRequest;
import com.satcom.task_management.model.TaskStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Tag(name = "Task Management", description = "APIs for managing tasks")
public interface TaskApi {

    @Operation(summary = "Create a new task", description = "Creates a task with the given details. Title and due date are required.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Task created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request);

    @Operation(summary = "Get a task by ID", description = "Retrieves a task by its unique identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task found"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    ResponseEntity<TaskResponse> getTaskById(@PathVariable String id);

    @Operation(summary = "Update a task", description = "Updates a task with the given fields. All fields are optional.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task updated successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    ResponseEntity<TaskResponse> updateTask(@PathVariable String id, @Valid @RequestBody TaskUpdateRequest request);

    @Operation(summary = "Delete a task", description = "Deletes a task by its unique identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Task deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    ResponseEntity<Void> deleteTask(@PathVariable String id);

    @Operation(summary = "List all tasks", description = "Returns all tasks sorted by due date in ascending order.")
    @ApiResponse(responseCode = "200", description = "List of tasks retrieved successfully")
    ResponseEntity<List<TaskResponse>> getAllTasks();

    @Operation(summary = "List tasks with pagination and filtering",
            description = "Returns a paginated list of tasks, optionally filtered by status, sorted by due date.")
    @ApiResponse(responseCode = "200", description = "Paginated list of tasks retrieved successfully")
    ResponseEntity<PaginatedResponse<TaskResponse>> getAllTasks(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Filter by task status") @RequestParam(required = false) TaskStatus status);
}
