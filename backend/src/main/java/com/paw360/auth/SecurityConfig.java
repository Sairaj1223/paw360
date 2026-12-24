package com.paw360.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * TEMPORARY: /api/pets is open to anyone until the login module is built.
 * The server only listens on this computer (server.address in application.properties).
 * Do not deploy the app with this configuration.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/api/pets", "/api/pets/**", "/error").permitAll()
                        .anyRequest().denyAll());
        return http.build();
    }
}
