package com.tourism;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@SpringBootApplication
@EnableMethodSecurity
public class SmartTourismBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartTourismBackendApplication.class, args);
        System.out.println("Smart Tourism Backend Started");
        System.out.println("Powered by @HEMANTH KUMAR");
    }

    // ✅ GLOBAL CORS FILTER - This forces Java to accept requests from React
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        // Allow React Frontend running on port 5173
        config.setAllowedOrigins(List.of("http://localhost:5173"));

        // Allow all standard methods (GET, POST, etc.)
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow all headers (Token, Content-Type, etc.)
        config.setAllowedHeaders(List.of("*"));

        // Allow Credentials (important for future features)
        config.setAllowCredentials(true);

        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}