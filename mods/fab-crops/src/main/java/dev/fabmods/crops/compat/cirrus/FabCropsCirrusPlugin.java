package dev.fabmods.crops.compat.cirrus;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.crop.CropRecipe;
import dev.vfyjxf.cirrus.api.planning.context.WorldKnowledgeSnapshot;
import dev.vfyjxf.cirrus.api.planning.spi.WorldKnowledgeProvider;
import dev.vfyjxf.cirrus.api.plugin.CirrusPlugin;
import dev.vfyjxf.cirrus.api.recipe.system.RecipeSystemTags;
import dev.vfyjxf.cirrus.api.register.MachineEntryRegister;
import dev.vfyjxf.cirrus.api.register.PlanningExtensionRegister;
import dev.vfyjxf.cirrus.api.register.RecipeSystemRegister;
import dev.vfyjxf.cirrus.api.register.RecipeSystemTagRegister;
import dev.vfyjxf.cirrus.integration.common.IntegrationWorldKnowledge;
import dev.vfyjxf.cirrus.integration.common.JeiCategoryNamespaces;
import dev.vfyjxf.cloudlib.api.plugin.PluginMarker;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.List;
import net.minecraft.network.chat.Component;

/** Lets the planner Calculator Cirrus grow and breed our crops. Found and loaded by Cirrus itself, so the mod also runs without it. */
@PluginMarker
public final class FabCropsCirrusPlugin implements CirrusPlugin {
    private final CropRecipeSystem growing =
            new CropRecipeSystem("crop", Component.translatable("cirrus.fabcrops.crop"), CropRecipe::growing);
    private final CropRecipeSystem breeding =
            new CropRecipeSystem("breeding", Component.translatable("cirrus.fabcrops.breeding"), CropRecipe::breeding);

    @Override
    public Namespace pluginId() {
        return Namespace.of(FabCrops.MOD_ID, "crops");
    }

    @Override
    public void registerRecipeSystem(RecipeSystemRegister register) {
        List.of(growing, breeding).forEach(register::registerSystem);
    }

    @Override
    public void registerMachineEntry(MachineEntryRegister register) {
        for (CropRecipeSystem system : List.of(growing, breeding)) {
            register.registerMachineForSystem(system.systemId(), List.of(system.conventionMachine()));
        }
    }

    @Override
    public void registerRecipeSystemTag(RecipeSystemTagRegister register) {
        for (CropRecipeSystem system : List.of(growing, breeding)) {
            register.registerSystemTagEntry(RecipeSystemTags.resourceGen, system.systemId());
            register.registerSystemTagEntry(RecipeSystemTags.folder("native", FabCrops.MOD_ID), system.systemId());
        }
        // Cirrus reads every page of JEI too. These are the same recipes again; a family is none.
        JeiCategoryNamespaces.markMirrorDuplicate(register, FabCrops.MOD_ID, "crop");
        JeiCategoryNamespaces.markMirrorDuplicate(register, FabCrops.MOD_ID, "crossbreeding");
        register.registerSystemTagEntry(
                RecipeSystemTags.displayOnly, JeiCategoryNamespaces.jeiCategory(FabCrops.MOD_ID, "family"));
    }

    /** How long breeding takes depends on luck. */
    @Override
    public void registerPlanningExtension(PlanningExtensionRegister register) {
        register.registerWorldKnowledgeProvider(new WorldKnowledgeProvider() {
            @Override
            public String providerId() {
                return FabCrops.id("breeding").toString();
            }

            @Override
            public WorldKnowledgeSnapshot provide() {
                return IntegrationWorldKnowledge.builder().hiddenTimeSystem(breeding.systemId()).build();
            }
        });
    }
}
