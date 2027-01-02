package dev.fabmods.core.compat.cirrus;

import dev.fabmods.core.FabCore;
import dev.vfyjxf.cirrus.api.planning.graph.RawRecipeRecord;
import dev.vfyjxf.cirrus.api.planning.spi.RecipeMetadataEnricher;
import dev.vfyjxf.cirrus.api.recipe.system.RecipeSystemTags;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Keeps Calculator Cirrus from making items with the recipes of a mod that is not meant for them. The item tag
 * {@code fabcore:cirrus/not_made_with/<mod id>} lists the items; the recipes stay in the game and in the recipe viewer. Without it
 * a plan for an ingot melts finished things that happen to have no recipe, because Cirrus takes those for raw materials.
 */
final class NotPlanned implements RecipeMetadataEnricher {
    private static final String TAG = "cirrus/not_made_with/";
    private static final Namespace ITEMS = Namespace.ofMc("item");
    private static final String JEI = "jei";
    private static final String JEI_CATEGORY = "category/";
    private static final EnrichmentDelta LEFT_OUT =
            new EnrichmentDelta(Set.of(RecipeSystemTags.displayOnly), Set.of(), Set.of(), null, null);

    @Override
    public String enricherId() {
        return FabCore.MOD_ID + ":not_planned";
    }

    @Override
    public EnrichmentDelta enrich(RawRecipeRecord recipe) {
        if (recipe.outputs().isEmpty()) {
            return EnrichmentDelta.none;
        }
        TagKey<Item> tag = TagKey.create(Registries.ITEM, FabCore.id(TAG + modOf(recipe.systemId())));
        boolean leftOut = recipe.outputs().stream().allMatch(output -> output.resource().contentTypeId().equals(ITEMS)
                && BuiltInRegistries.ITEM.getHolder(output.resource().location()).filter(item -> item.is(tag)).isPresent());
        return leftOut ? LEFT_OUT : EnrichmentDelta.none;
    }

    /** A page that Cirrus reads from JEI has the id {@code jei:category/<mod id>/<page>}. */
    private static String modOf(Namespace system) {
        if (system.root().equals(JEI) && system.path().startsWith(JEI_CATEGORY)) {
            String page = system.path().substring(JEI_CATEGORY.length());
            return page.contains("/") ? page.substring(0, page.indexOf('/')) : page;
        }
        return system.root();
    }
}
