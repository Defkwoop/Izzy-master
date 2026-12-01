package com.example.constructionsite;

import java.util.regex.Pattern;

import org.springframework.web.client.RestClientException;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.UploadI18N;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "contact", layout = MainLayout.class)
@AnonymousAllowed
public class ContactView extends VerticalLayout
                implements HasDynamicTitle {

        private static final Pattern EMAIL_PATTERN = Pattern.compile(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

        private final MailService mailService;
        private final AbuseProtection protection;
        private final String sessionId;
        private final ContactAttachments attachments;
        private final Dialog quoteDialog;

        private final Paragraph status = new Paragraph();

        public ContactView(
                        MailService mailService,
                        AbuseProtection protection) {
                this.mailService = mailService;
                this.protection = protection;

                this.sessionId = VaadinSession.getCurrent()
                                .getSession()
                                .getId();

                this.attachments = new ContactAttachments(protection, sessionId);

                this.quoteDialog = buildQuoteDialog();

                addClassName("contact-view");
                setAlignItems(FlexComponent.Alignment.CENTER);

                status.getElement().setAttribute("role", "status");
                status.getElement().setAttribute("aria-live", "polite");

                add(buildHeader(), status, buildInfoAndMap());

                addDetachListener(event -> {
                        quoteDialog.close();
                        attachments.clear();
                });
        }

        private HorizontalLayout buildHeader() {
                H1 heading = new H1(getTranslation("contact.heading"));

                Button quoteButton = new Button(
                                getTranslation("contact.get-quote"),
                                event -> quoteDialog.open());

                quoteButton.addThemeVariants(
                                ButtonVariant.LUMO_PRIMARY,
                                ButtonVariant.LUMO_LARGE);

                HorizontalLayout header = new HorizontalLayout(heading, quoteButton);

                header.setWidthFull();
                header.setAlignItems(FlexComponent.Alignment.CENTER);
                header.addClassName("contact-header");

                return header;
        }

        private HorizontalLayout buildInfoAndMap() {
                Anchor phone = new Anchor(
                                "tel:" + CompanyInfo.PHONE.replace(" ", ""),
                                CompanyInfo.PHONE);

                Anchor email = new Anchor(
                                "mailto:" + CompanyInfo.EMAIL,
                                CompanyInfo.EMAIL);

                VerticalLayout infoPanel = new VerticalLayout(
                                new H2(getTranslation("contact.visit-us")),
                                new Paragraph(CompanyInfo.ADDRESS_LINE_1),
                                new Paragraph(CompanyInfo.ADDRESS_LINE_2),
                                phone,
                                email,
                                new Paragraph(
                                                getTranslation("footer.hours-days")),
                                new Paragraph(
                                                getTranslation("footer.hours-weekend")));

                infoPanel.addClassName("contact-info-panel");

                ConsentGoogleMap mapPanel = new ConsentGoogleMap();

                HorizontalLayout layout = new HorizontalLayout(infoPanel, mapPanel);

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
                dialog.setWidth("min(95vw, 560px)");

                TextField first = new TextField(getTranslation("quote.first-name"));

                TextField last = new TextField(getTranslation("quote.last-name"));

                EmailField email = new EmailField(getTranslation("quote.email"));

                TextArea message = new TextArea(getTranslation("quote.message"));

                first.setMaxLength(80);
                last.setMaxLength(80);
                email.setMaxLength(254);
                message.setMaxLength(4000);

                first.setRequiredIndicatorVisible(true);
                last.setRequiredIndicatorVisible(true);
                email.setRequiredIndicatorVisible(true);
                message.setRequiredIndicatorVisible(true);

                first.getElement().setProperty(
                                "autocomplete", "given-name");
                last.getElement().setProperty(
                                "autocomplete", "family-name");
                email.getElement().setProperty(
                                "autocomplete", "email");

                first.setWidthFull();
                last.setWidthFull();
                email.setWidthFull();
                message.setWidthFull();

                Upload upload = new Upload(attachments);
                upload.setAcceptedFileTypes(
                                "image/png",
                                "image/jpeg");
                upload.setMaxFiles(ContactAttachments.MAX_FILES);
                upload.setMaxFileSize(
                                ContactAttachments.MAX_FILE_BYTES);
                upload.addClassName("contact-upload");
                upload.setI18n(buildUploadI18n());

                Paragraph formStatus = new Paragraph();
                formStatus.getElement().setAttribute(
                                "role", "alert");

                upload.addFileRejectedListener(event -> formStatus.setText(
                                getTranslation("quote.upload-error")));

                upload.addFailedListener(event -> {
                        attachments.remove(event.getFileName());
                        formStatus.setText(
                                        getTranslation("quote.upload-error"));
                });

                upload.getElement()
                                .addEventListener("file-remove", event -> {
                                        String filename = event.getEventData()
                                                        .get("event.detail.file.name")
                                                        .asString();

                                        attachments.remove(filename);
                                })
                                .addEventData("event.detail.file.name");

                Paragraph privacy = new Paragraph(
                                getTranslation("quote.privacy-notice") + " ");

                privacy.add(
                                new RouterLink(
                                                getTranslation("legal.privacy.title"),
                                                LegalView.class,
                                                new RouteParameters("document", "privacy")));

                Button submit = new Button(getTranslation("quote.send"));

                submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                submit.setDisableOnClick(true);

                submit.addClickListener(event -> {
                        try {
                                if (!validate(first, last, email, message)) {
                                        formStatus.setText(
                                                        getTranslation("quote.validation-error"));

                                        if (first.isInvalid()) {
                                                first.focus();
                                        } else if (last.isInvalid()) {
                                                last.focus();
                                        } else if (email.isInvalid()) {
                                                email.focus();
                                        } else {
                                                message.focus();
                                        }
                                        return;
                                }

                                if (!protection.allowContact(sessionId)) {
                                        formStatus.setText(
                                                        getTranslation("quote.rate-limit"));
                                        return;
                                }

                                var photos = attachments.collect();

                                mailService.sendContactMessage(
                                                first.getValue().trim()
                                                                + " "
                                                                + last.getValue().trim(),
                                                email.getValue().trim(),
                                                message.getValue().trim(),
                                                photos);

                                status.setText(
                                                getTranslation(
                                                                "quote.success",
                                                                first.getValue().trim()));

                                dialog.close();
                        } catch (IllegalArgumentException exception) {
                                formStatus.setText(
                                                getTranslation("quote.upload-error"));
                        } catch (RestClientException
                                        | IllegalStateException exception) {
                                formStatus.setText(
                                                getTranslation("quote.error"));
                        } finally {
                                submit.setEnabled(true);
                        }
                });

                Button cancel = new Button(
                                getTranslation("quote.cancel"),
                                event -> dialog.close());

                HorizontalLayout names = new HorizontalLayout(first, last);

                names.addClassName("quote-name-row");
                names.setWidthFull();

                HorizontalLayout actions = new HorizontalLayout(submit, cancel);

                actions.getStyle().set("flex-wrap", "wrap");

                VerticalLayout form = new VerticalLayout(
                                names,
                                email,
                                message,
                                new Paragraph(
                                                getTranslation("quote.photo-limits")),
                                upload,
                                privacy,
                                formStatus,
                                actions);

                form.setPadding(false);
                dialog.add(form);

                dialog.addOpenedChangeListener(event -> {
                        if (event.isOpened()) {
                                first.focus();
                        } else {
                                upload.interruptUpload();
                                attachments.clear();
                                upload.clearFileList();

                                first.clear();
                                last.clear();
                                email.clear();
                                message.clear();

                                formStatus.setText("");

                                first.setInvalid(false);
                                last.setInvalid(false);
                                email.setInvalid(false);
                                message.setInvalid(false);
                        }
                });

                return dialog;
        }

        private boolean validate(
                        TextField first,
                        TextField last,
                        EmailField email,
                        TextArea message) {
                first.setInvalid(
                                first.getValue().isBlank()
                                                || first.getValue().length() > 80);

                last.setInvalid(
                                last.getValue().isBlank()
                                                || last.getValue().length() > 80);

                String address = email.getValue().trim();

                email.setInvalid(
                                address.length() > 254
                                                || !EMAIL_PATTERN.matcher(address).matches());

                message.setInvalid(
                                message.getValue().isBlank()
                                                || message.getValue().length() > 4000);

                first.setErrorMessage(
                                getTranslation("quote.error.first-name"));
                last.setErrorMessage(
                                getTranslation("quote.error.last-name"));
                email.setErrorMessage(
                                getTranslation("quote.error.email"));
                message.setErrorMessage(
                                getTranslation("quote.error.message"));

                return !first.isInvalid()
                                && !last.isInvalid()
                                && !email.isInvalid()
                                && !message.isInvalid();
        }

        private UploadI18N buildUploadI18n() {
                UploadI18N i18n = new UploadI18N();

                i18n.setAddFiles(
                                new UploadI18N.AddFiles()
                                                .setOne(
                                                                getTranslation("upload.add-one"))
                                                .setMany(
                                                                getTranslation("upload.add-many")));

                i18n.setDropFiles(
                                new UploadI18N.DropFiles()
                                                .setOne(
                                                                getTranslation("upload.drop-one"))
                                                .setMany(
                                                                getTranslation("upload.drop-many")));

                i18n.setError(
                                new UploadI18N.Error()
                                                .setTooManyFiles(
                                                                getTranslation(
                                                                                "upload.error.too-many-files"))
                                                .setFileIsTooBig(
                                                                getTranslation(
                                                                                "upload.error.file-too-big"))
                                                .setIncorrectFileType(
                                                                getTranslation(
                                                                                "upload.error.incorrect-file-type")));

                return i18n;
        }
}
