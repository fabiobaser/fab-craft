package dev.fabmods.ores.gametest;

import com.mojang.serialization.Lifecycle;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.Layer;
import dev.fabmods.ores.vein.OreTypes;
import dev.fabmods.ores.vein.PlacedVein;
import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinConfiguration;
import dev.fabmods.ores.vein.VeinFeature;
import dev.fabmods.ores.vein.VeinGrid;
import dev.fabmods.ores.vein.VeinSample;
import dev.fabmods.ores.vein.VeinSearch;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Shape, place and choice of the veins, with layers and veins made here: the mod itself has no veins. */
@GameTestHolder(FabOres.MOD_ID)
@PrefixGameTestTemplate(false)
public class VeinGameTests {
    private final MappedRegistry<Layer> layers = new MappedRegistry<>(Layer.REGISTRY, Lifecycle.stable());
    private final MappedRegistry<Vein> veins = new MappedRegistry<>(Vein.REGISTRY, Lifecycle.stable());

    @GameTest(template = "gametest_empty")
    public static void chunksMakeTheSameVeinAsTheWhole(GameTestHelper helper) {
        PlacedVein vein = new VeinGameTests().placed(new BlockPos(-20, 0, 35), 48, 17);
        Map<BlockPos, Block> whole = blocks(vein, vein.box());
        Map<BlockPos, Block> parts = new HashMap<>();
        BoundingBox box = vein.box();
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                parts.putAll(blocks(vein, new BoundingBox(x << 4, -64, z << 4, (x << 4) + 15, 319, (z << 4) + 15)));
            }
        }
        helper.assertTrue(whole.size() > 1000, "Only " + whole.size() + " blocks");
        helper.assertTrue(whole.equals(parts), "Whole: " + whole.size() + " blocks, by chunk: " + parts.size());
        // The box may cut nothing off
        helper.assertTrue(whole.equals(blocks(vein, box.inflatedBy(40))), "Blocks outside of the vein's box");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theOresHaveTheirPlaces(GameTestHelper helper) {
        PlacedVein vein = new VeinGameTests().placed(BlockPos.ZERO, 48, 17);
        Map<BlockPos, Block> blocks = blocks(vein, vein.box());
        int bottom = vein.middle().getY() - 8;
        int lowest = blocks.keySet().stream().mapToInt(BlockPos::getY).min().orElseThrow();
        int highest = blocks.keySet().stream().mapToInt(BlockPos::getY).max().orElseThrow();
        helper.assertTrue(lowest == bottom && highest == bottom + 16, "17 blocks high, but from " + lowest + " to " + highest);
        long iron = blocks.entrySet().stream().filter(e -> e.getValue() == Blocks.IRON_ORE && e.getKey().getY() > bottom + 5).count();
        helper.assertTrue(iron == 0, "Second ore in the upper part: " + iron);
        long copper = blocks.entrySet().stream().filter(e -> e.getValue() == Blocks.COPPER_ORE && e.getKey().getY() < bottom + 5).count();
        helper.assertTrue(copper == 0, "Main ore in the lower part: " + copper);
        helper.assertTrue(blocks.containsValue(Blocks.COAL_ORE) && blocks.containsValue(Blocks.GOLD_ORE), "An ore is missing");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void onlyTheRockOfTheLayerIsReplaced(GameTestHelper helper) {
        VeinGameTests registries = new VeinGameTests();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        PlacedVein vein = registries.placed(pos, 3, 3);
        BoundingBox box = vein.box();
        try {
            BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()).forEach(block ->
                    helper.getLevel().setBlockAndUpdate(block, (block.getX() == pos.getX() ? Blocks.DIRT : Blocks.STONE).defaultBlockState()));
            int placed = VeinFeature.place(helper.getLevel(), vein, box, registries.layer(0).value().replace());
            long ores = BlockPos.betweenClosedStream(box).filter(block -> !helper.getLevel().getBlockState(block).is(Blocks.STONE)
                    && !helper.getLevel().getBlockState(block).is(Blocks.DIRT)).count();
            helper.assertTrue(placed > 0 && placed == ores, "Placed " + placed + ", but " + ores + " are there");
            long dirt = BlockPos.betweenClosedStream(box).filter(block -> block.getX() == pos.getX()
                    && !helper.getLevel().getBlockState(block).is(Blocks.DIRT)).count();
            helper.assertTrue(dirt == 0, "Replaced dirt: " + dirt);
        } finally {
            BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
                    .forEach(block -> helper.getLevel().setBlockAndUpdate(block, Blocks.AIR.defaultBlockState()));
        }
        helper.succeed();
    }

    /** Voxy SeedGen runs the features in such a proxy, to draw land that does not exist. */
    @GameTest(template = "gametest_empty")
    public static void aStandInForTheLevelListsNoVeins(GameTestHelper helper) {
        var standIn = (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(), new Class<?>[]{WorldGenLevel.class},
                (proxy, method, args) -> method.invoke(helper.getLevel(), args));
        helper.assertTrue(VeinFeature.generates(helper.getLevel()), "The level itself generates");
        helper.assertFalse(VeinFeature.generates(standIn), "A stand-in does not generate");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theGridPicksByWeight(GameTestHelper helper) {
        VeinGameTests registries = new VeinGameTests();
        Holder.Reference<Layer> layer = registries.layer(20);
        var common = registries.vein("common", layer, 60, 40, 15);
        var rare = registries.vein("rare", layer, 20, 20, 15);
        VeinGrid grid = new VeinGrid(helper.getLevel(), layer, List.of(common, rare));
        int cells = 0;
        int[] counts = new int[3];
        for (int x = -30; x < 30; x++) {
            for (int z = -30; z < 30; z++) {
                PlacedVein vein = grid.vein(x, z);
                cells++;
                counts[vein == null ? 2 : vein.vein() == common ? 0 : 1]++;
                if (vein != null) {
                    int dx = vein.middle().getX() - (80 * x + 40);
                    int dz = vein.middle().getZ() - (80 * z + 40);
                    helper.assertTrue(Math.abs(dx) <= 12 && Math.abs(dz) <= 12, "Cell " + x + ", " + z + " is off by " + dx + ", " + dz);
                    helper.assertTrue(grid.vein(x, z).box().equals(vein.box()), "Another vein the second time");
                }
            }
        }
        helper.assertTrue(Math.abs(counts[0] - 0.6 * cells) < 0.05 * cells && Math.abs(counts[1] - 0.2 * cells) < 0.05 * cells,
                "60 to 20 to 20 empty, but " + List.of(counts[0], counts[1], counts[2]));
        helper.succeed();
    }

    /** A vein in a cell far away may still reach into a chunk. */
    @GameTest(template = "gametest_empty")
    public static void noVeinIsMissedAtTheRim(GameTestHelper helper) {
        VeinGameTests registries = new VeinGameTests();
        Holder.Reference<Layer> layer = registries.layer(0);
        VeinGrid grid = new VeinGrid(helper.getLevel(), layer, List.of(registries.vein("huge", layer, 1, 200, 15)));
        PlacedVein vein = grid.vein(0, 0);
        BoundingBox box = vein.box();
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            BoundingBox chunk = new BoundingBox(x << 4, -64, box.minZ(), (x << 4) + 15, 319, box.minZ() + 15);
            helper.assertTrue(grid.touching(chunk).stream().anyMatch(other -> other.middle().equals(vein.middle())),
                    "The vein at " + vein.middle() + " is missing in " + chunk);
        }
        helper.succeed();
    }

    private PlacedVein placed(BlockPos middle, int diameter, int thickness) {
        Vein values = values(layer(0), 1, diameter, thickness, middle.getY());
        var vein = veins.register(ResourceKey.create(Vein.REGISTRY, FabOres.id("test")), values, RegistrationInfo.BUILT_IN);
        return new PlacedVein(vein, middle.getX(), middle.getZ(), RandomSource.create(42));
    }

    private Holder.Reference<Layer> layer(int emptyWeight) {
        var key = ResourceKey.create(Layer.REGISTRY, FabOres.id("test"));
        return layers.getHolder(key).orElseGet(() -> layers.register(key, new Layer(Level.OVERWORLD,
                HolderSet.direct(Blocks.STONE.builtInRegistryHolder()), 5, 12, emptyWeight), RegistrationInfo.BUILT_IN));
    }

    private Holder.Reference<Vein> vein(String name, Holder<Layer> layer, int weight, int diameter, int thickness) {
        return veins.register(ResourceKey.create(Vein.REGISTRY, FabOres.id(name)), values(layer, weight, diameter, thickness, 0),
                RegistrationInfo.BUILT_IN);
    }

    private static Vein values(Holder<Layer> layer, int weight, int diameter, int thickness, int y) {
        return new Vein(layer, weight, List.of(), new Vein.Range(y, y), new Vein.Range(diameter, diameter), thickness, 0.5F,
                new Vein.Ores(Blocks.COPPER_ORE, Optional.of(Blocks.IRON_ORE), Optional.of(Blocks.COAL_ORE), Optional.of(Blocks.GOLD_ORE),
                        0.35F, 0.25F, 0.03F), 0xFFFFFF);
    }

    @GameTest(template = "gametest_empty")
    public static void theOutlineIsTheRimOfTheVein(GameTestHelper helper) {
        var vein = new VeinGameTests().placed(BlockPos.ZERO, 40, 9);
        for (BlockPos point : vein.shape().outline(BlockPos.ZERO)) {
            int x = Math.round(point.getX() * 0.9F);
            int z = Math.round(point.getZ() * 0.9F);
            helper.assertTrue(hasOre(vein, x - 2, z - 2, x + 2, z + 2), "No ore inside the outline at " + x + ", " + z);
            x = Math.round(point.getX() * 1.2F);
            z = Math.round(point.getZ() * 1.2F);
            helper.assertFalse(hasOre(vein, x, z, x, z), "Ore outside the outline at " + x + ", " + z);
        }
        helper.succeed();
    }

    private static boolean hasOre(PlacedVein vein, int minX, int minZ, int maxX, int maxZ) {
        return !blocks(vein, new BoundingBox(minX, -64, minZ, maxX, 320, maxZ)).isEmpty();
    }

    @GameTest(template = "gametest_empty")
    public static void aSampleHasTheSharesOfTheOres(GameTestHelper helper) {
        var sample = VeinSample.of(new VeinGameTests().placed(BlockPos.ZERO, 40, 15).vein());
        var ores = List.copyOf(sample.shares().keySet());
        helper.assertTrue(ores.equals(List.of(Blocks.COPPER_ORE, Blocks.IRON_ORE, Blocks.COAL_ORE, Blocks.GOLD_ORE)), "Largest first: " + ores);
        double sum = sample.shares().values().stream().mapToDouble(share -> share).sum();
        helper.assertTrue(Math.abs(sum - 1) < 1e-6, "The shares add up to " + sum);
        double rare = sample.shares().get(Blocks.GOLD_ORE);
        helper.assertTrue(rare > 0.02 && rare < 0.04, "The rare ore should be 3%, not " + rare);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theSameOreInTwoRocksIsOne(GameTestHelper helper) {
        helper.assertTrue(OreTypes.same(Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE), "Two copper ores");
        helper.assertFalse(OreTypes.same(Blocks.COPPER_ORE, Blocks.IRON_ORE), "Copper is iron");
        VeinGameTests registries = new VeinGameTests();
        var layer = registries.layer(0);
        var copper = registries.vein("copper", layer, 1, 30, 15);
        var gold = registries.veins.register(ResourceKey.create(Vein.REGISTRY, FabOres.id("gold")), new Vein(layer, 1, List.of(),
                new Vein.Range(0, 0), new Vein.Range(30, 30), 15, 0.5F, new Vein.Ores(Blocks.DEEPSLATE_GOLD_ORE, Optional.empty(),
                Optional.empty(), Optional.of(Blocks.DEEPSLATE_COPPER_ORE), 0.35F, 0.25F, 0.03F), 0xFFFFFF), RegistrationInfo.BUILT_IN);
        var ores = OreTypes.of(List.of(copper, gold));
        helper.assertTrue(ores.equals(List.of(Blocks.COPPER_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.IRON_ORE, Blocks.COAL_ORE)), "Ores: " + ores);
        // Gold is in the copper vein too, and copper in the gold vein, but only as single blocks.
        helper.assertTrue(OreTypes.richIn(Blocks.GOLD_ORE, List.of(copper, gold), 0.25).equals(Set.of(gold.key().location())), "Gold");
        helper.assertTrue(OreTypes.richIn(Blocks.COPPER_ORE, List.of(copper, gold), 0.25).equals(Set.of(copper.key().location())), "Copper");
        helper.assertTrue(OreTypes.richIn(Blocks.COPPER_ORE, List.of(copper, gold), 0).size() == 2, "Copper anywhere");
        helper.assertTrue(OreTypes.richIn(Blocks.EMERALD_ORE, List.of(copper, gold), 0.25).isEmpty(), "Emerald");
        var mined = OreTypes.mined(Stream.of(copper.value(), gold.value()));
        helper.assertTrue(mined.containsAll(List.of(Items.COPPER_ORE, Items.DEEPSLATE_GOLD_ORE, Items.RAW_COPPER, Items.RAW_GOLD)), "Mined: " + mined);
        helper.assertFalse(mined.contains(Items.DIAMOND) || mined.contains(Items.COPPER_INGOT), "Not mined: " + mined);
        Set<Block> listed = VeinConfiguration.ores(Stream.of(copper.value(), gold.value()))
                .map(feature -> (OreConfiguration) feature.config())
                .flatMap(config -> config.targetStates.stream().map(ore -> ore.state.getBlock())).collect(Collectors.toSet());
        helper.assertTrue(listed.contains(Blocks.COPPER_ORE) && listed.stream().allMatch(ore -> mined.contains(ore.asItem())), "Listed: " + listed);
        helper.succeed();
    }

    /** The test world is flat, with rock only at its very bottom. */
    @GameTest(template = "gametest_empty", timeoutTicks = 400)
    public static void theSearchKnowsLandThatDoesNotExist(GameTestHelper helper) {
        var level = helper.getLevel();
        VeinGameTests registries = new VeinGameTests();
        var layer = registries.layer(0);
        int bottom = level.getMinBuildHeight();
        var inRock = registries.veins.register(ResourceKey.create(Vein.REGISTRY, FabOres.id("rock")), values(layer, 1, 20, 9, bottom), RegistrationInfo.BUILT_IN);
        var inAir = registries.veins.register(ResourceKey.create(Vein.REGISTRY, FabOres.id("air")), values(layer, 1, 20, 9, 200), RegistrationInfo.BUILT_IN);
        List<VeinGrid> grids = List.of(new VeinGrid(level, layer, List.of(inAir, inRock)));
        ChunkPos middle = new ChunkPos(40_000, 40_000);
        var expected = grids.getFirst().around(middle, 16).stream().filter(vein -> vein.vein() == inRock).map(PlacedVein::middle).toList();
        helper.assertTrue(expected.size() > 10, "Only " + expected.size() + " veins to find");
        // A chunk that is there but has no vein in the list: it is older than the veins.
        BlockPos old = expected.getFirst();
        level.getChunk(old);
        BlockPos listed = middle.getMiddleBlockPosition(7);
        GeneratedVeins.of(level).put(new GeneratedVeins.Entry(FabOres.id("rock"), listed, Optional.empty()));
        GeneratedVeins.of(level).put(new GeneratedVeins.Entry(FabOres.id("other"), listed.above(), Optional.empty()));

        var search = VeinSearch.find(level, grids, middle, 16, Set.of(FabOres.id("rock"), FabOres.id("air")));
        helper.succeedWhen(() -> {
            helper.assertTrue(search.isDone(), "The search did not end");
            Set<BlockPos> found = search.join().stream().map(GeneratedVeins.Entry::middle).collect(Collectors.toSet());
            Set<BlockPos> right = new HashSet<>(expected);
            right.remove(old);
            right.add(listed);
            helper.assertTrue(found.equals(right), "Found " + found.size() + " veins instead of " + right.size());
        });
    }

    private static Map<BlockPos, Block> blocks(PlacedVein vein, BoundingBox area) {
        Map<BlockPos, Block> blocks = new HashMap<>();
        vein.forEachOre(area, (pos, ore) -> blocks.put(pos.immutable(), ore));
        return blocks;
    }
}
