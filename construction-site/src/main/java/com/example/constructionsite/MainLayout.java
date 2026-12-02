package com.example.constructionsite;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;

/**
 * Shared page shell: see-through header (logo + nav + language toggle) fixed to
 * the top, routed page content in the middle, a multi-column footer, and a
 * floating "Contact" button - all present on every page.
 */
@AnonymousAllowed
public class MainLayout extends VerticalLayout
                implements RouterLayout, AfterNavigationObserver {

        private final Div routerOutlet = new Div();
        private final AuthenticationContext authenticationContext;

        public MainLayout(
                        AuthenticationContext authenticationContext) {
                this.authenticationContext = authenticationContext;
                setSizeFull();
                setPadding(false);
                setSpacing(false);

                Anchor skip = new Anchor(
                                "#main-content",
                                getTranslation("accessibility.skip"));
                skip.addClassName("skip-link");
                skip.getElement().setAttribute("router-ignore", "");

                add(skip, buildHeader());

                routerOutlet.addClassName("router-outlet");
                routerOutlet.setId("main-content");
                routerOutlet.getElement().setAttribute("role", "main");
                routerOutlet.getElement().setAttribute("tabindex", "-1");
                routerOutlet.setWidthFull();
                add(routerOutlet);
                setFlexGrow(1, routerOutlet);

                add(buildFooter());
                add(CookieConsent.getCurrent());
                add(buildFloatingContactButton());
        }

        @Override
        public void showRouterLayoutContent(HasElement content) {
                routerOutlet.getElement().removeAllChildren();
                routerOutlet.getElement().appendChild(
                                content.getElement());
        }

        @Override
        public void afterNavigation(AfterNavigationEvent event) {
                UI.getCurrent().getPage().executeJs(
                                "document.documentElement.lang = $0",
                                UI.getCurrent().getLocale().getLanguage());
        }

        private HorizontalLayout buildHeader() {
                Image logo = new Image(
                                "/images/IzzyW2.png",
                                "Izzy Gradnja Novak Logo");
                logo.setHeight("40px");

                Span title = new Span(CompanyInfo.NAME);
                title.addClassName("brand-title");

                RouterLink branding = new RouterLink("", WelcomeView.class);

                branding.add(logo, title);
                branding.addClassName("branding");

                // The company name already supplies the link's accessible text.
                logo.setAlt("");

                RouterLink homeLink = new RouterLink(getTranslation("nav.home"), WelcomeView.class);
                RouterLink projectsLink = new RouterLink(getTranslation("nav.projects"), ProjectsView.class);
                RouterLink contactLink = new RouterLink(getTranslation("nav.contact"), ContactView.class);

                Button languageButton = new Button(getTranslation("language.switch"));
                languageButton.addClassName("language-switch-btn");
                languageButton.addClickListener(e -> toggleLanguage());

                HorizontalLayout nav = new HorizontalLayout(homeLink, projectsLink, contactLink, languageButton);
                nav.setAlignItems(FlexComponent.Alignment.CENTER);
                nav.addClassName("nav-links");
                nav.getElement().setAttribute("role", "navigation");
                nav.getElement().setAttribute(
                                "aria-label",
                                getTranslation("accessibility.navigation"));

                if (authenticationContext
                                .getAuthenticatedUser(UserDetails.class)
                                .isPresent()) {

                        nav.add(new RouterLink("Admin", AdminView.class));

                        Button logoutButton = new Button(
                                        "Sign out",
                                        event -> authenticationContext.logout());
                        logoutButton.addClassName("admin-logout-btn");
                        nav.add(logoutButton);
                }

                HorizontalLayout header = new HorizontalLayout(branding, nav);
                header.setWidthFull();
                header.setAlignItems(FlexComponent.Alignment.CENTER);
                header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
                header.addClassName("header-bar");
                header.getElement().setAttribute("role", "banner");
                return header;
        }

        /**
         * Swaps the site language between English and Croatian. The choice is saved
         * on the session (so it persists as you navigate) and the page is reloaded
         * so every component re-reads its text via getTranslation(...) in the new
         * language.
         */
        private void toggleLanguage() {
                Locale current = UI.getCurrent().getLocale();
                Locale newLocale = TranslationProvider.CROATIAN.getLanguage().equals(current.getLanguage())
                                ? TranslationProvider.ENGLISH
                                : TranslationProvider.CROATIAN;

                VaadinSession.getCurrent().setLocale(newLocale);
                UI.getCurrent().getPage().reload();
        }

        private VerticalLayout buildFooter() {
                Div hoursColumn = footerColumn(getTranslation("footer.hours-title"),
                                getTranslation("footer.hours-days"), getTranslation("footer.hours-weekend"));
                Div locationColumn = footerColumn(getTranslation("footer.location-title"),
                                CompanyInfo.ADDRESS_LINE_1, CompanyInfo.ADDRESS_LINE_2);
                Div contactColumn = footerColumn(getTranslation("footer.contact-title"),
                                getTranslation("contact.phone") + ": " + CompanyInfo.PHONE,
                                getTranslation("contact.email") + ": " + CompanyInfo.EMAIL);

                Div copyrightColumn = footerColumn(
                                CompanyInfo.LEGAL_NAME,
                                "© " + java.time.Year.now()
                                                + " — " + getTranslation("footer.copyright"));

                HorizontalLayout columns = new HorizontalLayout(hoursColumn, locationColumn, contactColumn,
                                copyrightColumn);
                columns.addClassName("footer-columns");
                columns.setWidthFull();

                HorizontalLayout legalLinks = new HorizontalLayout();
                legalLinks.addClassName("legal-links");
                legalLinks.setWidthFull();
legalLinks.getStyle().set("flex-wrap", "wrap");

                for (String document : java.util.List.of(
        "privacy",
        "company",
        "complaints",
        "accessibility")) {
                        legalLinks.add(
                                        new RouterLink(
                                                        getTranslation(
                                                                        "legal." + document + ".title"),
                                                        LegalView.class,
                                                        new RouteParameters(
                                                                        "document",
                                                                        document)));
                }

                Button cookieSettings = new Button(
                                getTranslation("cookies.settings"),
                                event -> CookieConsent.getCurrent().openSettings());

                cookieSettings.addThemeVariants(
                                ButtonVariant.LUMO_TERTIARY);
                cookieSettings.addClassName(
                                "cookie-settings-button");

                legalLinks.add(cookieSettings);

                VerticalLayout footer = new VerticalLayout(columns, legalLinks);

                footer.setPadding(true);
                footer.addClassName("site-footer");
                footer.getElement().setAttribute(
                                "role",
                                "contentinfo");

                return footer;
        }

        private Div footerColumn(String heading, String... lines) {
                Div column = new Div();
                column.addClassName("footer-column");
                column.add(new H2(heading));
                for (String line : lines) {
                        column.add(new Paragraph(line));
                }
                return column;
        }

        private Div buildFloatingContactButton() {
                Button contactButton = new Button(getTranslation("floating-contact.button"),
                                new Icon(VaadinIcon.PHONE));
                contactButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
                contactButton.addClickListener(e -> UI.getCurrent().navigate(ContactView.class));

                Div wrapper = new Div(contactButton);
                wrapper.addClassName("floating-contact-btn");
                return wrapper;
        }
}
