package dev.fabmods.crops.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.crop.Crop;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import org.joml.Vector3f;

/**
 * Gives the seed item a different look for each crop. A crop uses the texture {@code
 * assets/<namespace>/textures/item/seed/<name>.png} if a resource pack has one. Otherwise its icon is drawn on the seed
 * bag, so that every crop can be told apart without a texture.
 */
public class SeedModel extends BakedModelWrapper<BakedModel> {
    private static final float ICON_SIZE = 0.6F;
    /** Makes a flat icon a little thicker than the bag, so that it shows on both sides. */
    private static final float ICON_DEPTH = 1.2F;

    private record Look(ResourceLocation crop, Optional<Item> icon) {}

    private final ItemOverrides overrides = new ItemOverrides() {
        private final Map<Look, BakedModel> models = new HashMap<>();

        @Override
        public BakedModel resolve(
                BakedModel model,
                ItemStack stack,
                @Nullable ClientLevel level,
                @Nullable LivingEntity entity,
                int seed) {
            ResourceKey<Crop> crop = stack.get(ModContent.CROP);
            return crop == null
                    ? originalModel
                    : models.computeIfAbsent(new Look(crop.location(), icon(crop)), SeedModel.this::createModel);
        }
    };

    public SeedModel(BakedModel bag) {
        super(bag);
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    private static Optional<Item> icon(ResourceKey<Crop> crop) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null
                ? Optional.empty()
                : level.registryAccess()
                        .lookupOrThrow(Crop.REGISTRY)
                        .get(crop)
                        .map(Holder::value)
                        .flatMap(Crop::iconItem);
    }

    private BakedModel createModel(Look look) {
        TextureAtlasSprite texture = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(look.crop.withPrefix("item/seed/"));
        if (!texture.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            return new Flat(originalModel, UnbakedGeometryHelper.bakeElements(
                    UnbakedGeometryHelper.createUnbakedItemElements(0, texture),
                    material -> texture,
                    BlockModelRotation.X0_Y0));
        }
        if (look.icon.isEmpty()) {
            return originalModel;
        }
        List<BakedQuad> quads = new ArrayList<>(allQuads(originalModel));
        quads.addAll(iconQuads(look.icon.get()));
        return new Flat(originalModel, quads);
    }

    private static List<BakedQuad> iconQuads(Item icon) {
        BakedModel model = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(new ItemStack(icon));
        // A block fills the whole depth, so it must become flat to look like a picture on the bag.
        float depth = model.isGui3d() ? ICON_DEPTH / 16 : ICON_DEPTH;
        Vector3f scale = new Vector3f(ICON_SIZE, ICON_SIZE, depth);
        // Scale around the middle of the bag, which is a little below the middle of the item.
        Vector3f offset = new Vector3f(0.5F, 0.4F, 0.5F).sub(new Vector3f(0.5F).mul(scale));
        return QuadTransformers.applying(new Transformation(offset, null, scale, null)).process(allQuads(model));
    }

    private static List<BakedQuad> allQuads(BakedModel model) {
        RandomSource random = RandomSource.create(42);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random));
        for (Direction side : Direction.values()) {
            quads.addAll(model.getQuads(null, side, random));
        }
        return quads;
    }

    /** Draws the given quads and takes everything else, such as how it is held, from the seed bag. */
    private static class Flat extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> quads;

        Flat(BakedModel bag, List<BakedQuad> quads) {
            super(bag);
            this.quads = List.copyOf(quads);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            return side == null ? quads : List.of();
        }

        // The wrapper returns the bag from the next two methods, so the bag would be drawn instead of this model.

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
            super.applyTransform(context, poseStack, leftHand);
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return List.of(this);
        }
    }
}
