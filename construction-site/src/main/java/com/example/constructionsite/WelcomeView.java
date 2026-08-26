package com.example.constructionsite;

import java.util.List;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Landing page: hero (background photo + 2 call-to-action buttons),
 * then a Featured Projects section, then a Trusted Partners section.
 *
 * Note: Project names/descriptions come from the database as entered,
 * so they are not automatically translated - only the surrounding page
 * text (headings, buttons, etc.) switches language.
 */
@Route(value = "", layout = MainLayout.class)
@AnonymousAllowed
public class WelcomeView extends VerticalLayout implements HasDynamicTitle {

    public WelcomeView(ProjectRepository projectRepository) {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("welcome-page");

        add(buildHero());
        add(buildFeaturedProjects(projectRepository));
        add(buildTrustedPartners());
    }

    private VerticalLayout buildHero() {
        VerticalLayout hero = new VerticalLayout();
        hero.setSizeFull();
        hero.setAlignItems(Alignment.CENTER);
        hero.setJustifyContentMode(JustifyContentMode.CENTER);
        hero.addClassName("welcome-view");
        hero.getStyle().set(
        "background-image",
        "url('/images/PozadinaV3.png')"
            );

        Image logo = new Image(
        "/images/IzzyW2.png",
        "Izzy Gradnja Novak Logo");
        logo.setWidth("220px");
        logo.addClassName("welcome-logo");

        H1 welcomeText = new H1(getTranslation("welcome.heading"));

        Paragraph tagline = new Paragraph(getTranslation("welcome.tagline"));
        tagline.addClassName("tagline");

        Button exploreButton = new Button(getTranslation("welcome.explore-projects"));
        exploreButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        exploreButton.addClickListener(e -> UI.getCurrent().navigate(ProjectsView.class));

        Button startButton = new Button(getTranslation("welcome.start-project"));
        startButton.addThemeVariants(ButtonVariant.LUMO_LARGE);
        startButton.addClassName("hero-secondary-btn");
        startButton.addClickListener(e -> UI.getCurrent().navigate(ContactView.class));

        HorizontalLayout heroButtons = new HorizontalLayout(exploreButton, startButton);
        heroButtons.addClassName("hero-buttons");

        VerticalLayout content = new VerticalLayout(logo, welcomeText, tagline, heroButtons);
        content.setAlignItems(Alignment.CENTER);
        content.addClassName("welcome-content");

        hero.add(content);
        return hero;
    }

    private VerticalLayout buildFeaturedProjects(ProjectRepository projectRepository) {
        VerticalLayout section = new VerticalLayout();
        section.addClassName("featured-projects");
        section.setAlignItems(Alignment.CENTER);

        section.add(new H2(getTranslation("featured.heading")));
        section.add(new Paragraph(getTranslation("featured.subheading")));

        FlexLayout cardContainer = new FlexLayout();
        cardContainer.addClassName("project-cards");

        List<Project> featured = projectRepository.findByFeaturedTrueAndVisibleTrueOrderByIdAsc();
        if (featured.isEmpty()) {
            cardContainer.add(new Paragraph(getTranslation("featured.empty")));
        } else {
            for (Project project : featured) {
                cardContainer.add(ProjectCardFactory.create(project));
            }
        }
        section.add(cardContainer);

        Button viewAllButton = new Button(getTranslation("featured.view-all"));
        viewAllButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewAllButton.addClickListener(e -> UI.getCurrent().navigate(ProjectsView.class));
        section.add(viewAllButton);

        return section;
    }

    private VerticalLayout buildTrustedPartners() {
        VerticalLayout section = new VerticalLayout();
        section.addClassName("trusted-partners");
        section.setAlignItems(Alignment.CENTER);

        section.add(new H2(getTranslation("partners.heading")));

        HorizontalLayout logos = new HorizontalLayout(
                partnerBadge("Partner One"),
                partnerBadge("Partner Two"),
                partnerBadge("Partner Three"),
                partnerBadge("Partner Four")
        );
        logos.addClassName("partner-logos");

        section.add(logos);
        return section;
    }

    private Div partnerBadge(String label) {
        Div badge = new Div();
        badge.setText(label);
        badge.addClassName("partner-logo");
        return badge;
    }
    @Override
    public String getPageTitle() {
        return getTranslation("page-title.welcome");
    }
}