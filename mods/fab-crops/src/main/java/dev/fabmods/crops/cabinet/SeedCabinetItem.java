package dev.fabmods.crops.cabinet;

import dev.fabmods.crops.ModContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** The Seed Cabinet as an item. A broken cabinet keeps its seeds, and the tooltip says how many. */
public class SeedCabinetItem extends BlockItem {
    public SeedCabinetItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        List<SeedStorage.Entry> contents = stack.getOrDefault(ModContent.SEED_CABINET_CONTENTS, List.of());
        if (contents.isEmpty()) {
            tooltip.add(Component.translatable("item.fabcrops.seed_cabinet.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        long seeds = contents.stream().mapToLong(SeedStorage.Entry::count).sum();
        tooltip.add(Component.translatable("item.fabcrops.seed_cabinet.contents", seeds, contents.size())
                .withStyle(ChatFormatting.GRAY));
    }
}
