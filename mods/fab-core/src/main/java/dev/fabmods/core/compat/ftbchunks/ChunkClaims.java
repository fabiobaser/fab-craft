package dev.fabmods.core.compat.ftbchunks;

import dev.fabmods.core.worldinfo.WorldInfoPayload.Claim;
import dev.ftb.mods.ftbchunks.api.ChunkTeamData;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.FTBChunksProperties;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/** Who has claimed a chunk with FTB Chunks. Call only when that mod is loaded, and on the server. */
public final class ChunkClaims {
    public static final String MOD_ID = "ftbchunks";

    private ChunkClaims() {
    }

    /** The claim as the player may see it: one that its team hides from the player counts as none, as on the map of FTB Chunks. */
    public static Optional<Claim> at(ServerPlayer player, ChunkPos pos) {
        if (!FTBChunksAPI.api().isManagerLoaded()) {
            return Optional.empty();
        }
        ClaimedChunk chunk = FTBChunksAPI.api().getManager().getChunk(new ChunkDimPos(player.level().dimension(), pos.x, pos.z));
        if (chunk == null) {
            return Optional.of(Claim.NONE);
        }
        ChunkTeamData team = chunk.getTeamData();
        if (team.shouldHideClaims() && !team.canPlayerUse(player, FTBChunksProperties.CLAIM_VISIBILITY)) {
            return Optional.of(Claim.NONE);
        }
        return Optional.of(new Claim(Optional.of(team.getTeam().getColoredName()), chunk.isForceLoaded()));
    }
}
