package com.satcom.task_management.repository;

import com.satcom.task_management.model.Task;
import com.satcom.task_management.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    List<Task> findAllByOrderByDueDateAsc();

    Page<Task> findAllByOrderByDueDateAsc(Pageable pageable);

    Page<Task> findByStatusOrderByDueDateAsc(TaskStatus status, Pageable pageable);
}
