package dev.fabmods.core.gametest;

import com.google.gson.JsonParser;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.compat.ftbeconomy.VendingMachine;
import dev.fabmods.core.compat.ftbeconomy.VendingOffers;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftblibrary.integration.currency.CurrencyHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Vending Machine as a shop of FTB Economy, and its coins as the currency of quest rewards. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class VendingMachineGameTests {
    @GameTest(template = "gametest_empty")
    public static void coinsAreTheCurrencyOfRewards(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        var currency = CurrencyHelper.getInstance().getProvider();
        helper.assertTrue(currency.isValidProvider(), "No currency: quest rewards would give nothing");
        currency.giveCurrency(player, 30);
        helper.assertTrue(currency.takeCurrency(player, 10), "10 of 30 coins could not be taken");
        helper.assertFalse(currency.takeCurrency(player, 21), "21 of 20 coins were taken");
        helper.assertTrue(FTBEconomyAPI.api().getBalance(player) == 20, "The account has " + FTBEconomyAPI.api().getBalance(player));
        helper.succeed();
    }

    /** A broken offer is left out, and the files come in the order of their names. */
    @GameTest(template = "gametest_empty")
    public static void offersAreRead(GameTestHelper helper) {
        var offers = VendingOffers.parse(Map.of(
                FabCore.id("b"), JsonParser.parseString("{\"stage\": \"x\", \"offers\": [{\"item\": {\"id\": \"minecraft:dirt\", \"count\": 4}, \"price\": 3}]}"),
                FabCore.id("a"), JsonParser.parseString("{\"offers\": [{\"item\": {\"id\": \"gone:item\"}, \"price\": 3}, {\"item\": {\"id\": \"minecraft:stone\"}, \"price\": 1}]}"),
                FabCore.id("c"), JsonParser.parseString("[]")), helper.getLevel().registryAccess());
        helper.assertTrue(offers.size() == 2, "Offers: " + offers);
        helper.assertTrue(offers.get(0).item().is(Items.STONE) && offers.get(0).stage().isEmpty(), "First: " + offers.get(0));
        helper.assertTrue(offers.get(1).item().getCount() == 4 && offers.get(1).stage().equals("x"), "Second: " + offers.get(1));
        helper.succeed();
    }

    /** One test, because all of it changes the one shop of the server. */
    @GameTest(template = "gametest_empty")
    public static void theShopSellsTheOffers(GameTestHelper helper) {
        var items = List.of(Items.STONE, Items.DIRT, Items.SAND, Items.GRAVEL, Items.CLAY, Items.ICE, Items.SNOW);
        var offers = items.stream().map(item -> new VendingOffers(new ItemStack(item, 2), 5, "")).toList();
        VendingMachine.stock(offers);
        // the client keeps the offers in such a map and shows them in its order
        var shown = new Long2ObjectOpenHashMap<TradeOffer>();
        VendingMachine.shop().allOffers().forEach(offer -> shown.put(offer.getOfferId(), offer));
        var names = new ArrayList<String>();
        shown.values().forEach(o -> names.add(o.offering().shipments().getFirst().resource().getDescription().getString()));
        helper.assertTrue(names.equals(items.stream().map(i -> new ItemStack(i).getHoverName().getString()).toList()), "Order: " + names);

        VendingMachine.stock(List.of(offers.get(0), new VendingOffers(new ItemStack(Items.DIRT), 9, "later")));
        helper.assertTrue(VendingMachine.shop().allOffers().size() == 2, "Old offers stayed");

        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        TradeOffer late = VendingMachine.shop().allOffers().stream().filter(o -> o.getGameStage().equals("later")).findAny().orElseThrow();
        helper.assertFalse(late.isGameStageOK(player), "Sold without the stage");
        player.addTag("later");
        helper.assertTrue(late.isGameStageOK(player), "Not sold with the stage");
        VendingMachine.stock(VendingOffers.all());
        helper.succeed();
    }

    /** Controller and five iron blocks form, and both a click on the controller and on an iron block find the shop. */
    @GameTest(template = "gametest_empty")
    public static void theMachineForms(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var definition = (MultiblockMachineDefinition) MBDRegistries.MACHINE_DEFINITIONS.get(VendingMachine.ID);
        var shape = definition.shapeInfoFactory().apply(definition)[0].getBlocks();
        BlockPos controller = null;
        for (int x = 0; x < shape.length; x++) {
            for (int y = 0; y < shape[x].length; y++) {
                for (int z = 0; z < shape[x][y].length; z++) {
                    BlockState state = shape[x][y][z].getBlockState();
                    BlockPos pos = helper.absolutePos(new BlockPos(x, y + 1, z));
                    level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                    controller = state.is(definition.block()) ? pos : controller;
                }
            }
        }
        var machine = (MBDMultiblockMachine) IMachine.ofMachine(level, controller).orElseThrow();
        helper.assertTrue(machine.checkPattern(), "The Vending Machine does not form");
        machine.onStructureFormed();
        helper.assertTrue(machine.isFormed(), "Not formed");
        helper.assertTrue(machine.showUIWhenClickStructure.get(), "Only the controller opens the shop");
        helper.succeed();
    }
}
