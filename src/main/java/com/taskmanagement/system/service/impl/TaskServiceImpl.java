package com.taskmanagement.system.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.system.dto.TaskDto;
import com.taskmanagement.system.exception.ResourceNotFoundException;
import com.taskmanagement.system.exception.UnauthorizedAccessException;
import com.taskmanagement.system.model.Story;
import com.taskmanagement.system.model.Task;
import com.taskmanagement.system.model.TaskStatus;
import com.taskmanagement.system.model.User;
import com.taskmanagement.system.repository.StoryRepository;
import com.taskmanagement.system.repository.TaskRepository;
import com.taskmanagement.system.repository.UserRepository;
import com.taskmanagement.system.service.TaskService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    
    @Override
    @Transactional
    public Task createTask(TaskDto taskDto, User currentUser) {
        Task task = new Task();
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setDeadline(taskDto.getDeadline());
        task.setStatus(TaskStatus.valueOf(taskDto.getStatus() != null ? taskDto.getStatus() : "ASSIGNED"));
        
        User assignedUser = taskDto.getAssignedUserId() != null ?
                userRepository.findById(taskDto.getAssignedUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDto.getAssignedUserId()))
                : currentUser;
        
        task.setAssignedUser(assignedUser);
        
        if (taskDto.getStoryId() != null) {
            Story story = storyRepository.findById(taskDto.getStoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + taskDto.getStoryId()));
            task.setStory(story);
        }
        
        // Update user's task counts
        assignedUser.setAssignedTasksCount(assignedUser.getAssignedTasksCount() + 1);
        userRepository.save(assignedUser);
        
        return taskRepository.save(task);
    }
    
    @Override
    @Transactional
    public Task createSubTask(Long parentTaskId, TaskDto taskDto, User currentUser) {
        Task parentTask = taskRepository.findById(parentTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent task not found with id: " + parentTaskId));
        
        Task subtask = new Task();
        subtask.setTitle(taskDto.getTitle());
        subtask.setDescription(taskDto.getDescription());
        subtask.setDeadline(taskDto.getDeadline());
        subtask.setStatus(TaskStatus.valueOf(taskDto.getStatus() != null ? taskDto.getStatus() : "ASSIGNED"));
        
        User assignedUser = taskDto.getAssignedUserId() != null ?
                userRepository.findById(taskDto.getAssignedUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDto.getAssignedUserId()))
                : currentUser;
        
        subtask.setAssignedUser(assignedUser);
        subtask.setParentTask(parentTask);
        
        if (parentTask.getStory() != null) {
            subtask.setStory(parentTask.getStory());
        }
        
        // Update user's task counts
        assignedUser.setAssignedTasksCount(assignedUser.getAssignedTasksCount() + 1);
        userRepository.save(assignedUser);
        
        return taskRepository.save(subtask);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Task> getTasksForUser(User user) {
        return taskRepository.findByAssignedUser(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long taskId) {
        return taskRepository.findById(taskId);
    }
    
    @Override
    @Transactional
    public Task updateTask(Long taskId, TaskDto taskDto, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        // Check if user is authorized to update the task
        if (!task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You are not authorized to update this task");
        }
        
        TaskStatus oldStatus = task.getStatus();
        
        task.setTitle(taskDto.getTitle() != null ? taskDto.getTitle() : task.getTitle());
        task.setDescription(taskDto.getDescription() != null ? taskDto.getDescription() : task.getDescription());
        task.setDeadline(taskDto.getDeadline() != null ? taskDto.getDeadline() : task.getDeadline());
        
        if (taskDto.getStatus() != null && !taskDto.getStatus().equals(oldStatus.name())) {
            task.setStatus(TaskStatus.valueOf(taskDto.getStatus()));
            
            // Update user's task counts based on status change
            User assignedUser = task.getAssignedUser();
            
            // Decrement count for old status
            updateUserStatusCount(assignedUser, oldStatus, -1);
            
            // Increment count for new status
            updateUserStatusCount(assignedUser, task.getStatus(), 1);
            
            userRepository.save(assignedUser);
        }
        
        if (taskDto.getAssignedUserId() != null && !taskDto.getAssignedUserId().equals(task.getAssignedUser().getId())) {
            User newAssignedUser = userRepository.findById(taskDto.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDto.getAssignedUserId()));
            
            // Update old user's count
            User oldUser = task.getAssignedUser();
            updateUserStatusCount(oldUser, task.getStatus(), -1);
            userRepository.save(oldUser);
            
            // Update new user's count
            updateUserStatusCount(newAssignedUser, task.getStatus(), 1);
            userRepository.save(newAssignedUser);
            
            task.setAssignedUser(newAssignedUser);
        }
        
        return taskRepository.save(task);
    }
    
    private void updateUserStatusCount(User user, TaskStatus status, int change) {
        switch (status) {
            case ASSIGNED:
                user.setAssignedTasksCount(user.getAssignedTasksCount() + change);
                break;
            case PENDING:
                user.setPendingTasksCount(user.getPendingTasksCount() + change);
                break;
            case COMPLETED:
                user.setCompletedTasksCount(user.getCompletedTasksCount() + change);
                break;
            default:
                // Do nothing for other statuses
                break;
        }
    }
    
    @Override
    @Transactional
    public void deleteTask(Long taskId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        // Check if user is authorized to delete the task
        if (!task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You are not authorized to delete this task");
        }
        
        // Update user's task counts
        User assignedUser = task.getAssignedUser();
        updateUserStatusCount(assignedUser, task.getStatus(), -1);
        userRepository.save(assignedUser);
        
        taskRepository.delete(task);
    }
    
    @Override
    @Transactional
    public Task moveTask(Long taskId, Long newParentId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        // Check if the user is authorized to move the task
        if (!task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You are not authorized to move this task");
        }
        
        // If newParentId is null, we're moving to root level
        if (newParentId == null) {
            task.setParentTask(null);
            task.setStory(null);
            return taskRepository.save(task);
        }
        
        // Check if the new parent is a Task or a Story
        try {
            Task newParentTask = taskRepository.findById(newParentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent task not found with id: " + newParentId));
            
            // Prevent cyclic dependencies
            if (isTaskDescendant(task, newParentTask)) {
                throw new IllegalArgumentException("Cannot move a task to its own subtask");
            }
            
            // Move task to new parent
            task.setParentTask(newParentTask);
            task.setStory(newParentTask.getStory());
            return taskRepository.save(task);
        } catch (ResourceNotFoundException e) {
            // If not a task, try to find a story with this ID
            Story newParentStory = storyRepository.findById(newParentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent story not found with id: " + newParentId));
            
            task.setParentTask(null);
            task.setStory(newParentStory);
            return taskRepository.save(task);
        }
    }
    
    // Helper method to check if a task is a descendant of another task
    private boolean isTaskDescendant(Task ancestor, Task potential) {
        if (potential.getParentTask() == null) {
            return false;
        }
        
        if (potential.getParentTask().getId().equals(ancestor.getId())) {
            return true;
        }
        
        return isTaskDescendant(ancestor, potential.getParentTask());
    }
}
