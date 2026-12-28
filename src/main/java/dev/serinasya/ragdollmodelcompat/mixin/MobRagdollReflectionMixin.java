package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer;
import dev.serinasya.ragdollmodelcompat.compat.DeadMobs;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = MobRagdollPartBlockEntityRenderer.class, remap = false)
public abstract class MobRagdollReflectionMixin {
    @Inject(method = "setModelYoung", at = @At("HEAD"), cancellable = true, require = 0)
    private static void rmc$young(EntityModel<?> model, boolean young, CallbackInfo ci) {
        if (FieldCache.setYoung(model, young)) ci.cancel();
    }

    @Inject(method = "setLayerModelsYoung", at = @At("HEAD"), cancellable = true, require = 0, expect = 0)
    private static void rmc$layerYoung(RenderLayer<?, ?> layer, boolean young, CallbackInfo ci) {
        if (FieldCache.setLayerYoung(layer, young)) ci.cancel();
    }

    @WrapMethod(method = "collectLayerModelParts", require = 0)
    private static List<?> rmc$layerPartsOncePerFrame(RenderLayer<?, ?> layer, Operation<List<?>> original) {
        List<?> known = FieldCache.thisFrame(layer);
        return known != null ? known : FieldCache.keep(layer, original.call(layer));
    }

    @WrapOperation(method = {"isBlockRenderingLayer", "inspectLayerModels", "collectLayerModelParts"}, require = 0, at = @At(value = "INVOKE",
            target = "Ljava/lang/Class;getDeclaredFields()[Ljava/lang/reflect/Field;"))
    private static Field[] rmc$fields(Class<?> type, Operation<Field[]> original) {
        return FieldCache.fields(type);
    }

    @Inject(method = "whiteOverlayProgress", at = @At("HEAD"), cancellable = true, require = 0)
    private static void rmc$whiteOverlay(LivingEntityRenderer<?, ?> renderer, LivingEntity mob, float partialTick, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(((LivingEntityRendererAccess) renderer).rmc$whiteOverlay(mob, partialTick));
    }

    @WrapMethod(method = "createFallbackEntity", require = 0)
    private static LivingEntity rmc$oncePerPiece(MobRagdollPartBlockEntity part, Minecraft mc, ResourceLocation type, Operation<LivingEntity> original) {
        return DeadMobs.of(part, () -> original.call(part, mc, type));
    }

    @WrapMethod(method = "method", require = 0)
    private static Method rmc$method(Class<?> type, String name, Class<?>[] parameters, Operation<Method> original) {
        return FieldCache.method(type, name, parameters, () -> original.call(type, name, parameters));
    }
}
