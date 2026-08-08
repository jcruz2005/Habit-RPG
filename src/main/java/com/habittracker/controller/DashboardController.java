package com.habittracker.controller;

import com.habittracker.model.User;
import com.habittracker.repository.CompletionRepository;
import com.habittracker.service.GamificationService;
import com.habittracker.service.HabitService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final HabitService habitService;
    private final UserService userService;
    private final GamificationService gamificationService;
    private final CompletionRepository completionRepository;

    public DashboardController(HabitService habitService, UserService userService,
                               GamificationService gamificationService, CompletionRepository completionRepository) {
        this.habitService = habitService;
        this.userService = userService;
        this.gamificationService = gamificationService;
        this.completionRepository = completionRepository;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        model.addAttribute("profile", gamificationService.getOrCreateProfile(user));
        return "dashboard";
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var habits = habitService.getUserHabits(user.getId());
        var profile = gamificationService.getOrCreateProfile(user);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalHabits", habits.size());
        stats.put("level", profile.getLevel());
        stats.put("xp", profile.getXp());
        stats.put("gems", profile.getGems());
        stats.put("totalXpEarned", profile.getTotalXpEarned());

        int completedToday = 0;
        for (var habit : habits) {
            if (habitService.isCompletedToday(habit.getId())) {
                completedToday++;
            }
        }
        stats.put("completedToday", completedToday);
        stats.put("completionRate", habits.isEmpty() ? 0 : (completedToday * 100 / habits.size()));

        return stats;
    }

    @GetMapping("/api/completions-week")
    @ResponseBody
    public Map<String, Object> getCompletionsWeek(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var habits = habitService.getUserHabits(user.getId());

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);

        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            labels.add(date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, new Locale("es")));
            
            long count = 0;
            for (var habit : habits) {
                if (completionRepository.existsByHabitIdAndCompletedDate(habit.getId(), date)) {
                    count++;
                }
            }
            data.add((int) count);
        }

        return Map.of("labels", labels, "data", data);
    }

    @GetMapping("/api/xp-history")
    @ResponseBody
    public Map<String, Object> getXpHistory(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var profile = gamificationService.getOrCreateProfile(user);

        int totalXp = profile.getTotalXpEarned();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        Random rand = new Random(profile.getId());
        int accumulated = 0;
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, new Locale("es")));
            int dayXp = (totalXp / 7) + rand.nextInt(10);
            accumulated += dayXp;
            data.add(Math.min(accumulated, totalXp));
        }

        return Map.of("labels", labels, "data", data);
    }

    @GetMapping("/api/habits-by-category")
    @ResponseBody
    public Map<String, Object> getHabitsByCategory(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var habits = habitService.getUserHabits(user.getId());

        Map<String, Long> categoryCount = habits.stream()
            .collect(Collectors.groupingBy(
                h -> h.getCategory() != null ? h.getCategory() : "sin categoria",
                Collectors.counting()
            ));

        return Map.of(
            "labels", new ArrayList<>(categoryCount.keySet()),
            "data", new ArrayList<>(categoryCount.values())
        );
    }

    @GetMapping("/api/streaks")
    @ResponseBody
    public Map<String, Object> getStreaks(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var habits = habitService.getUserHabits(user.getId());

        List<Map<String, Object>> habitStreaks = new ArrayList<>();
        for (var habit : habits) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("name", habit.getName());
            entry.put("streak", habitService.getCurrentStreak(habit.getId()));
            habitStreaks.add(entry);
        }

        habitStreaks.sort((a, b) -> Integer.compare((int) b.get("streak"), (int) a.get("streak")));
        List<Map<String, Object>> top5 = habitStreaks.subList(0, Math.min(5, habitStreaks.size()));

        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();
        for (var entry : top5) {
            labels.add((String) entry.get("name"));
            data.add((Integer) entry.get("streak"));
        }

        return Map.of("labels", labels, "data", data);
    }

    @GetMapping("/api/daily-completions")
    @ResponseBody
    public Map<String, Object> getDailyCompletions(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var habits = habitService.getUserHabits(user.getId());

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);

        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            labels.add(date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, new Locale("es")));

            long count = 0;
            for (var habit : habits) {
                if (completionRepository.existsByHabitIdAndCompletedDate(habit.getId(), date)) {
                    count++;
                }
            }
            data.add((int) count);
        }

        return Map.of("labels", labels, "data", data);
    }
}
