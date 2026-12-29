package dev.fabmods.core.gametest;

import com.google.gson.JsonParser;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.compat.corequests.QuestBook;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftblibrary.integration.stages.StageHelper;
import dev.ftb.mods.ftblibrary.integration.stages.StageProvider;
import dev.nightbeam.corerpg.quests.book.Icon;
import dev.nightbeam.corerpg.quests.reward.RewardContext;
import dev.nightbeam.corerpg.quests.reward.RewardTypes;
import dev.nightbeam.corerpg.quests.schema.JsonCtx;
import dev.nightbeam.corerpg.quests.task.TaskTypes;
import dev.nightbeam.corerpg.quests.team.Team;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What Fab Core adds to the quest book of Core RPG - Quests Engine. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class QuestBookGameTests {
    @GameTest(template = "gametest_empty")
    public static void questsPayCoins(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        JsonCtx json = new JsonCtx(helper.getLevel().registryAccess());
        var reward = RewardTypes.read(JsonParser.parseString("{\"id\": \"pay\", \"type\": \"fabcore:coins\", \"coins\": 16}").getAsJsonObject(), json);
        var shown = new ArrayList<String>();
        reward.claim(new Claim(player, shown));
        helper.assertTrue(FTBEconomyAPI.api().getBalance(player) == 16, "The account has " + FTBEconomyAPI.api().getBalance(player));
        helper.assertTrue(shown.size() == 1, "Shown: " + shown);
        var saved = reward.toJson(json);
        helper.assertTrue(saved.get("type").getAsString().equals("fabcore:coins") && saved.get("coins").getAsInt() == 16, "Saved as " + saved);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void itemTasksAreCalledLikeTheItem(GameTestHelper helper) {
        var task = TaskTypes.read(JsonParser.parseString("{\"id\": \"get\", \"type\": \"item\", \"item\": \"minecraft:apple\"}").getAsJsonObject(),
                new JsonCtx(helper.getLevel().registryAccess()));
        helper.assertTrue(task.displayTitle().getString().equals("Apple"), "Called " + task.displayTitle().getString());
        helper.succeed();
    }

    /** The stage of a team is a game stage of its members, which the Vending Machine asks for. */
    @GameTest(template = "gametest_empty")
    public static void teamStagesAreGameStages(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        // not a team of the server: the quest book would send its changes to the player, whose connection goes nowhere
        var team = Team.fromClientJson(JsonParser.parseString("{\"id\": \"" + player.getStringUUID()
                + "\", \"stages\": [\"fabcore_test\"]}").getAsJsonObject());
        var given = new HashSet<String>();
        var provider = StageHelper.getInstance().getProvider();
        StageHelper.getInstance().setProviderImpl(new StageProvider() { // the real one sends the player a packet
            @Override
            public boolean has(Player owner, String stage) {
                return given.contains(stage);
            }

            @Override
            public void add(ServerPlayer owner, String stage) {
                helper.assertTrue(given.add(stage), "Given twice: " + stage);
            }

            @Override
            public void remove(ServerPlayer owner, String stage) {
                given.remove(stage);
            }

            @Override
            public String getName() {
                return "test";
            }
        });
        try {
            QuestBook.giveStages(player, team);
            QuestBook.giveStages(player, team);
        } finally {
            StageHelper.getInstance().setProviderImpl(provider);
        }
        helper.assertTrue(given.equals(Set.of("fabcore_test")), "Stages: " + given);
        helper.succeed();
    }

    private record Claim(ServerPlayer player, List<String> shown) implements RewardContext {
        @Override
        public boolean shouldNotify() {
            return true;
        }

        @Override
        public void giveItem(ItemStack stack) {
        }

        @Override
        public void announce(Component text) {
            shown.add(text.getString());
        }

        @Override
        public void toast(Component title, Component description, Icon icon) {
        }

        @Override
        public void addStage(String stage) {
        }

        @Override
        public void removeStage(String stage) {
        }

        @Override
        public int choice() {
            return -1;
        }
    }
}
