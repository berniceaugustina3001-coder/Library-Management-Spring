package com.example.librarymanagementsystem.controller;

import com.example.librarymanagementsystem.model.Book;
import com.example.librarymanagementsystem.model.Loan;
import com.example.librarymanagementsystem.model.Member;
import com.example.librarymanagementsystem.repository.BookRepository;
import com.example.librarymanagementsystem.repository.LoanRepository;
import com.example.librarymanagementsystem.repository.MemberRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class LoanController {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LoanController(LoanRepository loanRepository,
                          BookRepository bookRepository,
                          MemberRepository memberRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @GetMapping("/loans")
    public String listLoans(Model model) {
        model.addAttribute("availableBooks", bookRepository.findByAvailableTrue());
        model.addAttribute("members", memberRepository.findAll());
        model.addAttribute("activeLoans", loanRepository.findByReturnDateIsNull());
        model.addAttribute("returnedLoans", loanRepository.findByReturnDateIsNotNull());
        return "loans";
    }

    @PostMapping("/loans")
    @Transactional
    public String checkout(@RequestParam Long bookId,
                           @RequestParam Long memberId,
                           RedirectAttributes redirect) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        Member member = memberRepository.findById(memberId).orElseThrow();

        if (!book.isAvailable()) {
            redirect.addFlashAttribute("error", "That book is already on loan.");
            return "redirect:/loans";
        }

        book.setAvailable(false);
        bookRepository.save(book);
        loanRepository.save(new Loan(book, member));
        return "redirect:/loans";
    }

    @PostMapping("/loans/{id}/return")
    @Transactional
    public String returnBook(@PathVariable Long id, RedirectAttributes redirect) {
        Loan loan = loanRepository.findById(id).orElseThrow();

        if (!loan.isReturned()) {
            loan.setReturnDate(LocalDate.now());
            loan.getBook().setAvailable(true);
            bookRepository.save(loan.getBook());
            loanRepository.save(loan);

            if (loan.getFine().signum() > 0) {
                redirect.addFlashAttribute("message",
                        "Returned late. Fine: " + loan.getFine() + " for " + loan.getDaysOverdue() + " day(s).");
            }
        }
        return "redirect:/loans";
    }
}