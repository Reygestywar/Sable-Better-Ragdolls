package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.JointLimits;
import dev.serinasya.ragdollmodelcompat.LimbPose;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerModel.class, priority = 2000)
public abstract class PlayerModelLimbMixin<T extends LivingEntity> extends HumanoidModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;
    @Shadow @Final public ModelPart leftPants;
    @Shadow @Final public ModelPart rightPants;
    @Shadow @Final public ModelPart jacket;

    private PlayerModelLimbMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void rmc$ragdollLimbs(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                                  float headPitch, CallbackInfo ci) {
        LimbPose.Bends a = LimbPose.applying;
        if (a == null || !WholeBodyRenderer.drawing || entity == null || !entity.getUUID().equals(LimbPose.applyTo)) return;
        try {
            set(this.body, null);
            set(this.head, a.head());
            set(this.leftArm, a.leftArm());
            set(this.rightArm, a.rightArm());
            set(this.leftLeg, a.leftLeg());
            set(this.rightLeg, a.rightLeg());
            this.hat.copyFrom(this.head);
            this.jacket.copyFrom(this.body);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightSleeve.copyFrom(this.rightArm);
            this.leftPants.copyFrom(this.leftLeg);
            this.rightPants.copyFrom(this.rightLeg);
        } catch (Throwable t) {
            WholeBodyRenderer.limbPoseFailed(t);
        }
    }

    private static void set(ModelPart part, Quaternionf bend) {
        Vector3f r = bend == null ? new Vector3f() : JointLimits.angles(bend);
        part.setRotation(r.x, r.y, r.z);
    }
}
