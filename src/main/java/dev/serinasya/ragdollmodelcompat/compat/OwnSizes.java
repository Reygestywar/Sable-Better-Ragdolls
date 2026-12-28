package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.mixin.AgeableHierarchicalModelAccess;
import net.minecraft.client.model.AgeableHierarchicalModel;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.geom.ModelPart;

public final class OwnSizes {
    private static EntityModel<?> reading;

    private OwnSizes() {}

    public static EntityModel<?> read(EntityModel<?> model) {
        EntityModel<?> before = reading;
        reading = model;
        return before;
    }

    public static boolean knows(EntityModel<?> model) {
        return model instanceof LlamaModel<?> || model instanceof CamelModel<?> || model instanceof RabbitModel<?>
                || (Object) model instanceof AgeableHierarchicalModelAccess;
    }

    public static PoseStack pose(ModelPart root) {
        EntityModel<?> model = reading;
        if (model == null) return null;
        if (model instanceof RabbitModel<?>) {
            if (!model.young) return pose(0.6f, 0.6f, 0.6f, 1f, 0f);
            return isOne(model, root, "head", "leftEar", "rightEar", "nose") ? pose(0.56666666f, 0.56666666f, 0.56666666f, 1.375f, 0.125f)
                    : pose(0.4f, 0.4f, 0.4f, 2.25f, 0f);
        }
        if (!model.young) return null;
        if (model instanceof CamelModel<?>) return pose(0.45f, 0.45f, 0.45f, 1.834375f, 0f);
        if (model instanceof AgeableHierarchicalModel<?> && (Object) model instanceof AgeableHierarchicalModelAccess own) {
            float s = own.rmc$youngScale();
            return pose(s, s, s, own.rmc$bodyOffset() / 16f, 0f);
        }
        if (model instanceof LlamaModel<?>) {
            if (isOne(model, root, "head")) return pose(0.71428573f, 0.64935064f, 0.7936508f, 1.3125f, 0.22f);
            if (isOne(model, root, "body")) return pose(0.625f, 0.45454544f, 0.45454544f, 2.0625f, 0f);
            return pose(0.45454544f, 0.41322312f, 0.45454544f, 2.0625f, 0f);
        }
        return null;
    }

    private static boolean isOne(EntityModel<?> model, ModelPart root, String... fields) {
        for (String name : fields) if (FieldCache.part(model, name) == root) return true;
        return false;
    }

    private static PoseStack pose(float x, float y, float z, float up, float forward) {
        PoseStack stack = new PoseStack();
        stack.scale(x, y, z);
        stack.translate(0f, up, forward);
        return stack;
    }
}
