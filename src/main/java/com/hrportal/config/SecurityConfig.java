
package com.hrportal.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.hrportal.security.JwtAuthenticationFilter;

/**
 * Configures application security, CORS, public endpoints and JWT authentication.
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // Configures cross-origin requests from the React frontend.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            Arrays.asList(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        configuration.setAllowedHeaders(
            List.of("*")
        );

        configuration.setExposedHeaders(
            List.of("Authorization")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .cors(cors ->
                cors.configurationSource(corsConfigurationSource())
            )

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .exceptionHandling(exception ->
                exception.authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Allow browser preflight requests.
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public Forgot Password APIs for all user roles.
                .requestMatchers(
                    "/api/password-reset/**"
                ).permitAll()

                // Public HR registration and login APIs.
                .requestMatchers(
                    "/api/hr/register",
                    "/api/hr/verify-otp",
                    "/api/hr/complete-registration",
                    "/api/auth/hr/login"
                ).permitAll()

                // Public Super Admin login.
                .requestMatchers(
                    "/api/auth/super-admin/login"
                ).permitAll()

                // Public Candidate registration and login APIs.
                .requestMatchers(
                    "/api/candidates/register",
                    "/api/candidates/verify-otp",
                    "/api/candidates/login"
                ).permitAll()

                // Public Employee activation and login APIs.
                .requestMatchers(
                    "/api/employee-auth/**"
                ).permitAll()

                // Public job listing APIs.
                .requestMatchers(HttpMethod.GET, "/api/jobs/**")
                .permitAll()

                // HR-only job management APIs.
                .requestMatchers("/api/jobs/**")
                .hasRole("HR")

                // HR-only employee management APIs.
                .requestMatchers("/api/employees/**")
                .hasRole("HR")

                // Employee-only portal APIs.
                .requestMatchers("/api/employee/**")
                .hasRole("EMPLOYEE")

                // Candidate-only interview viewing API.
                .requestMatchers("/api/interviews/candidate")
                .hasRole("CANDIDATE")

                // HR-only interview management APIs.
                .requestMatchers("/api/interviews/**")
                .hasRole("HR")

                // HR-only dashboard and management APIs.
                .requestMatchers("/api/hr/**")
                .hasRole("HR")

                // Candidate-only APIs.
                .requestMatchers("/api/candidates/**")
                .hasRole("CANDIDATE")

                // Super Admin-only APIs.
                .requestMatchers("/api/admin/**")
                .hasRole("SUPER_ADMIN")

                // All remaining APIs require authentication.
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable());

        return http.build();
    }
}
