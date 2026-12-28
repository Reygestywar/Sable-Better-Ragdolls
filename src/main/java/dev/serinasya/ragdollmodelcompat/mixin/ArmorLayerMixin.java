package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorLayerMixin {
    @WrapMethod(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            require = 0)
    private void rmc$onlyOnItsPieces(PoseStack pose, MultiBufferSource buffer, LivingEntity mob, EquipmentSlot slot, int light, HumanoidModel<?> model,
                                     float swing, float amount, float partialTick, float age, float yaw, float pitch, Operation<Void> original) {
        if (!RestShape.wearsElsewhere(slot)) original.call(pose, buffer, mob, slot, light, model, swing, amount, partialTick, age, yaw, pitch);
    }

    @WrapMethod(method = "getArmorModelHook", require = 0)
    private Model rmc$onlyThisPiece(LivingEntity mob, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> model, Operation<Model> original) {
        RestShape.cutArmor(model);
        return original.call(mob, stack, slot, model);
    }
}
