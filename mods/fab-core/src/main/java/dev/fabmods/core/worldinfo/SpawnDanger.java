package dev.fabmods.core.worldinfo;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * Whether it is dark enough for monsters, by the same rule as {@code Monster.isDarkEnoughToSpawn} but without its dice.
 * The biome and the ground can still keep them away.
 */
public enum SpawnDanger {
    NONE, AT_NIGHT, NOW;

    /** How much darker than by day the sky is at midnight. */
    private static final int NIGHT = 11;
    /** What a thunderstorm counts as at least. */
    private static final int THUNDER = 10;

    public static SpawnDanger at(Level level, BlockPos pos) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return NONE;
        }
        return of(level.dimensionType(), level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos), skyDarken(level));
    }

    public static SpawnDanger of(DimensionType type, int blockLight, int skyLight, int skyDarken) {
        int most = type.monsterSpawnLightTest().getMaxValue();
        if (blockLight > type.monsterSpawnBlockLightLimit() || blockLight > most) {
            return NONE;
        }
        if (skyLight - skyDarken <= most) {
            return NOW;
        }
        return !type.hasFixedTime() && skyLight - NIGHT <= most ? AT_NIGHT : NONE;
    }

    /** The client does not keep {@code Level.getSkyDarken} up to date, so this is {@code Level.updateSkyBrightness} again. */
    private static int skyDarken(Level level) {
        double rain = 1 - level.getRainLevel(1) * 5 / 16.0;
        double thunder = 1 - level.getThunderLevel(1) * 5 / 16.0;
        double day = 0.5 + 2 * Mth.clamp(Mth.cos(level.getTimeOfDay(1) * Mth.TWO_PI), -0.25, 0.25);
        int darken = (int) ((1 - day * rain * thunder) * 11);
        return level.isThundering() ? Math.max(darken, THUNDER) : darken;
    }
}
