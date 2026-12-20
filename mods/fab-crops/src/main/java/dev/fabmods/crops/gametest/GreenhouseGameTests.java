package dev.fabmods.crops.gametest;

import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import dev.fabmods.core.multiblock.MachineNamespaces;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import dev.fabmods.crops.greenhouse.GreenhouseService;
import dev.fabmods.crops.greenhouse.ManagedGreenhouse;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class GreenhouseGameTests {
    private static final BlockPos STICKS = new BlockPos(1, 2, 1);
    private static final int TICKS = 100;

    @GameTest(template = "gametest_empty")
    public static void theMachineIsRegisteredWithFabCoresScreen(GameTestHelper helper) {
        helper.assertTrue(MBDRegistries.MACHINE_DEFINITIONS.containKey(ManagedGreenhouse.ID),
                "The Managed Greenhouse must be registered from Fab Crops' jar");
        helper.assertTrue(MachineNamespaces.covers(ManagedGreenhouse.ID),
                "Fab Core's machine screen and hatches must cover fabcrops machines");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void itFillsSticksBelowTheThreshold(GameTestHelper helper) {
        CropSticksBlockEntity dry = sticks(helper, STICKS);
        CropSticksBlockEntity half = sticks(helper, STICKS.east());
        half.improveSoil(new SoilAdditive(60, 60));
        FakeSupply supply = new FakeSupply(1_000_000, 10_000);
        supply.items.put(Items.BONE_MEAL, 64);

        GreenhouseService.Result result = serve(helper, List.of(dry, half), supply, false);

        helper.assertTrue(result.powered() && result.cropSticks() == 2, "It must serve both sticks: " + result);
        helper.assertValueEqual(dry.soil().moisture(), 100F, "Moisture of dry sticks");
        helper.assertValueEqual(supply.water, 10_000 - 1000, "Water used: 10 mB per point");
        // 0 + 25 + 25 + 25 = 75; a fourth bone meal would not fit whole (75 + 25 = 100 fits, so it is 100).
        helper.assertValueEqual(dry.soil().nutrients(), 100F, "Nutrients of empty sticks");
        helper.assertValueEqual(half.soil().moisture(), 60F, "Sticks at or above 50 are left alone");
        helper.assertValueEqual(half.soil().nutrients(), 60F, "Sticks at or above 50 are left alone");
        helper.assertValueEqual(supply.items.get(Items.BONE_MEAL), 60, "Bone meal used");
        helper.assertTrue(dry.isManaged(), "Served sticks show as managed");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fertilizerIsUsedOnlyIfItFitsWhole(GameTestHelper helper) {
        CropSticksBlockEntity sticks = sticks(helper, STICKS);
        sticks.improveSoil(new SoilAdditive(100, 40));
        FakeSupply supply = new FakeSupply(1_000_000, 0);
        supply.items.put(Items.BONE_MEAL, 64);

        serve(helper, List.of(sticks), supply, false);

        // 40 + 25 + 25 = 90; another 25 would not fit into 100.
        helper.assertValueEqual(sticks.soil().nutrients(), 90F, "Nutrients");
        helper.assertValueEqual(supply.items.get(Items.BONE_MEAL), 62, "Bone meal used");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void weedsAreRemovedIntoTheOutput(GameTestHelper helper) {
        CropSticksBlockEntity weedy = sticks(helper, STICKS);
        while (!weedy.hasWeeds()) {
            weedy.attackByWeeds(helper.getLevel().random);
        }
        weedy.growWeeds(1_000_000);
        CropSticksBlockEntity infested = plant(helper, STICKS.east());
        while (!infested.isInfested()) {
            infested.attackByWeeds(helper.getLevel().random);
        }
        FakeSupply supply = new FakeSupply(1_000_000, 0);

        serve(helper, List.of(weedy, infested), supply, false);

        helper.assertFalse(weedy.hasWeeds(), "Weeds must be removed");
        helper.assertFalse(infested.isInfested(), "Infested plants must be cleaned");
        helper.assertTrue(infested.hasPlant(), "The plant stays");
        helper.assertTrue(supply.output.stream().anyMatch(s -> s.is(ModContent.PLANT_FIBER.get())),
                "Plant Fiber must go into the output: " + supply.output);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void allowedWeedsStay(GameTestHelper helper) {
        CropSticksBlockEntity weedy = sticks(helper, STICKS);
        while (!weedy.hasWeeds()) {
            weedy.attackByWeeds(helper.getLevel().random);
        }
        CropSticksBlockEntity infested = plant(helper, STICKS.east());
        while (!infested.isInfested()) {
            infested.attackByWeeds(helper.getLevel().random);
        }
        FakeSupply supply = new FakeSupply(1_000_000, 0);

        serve(helper, List.of(weedy, infested), supply, true);

        helper.assertTrue(weedy.hasWeeds(), "Allowed weeds must stay");
        helper.assertTrue(infested.isInfested(), "Allowed infestation must stay");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void weedsStayIfTheOutputIsFull(GameTestHelper helper) {
        CropSticksBlockEntity weedy = sticks(helper, STICKS);
        while (!weedy.hasWeeds()) {
            weedy.attackByWeeds(helper.getLevel().random);
        }
        weedy.growWeeds(1_000_000);
        FakeSupply supply = new FakeSupply(1_000_000, 0);
        supply.outputFull = true;

        serve(helper, List.of(weedy), supply, false);

        helper.assertTrue(weedy.hasWeeds(), "Weeds whose fiber has no room must stay");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void itHarvestsOnlyWhenSwitchedOn(GameTestHelper helper) {
        CropSticksBlockEntity ripe = ripe(helper, STICKS);
        FakeSupply supply = new FakeSupply(1_000_000, 0);

        serve(helper, List.of(ripe), supply, false, false);
        helper.assertTrue(ripe.isRipe() && supply.output.isEmpty(), "Without the switch it must not harvest");

        serve(helper, List.of(ripe), supply, false, true);
        helper.assertTrue(ripe.hasPlant() && !ripe.isRipe(), "The plant stays and starts again");
        helper.assertTrue(supply.output.stream().anyMatch(s -> s.is(Items.POTATO)),
                "The harvest must go into the output: " + supply.output);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void aFullOutputStopsTheHarvest(GameTestHelper helper) {
        CropSticksBlockEntity first = ripe(helper, STICKS);
        CropSticksBlockEntity second = ripe(helper, STICKS.east());
        FakeSupply supply = new FakeSupply(1_000_000, 0);
        supply.outputFull = true;

        serve(helper, List.of(first, second), supply, false, true);

        helper.assertTrue(first.isRipe() && second.isRipe(), "With a full output nothing is harvested");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void withoutEnoughEnergyItDoesNothing(GameTestHelper helper) {
        CropSticksBlockEntity sticks = sticks(helper, STICKS);
        Settings.Greenhouse config = Settings.get(helper.getLevel().registryAccess()).greenhouse();
        int needed = config.energyUse(1) * TICKS;
        helper.assertValueEqual(needed, (20 + 2) * TICKS, "Energy for one crop sticks");
        FakeSupply supply = new FakeSupply(needed - 1, 10_000);

        GreenhouseService.Result result = serve(helper, List.of(sticks), supply, false);

        helper.assertFalse(result.powered(), "It must not run without enough energy");
        helper.assertValueEqual(supply.energy, needed - 1, "No energy is taken");
        helper.assertValueEqual(sticks.soil().moisture(), 0F, "Nothing is watered");
        helper.assertFalse(sticks.isManaged(), "Unpowered, it manages nothing");
        helper.succeed();
    }

    private static GreenhouseService.Result serve(
            GameTestHelper helper, List<CropSticksBlockEntity> sticks, FakeSupply supply, boolean allowWeeds) {
        return serve(helper, sticks, supply, allowWeeds, false);
    }

    private static GreenhouseService.Result serve(GameTestHelper helper, List<CropSticksBlockEntity> sticks,
                                                  FakeSupply supply, boolean allowWeeds, boolean harvest) {
        return GreenhouseService.serve(helper.getLevel(), sticks, supply, allowWeeds, harvest, TICKS);
    }

    private static final class FakeSupply implements GreenhouseService.Supply {
        int energy;
        int water;
        boolean outputFull;
        final Map<Item, Integer> items = new HashMap<>();
        final List<ItemStack> output = new ArrayList<>();

        FakeSupply(int energy, int water) {
            this.energy = energy;
            this.water = water;
        }

        @Override
        public boolean takeEnergy(int amount) {
            if (amount > energy) {
                return false;
            }
            energy -= amount;
            return true;
        }

        @Override
        public int drainWater(int amount) {
            int drained = Math.min(amount, water);
            water -= drained;
            return drained;
        }

        @Override
        public boolean takeItem(Item item) {
            int count = items.getOrDefault(item, 0);
            if (count == 0) {
                return false;
            }
            items.put(item, count - 1);
            return true;
        }

        @Override
        public boolean output(List<ItemStack> stacks) {
            if (outputFull && !stacks.isEmpty()) {
                return false;
            }
            output.addAll(stacks);
            return true;
        }
    }

    private static CropSticksBlockEntity sticks(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(pos, ModContent.CROP_STICKS.get().defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static CropSticksBlockEntity ripe(GameTestHelper helper, BlockPos pos) {
        CropSticksBlockEntity sticks = plant(helper, pos);
        sticks.plant(helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY)
                .getOrThrow(ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato"))), sticks.genome().orElseThrow(), 1);
        return sticks;
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, BlockPos pos) {
        CropSticksBlockEntity sticks = sticks(helper, pos);
        sticks.plant(helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY)
                        .getOrThrow(ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato"))),
                new Genome(AllelePair.purebred(1), AllelePair.purebred(1), AllelePair.purebred(1),
                        AllelePair.purebred(1), AllelePair.purebred(Climate.TEMPERATE), AllelePair.purebred(Trait.NONE)));
        return sticks;
    }

    /**
     * Builds the smallest greenhouse (3 rows) with its controller facing east and checks that it forms. Needs Create for
     * the Metal Girders; without Create the test passes without checking.
     */
    @GameTest(template = "gametest_empty", batch = "greenhouse_structure", timeoutTicks = 200)
    public static void theSmallestGreenhouseForms(GameTestHelper helper) {
        if (!net.neoforged.fml.ModList.get().isLoaded("create")) {
            helper.succeed();
            return;
        }
        var level = helper.getLevel();
        var blocks = net.minecraft.core.registries.BuiltInRegistries.BLOCK;
        var casing = blocks.get(net.minecraft.resources.ResourceLocation.parse("fabcore:aluminium_casing")).defaultBlockState();
        var girder = blocks.get(net.minecraft.resources.ResourceLocation.parse("create:metal_girder")).defaultBlockState();
        var bricks = Blocks.STONE_BRICKS.defaultBlockState();
        var glass = Blocks.GLASS.defaultBlockState();
        BlockPos controller = helper.absolutePos(new BlockPos(5, 1, 5));
        for (int depth = 0; depth <= 4; depth++) {
            boolean wall = depth == 0 || depth == 4;
            for (int width = -4; width <= 4; width++) {
                boolean edge = Math.abs(width) == 4;
                for (int height = 0; height <= 4; height++) {
                    net.minecraft.world.level.block.state.BlockState state;
                    if (height == 0) {
                        state = wall ? casing : edge ? bricks : Blocks.FARMLAND.defaultBlockState();
                    } else if (height == 4) {
                        state = wall || edge ? bricks : glass;
                    } else {
                        state = wall && edge ? girder : Blocks.AIR.defaultBlockState();
                    }
                    level.setBlockAndUpdate(controller.offset(-depth, height, width), state);
                }
            }
        }
        var definition = MBDRegistries.MACHINE_DEFINITIONS.get(ManagedGreenhouse.ID);
        var property = definition.blockProperties().rotationState().property.orElseThrow();
        level.setBlockAndUpdate(controller, definition.block().defaultBlockState()
                .setValue(property, net.minecraft.core.Direction.EAST));
        var machine = (com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine) com.lowdragmc.mbd2.api.machine.IMachine
                .ofMachine(level, controller).orElseThrow();
        boolean formed = machine.getPattern().checkPatternAt(machine.getMultiblockState(), false);
        var error = machine.getMultiblockState().error;
        helper.assertTrue(formed, "The greenhouse does not form: " + (error == null ? null : error.getErrorInfo())
                + " at " + machine.getMultiblockState().getPos());
        // In game the structure forms by itself, from MBD2's own check on a snapshot of the blocks. MBD2 21.1.3 takes
        // into that snapshot only the cells of a repeated aisle's maximum length whose predicate is not "any"; so the open
        // cells also allow air (not "any" alone), or a greenhouse shorter than 10 rows would never form.
        helper.runAfterDelay(100, () -> {
            var later = (com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine) com.lowdragmc.mbd2.api.machine.IMachine
                    .ofMachine(level, controller).orElseThrow();
            var e = later.getMultiblockState().error;
            var errorPos = later.getMultiblockState().getPos();
            String atError = errorPos == null ? "-" : level.getBlockState(errorPos) + " rel " + errorPos.subtract(controller);
            boolean again = later.getPattern().checkPatternAt(later.getMultiblockState(), false);
            helper.assertTrue(later.isFormed(), "The greenhouse did not form by itself: " + (e == null ? null : e.getErrorInfo())
                    + " block there: " + atError + "; sync check now: " + again + " facing " + later.getFrontFacing());
            helper.succeed();
        });
    }
}
