package dev.fabmods.core.worldinfo;

import dev.fabmods.core.FabCore;
import io.netty.buffer.ByteBuf;
import java.util.Set;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The client tells the server which rows its overlay shows that only the server knows; none ends the updates. */
public record WorldInfoRequest(Set<InfoRow> rows) implements CustomPacketPayload {
    public static final Type<WorldInfoRequest> TYPE = new Type<>(FabCore.id("world_info_request"));
    public static final StreamCodec<ByteBuf, WorldInfoRequest> CODEC = ByteBufCodecs.VAR_INT.map(
            mask -> new WorldInfoRequest(InfoRow.serverRows(mask)), request -> InfoRow.mask(request.rows));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
