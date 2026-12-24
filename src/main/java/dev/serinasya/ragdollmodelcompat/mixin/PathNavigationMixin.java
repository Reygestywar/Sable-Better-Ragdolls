package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = PathNavigation.class, priority = 1500)
public abstract class PathNavigationMixin {
    @WrapMethod(method = "createPath(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", require = 0)
    private Path rmc$pathInTheWorld(Set<BlockPos> targets, int range, boolean above, int accuracy, float follow, Operation<Path> original) {
        if (!CommonConfig.smooth()) return original.call(targets, range, above, accuracy, follow);
        RagdollPieces.beginPath();
        try {
            return original.call(targets, range, above, accuracy, follow);
        } finally {
            RagdollPieces.endPath();
        }
    }
}
