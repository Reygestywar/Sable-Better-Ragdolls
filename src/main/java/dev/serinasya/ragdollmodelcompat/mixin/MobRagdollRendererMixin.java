package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer;
import dev.serinasya.ragdollmodelcompat.compat.FishColors;
import dev.serinasya.ragdollmodelcompat.compat.MobLayers;
import dev.serinasya.ragdollmodelcompat.compat.PlainMobModels;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import dev.serinasya.ragdollmodelcompat.compat.TidyPieces;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = MobRagdollPartBlockEntityRenderer.class, remap = false)
public abstract class MobRagdollRendererMixin {
    @WrapMethod(method = "render(Ldev/leo/sableplayerragdoll/mob/block/entity/MobRagdollPartBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            require = 0, remap = false)
    private void rmc$drawOriginalShape(MobRagdollPartBlockEntity part, float partialTick, PoseStack pose, MultiBufferSource buffer,
                                       int light, int overlay, Operation<Void> original) {
        PlainMobModels.run(part.renderAnchor() ? part.entityType() : null,
                () -> original.call(part, partialTick, pose, buffer, light, overlay));
    }

    @WrapMethod(method = "renderReplay", require = 0, remap = false)
    private boolean rmc$drawPiece(MobRagdollPartBlockEntity part, float partialTick, PoseStack pose, MultiBufferSource buffer, int light,
                                  Operation<Boolean> original) {
        if (TidyPieces.drawFaces(part.keepPartNames())) return false;
        try {
            return original.call(part, partialTick, pose, buffer, light);
        } finally {
            RestShape.release();
            FishColors.release();
        }
    }

    @WrapOperation(method = "renderReplay", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getModel()Lnet/minecraft/client/model/EntityModel;"))
    private EntityModel<?> rmc$ownModel(LivingEntityRenderer<?, ?> renderer, Operation<EntityModel<?>> original, @Local LivingEntity mob) {
        FishColors.choose(renderer, mob);
        return original.call(renderer);
    }

    @WrapOperation(method = "renderReplay", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/client/MobRagdollPartBlockEntityRenderer;layers(Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;)Ljava/util/List;"))
    private List<RenderLayer<?, ?>> rmc$wornOnly(LivingEntityRenderer<?, ?> renderer, Operation<List<RenderLayer<?, ?>>> original, @Local LivingEntity mob) {
        return MobLayers.worn(original.call(renderer), mob);
    }

    @WrapOperation(method = "renderReplay", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V"))
    private void rmc$restShape(EntityModel<?> model, Entity mob, float swing, float amount, float age, float yaw, float pitch, Operation<Void> original,
                               @Local(argsOnly = true) MobRagdollPartBlockEntity part) {
        original.call(model, mob, swing, amount, age, yaw, pitch);
        RestShape.hold(model, part.partName(), part.keepPartNames());
    }

    @WrapOperation(method = "renderReplay", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/Entity;FFFFFF)V"))
    private void rmc$layerOfOtherMod(RenderLayer<?, ?> layer, PoseStack pose, MultiBufferSource buffer, int light, Entity mob, float swing, float amount,
                                     float partialTick, float age, float yaw, float pitch, Operation<Void> original) {
        RestShape.foreignLayer(!layer.getClass().getName().startsWith("net.minecraft."));
        try {
            original.call(layer, pose, buffer, light, mob, swing, amount, partialTick, age, yaw, pitch);
        } finally {
            RestShape.foreignLayer(false);
        }
    }
}
