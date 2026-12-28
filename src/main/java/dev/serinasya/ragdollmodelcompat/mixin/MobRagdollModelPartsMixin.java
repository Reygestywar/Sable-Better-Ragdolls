package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import dev.serinasya.ragdollmodelcompat.compat.RestShape;
import java.util.List;
import java.util.Set;
import net.minecraft.client.model.EntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollModelParts", remap = false)
public abstract class MobRagdollModelPartsMixin {
    @WrapMethod(method = "collectNamedParts(Lnet/minecraft/client/model/EntityModel;)Ljava/util/List;", require = 0)
    private static List<?> rmc$oncePerFrame(EntityModel<?> model, Operation<List<?>> original) {
        List<?> known = FieldCache.thisFrame(model);
        return known != null ? known : FieldCache.keep(model, original.call(model));
    }

    @WrapMethod(method = "matchesKeepNames", require = 0)
    private static boolean rmc$ownPartsOnly(Set<String> names, Set<String> kept, Operation<Boolean> original) {
        Boolean known = RestShape.matches(names);
        return known != null ? known : RestShape.remember(names, original.call(names, kept));
    }
}
