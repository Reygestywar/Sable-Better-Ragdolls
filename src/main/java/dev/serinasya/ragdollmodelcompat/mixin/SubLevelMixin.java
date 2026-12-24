package dev.serinasya.ragdollmodelcompat.mixin;

import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.sublevel.SubLevel", remap = false)
public abstract class SubLevelMixin implements RagdollPieces.Mark {
    @Unique
    private int rmc$markValue;
    @Unique
    private long rmc$askedAt;

    @Override
    public int rmc$mark() {
        return rmc$markValue;
    }

    @Override
    public void rmc$mark(int value) {
        rmc$markValue = value;
    }

    @Override
    public long rmc$asked() {
        return rmc$askedAt;
    }

    @Override
    public void rmc$asked(long tick) {
        rmc$askedAt = tick;
    }
}
