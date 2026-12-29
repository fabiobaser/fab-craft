package dev.fabmods.ores.vein;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * A vein at its place. Its shape follows from a few numbers and its seed alone, so each chunk makes its own part of it,
 * and the parts fit together in whatever order the chunks generate.
 *
 * <p>From above it is a turned ellipse with an uneven rim, from the side a lens.
 */
public final class PlacedVein {
    private final Holder.Reference<Vein> vein;
    private final BlockPos middle;
    private final double radiusX;
    private final double radiusZ;
    private final double cos;
    private final double sin;
    private final double phase3;
    private final double phase5;
    private final long seed;

    public PlacedVein(Holder.Reference<Vein> vein, int x, int z, RandomSource random) {
        this.vein = vein;
        Vein values = vein.value();
        middle = new BlockPos(x, random.nextIntBetweenInclusive(values.middleY().min(), values.middleY().max()), z);
        radiusX = values.diameter().at(random.nextDouble()) / 2;
        radiusZ = values.diameter().at(random.nextDouble()) / 2;
        double angle = random.nextDouble() * Math.PI;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
        phase3 = random.nextDouble() * Mth.TWO_PI;
        phase5 = random.nextDouble() * Mth.TWO_PI;
        seed = random.nextLong();
    }

    public Holder.Reference<Vein> vein() {
        return vein;
    }

    public ResourceLocation id() {
        return vein.key().location();
    }

    public BlockPos middle() {
        return middle;
    }

    /** A box around the vein. */
    public BoundingBox box() {
        int radius = Mth.ceil(Math.max(radiusX, radiusZ));
        int height = Mth.ceil(vein.value().thickness() / 2.0);
        return new BoundingBox(middle.getX() - radius, middle.getY() - height, middle.getZ() - radius,
                middle.getX() + radius, middle.getY() + height, middle.getZ() + radius);
    }

    /** Calls {@code ore} for each ore block of the vein in this area. The position is reused. */
    public void forEachOre(BoundingBox area, BiConsumer<BlockPos, Block> ore) {
        BoundingBox box = box();
        Vein values = vein.value();
        double halfThickness = values.thickness() / 2.0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(area.minX(), box.minX()); x <= Math.min(area.maxX(), box.maxX()); x++) {
            for (int z = Math.max(area.minZ(), box.minZ()); z <= Math.min(area.maxZ(), box.maxZ()); z++) {
                double rim = rim(x - middle.getX(), z - middle.getZ());
                if (rim >= 1) {
                    continue;
                }
                double rim4 = rim * rim * rim * rim;
                double half = halfThickness * Math.sqrt(1 - rim4);
                double chance = values.density() * (1 - 0.6 * rim4);
                // The middle of the vein is the middle of a block if the thickness is odd.
                double middleY = middle.getY() + (values.thickness() % 2 == 0 ? 0 : 0.5);
                int top = Math.min(area.maxY(), Mth.floor(middleY + half - 0.5));
                for (int y = Math.max(area.minY(), Mth.ceil(middleY - half - 0.5)); y <= top; y++) {
                    long random = mix(seed + x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L);
                    if ((random >>> 32) * 0x1p-32 < chance) {
                        double height = (y + 0.5 - middleY) / values.thickness() + 0.5;
                        ore.accept(pos.set(x, y, z), values.ores().at(height, (random & 0xFFFFFFFFL) * 0x1p-32));
                    }
                }
            }
        }
    }

    /** How far out a column is: 0 in the middle, 1 at the rim. */
    private double rim(int dx, int dz) {
        double u = (dx * cos + dz * sin) / radiusX;
        double v = (dz * cos - dx * sin) / radiusZ;
        double angle = Math.atan2(v, u);
        return Math.sqrt(u * u + v * v) / (0.86 + 0.08 * Math.sin(3 * angle + phase3) + 0.06 * Math.sin(5 * angle + phase5));
    }

    /** Spreads the bits of a number (the finalizer of SplitMix64). */
    static long mix(long z) {
        z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
        z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
        return z ^ z >>> 31;
    }
}
