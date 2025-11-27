package com.example.bigbasket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors()                      // ENABLE Spring Security to use our CorsConfigurationSource
            .and()
            .csrf(csrf -> csrf.disable()) // disable for local dev; adjust for production
            .authorizeHttpRequests(auth -> auth
                // allow unauthenticated access to auth endpoints
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                // allow other public endpoints if needed, e.g. ping or static resources:
                .requestMatchers("/ping", "/actuator/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();

        // Allow your frontend origins (include both localhost and 127.0.0.1 if you use either)
        cfg.setAllowedOrigins(List.of("http://localhost:8085", "http://127.0.0.1:8085"));

        // Allowed methods and headers
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type", "X-Requested-With", "Accept"));
        cfg.setAllowCredentials(true);

        // How long preflight response can be cached (seconds)
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // apply to all endpoints
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
