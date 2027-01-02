package dev.fabmods.core.compat.recipedump;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

/**
 * The recipe viewer an export reads: EMI ({@code compat/emi/EmiRecipeSource}) or JEI ({@code compat/jei/JeiRecipeSource}).
 * Client thread only.
 */
public interface RecipeSource {
    /** Its name, for the chat. */
    String name();

    /** Null when the recipes can be read, otherwise why not. */
    @Nullable
    String notReady();

    /** Another object after every reload of the viewer, so that an export notices one. */
    @Nullable
    Object session();

    List<? extends Recipe> recipes();

    /** A recipe. Everything but {@link #id} and {@link #category} may be read only once and may take time. */
    interface Recipe {
        @Nullable
        ResourceLocation id();

        @Nullable
        Category category();

        Contents contents();

        /** The data pack recipe behind it. */
        @Nullable
        RecipeHolder<?> backingRecipe();
    }

    /**
     * @param chancesKnown whether the chances of the outputs are right; if not, the export looks for them in the data pack
     *                     recipe
     */
    record Contents(List<Slot> inputs, List<Slot> catalysts, List<Stack> outputs, boolean chancesKnown) {
    }

    /** @param tag if the viewer shows the slot as one tag */
    record Slot(long amount, float chance, List<Stack> options, @Nullable TagKey<?> tag) {
    }

    interface Category {
        ResourceLocation id();

        Component name();

        /** Draws the icon at 0, 0, in 16 × 16 pixels. */
        void drawIcon(GuiGraphics graphics);
    }

    enum Kind {
        ITEM,
        FLUID,
        OTHER
    }

    interface Stack {
        Kind kind();

        @Nullable
        ResourceLocation id();

        long amount();

        float chance();

        /** For {@link Kind#OTHER}: a class name that tells what the id refers to. */
        String type();

        DataComponentPatch components();

        String name();

        /** Draws the icon at 0, 0, in 16 × 16 pixels: no amount or other overlays. */
        void drawIcon(GuiGraphics graphics);

        /** What is left after use, such as an empty bucket. */
        @Nullable
        Stack remainder();
    }
}
