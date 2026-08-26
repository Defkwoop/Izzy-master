package com.example.constructionsite;

import org.springframework.stereotype.Component;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;

/**
 * Makes Croatian the default site language for every new visitor
 * session, regardless of the browser's language setting. The header's
 * language toggle button can still switch a given session to English -
 * that choice sticks until the browser session ends (e.g. tab/browser
 * closed), at which point the next new session defaults back to
 * Croatian again.
 */
@Component
public class DefaultLocaleInitializer implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(sessionInitEvent ->
                sessionInitEvent.getSession().setLocale(TranslationProvider.CROATIAN));
    }
}