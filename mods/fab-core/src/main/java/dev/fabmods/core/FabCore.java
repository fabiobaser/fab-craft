package dev.fabmods.core;

import com.mojang.logging.LogUtils;
import dev.fabmods.core.compat.create.KineticColumns;
import dev.fabmods.core.compat.emi.recipedump.RecipeDump;
import dev.fabmods.core.compat.mekanism.ModChemicals;
import dev.fabmods.core.fluid.ModFluids;
import dev.fabmods.core.multiblock.Mbd2Definitions;
import dev.fabmods.core.multiblock.RepeatedColumns;
import dev.fabmods.core.sound.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(FabCore.MOD_ID)
public class FabCore {
    public static final String MOD_ID = "fabcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FabCore(IEventBus modEventBus, ModContainer modContainer) {
        ModFluids.register(modEventBus);
        ModContent.register(modEventBus);
        ModSounds.register(modEventBus, modContainer);
        Mbd2Definitions.register(modEventBus, modContainer);
        RepeatedColumns.register();
        if (ModList.get().isLoaded("create")) {
            KineticColumns.register();
        }
        if (ModList.get().isLoaded("mekanism")) {
            ModChemicals.register(modEventBus);
        }
        if (FMLEnvironment.dist.isClient() && ModList.get().isLoaded("emi")) {
            RecipeDump.register();
        }
        LOGGER.info("Fab Core {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
