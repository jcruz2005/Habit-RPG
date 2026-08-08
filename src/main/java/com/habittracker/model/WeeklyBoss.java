package com.habittracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "weekly_bosses")
public class WeeklyBoss {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Column(name = "target_xp", nullable = false)
    private Integer targetXp;

    @Column(name = "current_xp", nullable = false)
    private Integer currentXp = 0;

    @Column(nullable = false)
    private Boolean defeated = false;

    @Column(name = "reward_claimed", nullable = false)
    private Boolean rewardClaimed = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public WeeklyBoss() {}

    public WeeklyBoss(User user, LocalDate weekStart, Integer targetXp) {
        this.user = user;
        this.weekStart = weekStart;
        this.targetXp = targetXp;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getWeekStart() { return weekStart; }
    public Integer getTargetXp() { return targetXp; }
    public Integer getCurrentXp() { return currentXp; }
    public void setCurrentXp(Integer currentXp) { this.currentXp = currentXp; }
    public Boolean getDefeated() { return defeated; }
    public void setDefeated(Boolean defeated) { this.defeated = defeated; }
    public Boolean getRewardClaimed() { return rewardClaimed; }
    public void setRewardClaimed(Boolean rewardClaimed) { this.rewardClaimed = rewardClaimed; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public double getProgressPercentage() {
        return Math.min(100.0, (currentXp * 100.0) / targetXp);
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(weekStart.plusDays(6));
    }
}
