package dev.fabmods.core.multiblock.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The model of a formed {@link ConnectedCasingBlock}: a cube whose faces are made of four quarters. Each quarter takes
 * its pixels from one of five textures, chosen by the two neighbours on that corner's sides and the one diagonal to
 * it, on the same face plane:
 *
 * <ul>
 *   <li>{@code 0}: neither side connects: the frame on both sides (the block's own texture)</li>
 *   <li>{@code h}: the left or right neighbour connects: the frame at the top and bottom only</li>
 *   <li>{@code v}: the neighbour above or below connects: the frame at the left and right only</li>
 *   <li>{@code i}: both sides connect, the diagonal does not: an inner corner</li>
 *   <li>{@code c}: all three connect: no frame</li>
 * </ul>
 *
 * <p>Model JSON: {@code {"loader": "fabcore:connected_casing", "textures": {"particle": ..., "0": ..., "h": ...,
 * "v": ..., "i": ..., "c": ...}}}. The textures are drawn by {@code stage4_7_materials.py}.
 */
public final class ConnectedCasingModel implements IDynamicBakedModel {
    static final String[] VARIANTS = {"0", "h", "v", "i", "c"};
    private static final int OUTER = 0;
    private static final int H = 1;
    private static final int V = 2;
    private static final int INNER = 3;
    private static final int INSIDE = 4;
    private static final Direction[] FACES = Direction.values();
    private static final ModelProperty<byte[]> CONNECTIONS = new ModelProperty<>();
    private static final byte[] UNCONNECTED = new byte[FACES.length * 4];

    /** Quads by face, quarter (top left, top right, bottom left, bottom right) and variant. */
    private final BakedQuad[][][] quads;
    private final TextureAtlasSprite particle;

    private ConnectedCasingModel(BakedQuad[][][] quads, TextureAtlasSprite particle) {
        this.quads = quads;
        this.particle = particle;
    }

    /** The direction to the right on a face's texture, as vanilla maps a cube's faces. */
    static Direction right(Direction face) {
        return switch (face) {
            case NORTH -> Direction.WEST;
            case SOUTH, UP, DOWN -> Direction.EAST;
            case WEST -> Direction.SOUTH;
            case EAST -> Direction.NORTH;
        };
    }

    /** The direction downwards on a face's texture, as vanilla maps a cube's faces. */
    static Direction down(Direction face) {
        return switch (face) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            default -> Direction.DOWN;
        };
    }

    /** The variant of a quarter, from whether the side neighbours and the diagonal one connect. */
    static int variant(boolean horizontal, boolean vertical, boolean diagonal) {
        if (horizontal && vertical) {
            return diagonal ? INSIDE : INNER;
        }
        return horizontal ? H : vertical ? V : OUTER;
    }

    /** The variants of all quarters of a block: face index * 4 + quarter. */
    static byte[] connections(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        byte[] result = new byte[FACES.length * 4];
        for (Direction face : FACES) {
            Direction right = right(face);
            Direction down = down(face);
            for (int quarter = 0; quarter < 4; quarter++) {
                Direction side = (quarter & 1) == 0 ? right.getOpposite() : right;
                Direction upDown = (quarter & 2) == 0 ? down.getOpposite() : down;
                boolean h = ConnectedCasingBlock.connects(state, level.getBlockState(pos.relative(side)));
                boolean v = ConnectedCasingBlock.connects(state, level.getBlockState(pos.relative(upDown)));
                boolean d = ConnectedCasingBlock.connects(state, level.getBlockState(pos.relative(side).relative(upDown)));
                result[face.get3DDataValue() * 4 + quarter] = (byte) variant(h, v, d);
            }
        }
        return result;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return modelData.derive().with(CONNECTIONS, connections(level, pos, state)).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData data, @Nullable net.minecraft.client.renderer.RenderType renderType) {
        if (side == null) {
            return List.of();
        }
        byte[] connections = data.get(CONNECTIONS);
        if (connections == null) {
            connections = UNCONNECTED;
        }
        List<BakedQuad> result = new ArrayList<>(4);
        for (int quarter = 0; quarter < 4; quarter++) {
            result.add(quads[side.get3DDataValue()][quarter][connections[side.get3DDataValue() * 4 + quarter]]);
        }
        return result;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    /** One quarter of a face as a quad: its pixels {@code u0..u0+8, v0..v0+8} of the texture. */
    private static BakedQuad quarter(FaceBakery bakery, Direction face, int quarter, TextureAtlasSprite sprite) {
        float u0 = (quarter & 1) * 8;
        float v0 = (quarter & 2) * 4;
        float u1 = u0 + 8;
        float v1 = v0 + 8;
        // The part of the block's 0..16 cube that shows these pixels, inverting vanilla's mapping of a face's UV.
        float x0 = 0, x1 = 16, y0 = 0, y1 = 16, z0 = 0, z1 = 16;
        switch (face) {
            case NORTH -> { x0 = 16 - u1; x1 = 16 - u0; y0 = 16 - v1; y1 = 16 - v0; }
            case SOUTH -> { x0 = u0; x1 = u1; y0 = 16 - v1; y1 = 16 - v0; }
            case WEST -> { z0 = u0; z1 = u1; y0 = 16 - v1; y1 = 16 - v0; }
            case EAST -> { z0 = 16 - u1; z1 = 16 - u0; y0 = 16 - v1; y1 = 16 - v0; }
            case UP -> { x0 = u0; x1 = u1; z0 = v0; z1 = v1; }
            case DOWN -> { x0 = u0; x1 = u1; z0 = 16 - v1; z1 = 16 - v0; }
        }
        BlockElementFace element = new BlockElementFace(face, -1, "", new BlockFaceUV(new float[]{u0, v0, u1, v1}, 0));
        return bakery.bakeQuad(new Vector3f(x0, y0, z0), new Vector3f(x1, y1, z1), element, sprite, face,
                BlockModelRotation.X0_Y0, null, true);
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, ItemOverrides overrides) {
            TextureAtlasSprite[] sprites = new TextureAtlasSprite[VARIANTS.length];
            for (int i = 0; i < VARIANTS.length; i++) {
                sprites[i] = spriteGetter.apply(context.getMaterial(VARIANTS[i]));
            }
            FaceBakery bakery = new FaceBakery();
            BakedQuad[][][] quads = new BakedQuad[FACES.length][4][VARIANTS.length];
            for (Direction face : FACES) {
                for (int quarter = 0; quarter < 4; quarter++) {
                    for (int v = 0; v < VARIANTS.length; v++) {
                        quads[face.get3DDataValue()][quarter][v] = quarter(bakery, face, quarter, sprites[v]);
                    }
                }
            }
            return new ConnectedCasingModel(quads, spriteGetter.apply(context.getMaterial("particle")));
        }
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        @Override
        public Geometry read(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        }
    }
}
