package com.example.librarymanagementsystem.repository;

import com.example.librarymanagementsystem.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameIgnoreCase(String username);
    Optional<Staff> findByMemberId(Long memberId);
    List<Staff> findByRole(String role);
    List<Staff> findByRoleIn(Collection<String> roles);
}