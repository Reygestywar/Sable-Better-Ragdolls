package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Entity.class, priority = 1500)
public abstract class EntityThroughMixin {
    @WrapMethod(method = "updateInWaterStateAndDoFluidPushing()Z", require = 0)
    private boolean rmc$noWaterInRagdolls(Operation<Boolean> original) {
        if (!CommonConfig.smooth()) return original.call();
        RagdollPieces.beginThrough();
        try {
            return original.call();
        } finally {
            RagdollPieces.endThrough();
        }
    }

    @WrapMethod(method = {"updateFluidOnEyes()V", "checkInsideBlocks()V"}, require = 0)
    private void rmc$nothingInRagdolls(Operation<Void> original) {
        if (!CommonConfig.smooth()) {
            original.call();
            return;
        }
        RagdollPieces.beginThrough();
        try {
            original.call();
        } finally {
            RagdollPieces.endThrough();
        }
    }
}
