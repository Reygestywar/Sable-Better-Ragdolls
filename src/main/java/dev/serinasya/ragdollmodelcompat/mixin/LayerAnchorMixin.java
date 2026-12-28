package dev.serinasya.ragdollmodelcompat.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class LayerAnchorMixin {
    @Inject(method = "translateAndRotate", at = @At("TAIL"), require = 0)
    private void rmc$onlyOnItsPiece(PoseStack pose, CallbackInfo ci) {
        if (RestShape.belongsElsewhere((ModelPart) (Object) this)) pose.last().pose().scale(0f);
    }
}
