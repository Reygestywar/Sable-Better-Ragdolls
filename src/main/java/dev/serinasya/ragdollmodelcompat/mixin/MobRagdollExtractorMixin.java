package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket;
import dev.serinasya.ragdollmodelcompat.compat.ShapeLimits;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollClientExtractor", remap = false)
public abstract class MobRagdollExtractorMixin {
    @WrapOperation(method = "extractAndSend(Lnet/minecraft/world/entity/LivingEntity;)V", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void rmc$onlyWhatFits(CustomPacketPayload packet, CustomPacketPayload[] more, Operation<Void> original) {
        if (packet instanceof MobRagdollSpawnPacket shape && ShapeLimits.tooDetailed(shape)) return;
        original.call(packet, more);
    }
}
