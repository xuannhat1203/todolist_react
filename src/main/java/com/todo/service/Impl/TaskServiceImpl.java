package com.todo.service.Impl;

import com.todo.advice_controller.ResourceNotFoundException;
import com.todo.model.Task;
import com.todo.model.TaskStatus;
import com.todo.repository.TaskRepository;
import com.todo.request.TaskRequest;
import com.todo.service.Interface.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task create(TaskRequest request) {
        Task task = new Task();
        task.setName(request.getName());
        task.setPriority(request.getPriority());
        task.setDescription(request.getDescription());
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task không tồn tại với id=" + id));
    }

    @Override
    public Task update(Long id, TaskRequest request) {
        Task task = findById(id);
        task.setName(request.getName());
        task.setPriority(request.getPriority());
        task.setDescription(request.getDescription());
        return taskRepository.save(task);
    }

    @Override
    public Task updateStatus(Long id, TaskStatus status) {
        Task task = findById(id);
        task.setStatus(status);
        return taskRepository.save(task);
    }

    @Override
    public void delete(Long id) {
        Task task = findById(id);
        taskRepository.delete(task);
    }
}


