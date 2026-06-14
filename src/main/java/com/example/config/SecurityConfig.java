package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // 禁用 CSRF
                .authorizeHttpRequests(auth -> auth
                        // 1. 把所有静态资源和接口彻底放行，确保跳转不会被拦截
                        .requestMatchers("/", "/login.html","/register.html","/api/register" , "/api/login","/api/**", "/css/**", "/js/**", "/*.html").permitAll()
                        .anyRequest().authenticated()
                )
                // 2. 告诉 Security 不要主动拦截登录路径
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/perform_login") // 随便写个名字，避开你的 /api/login
                        .permitAll()
                )
                // 3. 允许同源框架嵌套
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}