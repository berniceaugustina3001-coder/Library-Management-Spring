package com.example.librarymanagementsystem.controller;

import org.springframework.web.bind.annotation.RequestParam;
import com.example.librarymanagementsystem.model.Book;
import com.example.librarymanagementsystem.repository.BookRepository;
import com.example.librarymanagementsystem.repository.LoanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public BookController(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    @GetMapping("/books")
    public String listBooks(@RequestParam(required = false) String q, Model model) {
        if (q == null || q.isBlank()) {
            model.addAttribute("books", bookRepository.findAll());
        } else {
            model.addAttribute("books",
                    bookRepository
                            .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(q, q, q));
        }
        model.addAttribute("q", q);
        model.addAttribute("newBook", new Book());
        return "books";
    }

    @PostMapping("/books")
    public String addBook(@ModelAttribute("newBook") Book book) {
        bookRepository.save(book);
        return "redirect:/books";
    }

    @GetMapping("/books/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookRepository.findById(id).orElseThrow());
        return "edit-book";
    }

    @PostMapping("/books/{id}/edit")
    public String updateBook(@PathVariable Long id, @ModelAttribute("book") Book form) {
        Book book = bookRepository.findById(id).orElseThrow();
        book.setTitle(form.getTitle());
        book.setAuthor(form.getAuthor());
        book.setIsbn(form.getIsbn());
        bookRepository.save(book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirect) {
        if (loanRepository.existsByBookId(id)) {
            redirect.addFlashAttribute("error", "This book has loan records and can't be deleted.");
        } else {
            bookRepository.deleteById(id);
        }
        return "redirect:/books";
    }
}