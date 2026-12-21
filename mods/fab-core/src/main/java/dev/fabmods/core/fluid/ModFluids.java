package dev.fabmods.core.fluid;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The fluids of Fab Core: molten metals of the bronze stage, and Compressed Air, which the Bellows Bank will make and
 * some furnaces take as an optional boost. Each fluid has a source and a flowing form, a block and a bucket, so it can
 * be carried and piped like water. Colours are in {@link FabFluid#tint()}; the client draws them on the water
 * textures (fluid/client/ModFluidsClient).
 */
public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, FabCore.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, FabCore.MOD_ID);

    public static final List<FabFluid> ALL = new ArrayList<>();

    public static final FabFluid MOLTEN_COPPER = molten("molten_copper", 0xFFE0703A);
    public static final FabFluid MOLTEN_TIN = molten("molten_tin", 0xFFC9CED6);
    public static final FabFluid MOLTEN_BRONZE = molten("molten_bronze", 0xFFD9963F);
    public static final FabFluid COMPRESSED_AIR = register("compressed_air", 0x60E6F2FF, 0,
            FluidType.Properties.create().density(-100).viscosity(200).temperature(300).canDrown(false)
                    .canSwim(false).canExtinguish(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));
    // Liquids of the stage 5 to 7 chemistry.
    public static final FabFluid BAUXITE_SLURRY = liquid("bauxite_slurry", 0xFFB0603A, 1400, 2500);
    public static final FabFluid TITANIUM_TETRACHLORIDE = liquid("titanium_tetrachloride", 0xC0E8E8D0, 1700, 800);
    public static final FabFluid EPOXY_RESIN = liquid("epoxy_resin", 0xE0E0B050, 1200, 8000);
    // the light-sensitive coating of the chip production (Spin Coater)
    public static final FabFluid PHOTORESIST = liquid("photoresist", 0xD0C0408A, 1100, 1500);

    // a by-product of the Coking Oven: Phenolic Board (Vulcanizer)
    public static final FabFluid COAL_TAR = liquid("coal_tar", 0xF0201810, 1200, 6000);

    // The platinum route: the Frother of the Flotation Cell (from coal tar), the Copper Sulfate of the Pressure Leach
    // Vessel and the Chloroplatinic Acid of the Chlorinator
    public static final FabFluid FROTHER = liquid("frother", 0xE0B07838, 1000, 1500);
    public static final FabFluid COPPER_SULFATE = liquid("copper_sulfate", 0xE02A7FD0, 1100, 1000);
    public static final FabFluid CHLOROPLATINIC_ACID = liquid("chloroplatinic_acid", 0xE0E0A020, 1300, 1000);

    private ModFluids() {
    }

    private static FabFluid liquid(String name, int tint, int density, int viscosity) {
        return register(name, tint, 0, FluidType.Properties.create().density(density).viscosity(viscosity)
                .canExtinguish(true)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));
    }

    private static FabFluid molten(String name, int tint) {
        return register(name, tint, 12, FluidType.Properties.create().density(3000).viscosity(6000).temperature(1300)
                .lightLevel(12).canDrown(false).canSwim(false).canExtinguish(false).supportsBoating(false)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA));
    }

    private static FabFluid register(String name, int tint, int light, FluidType.Properties properties) {
        DeferredHolder<FluidType, FluidType> type = FLUID_TYPES.register(name, () -> new FluidType(properties));
        var holder = new FabFluid[1];
        Supplier<BaseFlowingFluid.Properties> props = () -> new BaseFlowingFluid.Properties(type,
                holder[0].source(), holder[0].flowing()).bucket(holder[0].bucket()).block(holder[0].block())
                .levelDecreasePerBlock(2).tickRate(30);
        DeferredHolder<Fluid, FlowingFluid> source = FLUIDS.register(name,
                () -> new BaseFlowingFluid.Source(props.get()));
        DeferredHolder<Fluid, FlowingFluid> flowing = FLUIDS.register("flowing_" + name,
                () -> new BaseFlowingFluid.Flowing(props.get()));
        DeferredBlock<LiquidBlock> block = ModContent.BLOCKS.register(name, () -> new LiquidBlock(source.get(),
                BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_ORANGE)
                        .lightLevel(state -> light)));
        DeferredItem<BucketItem> bucket = ModContent.ITEMS.register(name + "_bucket", () -> new BucketItem(
                source.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        holder[0] = new FabFluid(name, tint, type, source, flowing, block, bucket);
        ALL.add(holder[0]);
        return holder[0];
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    /** One fluid with everything that belongs to it. tint is ARGB. */
    public record FabFluid(String name, int tint, DeferredHolder<FluidType, FluidType> type,
                           DeferredHolder<Fluid, FlowingFluid> source, DeferredHolder<Fluid, FlowingFluid> flowing,
                           DeferredBlock<LiquidBlock> block, DeferredItem<BucketItem> bucket) {
    }
}
