package dev.serinasya.ragdollmodelcompat;

import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class LimbPose {
    private static final long MAX_AGE_TICKS = 10L;
    private static final float FORGET_SECONDS = 0.5f;
    private static final Quaternionf MODEL_FRAME = new Quaternionf().rotationX((float) Math.PI);

    private static final class Parts {
        final EnumMap<BodyPart, Quaternionf> rotations = new EnumMap<>(BodyPart.class);
        final EnumMap<BodyPart, Long> seen = new EnumMap<>(BodyPart.class);
        final EnumMap<BodyPart, Limb> limbs = new EnumMap<>(BodyPart.class);
        final Quaternionf neck = new Quaternionf();
        Bends last;
        long drawnAt;
    }

    public record Bends(Quaternionf head, Quaternionf leftArm, Quaternionf rightArm, Quaternionf leftLeg, Quaternionf rightLeg) {}

    private static final Map<UUID, Parts> PARTS = new HashMap<>();

    public static UUID applyTo;
    public static Bends applying;

    private LimbPose() {}

    public static void record(UUID owner, BodyPart part, Matrix4f pose, long gameTime) {
        Parts p = PARTS.computeIfAbsent(owner, k -> new Parts());
        Quaternionf q = p.rotations.computeIfAbsent(part, k -> new Quaternionf());
        pose.getNormalizedRotation(q);
        p.seen.put(part, gameTime);
    }

    public static Bends bends(UUID owner, long gameTime) {
        Parts p = PARTS.get(owner);
        if (p == null || !fresh(p, BodyPart.TORSO, gameTime)) return null;
        long now = System.nanoTime();
        float seconds = (now - p.drawnAt) / 1.0e9f;
        p.drawnAt = now;
        boolean start = p.limbs.isEmpty() || seconds > FORGET_SECONDS;
        if (start) {
            p.limbs.put(BodyPart.LEFT_ARM, new Limb(true, 1));
            p.limbs.put(BodyPart.RIGHT_ARM, new Limb(true, -1));
            p.limbs.put(BodyPart.LEFT_LEG, new Limb(false, 1));
            p.limbs.put(BodyPart.RIGHT_LEG, new Limb(false, -1));
        }
        seconds = Math.min(seconds, 0.1f);
        Quaternionf head = JointLimits.neck(relative(p, BodyPart.HEAD, gameTime));
        if (start) p.neck.set(head);
        else p.neck.slerp(head, Limb.ease(seconds, Limb.LAG));
        return p.last = new Bends(new Quaternionf(p.neck), bend(p, BodyPart.LEFT_ARM, gameTime, seconds),
                bend(p, BodyPart.RIGHT_ARM, gameTime, seconds), bend(p, BodyPart.LEFT_LEG, gameTime, seconds),
                bend(p, BodyPart.RIGHT_LEG, gameTime, seconds));
    }

    public static Bends last(UUID owner, long gameTime) {
        Parts p = PARTS.get(owner);
        return p == null || !fresh(p, BodyPart.TORSO, gameTime) ? null : p.last;
    }

    private static Quaternionf bend(Parts p, BodyPart part, long gameTime, float seconds) {
        return p.limbs.get(part).follow(relative(p, part, gameTime), seconds);
    }

    private static boolean fresh(Parts p, BodyPart part, long gameTime) {
        Long t = p.seen.get(part);
        return t != null && Math.abs(gameTime - t) <= MAX_AGE_TICKS;
    }

    private static Quaternionf relative(Parts p, BodyPart part, long gameTime) {
        if (!fresh(p, part, gameTime)) return new Quaternionf();
        Quaternionf rel = new Quaternionf(p.rotations.get(BodyPart.TORSO)).conjugate().mul(p.rotations.get(part));
        Quaternionf model = new Quaternionf(MODEL_FRAME).mul(rel).mul(MODEL_FRAME).normalize();
        return model.isFinite() ? model : new Quaternionf();
    }

    public static void forgetAll() {
        PARTS.clear();
    }
}
