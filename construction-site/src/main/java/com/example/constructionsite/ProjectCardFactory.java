package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.server.streams.*;
import java.io.ByteArrayInputStream;

final class ProjectCardFactory {

    static Div grid(
            ProjectRepository db,
            java.util.List<ProjectRepository.Card> rows,
            boolean home
    ) {

        Div grid = box("iz-grid");

        for (var p : rows) {

            String name = p.getName();
            String type = p.getImageContentType();

            Div card = box("iz-card");

            Div body = box(
                    "iz-copy",
                    home ? new H3(name) : new H2(name)
            );

            if (!home
                    && p.getDescription() != null
                    && !p.getDescription().isBlank()) {

                body.add(
                        new Paragraph(p.getDescription())
                );
            }

            if ("image/jpeg".equals(type)
                    || "image/png".equals(type)
                    || "image/webp".equals(type)) {

                Long id = p.getId();

                DownloadHandler resource =
                        DownloadHandler.fromInputStream(event -> {

                    byte[] bytes = db.findByIdAndVisibleTrue(id)
                            .filter(x -> type.equals(
                                    x.getImageContentType()))
                            .map(Project::getImageData)
                            .orElse(null);

                    if (bytes == null || bytes.length == 0) {
                        return DownloadResponse.error(404);
                    }

                    return new DownloadResponse(
                            new ByteArrayInputStream(bytes),
                            "work-" + id,
                            type,
                            bytes.length
                    );

                }).inline();

                Image photo = new Image(resource, name);

                photo.getElement()
                        .setAttribute("loading", "lazy")
                        .setAttribute("decoding", "async");

                photo.getStyle().set(
                        "object-position",
                        p.getImagePosition() == null
                                ? "center"
                                : p.getImagePosition()
                );

                if (!home && p.getImageHeight() != null) {
                    photo.setHeight(
                            Math.clamp(
                                    p.getImageHeight(),
                                    120,
                                    480
                            ) + "px"
                    );
                }

                card.add(photo);

                var zoom = new Button(
                        t("iz.photo"),
                        e -> {

                            Dialog dialog = new Dialog();

                            dialog.setHeaderTitle(name);

                            dialog.setWidth(
                                    "min(94vw, 1050px)"
                            );

                            Image large = new Image(
                                    resource,
                                    name
                            );

                            large.addClassName("iz-large");

                            dialog.add(large);

                            dialog.getFooter().add(
                                    new Button(
                                            t("iz.close"),
                                            close -> dialog.close()
                                    )
                            );

                            dialog.open();
                        }
                );

                zoom.addClassName("iz-zoom");

                zoom.getElement().setAttribute(
                        "aria-label",
                        t("iz.photo") + " — " + name
                );

                photo.addClickListener(e -> zoom.click());

                body.add(zoom);
            }

            card.add(body);
            grid.add(card);
        }

        return grid;
    }
}
