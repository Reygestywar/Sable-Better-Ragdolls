package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollClientExtractor;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.compat.OwnSizes;
import dev.serinasya.ragdollmodelcompat.compat.PlainMobModels;
import dev.serinasya.ragdollmodelcompat.compat.ShapeLimits;
import dev.serinasya.ragdollmodelcompat.compat.SwappedModels;
import dev.serinasya.ragdollmodelcompat.compat.TidyPieces;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = MobRagdollClientExtractor.class, remap = false)
public abstract class MobRagdollExtractorMixin {
    @WrapMethod(method = "extractAndSend(Lnet/minecraft/world/entity/LivingEntity;)V", require = 0, remap = false)
    private static void rmc$readOriginalShape(LivingEntity mob, Operation<Void> original) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob);
        if (ClientConfig.ENABLED.get()) SwappedModels.choose(mob, renderer);
        PlainMobModels.run(renderer, () -> original.call(mob));
    }

    @WrapOperation(method = "extractAndSend(Lnet/minecraft/world/entity/LivingEntity;)V", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V"))
    private static void rmc$ownClock(EntityModel<?> model, Entity entity, float swing, float amount, float age, float yaw, float pitch, Operation<Void> original) {
        if (entity instanceof LivingEntity mob && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob) instanceof LivingEntityRendererAccess renderer) {
            age = renderer.rmc$bob(mob, 0f);
        }
        original.call(model, entity, swing, amount, age, yaw, pitch);
    }

    @WrapMethod(method = "getBoundingBoxScale", require = 0, remap = false)
    private static float rmc$ownSize(LivingEntity mob, ExtractedMobModel shape, Operation<Float> original) {
        if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob) instanceof LivingEntityRenderer<?, ?> renderer
                && OwnSizes.knows(renderer.getModel())) {
            return mob.getScale();
        }
        return original.call(mob, shape);
    }

    @WrapOperation(method = "extractAndSend(Lnet/minecraft/world/entity/LivingEntity;)V", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void rmc$tidy(CustomPacketPayload packet, CustomPacketPayload[] more, Operation<Void> original, @Local(argsOnly = true) LivingEntity mob) {
        if (packet instanceof MobRagdollSpawnPacket shape) {
            if (ClientConfig.ENABLED.get()
                    && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob) instanceof LivingEntityRenderer<?, ?> renderer) {
                packet = shape = TidyPieces.of(shape, renderer.getModel());
            }
            if (ShapeLimits.tooDetailed(shape)) return;
        }
        original.call(packet, more);
    }
}
