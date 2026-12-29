package dev.fabmods.ores.mixin;

import dev.fabmods.ores.vein.VanillaVeins;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Switches off Minecraft's own large ore veins, whatever data pack the noise settings of a dimension come from. */
@Mixin(NoiseGeneratorSettings.class)
abstract class NoiseGeneratorSettingsMixin {
    @Inject(method = "oreVeinsEnabled", at = @At("HEAD"), cancellable = true)
    private void fabores$withoutVanillaVeins(CallbackInfoReturnable<Boolean> callback) {
        if (!VanillaVeins.enabled()) {
            callback.setReturnValue(false);
        }
    }
}
