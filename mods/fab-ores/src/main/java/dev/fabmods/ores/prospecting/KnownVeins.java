package dev.fabmods.ores.prospecting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.vein.GeneratedVeins;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The veins a player knows from a prospector with a map. The server saves them with the player and sends them to the
 * client, so they are the same on every computer.
 */
public final class KnownVeins {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, FabOres.MOD_ID);
    private static final AttachmentType<List<Known>> KNOWN = AttachmentType.builder(() -> List.<Known>of())
            .serialize(Known.CODEC.listOf(), veins -> !veins.isEmpty())
            .copyOnDeath()
            .build();

    /**
     * @param dimension where it is
     * @param vein      ID of the vein
     * @param middle    its middle
     */
    public record Known(ResourceKey<Level> dimension, ResourceLocation vein, BlockPos middle) {
        static final Codec<Known> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Known::dimension),
                ResourceLocation.CODEC.fieldOf("vein").forGetter(Known::vein),
                BlockPos.CODEC.fieldOf("middle").forGetter(Known::middle)
        ).apply(i, Known::new));
        static final StreamCodec<ByteBuf, Known> STREAM_CODEC = StreamCodec.composite(
                ResourceKey.streamCodec(Registries.DIMENSION), Known::dimension,
                ResourceLocation.STREAM_CODEC, Known::vein,
                BlockPos.STREAM_CODEC, Known::middle,
                Known::new);
    }

    /** @param replace whether these are all known veins, or new ones */
    private record Sync(List<Known> veins, boolean replace) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(FabOres.id("known_veins"));
        static final StreamCodec<ByteBuf, Sync> CODEC = StreamCodec.composite(
                Known.STREAM_CODEC.apply(ByteBufCodecs.list()), Sync::veins,
                ByteBufCodecs.BOOL, Sync::replace,
                Sync::new);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }
    }

    private KnownVeins() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register("known_veins", () -> KNOWN);
        ATTACHMENTS.register(modEventBus);
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToClient(Sync.TYPE, Sync.CODEC, (payload, context) -> ClientVeins.receive(payload.veins(), payload.replace())));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                send(player, new Sync(of(player), true));
            }
        });
    }

    public static List<Known> of(ServerPlayer player) {
        return player.getData(KNOWN);
    }

    /** Adds veins of the player's dimension. */
    public static void add(ServerPlayer player, List<GeneratedVeins.Entry> veins) {
        Set<Known> all = new LinkedHashSet<>(of(player));
        List<Known> added = new ArrayList<>();
        for (GeneratedVeins.Entry vein : veins) {
            Known known = new Known(player.level().dimension(), vein.vein(), vein.middle());
            if (all.add(known)) {
                added.add(known);
            }
        }
        if (!added.isEmpty()) {
            player.setData(KNOWN, List.copyOf(all));
            send(player, new Sync(added, false));
        }
    }

    private static void send(ServerPlayer player, Sync sync) {
        // Fake players (game tests) have no connection that takes the payload.
        if (player.connection != null && player.connection.getConnection().isConnected() && player.connection.hasChannel(Sync.TYPE)) {
            PacketDistributor.sendToPlayer(player, sync);
        }
    }
}
