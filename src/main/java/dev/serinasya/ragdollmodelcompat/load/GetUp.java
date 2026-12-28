package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.mob.api.MobRagdollSession;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class GetUp {
    private static final int CHECK_TICKS = 60;
    private static final int LONG_TICKS = 600;
    private static final double SLOW = 0.5;
    private static final double FAST = 4;
    private static final Map<LivingEntity, Rest> RESTS = new WeakHashMap<>();

    private record Rest(long since, Vec3 from, boolean calm) {}

    private GetUp() {}

    public static Vec3 speed(MobRagdollSession session, Vec3 measured) {
        LivingEntity mob = session.entity();
        long now = session.elapsedTicks();
        boolean longDown = now > LONG_TICKS;
        Rest rest = RESTS.get(mob);
        if (rest == null || now < rest.since() || !longDown && measured.lengthSqr() > FAST * FAST) {
            RESTS.put(mob, new Rest(now, mob.position(), false));
            return measured;
        }
        long passed = now - rest.since();
        if (passed >= CHECK_TICKS) {
            double moved = mob.position().distanceTo(rest.from()) * 20 / passed;
            rest = new Rest(now, mob.position(), moved < (longDown ? FAST : SLOW));
            RESTS.put(mob, rest);
        }
        return rest.calm() ? Vec3.ZERO : measured;
    }

    public static void clear() {
        RESTS.clear();
    }
}
