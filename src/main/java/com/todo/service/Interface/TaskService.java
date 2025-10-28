package com.todo.service.Interface;

import com.todo.model.Task;
import com.todo.model.TaskStatus;
import com.todo.request.TaskRequest;

import java.util.List;

public interface TaskService {
    Task create(TaskRequest request);
    List<Task> findAll();
    Task findById(Long id);
    Task update(Long id, TaskRequest request);
    Task updateStatus(Long id, TaskStatus status);
    void delete(Long id);
}


