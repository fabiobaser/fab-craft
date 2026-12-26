package dev.fabmods.core.anchor;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import dev.fabmods.core.ModContent;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The <i>Fabrica</i> over a finished Orbital Anchor. She comes down for a minute and then stays, held by the beam a few
 * blocks over the crown. She is only something to see: no hitbox, no blocks, and not saved. The Anchor knows when she
 * began to come down and puts her back whenever she is missing; she leaves when the Anchor is gone.
 *
 * <p>The entity stands still at the tip of the mast, the renderer draws the ship above it.
 */
public class FabricaEntity extends Entity {
    /** Ticks the descent takes. */
    public static final int DESCENT = 1200;
    /** The tip of the mast, from the controller: up, and back into the structure. */
    private static final int TIP_UP = 18;
    private static final int TIP_BACK = 2;
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(FabricaEntity.class, EntityDataSerializers.LONG);
    private static final Map<MBDMultiblockMachine, FabricaEntity> SHIPS = new WeakHashMap<>();

    private BlockPos anchor;

    public FabricaEntity(EntityType<? extends FabricaEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    /** The ship of the Anchor: put there if it is missing, and its arrival told once. */
    static void tickAnchor(ServerLevel level, MBDMultiblockMachine controller, AnchorState state, AnchorSettings settings) {
        if (state.ship == 0) {
            return;
        }
        Direction front = controller.getFrontFacing().orElse(Direction.NORTH);
        BlockPos tip = controller.getPos().above(TIP_UP).relative(front.getOpposite(), TIP_BACK);
        FabricaEntity ship = SHIPS.get(controller);
        if ((ship == null || ship.isRemoved()) && level.isPositionEntityTicking(tip)) {
            boolean first = ship == null && level.getGameTime() - state.ship < settings.interval() * 2L;
            ship = new FabricaEntity(ModContent.FABRICA.get(), level);
            ship.anchor = controller.getPos().immutable();
            ship.entityData.set(START, state.ship);
            ship.setPos(tip.getX() + 0.5, tip.getY(), tip.getZ() + 0.5);
            level.addFreshEntity(ship);
            SHIPS.put(controller, ship);
            if (first) {
                tell(level, tip, settings, "ship.falling", SoundEvents.BEACON_ACTIVATE);
            }
        }
        if (!state.arrived && level.getGameTime() - state.ship >= DESCENT) {
            state.arrived = true;
            tell(level, tip, settings, "ship.down", SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        }
    }

    private static void tell(ServerLevel level, BlockPos pos, AnchorSettings settings, String key, SoundEvent sound) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(pos, settings.landing().messageRange())) {
                player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(OrbitalAnchor.TEXT + key)));
                player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("entity.fabcore.fabrica")));
                player.playNotifySound(sound, SoundSource.BLOCKS, 1, 1);
            }
        }
    }

    /** How far down she is, from 0 to 1. */
    public float descent(float partialTick) {
        float t = Math.clamp((level().getGameTime() - entityData.get(START) + partialTick) / DESCENT, 0F, 1F);
        return 1 - (1 - t) * (1 - t); // slower towards the end
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level && tickCount % 20 == 0 && (anchor == null || level.isLoaded(anchor) && !holds(level))) {
            discard();
        }
    }

    private boolean holds(ServerLevel level) {
        return IMachine.ofMachine(level, anchor).orElse(null) instanceof MBDMultiblockMachine machine
                && OrbitalAnchor.is(machine) && machine.isFormed() && AnchorState.of(machine).ship != 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START, 0L);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}
