package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.api.sublevel.SubLevelContainer", remap = false)
public abstract class SubLevelContainerMixin implements RagdollPieces.Holder {
    @Unique
    private volatile RagdollPieces.Worth rmc$worthValue;

    @Override
    public RagdollPieces.Worth rmc$worth() {
        return rmc$worthValue;
    }

    @Override
    public void rmc$worth(RagdollPieces.Worth value) {
        rmc$worthValue = value;
    }
}
