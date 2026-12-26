package dev.fabmods.core.compat.mdg;

import com.jambonbeurre78.mdg.genset.FormedPartBlock;
import dev.fabmods.core.advancement.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The formed machines of Mekanism Diesel Generators (MDG) for the criterion {@code fabcore:machine_formed}. MDG has no
 * event for them, so the block a player right-clicks is looked at one tick later: that covers the wrench that forms the
 * machine, and any use of a machine that stood before.
 */
public final class MdgMachines {
    private MdgMachines() {
    }

    public static void register() {
        // MDG cancels the event when its wrench does something
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, PlayerInteractEvent.RightClickBlock.class, e -> {
            if (e.getLevel() instanceof ServerLevel level && e.getEntity() instanceof ServerPlayer player) {
                BlockPos pos = e.getPos().immutable();
                level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> look(level, pos, player)));
            }
        });
    }

    public static void look(ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof FormedPartBlock part) {
            ModTriggers.MACHINE_FORMED.get().trigger(player, ResourceLocation.fromNamespaceAndPath(MdgExhaust.MOD_ID, part.type.id()), 0);
        }
    }
}
