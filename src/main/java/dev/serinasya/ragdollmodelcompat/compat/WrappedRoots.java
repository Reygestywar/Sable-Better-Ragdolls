package dev.serinasya.ragdollmodelcompat.compat;

import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.geom.ModelPart;

public final class WrappedRoots {
    private static Method part;
    private static boolean broken;

    private WrappedRoots() {}

    public static List<?> without(List<?> fields, EntityModel<?> model) {
        if (broken || !model.young) return fields;
        try {
            Set<ModelPart> own = Collections.newSetFromMap(new IdentityHashMap<>());
            if (model instanceof AgeableListModel<?>) {
                collect(model, "headParts", own);
                collect(model, "bodyParts", own);
            } else if (model instanceof LlamaModel<?>) {
                declared(model, LlamaModel.class, own);
            } else if (model instanceof RabbitModel<?>) {
                declared(model, RabbitModel.class, own);
            } else {
                return fields;
            }
            List<?> kept = fields.stream().filter(f -> !wraps(partOf(f), own)).toList();
            return kept.isEmpty() ? fields : kept;
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            RagdollModelCompatCommon.LOG.warn("Baby mobs keep the pieces Sable Ragdolls finds", e);
            return fields;
        }
    }

    private static boolean wraps(ModelPart p, Set<ModelPart> own) {
        return !own.contains(p) && p.getAllParts().anyMatch(own::contains);
    }

    private static ModelPart partOf(Object field) {
        try {
            if (part == null) {
                part = field.getClass().getDeclaredMethod("part");
                part.setAccessible(true);
            }
            return (ModelPart) part.invoke(field);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void declared(EntityModel<?> model, Class<?> type, Set<ModelPart> into) throws ReflectiveOperationException {
        for (Field f : type.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            f.setAccessible(true);
            into.add((ModelPart) f.get(model));
        }
    }

    private static void collect(EntityModel<?> model, String name, Set<ModelPart> into) throws ReflectiveOperationException {
        for (Class<?> c = model.getClass(); c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != 0) continue;
                m.setAccessible(true);
                for (Object p : (Iterable<?>) m.invoke(model)) if (p instanceof ModelPart found) into.add(found);
                return;
            }
        }
    }
}
