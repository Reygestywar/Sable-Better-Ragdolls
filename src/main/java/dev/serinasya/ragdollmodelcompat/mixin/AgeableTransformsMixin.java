package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.OwnSizes;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.model.RenderedModelExtractor$AgeableTransforms", remap = false)
public abstract class AgeableTransformsMixin {
    @WrapMethod(method = "basePose", require = 0)
    private PoseStack rmc$ownSize(ModelPart root, Operation<PoseStack> original) {
        PoseStack own = OwnSizes.pose(root);
        return own == null ? original.call(root) : own;
    }
}
