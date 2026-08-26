package com.example.constructionsite;

import org.springframework.dao.DataAccessException;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("admin/register")
@PageTitle("Register administrator | Izzy Gradnja Novak")
@AnonymousAllowed
public class AdminRegistrationView extends VerticalLayout
        implements BeforeEnterObserver {

    private final AdminRegistrationService registrationService;

    public AdminRegistrationView(
            AdminRegistrationService registrationService
    ) {
        this.registrationService = registrationService;

        addClassName("admin-auth-view");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(
                FlexComponent.JustifyContentMode.CENTER
        );

        TextField username = new TextField("Username");
        username.setRequired(true);
        username.setMinLength(3);
        username.setMaxLength(64);
        username.setHelperText(
                "Letters, numbers, dots, dashes and underscores"
        );

        PasswordField password = new PasswordField("Password");
        password.setRequired(true);
        password.setMinLength(12);
        password.setHelperText("At least 12 characters");

        PasswordField confirmPassword =
                new PasswordField("Confirm password");
        confirmPassword.setRequired(true);

        Button register = new Button(
                "Create administrator",
                event -> {
                    if (!password.getValue()
                            .equals(confirmPassword.getValue())) {
                        confirmPassword.setInvalid(true);
                        confirmPassword.setErrorMessage(
                                "Passwords do not match."
                        );
                        return;
                    }

                    try {
                        registrationService.registerFirstAdmin(
                                username.getValue(),
                                password.getValue()
                        );

                        Notification success = Notification.show(
                                "Administrator created. You can now sign in."
                        );
                        success.addThemeVariants(
                                NotificationVariant.LUMO_SUCCESS
                        );

                        UI.getCurrent().navigate(LoginView.class);
                    } catch (
                            IllegalArgumentException |
                            IllegalStateException exception
                    ) {
                        Notification failure =
                                Notification.show(exception.getMessage());
                        failure.addThemeVariants(
                                NotificationVariant.LUMO_ERROR
                        );
                    } catch (DataAccessException exception) {
                        Notification failure = Notification.show(
                                "Registration could not be completed. "
                                        + "Refresh the page and try again."
                        );
                        failure.addThemeVariants(
                                NotificationVariant.LUMO_ERROR
                        );
                    }
                }
        );

        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout card = new VerticalLayout(
                new H1("Register the first administrator"),
                new Paragraph(
                        "This setup page closes permanently after "
                                + "the first account is created."
                ),
                username,
                password,
                confirmPassword,
                register,
                new RouterLink("Back to sign in", LoginView.class)
        );

        card.addClassName("admin-auth-card");
        card.setAlignItems(FlexComponent.Alignment.STRETCH);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!registrationService.isRegistrationOpen()) {
            event.forwardTo(LoginView.class);
        }
    }
}