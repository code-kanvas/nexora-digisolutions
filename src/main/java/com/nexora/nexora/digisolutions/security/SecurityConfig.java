package com.nexora.nexora.digisolutions.security;

import com.nexora.nexora.digisolutions.entity.Admin;
import com.nexora.nexora.digisolutions.repository.AdminRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/about", "/services", "/portfolio", "/contact", "/api/enquiries", "/api/chat",
                        "/api/whatsapp/**", "/api/chat", "/admin/login", "/css/**", "/js/**", "/images/**", "/models/**", "/error")
                .permitAll()
                .requestMatchers("/admin/**").authenticated()
                .anyRequest().permitAll())
            .formLogin(form -> form.loginPage("/admin/login").defaultSuccessUrl("/admin/dashboard", true).permitAll())
            .logout(logout -> logout.logoutUrl("/admin/logout").logoutSuccessUrl("/"))
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/enquiries", "/api/chat", "/api/whatsapp/**"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetailsService(AdminRepository repository) {
        return username -> {
            Admin admin = repository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Admin not found"));
            return User.withUsername(admin.getUsername())
                    .password(admin.getPasswordHash()).disabled(!admin.isEnabled())
                    .roles("ADMIN").build();
        };
    }
}
