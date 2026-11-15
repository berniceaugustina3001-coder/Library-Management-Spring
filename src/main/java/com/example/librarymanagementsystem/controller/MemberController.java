package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Member;
import com.example.librarymanagementsystem.repository.LoanRepository;
import com.example.librarymanagementsystem.repository.MemberRepository;
import org.springframework.stereotype.Controller;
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

    public MemberController(MemberRepository memberRepository, LoanRepository loanRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @GetMapping("/members")
    public String listMembers(@RequestParam(required = false) Long edit, Model model) {
        List<Member> members = memberRepository.findAll();

        Map<Long, Long> loanCounts = new HashMap<>();
        for (Member m : members) {
            loanCounts.put(m.getId(), loanRepository.countByMemberIdAndReturnDateIsNull(m.getId()));
        }

        model.addAttribute("members", members);
        model.addAttribute("loanCounts", loanCounts);
        model.addAttribute("newMember", new Member());
        if (edit != null) {
            memberRepository.findById(edit).ifPresent(m -> model.addAttribute("editMember", m));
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

    @PostMapping("/members/{id}/delete")
    public String deleteMember(@PathVariable Long id, RedirectAttributes redirect) {
        if (loanRepository.existsByMemberId(id)) {
            redirect.addFlashAttribute("error", "This member has loan records and can't be deleted.");
        } else {
            memberRepository.deleteById(id);
        }
        return "redirect:/members";
    }
}