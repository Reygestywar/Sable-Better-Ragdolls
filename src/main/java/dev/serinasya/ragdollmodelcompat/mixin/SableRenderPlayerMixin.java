package dev.serinasya.ragdollmodelcompat.mixin;

import dev.leo.sableplayerragdoll.neoforge.client.RagdollCameraHelper;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RagdollCameraHelper.class, remap = false)
public abstract class SableRenderPlayerMixin {
    @Inject(method = "onRenderPlayer(Lnet/neoforged/neoforge/client/event/RenderPlayerEvent$Pre;)V",
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void rmc$skipDuringOwnDraw(RenderPlayerEvent.Pre event, CallbackInfo ci) {
        if (WholeBodyRenderer.drawing) {
            WholeBodyRenderer.sableHandlerSkipped = true;
            ci.cancel();
        }
    }
}
