package dev.fabmods.core.ae2;

import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.me.helpers.IGridConnectedBlockEntity;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTraitDefinition;
import com.lowdragmc.mbd2.integration.ae2.trait.SerializableManagedGridNode;
import javax.annotation.Nullable;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * What Fab Core's ME hatch traits share: an in-world AE2 grid node that needs a channel, created when the machine
 * loads and destroyed when it unloads. Cables find it through the capability the trait definitions register.
 */
public abstract class MeHatchTrait extends RecipeCapabilityTrait implements IGridConnectedBlockEntity {
    @Persisted
    protected final SerializableManagedGridNode mainNode;
    protected final IActionSource source = IActionSource.ofMachine(this);

    protected MeHatchTrait(MBDMachine machine, RecipeCapabilityTraitDefinition definition) {
        super(machine, definition);
        mainNode = (SerializableManagedGridNode) new SerializableManagedGridNode(this,
                (IGridNodeListener<MeHatchTrait>) (owner, node) -> owner.saveChanges())
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(1)
                .setVisualRepresentation(machine.getDropItem())
                .setInWorldNode(true)
                .setTagName("proxy");
    }

    /** The ME hatch trait of a machine, if it has one. */
    @Nullable
    public static MeHatchTrait of(MBDMachine machine) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait instanceof MeHatchTrait hatch) {
                return hatch;
            }
        }
        return null;
    }

    /** Whether the grid node is powered and has a channel. */
    public boolean isOnline() {
        return mainNode.isActive();
    }

    @Override
    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public BlockEntity getBlockEntity() {
        return getMachine().getHolder();
    }

    @Override
    public void saveChanges() {
        getMachine().markDirty();
    }

    @Override
    public void setOwner(Player player) {
        mainNode.setOwningPlayer(player);
    }

    @Override
    public void onMachineLoad() {
        if (getMachine().getLevel() instanceof ServerLevel level && !mainNode.isReady()) {
            level.getServer().tell(new TickTask(0, () -> mainNode.create(level, getBlockEntity().getBlockPos())));
        }
    }

    @Override
    public void onChunkUnloaded() {
        mainNode.destroy();
    }

    @Override
    public void onMachineUnLoad() {
        mainNode.destroy();
    }
}
