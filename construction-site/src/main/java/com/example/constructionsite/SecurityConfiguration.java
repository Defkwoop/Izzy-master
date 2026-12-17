package com.example.constructionsite;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

        private final AbuseProtection abuseProtection;
        private final String proxySecret;

        public SecurityConfiguration(
                        AbuseProtection abuseProtection,
                        @Value("${site.proxy-secret:}") String proxySecret) {
                this.abuseProtection = abuseProtection;
                this.proxySecret = proxySecret;
        }

        @Bean
        SecurityFilterChain securityFilterChain(
                        HttpSecurity http) throws Exception {

                http.authorizeHttpRequests(authorize -> authorize
                                .requestMatchers(HttpMethod.GET, "/healthz")
                                .permitAll()
                                .requestMatchers(
                                                PathRequest.toStaticResources()
                                                                .atCommonLocations())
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
                                                "/offline.html")
                                .permitAll());

                http.with(
                                VaadinSecurityConfigurer.vaadin(),
                                vaadin -> vaadin.loginView(LoginView.class));

                http.addFilterBefore(
                                new LoginThrottleFilter(
                                                abuseProtection,
                                                proxySecret),
                                UsernamePasswordAuthenticationFilter.class);

                http.headers(headers -> headers
                                .contentSecurityPolicy(policy -> policy.policyDirectives(
                                                "object-src 'none'; frame-src 'self' https://www.google.com https://maps.google.com; "
                                                                + "base-uri 'self'; "
                                                                + "frame-ancestors 'none'; "
                                                                + "form-action 'self'"))
                                .referrerPolicy(policy -> policy.policy(
                                                ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                                .addHeaderWriter(new StaticHeadersWriter(
                                                "Permissions-Policy",
                                                "camera=(), microphone=(), geolocation=()"))
                                .frameOptions(options -> options.deny()));

                return http.build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        UserDetailsService userDetailsService(
                        AdminUserRepository repository) {
                return username -> repository
                                .findByUsernameIgnoreCase(username.trim())
                                .map(admin -> User
                                                .withUsername(admin.getUsername())
                                                .password(admin.getPasswordHash())
                                                .roles("ADMIN")
                                                .build())
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "Unknown administrator"));
        }
}
