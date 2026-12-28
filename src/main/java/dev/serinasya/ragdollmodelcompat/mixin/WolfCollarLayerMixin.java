package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.serinasya.ragdollmodelcompat.compat.PlainMobModels;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WolfCollarLayer.class)
public abstract class WolfCollarLayerMixin extends RenderLayer<Wolf, WolfModel<Wolf>> {
    private WolfCollarLayerMixin(RenderLayerParent<Wolf, WolfModel<Wolf>> parent) {
        super(parent);
    }

    @WrapOperation(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/WolfCollarLayer;getParentModel()Lnet/minecraft/client/model/EntityModel;"))
    private EntityModel<Wolf> rmc$collarOfThePiece(WolfCollarLayer layer, Operation<EntityModel<Wolf>> original) {
        return PlainMobModels.running() ? super.getParentModel() : original.call(layer);
    }
}
