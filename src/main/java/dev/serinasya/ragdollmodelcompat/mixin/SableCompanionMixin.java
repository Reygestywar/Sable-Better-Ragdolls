package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.ActiveSableCompanion", remap = false)
public abstract class SableCompanionMixin {
    @ModifyReturnValue(method = {"getTrackingSubLevel(Lnet/minecraft/world/entity/Entity;)Ldev/ryanhcode/sable/sublevel/SubLevel;",
            "getContaining(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/Vec3i;)Ldev/ryanhcode/sable/sublevel/SubLevel;"},
            at = @At("RETURN"), require = 0)
    private SubLevel rmc$ragdollIsNoGround(SubLevel found) {
        return RagdollPieces.forPath(found);
    }

    @ModifyReturnValue(method = "getAllIntersecting", at = @At("RETURN"), require = 0)
    private Iterable<SubLevel> rmc$throughRagdolls(Iterable<SubLevel> all, @Local(argsOnly = true) Level level,
            @Local(argsOnly = true) BoundingBox3dc bounds) {
        return RagdollPieces.through(all, level, bounds);
    }
}
