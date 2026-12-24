package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.ActiveSableCompanion;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.LevelEntityGetter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.util.SubLevelInclusiveLevelEntityGetter", remap = false)
public abstract class EntitySearchMixin<T extends EntityAccess> {
    @Shadow
    @Final
    private Level level;
    @Shadow
    @Final
    private LevelEntityGetter<T> delegate;

    @WrapOperation(method = {"get(Lnet/minecraft/world/phys/AABB;Ljava/util/function/Consumer;)V",
            "get(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V"},
            require = 0, at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/ActiveSableCompanion;getAllIntersecting(Lnet/minecraft/world/level/Level;Ldev/ryanhcode/sable/companion/math/BoundingBox3dc;)Ljava/lang/Iterable;"))
    private Iterable<SubLevel> rmc$onlyWhereSomethingIs(ActiveSableCompanion sable, Level in, BoundingBox3dc bounds,
            Operation<Iterable<SubLevel>> original) {
        if (!CommonConfig.smooth()) return original.call(sable, in, bounds);
        return RagdollPieces.inside(RagdollPieces.worthSearching(level, delegate), bounds);
    }
}
