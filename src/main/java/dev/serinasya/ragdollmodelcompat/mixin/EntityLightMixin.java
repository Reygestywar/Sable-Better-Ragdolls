package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = EntityRenderer.class, priority = 1500)
public abstract class EntityLightMixin<T extends Entity> {
    @WrapMethod(method = "getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I", require = 0)
    private int rmc$lightWithoutRagdolls(T entity, float partialTick, Operation<Integer> original) {
        if (!CommonConfig.smooth()) return original.call(entity, partialTick);
        RagdollPieces.beginThrough();
        try {
            return original.call(entity, partialTick);
        } finally {
            RagdollPieces.endThrough();
        }
    }
}
