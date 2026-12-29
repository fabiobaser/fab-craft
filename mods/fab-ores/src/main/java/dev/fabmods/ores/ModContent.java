package dev.fabmods.ores;

import dev.fabmods.ores.prospecting.DeepScannerItem;
import dev.fabmods.ores.prospecting.Prospector;
import dev.fabmods.ores.prospecting.ProspectorItem;
import dev.fabmods.ores.vein.Layer;
import dev.fabmods.ores.vein.Settings;
import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinFeature;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the mod registers. */
public final class ModContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FabOres.MOD_ID);
    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FabOres.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, FabOres.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FabOres.MOD_ID);

    /** The FE a prospector holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = DATA_COMPONENTS.registerComponentType(
            "energy", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** The ore a Deep Scanner searches for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Block>> ORE = DATA_COMPONENTS.registerComponentType(
            "ore", builder -> builder.persistent(BuiltInRegistries.BLOCK.byNameCodec()).networkSynchronized(ByteBufCodecs.registry(Registries.BLOCK)));

    public static final DeferredItem<ProspectorItem> PROSPECTOR_HAMMER = ITEMS.registerItem("prospector_hammer", ProspectorItem::new,
            new Item.Properties().durability(64));
    public static final DeferredItem<ProspectorItem> ELECTRIC_PROSPECTOR = ITEMS.registerItem("electric_prospector", ProspectorItem::new);
    public static final DeferredItem<DeepScannerItem> DEEP_SCANNER = ITEMS.registerItem("deep_scanner", DeepScannerItem::new);

    public static final DeferredHolder<Feature<?>, VeinFeature> VEINS = FEATURES.register("veins", VeinFeature::new);

    static {
        TABS.register("fabores", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.fabores"))
                .icon(() -> PROSPECTOR_HAMMER.get().getDefaultInstance())
                .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
    }

    private ModContent() {
    }

    static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        FEATURES.register(modEventBus);
        TABS.register(modEventBus);
        Prospector.register(modEventBus);
        DeepScannerItem.register(modEventBus);
        modEventBus.addListener(RegisterCapabilitiesEvent.class, ProspectorItem::registerCapabilities);
        modEventBus.addListener(DataPackRegistryEvent.NewRegistry.class, event -> {
            // The client gets copies: EMI lists the veins, and the map shows their icons.
            event.dataPackRegistry(Layer.REGISTRY, Layer.CODEC, Layer.CODEC);
            event.dataPackRegistry(Vein.REGISTRY, Vein.CODEC, Vein.CODEC);
            event.dataPackRegistry(Settings.REGISTRY, Settings.CODEC);
        });
    }
}
