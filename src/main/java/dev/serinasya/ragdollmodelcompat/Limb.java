package dev.serinasya.ragdollmodelcompat;

import org.joml.Quaternionf;
import org.joml.Vector3f;

final class Limb {
    static final float LAG = 0.09f;
    private static final float CALM = (float) Math.toRadians(60);
    private static final float WILD = (float) Math.toRadians(240);
    private static final float TURN_SPEED = (float) Math.toRadians(260);
    private static final float TWIST = (float) Math.toRadians(45);

    private final boolean arm;
    private final int side;
    private final Vector3f relaxed;
    private Vector3f dir;
    private Vector3f loose;
    private float twist;
    private float spin;

    Limb(boolean arm, int side) {
        this.arm = arm;
        this.side = side;
        this.relaxed = arm ? new Vector3f(0.6f * side, 0.6f, -0.5f).normalize() : new Vector3f(0.15f * side, 0.95f, -0.2f).normalize();
    }

    Quaternionf follow(Quaternionf body, float seconds) {
        Vector3f now = JointLimits.direction(body);
        if (loose != null && seconds > 0.0f) spin += (loose.angle(now) / seconds - spin) * ease(seconds, 0.3f);
        loose = now;
        float wild = Math.clamp((spin - CALM) / (WILD - CALM), 0.0f, 1.0f) * 0.8f;
        Vector3f want = turn(limit(now), relaxed, wild, 4.0f);

        Quaternionf rest = JointLimits.pointing(want, side).conjugate().rotateTo(now, want).mul(body);
        float wantTwist = TWIST * (1.0f - wild) * (float) Math.sin(2.0 * Math.atan2(rest.y, rest.w));
        if (dir == null) {
            dir = want;
            twist = wantTwist;
        } else {
            float ease = ease(seconds, LAG), max = TURN_SPEED * seconds;
            dir = limit(turn(dir, want, ease, max));
            twist += Math.clamp((wantTwist - twist) * ease, -max, max);
        }
        return JointLimits.pointing(dir, side).rotateY(twist);
    }

    static float ease(float seconds, float lag) {
        return 1.0f - (float) Math.exp(-seconds / lag);
    }

    private Vector3f turn(Vector3f from, Vector3f to, float part, float max) {
        Vector3f axis = from.cross(to, new Vector3f());
        if (axis.lengthSquared() < 1.0e-6f) {
            if (from.dot(to) > 0.0f) return new Vector3f(to);
            axis.set(0, 0, side);
        }
        float angle = Math.min(from.angle(to) * part, max);
        return new Quaternionf().rotationAxis(angle, axis.normalize()).transform(new Vector3f(from));
    }

    private Vector3f limit(Vector3f v) {
        return arm ? JointLimits.arm(v, side) : JointLimits.leg(v, side);
    }
}
