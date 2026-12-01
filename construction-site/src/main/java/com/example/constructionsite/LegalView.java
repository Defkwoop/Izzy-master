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

        private String document = "privacy";

        public LegalView() {
                addClassName("legal-view");
                setWidthFull();
        }

        @Override
        public void beforeEnter(BeforeEnterEvent event) {
                String requested = event.getRouteParameters()
                                .get("document").orElse("");

                if (!Set.of("privacy", "cookies", "company", "accessibility")
                                .contains(requested)) {
                        event.rerouteToError(NotFoundException.class);
                        return;
                }

                // Preserve the old cookies URL as an alias.
                document = "cookies".equals(requested)
                                ? "privacy"
                                : requested;

                removeAll();
                add(new H1(getTranslation(
                                "legal." + document + ".title")));

                switch (document) {
                        case "privacy" ->
                                privacyAndCookies();
                        case "company" ->
                                company();
                        case "accessibility" ->
                                accessibility();
                        default ->
                                throw new IllegalStateException();
                }
        }

        private void privacyAndCookies() {
                section("legal.privacy.controller",
                                CompanyInfo.LEGAL_NAME + "\n"
                                                + CompanyInfo.ADDRESS_LINE_1 + " "
                                                + CompanyInfo.ADDRESS_LINE_2 + "\n"
                                                + CompanyInfo.EMAIL + " · " + CompanyInfo.PHONE);

                translatedSection("legal.privacy.data");
                translatedSection("legal.privacy.basis");
                translatedSection("legal.privacy.recipients");
                translatedSection("legal.privacy.transfers");

                add(
                                new Anchor(
                                                "https://railway.com/legal/dpa",
                                                "Railway DPA"),
                                new Anchor(
                                                "https://railway.com/legal/privacy",
                                                "Railway privacy"),
                                new Anchor(
                                                "https://resend.com/legal/dpa",
                                                "Resend DPA"),
                                new Anchor(
                                                "https://resend.com/security",
                                                "Resend security and retention"),
                                new Anchor(
                                                "https://www.cloudflare.com/privacypolicy/",
                                                "Cloudflare"),
                                new Anchor(
                                                "https://policies.google.com/privacy",
                                                "Google"));
                translatedSection("legal.privacy.retention");

                section("legal.privacy.logs-heading",
                                getTranslation("legal.privacy.logs") + "\n"
                                                + getTranslation("legal.privacy.log-retention"));

                translatedSection("legal.privacy.maps");
                translatedSection("legal.privacy.rights");

                add(new Anchor(
                                "https://azop.hr/",
                                "Agencija za zaštitu osobnih podataka (AZOP)"));

                add(new Paragraph(
                                getTranslation("legal.cookies.intro")));

                translatedSection("legal.cookies.session");
                translatedSection("legal.cookies.preferences");
                translatedSection("legal.cookies.external");
        }

        private void company() {
                add(
                                new Paragraph(CompanyInfo.LEGAL_NAME),
                                new Paragraph(
                                                CompanyInfo.ADDRESS_LINE_1 + " "
                                                                + CompanyInfo.ADDRESS_LINE_2),
                                new Anchor(
                                                "mailto:" + CompanyInfo.EMAIL,
                                                CompanyInfo.EMAIL),
                                new Anchor(
                                                "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                                                CompanyInfo.PHONE));

                section("legal.company.oib", CompanyInfo.OIB);
                section("legal.company.registry", CompanyInfo.REGISTRY);
                section("legal.company.capital", CompanyInfo.CAPITAL);
                section("legal.company.management", CompanyInfo.MANAGEMENT);
                section("legal.company.bank", CompanyInfo.BANK);
        }

        private void accessibility() {
                add(
                                new Paragraph(
                                                getTranslation("legal.accessibility.intro")),
                                new Paragraph(
                                                getTranslation("legal.accessibility.contact")),
                                new Anchor(
                                                "mailto:" + CompanyInfo.EMAIL,
                                                CompanyInfo.EMAIL),
                                new Anchor(
                                                "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                                                CompanyInfo.PHONE));
        }

        private void translatedSection(String key) {
                section(key + "-heading", getTranslation(key));
        }

        private void section(String titleKey, String text) {
                Paragraph paragraph = new Paragraph(text);
                paragraph.addClassName("policy-text");

                add(new H2(getTranslation(titleKey)), paragraph);
        }

        @Override
        public String getPageTitle() {
                return getTranslation("legal." + document + ".title")
                                + " | " + CompanyInfo.NAME;
        }
}
