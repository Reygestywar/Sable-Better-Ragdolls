package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class MobLimit {
    private static final Set<LivingEntity> LAUNCHED = new HashSet<>();
    private static final Set<UUID> DOWN = new HashSet<>();
    private static int countedAt = -1;

    private MobLimit() {}

    public static boolean hasRoom(ServerLevel level, LivingEntity mob) {
        int max = CommonConfig.MAX_MOBS.get();
        if (max >= CommonConfig.NO_LIMIT) return true;
        MinecraftServer server = level.getServer();
        if (countedAt != server.getTickCount()) {
            countedAt = server.getTickCount();
            count(server);
        }
        return DOWN.size() < max;
    }

    public static void launched(LivingEntity mob) {
        if (CommonConfig.MAX_MOBS.get() >= CommonConfig.NO_LIMIT) return;
        LAUNCHED.add(mob);
        DOWN.add(mob.getUUID());
    }

    private static void count(MinecraftServer server) {
        DOWN.clear();
        LAUNCHED.removeIf(mob -> mob.isRemoved() || !RagdollAPI.isMobRagdolled(mob));
        for (LivingEntity mob : LAUNCHED) DOWN.add(mob.getUUID());
        for (ServerLevel level : server.getAllLevels()) {
            SubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container == null) continue;
            for (SubLevel sub : container.getAllSubLevels()) {
                if (sub.isRemoved() || !RagdollPieces.isPiece(sub)) continue;
                if (level.getBlockEntity(sub.getPlot().getCenterBlock()) instanceof MobRagdollPartBlockEntity part && part.sourceEntityId() != null) {
                    DOWN.add(part.sourceEntityId());
                }
            }
        }
    }

    public static void clear() {
        LAUNCHED.clear();
        DOWN.clear();
        countedAt = -1;
    }
}
