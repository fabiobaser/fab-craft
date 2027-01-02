package dev.fabmods.core.worldinfo.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.worldinfo.InfoRow;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

/** The settings of the world info overlay in {@code fabcore-client.toml}, which the game also shows under Mods. */
final class WorldInfoConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("The overlay with the position, the chunk, the light and other facts about the world").translation(key("title")).push("world_info");
    }

    static final ModConfigSpec.BooleanValue ENABLED = BUILDER.comment("Whether the overlay is shown. A key can be set for this in the controls")
            .translation(key("enabled")).define("enabled", true);
    static final ModConfigSpec.EnumValue<Corner> CORNER = BUILDER.comment("The corner of the screen that the overlay is in")
            .translation(key("corner")).defineEnum("corner", Corner.BOTTOM_RIGHT);
    static final ModConfigSpec.IntValue OFFSET_X = BUILDER.comment("Distance from the side of the screen")
            .translation(key("offset_x")).defineInRange("offset_x", 2, 0, 1000);
    static final ModConfigSpec.IntValue OFFSET_Y = BUILDER.comment("Distance from the top or bottom of the screen")
            .translation(key("offset_y")).defineInRange("offset_y", 2, 0, 1000);
    static final ModConfigSpec.DoubleValue SCALE = BUILDER.comment("Size of the overlay. At the bottom it becomes smaller by itself where it would cover the hotbar")
            .translation(key("scale")).defineInRange("scale", 1.0, 0.25, 3.0);
    static final ModConfigSpec.DoubleValue BACKGROUND = BUILDER.comment("How dark the background is, from 0 (none) to 1 (black)")
            .translation(key("background")).defineInRange("background", 0.5, 0.0, 1.0);
    private static final ModConfigSpec.ConfigValue<List<? extends String>> ORDER = BUILDER
            .comment("The rows from top to bottom. Rows that are missing here come last", "Names: " + String.join(", ", names()))
            .translation(key("order")).defineList("order", names(), () -> names().getFirst(), name -> names().contains(name));
    static final ModConfigSpec.ConfigValue<List<? extends String>> ABOVE = BUILDER
            .comment("GUI layers of other mods at the bottom right, which go above the overlay when it is there too")
            .translation(key("above")).defineListAllowEmpty("above", List.of("elementals:powers_hud"), () -> "",
                    id -> id instanceof String name && ResourceLocation.tryParse(name) != null);
    private static final Map<InfoRow, ModConfigSpec.BooleanValue> SHOWN = new EnumMap<>(InfoRow.class);

    static {
        BUILDER.comment("Which rows are shown").translation(key("rows")).push("rows");
        for (InfoRow row : InfoRow.values()) {
            SHOWN.put(row, BUILDER.translation("fabcore.world_info." + row.getSerializedName()).define(row.getSerializedName(), row.shownByDefault()));
        }
        BUILDER.pop(2);
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private WorldInfoConfig() {
    }

    /** The rows to show, from top to bottom. */
    static List<InfoRow> rows() {
        Set<InfoRow> order = new LinkedHashSet<>();
        for (String name : ORDER.get()) {
            for (InfoRow row : InfoRow.values()) {
                if (row.getSerializedName().equals(name)) {
                    order.add(row);
                }
            }
        }
        order.addAll(Arrays.asList(InfoRow.values()));
        List<InfoRow> rows = new ArrayList<>(order);
        rows.removeIf(row -> !SHOWN.get(row).get());
        return rows;
    }

    private static List<String> names() {
        return Arrays.stream(InfoRow.values()).map(InfoRow::getSerializedName).toList();
    }

    private static String key(String name) {
        return FabCore.MOD_ID + ".world_info.config." + name;
    }

    enum Corner implements TranslatableEnum {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

        boolean right() {
            return this == TOP_RIGHT || this == BOTTOM_RIGHT;
        }

        boolean bottom() {
            return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
        }

        @Override
        public Component getTranslatedName() {
            return Component.translatable(key("corner." + name().toLowerCase(java.util.Locale.ROOT)));
        }
    }
}
