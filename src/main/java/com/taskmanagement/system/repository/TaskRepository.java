package com.taskmanagement.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taskmanagement.system.model.Task;
import com.taskmanagement.system.model.TaskStatus;
import com.taskmanagement.system.model.User;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByAssignedUser(User user);
    
    List<Task> findByAssignedUserAndStatus(User user, TaskStatus status);
    
    @Query("SELECT t FROM Task t WHERE t.assignedUser.id = :userId AND t.parentTask IS NULL AND t.story IS NULL")
    List<Task> findRootTasksByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedUser.id = :userId AND t.status = :status")
    Integer countTasksByUserIdAndStatus(@Param("userId") Long userId, @Param("status") TaskStatus status);
    
    Optional<Task> findByIdAndAssignedUser(Long id, User user);
}
