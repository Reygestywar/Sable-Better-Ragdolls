package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Particle.class, priority = 1500)
public abstract class ParticleMixin {
    @WrapMethod(method = "move(DDD)V", require = 0)
    private void rmc$move(double x, double y, double z, Operation<Void> original) {
        if (!CommonConfig.smooth()) {
            original.call(x, y, z);
            return;
        }
        RagdollPieces.beginThrough();
        try {
            original.call(x, y, z);
        } finally {
            RagdollPieces.endThrough();
        }
    }

    @WrapMethod(method = "getLightColor(F)I", require = 0)
    private int rmc$light(float partialTick, Operation<Integer> original) {
        if (!CommonConfig.smooth()) return original.call(partialTick);
        RagdollPieces.beginThrough();
        try {
            return original.call(partialTick);
        } finally {
            RagdollPieces.endThrough();
        }
    }
}
