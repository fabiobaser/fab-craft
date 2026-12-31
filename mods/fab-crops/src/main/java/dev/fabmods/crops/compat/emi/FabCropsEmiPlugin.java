package dev.fabmods.crops.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.fabmods.core.gui.FabTab;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.client.AnalyzerScreen;
import dev.fabmods.crops.client.SeedCabinetScreen;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.HolderLookup;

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
        registry.addCategory(CropEmiRecipe.CATEGORY);
        registry.addWorkstation(CropEmiRecipe.CATEGORY, cropSticks);
        registry.addCategory(CrossbreedingEmiRecipe.CATEGORY);
        registry.addWorkstation(CrossbreedingEmiRecipe.CATEGORY, cropSticks);
        registry.addCategory(FamilyEmiRecipe.CATEGORY);
        registry.addWorkstation(FamilyEmiRecipe.CATEGORY, cropSticks);
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        HolderLookup.RegistryLookup<Crop> crops = level.registryAccess().lookupOrThrow(Crop.REGISTRY);
        Settings settings = Settings.get(level.registryAccess());
        List<CropFamily> families = CropFamily.all(level.registryAccess());
        crops.listElements()
                .map(crop -> new CropEmiRecipe(crop, settings, families))
                .forEach(registry::addRecipe);
        families.stream()
                .flatMap(family -> FamilyEmiRecipe.of(family).stream())
                .forEach(registry::addRecipe);
        level.registryAccess()
                .lookupOrThrow(CrossbreedingRecipe.REGISTRY)
                .listElements()
                .flatMap(recipe -> CrossbreedingEmiRecipe.of(recipe, crops).stream())
                .forEach(registry::addRecipe);
    }

    private static Bounds tabs(AbstractContainerScreen<?> screen) {
        return new Bounds(screen.getGuiLeft() - FabTab.WIDTH, screen.getGuiTop(), FabTab.WIDTH, 80);
    }
}
