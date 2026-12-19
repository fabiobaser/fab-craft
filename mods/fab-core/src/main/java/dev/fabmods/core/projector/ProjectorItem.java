package dev.fabmods.core.projector;

import dev.fabmods.core.projector.client.ProjectorClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The Machine Projector: a right-click opens a screen with every Fab Core multiblock, and "Place Hologram" there shows
 * a ghost of the chosen machine in the world. Everything happens on the client; the server only sees an item that
 * was used.
 */
public class ProjectorItem extends Item {
    public ProjectorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            ProjectorClient.onUse(player.isShiftKeyDown());
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            ProjectorClient.onUseOn(context);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
