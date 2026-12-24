package dev.serinasya.ragdollmodelcompat.mixin;

import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.util.List;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.sublevel.storage.holding.SubLevelHoldingChunkMap", remap = false)
public abstract class SubLevelHoldingChunkMapMixin {
    @Shadow
    @Final
    private ServerSubLevelContainer container;

    @Inject(method = "saveAll", at = @At("HEAD"), require = 0)
    private void rmc$dropRemovedPieces(CallbackInfo ci) {
        for (ServerSubLevel sub : List.copyOf(container.getAllSubLevels())) {
            if (sub.isRemoved()) container.removeSubLevel(sub, SubLevelRemovalReason.REMOVED);
        }
    }
}
