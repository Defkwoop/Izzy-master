package com.example.constructionsite;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.spring.security.AuthenticationContext;

/**
 * Shared page shell: see-through header (logo + nav + language toggle)
 * fixed to the top, routed page content in the middle, a multi-column
 * footer, and a floating "Contact" button - all present on every page.
 */
public class MainLayout extends VerticalLayout implements RouterLayout {

    private final Div routerOutlet = new Div();
    private final AuthenticationContext authenticationContext;

    public MainLayout(
        AuthenticationContext authenticationContext
    ) {
    this.authenticationContext = authenticationContext;
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        add(buildHeader());

        routerOutlet.addClassName("router-outlet");
        routerOutlet.setWidthFull();
        add(routerOutlet);
        setFlexGrow(1, routerOutlet);

        add(buildFooter());
        add(buildFloatingContactButton());
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        routerOutlet.getElement().appendChild(content.getElement());
    }

    private HorizontalLayout buildHeader() {
        Image logo = new Image("images/IzzyW2.png", "Izzy Gradnja Novak Logo");
        logo.setHeight("40px");

        H1 title = new H1(CompanyInfo.NAME);
        title.addClassName("brand-title");

        HorizontalLayout branding = new HorizontalLayout(logo, title);
        branding.setAlignItems(FlexComponent.Alignment.CENTER);
        branding.addClassName("branding");
        // Clicking the logo/company name takes you back to the homepage.
        branding.getStyle().set("cursor", "pointer");
        branding.getElement().addEventListener("click", e -> UI.getCurrent().navigate(WelcomeView.class));

        RouterLink homeLink = new RouterLink(getTranslation("nav.home"), WelcomeView.class);
        RouterLink projectsLink = new RouterLink(getTranslation("nav.projects"), ProjectsView.class);
        RouterLink contactLink = new RouterLink(getTranslation("nav.contact"), ContactView.class);

        Button languageButton = new Button(getTranslation("language.switch"));
        languageButton.addClassName("language-switch-btn");
        languageButton.addClickListener(e -> toggleLanguage());

        HorizontalLayout nav = new HorizontalLayout(homeLink, projectsLink, contactLink, languageButton);
        nav.setAlignItems(FlexComponent.Alignment.CENTER);
        nav.addClassName("nav-links");

        if (authenticationContext
        .getAuthenticatedUser(UserDetails.class)
        .isPresent()) {

        nav.add(new RouterLink("Admin", AdminView.class));

        Button logoutButton = new Button(
            "Sign out",
            event -> authenticationContext.logout()
        );
        logoutButton.addClassName("admin-logout-btn");
        nav.add(logoutButton);
        }

        HorizontalLayout header = new HorizontalLayout(branding, nav);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.addClassName("header-bar");
        return header;
    }

    /**
     * Swaps the site language between English and Croatian. The choice is
     * saved on the session (so it persists as you navigate) and the page
     * is reloaded so every component re-reads its text via
     * getTranslation(...) in the new language.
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
                CompanyInfo.HOURS, getTranslation("footer.hours-weekend"));
        Div locationColumn = footerColumn(getTranslation("footer.location-title"),
                CompanyInfo.ADDRESS_LINE_1, CompanyInfo.ADDRESS_LINE_2);
        Div contactColumn = footerColumn(getTranslation("footer.contact-title"),
                getTranslation("contact.phone") + ": " + CompanyInfo.PHONE,
                getTranslation("contact.email") + ": " + CompanyInfo.EMAIL);

        Paragraph copyright = new Paragraph(
                "\u00A9 " + java.time.Year.now() + " " + CompanyInfo.LEGAL_NAME
                        + ". " + getTranslation("footer.copyright"));
        copyright.addClassName("footer-copyright");

        Div copyrightColumn = new Div(copyright);
        copyrightColumn.addClassName("footer-column");

        HorizontalLayout columns = new HorizontalLayout(hoursColumn, locationColumn, contactColumn, copyrightColumn);
        columns.addClassName("footer-columns");
        columns.setWidthFull();

        VerticalLayout footer = new VerticalLayout(columns);
        footer.setPadding(true);
        footer.addClassName("site-footer");
        return footer;
    }

    private Div footerColumn(String heading, String... lines) {
        Div column = new Div();
        column.addClassName("footer-column");
        column.add(new H4(heading));
        for (String line : lines) {
            column.add(new Paragraph(line));
        }
        return column;
    }

    private Div buildFloatingContactButton() {
        Button contactButton = new Button(getTranslation("floating-contact.button"), new Icon(VaadinIcon.PHONE));
        contactButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        contactButton.addClickListener(e -> UI.getCurrent().navigate(ContactView.class));

        Div wrapper = new Div(contactButton);
        wrapper.addClassName("floating-contact-btn");
        return wrapper;
    }
}