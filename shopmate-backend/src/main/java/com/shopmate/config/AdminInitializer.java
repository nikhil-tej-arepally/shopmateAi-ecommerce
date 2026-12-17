
package com.shopmate.config;

import com.shopmate.entity.Role;
import com.shopmate.entity.User;
import com.shopmate.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository users,
            PasswordEncoder encoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {

        return args -> {

            if (email.isBlank() || password.isBlank()) {
                System.out.println("Admin credentials not configured.");
                return;
            }

            if (users.existsByEmailIgnoreCase(email)) {
                System.out.println("Admin account already exists: " + email);
                return;
            }

            User admin = new User();
            admin.setName("ShopMate Admin");
            admin.setEmail(email.trim().toLowerCase());
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            users.save(admin);

            System.out.println("ShopMate admin account created successfully.");
        };
    }
}
