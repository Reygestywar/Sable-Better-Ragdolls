package dev.serinasya.ragdollmodelcompat;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class JointLimits {
    private static final Vector3f DOWN = new Vector3f(0, 1, 0);

    private JointLimits() {}

    public static Vector3f arm(Vector3f dir, int side) {
        float down = Math.max(dir.y, -0.6f);
        float back = Math.min(dir.z, 0.64f);
        float across = Math.clamp((-back - 0.3f) / 0.5f, 0.0f, 1.0f);
        float out = Math.max(dir.x * side, 0.1f - 0.6f * across);
        if (down != dir.y) out = Math.max(out, root(1.0f - down * down - back * back));
        else down = Math.copySign(root(1.0f - out * out - back * back), down);
        return new Vector3f(out * side, down, back).normalize();
    }

    public static Vector3f leg(Vector3f dir, int side) {
        float down = Math.max(dir.y, -0.2f);
        float back = Math.min(dir.z, 0.57f);
        float out = Math.max(dir.x * side, -0.15f);
        if (down != dir.y) back = Math.min(back, -root(1.0f - down * down - out * out));
        else down = Math.copySign(root(1.0f - out * out - back * back), down);
        return new Vector3f(out * side, Math.max(down, -0.2f), back).normalize();
    }

    private static float root(float v) {
        return (float) Math.sqrt(Math.max(0.0f, v));
    }

    public static Quaternionf neck(Quaternionf head) {
        Vector3f e = angles(head);
        return new Quaternionf().rotationZYX(clamp(e.z, 35), clamp(e.y, 70), clamp(e.x, 60));
    }

    public static Quaternionf pointing(Vector3f dir, int side) {
        Vector3f relaxed = new Vector3f(0.6f * side, 0.6f, -0.5f).normalize();
        return new Quaternionf().rotationTo(relaxed, dir).mul(new Quaternionf().rotationTo(DOWN, relaxed));
    }

    public static Vector3f direction(Quaternionf limb) {
        return limb.transform(new Vector3f(DOWN));
    }

    public static Vector3f angles(Quaternionf q) {
        float sin = Math.clamp(2.0f * (q.w * q.y - q.x * q.z), -1.0f, 1.0f);
        return new Vector3f((float) Math.atan2(2.0f * (q.y * q.z + q.w * q.x), 1.0f - 2.0f * (q.x * q.x + q.y * q.y)),
                (float) Math.asin(sin),
                (float) Math.atan2(2.0f * (q.x * q.y + q.w * q.z), 1.0f - 2.0f * (q.y * q.y + q.z * q.z)));
    }

    private static float clamp(float angle, float degrees) {
        float max = (float) Math.toRadians(degrees);
        return Math.clamp(angle, -max, max);
    }
}
