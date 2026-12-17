package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.userdetails.UserDetails;

@AnonymousAllowed
public class MainLayout extends Div
        implements RouterLayout, AfterNavigationObserver {

    private final Div outlet = new Div();
    private final Div nav = new Div();

    private final Button menu =
            new Button(VaadinIcon.MENU.create());

    public MainLayout(AuthenticationContext auth) {

        addClassName("iz-site");

        var skip = new Anchor(
                "#main-content",
                t("accessibility.skip")
        );

        skip.addClassName("skip-link");

        skip.getElement().setAttribute(
                "router-ignore", ""
        );

        skip.getElement().executeJs(
                "this.onclick=e=>{e.preventDefault();"
                + "const m=document.getElementById('main-content');"
                + "m.focus();m.scrollIntoView()}"
        );

        outlet.setId("main-content");

        outlet.getElement()
                .setAttribute("role", "main")
                .setAttribute("tabindex", "-1");

        var brand = new RouterLink(
                "",
                WelcomeView.class
        );

        brand.add(
                new Image("/images/izzy-128.png", ""),
                new Span(CompanyInfo.NAME)
        );

        brand.addClassName("iz-brand");

        nav.setId("iz-nav");

        nav.getElement()
                .setAttribute("role", "navigation")
                .setAttribute(
                        "aria-label",
                        t("accessibility.navigation")
                );

        nav.add(
                new RouterLink(
                        t("nav.home"),
                        WelcomeView.class
                ),
                new RouterLink(
                        t("nav.projects"),
                        ProjectsView.class
                ),
                new RouterLink(
                        t("nav.contact"),
                        ContactView.class
                )
        );

        if (auth.getAuthenticatedUser(
                UserDetails.class).isPresent()) {

            nav.add(
                    new RouterLink(
                            "Admin",
                            AdminView.class
                    ),
                    new Button(
                            t("iz.out"),
                            e -> auth.logout()
                    )
            );
        }

        menu.getElement()
                .setAttribute("aria-label", t("iz.menu"))
                .setAttribute("aria-controls", "iz-nav");

        menu.addClickListener(
                e -> expand(!nav.hasClassName("opened"))
        );

        menu.addClassName("iz-menu");

        boolean hr = t("language.switch").equals("EN");

        var lang = new Button(
                hr ? "HR / EN" : "EN / HR",
                e -> {
                    VaadinSession.getCurrent().setLocale(
                            hr
                                    ? TranslationProvider.ENGLISH
                                    : TranslationProvider.CROATIAN
                    );

                    UI.getCurrent().getPage().reload();
                }
        );

        lang.getElement().setAttribute(
                "aria-label",
                hr
                        ? "HR / EN — English"
                        : "EN / HR — Hrvatski"
        );

        var top = box(
                "iz-top",
                box(
                        "iz-bar",
                        brand,
                        lang,
                        menu,
                        nav,
                        quote()
                )
        );

        top.getElement().setAttribute(
                "role", "banner"
        );

        var consent = CookieConsent.getCurrent();

        var foot = box(
                "iz-foot",
                box(
                        "iz-line",
                        new Span(
                                "© " + java.time.Year.now()
                                + " " + CompanyInfo.LEGAL_NAME
                        ),
                        new Span(CompanyInfo.ADDRESS),
                        phone(),
                        mail()
                ),
                box(
                        "iz-line",
                        legal("privacy"),
                        legal("company"),
                        legal("complaints"),
                        legal("accessibility"),
                        new Button(
                                t("cookies.settings"),
                                e -> consent.openSettings()
                        )
                )
        );

        foot.getElement().setAttribute(
                "role", "contentinfo"
        );

        Anchor call = phone();
        call.setText(t("iz.call"));

        add(
                skip,
                top,
                outlet,
                foot,
                consent,
                box("iz-dock", call, quote())
        );
    }

    private void expand(boolean open) {
        nav.getClassNames().set("opened", open);

        menu.getElement().setAttribute(
                "aria-expanded",
                Boolean.toString(open)
        );
    }

    @Override
    public void showRouterLayoutContent(
            HasElement content
    ) {
        outlet.getElement().removeAllChildren();

        outlet.getElement().appendChild(
                content.getElement()
        );
    }

    @Override
    public void afterNavigation(
            AfterNavigationEvent event
    ) {
        expand(false);

        String path = event.getLocation().getPath();

        nav.getChildren()
                .filter(RouterLink.class::isInstance)
                .map(RouterLink.class::cast)
                .forEach(a -> {
                    if (a.getHref().equals(path)) {
                        a.getElement().setAttribute(
                                "aria-current", "page"
                        );
                    } else {
                        a.getElement().removeAttribute(
                                "aria-current"
                        );
                    }
                });

        UI.getCurrent().getPage().executeJs(
                "document.documentElement.lang=$0",
                getLocale().getLanguage()
        );
    }
}
