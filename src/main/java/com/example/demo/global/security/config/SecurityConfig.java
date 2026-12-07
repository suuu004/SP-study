package com.example.demo.global.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth
                        -> auth.requestMatchers(  // 로그인 없이 허용할 것
                            "/api/v1/health",
                            "/api/v1/products/**",
                            "/api/v1/users/*/collections",
                            "/oauth2/**",
                            "/login/**"
                        ).permitAll()
                .anyRequest().authenticated()
        ).oauth2Login(oauth2 -> {}).build();
    }
}
