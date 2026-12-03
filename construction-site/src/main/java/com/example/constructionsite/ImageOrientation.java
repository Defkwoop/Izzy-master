package com.example.constructionsite;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;

import com.drew.imaging.ImageProcessingException;
import com.drew.imaging.jpeg.JpegMetadataReader;
import com.drew.imaging.png.PngChunkReader;
import com.drew.imaging.png.PngChunkType;
import com.drew.imaging.riff.RiffHandler;
import com.drew.imaging.riff.RiffReader;
import com.drew.lang.ByteArrayReader;
import com.drew.lang.SequentialByteArrayReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifReader;

final class ImageOrientation {

    private ImageOrientation() {
    }

    static int read(byte[] data, String format)
            throws IOException, ImageProcessingException {

        Metadata metadata = switch (format) {
            case "jpeg", "jpg" ->
                JpegMetadataReader.readMetadata(
                new ByteArrayInputStream(data),
                List.of(new ExifReader())
                );
            case "png" ->
                readPngExif(data);
            case "webp" ->
                readWebpExif(data);
            default ->
                throw new IllegalArgumentException(
                        "Unsupported image format.");
        };

        ExifIFD0Directory directory
                = metadata.getFirstDirectoryOfType(
                        ExifIFD0Directory.class
                );

        Integer orientation = directory == null
                ? null
                : directory.getInteger(
                        ExifIFD0Directory.TAG_ORIENTATION
                );

        if (orientation == null) {
            return 1;
        }

        if (orientation < 1 || orientation > 8) {
            throw new IllegalArgumentException(
                    "Invalid image orientation.");
        }

        return orientation;
    }

    private static Metadata readPngExif(byte[] data)
            throws IOException, ImageProcessingException {

        Metadata metadata = new Metadata();

        // Copy EXIF chunks only. Skip compressed text and profiles.
        var chunks = new PngChunkReader().extract(
                new SequentialByteArrayReader(data),
                Set.of(PngChunkType.eXIf)
        );

        for (var chunk : chunks) {
            new ExifReader().extract(
                    new ByteArrayReader(chunk.getBytes()),
                    metadata
            );
        }

        return metadata;
    }

    private static Metadata readWebpExif(byte[] data)
            throws IOException, ImageProcessingException {

        Metadata metadata = new Metadata();

        new RiffReader().processRiff(
                new SequentialByteArrayReader(data),
                new RiffHandler() {

            @Override
            public boolean shouldAcceptRiffIdentifier(
                    String identifier) {
                return "WEBP".equals(identifier);
            }

            @Override
            public boolean shouldAcceptChunk(String fourCC) {
                return "EXIF".equals(fourCC);
            }

            @Override
            public boolean shouldAcceptList(String fourCC) {
                return false;
            }

            @Override
            public void processChunk(
                    String fourCC, byte[] payload) {

                if (!"EXIF".equals(fourCC)) {
                    return;
                }

                int offset
                        = ExifReader.startsWithJpegExifPreamble(payload)
                        ? 6
                        : 0;

                new ExifReader().extract(
                        new ByteArrayReader(payload),
                        metadata,
                        offset
                );
            }

            @Override
            public void addError(String message) {
                throw new IllegalArgumentException(
                        "Invalid WebP metadata.");
            }
        }
        );

        return metadata;
    }
}
