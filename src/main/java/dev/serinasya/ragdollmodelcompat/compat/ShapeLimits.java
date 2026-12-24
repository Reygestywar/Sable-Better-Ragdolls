package dev.serinasya.ragdollmodelcompat.compat;

import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.util.HashSet;
import java.util.Set;

public final class ShapeLimits {
    private static final int MAX_PIECES = 64;
    private static final int MAX_NAMES = 64;
    private static final int MAX_FACES = 128;
    private static final int MAX_NAME_LENGTH = 128;
    private static final Set<String> TOLD = new HashSet<>();

    private ShapeLimits() {}

    public static boolean tooDetailed(MobRagdollSpawnPacket shape) {
        if (fits(shape)) return false;
        if (TOLD.add(shape.entityType())) {
            RagdollModelCompatCommon.LOG.info("{} is too detailed for a ragdoll and stays on its feet", shape.entityType());
        }
        return true;
    }

    private static boolean fits(MobRagdollSpawnPacket shape) {
        if (shape.parts().size() > MAX_PIECES) return false;
        for (var piece : shape.parts()) {
            if (piece.keepPartNames().size() > MAX_NAMES || piece.quads().size() > MAX_FACES) return false;
            for (var face : piece.quads()) if (face.vertices().size() > 4) return false;
            for (String name : piece.keepPartNames()) if (name.length() > MAX_NAME_LENGTH) return false;
        }
        return true;
    }
}
