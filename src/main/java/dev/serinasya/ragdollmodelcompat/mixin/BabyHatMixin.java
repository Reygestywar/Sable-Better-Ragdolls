package dev.serinasya.ragdollmodelcompat.mixin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HumanoidModel.class)
public abstract class BabyHatMixin {
    @Shadow
    @Final
    public ModelPart hat;

    @ModifyReturnValue(method = "headParts", at = @At("RETURN"), require = 0)
    private Iterable<ModelPart> rmc$hatWithHead(Iterable<ModelPart> parts) {
        return rmc$babyRagdoll() ? Iterables.concat(parts, ImmutableList.of(hat)) : parts;
    }

    @ModifyReturnValue(method = "bodyParts", at = @At("RETURN"), require = 0)
    private Iterable<ModelPart> rmc$noHatWithBody(Iterable<ModelPart> parts) {
        return rmc$babyRagdoll() ? Iterables.filter(parts, p -> p != hat) : parts;
    }

    @Unique
    private boolean rmc$babyRagdoll() {
        return RestShape.isDrawing() && ((EntityModel<?>) (Object) this).young;
    }
}
