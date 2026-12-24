package dev.serinasya.ragdollmodelcompat.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollPartBlockEntityRenderer;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RagdollPartBlockEntityRenderer.class, remap = false)
public abstract class RagdollPartRendererMixin {
    @Inject(method = "render(Ldev/leo/sableplayerragdoll/block/entity/RagdollPartBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void rmc$render(RagdollPartBlockEntity be, float partialTick, PoseStack poseStack,
                            MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        WholeBodyRenderer.handle(be, partialTick, poseStack, buffer, light, ci);
    }
}
