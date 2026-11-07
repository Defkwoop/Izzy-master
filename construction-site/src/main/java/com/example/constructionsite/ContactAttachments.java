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
        List<MailService.UploadedAttachment> result
                = new ArrayList<>();

        for (ByteArrayOutputStream bytes : files.values()) {
            byte[] data = bytes.toByteArray();
            String mimeType = validateImage(data);

            String filename = "photo-" + UUID.randomUUID()
                    + ("image/png".equals(mimeType)
                    ? ".png"
                    : ".jpg");

            result.add(
                    new MailService.UploadedAttachment(
                            filename,
                            mimeType,
                            data
                    )
            );
        }

        return List.copyOf(result);
    }

    static String validateImage(byte[] data) {
        if (data == null
                || data.length == 0
                || data.length > MAX_FILE_BYTES) {
            throw new IllegalArgumentException(
                    "Invalid photo size"
            );
        }

        try (MemoryCacheImageInputStream input
                = new MemoryCacheImageInputStream(
                        new ByteArrayInputStream(data)
                )) {
            var readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException(
                        "Invalid photo"
                );
            }

            ImageReader reader = readers.next();

            try {
                String format = reader.getFormatName();

                if (!"png".equalsIgnoreCase(format)
                        && !"jpeg".equalsIgnoreCase(format)) {
                    throw new IllegalArgumentException(
                            "Only JPEG and PNG are supported"
                    );
                }

                reader.setInput(input, true, true);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0
                        || height <= 0
                        || (long) width * height > MAX_PIXELS) {
                    throw new IllegalArgumentException(
                            "Photo dimensions exceed limit"
                    );
                }

                var decoded = reader.read(0);

                if (decoded == null) {
                    throw new IllegalArgumentException(
                            "Invalid photo"
                    );
                }

                decoded.flush();

                return "png".equalsIgnoreCase(format)
                        ? "image/png"
                        : "image/jpeg";
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Invalid photo",
                    exception
            );
        }
    }
}
