package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.LookHider;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch", remap = false)
public abstract class EpicFightLookMixin {
    @Inject(method = "preTick()V", at = @At("HEAD"), require = 0)
    private void rmc$hideLook(CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) LookHider.hideAll();
    }

    @Inject(method = "preTick()V", at = @At("RETURN"), require = 0)
    private void rmc$showLook(CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) LookHider.showAll();
    }
}
