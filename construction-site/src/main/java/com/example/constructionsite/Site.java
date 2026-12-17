package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

final class Site {

    static String t(String key) {
        return UI.getCurrent().getTranslation(key);
    }

    static Div box(String css, Component... children) {
        Div d = new Div(children);
        d.addClassName(css);
        return d;
    }

    static RouterLink quote() {
        var a = new RouterLink(
                t("contact.get-quote"),
                ContactView.class
        );

        a.addClassName("iz-cta");
        return a;
    }

    static Anchor phone() {
        return new Anchor(
                "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                CompanyInfo.PHONE
        );
    }

    static Anchor mail() {
        return new Anchor(
                "mailto:" + CompanyInfo.EMAIL,
                CompanyInfo.EMAIL
        );
    }

    static RouterLink legal(String doc) {
        return new RouterLink(
                t("legal." + doc + ".title"),
                LegalView.class,
                new RouteParameters("document", doc)
        );
    }

    static Div invitation() {
        return box(
                "iz-band",
                new H2(t("iz.plan")),
                new Paragraph(t("iz.tell")),
                quote()
        );
    }
}
