package com.dailyflow.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Cau hinh bao mat Spring Security.
 *
 * Giai doan hien tai:
 * - /api/v1/health: cho phep truy cap khong can xac thuc de kiem tra he thong
 * - /api/v1/auth/**: cho phep dang ky va dang nhap
 * - Con lai: yeu cau xac thuc (se tich hop JWT o buoc tiep theo)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
            // Thieu/sai token -> 401 JSON thay vi 403 rong
            .exceptionHandling(eh -> eh.authenticationEntryPoint((req, res, ex) -> {
                res.setStatus(401);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"status\":401,\"message\":\"Chua dang nhap hoac token khong hop le\"}");
            }))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            // Tat CSRF vi dung JWT (stateless)
            .csrf(AbstractHttpConfigurer::disable)
            // Khong dung session, moi request tu xac thuc bang token
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Cho phep kiem tra suc khoe he thong
                .requestMatchers("/api/v1/health").permitAll()
                // Cho phep dang ky va dang nhap
                .requestMatchers("/api/v1/auth/**").permitAll()
                // Moi request khac can xac thuc
                .anyRequest().authenticated()
            );
        return http.build();
    }

    /**
     * BCrypt de ma hoa mat khau nguoi dung.
     * TV1 dung trong AuthService khi luu mat khau.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
