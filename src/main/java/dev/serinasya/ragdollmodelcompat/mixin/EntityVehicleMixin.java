package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.compat.SeatHider;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityVehicleMixin {
    @Shadow @Nullable private Entity vehicle;

    @Inject(method = "getVehicle()Lnet/minecraft/world/entity/Entity;", at = @At("HEAD"), cancellable = true, require = 0)
    private void rmc$noVehicleWhileDrawing(CallbackInfoReturnable<Entity> cir) {
        Entity v = this.vehicle;
        if (v == null) return;
        if (SeatHider.shouldHide((Entity) (Object) this, v)) cir.setReturnValue(null);
    }
}
