package dev.fabmods.core.compat.gtmogs;

import com.quantumgarbage.gtmogs.api.worldgen.ores.GeneratedVeinMetadata;
import com.quantumgarbage.gtmogs.common.network.packets.prospecting.SPacketProspectOre;
import com.quantumgarbage.gtmogs.integration.map.cache.server.ServerCache;
import dev.fabmods.core.prospecting.FoundVein;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The ore veins of GregTech Modern Ore Generation: Standalone (GTMOGS). It remembers every vein it generated, and its
 * packet marks veins on the maps it supports (Xaero's, JourneyMap, FTB Chunks), as a right-click on their ore does.
 */
public final class OreVeins {
    public static final String MOD_ID = "gtmogs";

    private OreVeins() {
    }

    /** The veins whose middle is at most {@code radius} chunks from the player's chunk, the nearest first. */
    public static List<FoundVein> find(ServerPlayer player, int radius) {
        return around(player.serverLevel(), player.blockPosition(), radius).stream().map(vein -> found(vein, player)).toList();
    }

    /** Marks these veins on the player's map. */
    public static List<FoundVein> showOnMap(ServerPlayer player, int radius) {
        List<GeneratedVeinMetadata> veins = around(player.serverLevel(), player.blockPosition(), radius);
        if (!veins.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new SPacketProspectOre(player.level().dimension(), veins));
        }
        return veins.stream().map(vein -> found(vein, player)).toList();
    }

    private static List<GeneratedVeinMetadata> around(ServerLevel level, BlockPos pos, int radius) {
        ChunkPos middle = new ChunkPos(pos);
        // GTMOGS looks up veins by the cell of its grid that made them, but a vein may be a few blocks outside of it. So
        // ask for a larger area and pick by the vein's middle.
        return ServerCache.instance.getNearbyVeins(level.dimension(), pos, 16 * (radius + 2)).stream()
                .filter(vein -> middle.getChessboardDistance(new ChunkPos(vein.center())) <= radius)
                // GTMOGS leaves out veins that would be in the air, too
                .filter(vein -> !level.hasChunkAt(vein.center())
                        || vein.center().getY() < level.getHeight(Heightmap.Types.WORLD_SURFACE, vein.center().getX(), vein.center().getZ()))
                .distinct()
                .sorted(Comparator.comparingDouble(vein -> distance(vein, pos)))
                .toList();
    }

    private static FoundVein found(GeneratedVeinMetadata vein, ServerPlayer player) {
        String key = vein.definition().getKey().location().toLanguageKey("ore_vein");
        return new FoundVein(Component.translatable(key), distance(vein, player.blockPosition()));
    }

    private static double distance(GeneratedVeinMetadata vein, BlockPos pos) {
        return Math.hypot(vein.center().getX() - pos.getX(), vein.center().getZ() - pos.getZ());
    }
}
