package com.example.constructionsite;

import java.util.List;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * "Projects" sub-page: a strict 3-per-row grid of current projects (pulled from
 * the database), followed by a list of services offered. Service names are
 * translated via the keys below; project names and descriptions come from the
 * database as entered.
 */
@Route(value = "projects", layout = MainLayout.class)
@AnonymousAllowed
public class ProjectsView extends VerticalLayout implements HasDynamicTitle {

    private static final List<String> SERVICE_KEYS = List.of(
            "services.new-residential",
            "services.commercial",
            "services.renovations",
            "services.structural",
            "services.site-development",
            "services.project-management"
    );

    public ProjectsView(ProjectRepository projectRepository) {
        addClassName("projects-view");

        add(new H1(getTranslation("projects.heading")));

        Div grid = new Div();
        grid.addClassName("project-grid");

        List<Project> projects = projectRepository
                .findByVisibleTrueOrderByDisplayOrderAscIdAsc();
        if (projects.isEmpty()) {
            grid.add(new Paragraph(getTranslation("projects.empty")));
        } else {
            for (Project project : projects) {
                grid.add(ProjectCardFactory.create(project));;
            }
        }
        add(grid);

        add(buildServicesSection());
    }

    @Override
    public String getPageTitle() {
        return getTranslation("page-title.projects");
    }

    private VerticalLayout buildServicesSection() {
        VerticalLayout section = new VerticalLayout();
        section.addClassName("services-section");

        section.add(new H2(getTranslation("services.heading")));

        UnorderedList list = new UnorderedList();
        list.addClassName("service-list");
        for (String key : SERVICE_KEYS) {
            list.add(new ListItem(getTranslation(key)));
        }
        section.add(list);

        return section;
    }
}
