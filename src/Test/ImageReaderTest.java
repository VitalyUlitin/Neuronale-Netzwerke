package Test;

import io.ImageReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageReaderTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void readsRgbPixelsAndNormalizesChannels() throws IOException {
        BufferedImage image = new BufferedImage(2, 1, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, 0xFF8000);
        image.setRGB(1, 0, 0x0000FF);
        Path imagePath = temporaryDirectory.resolve("pixels.png");
        ImageIO.write(image, "png", imagePath.toFile());

        double[][][] pixels = ImageReader.readImage(imagePath.toString());

        assertEquals(1, pixels.length);
        assertEquals(2, pixels[0].length);
        assertEquals(1.0, pixels[0][0][0], 0.000001);
        assertEquals(128.0 / 255.0, pixels[0][0][1], 0.000001);
        assertEquals(0.0, pixels[0][0][2], 0.000001);
        assertEquals(1.0, pixels[0][1][2], 0.000001);
    }

    @Test
    void rejectsUnsupportedImageData() throws IOException {
        Path imagePath = temporaryDirectory.resolve("not-an-image.txt");
        java.nio.file.Files.writeString(imagePath, "not an image");

        assertThrows(IOException.class, () -> ImageReader.readImage(imagePath.toString()));
    }
}
