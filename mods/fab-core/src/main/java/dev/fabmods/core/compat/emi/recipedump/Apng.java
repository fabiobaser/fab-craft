package dev.fabmods.core.compat.emi.recipedump;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Turns frames sampled once per tick into a looping animated PNG. Pure JDK code without game
 * access.
 */
final class Apng {
    private static final int SIGNATURE_LENGTH = 8;
    private static final int TICKS_PER_SECOND = 20;

    /** One animation frame: an index into the distinct images and how many ticks it is shown. */
    record Frame(int image, int ticks) {}

    private Apng() {}

    /**
     * Reduces per-tick samples (ids of distinct images) to one loop. A period counts only if the
     * samples show it at least twice; otherwise the whole recording is the loop. A periodic loop
     * starts at a fixed point, so that it does not depend on when the recording began.
     */
    static List<Frame> loop(int[] samples) {
        int period = period(samples);
        int[] loop = new int[period];
        System.arraycopy(samples, 0, loop, 0, period);
        if (period <= samples.length / 2) {
            loop = smallestRotation(loop);
        }
        List<Frame> frames = new ArrayList<>();
        for (int image : loop) {
            int last = frames.size() - 1;
            if (last >= 0 && frames.get(last).image() == image) {
                frames.set(last, new Frame(image, frames.get(last).ticks() + 1));
            } else {
                frames.add(new Frame(image, 1));
            }
        }
        return Collections.unmodifiableList(frames);
    }

    private static int period(int[] samples) {
        for (int p = 1; p <= samples.length / 2; p++) {
            int i = p;
            while (i < samples.length && samples[i] == samples[i - p]) {
                i++;
            }
            if (i == samples.length) {
                return p;
            }
        }
        return samples.length;
    }

    /** Image ids are assigned by the caller in a content-defined order, see {@link StackVisuals}. */
    private static int[] smallestRotation(int[] loop) {
        int n = loop.length;
        int best = 0;
        for (int start = 1; start < n; start++) {
            for (int i = 0; i < n; i++) {
                int a = loop[(start + i) % n];
                int b = loop[(best + i) % n];
                if (a != b) {
                    if (a < b) {
                        best = start;
                    }
                    break;
                }
            }
        }
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = loop[(best + i) % n];
        }
        return out;
    }

    /**
     * Encodes an endlessly looping APNG. All images must be PNGs of the same size and pixel format.
     * A single frame is returned as the plain PNG.
     */
    static byte[] encode(List<byte[]> images, List<Frame> frames) {
        if (frames.size() == 1) {
            return images.get(frames.get(0).image());
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            byte[] first = images.get(frames.get(0).image());
            out.write(first, 0, SIGNATURE_LENGTH);
            byte[] header = data(first, "IHDR");
            chunk(out, "IHDR", header);
            chunk(out, "acTL", ByteBuffer.allocate(8).putInt(frames.size()).putInt(0).array());
            int sequence = 0;
            for (int i = 0; i < frames.size(); i++) {
                Frame frame = frames.get(i);
                chunk(out, "fcTL", ByteBuffer.allocate(26)
                        .putInt(sequence++)
                        .put(header, 0, 8) // width, height
                        .putInt(0).putInt(0) // offset
                        .putShort((short) frame.ticks()).putShort((short) TICKS_PER_SECOND)
                        .put((byte) 0).put((byte) 0) // dispose: none, blend: replace
                        .array());
                byte[] pixels = data(images.get(frame.image()), "IDAT");
                if (i == 0) {
                    chunk(out, "IDAT", pixels);
                } else {
                    chunk(out, "fdAT",
                            ByteBuffer.allocate(4 + pixels.length).putInt(sequence++).put(pixels).array());
                }
            }
            chunk(out, "IEND", new byte[0]);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Concatenated data of all chunks of one type. */
    private static byte[] data(byte[] png, String type) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteBuffer in = ByteBuffer.wrap(png).position(SIGNATURE_LENGTH);
        byte[] name = new byte[4];
        while (in.remaining() >= 12) {
            int length = in.getInt();
            in.get(name);
            if (type.equals(new String(name, StandardCharsets.US_ASCII))) {
                out.write(png, in.position(), length);
            }
            in.position(in.position() + length + 4); // data, CRC
        }
        return out.toByteArray();
    }

    private static void chunk(DataOutputStream out, String type, byte[] data) throws IOException {
        byte[] name = type.getBytes(StandardCharsets.US_ASCII);
        CRC32 crc = new CRC32();
        crc.update(name);
        crc.update(data);
        out.writeInt(data.length);
        out.write(name);
        out.write(data);
        out.writeInt((int) crc.getValue());
    }
}
