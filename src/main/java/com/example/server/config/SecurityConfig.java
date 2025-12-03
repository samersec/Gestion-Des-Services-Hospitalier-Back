package com.example.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())  // Use default CORS from CorsConfig bean
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/**").permitAll()
                        .requestMatchers("/api/documents/**").permitAll()
                        .requestMatchers("/api/medical-documents/**").permitAll()
                        // Public GET endpoints (no auth required)
                        .requestMatchers("GET", "/api/medicaments").permitAll()
                        .requestMatchers("GET", "/api/medicaments/{id}").permitAll()
                        .requestMatchers("GET", "/api/medicaments/search").permitAll()
                        .requestMatchers("GET", "/api/medicaments/inventory/count").permitAll()
                        // Stock visibility: PHARMACIST or DOCTOR only
                        .requestMatchers("GET", "/api/medicaments/category/**").hasAnyRole("PHARMACIST", "DOCTOR")
                        .requestMatchers("GET", "/api/medicaments/low-stock/**").hasAnyRole("PHARMACIST", "DOCTOR")
                        .requestMatchers("GET", "/api/medicaments/archived/**").hasAnyRole("PHARMACIST", "DOCTOR")
                        // Write operations: PUBLIC (no auth required)
                        .requestMatchers("POST", "/api/medicaments").permitAll()
                        .requestMatchers("PUT", "/api/medicaments/{id}").permitAll()
                        .requestMatchers("PUT", "/api/medicaments/{id}/quantity").permitAll()
                        .requestMatchers("PUT", "/api/medicaments/{id}/archive").permitAll()
                        .requestMatchers("PUT", "/api/medicaments/{id}/restore").permitAll()
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}