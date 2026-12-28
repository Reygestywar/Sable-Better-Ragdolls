package dev.serinasya.ragdollmodelcompat.mixin;

import net.minecraft.client.model.AgeableHierarchicalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AgeableHierarchicalModel.class)
public interface AgeableHierarchicalModelAccess {
    @Accessor("youngScaleFactor")
    float rmc$youngScale();

    @Accessor("bodyYOffset")
    float rmc$bodyOffset();
}
