package dev.fabmods.core.gametest;

import com.quantumgarbage.gtmogs.api.registry.GTRegistries;
import com.quantumgarbage.gtmogs.api.worldgen.ores.GeneratedVeinMetadata;
import com.quantumgarbage.gtmogs.integration.map.cache.GridPos;
import com.quantumgarbage.gtmogs.integration.map.cache.server.ServerCache;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.compat.gtmogs.OreVeins;
import dev.fabmods.core.prospecting.Prospector;
import dev.fabmods.core.prospecting.ProspectorItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The prospectors, with veins written into the memory of GTMOGS. Each test has its own area far from the others. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ProspectorGameTests {
    @GameTest(template = "gametest_empty")
    public static void theHammerListsTheVeinsAround(GameTestHelper helper) {
        BlockPos pos = new BlockPos(100_008, 70, 100_008); // the middle of a chunk
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        ItemStack hammer = new ItemStack(ModContent.PROSPECTOR_HAMMER.get());
        Prospector settings = Prospector.of(hammer);
        List<BlockPos> veins = List.of(pos.offset(39, -90, 0), pos.offset(-3, -20, 4), pos.offset(0, -20, 40));
        veins.forEach(vein -> add(helper, vein));
        try {
            var found = OreVeins.find(player, settings.radius());
            helper.assertTrue(found.size() == 2, "Within 5x5 chunks are 2 of the 3 veins, found: " + found);
            helper.assertTrue(found.get(0).distance() == 5 && found.get(1).distance() == 39, "Not the nearest first: " + found);
            helper.assertTrue(found.get(0).name().getContents().toString().contains("ore_vein.fabcore.test"), "Name: " + found.get(0).name());
            helper.assertTrue(ProspectorItem.line(found.get(0), settings).getContents().toString().contains("vein.here"), "5 blocks are not here");
            helper.assertTrue(settings.rounded(39) == 32, "39 blocks are listed as " + settings.rounded(39));

            player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
            hammer.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(hammer.getDamageValue() == 1, "A use took " + hammer.getDamageValue() + " durability");
            helper.assertTrue(player.getCooldowns().isOnCooldown(hammer.getItem()), "No cooldown");
        } finally {
            veins.forEach(vein -> remove(helper, vein));
        }
        helper.succeed();
    }

    /** The empty area keeps GTMOGS from sending its packet, which a test player cannot take. */
    @GameTest(template = "gametest_empty")
    public static void theElectricProspectorRunsOnEnergy(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), new BlockPos(200_008, 70, 200_008));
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
        helper.assertTrue(ProspectorItem.energy(stack) == settings.capacity() - settings.energy(), "Left: " + ProspectorItem.energy(stack));
        helper.assertTrue(new ItemStack(ModContent.PROSPECTOR_HAMMER.get()).getCapability(Capabilities.EnergyStorage.ITEM) == null,
                "The hammer takes energy");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theElectricProspectorSeesFarther(GameTestHelper helper) {
        BlockPos pos = new BlockPos(300_008, 70, 300_008);
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        List<BlockPos> veins = List.of(pos.offset(-87, -20, 87), pos.offset(88, -20, 0));
        veins.forEach(vein -> add(helper, vein));
        try {
            int radius = Prospector.of(new ItemStack(ModContent.ELECTRIC_PROSPECTOR.get())).radius();
            var found = OreVeins.find(player, radius);
            helper.assertTrue(found.size() == 1, "Within 11x11 chunks is 1 of the 2 veins, found: " + found);
        } finally {
            veins.forEach(vein -> remove(helper, vein));
        }
        helper.succeed();
    }

    private static void add(GameTestHelper helper, BlockPos middle) {
        var key = ResourceKey.create(GTRegistries.ORE_VEIN_REGISTRY, FabCore.id("test"));
        GridPos cell = new GridPos(middle);
        ServerCache.instance.addVein(helper.getLevel().dimension(), cell.x, cell.z,
                new GeneratedVeinMetadata(new ChunkPos(middle), middle, Holder.Reference.createStandAlone(new HolderOwner<>() {
                }, key)));
    }

    /** Before the world is saved: the vein's definition does not exist. */
    private static void remove(GameTestHelper helper, BlockPos middle) {
        ServerCache.instance.removeAllInChunk(helper.getLevel().dimension(), new ChunkPos(middle));
    }
}
