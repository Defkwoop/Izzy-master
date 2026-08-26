package com.example.constructionsite;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;

import jakarta.annotation.security.RolesAllowed;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Project administration | Izzy Gradnja Novak")
@RolesAllowed("ADMIN")
public class AdminView extends VerticalLayout {

    private final ProjectRepository repository;
    private final Grid<Project> projectGrid
            = new Grid<>(Project.class, false);

    private final TextField nameField
            = new TextField("Project name");
    private final TextArea descriptionField
            = new TextArea("Description");
    private final Checkbox visibleField
            = new Checkbox("Visible on Projects page");
    private final Checkbox featuredField
            = new Checkbox("Featured on homepage");

    private final MemoryBuffer imageBuffer = new MemoryBuffer();
    private final Upload imageUpload = new Upload(imageBuffer);
    private final Image imagePreview = new Image();
    private final Paragraph imageStatus
            = new Paragraph("No project image selected.");

    private final Button deleteButton
            = new Button("Delete project");
    private final Button removeImageButton
            = new Button("Remove picture");

    private Project selectedProject;
    private byte[] pendingImageData;
    private String pendingImageFileName;
    private String pendingImageContentType;
    private boolean imageMarkedForRemoval;

    public AdminView(ProjectRepository repository) {
        this.repository = repository;

        addClassName("admin-view");
        setWidthFull();
        setAlignItems(FlexComponent.Alignment.STRETCH);

        add(
                new H1("Projects and pictures"),
                new Paragraph(
                        "Create, update, hide, feature or delete "
                        + "the projects displayed on the website."
                )
        );

        configureGrid();
        VerticalLayout editor = buildEditor();

        HorizontalLayout workspace
                = new HorizontalLayout(projectGrid, editor);
        workspace.addClassName("admin-workspace");
        workspace.setWidthFull();
        workspace.setAlignItems(FlexComponent.Alignment.START);
        workspace.setFlexGrow(3, projectGrid);
        workspace.setFlexGrow(1, editor);
        add(databaseStatus);
        add(workspace);

        clearEditor();
        refreshGrid();
    }

    private final IntegerField imageHeightField
            = new IntegerField("Picture height");

    private final ComboBox<String> imagePositionField
            = new ComboBox<>("Picture position");

    private void configureGrid() {
        projectGrid.addColumn(Project::getName)
                .setHeader("Project")
                .setAutoWidth(true)
                .setFlexGrow(1);

        projectGrid.addColumn(
                project -> project.getDisplayOrder() + 1
        )
                .setHeader("Order")
                .setAutoWidth(true)
                .setFlexGrow(0);
        projectGrid.addColumn(
                project -> project.isVisible() ? "Yes" : "No"
        )
                .setHeader("Visible")
                .setAutoWidth(true);

        projectGrid.addColumn(
                project -> project.isFeatured() ? "Yes" : "No"
        )
                .setHeader("Featured")
                .setAutoWidth(true);

        projectGrid.addColumn(
                project -> project.hasImage() ? "Yes" : "No"
        )
                .setHeader("Picture")
                .setAutoWidth(true);

        /*
     * Buttons displayed beside every project.
         */
        projectGrid.addComponentColumn(project -> {
            Button moveUpButton = new Button(
                    "↑",
                    event -> moveProject(project, -1)
            );
            moveUpButton.setAriaLabel("Move project up");
            moveUpButton.addThemeVariants(
                    ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_TERTIARY
            );

            Button moveDownButton = new Button(
                    "↓",
                    event -> moveProject(project, 1)
            );
            moveDownButton.setAriaLabel("Move project down");
            moveDownButton.addThemeVariants(
                    ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_TERTIARY
            );

            Button editButton = new Button(
                    "Edit",
                    event -> {
                        projectGrid.select(project);
                        editProject(project);
                    }
            );

            editButton.addThemeVariants(
                    ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_PRIMARY
            );

            Button visibilityButton = new Button(
                    project.isVisible() ? "Hide" : "Show",
                    event -> toggleVisibility(project)
            );

            visibilityButton.addThemeVariants(
                    ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_TERTIARY
            );

            Button removeButton = new Button(
                    "Delete",
                    event -> confirmDelete(project)
            );

            removeButton.addThemeVariants(
                    ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_ERROR,
                    ButtonVariant.LUMO_TERTIARY
            );

            HorizontalLayout actions = new HorizontalLayout(
                    moveUpButton,
                    moveDownButton,
                    editButton,
                    visibilityButton,
                    removeButton
            );
            actions.setSpacing(true);
            actions.getStyle().set("flex-wrap", "wrap");

            return actions;
        })
                .setHeader("Actions")
                .setAutoWidth(true)
                .setFlexGrow(0);

        projectGrid.addClassName("admin-project-grid");
        projectGrid.setWidthFull();

        projectGrid.getColumns().forEach(
                column -> column.setResizable(true)
        );

        /*
     * Clicking anywhere else on a row also opens that project
     * in the editor.
         */
        projectGrid.asSingleSelect()
                .addValueChangeListener(event -> {
                    Project project = event.getValue();

                    if (project != null) {
                        editProject(project);
                    }
                });
    }

    private final Paragraph databaseStatus = new Paragraph();

    private VerticalLayout buildEditor() {
        nameField.setRequired(true);
        nameField.setMaxLength(255);
        nameField.setWidthFull();

        descriptionField.setMaxLength(1000);
        descriptionField.setWidthFull();
        descriptionField.setMinHeight("130px");

        imageUpload.setAcceptedFileTypes(
                "image/png",
                "image/jpeg",
                "image/webp",
                ".png",
                ".jpg",
                ".jpeg",
                ".webp"
        );
        imageUpload.setMaxFiles(1);
        imageUpload.setMaxFileSize(5 * 1024 * 1024);
        imageUpload.setWidthFull();

        imageHeightField.setMin(120);
        imageHeightField.setMax(480);
        imageHeightField.setStep(10);
        imageHeightField.setStepButtonsVisible(true);
        imageHeightField.setSuffixComponent(new Paragraph("px"));

        imagePositionField.setItems("top", "center", "bottom");
        imagePositionField.setAllowCustomValue(false);

        HorizontalLayout imageSettings = new HorizontalLayout(
                imageHeightField,
                imagePositionField
        );
        imageSettings.setWidthFull();

        imageUpload.addSucceededListener(
                event -> receiveImage(event.getFileName())
        );
        imageUpload.addFileRejectedListener(
                event -> showError(event.getErrorMessage())
        );

        imagePreview.setVisible(false);
        imagePreview.addClassName("admin-image-preview");

        removeImageButton.addClickListener(
                event -> markImageForRemoval()
        );
        removeImageButton.addThemeVariants(
                ButtonVariant.LUMO_ERROR,
                ButtonVariant.LUMO_TERTIARY
        );

        Button newButton
                = new Button("New project", event -> clearEditor());

        Button saveButton
                = new Button("Save project", event -> saveProject());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        deleteButton.addClickListener(
                event -> confirmDelete(selectedProject)
        );
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout actions = new HorizontalLayout(
                newButton,
                saveButton,
                deleteButton
        );
        actions.getStyle().set("flex-wrap", "wrap");

        VerticalLayout editor = new VerticalLayout(
                nameField,
                descriptionField,
                visibleField,
                featuredField,
                new Paragraph(
                        "Project picture (PNG, JPEG or WebP, maximum 5 MB)"
                ),
                imageUpload,
                imagePreview,
                imageStatus,
                removeImageButton,
                actions
        );

        editor.addClassName("admin-editor");
        editor.setPadding(false);
        editor.setWidthFull();

        return editor;
    }

    private void receiveImage(String originalFileName) {
        try (InputStream input = imageBuffer.getInputStream()) {
            byte[] bytes = input.readAllBytes();

            String detectedContentType
                    = ProjectImageValidator
                            .validateAndDetectContentType(bytes);

            pendingImageData = bytes;
            pendingImageContentType = detectedContentType;
            pendingImageFileName = safeFileName(originalFileName);
            imageMarkedForRemoval = false;

            updateImagePreview(
                    bytes,
                    detectedContentType,
                    pendingImageFileName
            );

            imageStatus.setText(
                    "New picture ready to save: "
                    + pendingImageFileName
            );
        } catch (IOException | IllegalArgumentException exception) {
            pendingImageData = null;
            pendingImageContentType = null;
            pendingImageFileName = null;
            imageUpload.clearFileList();
            showError(exception.getMessage());
        }
    }

    private void moveProject(Project project, int movement) {
        List<Project> projects = getProjectsInDisplayOrder();

        int currentIndex = -1;

        for (int index = 0; index < projects.size(); index++) {
            if (projects.get(index).getId().equals(project.getId())) {
                currentIndex = index;
                break;
            }
        }

        if (currentIndex == -1) {
            return;
        }

        int targetIndex = currentIndex + movement;

        if (targetIndex < 0 || targetIndex >= projects.size()) {
            return;
        }

        Collections.swap(projects, currentIndex, targetIndex);

        for (int index = 0; index < projects.size(); index++) {
            projects.get(index).setDisplayOrder(index);
        }

        repository.saveAllAndFlush(projects);
        refreshGrid();

        Notification success = Notification.show(
                "Project order updated."
        );
        success.addThemeVariants(
                NotificationVariant.LUMO_SUCCESS
        );
    }

    private List<Project> getProjectsInDisplayOrder() {
        List<Project> projects = repository.findAll();

        projects.sort(
                Comparator
                        .comparingInt(Project::getDisplayOrder)
                        .thenComparing(
                                Project::getId,
                                Comparator.nullsLast(Long::compareTo)
                        )
        );

        boolean orderChanged = false;

        for (int index = 0; index < projects.size(); index++) {
            if (projects.get(index).getDisplayOrder() != index) {
                projects.get(index).setDisplayOrder(index);
                orderChanged = true;
            }
        }

        if (orderChanged) {
            return repository.saveAllAndFlush(projects);
        }

        return projects;
    }

    private void toggleVisibility(Project project) {
        project.setVisible(!project.isVisible());
        repository.saveAndFlush(project);

        refreshGrid();

        Notification notification = Notification.show(
                project.isVisible()
                ? "Project is now visible on the website."
                : "Project has been hidden from the website."
        );
        notification.addThemeVariants(
                NotificationVariant.LUMO_SUCCESS
        );
    }

    private void editProject(Project project) {
        if (project == null) {
            return;
        }

        selectedProject = project;
        resetPendingImage();

        nameField.setValue(valueOrEmpty(project.getName()));
        descriptionField.setValue(
                valueOrEmpty(project.getDescription())
        );
        visibleField.setValue(project.isVisible());
        featuredField.setValue(project.isFeatured());

        imageHeightField.setValue(project.getImageHeight());
        imagePositionField.setValue(project.getImagePosition());

        deleteButton.setEnabled(true);

        if (project.hasImage()) {
            updateImagePreview(
                    project.getImageData(),
                    project.getImageContentType(),
                    project.getImageFileName()
            );

            imageStatus.setText(
                    "Current picture: "
                    + valueOrEmpty(project.getImageFileName())
            );
            removeImageButton.setEnabled(true);
        } else {
            hideImagePreview();
            imageStatus.setText(
                    "This project has no picture."
            );
            removeImageButton.setEnabled(false);
        }
    }

    private void clearEditor() {
        selectedProject = null;
        projectGrid.deselectAll();
        nameField.clear();
        descriptionField.clear();
        visibleField.setValue(true);
        featuredField.setValue(false);
        deleteButton.setEnabled(false);
        resetPendingImage();
        hideImagePreview();
        imageStatus.setText("No project image selected.");
        removeImageButton.setEnabled(false);
    }

    private void saveProject() {
        String name = nameField.getValue().trim();

        if (name.isEmpty()) {
            nameField.setInvalid(true);
            nameField.setErrorMessage(
                    "Project name is required."
            );
            return;
        }

        nameField.setInvalid(false);

        Project project = selectedProject == null
                ? new Project(
                        name,
                        descriptionField.getValue().trim(),
                        visibleField.getValue(),
                        featuredField.getValue()
                )
                : selectedProject;

        /*
 * New projects are placed at the end of the current list.
 * Existing projects keep their current display order.
         */
        if (selectedProject == null) {
            project.setDisplayOrder(
                    Math.toIntExact(repository.count())
            );
        }

        project.setName(name);
        project.setDescription(
                descriptionField.getValue().trim()
        );
        project.setVisible(visibleField.getValue());
        project.setFeatured(featuredField.getValue());

        if (imageMarkedForRemoval) {
            project.clearImage();
        } else if (pendingImageData != null) {
            project.setImage(
                    pendingImageFileName,
                    pendingImageContentType,
                    pendingImageData
            );
        }
        project.setImageHeight(imageHeightField.getValue());
        project.setImagePosition(imagePositionField.getValue());

        Project saved = repository.saveAndFlush(project);

        if (!repository.existsById(saved.getId())) {
            showError("The project could not be verified in the database.");
            return;
        }

        refreshGrid();
        projectGrid.select(saved);

        Notification success
                = Notification.show("Project saved.");
        success.addThemeVariants(
                NotificationVariant.LUMO_SUCCESS
        );
    }

    private void markImageForRemoval() {
        pendingImageData = null;
        pendingImageFileName = null;
        pendingImageContentType = null;
        imageMarkedForRemoval = true;

        imageUpload.clearFileList();
        hideImagePreview();

        imageStatus.setText(
                "The picture will be removed when "
                + "you save the project."
        );
        removeImageButton.setEnabled(false);
    }

    private void confirmDelete(Project project) {
        if (project == null) {
            return;
        }

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete project?");
        dialog.setText(
                "This permanently deletes “"
                + project.getName()
                + "” and its stored picture."
        );
        dialog.setCancelable(true);
        dialog.setCancelText("Cancel");
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");

        dialog.addConfirmListener(event -> {
            repository.deleteById(project.getId());
            repository.flush();

            clearEditor();
            refreshGrid();

            Notification.show("Project permanently deleted.");
        });

        dialog.open();
    }

    private void refreshGrid() {
        List<Project> projects = getProjectsInDisplayOrder();

        projectGrid.setItems(projects);

        databaseStatus.setText(
                projects.size() == 1
                ? "1 project stored in the database."
                : projects.size()
                + " projects stored in the database."
        );
    }

    private void resetPendingImage() {
        pendingImageData = null;
        pendingImageFileName = null;
        pendingImageContentType = null;
        imageMarkedForRemoval = false;
        imageUpload.clearFileList();
    }

    private void updateImagePreview(
            byte[] bytes,
            String contentType,
            String fileName
    ) {
        String resourceName
                = safeFileName(valueOrEmpty(fileName))
                + "-"
                + UUID.randomUUID();

        StreamResource resource = new StreamResource(
                resourceName,
                () -> new ByteArrayInputStream(bytes)
        );
        resource.setContentType(contentType);

        imagePreview.setSrc(resource);
        imagePreview.setAlt("Project picture preview");
        imagePreview.setVisible(true);
        removeImageButton.setEnabled(true);
    }

    private void hideImagePreview() {
        imagePreview.setVisible(false);
        imagePreview.setSrc("");
    }

    private void showError(String message) {
        Notification failure = Notification.show(
                message == null
                        ? "The image could not be uploaded."
                        : message
        );
        failure.addThemeVariants(
                NotificationVariant.LUMO_ERROR
        );
    }

    private static String safeFileName(String fileName) {
        String safe = fileName == null
                ? "project-image"
                : fileName.replaceAll(
                        "[^a-zA-Z0-9._-]",
                        "_"
                );

        if (safe.isBlank()) {
            safe = "project-image";
        }

        return safe.length() > 240
                ? safe.substring(safe.length() - 240)
                : safe;
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
