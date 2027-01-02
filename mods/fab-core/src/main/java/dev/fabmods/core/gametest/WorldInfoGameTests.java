package dev.fabmods.core.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.compat.corequests.QuestStages;
import dev.fabmods.core.worldinfo.InfoRow;
import dev.fabmods.core.worldinfo.SpawnDanger;
import dev.fabmods.core.worldinfo.WorldInfo;
import dev.fabmods.core.worldinfo.WorldInfoPayload;
import dev.fabmods.core.worldinfo.WorldInfoRequest;
import dev.fabmods.core.worldinfo.WorldInfoSettings;
import dev.nightbeam.corerpg.quests.progress.TeamProgress;
import dev.nightbeam.corerpg.quests.team.Team;
import io.netty.buffer.Unpooled;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What the server tells the world info overlay. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class WorldInfoGameTests {
    private static final Set<InfoRow> ALL = EnumSet.allOf(InfoRow.class);

    /** The settings of Fab Core itself let players see every row; a claim is known because FTB Chunks runs in the tests. */
    @GameTest(template = "gametest_empty")
    public static void serverTellsWhatIsAskedFor(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        WorldInfoPayload all = WorldInfo.collect(player, ALL, WorldInfoSettings.get());
        helper.assertTrue(all.claim().equals(Optional.of(WorldInfoPayload.Claim.NONE)), "Claim: " + all.claim());
        helper.assertTrue(all.tenthTps().isPresent() && all.slimeChunk().isPresent() && all.playMinutes().equals(Optional.of(0)), "Told: " + all);
        WorldInfoPayload one = WorldInfo.collect(player, Set.of(InfoRow.PLAYTIME), WorldInfoSettings.get());
        helper.assertTrue(one.playMinutes().isPresent() && one.claim().isEmpty() && one.tenthTps().isEmpty() && one.slimeChunk().isEmpty(),
                "Told without being asked: " + one);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void settingsKeepRowsSecret(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        WorldInfoPayload told = WorldInfo.collect(player, ALL, new WorldInfoSettings(List.of(InfoRow.TPS), List.of()));
        helper.assertTrue(told.tenthTps().isPresent() && told.slimeChunk().isEmpty() && told.claim().isEmpty(), "Told: " + told);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void packetsKeepTheirValues(GameTestHelper helper) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        var sent = new WorldInfoPayload(Optional.of(new WorldInfoPayload.Claim(Optional.of(Component.literal("Team")), true)),
                Optional.of(Component.literal("4 Steel")), Optional.of(195), Optional.of(true), Optional.of(61));
        WorldInfoPayload.CODEC.encode(buffer, sent);
        var read = WorldInfoPayload.CODEC.decode(buffer);
        helper.assertTrue(read.equals(sent), "Read: " + read);
        WorldInfoRequest.CODEC.encode(buffer, new WorldInfoRequest(Set.of(InfoRow.TPS, InfoRow.POSITION, InfoRow.PLAYTIME)));
        var rows = WorldInfoRequest.CODEC.decode(buffer).rows();
        helper.assertTrue(rows.equals(Set.of(InfoRow.TPS, InfoRow.PLAYTIME)), "Asked for: " + rows);
        helper.succeed();
    }

    /** The last stage that is reached counts, by a stage of the quest book or by a quest. */
    @GameTest(template = "gametest_empty")
    public static void currentStageComesFromTheQuestBook(GameTestHelper helper) {
        WorldInfoSettings settings = WorldInfoSettings.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("""
                {"server_rows": ["stage"], "stages": [
                  {"name": "One"}, {"name": "Two", "quest": "open_two"}, {"name": "Three", "stage": "three"}]}""")).getOrThrow();
        UUID id = UUID.randomUUID();
        TeamProgress progress = new TeamProgress(id);
        String start = stage(team(id, ""), progress, settings);
        String late = stage(team(id, "\"three\""), progress, settings);
        helper.assertTrue(start.equals("One") && late.equals("Three"), "Stages: " + start + ", " + late);
        helper.succeed();
    }

    private static Team team(UUID id, String stages) {
        return Team.fromClientJson(JsonParser.parseString("{\"id\": \"" + id + "\", \"stages\": [" + stages + "]}").getAsJsonObject());
    }

    private static String stage(Team team, TeamProgress progress, WorldInfoSettings settings) {
        return QuestStages.current(team, progress, settings).map(Component::getString).orElse("none");
    }

    @GameTest(template = "gametest_empty")
    public static void ticksPerSecondFollowTheTickTime(GameTestHelper helper) {
        helper.assertTrue(WorldInfo.tenthTps(20, 5) == 200, "A fast server has 20");
        helper.assertTrue(WorldInfo.tenthTps(20, 100) == 100, "100 ms per tick are 10");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void lightTellsWhereMonstersSpawn(GameTestHelper helper) {
        var types = helper.getLevel().registryAccess().registryOrThrow(Registries.DIMENSION_TYPE);
        DimensionType overworld = types.getOrThrow(BuiltinDimensionTypes.OVERWORLD);
        DimensionType nether = types.getOrThrow(BuiltinDimensionTypes.NETHER);
        check(helper, overworld, 0, 0, 0, SpawnDanger.NOW); // a cave
        check(helper, overworld, 1, 0, 0, SpawnDanger.NONE);
        check(helper, overworld, 0, 15, 0, SpawnDanger.AT_NIGHT);
        check(helper, overworld, 0, 15, 11, SpawnDanger.NOW);
        check(helper, overworld, 1, 15, 11, SpawnDanger.NONE);
        check(helper, nether, 7, 0, 0, SpawnDanger.NOW);
        check(helper, nether, 12, 0, 0, SpawnDanger.NONE);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, DimensionType type, int block, int sky, int darken, SpawnDanger wanted) {
        SpawnDanger danger = SpawnDanger.of(type, block, sky, darken);
        helper.assertTrue(danger == wanted, "Block light " + block + ", sky light " + sky + " - " + darken + ": " + danger);
    }
}
