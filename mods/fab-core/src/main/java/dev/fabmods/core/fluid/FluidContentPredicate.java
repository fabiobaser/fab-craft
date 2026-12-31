package dev.fabmods.core.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The item predicate {@code fabcore:fluid}: the item (a bucket, a ladle, a tank) holds at least {@code amount} mB of one
 * of the {@code fluids} (an ID, a list or a tag). For advancements, whose own predicates only see exact components.
 */
public record FluidContentPredicate(HolderSet<Fluid> fluids, int amount) implements ItemSubPredicate {
    private static final Codec<FluidContentPredicate> CODEC = RecordCodecBuilder.create(i -> i.group(
            RegistryCodecs.homogeneousList(Registries.FLUID).fieldOf("fluids").forGetter(FluidContentPredicate::fluids),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("amount", 1).forGetter(FluidContentPredicate::amount)
    ).apply(i, FluidContentPredicate::new));

    public static void register(IEventBus modEventBus) {
        var types = DeferredRegister.create(Registries.ITEM_SUB_PREDICATE_TYPE, FabCore.MOD_ID);
        types.register("fluid", () -> new ItemSubPredicate.Type<>(CODEC));
        types.register(modEventBus);
    }

    @Override
    public boolean matches(ItemStack stack) {
        FluidStack held = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        return held.getAmount() >= amount && held.is(fluids);
    }
}
