package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.leo.sableplayerragdoll.mob.api.MobRagdollLaunchOptions;
import dev.serinasya.ragdollmodelcompat.load.EmptyPieces;
import dev.serinasya.ragdollmodelcompat.load.LaunchQueue;
import dev.serinasya.ragdollmodelcompat.load.MobLimit;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.MobRagdollAssembly", remap = false)
public abstract class MobRagdollAssemblyMixin {
    @WrapMethod(method = "requestLaunch", require = 0)
    private static boolean rmc$limit(ServerLevel level, LivingEntity entity, Vec3 linear, Vec3 angular, MobRagdollLaunchOptions options, Operation<Boolean> original) {
        if (!MobLimit.hasRoom(level, entity) || !original.call(level, entity, linear, angular, options)) return false;
        MobLimit.launched(entity);
        return true;
    }

    @WrapMethod(method = "consumePendingLaunch", require = 0)
    private static boolean rmc$spread(ServerLevel level, LivingEntity entity, List<?> parts, Operation<Boolean> original) {
        return LaunchQueue.submit(entity, () -> original.call(level, entity, EmptyPieces.without(parts)));
    }
}
