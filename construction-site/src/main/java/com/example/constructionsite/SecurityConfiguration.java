package com.example.constructionsite;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vaadin.flow.spring.security.VaadinWebSecurity;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                // Public site assets must be available before authentication.
                .requestMatchers(
                        PathRequest.toStaticResources().atCommonLocations()
                )
                .permitAll()
                .requestMatchers(
                        "/images/**",
                        "/styles.css",
                        "/icons/**",
                        "/fonts/**",
                        "/favicon.ico",
                        "/favicon.png",
                        "/manifest.webmanifest",
                        "/sw.js",
                        "/offline.html"
                )
                .permitAll()
        );

        // Vaadin secures all remaining routes; AdminView still requires ADMIN.
        super.configure(http);
        setLoginView(http, LoginView.class);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(AdminUserRepository repository) {
        return username -> repository
                .findByUsernameIgnoreCase(username.trim())
                .map(admin -> User.withUsername(admin.getUsername())
                        .password(admin.getPasswordHash())
                        .roles("ADMIN")
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Unknown administrator"
                        )
                );
    }
}
