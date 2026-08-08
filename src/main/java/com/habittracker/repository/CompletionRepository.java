package com.habittracker.repository;

import com.habittracker.model.Completion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompletionRepository extends JpaRepository<Completion, Long> {
    
    List<Completion> findByHabitIdAndCompletedDateBetween(
        Long habitId, LocalDate start, LocalDate end);
    
    Optional<Completion> findByHabitIdAndCompletedDate(Long habitId, LocalDate date);
    
    boolean existsByHabitIdAndCompletedDate(Long habitId, LocalDate date);
    
    @Query(value = """
        SELECT COUNT(*) FROM completions 
        WHERE habit_id = :habitId 
        AND completed_date >= :startDate
        """, nativeQuery = true)
    long countCompletionsSince(@Param("habitId") Long habitId, 
                               @Param("startDate") LocalDate startDate);
}
