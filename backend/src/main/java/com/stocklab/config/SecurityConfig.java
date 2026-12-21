
package com.stocklab.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                .requestMatchers("/error").permitAll()

                .requestMatchers("/actuator/health").permitAll()

                .requestMatchers("/api/test/send-email").permitAll()

                .requestMatchers("/api/strategies/**").permitAll()

                .requestMatchers(
    "/api/market-data/**"
).permitAll()

                .anyRequest().authenticated()
            );

        return http.build();
    }
}
