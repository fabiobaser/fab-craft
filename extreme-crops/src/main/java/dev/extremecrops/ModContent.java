package dev.extremecrops;

import com.mojang.serialization.Codec;
import dev.extremecrops.analyzer.AnalyzerItem;
import dev.extremecrops.analyzer.AnalyzerMenu;
import dev.extremecrops.analyzer.SelectedPlant;
import dev.extremecrops.block.CropSticksBlock;
import dev.extremecrops.block.CropSticksBlockEntity;
import dev.extremecrops.block.WeedsBlock;
import dev.extremecrops.breeding.CrossbreedingRecipe;
import dev.extremecrops.compat.guideme.GuideBook;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.crop.SeedItem;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.soil.SoilAdditive;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Everything the mod registers. */
public final class ModContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExtremeCrops.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExtremeCrops.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExtremeCrops.MOD_ID);

    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ExtremeCrops.MOD_ID);

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ExtremeCrops.MOD_ID);

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtremeCrops.MOD_ID);

    public static final DeferredBlock<CropSticksBlock> CROP_STICKS = BLOCKS.registerBlock(
            "crop_sticks",
            CropSticksBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    // Not 0, because tools would not wear out then. The time to break is in CropSticksBlock.
                    .strength(0.5F, 0)
                    .noCollission()
                    .sound(SoundType.WOOD)
                    .pushReaction(PushReaction.DESTROY));

    public static final DeferredItem<BlockItem> CROP_STICKS_ITEM = ITEMS.registerSimpleBlockItem(CROP_STICKS);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CropSticksBlockEntity>>
            CROP_STICKS_BLOCK_ENTITY = BLOCK_ENTITIES.register(
                    "crop_sticks",
                    () -> BlockEntityType.Builder.of(CropSticksBlockEntity::new, CROP_STICKS.get())
                            .build(null));

    /** Only for the model and the drops of weeds in crop sticks. It has no item. */
    public static final DeferredBlock<WeedsBlock> WEEDS = BLOCKS.registerBlock(
            "weeds",
            WeedsBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .replaceable()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY));

    /** Comes from weeds. It makes mulch and is a weak fertilizer. */
    public static final DeferredItem<Item> PLANT_FIBER = ITEMS.registerSimpleItem("plant_fiber");

    /** Keeps weeds away from crop sticks for some time. */
    public static final DeferredItem<Item> MULCH = ITEMS.registerSimpleItem("mulch");

    public static final DeferredItem<SeedItem> SEED = ITEMS.registerItem("seed", SeedItem::new);

    /** Takes plants out of crop sticks. Made of iron, so it lasts and is repaired like other iron tools. */
    public static final DeferredItem<TieredItem> SPADE =
            ITEMS.registerItem("spade", properties -> new TieredItem(Tiers.IRON, properties));

    public static final DeferredItem<AnalyzerItem> CROP_ANALYZER =
            ITEMS.registerItem("crop_analyzer", AnalyzerItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredHolder<MenuType<?>, MenuType<AnalyzerMenu>> ANALYZER_MENU =
            MENUS.register("crop_analyzer", () -> new MenuType<>(AnalyzerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /** The items that water or fertilize crop sticks. */
    public static final DataMapType<Item, SoilAdditive> SOIL_ADDITIVES = DataMapType.builder(
                    ExtremeCrops.id("soil_additives"), Registries.ITEM, SoilAdditive.CODEC)
            // The client must know which items do something.
            .synced(SoilAdditive.CODEC, false)
            .build();

    /** The nutrient demand that a block covers for free. Blocks without a value use the one in the settings. */
    public static final DataMapType<Block, Integer> NATURAL_NUTRIENTS = DataMapType.builder(
                    ExtremeCrops.id("natural_nutrients"), Registries.BLOCK, Codec.intRange(0, 100))
            .build();

    /** The crop of a {@link SeedItem}. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceKey<Crop>>> CROP =
            DATA_COMPONENTS.registerComponentType("crop", builder -> builder
                    .persistent(ResourceKey.codec(Crop.REGISTRY))
                    .networkSynchronized(ResourceKey.streamCodec(Crop.REGISTRY)));

    /** The genome of a bred {@link SeedItem}. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Genome>> GENOME =
            DATA_COMPONENTS.registerComponentType("genome", builder -> builder
                    .persistent(Genome.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(Genome.CODEC)));

    /** The plants that are selected on a Crop Analyzer. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<SelectedPlant>>> SELECTED_PLANTS =
            DATA_COMPONENTS.registerComponentType("selected_plants", builder -> builder
                    .persistent(SelectedPlant.LIST_CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(SelectedPlant.LIST_CODEC)));

    static {
        CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.extremecrops"))
                .icon(() -> new ItemStack(CROP_STICKS_ITEM.get()))
                .displayItems((parameters, output) -> {
                    output.accept(CROP_STICKS_ITEM);
                    output.accept(SPADE);
                    output.accept(MULCH);
                    output.accept(PLANT_FIBER);
                    output.accept(CROP_ANALYZER);
                    if (ModList.get().isLoaded("guideme")) {
                        output.accept(GuideBook.item());
                    }
                    output.acceptAll(SeedItem.all(parameters.holders()));
                })
                .build());
    }

    private ModContent() {}

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(RegisterDataMapTypesEvent.class, event -> {
            event.register(SOIL_ADDITIVES);
            event.register(NATURAL_NUTRIENTS);
        });
        // The client needs the crops to draw plants, the crossbreeding recipes to show them in EMI, and everything
        // together for the Crop Analyzer.
        modEventBus.addListener(DataPackRegistryEvent.NewRegistry.class,
                event -> {
            event.dataPackRegistry(Crop.REGISTRY, Crop.CODEC, Crop.CODEC);
            event.dataPackRegistry(
                    CrossbreedingRecipe.REGISTRY, CrossbreedingRecipe.CODEC, CrossbreedingRecipe.CODEC);
            event.dataPackRegistry(Settings.REGISTRY, Settings.CODEC, Settings.CODEC);
        });
    }
}
