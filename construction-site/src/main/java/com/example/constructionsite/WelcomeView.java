package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

@Route(value = "", layout = MainLayout.class)
@AnonymousAllowed
public class WelcomeView extends Div
        implements HasDynamicTitle {

    public WelcomeView(ProjectRepository db) {

        addClassName("iz-page");

        var photo = new Image(
                "/images/berek-1280.jpg",
                ""
        );

        photo.getElement()
                .setAttribute(
                        "srcset",
                        "/images/berek-640.jpg 640w, "
                        + "/images/berek-1280.jpg 1280w"
                )
                .setAttribute(
                        "sizes",
                        "(max-width: 760px) 94vw, "
                        + "(max-width: 1240px) 48vw, 600px"
                )
                .setAttribute("fetchpriority", "high")
                .setAttribute("width", "1280")
                .setAttribute("height", "960");

        var work = new RouterLink(
                t("iz.work") + " →",
                ProjectsView.class
        );

        add(
                box(
                        "iz-hero",
                        box(
                                "iz-intro",
                                new Span(
                                        "IZZY GRADNJA NOVAK · BEREK"
                                ),
                                new H1(t("iz.head")),
                                new Paragraph(t("iz.lead")),
                                box(
                                        "iz-actions",
                                        quote(),
                                        work
                                )
                        ),
                        photo
                )
        );

        add(
                new H2(t("iz.help")),
                box(
                        "iz-grid",
                        service("new", VaadinIcon.HOME),
                        service("renew", VaadinIcon.TOOLS),
                        service("build", VaadinIcon.BUILDING)
                )
        );

        var picks = db
                .findTop3ByVisibleTrueAndFeaturedTrueOrderByDisplayOrderAscIdAsc();

        if (!picks.isEmpty()) {

            add(
                    box(
                            "iz-section",
                            new H2(t("iz.selected")),
                            new RouterLink(
                                    t("featured.view-all") + " →",
                                    ProjectsView.class
                            )
                    ),
                    ProjectCardFactory.grid(
                            db, picks, true
                    )
            );
        }

        add(invitation());
    }

    private Div service(
            String key,
            VaadinIcon icon
    ) {

        var mark = icon.create();

        mark.getElement().setAttribute(
                "aria-hidden", "true"
        );

        return box(
                "iz-service",
                mark,
                box(
                        "iz-detail",
                        new H3(t("iz." + key)),
                        new Paragraph(t("iz." + key + ".text"))
                )
        );
    }

    @Override
    public String getPageTitle() {
        return t("page-title.welcome");
    }
}
