package dev.fabmods.core.compat.corequests;

import dev.ftb.mods.ftblibrary.integration.stages.StageHelper;
import dev.nightbeam.corerpg.quests.api.CoreQuestsEvents;
import dev.nightbeam.corerpg.quests.server.ServerQuests;
import dev.nightbeam.corerpg.quests.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Connects the quest book of Core RPG - Quests Engine with the mods of FTB: the {@link CoinReward}, and the stages. Its
 * stages belong to a team and are known only to itself, while the offers of the Vending Machine ask for a game stage of
 * the player (FTB Library), so every member of the team gets the team's stages as game stages. Call only when both mods
 * are loaded.
 */
public final class QuestBook {
    public static final String MOD_ID = "corerpg_quests";

    private QuestBook() {
    }

    public static void register() {
        CoinReward.register();
        CoreQuestsEvents.STAGE_CHANGED.register(QuestBook::onStageChanged);
        CoreQuestsEvents.PLAYER_TEAM_CHANGED.register((player, from, to) -> giveStages(player, to));
        // Low: after the quest book has given a new player a team. For members who were offline when the stage came.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer player && ServerQuests.get() != null) {
                giveStages(player, ServerQuests.get().teamOf(player));
            }
        });
    }

    private static void onStageChanged(Team team, String stage, boolean added) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        for (ServerPlayer player : team.onlineMembers(server)) {
            if (added) {
                giveStages(player, team);
            } else {
                StageHelper.getInstance().getProvider().remove(player, stage);
            }
        }
    }

    /** Gives the player the stages of the team that are still missing. */
    public static void giveStages(ServerPlayer player, Team team) {
        var stages = StageHelper.getInstance().getProvider();
        for (String stage : team.stages()) {
            if (!stages.has(player, stage)) {
                stages.add(player, stage);
            }
        }
    }
}
