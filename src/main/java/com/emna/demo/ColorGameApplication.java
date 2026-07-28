package com.emna.demo;


import com.emna.demo.model.Role;
import com.emna.demo.model.User;
import com.emna.demo.service.UserService;
import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@SpringBootApplication
public class ColorGameApplication {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(ColorGameApplication.class, args);
    }

    @PostConstruct
    public void initAdmin() {
        if (!userService.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@colorgame.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userService.saveUser(admin);
            System.out.println("✅ Admin créé : admin / admin123");
        } else {
            System.out.println("ℹ️ Admin déjà existant, aucune action.");
        }
    }
    
    
}