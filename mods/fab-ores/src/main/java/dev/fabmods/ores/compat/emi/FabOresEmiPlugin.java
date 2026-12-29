package dev.fabmods.ores.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.vein.Vein;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;

/** Found and loaded by EMI itself, so the mod also runs without EMI. */
@EmiEntrypoint
public class FabOresEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(VeinEmiRecipe.CATEGORY);
        registry.addWorkstation(VeinEmiRecipe.CATEGORY, EmiStack.of(ModContent.PROSPECTOR_HAMMER.get()));
        registry.addWorkstation(VeinEmiRecipe.CATEGORY, EmiStack.of(ModContent.ELECTRIC_PROSPECTOR.get()));
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        List<Holder.Reference<Vein>> veins = level.registryAccess().lookupOrThrow(Vein.REGISTRY).listElements()
                .sorted(Comparator.comparing((Holder.Reference<Vein> vein) -> vein.value().layer().getRegisteredName())
                        .thenComparing(vein -> vein.key().location()))
                .toList();
        veins.forEach(vein -> registry.addRecipe(new VeinEmiRecipe(vein, veins)));
    }
}
