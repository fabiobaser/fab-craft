package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.anchor.AnchorSettings;
import dev.fabmods.core.anchor.AnchorState;
import dev.fabmods.core.anchor.OrbitalAnchor;
import dev.fabmods.core.anchor.SupplyCapsuleBlock;
import dev.fabmods.core.anchor.SupplyCapsuleBlockEntity;
import dev.fabmods.core.multiblock.MachineScreens;
import java.util.List;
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
import net.minecraft.world.level.block.state.BlockState;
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

    /** Builds the Anchor from its own shape; iron bars stand in for Create's girders. Returns the controller, formed. */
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
                            boolean lattice = !state.isAir() && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().equals("metal_girder");
                            level.setBlock(pos, lattice ? Blocks.IRON_BARS.defaultBlockState() : state, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        helper.assertTrue(controller != null, "The shape has no controller");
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

    /** The real settings with other sums, so a test does not need 50M FE. */
    private static AnchorSettings settings(long energy, long call) {
        AnchorSettings real = AnchorSettings.get();
        AnchorSettings.Phase p = real.phases().getFirst();
        return new AnchorSettings(List.of(new AnchorSettings.Phase(p.name(), p.deliveries(), energy, p.minPower(),
                new AnchorSettings.Capsule(p.capsule().component(), p.capsule().loot(), call))), real.interval(), real.buffer(), real.landing());
    }

    @GameTest(template = "gametest_empty")
    public static void theSettingsAreRead(GameTestHelper helper) {
        AnchorSettings settings = AnchorSettings.get();
        helper.assertTrue(settings != null, "data/fabcore/orbital_anchor/settings.json was not read");
        AnchorSettings.Phase signal = settings.phases().getFirst();
        helper.assertTrue(signal.capsule().component().is(ModContent.POWER_REGULATOR.get()), "The first capsule holds " + signal.capsule().component());
        helper.assertTrue(signal.minPower() == MIN && signal.energy() == 50_000_000, "Phase 1 needs " + signal);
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

        boolean[] called = {false};
        helper.onEachTick(() -> {
            if (machine.isInValid()) {
                return;
            }
            storage.receiveEnergy(10_000, false);
            OrbitalAnchor.step(level, machine, settings);
            AnchorState state = AnchorState.of(machine);
            if (state.phase == 1 && !called[0] && state.landing < 0 && state.capsules.size() == 1) {
                open(helper, state.capsules.getFirst(), machine.getPos(), settings.landing());
                OrbitalAnchor.step(level, machine, settings);
                helper.assertTrue(AnchorState.of(machine).capsules.isEmpty(), "An opened capsule is still listed");
                OrbitalAnchor.toggleCall(machine, 0);
                called[0] = true;
            }
        });
        helper.succeedWhen(() -> {
            AnchorState state = AnchorState.of(machine);
            helper.assertTrue(called[0] && state.capsules.size() == 1 && state.landing < 0,
                    "No second capsule: phase " + state.phase + ", charge " + state.charge + ", landing " + state.landing + ", capsules " + state.capsules);
        });
    }

    private static void open(GameTestHelper helper, AnchorState.Landed landed, BlockPos anchor, AnchorSettings.Landing landing) {
        ServerLevel level = helper.getLevel();
        level.getChunk(landed.pos());
        BlockState state = level.getBlockState(landed.pos());
        helper.assertTrue(state.is(ModContent.SUPPLY_CAPSULE.get()) && state.getValue(SupplyCapsuleBlock.SMOKING), "No smoking capsule at " + landed);
        double distance = Math.hypot(landed.pos().getX() - anchor.getX(), landed.pos().getZ() - anchor.getZ());
        helper.assertTrue(distance > landing.minDistance() - 24 && distance < landing.maxDistance() + 24, "The capsule is " + distance + " blocks away");
        helper.assertTrue(Math.abs(landed.nearX() - landed.pos().getX()) <= landing.positionError() + 10, "The told position is too far off");
        var capsule = (SupplyCapsuleBlockEntity) level.getBlockEntity(landed.pos());
        helper.assertTrue(capsule != null && capsule.getItem(4).is(ModContent.POWER_REGULATOR.get()), "No Power Regulator in the capsule");
        helper.assertTrue(java.util.stream.IntStream.range(0, 9).filter(i -> !capsule.getItem(i).isEmpty()).count() >= 4, "The capsule has no loot");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        state.useWithoutItem(level, player, new net.minecraft.world.phys.BlockHitResult(landed.pos().getCenter(), net.minecraft.core.Direction.UP, landed.pos(), false));
        helper.assertFalse(level.getBlockState(landed.pos()).getValue(SupplyCapsuleBlock.SMOKING), "An opened capsule still smokes");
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
