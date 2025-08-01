package com.taskmanagement.system.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.system.dto.UserRegistrationDto;
import com.taskmanagement.system.dto.UserWorkloadDto;
import com.taskmanagement.system.exception.ResourceNotFoundException;
import com.taskmanagement.system.exception.UserAlreadyExistsException;
import com.taskmanagement.system.model.TaskStatus;
import com.taskmanagement.system.model.User;
import com.taskmanagement.system.repository.TaskRepository;
import com.taskmanagement.system.repository.UserRepository;
import com.taskmanagement.system.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public User registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new UserAlreadyExistsException("Username is already taken!");
        }
        
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new UserAlreadyExistsException("Email is already in use!");
        }
        
        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        
        return userRepository.save(user);
    }
    
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }
    
    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserWorkloadDto getUserWorkload(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        Map<String, Integer> taskCounts = new HashMap<>();
        
        int assignedCount = Optional.ofNullable(
                taskRepository.countTasksByUserIdAndStatus(userId, TaskStatus.ASSIGNED)).orElse(0);
        int pendingCount = Optional.ofNullable(
                taskRepository.countTasksByUserIdAndStatus(userId, TaskStatus.PENDING)).orElse(0);
        int inProgressCount = Optional.ofNullable(
                taskRepository.countTasksByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS)).orElse(0);
        int completedCount = Optional.ofNullable(
                taskRepository.countTasksByUserIdAndStatus(userId, TaskStatus.COMPLETED)).orElse(0);
        
        taskCounts.put("ASSIGNED", assignedCount);
        taskCounts.put("PENDING", pendingCount);
        taskCounts.put("IN_PROGRESS", inProgressCount);
        taskCounts.put("COMPLETED", completedCount);
        
        int totalCount = assignedCount + pendingCount + inProgressCount + completedCount;
        
        UserWorkloadDto workloadDto = new UserWorkloadDto();
        workloadDto.setUserId(userId);
        workloadDto.setUsername(user.getUsername());
        workloadDto.setTaskCounts(taskCounts);
        workloadDto.setTotalTasksCount(totalCount);
        
        return workloadDto;
    }
}
