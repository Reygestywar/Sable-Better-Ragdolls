package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel;
import dev.serinasya.ragdollmodelcompat.compat.OwnSizes;
import dev.serinasya.ragdollmodelcompat.compat.TidyPieces;
import dev.serinasya.ragdollmodelcompat.compat.WrappedRoots;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.model.RenderedModelExtractor", remap = false)
public abstract class RenderedModelExtractorMixin {
    @WrapMethod(method = "extract(Lnet/minecraft/client/model/EntityModel;Z)Ldev/leo/sableplayerragdoll/mob/model/ExtractedMobModel;", require = 0)
    private static ExtractedMobModel rmc$remember(EntityModel<?> model, boolean animated, Operation<ExtractedMobModel> original) {
        EntityModel<?> before = OwnSizes.read(model);
        try {
            ExtractedMobModel shape = original.call(model, animated);
            if (!animated) TidyPieces.remember(model, shape);
            return shape;
        } finally {
            OwnSizes.read(before);
        }
    }

    @WrapMethod(method = "inferAttachment", require = 0)
    private static boolean rmc$keepHead(String name, ExtractedMobModel.PartRole role, List<ExtractedMobModel.Box> boxes, Operation<Boolean> original) {
        return !name.equals("head") && original.call(name, role, boxes);
    }

    @WrapMethod(method = "declaredFieldParts", require = 0)
    private static List<?> rmc$ownParts(EntityModel<?> model, Operation<List<?>> original) {
        return WrappedRoots.without(original.call(model), model);
    }
}
