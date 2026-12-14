package dev.extremecrops.compat.jade;

import dev.extremecrops.block.CropSticksBlock;
import dev.extremecrops.block.CropSticksBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Found and loaded by Jade itself, so the mod also runs without Jade. */
@WailaPlugin
public class ExtremeCropsJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(PlantProvider.INSTANCE, CropSticksBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockIcon(PlantProvider.INSTANCE, CropSticksBlock.class);
        registration.registerBlockComponent(PlantProvider.INSTANCE, CropSticksBlock.class);
    }
}
