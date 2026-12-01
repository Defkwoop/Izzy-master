package com.example.constructionsite;

import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.shared.Registration;

public class CookieConsent extends Div {

    private static final String STORAGE_KEY = "izzy-consent-v1";

    private static final int CONSENT_VERSION = 1;

    private static final long REMEMBER_MILLIS = 180L * 24 * 60 * 60 * 1000;

    private final Dialog dialog = new Dialog();
    private final Checkbox mapsField = new Checkbox();
    private final List<Runnable> listeners = new ArrayList<>();

    private boolean mapsAllowed;
    private long revision;

    public static CookieConsent getCurrent() {
        UI ui = UI.getCurrent();

        if (ui == null) {
            throw new IllegalStateException(
                    "Cookie settings require a current UI.");
        }

        CookieConsent consent = ComponentUtil.getData(
                ui,
                CookieConsent.class);

        if (consent == null) {
            consent = new CookieConsent();

            ComponentUtil.setData(
                    ui,
                    CookieConsent.class,
                    consent);
        }

        return consent;
    }

    private CookieConsent() {
        addClassName("cookie-consent-host");

        dialog.setHeaderTitle(
                getTranslation("cookies.title"));
        dialog.setWidth("min(92vw, 600px)");
        dialog.setCloseOnOutsideClick(false);
        dialog.setCloseOnEsc(true);

        Checkbox necessary = new Checkbox(
                getTranslation("cookies.necessary"));
        necessary.setValue(true);
        necessary.setEnabled(false);

        mapsField.setLabel(
                getTranslation("cookies.maps"));

        RouterLink privacy = new RouterLink(
                getTranslation("legal.privacy.title"),
                LegalView.class,
                new RouteParameters(
                        "document",
                        "privacy"));

        privacy.getElement().addEventListener(
                "click",
                event -> dialog.close());

        Button accept = new Button(
                getTranslation("cookies.accept"),
                event -> saveChoice(true));

        Button reject = new Button(
                getTranslation("cookies.reject"),
                event -> saveChoice(false));

        Button save = new Button(
                getTranslation("cookies.save"),
                event -> saveChoice(
                        mapsField.getValue()));

        // Accepting and rejecting have equal visual prominence.
        accept.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);
        reject.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout actions = new HorizontalLayout(
                accept,
                reject,
                save);
        actions.addClassName("cookie-choice-buttons");
        actions.setWidthFull();
        actions.getStyle().set("flex-wrap", "wrap");

        VerticalLayout content = new VerticalLayout(
                new Paragraph(
                        getTranslation("cookies.description")),
                necessary,
                mapsField,
                privacy,
                actions);

        content.setPadding(false);
        dialog.add(content);
        add(dialog);
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);

        installStorageListener();
        readChoice(false);
    }

    public boolean isMapsAllowed() {
        return mapsAllowed;
    }

    public Registration addChangeListener(
            Runnable listener) {
        listeners.add(listener);

        return () -> listeners.remove(listener);
    }

    public void openSettings() {
        mapsField.setValue(mapsAllowed);
        dialog.open();
    }

    @ClientCallable
    public void reloadConsent() {
        readChoice(false);
    }

    private void updateMaps(boolean allowed) {
        if (mapsAllowed == allowed) {
            return;
        }

        mapsAllowed = allowed;

        for (Runnable listener : new ArrayList<>(listeners)) {
            listener.run();
        }
    }

    private void saveChoice(boolean allowed) {
        revision++;

        getElement().executeJs(
                """
                        const now = Date.now();

                        const record = JSON.stringify({
                            version: $1,
                            maps: $2,
                            chosenAt: now,
                            expiresAt: now + $3
                        });

                        // Also retain the choice for this page if storage is blocked.
                        this.__izzyConsentValue = record;

                        try {
                            localStorage.setItem($0, record);
                        } catch (error) {
                            // The current page still honors the visitor's choice.
                        }
                        """,
                STORAGE_KEY,
                CONSENT_VERSION,
                allowed,
                REMEMBER_MILLIS);

        updateMaps(allowed);
        dialog.close();
    }

    private void readChoice(boolean showPopupIfUnknown) {
        long requestRevision = ++revision;

        getElement().executeJs(
                """
                        let raw = this.__izzyConsentValue || null;

                        try {
                            raw = localStorage.getItem($0);
                        } catch (error) {
                            // Use this page's choice if storage is inaccessible.
                        }

                        if (!raw) {
                            this.__izzyConsentValue = null;
                            return "unknown";
                        }

                        try {
                            const data = JSON.parse(raw);

                            if (
                                data.version === $1 &&
                                typeof data.maps === "boolean" &&
                                Number.isFinite(data.expiresAt) &&
                                data.expiresAt > Date.now()
                            ) {
                                this.__izzyConsentValue = raw;
                                return data.maps ? "allowed" : "rejected";
                            }
                        } catch (error) {
                            // Invalid saved data provides no permission.
                        }

                        this.__izzyConsentValue = null;

                        try {
                            localStorage.removeItem($0);
                        } catch (error) {
                            // Storage may be inaccessible.
                        }

                        return "unknown";
                        """,
                STORAGE_KEY,
                CONSENT_VERSION).then(String.class, choice -> {
                    if (requestRevision != revision) {
                        return;
                    }

                    updateMaps("allowed".equals(choice));

                    if (showPopupIfUnknown
                            && "unknown".equals(choice)
                            && !dialog.isOpened()) {
                        openSettings();
                    }
                });
    }

    private void installStorageListener() {
        getElement().executeJs(
                """
                        if (this.__izzyStorageHandler) {
                            window.removeEventListener(
                                "storage",
                                this.__izzyStorageHandler
                            );
                        }

                        this.__izzyStorageHandler = event => {
                            if (!this.isConnected) {
                                window.removeEventListener(
                                    "storage",
                                    this.__izzyStorageHandler
                                );
                                return;
                            }

                            if (event.key === $0 || event.key === null) {
                                this.__izzyConsentValue = null;
                                this.$server.reloadConsent();
                            }
                        };

                        window.addEventListener(
                            "storage",
                            this.__izzyStorageHandler
                        );
                        """,
                STORAGE_KEY);
    }
}
