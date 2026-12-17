package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

@AnonymousAllowed
public class SiteError extends Div
        implements HasErrorParameter<Exception> {

    @Override
    public int setErrorParameter(
            BeforeEnterEvent event,
            ErrorParameter<Exception> error
    ) {

        org.slf4j.LoggerFactory
                .getLogger(SiteError.class)
                .error(
                        "Navigation failure: {}",
                        error.getCaughtException()
                                .getClass().getName()
                );

        removeAll();

        add(
                new H1(t("iz.problem")),
                new Anchor("/", t("nav.home"))
        );

        return 500;
    }
}
