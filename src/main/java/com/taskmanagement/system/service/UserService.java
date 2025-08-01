package com.taskmanagement.system.service;

import com.taskmanagement.system.dto.UserRegistrationDto;
import com.taskmanagement.system.dto.UserWorkloadDto;
import com.taskmanagement.system.model.User;

public interface UserService {
    
    User registerUser(UserRegistrationDto registrationDto);
    
    User findByUsername(String username);
    
    User findById(Long id);
    
    UserWorkloadDto getUserWorkload(Long userId);
}
