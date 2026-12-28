package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.RagdollShadows;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shadows.ShadowRenderer", remap = false)
public abstract class IrisShadowMixin {
    @Inject(method = {"renderEntities", "renderPlayerEntity"}, at = @At("RETURN"), require = 0)
    private void rmc$ragdolls(CallbackInfoReturnable<Integer> cir, @Local(argsOnly = true) MultiBufferSource.BufferSource buffer,
                              @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true) float partialTick,
                              @Local(argsOnly = true, ordinal = 0) double x, @Local(argsOnly = true, ordinal = 1) double y,
                              @Local(argsOnly = true, ordinal = 2) double z) {
        RagdollShadows.draw(pose, buffer, partialTick, x, y, z);
    }
}
