package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = LivingEntity.class, priority = 1500)
public abstract class SightMixin {
    @WrapMethod(method = "hasLineOfSight(Lnet/minecraft/world/entity/Entity;)Z", require = 0)
    private boolean rmc$lookOverRagdolls(Entity target, Operation<Boolean> original) {
        if (!CommonConfig.smooth()) return original.call(target);
        RagdollPieces.beginThrough();
        try {
            return original.call(target);
        } finally {
            RagdollPieces.endThrough();
        }
    }

    @WrapMethod(method = "onClimbable()Z", require = 0)
    private boolean rmc$noLadderInRagdolls(Operation<Boolean> original) {
        if (!CommonConfig.smooth()) return original.call();
        RagdollPieces.beginThrough();
        try {
            return original.call();
        } finally {
            RagdollPieces.endThrough();
        }
    }
}
