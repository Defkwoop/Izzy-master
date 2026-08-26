package com.example.constructionsite;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Admin sign in | Izzy Gradnja Novak")
@AnonymousAllowed
public class LoginView extends VerticalLayout
        implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView(AdminRegistrationService registrationService) {
        addClassName("admin-auth-view");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(
                FlexComponent.JustifyContentMode.CENTER
        );

        loginForm.setAction("login");
        loginForm.setForgotPasswordButtonVisible(false);

        VerticalLayout card = new VerticalLayout(
                new H1("Administrator sign in"),
                new Paragraph(
                        "Sign in to manage the projects and pictures "
                                + "shown on the website."
                ),
                loginForm
        );

        card.addClassName("admin-auth-card");
        card.setAlignItems(FlexComponent.Alignment.STRETCH);

        if (registrationService.isRegistrationOpen()) {
            card.add(
                    new Paragraph("No administrator exists yet."),
                    new RouterLink(
                            "Register the first administrator",
                            AdminRegistrationView.class
                    )
            );
        }

        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            loginForm.setError(true);
        }
    }
}