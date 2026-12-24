package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision", remap = false)
public abstract class SubLevelEntityCollisionMixin {
    @ModifyExpressionValue(method = "collide", require = 0, at = @At(value = "INVOKE",
            target = "Ldev/ryanhcode/sable/ActiveSableCompanion;getAllIntersecting(Lnet/minecraft/world/level/Level;Ldev/ryanhcode/sable/companion/math/BoundingBox3dc;)Ljava/lang/Iterable;"))
    private static Iterable<SubLevel> rmc$onlyNearPieces(Iterable<SubLevel> all, @Local(argsOnly = true) Entity entity,
            @Local(argsOnly = true, ordinal = 0) Vec3 motion, @Local(argsOnly = true, ordinal = 1) Vec3 inherited) {
        return RagdollPieces.nearest(all, entity, motion, inherited);
    }

    @ModifyExpressionValue(method = "collide", require = 0, at = @At(value = "INVOKE",
            target = "Ldev/ryanhcode/sable/ActiveSableCompanion;getTrackingSubLevel(Lnet/minecraft/world/entity/Entity;)Ldev/ryanhcode/sable/sublevel/SubLevel;"))
    private static SubLevel rmc$notCarried(SubLevel standingOn, @Local(argsOnly = true) Entity entity) {
        return standingOn != null && !(entity instanceof Player) && CommonConfig.smooth() && RagdollPieces.isPiece(standingOn) ? null : standingOn;
    }

    @Inject(method = "collide", at = @At("HEAD"), require = 0)
    private static void rmc$start(CallbackInfoReturnable<?> cir, @Local(argsOnly = true) Entity entity) {
        if (!entity.level().isClientSide) RagdollPieces.collideStart();
    }

    @Inject(method = "collide", at = @At("RETURN"), require = 0)
    private static void rmc$end(CallbackInfoReturnable<?> cir, @Local(argsOnly = true) Entity entity) {
        if (!entity.level().isClientSide) RagdollPieces.collideEnd();
    }
}
