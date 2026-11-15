package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Loan;
import com.example.librarymanagementsystem.repository.BookRepository;
import com.example.librarymanagementsystem.repository.LoanRepository;
import com.example.librarymanagementsystem.repository.MemberRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public DashboardController(BookRepository bookRepository,
                               MemberRepository memberRepository,
                               LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now();
        List<Loan> overdue = loanRepository.findByReturnDateIsNullAndDueDateBefore(today);

        model.addAttribute("today", today);
        model.addAttribute("bookCount", bookRepository.count());
        model.addAttribute("memberCount", memberRepository.count());
        model.addAttribute("onLoanCount", loanRepository.countByReturnDateIsNull());
        model.addAttribute("overdueLoans", overdue);
        return "dashboard";
    }
}