package dev.fabmods.core;

import com.mojang.logging.LogUtils;
import dev.fabmods.core.advancement.ModTriggers;
import dev.fabmods.core.anchor.OrbitalAnchor;
import dev.fabmods.core.command.MachinesCommand;
import dev.fabmods.core.compat.corequests.QuestBook;
import dev.fabmods.core.compat.create.KineticColumns;
import dev.fabmods.core.compat.create.ShaftInputs;
import dev.fabmods.core.compat.RecipeViewers;
import dev.fabmods.core.compat.recipedump.RecipeDump;
import dev.fabmods.core.compat.ftbeconomy.VendingMachine;
import dev.fabmods.core.compat.mekanism.ChemicalContents;
import dev.fabmods.core.compat.mekanism.ChemicalOutputs;
import dev.fabmods.core.compat.mekanism.ModChemicals;
import dev.fabmods.core.fluid.FluidContentPredicate;
import dev.fabmods.core.fluid.FluidLadleItem;
import dev.fabmods.core.fluid.ModFluids;
import dev.fabmods.core.compat.mdg.MdgExhaust;
import dev.fabmods.core.compat.mdg.MdgMachines;
import dev.fabmods.core.multiblock.Exhaust;
import dev.fabmods.core.multiblock.FormedCasings;
import dev.fabmods.core.multiblock.HandWorked;
import dev.fabmods.core.multiblock.HatchAutoIO;
import dev.fabmods.core.multiblock.HatchScreens;
import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.multiblock.MachineEnergy;
import dev.fabmods.core.multiblock.MachineNamespaces;
import dev.fabmods.core.multiblock.MachineRotation;
import dev.fabmods.core.multiblock.MachineScreens;
import dev.fabmods.core.multiblock.RecipePages;
import dev.fabmods.core.multiblock.MachineDefaults;
import dev.fabmods.core.multiblock.MachineSettings;
import dev.fabmods.core.multiblock.MachinePower;
import dev.fabmods.core.multiblock.TraitUIs;
import dev.fabmods.core.multiblock.Mbd2Definitions;
import dev.fabmods.core.multiblock.Moulds;
import dev.fabmods.core.multiblock.Overclocking;
import dev.fabmods.core.multiblock.RepeatedColumns;
import dev.fabmods.core.projector.MachineBuilder;
import dev.fabmods.core.sound.EarProtection;
import dev.fabmods.core.sound.ModSounds;
import dev.fabmods.core.worldinfo.WorldInfo;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FabCore.MOD_ID)
public class FabCore {
    public static final String MOD_ID = "fabcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FabCore(IEventBus modEventBus, ModContainer modContainer) {
        ModFluids.register(modEventBus);
        ModContent.register(modEventBus);
        FluidLadleItem.register(modEventBus);
        FluidContentPredicate.register(modEventBus);
        ModSounds.register(modEventBus, modContainer);
        EarProtection.register(modEventBus);
        WorldInfo.register(modEventBus);
        HiddenItems.register(modEventBus);
        Mbd2Definitions.register(modEventBus, modContainer);
        MachineNamespaces.register(modEventBus);
        MachineBuilder.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(MachinesCommand::register);
        RepeatedColumns.register(modEventBus);
        FormedCasings.register();
        HandWorked.register();
        Exhaust.register();
        if (ModList.get().isLoaded(MdgExhaust.MOD_ID)) {
            MdgExhaust.register();
            MdgMachines.register();
        }
        Hatches.register(modEventBus);
        HatchAutoIO.register();
        TraitUIs.register();
        Overclocking.register();
        Moulds.register();
        MachinePower.register();
        MachineScreens.register();
        RecipePages.register();
        HatchScreens.register();
        MachineEnergy.register();
        MachineSettings.register();
        MachineDefaults.register();
        MachineRotation.register();
        OrbitalAnchor.register();
        ModTriggers.register(modEventBus);
        dev.fabmods.core.ae2.MeHatches.register();
        if (ModList.get().isLoaded("create")) {
            KineticColumns.register();
            ShaftInputs.register();
        }
        if (ModList.get().isLoaded("mekanism")) {
            ModChemicals.register(modEventBus);
            ChemicalContents.register();
            ChemicalOutputs.register();
        }
        if (ModList.get().isLoaded(VendingMachine.MOD_ID)) {
            VendingMachine.register(modEventBus);
        }
        if (ModList.get().isLoaded(QuestBook.MOD_ID) && ModList.get().isLoaded("ftblibrary")) {
            QuestBook.register();
        }
        if (FMLEnvironment.dist.isClient() && RecipeViewers.isLoaded()) {
            RecipeDump.register();
        }
        LOGGER.info("Fab Core {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
