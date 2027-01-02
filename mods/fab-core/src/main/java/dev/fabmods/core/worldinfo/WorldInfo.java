package dev.fabmods.core.worldinfo;

import dev.fabmods.core.compat.corequests.QuestBook;
import dev.fabmods.core.compat.corequests.QuestStages;
import dev.fabmods.core.compat.ftbchunks.ChunkClaims;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.TimeUtil;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The server side of the world info overlay: tells each player the values that the client cannot know. A client asks for
 * the rows it shows, so a player who shows none of them costs nothing, and a value is only sent when it has changed.
 */
public final class WorldInfo {
    /** Ticks between two looks at the values. */
    private static final int INTERVAL = 10;
    /** What Minecraft itself mixes into the seed for slime chunks, see {@code Slime.checkSlimeSpawnRules}. */
    private static final long SLIME_SALT = 987234911L;

    private static final Map<UUID, Viewer> VIEWERS = new HashMap<>();
    /** What the server last told this client. Only used on the client, but free of client classes. */
    private static volatile WorldInfoPayload received = WorldInfoPayload.EMPTY;

    private WorldInfo() {
    }

    public static void register(IEventBus modEventBus) {
        WorldInfoSettings.register();
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToServer(WorldInfoRequest.TYPE, WorldInfoRequest.CODEC, (request, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        request(player, request.rows());
                    }
                })
                .playToClient(WorldInfoPayload.TYPE, WorldInfoPayload.CODEC, (payload, context) -> received = payload));
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> VIEWERS.remove(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> VIEWERS.clear());
    }

    public static WorldInfoPayload received() {
        return received;
    }

    /** Called by the client when it leaves a world. */
    public static void forget() {
        received = WorldInfoPayload.EMPTY;
    }

    private static void request(ServerPlayer player, Set<InfoRow> rows) {
        if (rows.isEmpty()) {
            VIEWERS.remove(player.getUUID());
        } else {
            VIEWERS.put(player.getUUID(), new Viewer(rows));
        }
    }

    private static void tick(MinecraftServer server) {
        if (VIEWERS.isEmpty() || server.getTickCount() % INTERVAL != 0) {
            return;
        }
        VIEWERS.forEach((id, viewer) -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) {
                return;
            }
            WorldInfoPayload now = collect(player, viewer.rows, WorldInfoSettings.get());
            if (!now.equals(viewer.sent)) {
                viewer.sent = now;
                PacketDistributor.sendToPlayer(player, now);
            }
        });
    }

    /** The values of the rows for this player, without those that the settings keep to the server. */
    public static WorldInfoPayload collect(ServerPlayer player, Set<InfoRow> rows, WorldInfoSettings settings) {
        ChunkPos chunk = player.chunkPosition();
        boolean slimes = player.level().dimension() == Level.OVERWORLD;
        return new WorldInfoPayload(
                shows(InfoRow.CLAIM, rows, settings) && ModList.get().isLoaded(ChunkClaims.MOD_ID)
                        ? ChunkClaims.at(player, chunk) : Optional.empty(),
                shows(InfoRow.STAGE, rows, settings) && ModList.get().isLoaded(QuestBook.MOD_ID)
                        ? QuestStages.current(player, settings) : Optional.empty(),
                shows(InfoRow.TPS, rows, settings) ? Optional.of(tenthTps(player.server)) : Optional.empty(),
                shows(InfoRow.SLIME_CHUNK, rows, settings) && slimes
                        ? Optional.of(isSlimeChunk(chunk, player.serverLevel().getSeed())) : Optional.empty(),
                shows(InfoRow.PLAYTIME, rows, settings)
                        ? Optional.of(player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / 1200) : Optional.empty());
    }

    private static boolean shows(InfoRow row, Set<InfoRow> rows, WorldInfoSettings settings) {
        return rows.contains(row) && settings.serverRows().contains(row);
    }

    public static boolean isSlimeChunk(ChunkPos chunk, long seed) {
        return WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, seed, SLIME_SALT).nextInt(10) == 0;
    }

    private static int tenthTps(MinecraftServer server) {
        return tenthTps(server.tickRateManager().tickrate(), server.getAverageTickTimeNanos() / (double) TimeUtil.NANOSECONDS_PER_MILLISECOND);
    }

    /** Ticks per second times ten: the wanted rate, or less if a tick takes longer than it may. */
    public static int tenthTps(float wanted, double millisPerTick) {
        return (int) Math.round(10 * Math.min(wanted, 1000 / Math.max(millisPerTick, 0.001)));
    }

    private static final class Viewer {
        private final Set<InfoRow> rows;
        private WorldInfoPayload sent;

        private Viewer(Set<InfoRow> rows) {
            this.rows = rows;
        }
    }
}
