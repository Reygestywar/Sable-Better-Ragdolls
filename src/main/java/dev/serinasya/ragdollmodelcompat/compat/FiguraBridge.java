package dev.serinasya.ragdollmodelcompat.compat;

import java.util.UUID;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;

public final class FiguraBridge {
    private FiguraBridge() {}

    public static boolean hasAvatar(UUID id) {
        try {
            if (AvatarManager.panic) return false;
            Avatar a = AvatarManager.getAvatarForPlayer(id);
            return a != null && a.renderer != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
