package com.taskmanagement.system.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserWorkloadDto {
    
    private Long userId;
    private String username;
    private Map<String, Integer> taskCounts;
    private Integer totalTasksCount;
}
