package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer", remap = false)
public abstract class MobRagdollRendererMixin {
    @WrapMethod(method = "render(Ldev/leo/sableplayerragdoll/mob/block/entity/MobRagdollPartBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            require = 0, remap = false)
    private void rmc$rememberParts(MobRagdollPartBlockEntity part, float partialTick, PoseStack pose, MultiBufferSource buffer,
                                   int light, int overlay, Operation<Void> original) {
        FieldCache.beginPiece();
        try {
            original.call(part, partialTick, pose, buffer, light, overlay);
        } finally {
            FieldCache.endPiece();
        }
    }
}
