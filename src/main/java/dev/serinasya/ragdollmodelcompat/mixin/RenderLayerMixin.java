package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderLayer.class)
public abstract class RenderLayerMixin {
    @Inject(method = "coloredCutoutModelCopyLayerRender", require = 0, at = @At(value = "INVOKE", target = "renderColoredCutoutModel"))
    private static void rmc$samePoseAsPiece(CallbackInfo ci, @Local(argsOnly = true, ordinal = 1) EntityModel<?> model) {
        RestShape.rest(model);
    }
}
