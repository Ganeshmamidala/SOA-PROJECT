package com.resolvenow.authservice.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.resolvenow.authservice.entity.User;
import com.resolvenow.authservice.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Ensure default accounts exist without modifying or deleting existing user data
        if (userRepository.findByUsername("ravi").isEmpty()) {
            User ravi = new User("ravi", "ravi@resolvenow.com", passwordEncoder.encode("password123"), "AGENT");
            userRepository.save(ravi);
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", "admin@resolvenow.com", passwordEncoder.encode("password123"), "ADMIN");
            userRepository.save(admin);
        }

        if (userRepository.findByUsername("testuser").isEmpty()) {
            User testUser = new User("testuser", "testuser@gmail.com", passwordEncoder.encode("password123"), "USER");
            userRepository.save(testUser);
        }
    }
}
