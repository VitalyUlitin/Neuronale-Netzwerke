package io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class ImageReader {
    private ImageReader() {
    }

    /**
     * Reads an image as an RGB tensor with shape [height][width][3].
     * Each channel is normalized to the range 0.0 through 1.0.
     * Alpha values are ignored.
     */
    public static double[][][] readImage(String source) throws IOException {
        Objects.requireNonNull(source, "source darf nicht null sein.");

        BufferedImage image;
        InputStream resource = ImageReader.class.getResourceAsStream(
                source.startsWith("/") ? source : "/" + source
        );

        if (resource != null) {
            try (resource) {
                image = ImageIO.read(resource);
            }
        } else {
            try (InputStream file = Files.newInputStream(Path.of(source))) {
                image = ImageIO.read(file);
            }
        }

        if (image == null) {
            throw new IOException("Kein unterstütztes Bildformat: " + source);
        }

        double[][][] pixels = new double[image.getHeight()][image.getWidth()][3];

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                pixels[y][x][0] = ((rgb >> 16) & 0xFF) / 255.0;
                pixels[y][x][1] = ((rgb >> 8) & 0xFF) / 255.0;
                pixels[y][x][2] = (rgb & 0xFF) / 255.0;
            }
        }

        return pixels;
    }
}
