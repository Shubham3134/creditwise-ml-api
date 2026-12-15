package com.shubham.creditwise.config;

import com.shubham.creditwise.entity.AppUser;
import com.shubham.creditwise.entity.Role;
import com.shubham.creditwise.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first ADMIN account from environment variables if it does not exist yet. */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UserRepository users, PasswordEncoder passwordEncoder,
                            @Value("${creditwise.admin.email:}") String adminEmail,
                            @Value("${creditwise.admin.password:}") String adminPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminEmail.isBlank() || adminPassword.isBlank() || users.existsByEmail(adminEmail)) {
            return;
        }
        users.save(new AppUser("Administrator", adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
        log.info("Created admin account {}", adminEmail);
    }
}
