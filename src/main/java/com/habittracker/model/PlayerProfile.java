package com.habittracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "player_profiles")
public class PlayerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Integer level = 1;

    @Column(nullable = false)
    private Integer xp = 0;

    @Column(nullable = false)
    private Integer gems = 100;

    private String title = "Novato";

    @Column(nullable = false)
    private Integer totalXpEarned = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public PlayerProfile() {}

    public PlayerProfile(User user) {
        this.user = user;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public Integer getXp() { return xp; }
    public void setXp(Integer xp) { this.xp = xp; }
    public Integer getGems() { return gems; }
    public void setGems(Integer gems) { this.gems = gems; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getTotalXpEarned() { return totalXpEarned; }
    public void setTotalXpEarned(Integer totalXpEarned) { this.totalXpEarned = totalXpEarned; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public int getXpForNextLevel() {
        return (int) (100 * Math.pow(1.5, level - 1));
    }

    public int getXpProgress() {
        int xpForCurrentLevel = (int) (100 * Math.pow(1.5, level - 2));
        if (level == 1) xpForCurrentLevel = 0;
        return xp - xpForCurrentLevel;
    }

    public double getXpPercentage() {
        int needed = getXpForNextLevel() - (int) (100 * Math.pow(1.5, level - 2));
        if (level == 1) needed = getXpForNextLevel();
        return Math.min(100.0, (getXpProgress() * 100.0) / needed);
    }
}
