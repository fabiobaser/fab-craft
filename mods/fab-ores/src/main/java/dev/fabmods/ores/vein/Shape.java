package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A vein from above: a turned ellipse with an uneven rim.
 *
 * @param radiusX half its length, before it is turned
 * @param radiusZ half its width
 * @param angle   how far it is turned
 * @param phase3  turns the three large bulges of the rim
 * @param phase5  turns the five small ones
 */
public record Shape(double radiusX, double radiusZ, double angle, double phase3, double phase5) {
    private static final int OUTLINE_POINTS = 48;

    public static final Codec<Shape> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.DOUBLE.fieldOf("radius_x").forGetter(Shape::radiusX),
            Codec.DOUBLE.fieldOf("radius_z").forGetter(Shape::radiusZ),
            Codec.DOUBLE.fieldOf("angle").forGetter(Shape::angle),
            Codec.DOUBLE.fieldOf("phase_3").forGetter(Shape::phase3),
            Codec.DOUBLE.fieldOf("phase_5").forGetter(Shape::phase5)
    ).apply(i, Shape::new));
    public static final StreamCodec<ByteBuf, Shape> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Shape::radiusX,
            ByteBufCodecs.DOUBLE, Shape::radiusZ,
            ByteBufCodecs.DOUBLE, Shape::angle,
            ByteBufCodecs.DOUBLE, Shape::phase3,
            ByteBufCodecs.DOUBLE, Shape::phase5,
            Shape::new);

    static Shape random(Vein.Range diameter, RandomSource random) {
        return new Shape(diameter.at(random.nextDouble()) / 2, diameter.at(random.nextDouble()) / 2,
                random.nextDouble() * Math.PI, random.nextDouble() * Mth.TWO_PI, random.nextDouble() * Mth.TWO_PI);
    }

    /** For a vein whose shape is not known: one of its mean size. */
    public static Shape mean(Vein.Range diameter) {
        double radius = diameter.at(0.5) / 2;
        return new Shape(radius, radius, 0, 0, 0);
    }

    /** How far out a column is: 0 in the middle, 1 at the rim. */
    double rim(int dx, int dz) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double u = (dx * cos + dz * sin) / radiusX;
        double v = (dz * cos - dx * sin) / radiusZ;
        return Math.sqrt(u * u + v * v) / bulge(Math.atan2(v, u));
    }

    /** The rim in one direction, as a share of the radius. */
    private double bulge(double direction) {
        return 0.86 + 0.08 * Math.sin(3 * direction + phase3) + 0.06 * Math.sin(5 * direction + phase5);
    }

    /** Points on the rim, in order. */
    public List<BlockPos> outline(BlockPos middle) {
        return IntStream.range(0, OUTLINE_POINTS).mapToObj(point -> {
            double direction = Mth.TWO_PI * point / OUTLINE_POINTS;
            double u = bulge(direction) * Math.cos(direction) * radiusX;
            double v = bulge(direction) * Math.sin(direction) * radiusZ;
            return middle.offset((int) Math.round(u * Math.cos(angle) - v * Math.sin(angle)), 0,
                    (int) Math.round(u * Math.sin(angle) + v * Math.cos(angle)));
        }).toList();
    }
}
