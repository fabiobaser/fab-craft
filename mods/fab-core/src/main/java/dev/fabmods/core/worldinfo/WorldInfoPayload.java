package dev.fabmods.core.worldinfo;

import dev.fabmods.core.FabCore;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The values of the overlay that only the server knows. What the client did not ask for, the settings do not allow or a
 * missing mod would know is empty, and the overlay leaves that row out.
 *
 * @param tenthTps ticks per second, times ten
 * @param playMinutes how long the player has played in this world
 */
public record WorldInfoPayload(Optional<Claim> claim, Optional<Component> stage, Optional<Integer> tenthTps,
        Optional<Boolean> slimeChunk, Optional<Integer> playMinutes) implements CustomPacketPayload {
    public static final Type<WorldInfoPayload> TYPE = new Type<>(FabCore.id("world_info"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WorldInfoPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(Claim.CODEC), WorldInfoPayload::claim,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), WorldInfoPayload::stage,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), WorldInfoPayload::tenthTps,
            ByteBufCodecs.optional(ByteBufCodecs.BOOL), WorldInfoPayload::slimeChunk,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), WorldInfoPayload::playMinutes,
            WorldInfoPayload::new);
    public static final WorldInfoPayload EMPTY = new WorldInfoPayload(Optional.empty(), Optional.empty(), Optional.empty(),
            Optional.empty(), Optional.empty());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Who owns the chunk, empty for nobody, and whether its team keeps it loaded, be it only while a member is online. */
    public record Claim(Optional<Component> owner, boolean loaded) {
        public static final Claim NONE = new Claim(Optional.empty(), false);
        static final StreamCodec<RegistryFriendlyByteBuf, Claim> CODEC = StreamCodec.composite(
                ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Claim::owner,
                ByteBufCodecs.BOOL, Claim::loaded,
                Claim::new);
    }
}
