package com.example.demo.config;

import com.example.demo.model.ShoppingSettings;
import com.example.demo.repository.ShoppingSettingsRepository;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final ShoppingSettingsRepository shoppingSettingsRepository;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Override
    public void run(String... args) {
        if (UserService.normalize(adminEmail).isEmpty()) {
            log.warn("ADMIN_EMAIL non défini : aucun administrateur ne sera créé automatiquement.");
        } else if (userService.ensureAdmin(adminEmail)) {
            log.info("Administrateur créé : {}", UserService.normalize(adminEmail));
        }

        // Initialize shopping settings with default values if empty
        if (shoppingSettingsRepository.count() == 0) {
            ShoppingSettings shopping = new ShoppingSettings(
                BigDecimal.valueOf(80.0),  // Default 80€ per shopping trip
                7,                          // Default weekly (7 days)
                LocalDate.now()             // Last shopping was today
            );
            shoppingSettingsRepository.save(shopping);
            log.info("Default shopping settings created: {} €, every {} days", 
                     shopping.getAmount(), shopping.getFrequencyDays());
        }
    }
}
