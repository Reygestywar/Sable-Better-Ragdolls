package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.serinasya.ragdollmodelcompat.load.LostMobs;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.MobRagdollAssembly", remap = false)
public abstract class LostMobsMixin {
    @ModifyExpressionValue(method = "tickActiveRagdolls", require = 0, at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/MobRagdollAssembly;ownsRagdoll(Ldev/leo/sableplayerragdoll/mob/MobRagdollAssembly$RagdollState;Lnet/minecraft/server/level/ServerLevel;)Z"))
    private static boolean rmc$lost(boolean hasPieces, @Local(argsOnly = true) ServerLevel level, @Local Map.Entry<UUID, ?> mob) {
        if (!hasPieces) LostMobs.withoutPieces(level, mob.getKey());
        return hasPieces;
    }
}
