package com.taskmanagement.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponseDto {
    
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    
    public JwtResponseDto(String token, Long id, String username, String email) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
    }
}
