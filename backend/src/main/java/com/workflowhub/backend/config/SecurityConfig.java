package com.workflowhub.backend.config;

import com.workflowhub.backend.auth.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(
                        JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        //     @Bean
        //     public SecurityFilterChain securityFilterChain(
        //             HttpSecurity http
        //     ) throws Exception {

        //         /*
        //          * ---------------------------------------------------------
        //          * CSRF
        //          * ---------------------------------------------------------
        //          *
        //          * Refresh token is stored in an HttpOnly cookie.
        //          *
        //          * Therefore CSRF protection remains enabled.
        //          */
        //         CookieCsrfTokenRepository csrfTokenRepository =
        //                 CookieCsrfTokenRepository.withHttpOnlyFalse();

        //         CsrfTokenRequestAttributeHandler csrfTokenHandler =
        //                 new CsrfTokenRequestAttributeHandler();

        //         http
        //                 .csrf(csrf -> csrf
        //                         .csrfTokenRepository(csrfTokenRepository)
        //                         .csrfTokenRequestHandler(csrfTokenHandler)
        //                 )

        //                 /*
        //                  * -------------------------------------------------
        //                  * CORS
        //                  * -------------------------------------------------
        //                  */
        //                 .cors(cors -> {})

        //                 /*
        //                  * -------------------------------------------------
        //                  * Stateless JWT authentication
        //                  * -------------------------------------------------
        //                  */
        //                 .sessionManagement(session ->
        //                         session.sessionCreationPolicy(
        //                                 SessionCreationPolicy.STATELESS
        //                         )
        //                 )

        //                 /*
        //                  * -------------------------------------------------
        //                  * Authorization
        //                  * -------------------------------------------------
        //                  */
        //                 .authorizeHttpRequests(auth -> auth

        //                         /*
        //                          * CSRF token endpoint must be publicly
        //                          * accessible so the frontend can obtain
        //                          * the CSRF token.
        //                          */
        //                         .requestMatchers(
        //                                 HttpMethod.GET,
        //                                 "/api/csrf"
        //                         ).permitAll()

        //                         /*
        //                          * Public authentication endpoints.
        //                          */
        //                         .requestMatchers(
        //                                 HttpMethod.POST,
        //                                 "/api/auth/register",
        //                                 "/api/auth/verify-email",
        //                                 "/api/auth/resend-verification",
        //                                 "/api/auth/login",
        //                                 "/api/auth/refresh",
        //                                 "/api/auth/logout"
        //                         ).permitAll()

        //                         /*
        //                          * Development test endpoint.
        //                          *
        //                          * Remove this before production.
        //                          */
        //                         .requestMatchers(
        //                                 "/api/test-api"
        //                         ).permitAll()

        //                         /*
        //                          * Swagger / OpenAPI.
        //                          */
        //                         .requestMatchers(
        //                                 "/swagger-ui/**",
        //                                 "/swagger-ui.html",
        //                                 "/v3/api-docs/**"
        //                         ).permitAll()

        //                         /*
        //                          * Everything else requires authentication.
        //                          *
        //                          * Therefore:
        //                          *
        //                          * /api/auth/me
        //                          * /api/auth/organizations/{id}/select
        //                          * /api/organizations/**
        //                          * /api/projects/**
        //                          * /api/members/**
        //                          *
        //                          * are protected.
        //                          */
        //                         .anyRequest().authenticated()
        //                 )

        //                 /*
        //                  * JWT filter executes before Spring Security's
        //                  * username/password authentication filter.
        //                  */
        //                 .addFilterBefore(
        //                         jwtAuthenticationFilter,
        //                         UsernamePasswordAuthenticationFilter.class
        //                 );

        //         return http.build();
        //     }
        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http) throws Exception {

                CookieCsrfTokenRepository csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();

                CsrfTokenRequestAttributeHandler csrfTokenHandler = new CsrfTokenRequestAttributeHandler();

                http
                                // =====================================================
                                // CSRF
                                // =====================================================
                                .csrf(csrf -> csrf
                                                .csrfTokenRepository(csrfTokenRepository)
                                                .csrfTokenRequestHandler(csrfTokenHandler)
                                                .ignoringRequestMatchers(
                                                                // These endpoints do not use
                                                                // cookie-based authentication.
                                                                "/api/auth/register",
                                                                "/api/auth/verify-email",
                                                                "/api/auth/resend-verification",
                                                                "/api/auth/forgot-password",
                                                                "/api/auth/reset-password",
                                                                "/api/auth/login",

                                                                // Application APIs use Bearer JWT.
                                                                "/api/organizations/**",
                                                                "/api/invitations/*",
                                                                "/api/projects/**",
                                                                "/api/teams/**",
                                                                "/api/notifications/**",
                                                                "/api/tasks/**",
                                                                                "/api/employees/**",
                                                                "/api/invitations/*/accept",
"/api/auth/organizations/*/select","/api/invitations/*/reject"      ))

                                // =====================================================
                                // CORS
                                // =====================================================
                                .cors(cors -> {
                                })

                                // =====================================================
                                // Stateless JWT authentication
                                // =====================================================
                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))

                                // =====================================================
                                // AUTHORIZATION
                                // =====================================================
                                .authorizeHttpRequests(auth -> auth

                                                // CSRF token endpoint
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/csrf")
                                                .permitAll()

                                                // Public authentication endpoints
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/auth/register",
                                                                "/api/auth/verify-email",
                                                                "/api/auth/resend-verification",
                                                                "/api/auth/forgot-password",
                                                                "/api/auth/reset-password",
                                                                "/api/auth/login",
                                                                "/api/auth/refresh",
                                                                "/api/auth/logout")
                                                .permitAll()

                                                // NOTE: /api/test-api is no longer public.
                                                // It now falls through to authenticated().
                                                // Remove the endpoint before production.

                                                // Swagger / OpenAPI
                                                .requestMatchers(
                                                                "/swagger-ui/**",
                                                                "/swagger-ui.html",
                                                                "/v3/api-docs/**")
                                                .permitAll()

                                                // EVERYTHING ELSE requires authentication
                                                .anyRequest().authenticated())

                                // =====================================================
                                // UNAUTHENTICATED REQUESTS -> HTTP 401
                                // =====================================================
                                // Without this, Spring Security answers an expired or
                                // missing access token with 403, so a browser client
                                // cannot tell "refresh the token" from "not allowed".
                                .exceptionHandling(handling -> handling
                                                .authenticationEntryPoint(
                                                                new HttpStatusEntryPoint(
                                                                                HttpStatus.UNAUTHORIZED)))

                                // =====================================================
                                // JWT FILTER
                                // =====================================================
                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}