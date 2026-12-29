package dev.fabmods.ores.prospecting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.Shape;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
     * @param place where it is, and which one
     * @param shape its shape, if the world knows it
     * @param mined whether the player marked it as mined out
     */
    public record Known(Place place, Optional<Shape> shape, boolean mined) {
        static final Codec<Known> CODEC = RecordCodecBuilder.create(i -> i.group(
                Place.CODEC.forGetter(Known::place),
                Shape.CODEC.optionalFieldOf("shape").forGetter(Known::shape),
                Codec.BOOL.optionalFieldOf("mined", false).forGetter(Known::mined)
        ).apply(i, Known::new));
        static final StreamCodec<ByteBuf, Known> STREAM_CODEC = StreamCodec.composite(
                Place.STREAM_CODEC, Known::place,
                ByteBufCodecs.optional(Shape.STREAM_CODEC), Known::shape,
                ByteBufCodecs.BOOL, Known::mined,
                Known::new);
    }

    /**
     * @param dimension where it is
     * @param vein      ID of the vein
     * @param middle    its middle
     */
    public record Place(ResourceKey<Level> dimension, ResourceLocation vein, BlockPos middle) {
        static final MapCodec<Place> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Place::dimension),
                ResourceLocation.CODEC.fieldOf("vein").forGetter(Place::vein),
                BlockPos.CODEC.fieldOf("middle").forGetter(Place::middle)
        ).apply(i, Place::new));
        static final StreamCodec<ByteBuf, Place> STREAM_CODEC = StreamCodec.composite(
                ResourceKey.streamCodec(Registries.DIMENSION), Place::dimension,
                ResourceLocation.STREAM_CODEC, Place::vein,
                BlockPos.STREAM_CODEC, Place::middle,
                Place::new);
    }

    /** @param replace whether these are all known veins, or new and changed ones */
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

    /** From the map: the player marks a vein as mined out, or takes that back. */
    private record Mark(Place place, boolean mined) implements CustomPacketPayload {
        static final Type<Mark> TYPE = new Type<>(FabOres.id("mark_vein"));
        static final StreamCodec<ByteBuf, Mark> CODEC = StreamCodec.composite(
                Place.STREAM_CODEC, Mark::place,
                ByteBufCodecs.BOOL, Mark::mined,
                Mark::new);

        @Override
        public Type<Mark> type() {
            return TYPE;
        }
    }

    private KnownVeins() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register("known_veins", () -> KNOWN);
        ATTACHMENTS.register(modEventBus);
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToClient(Sync.TYPE, Sync.CODEC, (payload, context) -> ClientVeins.receive(payload.veins(), payload.replace()))
                .playToServer(Mark.TYPE, Mark.CODEC, (payload, context) -> mark((ServerPlayer) context.player(), payload.place(), payload.mined())));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                send(player, new Sync(of(player), true));
            }
        });
    }

    public static List<Known> of(ServerPlayer player) {
        return player.getData(KNOWN);
    }

    /** Adds veins of the player's dimension. One the player knows already keeps its mark. */
    public static void add(ServerPlayer player, List<GeneratedVeins.Entry> veins) {
        add(player, player.level().dimension(), veins);
    }

    public static void add(ServerPlayer player, ResourceKey<Level> dimension, List<GeneratedVeins.Entry> veins) {
        Map<Place, Known> known = byPlace(player);
        change(player, veins.stream().map(vein -> {
            Place place = new Place(dimension, vein.vein(), vein.middle());
            Known old = known.get(place);
            return new Known(place, vein.shape(), old != null && old.mined());
        }).toList());
    }

    public static void mark(ServerPlayer player, Place place, boolean mined) {
        Known vein = byPlace(player).get(place);
        if (vein != null) {
            change(player, List.of(new Known(place, vein.shape(), mined)));
        }
    }

    /** On the client: asks the server to {@link #mark}. */
    public static void requestMark(Place place, boolean mined) {
        PacketDistributor.sendToServer(new Mark(place, mined));
    }

    /** Saves new and changed veins and sends them to the client. */
    private static void change(ServerPlayer player, List<Known> veins) {
        Map<Place, Known> known = byPlace(player);
        List<Known> changed = veins.stream().filter(vein -> !vein.equals(known.put(vein.place(), vein))).toList();
        if (!changed.isEmpty()) {
            player.setData(KNOWN, List.copyOf(known.values()));
            send(player, new Sync(changed, false));
        }
    }

    private static Map<Place, Known> byPlace(ServerPlayer player) {
        Map<Place, Known> known = new LinkedHashMap<>();
        of(player).forEach(vein -> known.put(vein.place(), vein));
        return known;
    }

    private static void send(ServerPlayer player, Sync sync) {
        // Fake players (game tests) have no connection that takes the payload.
        if (player.connection != null && player.connection.getConnection().isConnected() && player.connection.hasChannel(Sync.TYPE)) {
            PacketDistributor.sendToPlayer(player, sync);
        }
    }
}
