package dev.serinasya.ragdollmodelcompat.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public final class FieldCache {
    private record Key(Class<?> type, String name, List<Class<?>> parameters) {}
    private static final Map<Class<?>, Field> YOUNG = new HashMap<>();
    private static final Map<Class<?>, List<Field>> LAYER_MODELS = new HashMap<>();
    private static final Map<Key, Method> METHODS = new HashMap<>();
    private static final Map<Key, Optional<Field>> PARTS = new HashMap<>();
    private static final Map<Class<?>, Map<Field, String>> PART_FIELDS = new HashMap<>();
    private static final Map<Class<?>, Field[]> FIELDS = new HashMap<>();
    private static final Map<Object, List<?>> FRAME = new IdentityHashMap<>();
    private static final Map<EntityModel<?>, RestShape.Shape> FRAME_SHAPES = new IdentityHashMap<>();

    private FieldCache() {}

    public static List<?> thisFrame(Object owner) {
        return PlainMobModels.fixedShape() ? FRAME.get(owner) : null;
    }

    public static List<?> keep(Object owner, List<?> found) {
        if (PlainMobModels.fixedShape()) FRAME.put(owner, found);
        return found;
    }

    public static Field[] fields(Class<?> type) {
        return FIELDS.computeIfAbsent(type, Class::getDeclaredFields);
    }

    public static void newFrame() {
        FRAME.clear();
        FRAME_SHAPES.clear();
    }

    static RestShape.Shape shape(EntityModel<?> model) {
        RestShape.Shape known = PlainMobModels.fixedShape() ? FRAME_SHAPES.get(model) : null;
        if (known != null) return known;
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (var named : PART_FIELDS.computeIfAbsent(model.getClass(), FieldCache::findParts).entrySet()) {
            try {
                if (named.getKey().get(model) instanceof ModelPart p) parts.putIfAbsent(named.getValue(), p);
            } catch (IllegalAccessException e) {
                return RestShape.shape(Map.of());
            }
        }
        known = RestShape.shape(parts);
        if (PlainMobModels.fixedShape()) FRAME_SHAPES.put(model, known);
        return known;
    }

    private static String partName(String field) {
        return field.replaceAll("(?<=.)(\\p{Lu})", "_$1").toLowerCase(Locale.ROOT);
    }

    private static Map<Field, String> findParts(Class<?> type) {
        Map<Field, String> found = new LinkedHashMap<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!ModelPart.class.isAssignableFrom(f.getType()) || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                found.put(f, partName(f.getName()));
            }
        }
        return found;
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

    static List<EntityModel<?>> layerModels(Object layer) {
        List<EntityModel<?>> found = new ArrayList<>();
        try {
            for (Field f : LAYER_MODELS.computeIfAbsent(layer.getClass(), FieldCache::findModels)) {
                if (f.get(layer) instanceof EntityModel<?> m) found.add(m);
            }
        } catch (IllegalAccessException e) {
            return List.of();
        }
        return found;
    }

    public static Method method(Class<?> type, String name, Class<?>[] parameters, Supplier<Method> find) {
        return METHODS.computeIfAbsent(new Key(type, name, Arrays.asList(parameters)), k -> find.get());
    }

    public static ModelPart part(EntityModel<?> model, String name) {
        Optional<Field> f = PARTS.computeIfAbsent(new Key(model.getClass(), name, List.of()), FieldCache::findPart);
        try {
            return f.isEmpty() ? null : (ModelPart) f.get().get(model);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static Optional<Field> findPart(Key wanted) {
        for (Class<?> c = wanted.type(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!f.getName().equals(wanted.name()) || f.getType() != ModelPart.class) continue;
                f.setAccessible(true);
                return Optional.of(f);
            }
        }
        return Optional.empty();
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
