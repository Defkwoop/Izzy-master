package com.example.constructionsite;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Viewport;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.Theme;

/**
 * Entry point for the whole app.
 *
 * - @SpringBootApplication turns this into a runnable Spring Boot app: it
 *   starts the embedded Tomcat server and scans this package for
 *   components (our views, layout, etc.).
 * - AppShellConfigurator marks this class as the place to configure the
 *   HTML "shell" Vaadin generates (page title, theme, viewport, etc.).
 * - @Theme("constructiontheme") tells Vaadin to load the custom styling
 *   found in src/main/frontend/themes/constructiontheme/.
 * - @Viewport makes sure phones render the page at their real screen
 *   width instead of zoomed-out desktop scale, and still allow the user
 *   to pinch-zoom if they want to.
 */
@SpringBootApplication
@Theme("constructiontheme")
@Viewport(
        "width=device-width, minimum-scale=1, "
                + "initial-scale=1, user-scalable=yes"
)
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addFavIcon(
                "icon",
                "/images/IzzyW2.png",
                "32x32"
        );
    }
    @Bean
@ConditionalOnProperty(
        name = "admin.reset",
        havingValue = "true"
)
CommandLineRunner resetAdministrator(
        AdminUserRepository repository
) {
    return arguments -> {
        repository.deleteAll();
        repository.flush();
        System.out.println(
                "Administrator accounts removed. "
                        + "Open /admin/register."
        );
    };
}
}