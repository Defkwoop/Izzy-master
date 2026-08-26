package com.example.constructionsite;

import java.io.ByteArrayInputStream;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;

/**
 * Builds the same database-backed card for both public pages.
 */
final class ProjectCardFactory {

    private ProjectCardFactory() {
    }

    static VerticalLayout create(Project project) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("project-card");

        if (project.hasImage()) {
            byte[] imageData = project.getImageData();

            String fileName
                    = project.getImageFileName() == null
                    ? "project-image"
                    : project.getImageFileName();

            StreamResource resource = new StreamResource(
                    fileName,
                    () -> new ByteArrayInputStream(imageData)
            );
            resource.setContentType(
                    project.getImageContentType()
            );

            Image image = new Image(
                    resource,
                    project.getName()
            );
            image.addClassName("project-card-image");
            image.getStyle().set(
                    "height",
                    project.getImageHeight() + "px"
            );
            image.getStyle().set(
                    "object-position",
                    project.getImagePosition()
            );
            card.add(image);
        }

        card.add(
                new H3(project.getName()),
                new Paragraph(project.getDescription())
        );

        return card;
    }

}
