package com.satcom.task_management.dto;

import com.satcom.task_management.model.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskUpdateRequest {

    private String title;
    private String description;
    private TaskStatus status;
    @FutureOrPresent(message = "Due date must be today or in the future")
    private LocalDate dueDate;
}
