package com.example.librarymanagementsystem.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccessController {

    @GetMapping("/denied")
    public String denied(Authentication authentication, Model model) {
        boolean member = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER"));
        model.addAttribute("homeUrl", member ? "/my" : "/");
        return "denied";
    }
}