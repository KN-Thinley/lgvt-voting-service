package com.lgvt.voting_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private JwtFilter jwtAuthenticationFilter;

  public SecurityConfig(JwtFilter jwtAuthenticationFilter) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable()) // Disable CSRF for simplicity
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/api/voting/update/{id}",
                "/api/voting/create",
                "/api/voting/delete/{id}", "/api/voting/get/{id}", "/api/voting/get/all")
            .hasAuthority("SUPER_ADMIN")
            .requestMatchers("/api/voting/active", "/api/voting/exists/{id}", "/api/voting/vote/**", "/api/voting/vote",
                "/api/voting/evm-votes/**", "/api/voting/demographics/**")
            .permitAll()
            .anyRequest().authenticated());
    http.addFilterBefore(jwtAuthenticationFilter,
        org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class);
    return http.build();
  }
}
