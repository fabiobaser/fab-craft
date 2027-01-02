package dev.fabmods.core.worldinfo.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.worldinfo.InfoRow;
import dev.fabmods.core.worldinfo.SpawnDanger;
import dev.fabmods.core.worldinfo.WorldInfo;
import dev.fabmods.core.worldinfo.WorldInfoPayload;
import dev.fabmods.core.worldinfo.WorldInfoRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The world info overlay: a few lines in a corner of the screen about where the player is, like those of GregTech: New
 * Horizons. Each client tick makes the lines, each frame only draws them.
 */
@Mod(value = FabCore.MOD_ID, dist = Dist.CLIENT)
public final class WorldInfoOverlay {
    private static final int PADDING = 3;
    private static final int LINE = 10;
    /** From the middle of the screen: half the hotbar, and the off hand or the attack indicator next to it. */
    private static final int HOTBAR = 91 + 29;
    /** The room that the game leaves below its subtitles and "Saving world". */
    private static final int VANILLA_MARGIN = 25;
    private static final float SMALLEST = 0.5F;

    private static final KeyMapping TOGGLE = new KeyMapping("key.fabcore.world_info", InputConstants.UNKNOWN.getValue(), "key.categories.fabcore");

    private static List<Component> lines = List.of();
    /** What the server was last asked for. */
    private static Set<InfoRow> asked = Set.of();
    /** How much smaller the overlay is, so that it fits next to the hotbar. */
    private static float fit = 1;
    /** The layer that is being drawn higher up. */
    @Nullable
    private static ResourceLocation moved;

    public WorldInfoOverlay(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, WorldInfoConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(TOGGLE));
        modEventBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerBelow(VanillaGuiLayers.CHAT,
                FabCore.id("world_info"), (graphics, delta) -> render(graphics)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
            lines = List.of();
            asked = Set.of();
            WorldInfo.forget();
        });
        // Last, because a canceled event has no Post that takes the move back.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RenderGuiLayerEvent.Pre.class, WorldInfoOverlay::beforeLayer);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RenderGuiLayerEvent.Post.class, WorldInfoOverlay::afterLayer);
    }

    private static void tick(Minecraft minecraft) {
        while (TOGGLE.consumeClick()) {
            WorldInfoConfig.ENABLED.set(!WorldInfoConfig.ENABLED.get());
            WorldInfoConfig.ENABLED.save();
        }
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        List<InfoRow> rows = WorldInfoConfig.ENABLED.get() ? WorldInfoConfig.rows() : List.of();
        ask(rows);
        List<Component> made = new ArrayList<>(rows.size());
        for (InfoRow row : rows) {
            Component value = value(row, minecraft, minecraft.level, minecraft.player);
            if (value != null) {
                made.add(Component.translatable("fabcore.world_info." + row.getSerializedName()).append(": ").withStyle(ChatFormatting.GRAY)
                        .append(value.copy().withStyle(style -> style.getColor() == null ? style.withColor(ChatFormatting.WHITE) : style)));
            }
        }
        lines = made;
    }

    /** Asks the server for the rows that only it knows, whenever they are others than before. */
    private static void ask(List<InfoRow> rows) {
        Set<InfoRow> wanted = new HashSet<>(rows);
        wanted.removeIf(row -> !row.fromServer());
        if (!wanted.equals(asked)) {
            asked = wanted;
            PacketDistributor.sendToServer(new WorldInfoRequest(wanted));
        }
    }

    /** The text of a row, or null if there is nothing to say here. */
    @Nullable
    private static Component value(InfoRow row, Minecraft minecraft, ClientLevel level, LocalPlayer player) {
        BlockPos pos = player.blockPosition();
        WorldInfoPayload server = WorldInfo.received();
        return switch (row) {
            // The game rule reducedDebugInfo hides the position on F3, so here too.
            case POSITION -> minecraft.showOnlyReducedInfo() ? null : Component.literal(pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ")
                    .append(text("direction." + player.getDirection().getName()));
            case CHUNK -> {
                ChunkPos chunk = player.chunkPosition();
                yield minecraft.showOnlyReducedInfo() ? null
                        : text("chunk.value", chunk.x, chunk.z, pos.getX() & 15, pos.getZ() & 15);
            }
            case BIOME -> level.getBiome(pos).unwrapKey().map(key -> named("biome", key.location())).orElse(null);
            case DIMENSION -> named("dimension", level.dimension().location());
            case LIGHT -> light(level, pos);
            case TIME -> level.dimensionType().hasFixedTime() ? null : text("time.value", level.getDayTime() / 24000 + 1, clock(level.getDayTime()));
            case CLAIM -> server.claim().map(WorldInfoOverlay::claim).orElse(null);
            case STAGE -> server.stage().orElse(null);
            case FPS -> Component.literal(Integer.toString(minecraft.getFps()));
            case TPS -> server.tenthTps().map(WorldInfoOverlay::tps).orElse(null);
            case PING -> {
                PlayerInfo info = player.connection.getPlayerInfo(player.getUUID());
                yield info == null ? null : text("ping.value", info.getLatency());
            }
            case WEATHER -> level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling()
                    ? text(level.isThundering() ? "weather.thunder" : level.isRaining() ? "weather.rain" : "weather.clear") : null;
            case MOON -> level.dimensionType().hasFixedTime() ? null : text("moon." + level.getMoonPhase());
            case SLIME_CHUNK -> server.slimeChunk().map(slime -> slime ? text("yes").withStyle(ChatFormatting.GREEN) : text("no")).orElse(null);
            case PLAYTIME -> server.playMinutes().map(minutes -> text("playtime.value", minutes / 60, minutes % 60)).orElse(null);
        };
    }

    private static Component light(ClientLevel level, BlockPos pos) {
        ChatFormatting color = switch (SpawnDanger.at(level, pos)) {
            case NOW -> ChatFormatting.RED;
            case AT_NIGHT -> ChatFormatting.YELLOW;
            case NONE -> ChatFormatting.GREEN;
        };
        MutableComponent block = Component.literal(Integer.toString(level.getBrightness(LightLayer.BLOCK, pos))).withStyle(color);
        return level.dimensionType().hasSkyLight() ? text("light.value", block, level.getBrightness(LightLayer.SKY, pos)) : block;
    }

    private static Component claim(WorldInfoPayload.Claim claim) {
        return claim.owner().<Component>map(owner -> claim.loaded() ? text("claim.loaded", owner) : owner).orElseGet(() -> text("claim.none"));
    }

    private static Component tps(int tenth) {
        return Component.literal(String.format(Locale.ROOT, "%.1f", tenth / 10.0))
                .withStyle(tenth >= 190 ? ChatFormatting.GREEN : tenth >= 150 ? ChatFormatting.YELLOW : ChatFormatting.RED);
    }

    /** The time of day as on a clock; the day of Minecraft begins at 6. */
    private static String clock(long dayTime) {
        long time = (dayTime + 6000) % 24000;
        return String.format(Locale.ROOT, "%02d:%02d", time / 1000, time % 1000 * 60 / 1000);
    }

    /** The name of a biome or dimension; a dimension without a translation gets one from its ID. */
    private static Component named(String type, ResourceLocation id) {
        StringBuilder name = new StringBuilder();
        for (String word : id.getPath().substring(id.getPath().lastIndexOf('/') + 1).split("_")) {
            name.append(name.isEmpty() ? "" : " ").append(word.isEmpty() ? "" : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return Component.translatableWithFallback(Util.makeDescriptionId(type, id), name.toString());
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("fabcore.world_info." + key, values);
    }

    // ---- drawing ----

    private static boolean isVisible(Minecraft minecraft) {
        return !lines.isEmpty() && minecraft.level != null && !minecraft.options.hideGui && !minecraft.getDebugOverlay().showDebugScreen();
    }

    private static int height() {
        return lines.size() * LINE - 1 + 2 * PADDING;
    }

    private static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!isVisible(minecraft)) {
            return;
        }
        Font font = minecraft.font;
        WorldInfoConfig.Corner corner = WorldInfoConfig.CORNER.get();
        int width = 2 * PADDING + lines.stream().mapToInt(font::width).max().orElse(0);
        int height = height();
        fit(corner, width, graphics.guiWidth());
        float scale = scale();
        float x = corner.right() ? graphics.guiWidth() - WorldInfoConfig.OFFSET_X.get() - width * scale : WorldInfoConfig.OFFSET_X.get();
        float y = corner.bottom() ? graphics.guiHeight() - WorldInfoConfig.OFFSET_Y.get() - height * scale : WorldInfoConfig.OFFSET_Y.get();
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.fill(0, 0, width, height, (int) (WorldInfoConfig.BACKGROUND.get() * 255) << 24);
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            graphics.drawString(font, line, corner.right() ? width - PADDING - font.width(line) : PADDING, PADDING + i * LINE, 0xFFFFFFFF);
        }
        graphics.pose().popPose();
    }

    private static float scale() {
        return WorldInfoConfig.SCALE.get().floatValue() * fit;
    }

    /** Becomes smaller at once when the overlay gets too wide, but larger only with room to spare, so that it does not flicker. */
    private static void fit(WorldInfoConfig.Corner corner, int width, int screen) {
        int room = screen / 2 - HOTBAR - WorldInfoConfig.OFFSET_X.get();
        float wanted = corner.bottom() ? Mth.clamp(room / (width * WorldInfoConfig.SCALE.get().floatValue()), SMALLEST, 1) : 1;
        if (wanted < fit || wanted == 1 || wanted > fit * 1.15F) {
            fit = wanted;
        }
    }

    /** What else is at the bottom right goes above the overlay: the subtitles and "Saving world" of the game, and layers of other mods. */
    private static void beforeLayer(RenderGuiLayerEvent.Pre event) {
        boolean vanilla = event.getName().equals(VanillaGuiLayers.SUBTITLE_OVERLAY) || event.getName().equals(VanillaGuiLayers.SAVING_INDICATOR);
        if (!vanilla && !WorldInfoConfig.ABOVE.get().contains(event.getName().toString())
                || WorldInfoConfig.CORNER.get() != WorldInfoConfig.Corner.BOTTOM_RIGHT || !isVisible(Minecraft.getInstance())) {
            return;
        }
        float up = WorldInfoConfig.OFFSET_Y.get() + height() * scale() - (vanilla ? VANILLA_MARGIN : 0);
        if (up > 0) {
            event.getGuiGraphics().pose().pushPose();
            event.getGuiGraphics().pose().translate(0, -up, 0);
            moved = event.getName();
        }
    }

    private static void afterLayer(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(moved)) {
            event.getGuiGraphics().pose().popPose();
            moved = null;
        }
    }
}
