package dev.fabmods.ores.compat.journeymap;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import journeymap.api.v2.client.model.MapImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The marks of the veins: the texture of the main ore's block with a dark rim. JourneyMap takes images, not items. */
class VeinIcons {
    private static final int SIZE = 16;
    private static final int RIM = 1;
    static final int FULL_SIZE = SIZE + 2 * RIM;
    private static final int RIM_COLOR = 0xFF101010;

    private final Map<ResourceLocation, NativeImage> images = new HashMap<>();

    /** @param size its side on the map */
    MapImage of(ResourceLocation vein, int size) {
        // A vein that left the data packs gets iron ore.
        var image = images.computeIfAbsent(vein, id -> draw(JourneyMapVeins.type(id).map(type -> type.ores().main()).orElse(Blocks.IRON_ORE)));
        return new MapImage(image).setDisplayWidth(size).setDisplayHeight(size).centerAnchors();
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
