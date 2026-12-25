package soulskin;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import soulskin.mixin.ChunkMapInvoker;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Follows the datapack: a player tagged soul.host looks like the soul.victim with the same soul.sid. */
public final class Disguises {
    public static final Map<UUID, GameProfile> ACTIVE = new ConcurrentHashMap<>();

    public static void tick(MinecraftServer server) {
        PlayerList list = server.getPlayerList();
        ACTIVE.keySet().removeIf(id -> list.getPlayer(id) == null);
        Objective sid = server.getScoreboard().getObjective("soul.sid");
        if (sid == null) return;

        for (ServerPlayer player : List.copyOf(list.getPlayers())) {
            if (!player.isAlive()) continue;
            GameProfile wanted = null;
            if (player.getTags().contains("soul.host")) {
                ServerPlayer target = findTarget(server, sid, player);
                if (target != null) wanted = target.getGameProfile();
            }
            GameProfile current = ACTIVE.get(player.getUUID());
            if (wanted == null && current == null) continue;
            if (wanted != null && wanted.equals(current)) continue;

            if (wanted == null) ACTIVE.remove(player.getUUID());
            else ACTIVE.put(player.getUUID(), wanted);
            refresh(server, player);
        }
    }

    private static ServerPlayer findTarget(MinecraftServer server, Objective sid, ServerPlayer host) {
        ReadOnlyScoreInfo mine = server.getScoreboard().getPlayerScoreInfo(host, sid);
        if (mine == null) return null;
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (other == host || !other.getTags().contains("soul.victim")) continue;
            ReadOnlyScoreInfo theirs = server.getScoreboard().getPlayerScoreInfo(other, sid);
            if (theirs != null && theirs.value() == mine.value()) return other;
        }
        return null;
    }

    /** Makes every client, including your own, rebuild this player with the new skin and name. */
    private static void refresh(MinecraftServer server, ServerPlayer player) {
        PlayerList list = server.getPlayerList();
        ServerLevel level = player.level();
        ChunkMapInvoker chunks = (ChunkMapInvoker) level.getChunkSource().chunkMap;
        player.stopRiding();

        list.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
        list.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)));

        chunks.soulskin$removeEntity(player);
        player.connection.send(new ClientboundRespawnPacket(player.createCommonSpawnInfo(level), ClientboundRespawnPacket.KEEP_ALL_DATA));
        chunks.soulskin$addEntity(player);

        player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        list.sendLevelInfo(player, level);
        list.sendPlayerPermissionLevel(player);
        list.sendAllPlayerInfo(player);
        list.sendActivePlayerEffects(player);
        player.onUpdateAbilities();
    }
}
