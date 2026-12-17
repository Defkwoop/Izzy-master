package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

@Route(value = "projects", layout = MainLayout.class)
@AnonymousAllowed
public class ProjectsView extends Div
        implements HasDynamicTitle {

    public ProjectsView(ProjectRepository db) {

        addClassName("iz-page");

        var rows = db
                .findAllByVisibleTrueOrderByDisplayOrderAscIdAsc();

        add(
                new H1(t("iz.works")),
                new Paragraph(
                        t(rows.isEmpty()
                                ? "projects.empty"
                                : "iz.works.text")
                )
        );

        if (!rows.isEmpty()) {

            add(
                    ProjectCardFactory.grid(
                            db, rows, false
                    )
            );
        }

        add(invitation());
    }

    @Override
    public String getPageTitle() {
        return t("page-title.projects");
    }
}
