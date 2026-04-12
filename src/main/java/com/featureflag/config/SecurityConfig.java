package com.featureflag.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.featureflag.security.JWTAuthFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


// this class will be scanned due to configuration annotation
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JWTAuthFilter jwtAuthFilter;

    @Value("${app.allowed-origins}")
    private String allowedOrigins;

    // every method with Bean annotation will be called once during scanning
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(); // this object will be stored in the IoC container
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/api/v1/evaluate").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        CorsConfiguration openConfig = new CorsConfiguration();
        openConfig.setAllowCredentials(false);
        openConfig.addAllowedOriginPattern("*");
        openConfig.addAllowedHeader("*");
        openConfig.addAllowedMethod("*");
        source.registerCorsConfiguration("/api/v1/evaluate", openConfig);

        CorsConfiguration restrictedConfig = new CorsConfiguration();
        restrictedConfig.setAllowCredentials(true);
        restrictedConfig.addAllowedOrigin(allowedOrigins);
        restrictedConfig.addAllowedHeader("*");
        restrictedConfig.addAllowedMethod("*");
        source.registerCorsConfiguration("/**", restrictedConfig);

        return source;
    }
}
