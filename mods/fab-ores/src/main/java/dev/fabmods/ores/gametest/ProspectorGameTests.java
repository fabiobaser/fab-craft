package dev.fabmods.ores.gametest;

import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.prospecting.DeepScannerItem;
import dev.fabmods.ores.prospecting.KnownVeins;
import dev.fabmods.ores.prospecting.Prospector;
import dev.fabmods.ores.prospecting.ProspectorItem;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.Shape;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The prospectors, with veins written into the list of the level. Each test has its own area far from the others. */
@GameTestHolder(FabOres.MOD_ID)
@PrefixGameTestTemplate(false)
public class ProspectorGameTests {
    @GameTest(template = "gametest_empty")
    public static void theHammerListsTheVeinsAround(GameTestHelper helper) {
        BlockPos pos = new BlockPos(100_008, 70, 100_008); // the middle of a chunk
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        ItemStack hammer = new ItemStack(ModContent.PROSPECTOR_HAMMER.get());
        Prospector settings = Prospector.of(hammer);
        add(helper, pos.offset(39, -90, 0));
        add(helper, pos.offset(-3, -20, 4));
        add(helper, pos.offset(0, -20, 40));
        var found = ProspectorItem.find(player, settings.radius());
        helper.assertTrue(found.size() == 2, "Within 5x5 chunks are 2 of the 3 veins, found: " + found);
        String nearest = ProspectorItem.line(found.get(0), player, settings).getContents().toString();
        helper.assertTrue(nearest.contains("vein.here") && nearest.contains("ore_vein.fabores.test"), "5 blocks away: " + nearest);
        String second = ProspectorItem.line(found.get(1), player, settings).getContents().toString();
        helper.assertTrue(second.contains("32"), "39 blocks away: " + second);

        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        hammer.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(hammer.getDamageValue() == 1, "A use took " + hammer.getDamageValue() + " durability");
        helper.assertTrue(player.getCooldowns().isOnCooldown(hammer.getItem()), "No cooldown");
        helper.assertTrue(KnownVeins.of(player).isEmpty(), "The hammer marks veins on the map");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theElectricProspectorRunsOnEnergy(GameTestHelper helper) {
        BlockPos pos = new BlockPos(200_008, 70, 200_008);
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        add(helper, pos.offset(-87, -20, 87));
        add(helper, pos.offset(88, -20, 0));
        ItemStack stack = new ItemStack(ModContent.ELECTRIC_PROSPECTOR.get());
        Prospector settings = Prospector.of(stack);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.assertTrue(stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult() == InteractionResult.FAIL,
                "It works without energy");

        var storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        helper.assertTrue(storage != null && storage.canReceive() && !storage.canExtract(), "It cannot be charged");
        storage.receiveEnergy(Integer.MAX_VALUE, false);
        helper.assertTrue(ProspectorItem.energy(stack) == settings.capacity(), "Full it holds " + ProspectorItem.energy(stack));
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(ProspectorItem.energy(stack) == settings.capacity() - 2 * settings.energy(), "Left: " + ProspectorItem.energy(stack));
        helper.assertTrue(KnownVeins.of(player).size() == 1, "Within 11x11 chunks is 1 of the 2 veins, once: " + KnownVeins.of(player));
        helper.assertTrue(new ItemStack(ModContent.PROSPECTOR_HAMMER.get()).getCapability(Capabilities.EnergyStorage.ITEM) == null,
                "The hammer takes energy");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void knownVeinsAreSavedWithThePlayer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(300_008, 70, 300_008);
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        KnownVeins.add(player, List.of(new GeneratedVeins.Entry(FabOres.id("test"), pos, Optional.empty())));
        ServerPlayer loaded = TestPlayers.create(helper.getLevel(), pos);
        loaded.load(player.saveWithoutId(new CompoundTag()));
        helper.assertTrue(KnownVeins.of(loaded).equals(KnownVeins.of(player)) && KnownVeins.of(loaded).size() == 1,
                "After loading: " + KnownVeins.of(loaded));
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void aMinedVeinStaysMarked(GameTestHelper helper) {
        BlockPos pos = new BlockPos(400_008, 70, 400_008);
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        KnownVeins.add(player, List.of(new GeneratedVeins.Entry(FabOres.id("test"), pos, Optional.empty())));
        KnownVeins.mark(player, KnownVeins.of(player).getFirst().place(), true);
        helper.assertTrue(KnownVeins.of(player).getFirst().mined(), "Not marked");
        // Found again, now with its shape
        var shape = new Shape(10, 12, 0, 0, 0);
        KnownVeins.add(player, List.of(new GeneratedVeins.Entry(FabOres.id("test"), pos, Optional.of(shape))));
        helper.assertTrue(KnownVeins.of(player).size() == 1, "The vein is there twice: " + KnownVeins.of(player));
        var vein = KnownVeins.of(player).getFirst();
        helper.assertTrue(vein.mined() && vein.shape().equals(Optional.of(shape)), "Found again: " + vein);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theDeepScannerNeedsAnOreOfTheDimension(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), new BlockPos(500_008, 70, 500_008));
        ItemStack stack = new ItemStack(ModContent.DEEP_SCANNER.get());
        Prospector settings = Prospector.of(stack);
        helper.assertTrue(settings.side() == 33 && settings.minShare() > 0, "Settings: " + settings);
        stack.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(Integer.MAX_VALUE, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        stack.set(ModContent.ORE.get(), Blocks.COPPER_ORE); // the mod itself has no veins
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(ProspectorItem.energy(stack) == settings.capacity(), "A scan for nothing took energy");
        stack.set(ModContent.ORE.get(), DeepScannerItem.ALL);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(ProspectorItem.energy(stack) == settings.capacity(), "A scan for all ores of no veins took energy");
        ItemStack all = ItemStack.parse(helper.getLevel().registryAccess(), stack.save(helper.getLevel().registryAccess())).orElseThrow();
        helper.assertTrue(DeepScannerItem.ore(all) == DeepScannerItem.ALL, "The choice of all ores is not saved");
        stack.set(ModContent.ORE.get(), Blocks.COPPER_ORE);
        ItemStack loaded = ItemStack.parse(helper.getLevel().registryAccess(), stack.save(helper.getLevel().registryAccess())).orElseThrow();
        helper.assertTrue(DeepScannerItem.ore(loaded) == Blocks.COPPER_ORE, "The ore is not saved");
        helper.succeed();
    }

    /** All ores cost as much as one, unless {@code all_energy} says otherwise. */
    @GameTest(template = "gametest_empty")
    public static void allOresCanHaveTheirOwnCost(GameTestHelper helper) {
        var scanner = (DeepScannerItem) ModContent.DEEP_SCANNER.get();
        ItemStack stack = new ItemStack(scanner);
        Prospector same = new Prospector(16, Prospector.Show.MAP, 1, 1000, 5000, 20, 0.25F, Optional.empty());
        Prospector more = new Prospector(16, Prospector.Show.MAP, 1, 1000, 5000, 20, 0.25F, Optional.of(3000));
        stack.set(ModContent.ORE.get(), Blocks.COPPER_ORE);
        helper.assertTrue(scanner.cost(stack, more) == 1000, "One ore costs " + scanner.cost(stack, more));
        stack.set(ModContent.ORE.get(), DeepScannerItem.ALL);
        helper.assertTrue(scanner.cost(stack, same) == 1000, "All ores cost " + scanner.cost(stack, same));
        helper.assertTrue(scanner.cost(stack, more) == 3000, "With their own cost they cost " + scanner.cost(stack, more));
        helper.succeed();
    }

    private static void add(GameTestHelper helper, BlockPos middle) {
        GeneratedVeins.of(helper.getLevel()).put(new GeneratedVeins.Entry(FabOres.id("test"), middle, Optional.empty()));
    }
}
