package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.pattern.MultiblockWorldSavedData;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureFormedEvent;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.anchor.AnchorExtensions;
import dev.fabmods.core.anchor.AnchorSettings;
import dev.fabmods.core.anchor.AnchorState;
import dev.fabmods.core.anchor.FabricaEntity;
import dev.fabmods.core.anchor.OrbitalAnchor;
import dev.fabmods.core.anchor.SupplyCapsuleBlock;
import dev.fabmods.core.anchor.SupplyCapsuleBlockEntity;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import dev.fabmods.core.multiblock.MachineScreens;
import dev.fabmods.core.projector.MachineBuilder;
import dev.fabmods.core.projector.ProjectorShape;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Orbital Anchor is 21 x 21 x 19, so each test that builds it has its own batch and builds above the test area. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class OrbitalAnchorGameTests {
    private static final long MIN = 1024;

    private static BlockState block(String id) {
        return BuiltInRegistries.BLOCK.get(FabCore.id(id)).defaultBlockState();
    }

    /**
     * Builds the mast of iron bars. Without Create the shape has air there, which the pattern then takes too, so a mast
     * nobody placed would hide that the pattern does not take the bars.
     */
    private static void mast(ServerLevel level, BlockPos controller, net.minecraft.core.Direction front) {
        BlockPos foot = controller.below().relative(front.getOpposite(), 2);
        for (int y = 3; y <= 17; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    boolean leg = x != 0 && z != 0 && y <= 10;
                    boolean brace = (x == 0) != (z == 0) && (y == 6 || y == 10);
                    if (leg || brace || x == 0 && z == 0 && y >= 10) {
                        level.setBlock(foot.offset(x, y, z), Blocks.IRON_BARS.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    /** Builds the Anchor from its own shape, with a mast of iron bars. Returns the controller, formed. */
    private static MBDMultiblockMachine build(GameTestHelper helper, int up) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(0, up, 0));
        var definition = (MultiblockMachineDefinition) MBDRegistries.MACHINE_DEFINITIONS.get(OrbitalAnchor.ID);
        BlockInfo[][][] shape = definition.shapeInfoFactory().apply(definition)[0].getBlocks();
        BlockPos controller = null;
        for (int pass = 0; pass < 2; pass++) { // the controller last
            for (int x = 0; x < shape.length; x++) {
                for (int y = 0; y < shape[x].length; y++) {
                    for (int z = 0; z < shape[x][y].length; z++) {
                        BlockState state = shape[x][y][z] == null ? Blocks.AIR.defaultBlockState() : shape[x][y][z].getBlockState();
                        boolean isController = state.is(definition.block());
                        BlockPos pos = origin.offset(x, y, z);
                        if (isController) {
                            controller = pos;
                        }
                        if (isController == (pass == 1)) {
                            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        helper.assertTrue(controller != null, "The shape has no controller");
        mast(level, controller, net.minecraft.core.Direction.NORTH);
        // hatches in the core, left and right of the controller
        level.setBlockAndUpdate(controller.west(), block("energy_input_hatch"));
        level.setBlockAndUpdate(controller.east(), block("item_input_hatch"));
        var machine = (MBDMultiblockMachine) IMachine.ofMachine(level, controller).orElseThrow();
        helper.assertTrue(machine.checkPattern(), "The Orbital Anchor does not form: " + error(machine));
        machine.onStructureFormed();
        helper.assertTrue(machine.isFormed(), "The Orbital Anchor is not formed");
        return machine;
    }

    private static String error(MBDMultiblockMachine machine) {
        var error = machine.getMultiblockState().error;
        return error == null ? "no error" : error.getErrorInfo().getString();
    }

    private static ForgeEnergyCapabilityTrait energy(MBDMultiblockMachine machine) {
        var hatch = (MBDMachine) IMachine.ofMachine(machine.getLevel(), machine.getPos().west()).orElseThrow();
        return hatch.getAdditionalTraits().stream().filter(ForgeEnergyCapabilityTrait.class::isInstance)
                .map(ForgeEnergyCapabilityTrait.class::cast).findFirst().orElseThrow();
    }

    /** The real settings with other sums for the first phase, so a test does not need 50M FE. */
    private static AnchorSettings settings(long energy, long call) {
        AnchorSettings real = AnchorSettings.get();
        return new AnchorSettings(List.of(cheap(real.phases().getFirst(), energy, call)), real.interval(), real.buffer(), real.landing());
    }

    private static AnchorSettings.Phase cheap(AnchorSettings.Phase p, long energy, long call) {
        return new AnchorSettings.Phase(p.name(), p.deliveries(), energy, p.minPower(),
                p.capsule().map(c -> new AnchorSettings.Capsule(c.component(), c.loot(), call)), p.landing(), p.ship());
    }

    @GameTest(template = "gametest_empty")
    public static void theSettingsAreRead(GameTestHelper helper) {
        AnchorSettings settings = AnchorSettings.get();
        helper.assertTrue(settings != null, "data/fabcore/orbital_anchor/settings.json was not read");
        AnchorSettings.Phase signal = settings.phases().getFirst();
        helper.assertTrue(signal.capsule().orElseThrow().component().is(ModContent.POWER_REGULATOR.get()), "The first capsule holds " + signal.capsule().orElseThrow().component());
        helper.assertTrue(signal.minPower() == MIN && signal.energy() == 50_000_000, "Phase 1 needs " + signal);
        helper.assertValueEqual(settings.phases().stream().mapToLong(AnchorSettings.Phase::energy).sum(), 1_000_000_000_000L, "FE of all phases");
        helper.assertTrue(settings.phases().size() == AnchorExtensions.all().size() + 1 && settings.phases().getLast().ship(), "Phases and extensions do not match");
        helper.succeed();
    }

    /** It forms across chunk borders, and checking its 21 x 21 x 19 positions is quick. */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_form")
    public static void theAnchorForms(GameTestHelper helper) {
        MBDMultiblockMachine machine = build(helper, 40);
        int runs = 200;
        for (int i = 0; i < runs; i++) {
            machine.checkPattern(); // warm up
        }
        long start = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            helper.assertTrue(machine.checkPattern(), "The structure check fails when repeated");
        }
        double ms = (System.nanoTime() - start) / 1e6 / runs;
        FabCore.LOGGER.info("Orbital Anchor: one structure check takes {} ms, {} tracked positions", ms,
                machine.getMultiblockState().getCache().size());
        helper.assertTrue(ms < 25, "One structure check takes " + ms + " ms, more than half a tick");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(ui.getRootElement().hasClass("fab-orbital-anchor") && ui.getRootElement().select(".fab-anchor-bar").findAny().isPresent(),
                "The screen is not the Anchor's");
        helper.assertValueEqual((int) ui.getRootElement().select(".fab-anchor-delivery").count(), 9, "Items a phase can ask for");
        helper.succeed();
    }

    /** Parts, charge with its minimum, then a capsule at a distance, found by opening it; then a second one for energy. */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_phase", timeoutTicks = 2400)
    public static void aPhaseEndsWithACapsule(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MBDMultiblockMachine machine = build(helper, 40);
        AnchorSettings settings = settings(200_000, 100_000);
        AnchorSettings.Phase phase = settings.phases().getFirst();
        var storage = energy(machine).storage;

        OrbitalAnchor.step(level, machine, settings);
        helper.assertTrue(machine.getRecipeLogic().isWaiting() && AnchorState.of(machine).charge == 0, "It charges without parts");

        // one stack through the hatch, the rest out of the inventory, which keeps what is too much
        var hatch = level.getCapability(Capabilities.ItemHandler.BLOCK, machine.getPos().east(), null);
        helper.assertTrue(hatch != null, "The item hatch has no item handler");
        var first = phase.deliveries().getFirst();
        hatch.insertItem(0, new ItemStack(first.item(), first.count() + 5), false);
        OrbitalAnchor.step(level, machine, settings);
        helper.assertValueEqual(AnchorState.of(machine).delivered.values().stream().mapToInt(i -> i).sum(), first.count(), "Delivered through the hatch");
        helper.assertValueEqual(hatch.getStackInSlot(0).getCount(), 5, "Left in the hatch");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        phase.deliveries().forEach(d -> player.getInventory().add(new ItemStack(d.item(), d.count() + 1)));
        OrbitalAnchor.deliverFrom(machine, player);
        int kept = phase.deliveries().stream().mapToInt(d -> player.getInventory().countItem(d.item())).sum();
        helper.assertValueEqual(kept, first.count() + phase.deliveries().size(), "Kept in the inventory");

        // too little power: it waits and takes nothing
        storage.receiveEnergy((int) MIN * settings.interval() - 1, false);
        OrbitalAnchor.step(level, machine, settings);
        helper.assertTrue(machine.getRecipeLogic().isWaiting() && AnchorState.of(machine).charge == 0, "It charges below the minimum");
        // the buffer is full: it takes at least the minimum, and keeps the charge when the power fails
        storage.receiveEnergy((int) MIN * settings.buffer(), false);
        OrbitalAnchor.step(level, machine, settings);
        long charge = AnchorState.of(machine).charge;
        helper.assertTrue(machine.getRecipeLogic().isWorking() && charge >= MIN * settings.interval(), "It does not charge: " + charge);
        storage.extractEnergy(Integer.MAX_VALUE, false);
        OrbitalAnchor.step(level, machine, settings);
        helper.assertTrue(machine.getRecipeLogic().isWaiting() && AnchorState.of(machine).charge == charge, "The charge must stay without power");

        boolean[] called = {false, false};
        helper.onEachTick(() -> {
            if (machine.isInValid()) {
                return;
            }
            storage.receiveEnergy(10_000, false);
            OrbitalAnchor.step(level, machine, settings);
            AnchorState state = AnchorState.of(machine);
            if (state.phase == 1 && !called[1]) {
                helper.assertTrue(state.landing < 0 && state.capsules.isEmpty(), "A capsule comes down without a call");
                OrbitalAnchor.toggleCall(machine, 0);
                state = AnchorState.of(machine);
                helper.assertTrue(state.landing == 0 && state.calling < 0 && state.free.isEmpty(), "The first capsule is not free");
                called[1] = true;
            }
            if (state.phase == 1 && !called[0] && state.landing < 0 && state.capsules.size() == 1) {
                open(helper, state.capsules.getFirst(), machine.getPos(), phase.landing().orElseThrow(), ModContent.POWER_REGULATOR.get());
                OrbitalAnchor.step(level, machine, settings);
                helper.assertTrue(AnchorState.of(machine).capsules.isEmpty(), "An opened capsule is still listed");
                OrbitalAnchor.toggleCall(machine, 0);
                helper.assertTrue(AnchorState.of(machine).calling == 0, "The second capsule must be charged");
                called[0] = true;
            }
        });
        helper.succeedWhen(() -> {
            AnchorState state = AnchorState.of(machine);
            helper.assertTrue(called[0] && state.capsules.size() == 1 && state.landing < 0,
                    "No second capsule: phase " + state.phase + ", charge " + state.charge + ", landing " + state.landing + ", capsules " + state.capsules);
        });
    }

    /** A part the Anchor only has to see counts, but stays in the hatch or in the inventory. */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_kept", timeoutTicks = 200)
    public static void aPartToKeepIsNotTaken(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MBDMultiblockMachine machine = build(helper, 40);
        AnchorSettings real = AnchorSettings.get();
        AnchorSettings.Phase p = real.phases().getFirst();
        var beacon = net.minecraft.world.item.Items.BEACON;
        AnchorSettings settings = new AnchorSettings(List.of(new AnchorSettings.Phase(p.name(),
                List.of(new AnchorSettings.Delivery(List.of(beacon), 1, true)), p.energy(), p.minPower(), p.capsule(), p.landing(), p.ship())),
                real.interval(), real.buffer(), real.landing());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        OrbitalAnchor.deliverFrom(machine, player, settings);
        helper.assertTrue(AnchorState.of(machine).delivered.isEmpty(), "Delivered out of an empty inventory");
        player.getInventory().add(new ItemStack(beacon));
        OrbitalAnchor.deliverFrom(machine, player, settings);
        helper.assertValueEqual(AnchorState.of(machine).delivered.getOrDefault("minecraft:beacon", 0), 1, "Seen in the inventory");
        helper.assertValueEqual(player.getInventory().countItem(beacon), 1, "Left in the inventory");

        AnchorState state = AnchorState.of(machine);
        state.delivered.clear();
        state.save(machine);
        var hatch = level.getCapability(Capabilities.ItemHandler.BLOCK, machine.getPos().east(), null);
        helper.assertTrue(hatch != null, "The item hatch has no item handler");
        hatch.insertItem(0, new ItemStack(beacon), false);
        OrbitalAnchor.step(level, machine, settings);
        helper.assertValueEqual(AnchorState.of(machine).delivered.getOrDefault("minecraft:beacon", 0), 1, "Seen in the hatch");
        helper.assertValueEqual(hatch.getStackInSlot(0).getCount(), 1, "Left in the hatch");
        helper.succeed();
    }

    private static void open(GameTestHelper helper, AnchorState.Landed landed, BlockPos anchor, AnchorSettings.Accuracy landing, net.minecraft.world.item.Item component) {
        ServerLevel level = helper.getLevel();
        level.getChunk(landed.pos());
        BlockState state = level.getBlockState(landed.pos());
        helper.assertTrue(state.is(ModContent.SUPPLY_CAPSULE.get()) && state.getValue(SupplyCapsuleBlock.SMOKING), "No smoking capsule at " + landed);
        double distance = Math.hypot(landed.pos().getX() - anchor.getX(), landed.pos().getZ() - anchor.getZ());
        helper.assertTrue(distance > landing.minDistance() - 24 && distance < landing.maxDistance() + 24, "The capsule is " + distance + " blocks away");
        helper.assertTrue(Math.abs(landed.nearX() - landed.pos().getX()) <= landing.positionError() + 10, "The told position is too far off");
        var capsule = (SupplyCapsuleBlockEntity) level.getBlockEntity(landed.pos());
        helper.assertTrue(capsule != null && capsule.getItem(4).is(component), "No " + component + " in the capsule");
        helper.assertTrue(java.util.stream.IntStream.range(0, 9).filter(i -> !capsule.getItem(i).isEmpty()).count() >= 4, "The capsule has no loot");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        state.useWithoutItem(level, player, new net.minecraft.world.phys.BlockHitResult(landed.pos().getCenter(), net.minecraft.core.Direction.UP, landed.pos(), false));
        helper.assertFalse(level.getBlockState(landed.pos()).getValue(SupplyCapsuleBlock.SMOKING), "An opened capsule still smokes");
    }

    /** Puts an extension into the world with the projector's Creative Build, which must leave the controller alone. */
    private static void extend(GameTestHelper helper, MBDMultiblockMachine machine, int phase) {
        ProjectorShape shape = MachineBuilder.shapeOf(OrbitalAnchor.ID.withSuffix("/" + phase));
        helper.assertTrue(shape != null, "The projector has no phase " + phase);
        MachineBuilder.build(helper.getLevel(), shape, machine.getPos(), machine.getFrontFacing().orElseThrow(), null);
    }

    /** Phases 2 to 4 with their real parts and minimum power: blocks first, then parts, a capsule near by, one on the pad, the ship. */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_later", timeoutTicks = 4000)
    public static void theLaterPhasesEndWithTheShip(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MBDMultiblockMachine machine = build(helper, 40);
        AnchorSettings real = AnchorSettings.get();
        AnchorSettings settings = new AnchorSettings(real.phases().stream().map(p -> cheap(p, p.minPower() * 20, p.minPower() * 10)).toList(),
                real.interval(), real.buffer(), real.landing());
        level.setBlockAndUpdate(machine.getPos().west(), block("high_current_energy_input_hatch"));
        helper.assertTrue(machine.checkPattern(), "It does not take the High-Current Energy Hatch: " + error(machine));
        machine.onStructureFormed();
        BlockPos.betweenClosedStream(machine.getPos().offset(-16, 0, -16), machine.getPos().offset(16, 0, 16)) // the ship needs chunks that tick
                .map(net.minecraft.world.level.ChunkPos::new).distinct().toList().forEach(c -> level.setChunkForced(c.x, c.z, true));
        AnchorState start = AnchorState.of(machine);
        start.phase = 1;
        start.save(machine);
        var storage = energy(machine).storage;
        int[] waited = {0, 0}; // ticks in this phase, the phase
        boolean[] padCalled = {false};
        helper.onEachTick(() -> {
            AnchorState state = AnchorState.of(machine);
            if (state.phase != waited[1]) {
                waited[0] = 0;
                waited[1] = state.phase;
            }
            storage.receiveEnergy(5_000_000, false);
            OrbitalAnchor.step(level, machine, settings);
            state = AnchorState.of(machine);
            if (state.landing >= 0 || state.phase >= 4) {
                return;
            }
            if (!state.free.isEmpty()) {
                helper.assertTrue(state.free.contains(state.phase - 1), "Free capsules: " + state.free);
                OrbitalAnchor.toggleCall(machine, state.phase - 1);
                return;
            }
            if (state.phase == 2 && !state.capsules.isEmpty() && waited[0] == 0) {
                open(helper, state.capsules.getFirst(), machine.getPos(), real.phases().get(1).landing().orElseThrow(), ModContent.HEAT_REGULATOR.get());
            }
            if (state.phase == 3 && state.capsules.size() == 1 && !padCalled[0]) {
                AnchorState.Landed landed = state.capsules.getFirst();
                helper.assertTrue(landed.pos().getY() == machine.getPos().getY() && landed.distance() == 17, "Not on the middle of the pad: " + landed);
                var items = level.getCapability(Capabilities.ItemHandler.BLOCK, landed.pos(), null);
                helper.assertTrue(items != null && items.getStackInSlot(4).is(ModContent.PROCESS_COMPUTER.get()), "No Process Computer on the pad");
                for (int i = 0; i < items.getSlots(); i++) {
                    items.extractItem(i, 64, false);
                }
                helper.assertFalse(level.getBlockState(landed.pos()).getValue(SupplyCapsuleBlock.SMOKING), "A capsule emptied by a pipe still smokes");
                OrbitalAnchor.selectNext(machine); // the capsule before: a Heat Regulator, but on the pad now
                OrbitalAnchor.toggleCall(machine, 1);
                padCalled[0] = true;
                return;
            }
            if (state.phase == 3 && state.calling >= 0) {
                return;
            }
            waited[0]++;
            if (waited[0] == 1) {
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);
                for (var d : settings.phases().get(state.phase).deliveries()) {
                    for (int left = d.count(), i = 0; left > 0; i++) { // a mix of all it takes
                        int count = Math.min(left, 64);
                        player.getInventory().setItem(0, new ItemStack(d.items().get(i % d.items().size()), count));
                        OrbitalAnchor.deliverFrom(machine, player);
                        helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "It does not take " + d);
                        left -= count;
                    }
                }
            } else if (waited[0] == 45) {
                helper.assertTrue(state.charge == 0 && machine.getRecipeLogic().isWaiting(), "Phase " + (state.phase + 1) + " charges without its blocks");
                FabCore.LOGGER.info("Orbital Anchor phase {} waits: {}", state.phase + 1, machine.getRecipeLogic().getWaitingReason().getString());
                extend(helper, machine, state.phase + 1);
            } else if (waited[0] == 600) {
                helper.fail("Phase " + (state.phase + 1) + " does not end: charge " + state.charge + ", " + machine.getRecipeLogic().getWaitingReason());
            }
        });
        helper.succeedWhen(() -> {
            AnchorState state = AnchorState.of(machine);
            helper.assertTrue(state.phase == 4 && padCalled[0] && state.capsules.size() == 1, "Phase " + state.phase + ", capsules " + state.capsules);
            var capsule = (SupplyCapsuleBlockEntity) level.getBlockEntity(state.capsules.getFirst().pos());
            helper.assertTrue(capsule != null && capsule.getItem(4).is(ModContent.HEAT_REGULATOR.get()), "The earlier capsule was not called");
            var ships = level.getEntitiesOfClass(FabricaEntity.class, new net.minecraft.world.phys.AABB(machine.getPos()).inflate(40));
            helper.assertTrue(ships.size() == 1, "Ships over the Anchor: " + ships);
            helper.assertTrue(state.ship > 0 && !state.arrived, "The ship is down at once");
            BlockPos crown = machine.getPos().offset(0, 22, 0);
            boolean connected = BlockPos.betweenClosedStream(crown.offset(-9, 0, -9), crown.offset(9, 0, 13)).map(level::getBlockState)
                    .filter(s -> s.getBlock() instanceof ConnectedCasingBlock).allMatch(s -> s.getValue(ConnectedCasingBlock.FORMED));
            helper.assertTrue(connected, "The crown's casings do not connect");
        });
    }

    /**
     * While it charges, the lamp blinks without the Anchor forming again; and when it does form again, the casings of the
     * extensions keep their texture.
     */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_flicker", timeoutTicks = 200)
    public static void theCasingsDoNotFlicker(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MBDMultiblockMachine machine = build(helper, 40);
        MultiblockWorldSavedData.getOrCreate(level).addMapping(machine.getMultiblockState()); // as MBD2 does in a game
        BlockPos.betweenClosedStream(machine.getPos().offset(-16, 0, -16), machine.getPos().offset(16, 0, 16))
                .map(net.minecraft.world.level.ChunkPos::new).distinct().toList().forEach(c -> level.setChunkForced(c.x, c.z, true));
        for (int phase = 2; phase <= 4; phase++) {
            extend(helper, machine, phase);
        }
        AnchorState start = AnchorState.of(machine);
        AnchorSettings.get().phases().getFirst().deliveries()
                .forEach(d -> start.delivered.put(BuiltInRegistries.ITEM.getKey(d.item()).toString(), d.count()));
        start.save(machine);
        List<BlockPos> casings = BlockPos.betweenClosedStream(machine.getPos().offset(-14, -2, -14), machine.getPos().offset(14, 30, 18))
                .filter(p -> level.getBlockState(p).getBlock() instanceof ConnectedCasingBlock).map(BlockPos::immutable).toList();
        BlockPos lamp = machine.getPos().above(17).relative(machine.getFrontFacing().orElseThrow().getOpposite(), 2);
        int[] count = {0, 0, 0}; // ticks, times it formed, changes of the lamp
        Consumer<MachineStructureFormedEvent> listener = e -> count[1] += e.getMachine() == machine ? 1 : 0;
        NeoForge.EVENT_BUS.addListener(MachineStructureFormedEvent.class, listener);
        boolean[] lit = {false};
        helper.onEachTick(() -> {
            energy(machine).storage.receiveEnergy(100_000, false);
            if (++count[0] < 40) {
                count[1] = 0;
                return; // the extensions are found once a second
            }
            boolean now = level.getBlockState(lamp).getValue(RedstoneLampBlock.LIT);
            count[2] += now != lit[0] ? 1 : 0;
            lit[0] = now;
            if (count[0] == 100) {
                helper.assertTrue(count[2] >= 4, "The lamp does not blink");
                helper.assertValueEqual(count[1], 0, "Times the Anchor formed again while charging");
            }
            if (count[0] > 100) {
                level.setBlock(lamp, level.getBlockState(lamp).cycle(RedstoneLampBlock.LIT), Block.UPDATE_CLIENTS);
            }
            long open = casings.stream().filter(p -> !level.getBlockState(p).getValue(ConnectedCasingBlock.FORMED)).count();
            helper.assertTrue(open == 0, open + " of " + casings.size() + " casings lost their texture in tick " + count[0]);
            if (count[0] == 130) {
                helper.assertTrue(count[1] > 0, "The Anchor did not form again, so this test shows nothing");
                NeoForge.EVENT_BUS.unregister(listener);
                helper.succeed();
            }
        });
    }

    /** The extensions stand where the check looks for them, whichever way the controller faces. */
    @GameTest(template = "gametest_empty", batch = "orbital_anchor_turned", timeoutTicks = 200)
    public static void theExtensionsTurnWithTheController(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ProjectorShape shape = MachineBuilder.shapeOf(OrbitalAnchor.ID.withSuffix("/4"));
        helper.assertTrue(shape != null, "The projector has no phase 4");
        BlockPos pos = helper.absolutePos(new BlockPos(0, 120, 0));
        MachineBuilder.build(level, shape, pos, net.minecraft.core.Direction.EAST, null);
        mast(level, pos, net.minecraft.core.Direction.EAST);
        var machine = (MBDMultiblockMachine) IMachine.ofMachine(level, pos).orElseThrow();
        helper.assertTrue(machine.checkPattern(), "It does not form: " + error(machine));
        machine.onStructureFormed();
        long start = System.nanoTime();
        AnchorExtensions.Check check = AnchorExtensions.check(level, machine);
        FabCore.LOGGER.info("Orbital Anchor: checking all extensions takes {} ms", (System.nanoTime() - start) / 1e6);
        helper.assertValueEqual(check.built(), 3, "Extensions (missing " + check.missing() + ", next " + check.next() + ")");
        helper.succeed();
    }

    /** The broken controller's item keeps the progress and gives it back. */
    @GameTest(template = "gametest_empty")
    public static void theControllerItemKeepsTheProgress(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(pos, block("orbital_anchor"));
        var machine = (MBDMachine) IMachine.ofMachine(level, pos).orElseThrow();
        AnchorState state = new AnchorState();
        state.phase = 0;
        state.charge = 25_000_000;
        state.delivered.put("fabcore:steel_beam", 32);
        state.save(machine);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<ItemStack> drops = Block.getDrops(level.getBlockState(pos), level, pos, level.getBlockEntity(pos), player, ItemStack.EMPTY);
        ItemStack item = drops.stream().filter(s -> s.is(BuiltInRegistries.ITEM.get(OrbitalAnchor.ID))).findFirst().orElse(ItemStack.EMPTY);
        helper.assertFalse(item.isEmpty(), "The controller drops " + drops);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, block("orbital_anchor"));
        level.getBlockState(pos).getBlock().setPlacedBy(level, pos, level.getBlockState(pos), player, item);
        AnchorState back = AnchorState.of((MBDMachine) IMachine.ofMachine(level, pos).orElseThrow());
        helper.assertTrue(back.charge == 25_000_000 && back.delivered.getOrDefault("fabcore:steel_beam", 0) == 32, "Restored charge " + back.charge + ", parts " + back.delivered);
        helper.succeed();
    }

    /** No explosion breaks a capsule; broken by hand it leaves its contents. */
    @GameTest(template = "gametest_empty")
    public static void theCapsuleIsBlastProof(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModContent.SUPPLY_CAPSULE.get());
        ((SupplyCapsuleBlockEntity) helper.getBlockEntity(pos)).setItem(4, new ItemStack(ModContent.POWER_REGULATOR.get()));
        BlockPos at = helper.absolutePos(pos);
        helper.getLevel().explode(null, at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, 4, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
        helper.assertBlockPresent(ModContent.SUPPLY_CAPSULE.get(), pos);
        helper.destroyBlock(pos);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ModContent.POWER_REGULATOR.get(), pos, 2));
    }
}
