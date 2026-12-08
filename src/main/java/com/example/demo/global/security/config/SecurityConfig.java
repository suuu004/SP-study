package com.example.demo.global.security.config;

import com.example.demo.global.security.oauth.CustomOidcUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOidcUserService customOidcUserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomOidcUserService customOidcUserService) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers(  // 로그인 없이 허용할 것
                        "/error",
                        "/api/v1/health",
                        "/api/v1/products/**",
                        "/api/v1/users/*/collections",
                        "/oauth2/**",
                        "/login/**"
                ).permitAll()
                .anyRequest().authenticated()
        ).oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(userInfo -> userInfo
                        .oidcUserService(customOidcUserService)
                ).defaultSuccessUrl("/api/v1/health", true) // 임시
        ).build();
    }
}
