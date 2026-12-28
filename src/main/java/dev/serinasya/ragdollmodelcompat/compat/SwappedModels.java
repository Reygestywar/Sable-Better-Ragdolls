package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

public final class SwappedModels {
    private static final Map<Class<?>, Boolean> SWAPS = new HashMap<>();

    private SwappedModels() {}

    @SuppressWarnings("unchecked")
    public static void choose(LivingEntity mob, EntityRenderer<?> renderer) {
        if ((Object) renderer instanceof BreezeRenderer breeze) {
            BreezeRenderer.enable(breeze.getModel(), breeze.getModel().head(), breeze.getModel().rods());
        }
        if (!(renderer instanceof LivingEntityRenderer<?, ?>) || !SWAPS.computeIfAbsent(renderer.getClass(), SwappedModels::swaps)) return;
        try {
            ((EntityRenderer<LivingEntity>) renderer).render(mob, mob.getYRot(), 1f, new PoseStack(), NoopBuffer.INSTANCE, LightTexture.FULL_BRIGHT);
        } catch (RuntimeException | LinkageError e) {
            SWAPS.put(renderer.getClass(), false);
            RagdollModelCompatCommon.LOG.warn("Could not choose the model of {}", mob.getType(), e);
        }
    }

    private static boolean swaps(Class<?> renderer) {
        if (!renderer.getName().startsWith("net.minecraft.")) return false;
        for (Class<?> c = renderer; c != LivingEntityRenderer.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) if (Model.class.isAssignableFrom(f.getType())) return true;
        }
        return false;
    }
}
