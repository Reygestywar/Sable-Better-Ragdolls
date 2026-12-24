package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.leo.ragdollreactions.physics.MobImpactReactionHandler", remap = false)
public abstract class MobImpactMixin {
    @ModifyExpressionValue(method = "onMobTick", require = 0, at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;"))
    private static Set<Map.Entry<?, ?>> rmc$domino(Set<Map.Entry<?, ?>> hits) {
        if (CommonConfig.DOMINO.get()) return hits;
        Set<Map.Entry<?, ?>> others = new LinkedHashSet<>(hits);
        others.removeIf(hit -> hit.getKey() instanceof SubLevel sub && RagdollPieces.isPiece(sub));
        return others;
    }
}
