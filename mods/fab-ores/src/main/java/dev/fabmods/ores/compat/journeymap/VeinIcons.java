package dev.fabmods.ores.compat.journeymap;

import com.mojang.blaze3d.platform.NativeImage;
import dev.fabmods.ores.vein.Vein;
import java.util.HashMap;
import java.util.Map;
import journeymap.api.v2.client.model.MapImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The marks of the veins: the texture of the main ore's block with a dark rim. JourneyMap takes images, not items. */
class VeinIcons {
    private static final int SIZE = 16;
    private static final int RIM = 1;
    private static final int FULL_SIZE = SIZE + 2 * RIM;
    private static final int RIM_COLOR = 0xFF101010;

    private final Map<ResourceLocation, MapImage> icons = new HashMap<>();

    MapImage of(ResourceLocation vein) {
        return icons.computeIfAbsent(vein, id -> new MapImage(draw(ore(id)))
                .setDisplayWidth(FULL_SIZE).setDisplayHeight(FULL_SIZE).centerAnchors());
    }

    /** The vein's main ore. A vein that left the data packs gets iron ore. */
    private static Block ore(ResourceLocation vein) {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Vein.REGISTRY)
                .get(ResourceKey.create(Vein.REGISTRY, vein))
                .map(Holder::value)
                .map(type -> type.ores().main())
                .orElse(Blocks.IRON_ORE);
    }

    private static NativeImage draw(Block ore) {
        var image = new NativeImage(FULL_SIZE, FULL_SIZE, false);
        image.fillRect(0, 0, FULL_SIZE, FULL_SIZE, RIM_COLOR);
        SpriteContents texture = Minecraft.getInstance().getBlockRenderer().getBlockModel(ore.defaultBlockState())
                .getParticleIcon(ModelData.EMPTY).contents();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                image.blendPixel(x + RIM, y + RIM, texture.getOriginalImage()
                        .getPixelRGBA(x * texture.width() / SIZE, y * texture.height() / SIZE));
            }
        }
        return image;
    }
}
