package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = GroundPathNavigation.class, priority = 1500)
public abstract class GroundPathNavigationMixin {
    @WrapMethod(method = "createPath(Lnet/minecraft/world/entity/Entity;I)Lnet/minecraft/world/level/pathfinder/Path;", require = 0)
    private Path rmc$pathInTheWorld(Entity target, int accuracy, Operation<Path> original) {
        if (!CommonConfig.smooth()) return original.call(target, accuracy);
        RagdollPieces.beginPath();
        try {
            return original.call(target, accuracy);
        } finally {
            RagdollPieces.endPath();
        }
    }
}
