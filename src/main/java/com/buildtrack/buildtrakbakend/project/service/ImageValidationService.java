package com.buildtrack.buildtrakbakend.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Set;

/**
 * Rejects anything that is not a real image before it reaches Cloudinary.
 *
 * <p>The client's own checks are convenience only - a request can be sent
 * straight to the API - so this is the boundary that actually enforces it.
 */
@Service
public class ImageValidationService {

    // SVG is deliberately absent: it is an image but it can carry script, and
    // the compression step cannot process it either.
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "image/bmp",
            "image/webp"
    );

    private static final String ACCEPTED_LABEL =
            "JPEG, PNG, GIF, BMP or WebP";

    private static final String NOT_AN_IMAGE =
            "This file is not an image. Only " + ACCEPTED_LABEL
                    + " files can be uploaded.";

    // A file within the 10 MB request limit can still decode into an enormous
    // bitmap, so the dimensions are read from the header and checked before
    // anything decodes the pixels.
    private static final long MAX_PIXELS = 50_000_000L;

    public void validate(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        requireAllowedContentType(file);
        requireImageSignature(file);
        requireReadableImage(file);
    }

    // The declared type is the cheapest filter, and trivially forged, so it
    // only screens out the obvious cases.
    private void requireAllowedContentType(MultipartFile file) {

        String contentType = file.getContentType();

        if (contentType == null) {
            throw new IllegalArgumentException(NOT_AN_IMAGE);
        }

        String normalized = contentType.split(";")[0].trim()
                .toLowerCase(java.util.Locale.ROOT);

        if (!ALLOWED_CONTENT_TYPES.contains(normalized)) {
            throw new IllegalArgumentException(NOT_AN_IMAGE);
        }
    }

    // The real check on the content: a renamed executable sent with an image
    // content type fails here.
    private void requireImageSignature(MultipartFile file) throws IOException {

        byte[] header = new byte[12];
        int read;

        try (InputStream inputStream = file.getInputStream()) {
            read = inputStream.readNBytes(header, 0, header.length);
        }

        if (!hasImageSignature(header, read)) {
            throw new IllegalArgumentException(NOT_AN_IMAGE);
        }
    }

    private boolean hasImageSignature(byte[] header, int length) {

        // JPEG: FF D8 FF
        if (length >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return true;
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (length >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 'P'
                && header[2] == 'N'
                && header[3] == 'G'
                && (header[4] & 0xFF) == 0x0D
                && (header[5] & 0xFF) == 0x0A
                && (header[6] & 0xFF) == 0x1A
                && (header[7] & 0xFF) == 0x0A) {
            return true;
        }

        // GIF: "GIF8"
        if (length >= 4
                && header[0] == 'G'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == '8') {
            return true;
        }

        // WebP: "RIFF" then the size, then "WEBP"
        if (length >= 12
                && header[0] == 'R'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == 'F'
                && header[8] == 'W'
                && header[9] == 'E'
                && header[10] == 'B'
                && header[11] == 'P') {
            return true;
        }

        // BMP: "BM"
        return length >= 2 && header[0] == 'B' && header[1] == 'M';
    }

    // Confirms the bytes really decode as an image and bounds its size. The
    // reader takes the dimensions from the header, so a decompression bomb is
    // rejected without ever being decoded.
    private void requireReadableImage(MultipartFile file) throws IOException {

        try (InputStream inputStream = file.getInputStream();
             ImageInputStream imageStream =
                     ImageIO.createImageInputStream(inputStream)) {

            if (imageStream == null) {
                throw new IllegalArgumentException(NOT_AN_IMAGE);
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(imageStream);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException(NOT_AN_IMAGE);
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(imageStream);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0) {
                    throw new IllegalArgumentException(NOT_AN_IMAGE);
                }

                if ((long) width * (long) height > MAX_PIXELS) {
                    throw new IllegalArgumentException(
                            "This image is too large to process. "
                                    + "Please upload a smaller image."
                    );
                }

            } catch (IOException exception) {

                // A header the reader cannot parse means the file is damaged
                // or is not the image it claims to be, which is the caller's
                // mistake rather than a server fault.
                throw new IllegalArgumentException(NOT_AN_IMAGE);

            } finally {
                reader.dispose();
            }
        }
    }
}
