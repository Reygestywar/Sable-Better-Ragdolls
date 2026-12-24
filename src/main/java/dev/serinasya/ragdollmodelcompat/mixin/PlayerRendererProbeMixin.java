package dev.serinasya.ragdollmodelcompat.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import dev.serinasya.ragdollmodelcompat.compat.YsmProbe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererProbeMixin {
    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), require = 0)
    private void rmc$probe(AbstractClientPlayer player, float yaw, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (YsmProbe.probing) YsmProbe.vanillaRan = true;
    }

    @Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void rmc$noTag(AbstractClientPlayer player, Component name, PoseStack poseStack,
                           MultiBufferSource buffer, int light, float partialTick, CallbackInfo ci) {
        if (WholeBodyRenderer.drawing) ci.cancel();
    }
}
