package dev.fabmods.core.mixin.mbd2;

import com.lowdragmc.lowdraglib2.LDLib2;
import net.neoforged.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A slot that takes items dragged from a recipe viewer uses the viewer's client classes, on a dedicated server too, where
 * they do not load: with EMI on the server, opening the screen of an ME Interface Hatch or an ME Stocking Input Hatch
 * failed there. A server has no use for a recipe viewer, so LDLib2 sees none on it.
 *
 * <p>Not a mixin into the slots themselves: changing those classes makes the server load a client class as well.
 */
@Mixin(value = LDLib2.class, remap = false)
abstract class LDLib2Mixin {
    @Inject(method = {"isEmiLoaded", "isJeiLoaded", "isReiLoaded"}, at = @At("HEAD"), cancellable = true)
    private static void fabcore$noViewerOnServers(CallbackInfoReturnable<Boolean> callback) {
        if (FMLEnvironment.dist.isDedicatedServer()) {
            callback.setReturnValue(false);
        }
    }
}
