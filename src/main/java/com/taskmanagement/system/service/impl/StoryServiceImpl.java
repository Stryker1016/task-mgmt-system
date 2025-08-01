package com.taskmanagement.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.system.dto.StoryDto;
import com.taskmanagement.system.exception.ResourceNotFoundException;
import com.taskmanagement.system.exception.UnauthorizedAccessException;
import com.taskmanagement.system.model.Story;
import com.taskmanagement.system.model.Task;
import com.taskmanagement.system.model.User;
import com.taskmanagement.system.repository.StoryRepository;
import com.taskmanagement.system.repository.TaskRepository;
import com.taskmanagement.system.service.StoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StoryServiceImpl implements StoryService {
    
    private final StoryRepository storyRepository;
    private final TaskRepository taskRepository;
    
    @Override
    @Transactional
    public Story createStory(StoryDto storyDto, User currentUser) {
        Story story = new Story();
        story.setTitle(storyDto.getTitle());
        story.setDescription(storyDto.getDescription());
        story.setDeadline(storyDto.getDeadline());
        
        Story savedStory = storyRepository.save(story);
        
        if (storyDto.getTaskIds() != null && !storyDto.getTaskIds().isEmpty()) {
            List<Task> tasks = new ArrayList<>();
            
            for (Long taskId : storyDto.getTaskIds()) {
                Task task = taskRepository.findById(taskId)
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
                
                // Only add task if current user is the assigned user
                if (task.getAssignedUser().getId().equals(currentUser.getId())) {
                    task.setStory(savedStory);
                    task.setParentTask(null); // Remove from any parent task
                    tasks.add(task);
                } else {
                    throw new UnauthorizedAccessException("You are not authorized to add task with id: " + taskId + " to this story");
                }
            }
            
            taskRepository.saveAll(tasks);
        }
        
        return savedStory;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Story> getAllStories() {
        return storyRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Story getStoryById(Long storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));
    }
    
    @Override
    @Transactional
    public Story updateStory(Long storyId, StoryDto storyDto, User currentUser) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));
        
        // The story itself doesn't have an owner, but we should check if the tasks belong to the current user
        if (!isUserAuthorizedForStory(story, currentUser)) {
            throw new UnauthorizedAccessException("You are not authorized to update this story");
        }
        
        story.setTitle(storyDto.getTitle() != null ? storyDto.getTitle() : story.getTitle());
        story.setDescription(storyDto.getDescription() != null ? storyDto.getDescription() : story.getDescription());
        story.setDeadline(storyDto.getDeadline() != null ? storyDto.getDeadline() : story.getDeadline());
        
        return storyRepository.save(story);
    }
    
    @Override
    @Transactional
    public void deleteStory(Long storyId, User currentUser) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));
        
        if (!isUserAuthorizedForStory(story, currentUser)) {
            throw new UnauthorizedAccessException("You are not authorized to delete this story");
        }
        
        // Remove the story reference from all tasks
        for (Task task : story.getTasks()) {
            task.setStory(null);
            taskRepository.save(task);
        }
        
        storyRepository.delete(story);
    }
    
    @Override
    @Transactional
    public void addTaskToStory(Long storyId, Long taskId, User currentUser) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        if (!task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You are not authorized to add this task to a story");
        }
        
        task.setStory(story);
        taskRepository.save(task);
    }
    
    @Override
    @Transactional
    public void removeTaskFromStory(Long storyId, Long taskId, User currentUser) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        if (!task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You are not authorized to remove this task from a story");
        }
        
        if (!task.getStory().getId().equals(storyId)) {
            throw new IllegalArgumentException("Task does not belong to this story");
        }
        
        task.setStory(null);
        taskRepository.save(task);
    }
    
    private boolean isUserAuthorizedForStory(Story story, User user) {
        // A user is authorized to modify a story if they own at least one task in the story
        for (Task task : story.getTasks()) {
            if (task.getAssignedUser().getId().equals(user.getId())) {
                return true;
            }
        }
        
        // If the story has no tasks, allow any user to modify it
        return story.getTasks().isEmpty();
    }
}
