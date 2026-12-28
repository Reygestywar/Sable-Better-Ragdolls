package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.mob.MobRagdollAssembly.PartSpawn;
import java.util.List;

public final class EmptyPieces {
    private EmptyPieces() {}

    public static List<?> without(List<?> parts) {
        try {
            List<?> solid = parts.stream().filter(p -> !(p instanceof PartSpawn part) || !part.quads().isEmpty()).toList();
            return solid.isEmpty() || solid.size() == parts.size() ? parts : solid;
        } catch (LinkageError e) {
            return parts;
        }
    }
}
