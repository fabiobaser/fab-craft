package dev.fabmods.crops;

import com.mojang.serialization.Codec;
import dev.fabmods.crops.analyzer.AnalyzerItem;
import dev.fabmods.crops.analyzer.AnalyzerMenu;
import dev.fabmods.crops.analyzer.SelectedPlant;
import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.block.PlantModelBlock;
import dev.fabmods.crops.block.WeedsBlock;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.cabinet.CabinetInput;
import dev.fabmods.crops.cabinet.SeedCabinetBlock;
import dev.fabmods.crops.cabinet.SeedCabinetBlockEntity;
import dev.fabmods.crops.cabinet.SeedCabinetItem;
import dev.fabmods.crops.cabinet.SeedCabinetMenu;
import dev.fabmods.crops.cabinet.SeedStorage;
import dev.fabmods.crops.compat.guideme.GuideBook;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.soil.GrowthAccelerator;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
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
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Everything the mod registers. */
public final class ModContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FabCrops.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FabCrops.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FabCrops.MOD_ID);

    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FabCrops.MOD_ID);

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, FabCrops.MOD_ID);

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FabCrops.MOD_ID);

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

    /** The growing look of the Dandelion crop; the vanilla dandelion has only one stage. Only a model, like the weeds. */
    public static final DeferredBlock<PlantModelBlock> DANDELION = plantModel("dandelion");

    /**
     * The look of the Rubber Dandelion, a crop of Fab Core's rubber chain (its crop file is in the namespace
     * {@code fabcore}). Only a model, like the weeds.
     */
    public static final DeferredBlock<PlantModelBlock> RUBBER_DANDELION = plantModel("rubber_dandelion");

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

    /** Stores any number of seeds. Placed as a whole, 3 blocks wide and 2 high. */
    public static final DeferredBlock<SeedCabinetBlock> SEED_CABINET = BLOCKS.registerBlock(
            "seed_cabinet",
            SeedCabinetBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    // The controller drops the cabinet with its seeds; see SeedCabinetBlock.onRemove.
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredItem<SeedCabinetItem> SEED_CABINET_ITEM = ITEMS.registerItem(
            "seed_cabinet",
            properties -> new SeedCabinetItem(SEED_CABINET.get(), properties),
            new Item.Properties().stacksTo(1));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SeedCabinetBlockEntity>>
            SEED_CABINET_BLOCK_ENTITY = BLOCK_ENTITIES.register(
                    "seed_cabinet",
                    () -> BlockEntityType.Builder.of(SeedCabinetBlockEntity::new, SEED_CABINET.get())
                            .build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<SeedCabinetMenu>> SEED_CABINET_MENU =
            MENUS.register("seed_cabinet", () -> IMenuTypeExtension.create(SeedCabinetMenu::new));

    /** The items a Seed Cabinet takes. */
    public static final TagKey<Item> SEED_CABINET_ITEMS = ItemTags.create(FabCrops.id("seed_cabinet"));

    /** The items that water or fertilize crop sticks. */
    public static final DataMapType<Item, SoilAdditive> SOIL_ADDITIVES = DataMapType.builder(
                    FabCrops.id("soil_additives"), Registries.ITEM, SoilAdditive.CODEC)
            // The client must know which items do something.
            .synced(SoilAdditive.CODEC, false)
            .build();

    /** The nutrient demand that a block covers for free. Blocks without a value use the one in the settings. */
    public static final DataMapType<Block, Integer> NATURAL_NUTRIENTS = DataMapType.builder(
                    FabCrops.id("natural_nutrients"), Registries.BLOCK, Codec.intRange(0, 100))
            .build();

    /** The blocks below the soil that make plants grow faster. */
    public static final DataMapType<Block, GrowthAccelerator> GROWTH_ACCELERATORS = DataMapType.builder(
                    FabCrops.id("growth_accelerators"), Registries.BLOCK, GrowthAccelerator.CODEC)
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

    /** The crossed crop sticks that are selected on a Crop Analyzer as the place of the child. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> BREEDING_STICKS =
            DATA_COMPONENTS.registerComponentType("breeding_sticks", builder -> builder
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC));

    /** The seeds in a broken Seed Cabinet. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<SeedStorage.Entry>>>
            SEED_CABINET_CONTENTS = DATA_COMPONENTS.registerComponentType("seed_cabinet_contents", builder -> builder
                    .persistent(SeedStorage.LIST_CODEC)
                    .networkSynchronized(SeedStorage.LIST_STREAM_CODEC));

    static {
        CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.fabcrops"))
                .icon(() -> new ItemStack(CROP_STICKS_ITEM.get()))
                .displayItems((parameters, output) -> {
                    output.accept(CROP_STICKS_ITEM);
                    output.accept(SPADE);
                    output.accept(MULCH);
                    output.accept(PLANT_FIBER);
                    output.accept(CROP_ANALYZER);
                    output.accept(SEED_CABINET_ITEM);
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
        modEventBus.addListener(RegisterCapabilitiesEvent.class,
                event -> CabinetInput.register(event, SEED_CABINET.get()));
        modEventBus.addListener(RegisterDataMapTypesEvent.class, event -> {
            event.register(SOIL_ADDITIVES);
            event.register(NATURAL_NUTRIENTS);
            event.register(GROWTH_ACCELERATORS);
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

    private static DeferredBlock<PlantModelBlock> plantModel(String name) {
        return BLOCKS.registerBlock(
                name,
                PlantModelBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PLANT)
                        .replaceable()
                        .noCollission()
                        .instabreak()
                        .sound(SoundType.GRASS)
                        .pushReaction(PushReaction.DESTROY));
    }
}
