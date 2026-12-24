package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollModelParts", remap = false)
public abstract class MobRagdollModelPartsMixin {
    @WrapMethod(method = "collectNamedParts(Lnet/minecraft/client/model/EntityModel;)Ljava/util/List;", require = 0)
    private static List<?> rmc$oncePerFrame(EntityModel<?> model, Operation<List<?>> original) {
        return FieldCache.perFrame(model, () -> original.call(model));
    }
}
