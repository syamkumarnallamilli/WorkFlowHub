package com.workflowhub.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    /*
     * Comma-separated list of trusted frontend origins
     * (CORS_ALLOWED_ORIGINS). Defaults to the local Next.js dev server.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @org.springframework.beans.factory.annotation.Value(
                    "${app.cors.allowed-origins:http://localhost:3000}"
            ) List<String> allowedOrigins
    ) {

        CorsConfiguration configuration =
                new CorsConfiguration();

        /*
         * Frontend origin.
         *
         * Do NOT use "*"
         * when allowCredentials = true.
         */
        configuration.setAllowedOrigins(allowedOrigins);

        /*
         * Allow browser to send cookies.
         */
        configuration.setAllowCredentials(true);

        /*
         * HTTP methods used by the application.
         */
        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        /*
         * Request headers allowed from frontend.
         */
        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "X-XSRF-TOKEN"
                )
        );

        /*
         * Headers exposed to frontend.
         */
        configuration.setExposedHeaders(
                List.of("Set-Cookie")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}