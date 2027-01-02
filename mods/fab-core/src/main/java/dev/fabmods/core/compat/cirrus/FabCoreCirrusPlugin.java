package dev.fabmods.core.compat.cirrus;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.integration.jei.MBDRecipeTypeCategory;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.RecipePages;
import dev.vfyjxf.cirrus.api.plugin.CirrusPlugin;
import dev.vfyjxf.cirrus.api.recipe.system.RecipeSystemTags;
import dev.vfyjxf.cirrus.api.register.JeiRecipeTypeBridgeRegister;
import dev.vfyjxf.cirrus.api.register.MachineEntryRegister;
import dev.vfyjxf.cirrus.api.register.PlanningExtensionRegister;
import dev.vfyjxf.cirrus.api.register.RecipeSystemRegister;
import dev.vfyjxf.cirrus.api.register.RecipeSystemTagRegister;
import dev.vfyjxf.cirrus.integration.common.JeiCategoryNamespaces;
import dev.vfyjxf.cloudlib.api.plugin.PluginMarker;
import dev.vfyjxf.cloudlib.api.util.Games;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

/** Tells Calculator Cirrus about our machines. Found and loaded by Cirrus itself, so the mod also runs without it. */
@PluginMarker
public final class FabCoreCirrusPlugin implements CirrusPlugin {
    private final MetalworkingRecipeSystem metalworking = new MetalworkingRecipeSystem();

    @Override
    public Namespace pluginId() {
        return Namespace.of(FabCore.MOD_ID, "machines");
    }

    /** Null outside a world. */
    @Nullable
    static RecipeManager recipeManager() {
        try {
            return Games.recipeManager();
        } catch (IllegalStateException noWorld) {
            return null;
        }
    }

    private static Stream<MBDRecipeType> types() {
        return MBDRegistries.RECIPE_TYPES.values().stream().filter(type -> RecipePages.covers(type) && type.isXEIVisible());
    }

    /** The fuels are not here: they make nothing. */
    static List<MachineRecipeSystem> systems() {
        return types().filter(type -> !RecipePages.isFuel(type)).map(MachineRecipeSystem::new).toList();
    }

    @Override
    public void registerRecipeSystem(RecipeSystemRegister register) {
        systems().forEach(register::registerSystem);
        register.registerSystem(metalworking);
    }

    @Override
    public void registerMachineEntry(MachineEntryRegister register) {
        systems().stream().filter(system -> !system.machines().isEmpty())
                .forEach(system -> register.registerMachineForSystem(system.systemId(), system.machines()));
        register.registerMachineForSystem(metalworking.systemId(), List.of(metalworking.conventionMachine()));
    }

    @Override
    public void registerRecipeSystemTag(RecipeSystemTagRegister register) {
        for (MachineRecipeSystem system : systems()) {
            register.registerSystemTagEntry(RecipeSystemTags.automatable, system.systemId());
            register.registerSystemTagEntry(RecipeSystemTags.heavyMultiblock, system.systemId());
            register.registerSystemTagEntry(RecipeSystemTags.folder("native", FabCore.MOD_ID), system.systemId());
        }
        register.registerSystemTagEntry(RecipeSystemTags.handOperable, metalworking.systemId());
        register.registerSystemTagEntry(RecipeSystemTags.folder("native", FabCore.MOD_ID), metalworking.systemId());
        // Cirrus reads every page of JEI too; these are the same recipes again, or fuels.
        types().forEach(type -> {
            var id = type.getRegistryName();
            if (RecipePages.isFuel(type)) {
                register.registerSystemTagEntry(
                        RecipeSystemTags.displayOnly, JeiCategoryNamespaces.jeiCategory(id.getNamespace(), id.getPath()));
            } else {
                JeiCategoryNamespaces.markMirrorDuplicate(register, id.getNamespace(), id.getPath());
            }
        });
        JeiCategoryNamespaces.markMirrorDuplicate(register, FabCore.MOD_ID, "metalworking");
    }

    @Override
    public void registerPlanningExtension(PlanningExtensionRegister register) {
        register.registerRecipeMetadataEnricher(new NotPlanned());
    }

    /** For the buttons on JEI's pages. */
    @Override
    public void registerJeiRecipeTypeBridge(JeiRecipeTypeBridgeRegister register) {
        systems().forEach(system -> register.registerRecipeTypeForSystem(
                system.systemId(), MBDRecipeTypeCategory.TYPES.apply(system.type())));
    }
}
