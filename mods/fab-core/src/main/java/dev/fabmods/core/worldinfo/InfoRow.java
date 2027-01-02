package dev.fabmods.core.worldinfo;

import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.util.StringRepresentable;

/**
 * The rows of the world info overlay, in their default order. To add one: a constant here, its text in
 * {@code WorldInfoOverlay.value} and its name {@code fabcore.world_info.<name>}; if only the server knows the value, also
 * a field in {@link WorldInfoPayload} that {@link WorldInfo} fills.
 */
public enum InfoRow implements StringRepresentable {
    POSITION(true, false),
    CHUNK(true, false),
    BIOME(true, false),
    DIMENSION(true, false),
    LIGHT(true, false),
    TIME(true, false),
    CLAIM(false, true),
    STAGE(false, true),
    FPS(false, false),
    TPS(false, true),
    PING(false, false),
    WEATHER(false, false),
    MOON(false, false),
    SLIME_CHUNK(false, true),
    PLAYTIME(false, true);

    public static final Codec<InfoRow> CODEC = StringRepresentable.fromEnum(InfoRow::values);

    private final boolean shownByDefault;
    private final boolean fromServer;

    InfoRow(boolean shownByDefault, boolean fromServer) {
        this.shownByDefault = shownByDefault;
        this.fromServer = fromServer;
    }

    public boolean shownByDefault() {
        return shownByDefault;
    }

    /** Whether the client has to ask the server for the value. */
    public boolean fromServer() {
        return fromServer;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The rows as bits, for the network. */
    static int mask(Collection<InfoRow> rows) {
        int mask = 0;
        for (InfoRow row : rows) {
            mask |= 1 << row.ordinal();
        }
        return mask;
    }

    /** The rows from the server in the bits; others and unknown bits are ignored. */
    static Set<InfoRow> serverRows(int mask) {
        Set<InfoRow> rows = EnumSet.noneOf(InfoRow.class);
        for (InfoRow row : values()) {
            if (row.fromServer && (mask & 1 << row.ordinal()) != 0) {
                rows.add(row);
            }
        }
        return rows;
    }
}
