package com.taskmanagement.system.controller;

import java.util.List;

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

import com.taskmanagement.system.dto.StoryDto;
import com.taskmanagement.system.model.Story;
import com.taskmanagement.system.model.User;
import com.taskmanagement.system.security.UserDetailsImpl;
import com.taskmanagement.system.service.StoryService;
import com.taskmanagement.system.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stories")
@RequiredArgsConstructor
public class StoryController {
    
    private final StoryService storyService;
    private final UserService userService;
    
    @PostMapping
    public ResponseEntity<Story> createStory(@Valid @RequestBody StoryDto storyDto,
                                             @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Story createdStory = storyService.createStory(storyDto, currentUser);
        return new ResponseEntity<>(createdStory, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<Story>> getAllStories() {
        List<Story> stories = storyService.getAllStories();
        return ResponseEntity.ok(stories);
    }
    
    @GetMapping("/{storyId}")
    public ResponseEntity<Story> getStoryById(@PathVariable Long storyId) {
        Story story = storyService.getStoryById(storyId);
        return ResponseEntity.ok(story);
    }
    
    @PutMapping("/{storyId}")
    public ResponseEntity<Story> updateStory(@PathVariable Long storyId,
                                             @Valid @RequestBody StoryDto storyDto,
                                             @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        Story updatedStory = storyService.updateStory(storyId, storyDto, currentUser);
        return ResponseEntity.ok(updatedStory);
    }
    
    @DeleteMapping("/{storyId}")
    public ResponseEntity<Void> deleteStory(@PathVariable Long storyId,
                                            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        storyService.deleteStory(storyId, currentUser);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{storyId}/tasks/{taskId}")
    public ResponseEntity<Void> addTaskToStory(@PathVariable Long storyId,
                                               @PathVariable Long taskId,
                                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        storyService.addTaskToStory(storyId, taskId, currentUser);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{storyId}/tasks/{taskId}")
    public ResponseEntity<Void> removeTaskFromStory(@PathVariable Long storyId,
                                                    @PathVariable Long taskId,
                                                    @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userService.findById(userDetails.getId());
        storyService.removeTaskFromStory(storyId, taskId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
