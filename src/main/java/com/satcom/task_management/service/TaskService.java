package com.satcom.task_management.service;

import com.satcom.task_management.dto.PaginatedResponse;
import com.satcom.task_management.dto.TaskRequest;
import com.satcom.task_management.dto.TaskResponse;
import com.satcom.task_management.dto.TaskUpdateRequest;
import com.satcom.task_management.model.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse getTaskById(String id);

    TaskResponse updateTask(String id, TaskUpdateRequest request);

    void deleteTask(String id);

    List<TaskResponse> getAllTasks();

    PaginatedResponse<TaskResponse> getAllTasks(int page, int size, TaskStatus status);
}
