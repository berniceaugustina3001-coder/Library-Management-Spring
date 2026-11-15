package com.example.librarymanagementsystem.repository;

import com.example.librarymanagementsystem.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByReturnDateIsNull();
    List<Loan> findByReturnDateIsNotNull();
    long countByReturnDateIsNull();
    long countByMemberIdAndReturnDateIsNull(Long memberId);
    List<Loan> findByReturnDateIsNullAndDueDateBefore(LocalDate date);
    boolean existsByBookId(Long bookId);
    boolean existsByMemberId(Long memberId);
}