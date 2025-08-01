package com.taskmanagement.system.controller;

import java.util.List;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.system.dto.TaskDto;
import com.taskmanagement.system.dto.UserWorkloadDto;
import com.taskmanagement.system.exception.ResourceNotFoundException;
import com.taskmanagement.system.model.Task;
import com.taskmanagement.system.model.User;
import com.taskmanagement.system.security.UserDetailsImpl;
import com.taskmanagement.system.service.TaskService;
import com.taskmanagement.system.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    
    private final TaskService taskService;
    private final UserService userService;
    
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskDto taskDto, 
                                           @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Task createdTask = taskService.createTask(taskDto, currentUser);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }
    
    @PostMapping("/{parentTaskId}/subtasks")
    public ResponseEntity<Task> createSubTask(@PathVariable Long parentTaskId,
                                              @Valid @RequestBody TaskDto taskDto,
                                              @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Task createdSubtask = taskService.createSubTask(parentTaskId, taskDto, currentUser);
        return new ResponseEntity<>(createdSubtask, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<Task>> getUserTasks(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        List<Task> tasks = taskService.getTasksForUser(currentUser);
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/{taskId}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long taskId) {
        return taskService.getTaskById(taskId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
    }
    
    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Long taskId,
                                           @Valid @RequestBody TaskDto taskDto,
                                           @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Task updatedTask = taskService.updateTask(taskId, taskDto, currentUser);
        return ResponseEntity.ok(updatedTask);
    }
    
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId,
                                           @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        taskService.deleteTask(taskId, currentUser);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{taskId}/move/{newParentId}")
    public ResponseEntity<Task> moveTask(@PathVariable Long taskId,
                                         @PathVariable Long newParentId,
                                         @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Task movedTask = taskService.moveTask(taskId, newParentId, currentUser);
        return ResponseEntity.ok(movedTask);
    }
    
    @GetMapping("/workload/{userId}")
    public ResponseEntity<UserWorkloadDto> getUserWorkload(@PathVariable Long userId) {
        UserWorkloadDto workload = userService.getUserWorkload(userId);
        return ResponseEntity.ok(workload);
    }
}
