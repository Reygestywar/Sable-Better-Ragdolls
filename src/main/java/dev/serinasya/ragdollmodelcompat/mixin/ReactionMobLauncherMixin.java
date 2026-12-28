package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.leo.sableplayerragdoll.mob.api.MobRagdollSession;
import dev.serinasya.ragdollmodelcompat.load.GetUp;
import dev.serinasya.ragdollmodelcompat.load.LostMobs;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.ragdollreactions.physics.ReactionMobLauncher", remap = false)
public abstract class ReactionMobLauncherMixin {
    @WrapOperation(method = "onPostPhysicsTick", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/api/MobRagdollSession;currentVelocity()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 rmc$getsUp(MobRagdollSession session, Operation<Vec3> original) {
        return GetUp.speed(session, original.call(session));
    }

    @WrapOperation(method = "onPostPhysicsTick", require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/api/MobRagdollSession;elapsedTicks()J"))
    private static long rmc$lost(MobRagdollSession session, Operation<Long> original) {
        long ticks = original.call(session);
        if (ticks < 0) LostMobs.withoutPieces(session.entity());
        return ticks;
    }
}
