package com.example.constructionsite;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.shared.Registration;

public class ConsentGoogleMap extends VerticalLayout {

    private final CookieConsent consent;
    private Registration changeRegistration;

    public ConsentGoogleMap() {
        consent = CookieConsent.getCurrent();

        setPadding(false);
        setSpacing(false);
        setWidthFull();

        addClassName("consent-google-map");

        getElement().setAttribute(
                "role",
                "region"
        );
        getElement().setAttribute(
                "aria-label",
                getTranslation("map.iframe-title")
        );
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);

        changeRegistration = consent.addChangeListener(
                this::renderMap
        );

        renderMap();
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (changeRegistration != null) {
            changeRegistration.remove();
            changeRegistration = null;
        }

        super.onDetach(event);
    }

    private void renderMap() {
        removeAll();

        if (consent.isMapsAllowed()) {
            // The iframe is created only after consent.
            IFrame map = new IFrame(
                    CompanyInfo.MAPS_EMBED_URL
            );

            map.setWidthFull();
            map.setHeight("340px");
            map.addClassName("consent-map-frame");

            map.getElement().setAttribute(
                    "title",
                    getTranslation("map.iframe-title")
            );
            map.getElement().setAttribute(
                    "loading",
                    "lazy"
            );
            map.getElement().setAttribute(
                    "allowfullscreen",
                    true
            );
            map.getElement().setAttribute(
                    "referrerpolicy",
                    "strict-origin-when-cross-origin"
            );

            add(map);
            return;
        }

        Button settings = new Button(
                getTranslation("cookies.settings"),
                event -> consent.openSettings()
        );

        VerticalLayout placeholder = new VerticalLayout(
                new H2(
                        getTranslation("map.consent-title")
                ),
                new Paragraph(
                        getTranslation("map.consent-description")
                ),
                settings
        );

        placeholder.addClassName(
                "consent-map-placeholder"
        );
        placeholder.setWidthFull();

        add(placeholder);
    }
}
