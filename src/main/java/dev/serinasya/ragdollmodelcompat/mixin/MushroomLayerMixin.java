package dev.serinasya.ragdollmodelcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.PlainMobModels;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.MushroomCowMushroomLayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MushroomCowMushroomLayer.class)
public abstract class MushroomLayerMixin {
    @Shadow @Final private BlockRenderDispatcher blockRenderer;

    @WrapMethod(method = "renderMushroomBlock", require = 0)
    private void rmc$originalMushroom(PoseStack pose, MultiBufferSource buffer, int light, boolean outline, BlockState mushroom, int overlay,
                                      BakedModel shape, Operation<Void> original) {
        if (!outline && PlainMobModels.hasPlainTextures()) blockRenderer.renderSingleBlock(mushroom, pose, buffer, light, overlay);
        else original.call(pose, buffer, light, outline, mushroom, overlay, shape);
    }
}
