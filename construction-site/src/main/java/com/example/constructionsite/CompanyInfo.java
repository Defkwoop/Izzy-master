package com.example.constructionsite;

/**
 * Central place for org details used across the site (footer, contact
 * page, map embed). Edit the values here once - they'll update
 * everywhere they're referenced.
 */
public final class CompanyInfo {

    private CompanyInfo() {
        // constants holder, not instantiable
    }

    public static final String NAME = "Izzy Gradnja Novak";
    public static final String LEGAL_NAME = "Izzy Gradnja Novak j.d.o.o.";

    // Address split into two lines so it can be displayed on two rows
    // wherever it's shown (footer, contact page). ADDRESS below is the
    // combined single-line version, still handy anywhere that needs the
    // full address as one string (e.g. building a maps query).
    public static final String ADDRESS_LINE_1 = "Berek 36,";
    public static final String ADDRESS_LINE_2 = "43232 Berek, Hrvatska";
    public static final String ADDRESS = ADDRESS_LINE_1 + ", " + ADDRESS_LINE_2;
    public static final String PHONE = "+385 98 135 1621";
    public static final String EMAIL = "info@izzygradnja.com";
    public static final String HOURS = "Pon-Pet: 8:00 - 17:00";

    public static final String FACEBOOK_URL = "https://facebook.com/";
    public static final String TWITTER_URL = "https://twitter.com/";
    public static final String LINKEDIN_URL = "https://linkedin.com/";

    // Google Maps "embed via URL" - no API key needed for this basic form.
    // Replace the address in the "q=" parameter with your real address
    // (spaces as "+"), or generate a richer embed code from
    // Google Maps > Share > Embed a map, and paste just the src="..." URL here.
    public static final String MAPS_EMBED_URL =
            "https://www.google.com/maps?q=Berek+36,+43232+Berek,+Hrvatska&output=embed";
}