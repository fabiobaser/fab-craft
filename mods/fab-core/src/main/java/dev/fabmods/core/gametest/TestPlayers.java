package dev.fabmods.core.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/**
 * Players with a connection to nowhere. Not in the world and not logged in, unlike the helper's mock players: those see
 * each other, and then Mekanism and FTB Economy send them payloads they cannot take.
 */
final class TestPlayers {
    private TestPlayers() {
    }

    static ServerPlayer create(ServerLevel level, BlockPos pos) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "fabcore-test"), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND), player, cookie); // sets player.connection
        player.setPos(pos.getCenter());
        return player;
    }
}
