package com.snr.config;

import com.snr.entity.*;
import com.snr.repository.*;
import com.snr.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** First run on an empty database: creates ONE admin (password from ADMIN_PASSWORD) and the service list. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserService userService;
    private final UserRepository userRepository;
    private final TreatmentRepository treatmentRepository;

    @Value("${app.admin-email}") private String adminEmail;
    @Value("${app.admin-password}") private String adminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            if (adminPassword.length() < 12) throw new IllegalStateException("ADMIN_PASSWORD must be at least 12 characters");
            userService.createUser("Admin", adminEmail, null, adminPassword, Role.ADMIN);
        }
        if (treatmentRepository.count() == 0) {
            addTreatment("Teeth Cleaning", "✨", "Scaling and polishing", 800);
            addTreatment("Root Canal", "🦷", "Painless single-sitting RCT", 4500);
            addTreatment("Braces & Aligners", "😁", "Metal, ceramic, clear aligners", 30000);
            addTreatment("Implants", "🔩", "Titanium implants, lifetime support", 25000);
            addTreatment("Whitening", "💎", "Professional bleaching", 5000);
            addTreatment("Kids Dentistry", "🧸", "Gentle child-friendly care", 600);
        }
    }

    private void addTreatment(String name, String icon, String description, int price) {
        Treatment t = new Treatment();
        t.setName(name); t.setIcon(icon); t.setDescription(description); t.setPrice(price);
        treatmentRepository.save(t);
    }
}
