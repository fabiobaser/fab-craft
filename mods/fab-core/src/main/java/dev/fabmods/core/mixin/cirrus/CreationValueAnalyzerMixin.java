package dev.fabmods.core.mixin.cirrus;

import dev.fabmods.core.FabCore;
import dev.vfyjxf.cirrus.api.content.value.StackKey;
import dev.vfyjxf.cirrus.production.algebra.CreationValueAnalyzer;
import dev.vfyjxf.cirrus.production.algebra.QuotientGraph;
import java.util.Arrays;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Calculator Cirrus takes a recipe that makes one thing into something cheaper for recycling, and then plans without it. Our
 * machines recycle nothing: such a step is the normal way, for example from rubber compound to rubber or from crystals to metal.
 * The same goes for raw ore, which gives little in the first furnace.
 */
@Mixin(value = CreationValueAnalyzer.class, remap = false)
public abstract class CreationValueAnalyzerMixin {
    @Inject(method = "qualifiesAsSalvageStructure", at = @At("HEAD"), cancellable = true)
    private static void fabcore$processingIsNotRecycling(QuotientGraph graph, QuotientGraph.QuotientRecipe recipe, boolean[] roots,
                                                         double[] values, double[] costs, CallbackInfoReturnable<Boolean> callback) {
        if (recipe.branches().stream().anyMatch(branch -> branch.systemId().root().equals(FabCore.MOD_ID))
                || recipe.inputs().stream().anyMatch(input -> Arrays.stream(graph.poolHubOf(input.hubId()).memberClassIdsUnsafe())
                        .anyMatch(member -> fabcore$isRawOre(graph, member)))) {
            callback.setReturnValue(false);
        }
    }

    @Unique
    private static boolean fabcore$isRawOre(QuotientGraph graph, int member) {
        StackKey key = graph.universe().resourceOf(graph.classOf(member).canonicalResourceId());
        return BuiltInRegistries.ITEM.getHolder(key.location()).filter(item -> item.is(Tags.Items.RAW_MATERIALS)).isPresent();
    }
}
