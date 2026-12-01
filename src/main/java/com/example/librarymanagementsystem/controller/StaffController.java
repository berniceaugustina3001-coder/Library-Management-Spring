package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Staff;
import com.example.librarymanagementsystem.repository.StaffRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffController(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("staffList", staffRepository.findByRoleIn(List.of("ADMIN", "LIBRARIAN")));
        return "staff";
    }

    @PostMapping
    public String add(@RequestParam String username,
                      @RequestParam String password,
                      @RequestParam String role,
                      RedirectAttributes redirect) {
        String name = username.trim();
        if (name.isEmpty() || password.length() < 8 || password.length() > 72) {
            redirect.addFlashAttribute("error", "Enter a username and a password of 8 to 72 characters.");
        } else if (!role.equals("ADMIN") && !role.equals("LIBRARIAN")) {
            redirect.addFlashAttribute("error", "Choose a valid role.");
        } else if (staffRepository.existsByUsernameIgnoreCase(name)) {
            redirect.addFlashAttribute("error", "That username is already taken.");
        } else {
            staffRepository.save(new Staff(name, passwordEncoder.encode(password), role));
            redirect.addFlashAttribute("message", "Added " + name + ".");
        }
        return "redirect:/staff";
    }

    @PostMapping("/{id}/reset-password")
    public String resetPassword(@PathVariable Long id,
                                @RequestParam String password,
                                RedirectAttributes redirect) {
        Staff staff = staffRepository.findById(id).orElseThrow();
        if (staff.getRole().equals("MEMBER")) {
            redirect.addFlashAttribute("error", "Manage readers from the Members page.");
        } else if (password.length() < 8 || password.length() > 72) {
            redirect.addFlashAttribute("error", "The new password needs 8 to 72 characters.");
        } else {
            staff.setPasswordHash(passwordEncoder.encode(password));
            staffRepository.save(staff);
            redirect.addFlashAttribute("message", "Password updated for " + staff.getUsername() + ".");
        }
        return "redirect:/staff";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Authentication authentication,
                         RedirectAttributes redirect) {
        Staff staff = staffRepository.findById(id).orElseThrow();
        if (staff.getRole().equals("MEMBER")) {
            redirect.addFlashAttribute("error", "Manage readers from the Members page.");
        } else if (staff.getUsername().equals(authentication.getName())) {
            redirect.addFlashAttribute("error", "You can't remove your own account.");
        } else {
            staffRepository.delete(staff);
            redirect.addFlashAttribute("message", "Removed " + staff.getUsername() + ".");
        }
        return "redirect:/staff";
    }
}