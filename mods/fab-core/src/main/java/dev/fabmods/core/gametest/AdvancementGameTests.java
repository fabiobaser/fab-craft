package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import com.mojang.authlib.GameProfile;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.advancement.ModTriggers;
import dev.fabmods.core.anchor.AnchorState;
import dev.fabmods.core.anchor.OrbitalAnchor;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The advancements the quest book uses, and the criteria behind them. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class AdvancementGameTests {
    /** Machines outside the tech stages. */
    private static final Set<String> WITHOUT = Set.of("vending_machine", "managed_greenhouse");

    private static boolean done(ServerPlayer player, String advancement) {
        AdvancementHolder holder = player.server.getAdvancements().get(FabCore.id(advancement));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /**
     * A player of its own with a connection to nowhere. Not in the world: the helper's mock players see each other, and
     * then Mekanism sends them payloads they cannot take.
     */
    private static ServerPlayer player(GameTestHelper helper, BlockPos pos) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "advancement-test"), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND), player, cookie); // sets player.connection
        player.setPos(pos.getCenter());
        return player;
    }

    @GameTest(template = "gametest_empty")
    public static void everyMachineHasAnAdvancement(GameTestHelper helper) {
        ServerAdvancementManager advancements = helper.getLevel().getServer().getAdvancements();
        List<String> missing = MBDRegistries.MACHINE_DEFINITIONS.values().stream()
                .filter(MultiblockMachineDefinition.class::isInstance).map(d -> d.id())
                .filter(id -> id.getNamespace().equals(FabCore.MOD_ID) && !WITHOUT.contains(id.getPath()))
                .map(ResourceLocation::getPath).filter(name -> advancements.get(FabCore.id("machine/" + name)) == null).toList();
        helper.assertTrue(missing.isEmpty(), "No data/fabcore/advancement/machine/<name>.json for " + missing);
        List<ResourceLocation> loose = advancements.getAllAdvancements().stream().map(AdvancementHolder::id)
                .filter(id -> id.getNamespace().equals(FabCore.MOD_ID) && advancements.tree().get(id) == null).toList();
        helper.assertTrue(loose.isEmpty(), "Without their parent: " + loose);
        for (String name : List.of("root", "anchor/signal", "anchor/capsule", "anchor/field", "anchor/orbit", "anchor/landing", "anchor/fabrica")) {
            helper.assertTrue(advancements.get(FabCore.id(name)) != null, "No advancement " + name);
        }
        helper.succeed();
    }

    /** A standing Anchor of an old world gives everything it has already done, but only to players near it. */
    @GameTest(template = "gametest_empty")
    public static void theAnchorCountsForPlayersNearIt(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(OrbitalAnchor.ID).defaultBlockState());
        var machine = (MBDMultiblockMachine) IMachine.ofMachine(level, pos).orElseThrow();
        AnchorState state = new AnchorState();
        state.phase = 2;
        state.save(machine);
        ServerPlayer player = player(helper, pos.above(2));
        ModTriggers.look(player, machine);
        helper.assertFalse(done(player, "machine/orbital_anchor") || done(player, "anchor/signal"), "An Anchor that is not formed counts");

        machine.setFormed(true);
        player.setPos(pos.getX() + 200, pos.getY(), pos.getZ());
        ModTriggers.look(player, machine);
        helper.assertFalse(done(player, "machine/orbital_anchor") || done(player, "anchor/signal"), "It counts 200 blocks away");
        player.setPos(pos.getX() + 60, pos.getY(), pos.getZ());
        ModTriggers.look(player, machine);
        helper.assertTrue(done(player, "anchor/signal") && done(player, "anchor/field"), "Finished phases do not count");
        helper.assertFalse(done(player, "anchor/orbit") || done(player, "machine/orbital_anchor"), "Too much counts 60 blocks away");
        player.setPos(pos.getX() + 10, pos.getY(), pos.getZ());
        ModTriggers.look(player, machine);
        helper.assertTrue(done(player, "machine/orbital_anchor") && !done(player, "machine/boiler"), "The formed machine does not count");

        state.phase = 4;
        state.save(machine);
        ModTriggers.look(player, machine);
        helper.assertTrue(done(player, "anchor/landing") && !done(player, "anchor/fabrica"), "The ship counts before she is down");
        state.arrived = true;
        state.save(machine);
        ModTriggers.look(player, machine);
        helper.assertTrue(done(player, "anchor/fabrica"), "The ship does not count");
        machine.setFormed(false);
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void anOpenedCapsuleCounts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModContent.SUPPLY_CAPSULE.get());
        ServerPlayer player = player(helper, helper.absolutePos(pos.above()));
        helper.assertFalse(done(player, "anchor/capsule"), "Counts before it is open");
        use(helper, player, pos);
        helper.assertTrue(done(player, "anchor/capsule"), "An opened capsule does not count");
        helper.succeed();
    }

    /** Only with Mekanism Diesel Generators, which the development runs do not have (put it and its mods into run/mods). */
    @GameTest(template = "gametest_empty")
    public static void aDieselGensetCounts(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mekanismdieselgenerators")) {
            helper.succeed();
            return;
        }
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("mekanismdieselgenerators:genset6_engine6")));
        ServerPlayer player = player(helper, helper.absolutePos(pos.above()));
        use(helper, player, pos);
        helper.succeedWhen(() -> {
            helper.assertTrue(done(player, "power/inline_6"), "A used genset does not count");
            helper.assertFalse(done(player, "power/v12"), "Another genset counts");
        });
    }

    private static void use(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        BlockPos at = helper.absolutePos(pos);
        player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(at.getCenter(), Direction.UP, at, false));
    }
}
