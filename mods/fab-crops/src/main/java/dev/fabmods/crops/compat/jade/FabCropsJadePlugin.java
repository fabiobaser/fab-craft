package dev.fabmods.crops.compat.jade;

import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Found and loaded by Jade itself, so the mod also runs without Jade. */
@WailaPlugin
public class FabCropsJadePlugin implements IWailaPlugin {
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
