package com.example.constructionsite;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.exif.ExifIFD0Directory;

final class ImageSanitizer {

    private static final int MAX_SIDE = 8192;

    private ImageSanitizer() {
    }

    record CleanImage(
            byte[] data,
            String contentType,
            String extension) {
    }

    static CleanImage forProject(byte[] data) {
        return clean(
                data,
                5 * 1024 * 1024,
                4_000_000L,
                true
        );
    }

    static CleanImage clean(
            byte[] data,
            int maxBytes,
            long maxPixels,
            boolean allowWebp) {

        if (data == null
                || data.length == 0
                || data.length > maxBytes) {
            throw new IllegalArgumentException(
                    "Invalid image size.");
        }

        ImageReader reader = null;
        BufferedImage decoded = null;
        BufferedImage cleaned = null;

        try (var input = new MemoryCacheImageInputStream(
                new ByteArrayInputStream(data))) {

            var readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException(
                        "Invalid image.");
            }

            reader = readers.next();

            String format = reader.getFormatName()
                    .toLowerCase(Locale.ROOT);

            boolean supported =
                    format.equals("jpeg")
                    || format.equals("jpg")
                    || format.equals("png")
                    || (allowWebp && format.equals("webp"));

            if (!supported) {
                throw new IllegalArgumentException(
                        "Unsupported image format.");
            }

            reader.setInput(input, true, true);

            int width = reader.getWidth(0);
            int height = reader.getHeight(0);

            if (width <= 0
                    || height <= 0
                    || width > MAX_SIDE
                    || height > MAX_SIDE
                    || (long) width * height > maxPixels) {
                throw new IllegalArgumentException(
                        "Use an image with at most "
                        + maxPixels + " pixels and "
                        + MAX_SIDE + " pixels per side.");
            }

            int orientation = readOrientation(data);

            decoded = reader.read(0);

            if (decoded == null
                    || decoded.getWidth() != width
                    || decoded.getHeight() != height) {
                throw new IllegalArgumentException(
                        "Invalid image.");
            }

            boolean png = format.equals("png")
                    || decoded.getColorModel().hasAlpha();

            cleaned = copyOriented(
                    decoded,
                    orientation,
                    png
            );

            byte[] result = encode(
                    cleaned,
                    png,
                    maxBytes
            );

            return new CleanImage(
                    result,
                    png ? "image/png" : "image/jpeg",
                    png ? ".png" : ".jpg"
            );

        } catch (IOException | ImageProcessingException exception) {
            throw new IllegalArgumentException(
                    "The image could not be processed.",
                    exception
            );
        } finally {
            if (reader != null) {
                reader.dispose();
            }
            if (decoded != null) {
                decoded.flush();
            }
            if (cleaned != null) {
                cleaned.flush();
            }
        }
    }

    private static int readOrientation(byte[] data)
            throws IOException, ImageProcessingException {

        var metadata = ImageMetadataReader.readMetadata(
                new ByteArrayInputStream(data)
        );

        var directory = metadata.getFirstDirectoryOfType(
                ExifIFD0Directory.class
        );

        Integer orientation = directory == null
                ? null
                : directory.getInteger(
                        ExifIFD0Directory.TAG_ORIENTATION);

        if (orientation == null) {
            return 1;
        }

        if (orientation < 1 || orientation > 8) {
            throw new IllegalArgumentException(
                    "Invalid image orientation.");
        }

        return orientation;
    }

    private static BufferedImage copyOriented(
            BufferedImage source,
            int orientation,
            boolean png) {

        int width = source.getWidth();
        int height = source.getHeight();
        boolean swap = orientation >= 5;

        BufferedImage result = new BufferedImage(
                swap ? height : width,
                swap ? width : height,
                png
                        ? BufferedImage.TYPE_INT_ARGB
                        : BufferedImage.TYPE_INT_RGB
        );

        AffineTransform transform = switch (orientation) {
            case 2 ->
                new AffineTransform(-1, 0, 0, 1, width, 0);
            case 3 ->
                new AffineTransform(-1, 0, 0, -1, width, height);
            case 4 ->
                new AffineTransform(1, 0, 0, -1, 0, height);
            case 5 ->
                new AffineTransform(0, 1, 1, 0, 0, 0);
            case 6 ->
                new AffineTransform(0, 1, -1, 0, height, 0);
            case 7 ->
                new AffineTransform(0, -1, -1, 0, height, width);
            case 8 ->
                new AffineTransform(0, -1, 1, 0, 0, width);
            default ->
                new AffineTransform();
        };

        Graphics2D graphics = result.createGraphics();

        try {
            graphics.drawImage(source, transform, null);
        } finally {
            graphics.dispose();
        }

        return result;
    }

    private static byte[] encode(
            BufferedImage image,
            boolean png,
            int maxBytes) throws IOException {

        for (float quality : new float[]{0.85f, 0.75f, 0.65f}) {
            byte[] data = writeImage(image, png, quality);

            if (data.length <= maxBytes) {
                return data;
            }

            if (png) {
                break;
            }
        }

        throw new IllegalArgumentException(
                "The processed image is too large. "
                + "Use a smaller image.");
    }

    private static byte[] writeImage(
            BufferedImage image,
            boolean png,
            float quality) throws IOException {

        var writers = ImageIO.getImageWritersByFormatName(
                png ? "png" : "jpeg"
        );

        if (!writers.hasNext()) {
            throw new IllegalStateException(
                    "Image encoder is unavailable.");
        }

        ImageWriter writer = writers.next();
        ByteArrayOutputStream bytes =
                new ByteArrayOutputStream();

        try (var output = new MemoryCacheImageOutputStream(bytes)) {
            writer.setOutput(output);

            ImageWriteParam parameters =
                    writer.getDefaultWriteParam();

            if (!png && parameters.canWriteCompressed()) {
                parameters.setCompressionMode(
                        ImageWriteParam.MODE_EXPLICIT);
                parameters.setCompressionQuality(quality);

                if (parameters instanceof JPEGImageWriteParam jpeg) {
                    jpeg.setOptimizeHuffmanTables(true);
                }
            }

            // Write fresh pixels without the original metadata.
            writer.write(
                    null,
                    new IIOImage(image, null, null),
                    parameters
            );

            output.flush();
            return bytes.toByteArray();

        } finally {
            writer.dispose();
        }
    }
}