package com.dealer.inventory.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Role-based access control (RBAC):
 * <ul>
 *   <li>{@link Roles#USER} — tenant APIs only ({@code /dealers}, {@code /vehicles}) + HTTP Basic + {@code X-Tenant-Id}</li>
 *   <li>{@link Roles#GLOBAL_ADMIN} — tenant APIs + {@code /admin/**} (no tenant header required for admin routes)</li>
 * </ul>
 * Replace {@link InMemoryUserDetailsManager} in production.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers("/admin/**").hasRole(Roles.GLOBAL_ADMIN)
                        .requestMatchers("/dealers/**", "/dealers", "/vehicles/**", "/vehicles")
                                .hasAnyRole(Roles.USER, Roles.GLOBAL_ADMIN)
                        .anyRequest().denyAll()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .httpBasic(httpBasic -> {
                });
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        var user = User.builder()
                .username("user")
                .password(encoder.encode("password"))
                .roles(Roles.USER)
                .build();
        var admin = User.builder()
                .username("admin")
                .password(encoder.encode("password"))
                .roles(Roles.GLOBAL_ADMIN, Roles.USER)
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
