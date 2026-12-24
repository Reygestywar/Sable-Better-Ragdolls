package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.serinasya.ragdollmodelcompat.Installed;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;

public final class FieldCache {
    private record Key(Class<?> type, String name, List<Class<?>> parameters) {}

    private static final Map<Class<?>, Field> YOUNG = new HashMap<>();
    private static final Map<Class<?>, List<Field>> LAYER_MODELS = new HashMap<>();
    private static final Map<Key, Method> METHODS = new HashMap<>();
    private static final Map<Object, List<?>> FRAME = new IdentityHashMap<>();
    private static int drawing;

    private FieldCache() {}

    public static void beginPiece() {
        drawing++;
    }

    public static void endPiece() {
        drawing--;
    }

    public static List<?> perFrame(Object owner, Supplier<List<?>> find) {
        if (Installed.EMF || !RenderSystem.isOnRenderThread() || drawing == 0) return find.get();
        List<?> known = FRAME.get(owner);
        if (known == null) FRAME.put(owner, known = find.get());
        return known;
    }

    public static void newFrame() {
        FRAME.clear();
    }

    public static boolean setYoung(EntityModel<?> model, boolean young) {
        if (model == null) return false;
        try {
            Field f = YOUNG.computeIfAbsent(model.getClass(), FieldCache::findYoung);
            if (f == null) return false;
            f.setBoolean(model, young);
            return true;
        } catch (IllegalAccessException | RuntimeException e) {
            return false;
        }
    }

    public static boolean setLayerYoung(Object layer, boolean young) {
        try {
            for (Field f : LAYER_MODELS.computeIfAbsent(layer.getClass(), FieldCache::findModels)) {
                if (f.get(layer) instanceof EntityModel<?> m) setYoung(m, young);
            }
            return true;
        } catch (IllegalAccessException | RuntimeException e) {
            return false;
        }
    }

    public static Method method(Class<?> type, String name, Class<?>[] parameters, Supplier<Method> find) {
        return METHODS.computeIfAbsent(new Key(type, name, Arrays.asList(parameters)), k -> find.get());
    }

    private static Field findYoung(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!f.getName().equals("young") || f.getType() != boolean.class) continue;
                f.setAccessible(true);
                return f;
            }
        }
        return null;
    }

    private static List<Field> findModels(Class<?> type) {
        List<Field> found = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!EntityModel.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                found.add(f);
            }
        }
        return found;
    }
}
