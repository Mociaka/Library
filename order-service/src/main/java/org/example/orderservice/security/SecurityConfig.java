package org.example.orderservice.security;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> {
                })
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/orders/callback").permitAll()
                        .requestMatchers("/api/orders/check").hasAuthority("ROLE_library-service")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String expectedIssuer
    ) {
        // 1. Вказуємо Spring Security качати ключі через K8s Service (внутрішня мережа)
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

        // 2. Вказуємо валідатору, що ми очікуємо зовнішній URL в токені
        OAuth2TokenValidator<Jwt> issuerValidator = new JwtIssuerValidator(expectedIssuer);
        OAuth2TokenValidator<Jwt> withIssuer = new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(), issuerValidator);

        decoder.setJwtValidator(withIssuer);

        return decoder;
    }

//    @Bean
//    public JwtDecoder jwtDecoder(
//            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri,
//            @Value("${keycloak.url}") String expectedIssuer
//    ) {
//        // Декодер тягне ключі по ВНУТРІШНІЙ мережі (http://keycloak:8080...)
//        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
//
//        return token -> {
//            // Розшифровуємо токен
//            Jwt jwt = decoder.decode(token);
//
//            // Ваш відлагоджувальний вивід
//            System.out.println("=== JWT ISSUER DEBUG ===");
//            System.out.println("Прийшов iss з токена : " + jwt.getIssuer());
//            System.out.println("З чим валідується    : " + expectedIssuer);
//            System.out.println("Чи збігаються вони?  : " + expectedIssuer.equals(jwt.getIssuer().toString()));
//            System.out.println("========================");
//
//            return jwt;
//        };
//    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            System.out.println(jwt);
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");

            if (realmAccess == null) {
                return List.of();
            }

            Object rolesObj = realmAccess.get("roles");

            if (rolesObj instanceof List<?> roles) {
                return roles.stream()
                        .map(role -> new SimpleGrantedAuthority(role.toString()))
                        .collect(Collectors.toSet());
            }

            return List.of();
        });

        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${frontendUrl}") String frontend_url) {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(frontend_url));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }


}
