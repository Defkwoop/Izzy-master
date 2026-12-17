package com.example.constructionsite;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import static com.example.constructionsite.Site.*;

import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.component.upload.*;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.web.client.RestClientException;
import java.util.regex.Pattern;

@Route(value = "contact", layout = MainLayout.class)
@AnonymousAllowed
public class ContactView extends Div
        implements HasDynamicTitle {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public ContactView(
            MailService mail,
            AbuseProtection guard
    ) {

        addClassName("iz-page");
        addClassName("iz-contact");

        String session = VaadinSession.getCurrent()
                .getSession().getId();

        var files = new ContactAttachments(
                guard,
                session
        );

        var name = new TextField(t("iz.name"));
        var email = new EmailField(t("quote.email"));
        var message = new TextArea(t("iz.message"));

        name.setMaxLength(160);
        email.setMaxLength(254);
        message.setMaxLength(4000);

        name.getElement().setProperty(
                "autocomplete", "name"
        );

        email.getElement().setProperty(
                "autocomplete", "email"
        );

        message.setPlaceholder(t("iz.hint"));

        name.setRequiredIndicatorVisible(true);
        email.setRequiredIndicatorVisible(true);
        message.setRequiredIndicatorVisible(true);

        name.setErrorMessage(t("iz.badName"));
        email.setErrorMessage(t("quote.error.email"));
        message.setErrorMessage(t("quote.error.message"));

        var error = new Paragraph();
        var done = new Paragraph();

        error.getElement().setAttribute(
                "role", "alert"
        );

        done.getElement()
                .setAttribute("role", "status")
                .setAttribute("aria-live", "polite");

        var send = new Button(t("quote.send"));

        send.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        send.setDisableOnClick(true);

        var up = new Upload(files);

        up.setI18n(buildUploadI18n());

        up.setAcceptedFileTypes(
                "image/jpeg",
                "image/png"
        );

        up.setMaxFiles(ContactAttachments.MAX_FILES);

        up.setMaxFileSize(
                ContactAttachments.MAX_FILE_BYTES
        );

        up.addFileRejectedListener(
                e -> error.setText(t("quote.upload-error"))
        );

        up.addFailedListener(e -> {
            files.remove(e.getFileName());
            error.setText(t("quote.upload-error"));
        });

        up.addFileRemovedListener(
                e -> files.remove(e.getFileName())
        );

        up.addStartedListener(
                e -> send.setEnabled(false)
        );

        up.addAllFinishedListener(
                e -> send.setEnabled(true)
        );

        addDetachListener(e -> files.clear());

        send.addClickListener(e -> {

            error.setText("");
            done.setText("");

            try {

                String n = name.getValue().strip();
                String from = email.getValue().strip();
                String msg = message.getValue().strip();

                name.setInvalid(
                        n.isBlank()
                        || n.length() > 160
                        || n.lines().count() > 1
                );

                email.setInvalid(
                        from.length() > 254
                        || !EMAIL_PATTERN.matcher(from).matches()
                );

                message.setInvalid(
                        msg.isBlank()
                        || msg.length() > 4000
                );

                if (name.isInvalid()
                        || email.isInvalid()
                        || message.isInvalid()) {

                    error.setText(
                            t("quote.validation-error")
                    );

                    if (name.isInvalid()) {
                        name.focus();
                    } else if (email.isInvalid()) {
                        email.focus();
                    } else {
                        message.focus();
                    }

                    return;
                }

                if (up.isUploading()) {
                    error.setText(t("iz.wait"));
                    return;
                }

                if (!guard.allowContact(session)) {
                    error.setText(t("quote.rate-limit"));
                    return;
                }

                mail.sendContactMessage(
                        n,
                        from,
                        msg,
                        files.collect()
                );

                files.clear();
                up.clearFileList();

                name.clear();
                email.clear();
                message.clear();

                done.setText(
                        getTranslation("quote.success", n)
                );

            } catch (IllegalArgumentException ex) {

                error.setText(
                        t("quote.upload-error")
                );

            } catch (RestClientException
                    | IllegalStateException ex) {

                error.setText(t("quote.error"));

            } finally {

                send.setEnabled(true);
            }
        });

        var notice = new Paragraph(
                t("quote.privacy-notice") + " "
        );

        var privacy = new Anchor(
                "/legal/privacy",
                t("iz.policy")
        );

        privacy.getElement()
                .setAttribute("target", "_blank")
                .setAttribute("rel", "noopener");

        notice.add(privacy);

        var form = box(
                "iz-form",
                new H2(t("quote.title")),
                name,
                email,
                message,
                new Paragraph(t("quote.photo-limits")),
                up,
                notice,
                error,
                done,
                send
        );

        form.getElement()
                .setAttribute("role", "form")
                .setAttribute(
                        "aria-label",
                        t("quote.title")
                );

        var info = box(
                "iz-info",
                new H2(t("nav.contact")),
                phone(),
                mail(),
                new Paragraph(CompanyInfo.ADDRESS),
                new H3(t("contact.hours")),
                new Paragraph(t("footer.hours-days")),
                new Paragraph(t("footer.hours-weekend")),
                legal("complaints")
        );

        var lead = new Paragraph(t("iz.how") + " ");

        lead.add(phone());

        add(
                new H1(t("iz.talk")),
                lead,
                box(
                        "iz-columns",
                        form,
                        box(
                                "iz-side",
                                info,
                                new ConsentGoogleMap()
                        )
                )
        );
    }

    @Override
    public String getPageTitle() {
        return t("page-title.contact");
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
