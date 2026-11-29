package com.resolvenow.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.resolvenow.apigateway.filter.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .sessionManagement(session -> session.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // PUBLIC ENDPOINTS
                .requestMatchers(
                        "/",
                        "/health",
                        "/favicon.ico",
                        "/auth/login",
                        "/auth/register",
                        "/error"
                ).permitAll()

                // COMPLAINT ENDPOINTS
                .requestMatchers(
                        HttpMethod.GET,
                        "/complaints",
                        "/complaints/**"
                ).hasAnyRole("USER", "AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.POST,
                        "/complaints",
                        "/complaints/**"
                ).hasAnyRole("USER", "ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/complaints/*/status"
                ).hasAnyRole("AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/complaints",
                        "/complaints/**"
                ).hasRole("ADMIN")

                // ASSIGNMENT ENDPOINTS
                .requestMatchers(
                        HttpMethod.GET,
                        "/assignments",
                        "/assignments/**"
                ).hasAnyRole("AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.POST,
                        "/assignments",
                        "/assignments/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/assignments",
                        "/assignments/**"
                ).hasRole("ADMIN")

                // NOTIFICATION ENDPOINTS
                .requestMatchers(
                        HttpMethod.GET,
                        "/notifications",
                        "/notifications/**"
                ).hasAnyRole("USER", "AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/notifications/*/status"
                ).hasAnyRole("USER", "AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.POST,
                        "/notifications",
                        "/notifications/**"
                ).hasAnyRole("USER", "AGENT", "ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/notifications",
                        "/notifications/**"
                ).hasRole("ADMIN")

                // ALL OTHER REQUESTS
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
