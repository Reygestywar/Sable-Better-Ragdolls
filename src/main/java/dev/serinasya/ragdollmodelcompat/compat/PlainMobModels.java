package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.Installed;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class PlainMobModels {
    private static final String PART_CLASS = "traben.entity_model_features.models.parts.EMFModelPartWithState";
    private static final String OWN_PREFIX = "plain/";

    private record Api(Class<?> part, Method getRoot, Method setVariant, Field variant, Field states) {}
    private record Models(List<Object> roots, boolean changedByPack) {}

    private static boolean plainTextures;
    private static int depth;
    private static boolean apiChecked;
    private static Api api;
    private static final Map<EntityRenderer<?>, Models> MODELS = new WeakHashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES = new HashMap<>();
    private static final Map<String, Boolean> PACK_HAS_MODELS = new HashMap<>();

    private PlainMobModels() {}

    public static void forgetAll() {
        MODELS.clear();
        PACK_HAS_MODELS.clear();
        for (ResourceLocation own : TEXTURES.values()) {
            if (isOwn(own)) Minecraft.getInstance().getTextureManager().release(own);
        }
        TEXTURES.clear();
    }

    public static void run(ResourceLocation entityType, Runnable body) {
        EntityRenderer<?> renderer = null;
        if (active() && entityType != null) {
            renderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers
                    .get(BuiltInRegistries.ENTITY_TYPE.get(entityType));
        }
        run(renderer, body);
    }

    public static void run(EntityRenderer<?> renderer, Runnable body) {
        List<Object> switched = null;
        int[] before = null;
        boolean texturesBefore = plainTextures;
        if (depth == 0 && renderer != null && active()) {
            try {
                Models models = MODELS.computeIfAbsent(renderer, PlainMobModels::collect);
                if (models.changedByPack()) {
                    switched = models.roots();
                    before = new int[switched.size()];
                    for (int i = 0; i < before.length; i++) before[i] = api.variant().getInt(switched.get(i));
                    plainTextures = true;
                    for (Object root : switched) api.setVariant().invoke(root, 0);
                }
            } catch (Throwable t) {
                giveUp(t);
            }
        }
        depth++;
        try {
            body.run();
        } finally {
            depth--;
            plainTextures = texturesBefore;
            if (before != null) {
                try {
                    for (int i = 0; i < before.length; i++) api.setVariant().invoke(switched.get(i), before[i]);
                } catch (Throwable t) {
                    giveUp(t);
                }
            }
        }
    }

    public static boolean running() {
        return depth > 0;
    }

    public static boolean hasPlainTextures() {
        return plainTextures;
    }

    public static boolean fixedShape() {
        return depth > 0 && RenderSystem.isOnRenderThread() && (api != null && !broken || !Installed.EMF);
    }

    private static boolean broken;

    private static void giveUp(Throwable t) {
        if (broken) return;
        broken = true;
        RagdollModelCompatCommon.LOG.warn("Mob ragdolls: could not switch Entity Model Features models, turned off for this session", t);
    }

    private static boolean active() {
        if (!Installed.EMF || broken || !ClientConfig.ENABLED.get() || !ClientConfig.MOB_MODELS.get() || !RenderSystem.isOnRenderThread()) return false;
        if (!apiChecked) {
            apiChecked = true;
            if (Installed.EMF_COMPAT) {
                RagdollModelCompatCommon.LOG.info("Mob ragdolls: Ragdoll Compat: Fresh Animations is installed and does this job, ours stays off");
                return false;
            }
            try {
                Class<?> part = Class.forName(PART_CLASS, false, PlainMobModels.class.getClassLoader());
                Method root = part.getMethod("getRoot");
                Method set = part.getMethod("setVariantStateTo", int.class);
                api = new Api(part, root, set, part.getField("currentModelVariant"), part.getField("allKnownStateVariants"));
                RagdollModelCompatCommon.LOG.info("Mob ragdolls: Entity Model Features found, mobs keep their original shape while ragdolled");
            } catch (Throwable t) {
                RagdollModelCompatCommon.LOG.warn("Mob ragdolls: this Entity Model Features version is not supported, mobs are left as they are ({})", t.toString());
            }
        }
        return api != null;
    }

    private static Models collect(EntityRenderer<?> renderer) {
        Set<Object> roots = Collections.newSetFromMap(new IdentityHashMap<>());
        modelsIn(renderer, roots);
        if (renderer instanceof LivingEntityRenderer<?, ?> living) {
            rootsOf(living.getModel(), roots);
            for (Object layer : living.layers) modelsIn(layer, roots);
        }
        boolean changed = false;
        for (Object root : roots) changed |= changedByPack((ModelPart) root, 0);
        if (ClientConfig.DEBUG_LOG.get()) {
            RagdollModelCompatCommon.LOG.info("mob models {}: emfModels={} changedByPack={}",
                    renderer.getClass().getSimpleName(), roots.size(), changed);
        }
        return new Models(new ArrayList<>(roots), changed);
    }

    private static void modelsIn(Object holder, Set<Object> roots) {
        forEachField(holder, value -> {
            if (value instanceof Model m) rootsOf(m, roots);
            else if (value instanceof Map<?, ?> map) map.values().forEach(v -> rootsOf(v, roots));
            else if (value instanceof Collection<?> c) c.forEach(v -> rootsOf(v, roots));
            else if (value instanceof Object[] a) for (Object o : a) rootsOf(o, roots);
        });
    }

    private static void rootsOf(Object model, Set<Object> roots) {
        if (!(model instanceof Model)) return;
        forEachField(model, value -> {
            if (value instanceof ModelPart p) addRoot(p, roots);
            else if (value instanceof Collection<?> c) for (Object v : c) addRoot(v, roots);
            else if (value != null && value.getClass().isArray() && !value.getClass().getComponentType().isPrimitive()) {
                for (int i = 0; i < Array.getLength(value); i++) addRoot(Array.get(value, i), roots);
            }
        });
    }

    private static void addRoot(Object part, Set<Object> roots) {
        if (!api.part().isInstance(part)) return;
        try {
            Object root = api.getRoot().invoke(part);
            if (root != null) roots.add(root);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void forEachField(Object owner, Consumer<Object> use) {
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    use.accept(f.get(owner));
                } catch (ReflectiveOperationException | RuntimeException e) {
                    if (e instanceof IllegalStateException) throw (IllegalStateException) e;
                }
            }
        }
    }

    private static boolean changedByPack(ModelPart part, int level) {
        if (level > 24 || !api.part().isInstance(part)) return false;
        try {
            Map<?, ?> states = (Map<?, ?>) api.states().get(part);
            Object original = null;
            for (Map.Entry<?, ?> e : states.entrySet()) if (Integer.valueOf(0).equals(e.getKey())) original = e.getValue();
            for (Object state : states.values()) if (original != null && !original.equals(state)) return true;
        } catch (IllegalAccessException e) {
            return false;
        }
        for (ModelPart child : part.children.values()) if (changedByPack(child, level + 1)) return true;
        return false;
    }

    public static ResourceLocation texture(ResourceLocation wanted) {
        if (!plainTextures || wanted == null || isOwn(wanted)) return wanted;
        return TEXTURES.computeIfAbsent(wanted, PlainMobModels::load);
    }

    private static boolean isOwn(ResourceLocation id) {
        return id.getNamespace().equals(RagdollModelCompatCommon.MODID);
    }

    private static ResourceLocation load(ResourceLocation wanted) {
        Minecraft mc = Minecraft.getInstance();
        ResourceManager resources = mc.getResourceManager();
        try {
            List<Resource> stack = resources.getResourceStack(wanted);
            if (stack.isEmpty()) return wanted;
            Resource pick = stack.get(0);
            for (int i = stack.size() - 1; i > 0; i--) {
                if (!hasMobModels(stack.get(i))) {
                    pick = stack.get(i);
                    break;
                }
            }
            ResourceLocation own = ResourceLocation.fromNamespaceAndPath(RagdollModelCompatCommon.MODID,
                    OWN_PREFIX + wanted.getNamespace() + "/" + wanted.getPath());
            try (InputStream in = pick.open()) {
                mc.getTextureManager().register(own, new DynamicTexture(NativeImage.read(in)));
            }
            return own;
        } catch (Exception e) {
            RagdollModelCompatCommon.LOG.warn("Mob ragdolls: could not load the original texture {}, using the pack's", wanted, e);
            return wanted;
        }
    }

    private static boolean hasMobModels(Resource resource) {
        return PACK_HAS_MODELS.computeIfAbsent(resource.sourcePackId(), id -> {
            boolean[] found = {false};
            for (String folder : new String[] {"optifine/cem", "emf/cem"}) {
                try {
                    resource.source().listResources(PackType.CLIENT_RESOURCES, "minecraft", folder, (path, in) -> found[0] = true);
                } catch (RuntimeException e) {
                    RagdollModelCompatCommon.LOG.debug("Could not list {} in {}", folder, id, e);
                }
            }
            return found[0];
        });
    }
}
