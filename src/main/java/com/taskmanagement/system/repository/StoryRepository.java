package com.taskmanagement.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taskmanagement.system.model.Story;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long> {
    
    @Query("SELECT s FROM Story s JOIN s.tasks t WHERE t.assignedUser.id = :userId GROUP BY s")
    List<Story> findStoriesWithTasksAssignedToUser(@Param("userId") Long userId);
}
