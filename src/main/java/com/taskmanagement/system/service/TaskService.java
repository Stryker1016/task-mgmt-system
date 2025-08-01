package com.taskmanagement.system.service;

import java.util.List;
import java.util.Optional;

import com.taskmanagement.system.dto.TaskDto;
import com.taskmanagement.system.model.Task;
import com.taskmanagement.system.model.User;

public interface TaskService {
    
    Task createTask(TaskDto taskDto, User currentUser);
    
    Task createSubTask(Long parentTaskId, TaskDto taskDto, User currentUser);
    
    List<Task> getTasksForUser(User user);
    
    Optional<Task> getTaskById(Long taskId);
    
    Task updateTask(Long taskId, TaskDto taskDto, User currentUser);
    
    void deleteTask(Long taskId, User currentUser);
    
    Task moveTask(Long taskId, Long newParentId, User currentUser);
}
