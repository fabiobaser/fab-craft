package dev.fabmods.ores.compat.cirrus;

import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.vein.OreTypes;
import dev.fabmods.ores.vein.Vein;
import dev.vfyjxf.cirrus.api.planning.context.WorldKnowledgeSnapshot;
import dev.vfyjxf.cirrus.api.planning.spi.WorldKnowledgeProvider;
import dev.vfyjxf.cirrus.api.plugin.CirrusPlugin;
import dev.vfyjxf.cirrus.api.recipe.system.RecipeSystemTags;
import dev.vfyjxf.cirrus.api.register.PlanningExtensionRegister;
import dev.vfyjxf.cirrus.api.register.RecipeSystemTagRegister;
import dev.vfyjxf.cirrus.integration.common.IntegrationWorldKnowledge;
import dev.vfyjxf.cirrus.integration.common.JeiCategoryNamespaces;
import dev.vfyjxf.cloudlib.api.plugin.PluginMarker;
import dev.vfyjxf.cloudlib.api.util.Games;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import net.minecraft.core.Holder;

/**
 * Tells the planner Calculator Cirrus what the veins give, so that its plans end with mining ore. Found and loaded by Cirrus
 * itself, so the mod also runs without it.
 */
@PluginMarker
public final class FabOresCirrusPlugin implements CirrusPlugin {
    @Override
    public Namespace pluginId() {
        return Namespace.of(FabOres.MOD_ID, "veins");
    }

    /** Cirrus reads every page of JEI too, but a vein is no recipe. */
    @Override
    public void registerRecipeSystemTag(RecipeSystemTagRegister register) {
        register.registerSystemTagEntry(
                RecipeSystemTags.displayOnly, JeiCategoryNamespaces.jeiCategory(FabOres.MOD_ID, "vein"));
    }

    @Override
    public void registerPlanningExtension(PlanningExtensionRegister register) {
        register.registerWorldKnowledgeProvider(new Veins());
    }

    private static final class Veins implements WorldKnowledgeProvider {
        @Override
        public String providerId() {
            return FabOres.id("veins").toString();
        }

        @Override
        public WorldKnowledgeSnapshot provide() {
            IntegrationWorldKnowledge knowledge = IntegrationWorldKnowledge.builder();
            try {
                Games.registryAccess().lookup(Vein.REGISTRY).ifPresent(
                        veins -> OreTypes.mined(veins.listElements().map(Holder::value)).forEach(knowledge::naturalResource));
            } catch (IllegalStateException noWorld) {
                // Nothing to tell yet; Cirrus asks again.
            }
            return knowledge.build();
        }
    }
}
