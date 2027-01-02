package dev.fabmods.core.compat.corequests;

import dev.fabmods.core.worldinfo.WorldInfoSettings;
import dev.nightbeam.corerpg.quests.progress.TeamProgress;
import dev.nightbeam.corerpg.quests.server.ServerQuests;
import dev.nightbeam.corerpg.quests.team.Team;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Which stage of the modpack the party of a player is in, by its quest book. Call only when the quest book is loaded. */
public final class QuestStages {
    private QuestStages() {
    }

    public static Optional<Component> current(ServerPlayer player, WorldInfoSettings settings) {
        ServerQuests quests = ServerQuests.getOrNull();
        Team team = quests == null ? null : quests.teamOf(player);
        return team == null ? Optional.empty() : current(team, quests.progress(team), settings);
    }

    public static Optional<Component> current(Team team, TeamProgress progress, WorldInfoSettings settings) {
        return settings.currentStage(stage -> stage.stage().map(team::hasStage).orElse(true)
                && stage.quest().map(progress::isQuestCompleted).orElse(true));
    }
}
