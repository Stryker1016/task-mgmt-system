package com.taskmanagement.system.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class TaskDto {
    
    private Long id;
    
    @NotBlank(message = "Title cannot be blank")
    private String title;
    
    private String description;
    
    @NotNull(message = "Deadline cannot be null")
    private LocalDateTime deadline;
    
    private String status;
    
    private Long assignedUserId;
    
    private Long parentTaskId;
    
    private Long storyId;
}
