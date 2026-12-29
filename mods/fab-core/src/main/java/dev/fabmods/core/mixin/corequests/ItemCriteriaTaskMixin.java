package dev.fabmods.core.mixin.corequests;

import dev.nightbeam.corerpg.quests.task.Task;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * A task for an item is called like the item, and so is a quest without a title of its own. Core RPG - Quests Engine 1.1.0
 * calls them all "Item". Its subclasses with a title of their own keep it.
 */
@Pseudo
@Mixin(targets = "dev.nightbeam.corerpg.quests.task.types.ItemCriteriaTask")
abstract class ItemCriteriaTaskMixin extends Task {
    @Shadow
    protected abstract Component itemName();

    @Override
    protected Component defaultTitle() {
        return itemName();
    }
}
