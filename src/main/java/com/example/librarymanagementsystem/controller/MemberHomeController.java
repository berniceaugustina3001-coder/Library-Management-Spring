package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Book;
import com.example.librarymanagementsystem.model.Loan;
import com.example.librarymanagementsystem.model.Member;
import com.example.librarymanagementsystem.model.Staff;
import com.example.librarymanagementsystem.repository.BookRepository;
import com.example.librarymanagementsystem.repository.LoanRepository;
import com.example.librarymanagementsystem.repository.StaffRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/my")
public class MemberHomeController {

    private final StaffRepository staffRepository;
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public MemberHomeController(StaffRepository staffRepository,
                                LoanRepository loanRepository,
                                BookRepository bookRepository) {
        this.staffRepository = staffRepository;
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    private Member currentMember(Authentication authentication) {
        return staffRepository.findByUsername(authentication.getName())
                .map(Staff::getMember)
                .orElse(null);
    }

    private String firstName(Member member, Authentication authentication) {
        if (member != null && member.getName() != null && !member.getName().isBlank()) {
            return member.getName().trim().split("\\s+")[0];
        }
        return authentication.getName();
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        Member member = currentMember(authentication);
        List<Loan> active = member == null
                ? List.of()
                : loanRepository.findByMemberIdAndReturnDateIsNull(member.getId()).stream()
                .sorted(Comparator.comparing(Loan::getDueDate))
                .toList();

        LocalDate soonLimit = LocalDate.now().plusDays(3);
        long overdue = active.stream().filter(l -> l.getDaysOverdue() > 0).count();
        long dueSoon = active.stream()
                .filter(l -> l.getDaysOverdue() == 0 && !l.getDueDate().isAfter(soonLimit))
                .count();
        BigDecimal fines = active.stream()
                .map(Loan::getFine)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("noMember", member == null);
        model.addAttribute("firstName", firstName(member, authentication));
        model.addAttribute("activeLoans", active);
        model.addAttribute("onLoanCount", active.size());
        model.addAttribute("dueSoonCount", dueSoon);
        model.addAttribute("overdueCount", overdue);
        model.addAttribute("fineTotal", fines);
        return "my-dashboard";
    }

    @GetMapping("/catalogue")
    public String catalogue(@RequestParam(required = false) String q, Model model) {
        List<Book> books = (q == null || q.isBlank())
                ? bookRepository.findAll()
                : bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(q, q, q);
        model.addAttribute("books", books);
        model.addAttribute("q", q);
        return "my-catalogue";
    }

    @GetMapping("/history")
    public String history(Authentication authentication, Model model) {
        Member member = currentMember(authentication);
        List<Loan> returned = member == null
                ? List.of()
                : loanRepository.findByMemberIdAndReturnDateIsNotNullOrderByReturnDateDesc(member.getId());
        model.addAttribute("noMember", member == null);
        model.addAttribute("returnedLoans", returned);
        return "my-history";
    }
}