package dev.fabmods.core.compat.mekanism;

import dev.fabmods.core.FabCore;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Gases of Fab Core as Mekanism chemicals, so Mekanism's pipes and tanks carry them and MBD2's chemical tanks hold them.
 * Gases Mekanism already has (oxygen, chlorine, hydrogen, steam, ...) are reused, not added here. Only loaded with
 * Mekanism.
 */
public final class ModChemicals {
    public static final DeferredRegister<Chemical> CHEMICALS =
            DeferredRegister.create(MekanismAPI.CHEMICAL_REGISTRY_NAME, FabCore.MOD_ID);

    /** Inert gas of the Kroll Reactor, Carbon Oven and Crystal Puller; later made by the Air Separator. */
    public static final DeferredHolder<Chemical, Chemical> ARGON = CHEMICALS.register("argon",
            () -> new Chemical(ChemicalBuilder.builder().tint(0xFFB8A9E8).gaseous()));

    /** The rest of the air of the Air Separator, for the Haber-Bosch Converter. */
    public static final DeferredHolder<Chemical, Chemical> NITROGEN = CHEMICALS.register("nitrogen",
            () -> new Chemical(ChemicalBuilder.builder().tint(0xFF8FB4F0).gaseous()));

    /** Made by the Haber-Bosch Converter; the Chemical Reactor turns it into fertilizer. */
    public static final DeferredHolder<Chemical, Chemical> AMMONIA = CHEMICALS.register("ammonia",
            () -> new Chemical(ChemicalBuilder.builder().tint(0xFF9AD6B8).gaseous()));

    private ModChemicals() {
    }

    public static void register(IEventBus modEventBus) {
        CHEMICALS.register(modEventBus);
    }
}
