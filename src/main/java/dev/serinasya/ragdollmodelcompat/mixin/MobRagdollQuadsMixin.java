package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollQuadRenderer", remap = false)
public abstract class MobRagdollQuadsMixin {
    @Unique
    private static final Vector3f rmc$normal = new Vector3f();

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setNormal(FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), require = 0, remap = false)
    private static VertexConsumer rmc$lightFollowsBody(VertexConsumer vertices, float x, float y, float z, Operation<VertexConsumer> original,
                                                       @Local(argsOnly = true) PoseStack pose) {
        Vector3f turned = pose.last().transformNormal(-x, y, z, rmc$normal);
        return original.call(vertices, turned.x, turned.y, turned.z);
    }
}
