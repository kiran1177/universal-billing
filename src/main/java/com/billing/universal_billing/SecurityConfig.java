
package com.billing.universal_billing;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public customer catalogue
                .requestMatchers(HttpMethod.GET,
                    "/api/products",
                    "/api/products/search",
                    "/api/products/price",
                    "/api/products/stock/available"
                ).permitAll()

                // Low-stock and out-of-stock reports
                .requestMatchers(HttpMethod.GET,
                    "/api/products/stock/low",
                    "/api/products/stock/out-of-stock"
                ).hasAnyRole("OWNER", "STAFF")

                // Public individual product details
                .requestMatchers(HttpMethod.GET,
                    "/api/products/*"
                ).permitAll()

                // First owner registration
                .requestMatchers(HttpMethod.POST,
                    "/api/auth/setup-owner"
                ).permitAll()

                // Only owner can create staff accounts
                .requestMatchers(HttpMethod.POST,
                    "/api/auth/staff"
                ).hasRole("OWNER")

                // Owner-only sales reports
                .requestMatchers("/api/bills/summary")
                    .hasRole("OWNER")

                // Owner-only product management
                .requestMatchers(HttpMethod.POST,
                    "/api/products",
                    "/api/products/import/csv"
                ).hasRole("OWNER")

                // Owner and staff can restock
                .requestMatchers(HttpMethod.PUT,
                    "/api/products/*/restock"
                ).hasAnyRole("OWNER", "STAFF")

                // Only owner can update product details
                .requestMatchers(HttpMethod.PUT,
                    "/api/products/*"
                ).hasRole("OWNER")

                // Only owner can delete products
                .requestMatchers(HttpMethod.DELETE,
                    "/api/products/*"
                ).hasRole("OWNER")

                // Billing operations
                .requestMatchers("/api/bills/**")
                    .hasAnyRole("OWNER", "STAFF")

                .anyRequest().authenticated()
            )

            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    // Allow the React frontend to communicate with Spring Boot
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(
       List.of(
        "http://localhost:5173",
        System.getenv().getOrDefault(
            "FRONTEND_URL",
            "http://localhost:5173"
        )
    )
);
        
        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
