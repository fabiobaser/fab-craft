package dev.fabmods.core;

import dev.fabmods.core.compat.guideme.GuideBook;
import dev.fabmods.core.metalworking.MetalworkingBenchBlock;
import dev.fabmods.core.metalworking.MetalworkingMenu;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import dev.fabmods.core.projector.ProjectorItem;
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
import net.neoforged.fml.ModList;
import dev.fabmods.core.compat.mdg.MdgExhaust;
import dev.fabmods.core.multiblock.ExhaustPortBlock;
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

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, FabCore.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FabCore.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, FabCore.MOD_ID);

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

    // Stage 4 (steel): intermediate products of the iron and steel chain.
    public static final DeferredItem<Item> IRON_ORE_FINES = ITEMS.registerSimpleItem("iron_ore_fines");
    public static final DeferredItem<Item> IRON_SINTER = ITEMS.registerSimpleItem("iron_sinter");
    public static final DeferredItem<Item> PIG_IRON = ITEMS.registerSimpleItem("pig_iron");
    public static final DeferredItem<Item> STEEL_BEAM = ITEMS.registerSimpleItem("steel_beam");

    // Stage 5 (aluminium): the Bayer process, and magnesium for the Kroll process of stage 6.
    public static final DeferredItem<Item> RED_MUD = ITEMS.registerSimpleItem("red_mud");
    public static final DeferredItem<Item> ALUMINA_HYDRATE = ITEMS.registerSimpleItem("alumina_hydrate");
    public static final DeferredItem<Item> ALUMINA = ITEMS.registerSimpleItem("alumina");
    public static final DeferredItem<Item> MAGNESIUM_CHLORIDE = ITEMS.registerSimpleItem("magnesium_chloride");
    public static final DeferredItem<Item> MAGNESIUM_INGOT = ITEMS.registerSimpleItem("magnesium_ingot");
    public static final DeferredItem<Item> ALUMINIUM_PROFILE = ITEMS.registerSimpleItem("aluminium_profile");

    // Stage 6 (titanium): from ilmenite sand to titanium sponge.
    public static final DeferredItem<Item> ILMENITE_SAND = ITEMS.registerSimpleItem("ilmenite_sand");
    public static final DeferredItem<Item> TITANIUM_SLAG = ITEMS.registerSimpleItem("titanium_slag");
    public static final DeferredItem<Item> TITANIUM_SPONGE = ITEMS.registerSimpleItem("titanium_sponge");

    // Stage 7 (composites and chips): silicon and carbon fibre.
    public static final DeferredItem<Item> METALLURGICAL_SILICON = ITEMS.registerSimpleItem("metallurgical_silicon");
    public static final DeferredItem<Item> POLYSILICON = ITEMS.registerSimpleItem("polysilicon");
    public static final DeferredItem<Item> SILICON_BOULE = ITEMS.registerSimpleItem("silicon_boule");
    public static final DeferredItem<Item> PRECURSOR_FIBRE = ITEMS.registerSimpleItem("precursor_fibre");
    public static final DeferredItem<Item> CARBON_FIBRE = ITEMS.registerSimpleItem("carbon_fibre");
    public static final DeferredItem<Item> CARBON_COMPOSITE = ITEMS.registerSimpleItem("carbon_composite");

    // Rubber, from the latex of the Rubber Dandelion of Fab Crops to insulated wire (stages 2 to 7).
    public static final DeferredItem<Item> LATEX = ITEMS.registerSimpleItem("latex");
    public static final DeferredItem<Item> RAW_RUBBER = ITEMS.registerSimpleItem("raw_rubber");
    public static final DeferredItem<Item> RUBBER_COMPOUND = ITEMS.registerSimpleItem("rubber_compound");
    public static final DeferredItem<Item> VULCANIZED_RUBBER = ITEMS.registerSimpleItem("vulcanized_rubber");
    public static final DeferredItem<Item> CARBON_BLACK = ITEMS.registerSimpleItem("carbon_black");
    public static final DeferredItem<Item> INSULATED_COPPER_WIRE = ITEMS.registerSimpleItem("insulated_copper_wire");

    // Building blocks of the stage 4 to 7 machines: one casing per stage, refractory bricks for the hot furnaces.
    public static final DeferredBlock<Block> REFRACTORY_BRICKS = BLOCKS.registerSimpleBlock("refractory_bricks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.TERRACOTTA_WHITE).strength(3.0F, 8.0F));
    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(REFRACTORY_BRICKS);
    public static final DeferredBlock<ConnectedCasingBlock> RIVETED_IRON_CASING = casing("riveted_iron_casing", MapColor.METAL, 5.0F);
    public static final DeferredItem<BlockItem> RIVETED_IRON_CASING_ITEM = ITEMS.registerSimpleBlockItem(RIVETED_IRON_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> STEEL_CASING = casing("steel_casing", MapColor.COLOR_GRAY, 5.5F);
    public static final DeferredItem<BlockItem> STEEL_CASING_ITEM = ITEMS.registerSimpleBlockItem(STEEL_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> ALUMINIUM_CASING = casing("aluminium_casing", MapColor.SNOW, 5.0F);
    public static final DeferredItem<BlockItem> ALUMINIUM_CASING_ITEM = ITEMS.registerSimpleBlockItem(ALUMINIUM_CASING);
    public static final DeferredBlock<ConnectedCasingBlock> TITANIUM_CASING = casing("titanium_casing", MapColor.COLOR_LIGHT_BLUE, 6.0F);
    public static final DeferredItem<BlockItem> TITANIUM_CASING_ITEM = ITEMS.registerSimpleBlockItem(TITANIUM_CASING);

    // Where the fumes of a burning machine leave it, in the top layer of its pattern (see multiblock/Exhaust). With
    // Mekanism Diesel Generators the block is its subclass that MDG's exhaust pipes and stacks join.
    public static final DeferredBlock<ExhaustPortBlock> EXHAUST_PORT = BLOCKS.registerBlock("exhaust_port",
            properties -> ModList.get().isLoaded(MdgExhaust.MOD_ID) ? MdgExhaust.portBlock(properties) : new ExhaustPortBlock(properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL).strength(5.0F, 6.0F));
    public static final DeferredItem<BlockItem> EXHAUST_PORT_ITEM = ITEMS.registerSimpleBlockItem(EXHAUST_PORT);

    // Helps building multiblocks: lists the machines and shows a hologram of one in the world (see projector).
    public static final DeferredItem<ProjectorItem> MACHINE_PROJECTOR = ITEMS.registerItem("machine_projector", ProjectorItem::new);

    // Metal parts by hand (see metalworking): the bench, its copper tools and its recipe type. Not automatable.
    public static final DeferredBlock<MetalworkingBenchBlock> METALWORKING_BENCH = BLOCKS.registerBlock("metalworking_bench",
            MetalworkingBenchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(2.5F).sound(SoundType.WOOD));
    public static final DeferredItem<BlockItem> METALWORKING_BENCH_ITEM = ITEMS.registerSimpleBlockItem(METALWORKING_BENCH);
    public static final DeferredItem<Item> HAMMER = ITEMS.registerSimpleItem("hammer", new Item.Properties().durability(128));
    public static final DeferredItem<Item> FILE = ITEMS.registerSimpleItem("file", new Item.Properties().durability(128));
    public static final DeferredItem<Item> DRAW_PLATE = ITEMS.registerSimpleItem("draw_plate", new Item.Properties().durability(128));
    /** Every tool the bench's tool slot takes: the tags fabcore:tools/hammer, fabcore:tools/file and fabcore:tools/draw_plate. */
    public static final TagKey<Item> METALWORKING_TOOLS = TagKey.create(Registries.ITEM, FabCore.id("metalworking_tools"));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MetalworkingRecipe>> METALWORKING = RECIPE_TYPES.register("metalworking",
            () -> RecipeType.simple(FabCore.id("metalworking")));
    public static final DeferredHolder<RecipeSerializer<?>, MetalworkingRecipe.Serializer> METALWORKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("metalworking", MetalworkingRecipe.Serializer::new);
    public static final DeferredHolder<MenuType<?>, MenuType<MetalworkingMenu>> METALWORKING_MENU = MENUS.register("metalworking_bench",
            () -> new MenuType<>(MetalworkingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /**
     * Fab Core's own tab: the guide book (with GuideME), then every item with the namespace fabcore, also the machine items Multiblocked2 registers for
     * Fab Core's definitions, in the order they were registered.
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("fabcore",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fabcore"))
                    .icon(() -> new ItemStack(FIRE_BRICKS_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        if (ModList.get().isLoaded("guideme")) {
                            output.accept(GuideBook.item());
                        }
                        BuiltInRegistries.ITEM.stream()
                                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(FabCore.MOD_ID))
                                .forEach(output::accept);
                    })
                    .build());

    private ModContent() {
    }

    private static DeferredBlock<ConnectedCasingBlock> casing(String name, MapColor color, float hardness) {
        return BLOCKS.registerBlock(name, ConnectedCasingBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                .mapColor(color).strength(hardness, 6.0F));
    }

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
