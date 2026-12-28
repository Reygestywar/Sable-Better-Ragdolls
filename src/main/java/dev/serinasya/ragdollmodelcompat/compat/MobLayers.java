package dev.serinasya.ragdollmodelcompat.compat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class MobLayers {
    private MobLayers() {}

    public static List<RenderLayer<?, ?>> worn(List<RenderLayer<?, ?>> layers, LivingEntity mob) {
        List<RenderLayer<?, ?>> worn = new ArrayList<>(layers.size());
        for (RenderLayer<?, ?> layer : layers) if (!empty(layer.getClass(), mob)) worn.add(layer);
        return worn;
    }

    private static boolean empty(Class<?> layer, LivingEntity mob) {
        if (layer == HumanoidArmorLayer.class) {
            for (ItemStack armor : mob.getArmorSlots()) if (!armor.isEmpty()) return false;
            return true;
        }
        if (layer == CustomHeadLayer.class) return mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        if (layer == ElytraLayer.class) return mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        return layer == ItemInHandLayer.class && mob.getMainHandItem().isEmpty() && mob.getOffhandItem().isEmpty();
    }
}
