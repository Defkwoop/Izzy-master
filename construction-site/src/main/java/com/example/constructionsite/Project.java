package com.example.constructionsite;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One row = one project. "visible" toggles it on/off the Projects page.
 * "featured" additionally puts it in the homepage's "Featured Projects"
 * carousel - a project can be visible but not featured, or both.
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean visible = true;

    @Column(nullable = false)
    private boolean featured = false;

    @Column(name = "display_order")
    private Integer displayOrder;

    /**
     * The optional card image is stored directly in PostgreSQL.
     */
    @Column(name = "image_file_name")
    private String imageFileName;

    @Column(name = "image_content_type", length = 50)
    private String imageContentType;

    @Column(name = "image_data", columnDefinition = "bytea")
    private byte[] imageData;

    @Column(name = "image_height")
    private Integer imageHeight;

    @Column(name = "image_position", length = 20)
    private String imagePosition;

    public int getImageHeight() {
        return imageHeight == null ? 220 : imageHeight;
    }

    public void setImageHeight(Integer imageHeight) {
        int requestedHeight
                = imageHeight == null ? 220 : imageHeight;

        this.imageHeight = Math.max(
                120,
                Math.min(480, requestedHeight)
        );
    }

    public int getDisplayOrder() {
        return displayOrder == null
                ? Integer.MAX_VALUE
                : displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = Math.max(0, displayOrder);
    }

    public String getImagePosition() {
        return imagePosition == null || imagePosition.isBlank()
                ? "center"
                : imagePosition;
    }

    public void setImagePosition(String imagePosition) {
        if ("top".equals(imagePosition)
                || "bottom".equals(imagePosition)) {
            this.imagePosition = imagePosition;
        } else {
            this.imagePosition = "center";
        }
    }

    protected Project() {
        // required by JPA
    }

    public Project(String name, String description, boolean visible) {
        this(name, description, visible, false);
    }

    public Project(String name, String description, boolean visible, boolean featured) {
        this.name = name;
        this.description = description;
        this.visible = visible;
        this.featured = featured;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public String getImageContentType() {
        return imageContentType;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public boolean hasImage() {
        return imageData != null
                && imageData.length > 0
                && imageContentType != null;
    }

public void setImage(
        String fileName,
        String contentType,
        byte[] data) {

    ImageSanitizer.CleanImage image =
            ImageSanitizer.forProject(data);

    this.imageFileName =
            "project-" + java.util.UUID.randomUUID()
                    + image.extension();

    this.imageContentType = image.contentType();
    this.imageData = image.data();
}

    public void clearImage() {
        this.imageFileName = null;
        this.imageContentType = null;
        this.imageData = null;
    }
}
