package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.api.PlayerlessDespawnRule;
import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.leo.sableplayerragdoll.physics.RagdollSeatingHelper;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;

public final class LostPlayers {
    private static final int CHECK_TICKS = 20;
    private static final Set<UUID> AWAY = new HashSet<>();

    private LostPlayers() {}

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % CHECK_TICKS != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            try {
                check(player);
            } catch (Throwable t) {
                complain(player, t);
            }
        }
    }

    public static void beforeTravel(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.getVehicle() instanceof RagdollSeatEntity)) return;
        try {
            release(player);
        } catch (Throwable t) {
            complain(player, t);
        }
    }

    private static void check(ServerPlayer player) {
        UUID id = player.getUUID();
        if (player.getVehicle() instanceof RagdollSeatEntity || !player.isAlive()) {
            AWAY.remove(id);
            return;
        }
        if (player.isInvisible()) RagdollSeatingHelper.restoreVisibility(player);
        if (!RagdollAPI.isRagdolled(player)) AWAY.remove(id);
        else if (!AWAY.add(id)) release(player);
    }

    private static void release(ServerPlayer player) {
        RagdollAPI.detachActive(player, PlayerlessDespawnRule.afterTicks(1));
    }

    private static void complain(ServerPlayer player, Throwable t) {
        RagdollModelCompatCommon.LOG.debug("{} could not leave the ragdoll", player.getScoreboardName(), t);
    }

    public static void clear() {
        AWAY.clear();
    }
}
