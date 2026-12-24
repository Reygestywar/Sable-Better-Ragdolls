package dev.serinasya.ragdollmodelcompat.load;

import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.util.ArrayDeque;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.Entity;

public final class LaunchQueue {
    private record Waiting(Entity entity, BooleanSupplier build) {}
    private static final ArrayDeque<Waiting> QUEUE = new ArrayDeque<>();
    private static long spent;
    private static long tickStart;
    private static double tickMillis;
    private static int pause;

    private LaunchQueue() {}

    public static boolean submit(Entity entity, BooleanSupplier build) {
        if (!CommonConfig.smooth()) return build.getAsBoolean();
        if (QUEUE.isEmpty() && pause() == 0 && spent < budget()) return timed(build);
        QUEUE.add(new Waiting(entity, build));
        return true;
    }

    public static void tick() {
        tickStart = System.nanoTime();
        spent = 0;
        int turns = pause();
        if (turns > 0 && pause++ < turns) return;
        pause = 0;
        boolean first = true;
        while (!QUEUE.isEmpty() && (first || turns == 0 && spent < budget())) {
            Waiting w = QUEUE.poll();
            if (w.entity.isRemoved()) continue;
            first = false;
            try {
                timed(w.build);
            } catch (RuntimeException e) {
                RagdollModelCompatCommon.LOG.warn("A delayed mob ragdoll could not be built, the mob stays as it is", e);
            }
        }
    }

    public static void tickEnd() {
        tickMillis += ((System.nanoTime() - tickStart) / 1e6 - tickMillis) * 0.2;
    }

    private static int pause() {
        double late = tickMillis - CommonConfig.CALM_MILLIS.get();
        return late <= 0 || !CommonConfig.smooth() ? 0 : Math.min(10, 1 + (int) (late / 10));
    }

    public static void clear() {
        QUEUE.clear();
        spent = 0;
        pause = 0;
        tickMillis = 0;
    }

    private static long budget() {
        return (long) (CommonConfig.LAUNCH_MILLIS.get() * 1_000_000L);
    }

    private static boolean timed(BooleanSupplier build) {
        long start = System.nanoTime();
        try {
            return build.getAsBoolean();
        } finally {
            spent += System.nanoTime() - start;
        }
    }
}
