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

    // Stage 2 (bronze): clay moulds for the Foundry, fired from fire clay. A mould is not used up when casting.
    public static final DeferredItem<Item> UNFIRED_INGOT_MOULD = ITEMS.registerSimpleItem("unfired_ingot_mould");
    public static final DeferredItem<Item> INGOT_MOULD = ITEMS.registerSimpleItem("ingot_mould");
    public static final DeferredItem<Item> UNFIRED_PLATE_MOULD = ITEMS.registerSimpleItem("unfired_plate_mould");
    public static final DeferredItem<Item> PLATE_MOULD = ITEMS.registerSimpleItem("plate_mould");
    public static final DeferredItem<Item> UNFIRED_ROD_MOULD = ITEMS.registerSimpleItem("unfired_rod_mould");
    public static final DeferredItem<Item> ROD_MOULD = ITEMS.registerSimpleItem("rod_mould");
    public static final DeferredItem<Item> UNFIRED_GEAR_MOULD = ITEMS.registerSimpleItem("unfired_gear_mould");
    public static final DeferredItem<Item> GEAR_MOULD = ITEMS.registerSimpleItem("gear_mould");

    // Stage 3 (iron): the bloomery chain. Ground ore is roasted, then reduced to a bloom that the Hammer Mill forges.
    public static final DeferredItem<Item> GROUND_IRON_ORE = ITEMS.registerSimpleItem("ground_iron_ore");
    public static final DeferredItem<Item> ROASTED_IRON_ORE = ITEMS.registerSimpleItem("roasted_iron_ore");
    public static final DeferredItem<Item> QUICKLIME = ITEMS.registerSimpleItem("quicklime");
    public static final DeferredItem<Item> IRON_BLOOM = ITEMS.registerSimpleItem("iron_bloom");
    public static final DeferredItem<Item> SLAG = ITEMS.registerSimpleItem("slag");

    // Building blocks of the stage 2 and stage 3 machines: planks bound with metal bands.
    public static final DeferredBlock<Block> COPPER_BOUND_PLANKS = BLOCKS.registerSimpleBlock("copper_bound_planks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F, 4.0F));
    public static final DeferredItem<BlockItem> COPPER_BOUND_PLANKS_ITEM = ITEMS.registerSimpleBlockItem(COPPER_BOUND_PLANKS);
    public static final DeferredBlock<Block> BRONZE_BOUND_PLANKS = BLOCKS.registerSimpleBlock("bronze_bound_planks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(3.0F, 5.0F));
    public static final DeferredItem<BlockItem> BRONZE_BOUND_PLANKS_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_BOUND_PLANKS);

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
