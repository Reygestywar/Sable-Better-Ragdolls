package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer", remap = false)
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
        return FieldCache.perFrame(layer, () -> original.call(layer));
    }

    @WrapMethod(method = "method", require = 0)
    private static Method rmc$method(Class<?> type, String name, Class<?>[] parameters, Operation<Method> original) {
        return FieldCache.method(type, name, parameters, () -> original.call(type, name, parameters));
    }
}
