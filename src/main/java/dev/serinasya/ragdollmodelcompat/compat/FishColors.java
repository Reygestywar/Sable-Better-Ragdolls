package dev.serinasya.ragdollmodelcompat.compat;

import dev.serinasya.ragdollmodelcompat.mixin.LivingEntityRendererAccess;
import dev.serinasya.ragdollmodelcompat.mixin.TropicalFishRendererAccess;
import net.minecraft.client.model.ColorableHierarchicalModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.TropicalFish;

public final class FishColors {
    private static ColorableHierarchicalModel<TropicalFish> colored;

    private FishColors() {}

    public static void choose(LivingEntityRenderer<?, ?> renderer, LivingEntity mob) {
        if (!(mob instanceof TropicalFish fish) || !((Object) renderer instanceof TropicalFishRendererAccess models)) return;
        colored = fish.getVariant().base() == TropicalFish.Base.SMALL ? models.rmc$small() : models.rmc$large();
        ((LivingEntityRendererAccess) renderer).rmc$model(colored);
        colored.setColor(fish.getBaseColor().getTextureDiffuseColor());
    }

    public static void release() {
        if (colored != null) colored.setColor(-1);
        colored = null;
    }
}
