package com.example.vehicleregulationproject.config;

import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import com.example.vehicleregulationproject.domain.user.common.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs in EVERY profile, once, right after startup.
 * Makes sure there is at least one ADMIN account, because the public
 * registration endpoint can only create CUSTOMERs.
 *
 * Why Java and not a Flyway INSERT?
 * The password must be stored as a BCrypt hash. Writing a hash by hand in SQL
 * is error-prone (you can't easily tell which password it belongs to);
 * here the same PasswordEncoder bean used at login produces it.
 */
@Component
@Order(1)
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${vros.seed.admin.email}")
    private String adminEmail;

    @Value("${vros.seed.admin.password}")
    private String adminPassword;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.findByEmail(adminEmail).isPresent()) {
            return; // idempotent: never creates a second admin
        }
        userRepository.save(new UserEntity(
                "System Admin",
                adminEmail,
                passwordEncoder.encode(adminPassword),
                Role.ADMIN,
                "0000000000"
        ));
        log.info("Seeded admin account: {}", adminEmail);
    }
}
