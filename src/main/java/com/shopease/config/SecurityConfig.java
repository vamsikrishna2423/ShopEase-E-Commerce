
package com.shopease.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(Customizer.withDefaults())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public registration and login
                .requestMatchers(
                    "/api/users/register",
                    "/api/users/login"
                ).permitAll()

                // Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Anyone can view products and categories
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products/**",
                    "/api/categories/**"
                ).permitAll()

                // Only admins can add products and categories
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products/**",
                    "/api/categories/**"
                ).hasRole("ADMIN")

                // Only admins can update products and categories
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/**",
                    "/api/categories/**"
                ).hasRole("ADMIN")

                // Only admins can delete products and categories
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/**",
                    "/api/categories/**"
                ).hasRole("ADMIN")

                // Customer cart access
                .requestMatchers("/api/cart/**")
                .hasRole("CUSTOMER")

                // Customers can place orders
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/orders"
                ).hasRole("CUSTOMER")

                // Only admins can view all customer orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders/admin/all"
                ).hasRole("ADMIN")

                // Customers and admins can view other order endpoints
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Customers can make online payments
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/orders/*/payment"
                ).hasRole("CUSTOMER")

                // Customers can cancel their own orders
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/orders/*/cancel"
                ).hasRole("CUSTOMER")

                // Only admins can update order status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/orders/*/status"
                ).hasRole("ADMIN")

                // Customer address access
                .requestMatchers("/api/addresses/**")
                .hasRole("CUSTOMER")

                // All other requests require authentication
                .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }

    // JWT Role Converter
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    // Password Encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
