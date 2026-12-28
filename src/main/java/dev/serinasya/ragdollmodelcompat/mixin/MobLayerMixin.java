package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.entity.layers.HorseArmorLayer;
import net.minecraft.client.renderer.entity.layers.LlamaDecorLayer;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.client.renderer.entity.layers.WolfArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HorseArmorLayer.class, SaddleLayer.class, LlamaDecorLayer.class, WolfArmorLayer.class, EnergySwirlLayer.class})
public abstract class MobLayerMixin {
    @Inject(method = "render", require = 0, at = @At(value = "INVOKE", target = "renderToBuffer"))
    private void rmc$samePoseAsPiece(CallbackInfo ci) {
        RestShape.restLayer(this);
    }
}
