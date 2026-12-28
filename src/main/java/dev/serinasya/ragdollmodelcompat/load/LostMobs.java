package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class LostMobs {
    private static final int CHECK_TICKS = 20;
    private static final int LONG_TICKS = 600;
    private static final double STILL = 0.5;
    private static final Map<LivingEntity, Rest> LOST = new HashMap<>();

    private record Rest(int ticks, int calm, Vec3 from) {}

    private LostMobs() {}

    public static void loaded(Entity entity) {
        if (entity instanceof Mob mob && (mob.isNoAi() || RagdollAPI.isMobRagdolled(mob))) add(mob);
    }

    public static void withoutPieces(ServerLevel level, UUID id) {
        if (level.getEntity(id) instanceof LivingEntity mob && mob.isAlive()) add(mob);
    }

    public static void withoutPieces(LivingEntity mob) {
        if (mob.isAlive() && RagdollAPI.isMobRagdolled(mob)) add(mob);
    }

    private static void add(LivingEntity mob) {
        LOST.putIfAbsent(mob, new Rest(0, 0, mob.position()));
    }

    public static void tick(int serverTick) {
        if (LOST.isEmpty() || serverTick % CHECK_TICKS != 0) return;
        for (LivingEntity mob : List.copyOf(LOST.keySet())) {
            Rest rest = LOST.get(mob);
            int ticks = rest.ticks() + CHECK_TICKS;
            boolean still = mob.position().closerThan(rest.from(), STILL);
            rest = new Rest(ticks, still ? rest.calm() + 1 : 0, mob.position());
            boolean down = !mob.isRemoved() && RagdollAPI.isMobRagdolled(mob);
            if (!mob.isRemoved() && ticks < LONG_TICKS && (!down || rest.calm() < 2)) {
                LOST.put(mob, rest);
                continue;
            }
            LOST.remove(mob);
            if (down) getUp(mob);
        }
    }

    private static void getUp(LivingEntity mob) {
        try {
            RagdollAPI.releaseMob(mob);
        } catch (Throwable t) {
            RagdollModelCompatCommon.LOG.debug("{} could not get up", mob.getType().toShortString(), t);
        }
    }

    public static void clear() {
        LOST.clear();
    }
}
