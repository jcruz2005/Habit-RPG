package com.habittracker.repository;

import com.habittracker.model.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUserId(Long userId);
    Optional<UserAchievement> findByUserIdAndAchievementCode(Long userId, String code);
    boolean existsByUserIdAndAchievementCode(Long userId, String code);
}
