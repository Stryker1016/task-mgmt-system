package com.taskmanagement.system.dto;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class StoryDto {
    
    private Long id;
    
    @NotBlank(message = "Title cannot be blank")
    private String title;
    
    private String description;
    
    @NotNull(message = "Deadline cannot be null")
    private LocalDateTime deadline;
    
    private List<Long> taskIds;
}
