package com.example.constructionsite;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

import com.vaadin.flow.component.upload.Receiver;

final class ContactAttachments implements Receiver, Serializable {

    static final int MAX_FILES = 3;
    static final int MAX_FILE_BYTES = 2 * 1024 * 1024;
    static final int MAX_TOTAL_BYTES
            = MAX_FILES * MAX_FILE_BYTES;

    private static final long MAX_PIXELS = 4_000_000L;

    private final Map<String, ByteArrayOutputStream> files
            = new LinkedHashMap<>();

    private final AbuseProtection protection;
    private final String sessionId;

    private int totalBytes;
    private long generation;

    ContactAttachments(
            AbuseProtection protection,
            String sessionId
    ) {
        this.protection = protection;
        this.sessionId = sessionId;
    }

    @Override
    public synchronized OutputStream receiveUpload(
            String filename,
            String mimeType
    ) {
        if (filename == null
                || filename.length() > 255
                || !protection.allowUpload(sessionId)
                || files.size() >= MAX_FILES
                || files.containsKey(filename)) {
            return null;
        }

        ByteArrayOutputStream bytes
                = new ByteArrayOutputStream();

        files.put(filename, bytes);
        long uploadGeneration = generation;

        return new OutputStream() {

            private boolean closed;

            @Override
            public void write(int value) throws IOException {
                write(new byte[]{(byte) value}, 0, 1);
            }

            @Override
            public void write(
                    byte[] data,
                    int offset,
                    int length
            ) throws IOException {
                synchronized (ContactAttachments.this) {
                    if (closed
                            || uploadGeneration != generation
                            || files.get(filename) != bytes) {
                        throw new IOException("Upload closed");
                    }

                    if (length > MAX_FILE_BYTES - bytes.size()
                            || length > MAX_TOTAL_BYTES - totalBytes) {
                        remove(filename);
                        throw new IOException(
                                "Upload limit exceeded"
                        );
                    }

                    bytes.write(data, offset, length);
                    totalBytes += length;
                }
            }

            @Override
            public void close() {
                synchronized (ContactAttachments.this) {
                    closed = true;
                }
            }
        };
    }

    synchronized void remove(String filename) {
        ByteArrayOutputStream removed = files.remove(filename);

        if (removed != null) {
            totalBytes -= removed.size();
        }
    }

    synchronized void clear() {
        generation++;
        files.clear();
        totalBytes = 0;
    }

    synchronized List<MailService.UploadedAttachment> collect() {
    List<MailService.UploadedAttachment> result =
            new ArrayList<>();

    for (ByteArrayOutputStream bytes : files.values()) {
        ImageSanitizer.CleanImage image =
                validateImage(bytes.toByteArray());

        result.add(new MailService.UploadedAttachment(
                "photo-" + UUID.randomUUID()
                        + image.extension(),
                image.contentType(),
                image.data()
        ));
    }

    return List.copyOf(result);
}

static ImageSanitizer.CleanImage validateImage(byte[] data) {
    return ImageSanitizer.clean(
            data,
            MAX_FILE_BYTES,
            MAX_PIXELS,
            false
    );
}
}
