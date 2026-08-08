package com.habittracker.repository;

import com.habittracker.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    
    List<Habit> findByUserIdAndActiveTrue(Long userId);
    
    @Query("SELECT h FROM Habit h WHERE h.user.id = :userId AND h.active = true ORDER BY h.createdAt DESC")
    List<Habit> findActiveHabitsByUserId(@Param("userId") Long userId);
}
