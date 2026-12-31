package dev.fabmods.core.compat.create;

import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.integration.create.CreateRotation;
import com.lowdragmc.mbd2.integration.create.CreateRotationRecipeCapability;
import dev.fabmods.core.multiblock.RecipePages;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** The Create rotation a recipe needs, in words for its page in EMI. */
public final class RotationWords {
    private RotationWords() {
    }

    public static RecipePages.Words of(Content content) {
        CreateRotation rotation = CreateRotationRecipeCapability.CAP.of(content.content);
        String value = String.format(Locale.ROOT, "%,d", Math.round(rotation.value));
        return new RecipePages.Words(Component.translatable("fabcore.recipe.rotation"), Component.translatable(
                rotation.mode == CreateRotation.Mode.RPM ? "fabcore.recipe.rotation.rpm" : "fabcore.recipe.rotation.stress", value));
    }
}
