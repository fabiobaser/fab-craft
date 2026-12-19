package dev.fabmods.crops.cabinet;

import dev.fabmods.crops.FabCrops;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What the Seed Cabinet screen and the server tell each other. */
public final class SeedCabinetPayloads {
    private SeedCabinetPayloads() {}

    /** The server sends the seeds of the cabinet whenever they change. */
    public record Contents(int containerId, List<SeedStorage.Entry> entries) implements CustomPacketPayload {
        public static final Type<Contents> TYPE = new Type<>(FabCrops.id("seed_cabinet_contents"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Contents> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Contents::containerId,
                SeedStorage.LIST_STREAM_CODEC, Contents::entries,
                Contents::new);

        @Override
        public Type<Contents> type() {
            return TYPE;
        }
    }

    /** The player wants {@code amount} seeds of this kind in their inventory. */
    public record Extract(int containerId, ItemStack seed, int amount) implements CustomPacketPayload {
        public static final Type<Extract> TYPE = new Type<>(FabCrops.id("seed_cabinet_extract"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Extract> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Extract::containerId,
                ItemStack.STREAM_CODEC, Extract::seed,
                ByteBufCodecs.VAR_INT, Extract::amount,
                Extract::new);

        @Override
        public Type<Extract> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(Contents.TYPE, Contents.STREAM_CODEC, SeedCabinetPayloads::onContents);
        registrar.playToServer(Extract.TYPE, Extract.STREAM_CODEC, SeedCabinetPayloads::onExtract);
    }

    private static void onContents(Contents contents, IPayloadContext context) {
        if (context.player().containerMenu instanceof SeedCabinetMenu menu
                && menu.containerId == contents.containerId()) {
            menu.setContents(contents.entries());
        }
    }

    private static void onExtract(Extract extract, IPayloadContext context) {
        if (context.player().containerMenu instanceof SeedCabinetMenu menu
                && menu.containerId == extract.containerId()
                && menu.stillValid(context.player())
                && extract.amount() > 0) {
            menu.extract(extract.seed(), extract.amount());
        }
    }
}
