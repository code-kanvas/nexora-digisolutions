package com.nexora.nexora.digisolutions.config;

import com.nexora.nexora.digisolutions.entity.Admin;
import com.nexora.nexora.digisolutions.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initializeAdmin(AdminRepository repository, PasswordEncoder encoder,
                                      @Value("${nexora.admin.username}") String username,
                                      @Value("${nexora.admin.password}") String password) {
        return args -> repository.findByUsername(username).orElseGet(() -> {
            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPasswordHash(encoder.encode(password));
            admin.setEnabled(true);
            return repository.save(admin);
        });
    }
}
