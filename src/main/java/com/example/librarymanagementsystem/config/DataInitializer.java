package com.example.librarymanagementsystem.config;

import com.example.librarymanagementsystem.model.Staff;
import com.example.librarymanagementsystem.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public DataInitializer(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (staffRepository.count() == 0) {
            if (adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "Set app.admin.password in application.properties to create the first admin account.");
            }
            staffRepository.save(new Staff(adminUsername, passwordEncoder.encode(adminPassword), "ADMIN"));
        }
    }
}