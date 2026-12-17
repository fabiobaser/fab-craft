package dev.fabmods.core;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** All registrations of Fab Core. */
public final class ModContent {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FabCore.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FabCore.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FabCore.MOD_ID);

    // Ceramics of the primitive stages. The recipes are data (data/fabcore/recipe), so a modpack can change them.
    public static final DeferredItem<Item> FIRE_CLAY = ITEMS.registerSimpleItem("fire_clay");
    public static final DeferredItem<Item> UNFIRED_FIRE_BRICK = ITEMS.registerSimpleItem("unfired_fire_brick");
    public static final DeferredItem<Item> FIRE_BRICK = ITEMS.registerSimpleItem("fire_brick");
    public static final DeferredBlock<Block> FIRE_BRICKS = BLOCKS.registerSimpleBlock("fire_bricks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.SAND));
    public static final DeferredItem<BlockItem> FIRE_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(FIRE_BRICKS);

    /**
     * Fab Core's own tab: every item with the namespace fabcore, also the machine items Multiblocked2 registers for
     * Fab Core's definitions, in the order they were registered.
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("fabcore",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fabcore"))
                    .icon(() -> new ItemStack(FIRE_BRICKS_ITEM.get()))
                    .displayItems((parameters, output) -> BuiltInRegistries.ITEM.stream()
                            .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(FabCore.MOD_ID))
                            .forEach(output::accept))
                    .build());

    private ModContent() {
    }

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
