
package com.vaultpay.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vaultpay.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .logout(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Unauthorized"
                        );
                    } else {
                        response.sendRedirect(
                            request.getContextPath() + "/login"
                        );
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    {
                        if (request.getRequestURI().startsWith("/api/")) {
                            response.sendError(
                                HttpServletResponse.SC_FORBIDDEN,
                                "Access Denied"
                            );
                        } else {
                            SecurityContextHolder.clearContext();
                            ResponseCookie expiredCookie = ResponseCookie
                                .from(JwtAuthenticationFilter.TOKEN_COOKIE_NAME, "")
                                .httpOnly(true)
                                .path("/")
                                .maxAge(0)
                                .sameSite("Lax")
                                .build();
                            response.setHeader(HttpHeaders.SET_COOKIE, expiredCookie.toString());
                            response.sendError(
                                HttpServletResponse.SC_FORBIDDEN,
                                "You do not have permission to access this page."
                            );
                        }
                    }
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Swagger and API documentation
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/favicon.ico",
                    "/error"
                ).permitAll()

                // Public authentication endpoints
                .requestMatchers(
                    "/api/auth/**",
                    "/login",
                    "/register",
                    "/logout",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // Admin-only endpoints
                .requestMatchers(
                    "/api/admin/**",
                    "/admin/**",
                    "/ledger/admin"
                ).hasRole("ADMIN")

                // Customer-only endpoints
                .requestMatchers(
                    "/wallet/**",
                    "/beneficiaries/**",
                    "/transactions/**",
                    "/ledger",
                    "/ledger/**"
                ).hasRole("CUSTOMER")

                // All remaining endpoints require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
