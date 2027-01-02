package dev.fabmods.crops.compat.page;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** A page of a recipe viewer, whichever it is: what is in it, how large it is and how it looks. */
public abstract class RecipePage {
    /** @param chance below 1 for something that comes only sometimes */
    public record Output(ItemStack stack, float chance) {
        Output(ItemStack stack) {
            this(stack, 1);
        }
    }

    private final ResourceLocation id;
    protected int width;
    protected int height;

    protected RecipePage(ResourceLocation id) {
        this.id = id;
    }

    public final ResourceLocation id() {
        return id;
    }

    public final int width() {
        return width;
    }

    public final int height() {
        return height;
    }

    /** What the recipe needs: for each the items that will do. */
    public abstract List<List<ItemStack>> inputs();

    public abstract List<Output> outputs();

    public abstract void draw(PageCanvas canvas);
}
