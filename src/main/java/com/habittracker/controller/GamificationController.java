package com.habittracker.controller;

import com.habittracker.model.*;
import com.habittracker.service.GamificationService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class GamificationController {

    private final GamificationService gamificationService;
    private final UserService userService;

    public GamificationController(GamificationService gamificationService, UserService userService) {
        this.gamificationService = gamificationService;
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        PlayerProfile profile = gamificationService.getOrCreateProfile(user);
        WeeklyBoss boss = gamificationService.getCurrentBoss(user);
        
        model.addAttribute("profile", profile);
        model.addAttribute("boss", boss);
        model.addAttribute("user", user);
        return "gamification/profile";
    }

    @GetMapping("/achievements")
    public String achievements(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        PlayerProfile profile = gamificationService.getOrCreateProfile(user);
        
        model.addAttribute("allAchievements", gamificationService.getAllAchievements());
        model.addAttribute("userAchievements", gamificationService.getUserAchievements(user.getId()));
        model.addAttribute("profile", profile);
        return "gamification/achievements";
    }

    @GetMapping("/boss")
    public String boss(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        PlayerProfile profile = gamificationService.getOrCreateProfile(user);
        WeeklyBoss boss = gamificationService.getCurrentBoss(user);
        
        model.addAttribute("profile", profile);
        model.addAttribute("boss", boss);
        return "gamification/boss";
    }

    @PostMapping("/boss/claim")
    @ResponseBody
    public java.util.Map<String, Object> claimBossReward(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        boolean claimed = gamificationService.claimBossReward(user);
        return java.util.Map.of("success", claimed);
    }

    @GetMapping("/shop")
    public String shop(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        PlayerProfile profile = gamificationService.getOrCreateProfile(user);
        
        model.addAttribute("profile", profile);
        model.addAttribute("shopItems", gamificationService.getShopItems());
        return "gamification/shop";
    }

    @PostMapping("/shop/buy")
    public String buyItem(@RequestParam String type,
                         @RequestParam String code,
                         @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        gamificationService.purchaseItem(user, type, code);
        return "redirect:/shop";
    }
}
