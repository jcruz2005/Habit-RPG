package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.service.GamificationService;
import com.habittracker.service.HabitService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/habits")
public class HabitController {

    private final HabitService habitService;
    private final UserService userService;
    private final GamificationService gamificationService;

    public HabitController(HabitService habitService, UserService userService,
                           GamificationService gamificationService) {
        this.habitService = habitService;
        this.userService = userService;
        this.gamificationService = gamificationService;
    }

    @GetMapping
    public String listHabits(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        List<Habit> habits = habitService.getUserHabits(user.getId());
        
        List<Map<String, Object>> habitDataList = new ArrayList<>();
        for (Habit habit : habits) {
            Map<String, Object> data = new HashMap<>();
            data.put("habit", habit);
            data.put("isCompleted", habitService.isCompletedToday(habit.getId()));
            data.put("streak", habitService.getCurrentStreak(habit.getId()));
            habitDataList.add(data);
        }
        
        model.addAttribute("habitDataList", habitDataList);
        model.addAttribute("profile", gamificationService.getOrCreateProfile(user));
        model.addAttribute("returnTo", "habits");
        return "habits/index";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(defaultValue = "habits") String from, Model model) {
        model.addAttribute("habit", new Habit());
        model.addAttribute("returnTo", from);
        return "habits/form";
    }

    @PostMapping
    public String createHabit(@ModelAttribute Habit habit,
                             @RequestParam(defaultValue = "habits") String from,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        habitService.createHabit(
            habit.getName(),
            habit.getDescription(),
            habit.getCategory(),
            user
        );
        return "redirect:/" + sanitizeReturnTo(from);
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, 
                              @RequestParam(defaultValue = "habits") String from,
                              Model model) {
        model.addAttribute("habit", habitService.getHabitById(id));
        model.addAttribute("returnTo", from);
        return "habits/form";
    }

    @PostMapping("/{id}")
    public String updateHabit(@PathVariable Long id, 
                             @ModelAttribute Habit habit,
                             @RequestParam(defaultValue = "habits") String from) {
        habitService.updateHabit(id, habit.getName(), habit.getDescription(), habit.getCategory());
        return "redirect:/" + sanitizeReturnTo(from);
    }

    @DeleteMapping("/{id}")
    public String deleteHabit(@PathVariable Long id,
                             @RequestParam(defaultValue = "habits") String from) {
        habitService.deleteHabit(id);
        return "redirect:/" + sanitizeReturnTo(from);
    }

    private String sanitizeReturnTo(String from) {
        if (from == null || from.isBlank()) return "habits";
        String sanitized = from.replaceAll("[^a-zA-Z0-9/-]", "");
        if (sanitized.startsWith("/")) sanitized = sanitized.substring(1);
        return sanitized.isEmpty() ? "habits" : sanitized;
    }
}
