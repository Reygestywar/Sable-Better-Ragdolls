package dev.serinasya.ragdollmodelcompat.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccess {
    @Invoker("getBob")
    float rmc$bob(LivingEntity mob, float partialTick);

    @Invoker("getWhiteOverlayProgress")
    float rmc$whiteOverlay(LivingEntity mob, float partialTick);

    @Accessor("model")
    void rmc$model(EntityModel<?> model);
}
