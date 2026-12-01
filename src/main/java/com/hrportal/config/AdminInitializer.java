
package com.hrportal.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hrportal.entity.SuperAdmin;
import com.hrportal.repository.SuperAdminRepository;

import java.time.LocalDateTime;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createSuperAdmin(
            SuperAdminRepository repository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = System.getenv("SUPER_ADMIN_EMAIL");
            String password = System.getenv("SUPER_ADMIN_PASSWORD");

            if (email == null || email.isBlank()
                    || password == null || password.isBlank()) {
                throw new IllegalStateException(
                    "Super Admin environment variables are missing");
            }

            if (!repository.existsByEmail(email)) {

                SuperAdmin admin = new SuperAdmin();

                admin.setName("System Administrator");
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setCreatedAt(LocalDateTime.now());

                repository.save(admin);

                System.out.println("Super Admin created successfully!");

            } else {
                System.out.println("Super Admin already exists!");
            }
        };
    }
}
