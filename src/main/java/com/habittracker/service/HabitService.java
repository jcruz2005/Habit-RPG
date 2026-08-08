package com.habittracker.service;

import com.habittracker.model.Completion;
import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.repository.CompletionRepository;
import com.habittracker.repository.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class HabitService {

    private final HabitRepository habitRepository;
    private final CompletionRepository completionRepository;
    private final GamificationService gamificationService;

    public HabitService(HabitRepository habitRepository, CompletionRepository completionRepository,
                       GamificationService gamificationService) {
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
        this.gamificationService = gamificationService;
    }

    public List<Habit> getUserHabits(Long userId) {
        return habitRepository.findActiveHabitsByUserId(userId);
    }

    public Habit createHabit(String name, String description, String category, User user) {
        Habit habit = new Habit(name, description, category, user);
        return habitRepository.save(habit);
    }

    public Habit updateHabit(Long id, String name, String description, String category) {
        Habit habit = habitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Habit not found"));
        
        habit.setName(name);
        habit.setDescription(description);
        habit.setCategory(category);
        
        return habitRepository.save(habit);
    }

    public void deleteHabit(Long id) {
        Habit habit = habitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Habit not found"));
        
        habit.setActive(false);
        habitRepository.save(habit);
    }

    public Habit getHabitById(Long id) {
        return habitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Habit not found"));
    }

    public boolean isCompletedToday(Long habitId) {
        return completionRepository.existsByHabitIdAndCompletedDate(habitId, LocalDate.now());
    }

    public int getCurrentStreak(Long habitId) {
        LocalDate today = LocalDate.now();
        int streak = 0;
        LocalDate checkDate = today;

        boolean completedToday = completionRepository.existsByHabitIdAndCompletedDate(habitId, today);

        if (!completedToday) {
            checkDate = today.minusDays(1);
        }

        while (completionRepository.existsByHabitIdAndCompletedDate(habitId, checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }

        return streak;
    }

    public Completion toggleCompletion(Long habitId, User user) {
        Habit habit = getHabitById(habitId);
        LocalDate today = LocalDate.now();

        if (completionRepository.existsByHabitIdAndCompletedDate(habitId, today)) {
            completionRepository.findByHabitIdAndCompletedDate(habitId, today)
                .ifPresent(completionRepository::delete);
            return null;
        } else {
            Completion completion = new Completion(habit, today);
            completionRepository.save(completion);
            
            int currentStreak = getCurrentStreak(habitId);
            gamificationService.processCompletion(user, habit, currentStreak);
            
            return completion;
        }
    }
}
