//package com.example.faithandseas.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .authorizeHttpRequests(auth -> auth
//                        // 1. Khách được phép xem danh sách và chi tiết bài viết
//                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/posts/**").permitAll()
//                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/artworks/**").permitAll()
//                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/collections/**").permitAll()
//                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/artists/**").permitAll()
//                        // 2. Các đường dẫn hệ thống và đăng nhập
//                        .requestMatchers("/", "/login/**", "/oauth2/**").permitAll()
//
//                        // 3. Chỉ Admin mới được vào luồng quản trị
//                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
//
//                        // 2. Cho phép xem Bộ sưu tập (MỚI THÊM)
//                        .requestMatchers("/api/collections/**").permitAll() // <--- THÊM DÒNG NÀY
//                        // 4. Các thao tác Like, Comment, Đăng bài (POST, PUT, DELETE) phải đăng nhập
//                        .anyRequest().authenticated()
//                )
//                .oauth2Login(oauth2 -> oauth2
//                        .loginPage("/login") // Trang login tùy chỉnh nếu có
//                        .defaultSuccessUrl("/api/auth/success", true)
//                );
//
//        return http.build();
//    }
//}
package com.example.faithandseas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // ❌ Tắt CSRF
                .csrf(csrf -> csrf.disable())

                // ❌ Tắt toàn bộ phân quyền – cho phép tất cả request
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )

                // ❌ Tắt luôn OAuth2 Login
                .oauth2Login(oauth2 -> oauth2.disable())

                // ❌ Nếu có formLogin thì tắt luôn
                .formLogin(form -> form.disable());

        return http.build();
    }
}
