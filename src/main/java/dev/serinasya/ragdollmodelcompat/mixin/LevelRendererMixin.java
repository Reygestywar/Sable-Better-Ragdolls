package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.LookHider;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 900)
public abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"), require = 0)
    private void rmc$hideLook(CallbackInfo ci) {
        LookHider.hideAll();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"), require = 0)
    private void rmc$showLook(CallbackInfo ci) {
        LookHider.showAll();
    }
}
