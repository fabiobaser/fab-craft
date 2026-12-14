package dev.extremecrops;

import dev.extremecrops.block.CropSticksBlock;
import dev.extremecrops.block.CropSticksBlockEntity;
import dev.extremecrops.crop.Crop;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the mod registers. */
public final class ModContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExtremeCrops.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExtremeCrops.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExtremeCrops.MOD_ID);

    public static final DeferredBlock<CropSticksBlock> CROP_STICKS = BLOCKS.registerBlock(
            "crop_sticks",
            CropSticksBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instabreak()
                    .noCollission()
                    .sound(SoundType.WOOD)
                    .pushReaction(PushReaction.DESTROY));

    public static final DeferredItem<BlockItem> CROP_STICKS_ITEM = ITEMS.registerSimpleBlockItem(CROP_STICKS);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CropSticksBlockEntity>>
            CROP_STICKS_BLOCK_ENTITY = BLOCK_ENTITIES.register(
                    "crop_sticks",
                    () -> BlockEntityType.Builder.of(CropSticksBlockEntity::new, CROP_STICKS.get())
                            .build(null));

    private ModContent() {}

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        // Crops are sent to the client, which needs them to draw plants.
        modEventBus.addListener(DataPackRegistryEvent.NewRegistry.class,
                event -> event.dataPackRegistry(Crop.REGISTRY, Crop.CODEC, Crop.CODEC));
        modEventBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                event.accept(CROP_STICKS_ITEM);
            }
        });
    }
}
