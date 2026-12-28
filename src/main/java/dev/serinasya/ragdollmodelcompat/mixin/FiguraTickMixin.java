package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.LookHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.figuramc.figura.avatar.AvatarManager", remap = false)
public abstract class FiguraTickMixin {
    @Inject(method = "tickLoadedAvatars()V", at = @At("HEAD"), require = 0)
    private static void rmc$hideLook(CallbackInfo ci) {
        LookHider.hideAll();
    }

    @Inject(method = "tickLoadedAvatars()V", at = @At("RETURN"), require = 0)
    private static void rmc$showLook(CallbackInfo ci) {
        LookHider.showAll();
    }
}
