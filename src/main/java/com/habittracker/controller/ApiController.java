package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.service.HabitService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api")
public class ApiController {

    private final HabitService habitService;
    private final UserService userService;

    public ApiController(HabitService habitService, UserService userService) {
        this.habitService = habitService;
        this.userService = userService;
    }

    @PostMapping("/habits/{id}/complete")
    public String completeHabit(@PathVariable Long id, 
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        habitService.toggleCompletion(id, user);
        
        Habit habit = habitService.getHabitById(id);
        boolean isCompleted = habitService.isCompletedToday(id);
        int streak = habitService.getCurrentStreak(id);
        
        model.addAttribute("habit", habit);
        model.addAttribute("isCompleted", isCompleted);
        model.addAttribute("streak", streak);
        
        return "fragments/habit-row :: habitRow";
    }
}
