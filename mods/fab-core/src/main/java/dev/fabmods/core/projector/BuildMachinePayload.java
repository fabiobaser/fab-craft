package dev.fabmods.core.projector;

import dev.fabmods.core.FabCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Creative Build: the client asks the server to build the whole machine {@code machine} with its controller at {@code pos}, facing {@code facing}. */
public record BuildMachinePayload(ResourceLocation machine, BlockPos pos, Direction facing) implements CustomPacketPayload {
    public static final Type<BuildMachinePayload> TYPE = new Type<>(FabCore.id("build_machine"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuildMachinePayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, BuildMachinePayload::machine,
            BlockPos.STREAM_CODEC, BuildMachinePayload::pos,
            Direction.STREAM_CODEC, BuildMachinePayload::facing,
            BuildMachinePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
