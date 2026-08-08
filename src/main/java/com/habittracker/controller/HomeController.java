package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.model.WeeklyBoss;
import com.habittracker.service.GamificationService;
import com.habittracker.service.HabitService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final HabitService habitService;
    private final UserService userService;
    private final GamificationService gamificationService;

    public HomeController(HabitService habitService, UserService userService, GamificationService gamificationService) {
        this.habitService = habitService;
        this.userService = userService;
        this.gamificationService = gamificationService;
    }

    @GetMapping({"/", "/home"})
    public String home(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        var profile = gamificationService.getOrCreateProfile(user);
        var habits = habitService.getUserHabits(user.getId());
        WeeklyBoss boss = gamificationService.getCurrentBoss(user);

        int completedToday = 0;
        List<Map<String, Object>> habitDataList = new ArrayList<>();

        for (Habit habit : habits) {
            boolean isCompleted = habitService.isCompletedToday(habit.getId());
            int streak = habitService.getCurrentStreak(habit.getId());
            if (isCompleted) {
                completedToday++;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("habit", habit);
            data.put("isCompleted", isCompleted);
            data.put("streak", streak);
            habitDataList.add(data);
        }

        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("totalHabits", habits.size());
        model.addAttribute("completedToday", completedToday);
        model.addAttribute("habitDataList", habitDataList);
        model.addAttribute("boss", boss);

        return "home";
    }

    /**
     * Record used to pass per-habit data to the home template.
     */
    public record HabitData(Habit habit, boolean isCompleted, int streak) {}
}
