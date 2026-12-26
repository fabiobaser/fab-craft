package dev.fabmods.core.anchor;

import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Brings a capsule down on natural ground at some distance from the Anchor. The target chunk is loaded with a ticket
 * and in the background, so a part of the world that must be generated first does not stop the server. Where no chunk
 * has a place (ocean, a city), the capsule comes down beside the Anchor.
 */
public final class CapsuleLanding {
    /** Ground a capsule lands on: natural blocks only, so it does not come down on buildings. */
    public static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK, FabCore.id("capsule_ground"));
    private static final String[] DIRECTIONS = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};
    private static final int BESIDE = 32;
    private static final int PAD_RADIUS = 4;

    private static final class Search {
        ChunkPos chunk;
        int waited;
        int attempts;
    }

    /** The searches under way. Not saved: after a restart a new one starts, since the Anchor still knows it owes a capsule. */
    private static final Map<MBDMultiblockMachine, Search> SEARCHES = new WeakHashMap<>();
    private static TicketType<ChunkPos> ticket;

    private CapsuleLanding() {
    }

    private static TicketType<ChunkPos> ticket(AnchorSettings settings) {
        int timeout = settings.landing().chunkTimeout() + 100;
        if (ticket == null || ticket.timeout() != timeout) {
            ticket = TicketType.create(FabCore.MOD_ID + ":capsule", Comparator.comparingLong(ChunkPos::toLong), timeout);
        }
        return ticket;
    }

    /** One step of the search; returns the capsule once it has landed, else null. */
    static AnchorState.Landed tick(ServerLevel level, MBDMultiblockMachine anchor, AnchorSettings.Capsule contents,
                                   AnchorSettings.Accuracy accuracy, AnchorSettings settings) {
        AnchorSettings.Landing landing = settings.landing();
        if (accuracy.pad()) {
            BlockPos spot = onPad(level, anchor);
            SEARCHES.remove(anchor);
            return land(level, anchor.getPos(), spot == null ? beside(level, anchor) : spot, spot != null, contents, accuracy, landing);
        }
        Search search = SEARCHES.computeIfAbsent(anchor, a -> new Search());
        BlockPos spot = null;
        if (search.attempts >= landing.attempts()) {
            spot = beside(level, anchor);
        } else if (search.chunk == null) {
            search.chunk = target(level, anchor.getPos(), accuracy);
            search.waited = 0;
            level.getChunkSource().addRegionTicket(ticket(settings), search.chunk, 1, search.chunk);
            return null;
        } else if (level.getChunkSource().getChunkNow(search.chunk.x, search.chunk.z) != null) {
            spot = naturalSpot(level, search.chunk);
        } else if ((search.waited += settings.interval()) < landing.chunkTimeout()) {
            return null;
        }
        if (spot == null && search.attempts < landing.attempts()) {
            search.attempts++;
            search.chunk = null;
            return null;
        }
        SEARCHES.remove(anchor);
        return land(level, anchor.getPos(), spot, false, contents, accuracy, landing);
    }

    private static ChunkPos target(ServerLevel level, BlockPos anchor, AnchorSettings.Accuracy landing) {
        RandomSource random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), landing.minDistance(), landing.maxDistance());
        BlockPos pos = anchor.offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance));
        return new ChunkPos(pos);
    }

    /** A column of the chunk with natural ground, dry and with room above, or null. */
    static BlockPos naturalSpot(ServerLevel level, ChunkPos chunk) {
        List<BlockPos> columns = new ArrayList<>();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                columns.add(new BlockPos(x, 0, z));
            }
        }
        shuffle(columns, level.random);
        for (BlockPos column : columns) {
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (free(level, pos) && level.getBlockState(pos.below()).is(GROUND)) {
                return pos;
            }
        }
        return null;
    }

    /** The middle of the landing pad, or if a capsule with something in it stands there, another place on it, or null. */
    private static BlockPos onPad(ServerLevel level, MBDMultiblockMachine anchor) {
        BlockPos middle = AnchorExtensions.pad(anchor).above();
        if (AnchorExtensions.check(level, anchor).built() < 2 || !level.isLoaded(middle)) {
            return null; // the pad is part of the second extension
        }
        for (int r = 0; r <= PAD_RADIUS; r += 2) { // a gap between the capsules
            for (int x = -r; x <= r; x += 2) {
                for (int z = -r; z <= r; z += 2) {
                    BlockPos pos = middle.offset(x, 0, z);
                    if (Math.max(Math.abs(x), Math.abs(z)) == r && (free(level, pos)
                            || level.getBlockEntity(pos) instanceof SupplyCapsuleBlockEntity capsule && capsule.isEmpty())) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    /** The nearest free place outside the structure, then one on its plate, or null. */
    private static BlockPos beside(ServerLevel level, MBDMultiblockMachine anchor) {
        Set<Long> structure = new HashSet<>();
        anchor.getMultiblockState().getCache().forEach(p -> structure.add(BlockPos.asLong(p.getX(), 0, p.getZ())));
        BlockPos onPlate = null;
        for (int r = 2; r <= BESIDE; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != r) {
                        continue;
                    }
                    BlockPos column = anchor.getPos().offset(x, 0, z);
                    if (!level.isLoaded(column)) {
                        continue;
                    }
                    BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
                    if (!free(level, pos) || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                        continue;
                    }
                    if (!structure.contains(BlockPos.asLong(pos.getX(), 0, pos.getZ()))) {
                        return pos;
                    }
                    if (onPlate == null && pos.getY() == anchor.getPos().getY()) {
                        onPlate = pos;
                    }
                }
            }
        }
        return onPlate;
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos)
                && !level.isOutsideBuildHeight(pos.above()) && replaceable(level.getBlockState(pos)) && replaceable(level.getBlockState(pos.above()));
    }

    private static boolean replaceable(BlockState state) {
        return state.canBeReplaced() && state.getFluidState().isEmpty();
    }

    /** Puts the capsule down; without any place its contents drop in front of the controller. */
    private static AnchorState.Landed land(ServerLevel level, BlockPos anchor, BlockPos spot, boolean onPad, AnchorSettings.Capsule capsuleContents,
                                           AnchorSettings.Accuracy accuracy, AnchorSettings.Landing landing) {
        List<ItemStack> contents = contents(level, spot == null ? anchor : spot, capsuleContents);
        if (spot == null) {
            contents.forEach(stack -> Containers.dropItemStack(level, anchor.getX() + 0.5, anchor.getY() + 1, anchor.getZ() + 0.5, stack));
            spot = anchor;
        } else {
            level.setBlockAndUpdate(spot, ModContent.SUPPLY_CAPSULE.get().defaultBlockState().setValue(SupplyCapsuleBlock.SMOKING, true));
            if (level.getBlockEntity(spot) instanceof SupplyCapsuleBlockEntity capsule) {
                capsule.fill(contents, level.random);
            }
            CapsuleRecords.landed(level, spot);
            level.playSound(null, spot, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 8, 0.6F);
            level.sendParticles(ParticleTypes.EXPLOSION, spot.getX() + 0.5, spot.getY() + 0.5, spot.getZ() + 0.5, 6, 1, 0.5, 1, 0);
        }
        AnchorState.Landed landed = report(level, anchor, spot, accuracy);
        Component message = onPad ? Component.translatable(OrbitalAnchor.TEXT + "landed.pad")
                : Component.translatable(OrbitalAnchor.TEXT + "landed", place(landed));
        tell(level, anchor, landing, message);
        return landed;
    }

    /** Tells the players near the Anchor. */
    static void tell(ServerLevel level, BlockPos anchor, AnchorSettings.Landing landing, Component message) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(anchor, landing.messageRange())) {
                player.sendSystemMessage(message);
            }
        }
    }

    static List<ItemStack> contents(ServerLevel level, BlockPos pos, AnchorSettings.Capsule capsule) {
        List<ItemStack> contents = new ArrayList<>();
        contents.add(capsule.component().copy());
        capsule.loot().ifPresent(id -> {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .create(LootContextParamSets.CHEST);
            contents.addAll(table.getRandomItems(params));
        });
        return contents;
    }

    /** What the Anchor tells: the position is off by up to the configured error, rounded to ten blocks. */
    private static AnchorState.Landed report(ServerLevel level, BlockPos anchor, BlockPos spot, AnchorSettings.Accuracy landing) {
        int error = landing.positionError();
        boolean near = spot.closerThan(anchor, Math.max(BESIDE * 2, error)); // beside the Anchor there is nothing to search for
        int x = near ? spot.getX() : round(spot.getX() + Mth.nextInt(level.random, -error, error));
        int z = near ? spot.getZ() : round(spot.getZ() + Mth.nextInt(level.random, -error, error));
        double dx = x - anchor.getX();
        double dz = z - anchor.getZ();
        int direction = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45), 8); // like a player's yaw
        int distance = (int) Math.sqrt(dx * dx + dz * dz);
        return new AnchorState.Landed(spot.immutable(), level.dimension().location().toString(), x, z, near ? distance : round(distance), direction);
    }

    private static int round(int value) {
        return Math.round(value / 10F) * 10;
    }

    private static boolean exact(AnchorState.Landed capsule) {
        return capsule.nearX() == capsule.pos().getX() && capsule.nearZ() == capsule.pos().getZ();
    }

    /** "about 240 blocks north-east, near x 1200, z -340" */
    static Component place(AnchorState.Landed capsule) {
        return Component.translatable(OrbitalAnchor.TEXT + (exact(capsule) ? "place.exact" : "place"), capsule.distance(),
                Component.translatable(OrbitalAnchor.TEXT + "direction." + DIRECTIONS[Math.floorMod(capsule.direction(), 8)]),
                capsule.nearX(), capsule.nearZ());
    }

    private static <T> void shuffle(List<T> list, RandomSource random) {
        for (int i = list.size() - 1; i > 0; i--) {
            Collections.swap(list, i, random.nextInt(i + 1));
        }
    }
}
