package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.SeatHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch", remap = false)
public abstract class EpicFightMotionMixin {
    @Inject(method = "updateMotion(Z)V", at = @At("HEAD"), require = 0)
    private void rmc$noSeat(boolean considerInaction, CallbackInfo ci) {
        SeatHider.epicFightMotion = true;
    }

    @Inject(method = "updateMotion(Z)V", at = @At("RETURN"), require = 0)
    private void rmc$seatAgain(boolean considerInaction, CallbackInfo ci) {
        SeatHider.epicFightMotion = false;
    }
}
