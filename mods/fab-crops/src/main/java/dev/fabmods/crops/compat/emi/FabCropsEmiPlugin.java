package dev.fabmods.crops.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.fabmods.core.gui.FabTab;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.client.AnalyzerScreen;
import dev.fabmods.crops.client.SeedCabinetScreen;
import dev.fabmods.crops.compat.page.CropPages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;

/** Found and loaded by EMI itself, so the mod also runs without EMI. */
@EmiEntrypoint
public class FabCropsEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        // Seeds of one crop are the same thing for EMI, whatever their genome is. EMI finds the seeds themselves in the
        // creative tab.
        registry.setDefaultComparison(
                ModContent.SEED.get(), Comparison.compareData(stack -> stack.get(ModContent.CROP.get())));

        // The tabs stand out of the frame.
        registry.addExclusionArea(AnalyzerScreen.class, (screen, area) -> area.accept(tabs(screen)));
        registry.addExclusionArea(SeedCabinetScreen.class, (screen, area) -> area.accept(tabs(screen)));

        EmiStack cropSticks = EmiStack.of(ModContent.CROP_STICKS_ITEM.get());
        ClientLevel level = Minecraft.getInstance().level;
        CropPages pages = level == null ? null : CropPages.of(level.registryAccess());
        for (CropPages.Category category : CropPages.Category.values()) {
            EmiRecipeCategory tab = new EmiRecipeCategory(category.id(), EmiStack.of(category.icon()));
            registry.addCategory(tab);
            registry.addWorkstation(tab, cropSticks);
            if (pages != null) {
                pages.of(category).forEach(page -> registry.addRecipe(new PageEmiRecipe(tab, page)));
            }
        }
    }

    private static Bounds tabs(AbstractContainerScreen<?> screen) {
        return new Bounds(screen.getGuiLeft() - FabTab.WIDTH, screen.getGuiTop(), FabTab.WIDTH, 80);
    }
}
