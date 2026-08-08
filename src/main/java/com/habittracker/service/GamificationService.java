package com.habittracker.service;

import com.habittracker.model.*;
import com.habittracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@Transactional
public class GamificationService {

    private final PlayerProfileRepository profileRepo;
    private final AchievementRepository achievementRepo;
    private final UserAchievementRepository userAchievementRepo;
    private final WeeklyBossRepository bossRepo;
    private final CompletionRepository completionRepo;

    public GamificationService(PlayerProfileRepository profileRepo,
                               AchievementRepository achievementRepo,
                               UserAchievementRepository userAchievementRepo,
                               WeeklyBossRepository bossRepo,
                               CompletionRepository completionRepo) {
        this.profileRepo = profileRepo;
        this.achievementRepo = achievementRepo;
        this.userAchievementRepo = userAchievementRepo;
        this.bossRepo = bossRepo;
        this.completionRepo = completionRepo;
    }

    public PlayerProfile getOrCreateProfile(User user) {
        return profileRepo.findByUserId(user.getId())
            .orElseGet(() -> {
                PlayerProfile profile = new PlayerProfile(user);
                return profileRepo.save(profile);
            });
    }

    public int processCompletion(User user, Habit habit, int currentStreak) {
        PlayerProfile profile = getOrCreateProfile(user);
        
        int xpGained = 10;
        xpGained += Math.min(currentStreak, 10) * 2;
        if (currentStreak == 7) xpGained += 20;

        profile.setXp(profile.getXp() + xpGained);
        profile.setTotalXpEarned(profile.getTotalXpEarned() + xpGained);

        checkLevelUp(profile);
        checkAchievements(user, profile, currentStreak);
        updateWeeklyBoss(user, xpGained);

        profileRepo.save(profile);
        return xpGained;
    }

    private void checkLevelUp(PlayerProfile profile) {
        int levelsGained = 0;
        while (profile.getXp() >= profile.getXpForNextLevel()) {
            profile.setLevel(profile.getLevel() + 1);
            levelsGained++;
        }
        if (levelsGained > 0) {
            profile.setTitle(getTitleForLevel(profile.getLevel()));
        }
    }

    private String getTitleForLevel(int level) {
        if (level >= 50) return "Leyenda";
        if (level >= 30) return "Invicto";
        if (level >= 20) return "Maestro";
        if (level >= 15) return "Élite";
        if (level >= 10) return "Guerrero";
        if (level >= 7) return "Veterano";
        if (level >= 5) return "Aprendiz";
        return "Novato";
    }

    private void checkAchievements(User user, PlayerProfile profile, int streak) {
        checkAndUnlock(user, "FIRST_BLOOD", "Primera sangre", "Completá tu primer hábito", "🩸", 50, 10);
        
        if (streak >= 3) checkAndUnlock(user, "ON_FIRE_3", "En llamas", "3 días de streak", "🔥", 30, 5);
        if (streak >= 7) checkAndUnlock(user, "ON_FIRE_7", "En llamas x7", "7 días de streak", "🔥", 100, 20);
        if (streak >= 30) checkAndUnlock(user, "CONSTANT", "Constante", "30 días de streak", "💪", 500, 100);

        if (profile.getLevel() >= 5) checkAndUnlock(user, "LEVEL_5", "Nivel 5", "Alcanzá nivel 5", "⭐", 50, 10);
        if (profile.getLevel() >= 10) checkAndUnlock(user, "LEVEL_10", "Nivel 10", "Alcanzá nivel 10", "⭐", 100, 25);
        if (profile.getLevel() >= 20) checkAndUnlock(user, "LEVEL_20", "Nivel 20", "Alcanzá nivel 20", "⭐", 200, 50);

        if (profile.getGems() >= 500) checkAndUnlock(user, "RICH", "Rico", "Acumulá 500 gems", "💎", 100, 50);
    }

    private void checkAndUnlock(User user, String code, String name, String desc, String icon, int xp, int gems) {
        if (!userAchievementRepo.existsByUserIdAndAchievementCode(user.getId(), code)) {
            Achievement achievement = achievementRepo.findByCode(code)
                .orElseGet(() -> achievementRepo.save(new Achievement(code, name, desc, icon, xp, gems)));
            userAchievementRepo.save(new UserAchievement(user, achievement));
        }
    }

    public WeeklyBoss getCurrentBoss(User user) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        
        return bossRepo.findByUserIdAndWeekStart(user.getId(), weekStart)
            .orElseGet(() -> {
                PlayerProfile profile = getOrCreateProfile(user);
                int targetXp = 100 + (profile.getLevel() * 20);
                WeeklyBoss boss = new WeeklyBoss(user, weekStart, targetXp);
                return bossRepo.save(boss);
            });
    }

    private void updateWeeklyBoss(User user, int xp) {
        WeeklyBoss boss = getCurrentBoss(user);
        if (!boss.getDefeated() && !boss.isExpired()) {
            boss.setCurrentXp(boss.getCurrentXp() + xp);
            if (boss.getCurrentXp() >= boss.getTargetXp()) {
                boss.setDefeated(true);
            }
            bossRepo.save(boss);
        }
    }

    public boolean claimBossReward(User user) {
        WeeklyBoss boss = getCurrentBoss(user);
        if (boss.getDefeated() && !boss.getRewardClaimed()) {
            PlayerProfile profile = getOrCreateProfile(user);
            profile.setGems(profile.getGems() + 50);
            profileRepo.save(profile);
            boss.setRewardClaimed(true);
            bossRepo.save(boss);
            return true;
        }
        return false;
    }

    public List<Achievement> getAllAchievements() {
        return achievementRepo.findAll();
    }

    public List<UserAchievement> getUserAchievements(Long userId) {
        return userAchievementRepo.findByUserId(userId);
    }

    public Map<String, Object> getShopItems() {
        Map<String, Object> shop = new LinkedHashMap<>();
        
        shop.put("titles", List.of(
            Map.of("name", "Aprendiz", "code", "title_aprendiz", "cost", 50, "required_level", 5, "title", "Aprendiz"),
            Map.of("name", "Guerrero", "code", "title_guerrero", "cost", 150, "required_level", 10, "title", "Guerrero"),
            Map.of("name", "Maestro", "code", "title_maestro", "cost", 500, "required_level", 20, "title", "Maestro"),
            Map.of("name", "Leyenda", "code", "title_leyenda", "cost", 2000, "required_level", 50, "title", "Leyenda")
        ));
        
        return shop;
    }

    private static final Map<String, String> TITLE_MAP = Map.of(
        "title_aprendiz", "Aprendiz",
        "title_guerrero", "Guerrero",
        "title_maestro", "Maestro",
        "title_leyenda", "Leyenda"
    );

    private static final Map<String, Integer> PRICE_MAP = Map.of(
        "title_aprendiz", 50,
        "title_guerrero", 150,
        "title_maestro", 500,
        "title_leyenda", 2000
    );

    private static final Map<String, Integer> LEVEL_MAP = Map.of(
        "title_aprendiz", 5,
        "title_guerrero", 10,
        "title_maestro", 20,
        "title_leyenda", 50
    );

    public boolean purchaseItem(User user, String type, String code) {
        PlayerProfile profile = getOrCreateProfile(user);
        
        Integer cost = PRICE_MAP.get(code);
        if (cost == null || profile.getGems() < cost) {
            return false;
        }
        
        Integer requiredLevel = LEVEL_MAP.get(code);
        if (requiredLevel != null && profile.getLevel() < requiredLevel) {
            return false;
        }
        
        profile.setGems(profile.getGems() - cost);
        
        String title = TITLE_MAP.get(code);
        if (title != null) {
            profile.setTitle(title);
        }
        
        profileRepo.save(profile);
        return true;
    }
}
