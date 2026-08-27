package com.example.constructionsite;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.web.client.RestClientException;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.UploadI18N;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * "Contact" sub-page: a map + contact info panel are always visible. The "Get a
 * Quote" button opens a Dialog containing the actual message form, sent via
 * MailService. All labels/messages are translated.
 */
@Route(value = "contact", layout = MainLayout.class)
@AnonymousAllowed
public class ContactView extends VerticalLayout implements HasDynamicTitle {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final MailService mailService;
    private final MultiFileMemoryBuffer uploadBuffer = new MultiFileMemoryBuffer();
    private final List<String> uploadedFileNames = new ArrayList<>();
    private final Map<String, String> uploadedMimeTypes = new HashMap<>();

    public ContactView(MailService mailService) {
        this.mailService = mailService;

        addClassName("contact-view");
        setAlignItems(FlexComponent.Alignment.CENTER);

        add(buildHeader());
        add(buildInfoAndMap());
    }

    private HorizontalLayout buildHeader() {
        H1 heading = new H1(getTranslation("contact.heading"));

        Button quoteButton = new Button(getTranslation("contact.get-quote"));
        quoteButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        quoteButton.addClickListener(e -> buildQuoteDialog().open());

        HorizontalLayout header = new HorizontalLayout(heading, quoteButton);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.addClassName("contact-header");
        return header;
    }

    private HorizontalLayout buildInfoAndMap() {
        VerticalLayout infoPanel = new VerticalLayout();
        infoPanel.addClassName("contact-info-panel");
        infoPanel.add(
                new H3(getTranslation("contact.visit-us")),
                new Paragraph(
                        getTranslation("contact.address")
                        + ": "
                        + CompanyInfo.ADDRESS_LINE_1
                ),
                new Paragraph(CompanyInfo.ADDRESS_LINE_2),
                new Paragraph(
                        getTranslation("contact.phone")
                        + ": "
                        + CompanyInfo.PHONE
                ),
                new Paragraph(
                        getTranslation("contact.email")
                        + ": "
                        + CompanyInfo.EMAIL
                ),
                new Paragraph(
                        getTranslation("contact.hours")
                        + ": "
                        + getTranslation("footer.hours-days")
                ),
                new Paragraph(
                        getTranslation("footer.hours-weekend")
                )
        );

        IFrame map = new IFrame(CompanyInfo.MAPS_EMBED_URL);
        map.addClassName("contact-map");
        map.getElement().setAttribute("loading", "lazy");
        map.getElement().setAttribute("allowfullscreen", true);

        HorizontalLayout layout = new HorizontalLayout(infoPanel, map);
        layout.addClassName("contact-info-map");
        layout.setWidthFull();
        return layout;
    }

    @Override
    public String getPageTitle() {
        return getTranslation("page-title.contact");
    }

    private Dialog buildQuoteDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("quote.title"));
        dialog.setWidth("450px");

        TextField firstNameField = new TextField(getTranslation("quote.first-name"));
        firstNameField.setRequiredIndicatorVisible(true);

        TextField lastNameField = new TextField(getTranslation("quote.last-name"));
        lastNameField.setRequiredIndicatorVisible(true);

        EmailField emailField = new EmailField(getTranslation("quote.email"));
        emailField.setRequiredIndicatorVisible(true);

        TextArea messageField = new TextArea(getTranslation("quote.message"));
        messageField.setRequiredIndicatorVisible(true);
        messageField.setWidthFull();

        Upload upload = new Upload(uploadBuffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(5);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setDropAllowed(true);
        upload.addClassName("contact-upload");
        upload.setI18n(buildUploadI18n());
        upload.addSucceededListener(event -> {
            uploadedFileNames.add(event.getFileName());
            uploadedMimeTypes.put(event.getFileName(), event.getMIMEType());
        });
        upload.addFileRejectedListener(event
                -> Notification.show("File rejected: " + event.getErrorMessage()));

        Button submitButton = new Button(getTranslation("quote.send"));
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.addClickListener(event -> {
            if (!validateForm(firstNameField, lastNameField, emailField, messageField)) {
                Notification failed = Notification.show(getTranslation("quote.validation-error"));
                failed.addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            String fullName = firstNameField.getValue() + " " + lastNameField.getValue();

            try {
                mailService.sendContactMessage(
                        fullName,
                        emailField.getValue(),
                        messageField.getValue(),
                        collectAttachments());

                Notification success = Notification.show(
                        getTranslation("quote.success", firstNameField.getValue()));
                success.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                firstNameField.clear();
                lastNameField.clear();
                emailField.clear();
                messageField.clear();
                uploadedFileNames.clear();
                uploadedMimeTypes.clear();
                dialog.close();
            } catch (RestClientException | IllegalStateException e) {
                Notification failure = Notification.show(getTranslation("quote.error"));
                failure.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        Button cancelButton = new Button(getTranslation("quote.cancel"), e -> dialog.close());

        HorizontalLayout nameRow = new HorizontalLayout(firstNameField, lastNameField);
        nameRow.setWidthFull();

        VerticalLayout form = new VerticalLayout(
                nameRow, emailField, messageField, upload,
                new HorizontalLayout(submitButton, cancelButton));
        form.setPadding(false);

        dialog.add(form);
        return dialog;
    }

    private boolean validateForm(TextField firstNameField, TextField lastNameField,
            EmailField emailField, TextArea messageField) {
        boolean valid = true;

        if (firstNameField.isEmpty()) {
            firstNameField.setInvalid(true);
            firstNameField.setErrorMessage(getTranslation("quote.error.first-name"));
            valid = false;
        } else {
            firstNameField.setInvalid(false);
        }

        if (lastNameField.isEmpty()) {
            lastNameField.setInvalid(true);
            lastNameField.setErrorMessage(getTranslation("quote.error.last-name"));
            valid = false;
        } else {
            lastNameField.setInvalid(false);
        }

        String emailValue = emailField.getValue();
        if (emailValue == null || emailValue.isBlank() || !EMAIL_PATTERN.matcher(emailValue).matches()) {
            emailField.setInvalid(true);
            emailField.setErrorMessage(getTranslation("quote.error.email"));
            valid = false;
        } else {
            emailField.setInvalid(false);
        }

        if (messageField.isEmpty()) {
            messageField.setInvalid(true);
            messageField.setErrorMessage(getTranslation("quote.error.message"));
            valid = false;
        } else {
            messageField.setInvalid(false);
        }

        return valid;
    }

    /**
     * Upload button/drop-area wording, pulled from the same translation files
     * as the rest of the page - so it follows the language toggle automatically
     * instead of staying stuck in English.
     */
    private UploadI18N buildUploadI18n() {
        UploadI18N i18n = new UploadI18N();
        i18n.setAddFiles(new UploadI18N.AddFiles()
                .setOne(getTranslation("upload.add-one"))
                .setMany(getTranslation("upload.add-many")));
        i18n.setDropFiles(new UploadI18N.DropFiles()
                .setOne(getTranslation("upload.drop-one"))
                .setMany(getTranslation("upload.drop-many")));
        i18n.setError(new UploadI18N.Error()
                .setTooManyFiles(getTranslation("upload.error.too-many-files"))
                .setFileIsTooBig(getTranslation("upload.error.file-too-big"))
                .setIncorrectFileType(getTranslation("upload.error.incorrect-file-type")));
        return i18n;
    }

    private List<MailService.UploadedAttachment> collectAttachments() {
        List<MailService.UploadedAttachment> attachments = new ArrayList<>();
        for (String fileName : uploadedFileNames) {
            try (InputStream inputStream = uploadBuffer.getInputStream(fileName)) {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                inputStream.transferTo(outputStream);
                attachments.add(new MailService.UploadedAttachment(
                        fileName,
                        uploadedMimeTypes.getOrDefault(fileName, "application/octet-stream"),
                        outputStream.toByteArray()));
            } catch (IOException e) {
                // Skip a file we can't read rather than failing the whole submission
            }
        }
        return attachments;
    }
}
