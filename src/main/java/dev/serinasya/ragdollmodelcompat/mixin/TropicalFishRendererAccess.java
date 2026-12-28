package dev.serinasya.ragdollmodelcompat.mixin;

import net.minecraft.client.model.ColorableHierarchicalModel;
import net.minecraft.client.renderer.entity.TropicalFishRenderer;
import net.minecraft.world.entity.animal.TropicalFish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TropicalFishRenderer.class)
public interface TropicalFishRendererAccess {
    @Accessor("modelA")
    ColorableHierarchicalModel<TropicalFish> rmc$small();

    @Accessor("modelB")
    ColorableHierarchicalModel<TropicalFish> rmc$large();
}
