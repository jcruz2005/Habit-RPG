package com.habittracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private String category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Completion> completions = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Constructores
    public Habit() {}

    public Habit(String name, String description, String category, User user) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.user = user;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Completion> getCompletions() { return completions; }

    // Métodos helper
    public boolean isCompletedToday() {
        return completions.stream()
            .anyMatch(c -> c.getCompletedDate().equals(java.time.LocalDate.now()));
    }

    public int getCurrentStreak() {
        java.time.LocalDate today = java.time.LocalDate.now();
        int streak = 0;
        java.time.LocalDate checkDate = isCompletedToday() ? today : today.minusDays(1);

        boolean found = true;
        while (found) {
            final java.time.LocalDate dateToCheck = checkDate;
            found = completions.stream()
                .anyMatch(c -> c.getCompletedDate().equals(dateToCheck));
            if (found) {
                streak++;
                checkDate = checkDate.minusDays(1);
            }
        }

        return streak;
    }
}
