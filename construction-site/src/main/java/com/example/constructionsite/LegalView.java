package com.example.constructionsite;

import java.util.Set;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "legal/:document", layout = MainLayout.class)
@AnonymousAllowed
public class LegalView extends VerticalLayout
        implements BeforeEnterObserver, HasDynamicTitle {

    private final SiteLegalDetails details;
    private String document = "privacy";

    public LegalView(SiteLegalDetails details) {
        this.details = details;
        addClassName("legal-view");
        setWidthFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        document = event.getRouteParameters()
                .get("document")
                .orElse("");

        if (!Set.of(
                "privacy",
                "cookies",
                "company",
                "accessibility"
        ).contains(document)) {
            event.rerouteToError(NotFoundException.class);
            return;
        }

        removeAll();

        add(new H1(
                getTranslation(
                        "legal." + document + ".title"
                )
        ));

        switch (document) {
            case "privacy" ->
                privacy();
            case "cookies" ->
                cookies();
            case "company" ->
                company();
            case "accessibility" ->
                accessibility();
            default ->
                throw new IllegalStateException();
        }
    }

    private void privacy() {
        section(
                "legal.privacy.controller",
                CompanyInfo.LEGAL_NAME + "\n"
                + CompanyInfo.ADDRESS_LINE_1 + " "
                + CompanyInfo.ADDRESS_LINE_2 + "\n"
                + CompanyInfo.EMAIL + " · " + CompanyInfo.PHONE
        );

        section(
                "legal.privacy.data-heading",
                getTranslation("legal.privacy.data")
        );

        section(
                "legal.privacy.basis-heading",
                getTranslation("legal.privacy.basis")
        );

        section(
                "legal.privacy.recipients-heading",
                details.localized(
                        "site.privacy.recipients",
                        getLocale()
                )
        );

        section(
                "legal.privacy.transfers-heading",
                details.localized(
                        "site.privacy.transfers",
                        getLocale()
                )
        );

        section(
                "legal.privacy.retention-heading",
                details.localized(
                        "site.privacy.retention",
                        getLocale()
                )
        );

        section(
                "legal.privacy.logs-heading",
                getTranslation("legal.privacy.logs")
                + "\n"
                + details.localized(
                        "site.privacy.log-retention",
                        getLocale()
                )
        );

        section(
                "legal.privacy.maps-heading",
                getTranslation("legal.privacy.maps")
        );

        add(new Anchor(
                "https://policies.google.com/privacy",
                getTranslation("legal.privacy.google-policy")
        ));
        section(
                "legal.privacy.rights-heading",
                getTranslation("legal.privacy.rights")
        );

        add(new Anchor(
                "https://azop.hr/",
                "Agencija za zaštitu osobnih podataka (AZOP)"
        ));
    }

    private void cookies() {
        add(new Paragraph(
                getTranslation("legal.cookies.intro")
        ));

        section(
                "legal.cookies.session-heading",
                getTranslation("legal.cookies.session")
        );

        section(
                "legal.cookies.preferences-heading",
                getTranslation("legal.cookies.preferences")
        );
        section(
                "legal.cookies.external-heading",
                getTranslation("legal.cookies.external")
        );
    }

    private void company() {
        add(
                new Paragraph(CompanyInfo.LEGAL_NAME),
                new Paragraph(
                        CompanyInfo.ADDRESS_LINE_1
                        + " "
                        + CompanyInfo.ADDRESS_LINE_2
                ),
                new Anchor(
                        "mailto:" + CompanyInfo.EMAIL,
                        CompanyInfo.EMAIL
                ),
                new Anchor(
                        "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                        CompanyInfo.PHONE
                )
        );

        section(
                "legal.company.oib",
                details.value("site.legal.oib")
        );
        section(
                "legal.company.registry",
                details.value("site.legal.registry")
        );
        section(
                "legal.company.capital",
                details.value("site.legal.capital")
        );
        section(
                "legal.company.management",
                details.value("site.legal.management")
        );
        section(
                "legal.company.bank",
                details.value("site.legal.bank")
        );
    }

    private void accessibility() {
        add(
                new Paragraph(
                        getTranslation(
                                "legal.accessibility.intro"
                        )
                ),
                new Paragraph(
                        getTranslation(
                                "legal.accessibility.contact"
                        )
                ),
                new Anchor(
                        "mailto:" + CompanyInfo.EMAIL,
                        CompanyInfo.EMAIL
                ),
                new Anchor(
                        "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                        CompanyInfo.PHONE
                )
        );
    }

    private void section(String titleKey, String text) {
        Paragraph paragraph = new Paragraph(text);
        paragraph.addClassName("policy-text");

        add(
                new H2(getTranslation(titleKey)),
                paragraph
        );
    }

    @Override
    public String getPageTitle() {
        return getTranslation(
                "legal." + document + ".title"
        ) + " | " + CompanyInfo.NAME;
    }
}
