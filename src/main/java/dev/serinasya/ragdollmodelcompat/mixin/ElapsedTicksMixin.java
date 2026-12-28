package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.serinasya.ragdollmodelcompat.load.LoadedMobs;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.MobRagdollAssembly", remap = false)
public abstract class ElapsedTicksMixin {
    @WrapOperation(method = "elapsedTicks", require = 0, at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/MobRagdollAssemblyData;loaded(Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Map;"))
    private static Map<UUID, ?> rmc$readOnce(ServerLevel level, Operation<Map<UUID, ?>> original) {
        return LoadedMobs.oncePerTick(level, () -> original.call(level));
    }
}
