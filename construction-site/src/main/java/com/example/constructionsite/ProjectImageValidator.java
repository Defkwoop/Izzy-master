package com.example.constructionsite;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Validates uploaded bytes instead of trusting the browser MIME type.
 */
final class ProjectImageValidator {

    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    private ProjectImageValidator() {
    }

    static String validateAndDetectContentType(byte[] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException(
                    "The uploaded image is empty."
            );
        }

        if (data.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException(
                    "Project images must be 5 MB or smaller."
            );
        }
        ImageSanitizer.forProject(data);

        if (startsWith(
                data,
                new int[]{
                    0x89, 0x50, 0x4E, 0x47,
                    0x0D, 0x0A, 0x1A, 0x0A
                }
        )) {
            return "image/png";
        }

        if (startsWith(data, new int[]{0xFF, 0xD8, 0xFF})) {
            return "image/jpeg";
        }

        if (data.length >= 12
                && new String(
                        Arrays.copyOfRange(data, 0, 4),
                        StandardCharsets.US_ASCII
                ).equals("RIFF")
                && new String(
                        Arrays.copyOfRange(data, 8, 12),
                        StandardCharsets.US_ASCII
                ).equals("WEBP")) {
            return "image/webp";
        }

        throw new IllegalArgumentException(
                "Only valid PNG, JPEG and WebP images are supported."
        );
    }

    private static boolean startsWith(
            byte[] data,
            int[] signature
    ) {
        if (data.length < signature.length) {
            return false;
        }

        for (int index = 0; index < signature.length; index++) {
            if ((data[index] & 0xFF) != signature[index]) {
                return false;
            }
        }

        return true;
    }
}
