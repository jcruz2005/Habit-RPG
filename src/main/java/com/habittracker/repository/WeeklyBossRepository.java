package com.habittracker.repository;

import com.habittracker.model.WeeklyBoss;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface WeeklyBossRepository extends JpaRepository<WeeklyBoss, Long> {
    Optional<WeeklyBoss> findByUserIdAndWeekStart(Long userId, LocalDate weekStart);
}
