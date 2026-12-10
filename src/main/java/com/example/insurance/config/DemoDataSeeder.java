package com.example.insurance.config;

import com.example.insurance.model.User;
import com.example.insurance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DemoDataSeeder {

    @Bean
    CommandLineRunner seedDemoUser(UserRepository users, PasswordEncoder encoder,
                                   @Value("${app.seed-demo-user}") boolean enabled) {
        return args -> {
            if (enabled && !users.existsByEmail("demo@example.com")) {
                users.save(new User("demo@example.com", "Demo User", encoder.encode("Password123!")));
            }
        };
    }
}
