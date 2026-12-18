package dev.fabmods.core.compat.emi.recipedump;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ApngTest {
    @Test
    void keepsOnePeriodStartingAtTheSmallestImage() {
        List<Apng.Frame> expected = List.of(new Apng.Frame(0, 2), new Apng.Frame(1, 1));
        assertEquals(expected, Apng.loop(new int[] {0, 0, 1, 0, 0, 1, 0, 0}));
        assertEquals(expected, Apng.loop(new int[] {1, 0, 0, 1, 0, 0, 1, 0}));
    }

    @Test
    void keepsTheWholeRecordingWithoutPeriod() {
        assertEquals(List.of(new Apng.Frame(2, 1), new Apng.Frame(0, 2), new Apng.Frame(1, 1)),
                Apng.loop(new int[] {2, 0, 0, 1}));
    }

    @Test
    void singleFrameStaysPlainPng() throws IOException {
        byte[] red = png(0xffff0000);
        assertArrayEquals(red, Apng.encode(List.of(red), Apng.loop(new int[] {0, 0, 0, 0})));
    }

    @Test
    void writesAnimation() throws IOException {
        byte[] apng = Apng.encode(List.of(png(0xffff0000), png(0xff0000ff)),
                List.of(new Apng.Frame(0, 2), new Apng.Frame(1, 3)));
        String chunks = new String(apng, StandardCharsets.ISO_8859_1);
        for (String type : List.of("acTL", "fcTL", "IDAT", "fdAT", "IEND")) {
            assertTrue(chunks.contains(type), type);
        }
        // Readers without APNG support show the first frame.
        assertEquals(0xffff0000, ImageIO.read(new ByteArrayInputStream(apng)).getRGB(0, 0));
    }

    private static byte[] png(int argb) throws IOException {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                image.setRGB(x, y, argb);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
