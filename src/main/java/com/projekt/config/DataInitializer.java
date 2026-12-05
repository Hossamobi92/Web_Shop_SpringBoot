package com.projekt.config;

import com.projekt.model.Product;
import com.projekt.model.Role;
import com.projekt.model.User;
import com.projekt.repository.ProductRepository;
import com.projekt.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Legt beim Start einen Admin-Benutzer und – bei leerer Datenbank – Beispielprodukte an.
 * Admin-Name und -Passwort kommen aus ADMIN_USERNAME / ADMIN_PASSWORD.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final boolean sampleData;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.admin.username:admin}") String adminUsername,
                           @Value("${app.admin.password:}") String adminPassword,
                           @Value("${app.sample-data:true}") boolean sampleData) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.sampleData = sampleData;
    }

    @Override
    @Transactional
    public void run(String... args) {
        createAdmin();
        if (sampleData && productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                    new Product("Kabellose Maus", "Ergonomische Funkmaus mit USB-Empfänger", new BigDecimal("19.99")),
                    new Product("Mechanische Tastatur", "Deutsches Layout, beleuchtet", new BigDecimal("79.90")),
                    new Product("USB-C Hub", "7-in-1 mit HDMI und Kartenleser", new BigDecimal("34.50")),
                    new Product("27\" Monitor", "WQHD, 75 Hz, höhenverstellbar", new BigDecimal("229.00"))
            ));
            log.info("Beispielprodukte wurden angelegt.");
        }
    }

    private void createAdmin() {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("ADMIN_PASSWORD ist nicht gesetzt – es wird kein Admin-Benutzer angelegt.");
            return;
        }
        userRepository.save(new User(adminUsername, passwordEncoder.encode(adminPassword), Role.ADMIN));
        log.info("Admin-Benutzer '{}' wurde angelegt.", adminUsername);
    }
}
