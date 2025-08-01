package com.taskmanagement.system.service;

import java.util.List;

import com.taskmanagement.system.dto.StoryDto;
import com.taskmanagement.system.model.Story;
import com.taskmanagement.system.model.User;

public interface StoryService {
    
    Story createStory(StoryDto storyDto, User currentUser);
    
    List<Story> getAllStories();
    
    Story getStoryById(Long storyId);
    
    Story updateStory(Long storyId, StoryDto storyDto, User currentUser);
    
    void deleteStory(Long storyId, User currentUser);
    
    void addTaskToStory(Long storyId, Long taskId, User currentUser);
    
    void removeTaskFromStory(Long storyId, Long taskId, User currentUser);
}
