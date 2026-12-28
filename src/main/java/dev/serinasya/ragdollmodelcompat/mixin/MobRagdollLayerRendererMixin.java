package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.DolphinCarryingItemLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.FoxHeldItemLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollLayerRenderer", remap = false)
public abstract class MobRagdollLayerRendererMixin {
    @Unique
    private static HumanoidArm rmc$mainArm;

    @WrapMethod(method = "renderHeldItemLayer", require = 0)
    private static boolean rmc$holder(RenderLayer<?, ?> layer, EntityModel<?> model, MobRagdollPartBlockEntity part, LivingEntity mob, PoseStack pose,
                                      MultiBufferSource buffer, int light, Operation<Boolean> original) {
        String at = layer instanceof CustomHeadLayer<?, ?> || layer instanceof FoxHeldItemLayer || layer instanceof WitchItemLayer<?> ? "head"
                : layer instanceof CrossedArmsItemLayer<?, ?> || layer instanceof DolphinCarryingItemLayer
                || layer instanceof ElytraLayer<?, ?> ? "body" : null;
        if (at != null) {
            if (part.partName().equals(at) || part.keepPartNames().contains(at)) rmc$draw(layer, mob, pose, buffer, light);
            return true;
        }
        rmc$mainArm = mob.getMainArm();
        return original.call(layer, model, part, mob, pose, buffer, light);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private static void rmc$draw(RenderLayer<?, ?> layer, LivingEntity mob, PoseStack pose, MultiBufferSource buffer, int light) {
        ((RenderLayer<LivingEntity, ?>) layer).render(pose, buffer, light, mob, 0f, 0f, 0f, 0f, 0f, 0f);
    }

    @WrapMethod(method = "armForPart", require = 0)
    private static HumanoidArm rmc$armsInBody(MobRagdollPartBlockEntity part, Operation<HumanoidArm> original) {
        HumanoidArm arm = original.call(part);
        return arm == null && part.role() == MobPartRole.TORSO && part.keepPartNames().contains("right_arm") ? rmc$mainArm : arm;
    }
}
