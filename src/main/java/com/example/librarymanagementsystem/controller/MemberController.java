package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Member;
import com.example.librarymanagementsystem.model.Staff;
import com.example.librarymanagementsystem.repository.LoanRepository;
import com.example.librarymanagementsystem.repository.MemberRepository;
import com.example.librarymanagementsystem.repository.StaffRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MemberController {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberController(MemberRepository memberRepository,
                            LoanRepository loanRepository,
                            StaffRepository staffRepository,
                            PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/members")
    public String listMembers(@RequestParam(required = false) Long edit,
                              @RequestParam(required = false) Long login,
                              Model model) {
        List<Member> members = memberRepository.findAll();

        Map<Long, Long> loanCounts = new HashMap<>();
        for (Member m : members) {
            loanCounts.put(m.getId(), loanRepository.countByMemberIdAndReturnDateIsNull(m.getId()));
        }

        Map<Long, String> logins = new HashMap<>();
        for (Staff account : staffRepository.findByRole("MEMBER")) {
            if (account.getMember() != null) {
                logins.put(account.getMember().getId(), account.getUsername());
            }
        }

        model.addAttribute("members", members);
        model.addAttribute("loanCounts", loanCounts);
        model.addAttribute("logins", logins);
        model.addAttribute("newMember", new Member());
        if (edit != null) {
            memberRepository.findById(edit).ifPresent(m -> model.addAttribute("editMember", m));
        }
        if (login != null) {
            memberRepository.findById(login).ifPresent(m -> {
                model.addAttribute("loginMember", m);
                model.addAttribute("loginUsername", logins.get(m.getId()));
            });
        }
        return "members";
    }

    @PostMapping("/members")
    public String addMember(@ModelAttribute("newMember") Member member) {
        memberRepository.save(member);
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/edit")
    public String updateMember(@PathVariable Long id, @ModelAttribute("editMember") Member form) {
        Member member = memberRepository.findById(id).orElseThrow();
        member.setName(form.getName());
        member.setEmail(form.getEmail());
        memberRepository.save(member);
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/login")
    public String createLogin(@PathVariable Long id,
                              @RequestParam String username,
                              @RequestParam String password,
                              RedirectAttributes redirect) {
        Member member = memberRepository.findById(id).orElseThrow();
        String name = username.trim().toLowerCase();

        if (!name.matches("[a-z0-9._-]{3,30}")) {
            redirect.addFlashAttribute("error",
                    "The username needs 3 to 30 characters: letters, numbers, dot, dash or underscore.");
            return "redirect:/members?login=" + id;
        }
        if (password.length() < 8 || password.length() > 72) {
            redirect.addFlashAttribute("error", "The password needs 8 to 72 characters.");
            return "redirect:/members?login=" + id;
        }
        if (staffRepository.findByMemberId(id).isPresent()) {
            redirect.addFlashAttribute("error", "This member already has a login.");
            return "redirect:/members";
        }
        if (staffRepository.existsByUsernameIgnoreCase(name)) {
            redirect.addFlashAttribute("error", "That username is already taken.");
            return "redirect:/members?login=" + id;
        }

        Staff account = new Staff(name, passwordEncoder.encode(password), "MEMBER");
        account.setMember(member);
        account.setMustChangePassword(true);
        staffRepository.save(account);
        redirect.addFlashAttribute("message",
                "Login created for " + member.getName() + ". Give them the username and the temporary password.");
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/login/reset")
    public String resetLogin(@PathVariable Long id,
                             @RequestParam String password,
                             RedirectAttributes redirect) {
        Staff account = staffRepository.findByMemberId(id).orElse(null);
        if (account == null) {
            redirect.addFlashAttribute("error", "This member has no login.");
            return "redirect:/members";
        }
        if (password.length() < 8 || password.length() > 72) {
            redirect.addFlashAttribute("error", "The password needs 8 to 72 characters.");
            return "redirect:/members?login=" + id;
        }
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setMustChangePassword(true);
        staffRepository.save(account);
        redirect.addFlashAttribute("message", "Password reset for " + account.getUsername() + ".");
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/login/delete")
    public String removeLogin(@PathVariable Long id, RedirectAttributes redirect) {
        staffRepository.findByMemberId(id).ifPresent(staffRepository::delete);
        redirect.addFlashAttribute("message", "Login removed.");
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/delete")
    @Transactional
    public String deleteMember(@PathVariable Long id, RedirectAttributes redirect) {
        if (loanRepository.existsByMemberId(id)) {
            redirect.addFlashAttribute("error", "This member has loan records and can't be deleted.");
        } else {
            staffRepository.findByMemberId(id).ifPresent(staffRepository::delete);
            memberRepository.deleteById(id);
        }
        return "redirect:/members";
    }
}