package dev.extremecrops.compat.jade;

import dev.extremecrops.block.CropSticksBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Found and loaded by Jade itself, so the mod also runs without Jade. */
@WailaPlugin
public class ExtremeCropsJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(GenomeProvider.INSTANCE, CropSticksBlock.class);
    }
}
