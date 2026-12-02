package com.example.constructionsite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.vaadin.flow.spring.security.NavigationAccessControlConfigurer;

@Configuration
public class AdminSetupSecurityConfiguration {

    @Bean
    static NavigationAccessControlConfigurer navigationAccessControlConfigurer() {
        return new NavigationAccessControlConfigurer()
                .withAnnotatedViewAccessChecker()
                .withNavigationAccessChecker(context -> {
                    if (AdminRegistrationView.class.isAssignableFrom(
                            context.getNavigationTarget())) {
                        return context.deny(
                                "Administrator registration is closed.");
                    }

                    return context.neutral();
                });
    }
}