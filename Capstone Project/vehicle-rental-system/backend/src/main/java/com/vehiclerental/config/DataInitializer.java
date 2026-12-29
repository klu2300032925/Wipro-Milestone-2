package com.vehiclerental.config;

import com.vehiclerental.entity.Admin;
import com.vehiclerental.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.default-username:admin}")
    private String defaultUsername;

    @Value("${app.admin.default-email:admin@vehiclerental.com}")
    private String defaultEmail;

    @Value("${app.admin.default-password:Admin@123}")
    private String defaultPassword;

    @Value("${app.admin.default-name:System Administrator}")
    private String defaultName;

    public DataInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername(defaultUsername);
            admin.setEmail(defaultEmail);
            admin.setFullName(defaultName);
            admin.setPhone("+1-555-0100");
            admin.setRole("ADMIN");
            admin.setActive(true);
            admin.setPasswordHash(passwordEncoder.encode(defaultPassword));
            adminRepository.save(admin);
            log.info("Initialized default admin account: {} ({})", defaultUsername, defaultEmail);
        } else {
            log.info("Existing admin account detected; skipping default admin creation.");
        }
    }
}
