package dev.serinasya.ragdollmodelcompat.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class HorseDismountMixin {
    @Inject(method = "getDismountLocationInDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void rmc$skipFlatHorse(Vec3 direction, LivingEntity passenger, CallbackInfoReturnable<Vec3> cir) {
        AABB box = ((AbstractHorse) (Object) this).getBoundingBox();
        if (!(Mth.floor(box.minY) + 1 < box.maxY + 0.75)) cir.setReturnValue(null);
    }
}
