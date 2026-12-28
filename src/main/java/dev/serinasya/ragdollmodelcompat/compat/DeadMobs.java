package dev.serinasya.ragdollmodelcompat.compat;

import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public final class DeadMobs {
    private record Dead(CompoundTag data, LivingEntity mob) {}
    private static final Map<MobRagdollPartBlockEntity, Dead> DEAD = new WeakHashMap<>();

    private DeadMobs() {}

    public static LivingEntity of(MobRagdollPartBlockEntity part, Supplier<LivingEntity> create) {
        Dead dead = DEAD.get(part);
        if (dead == null || dead.data() != part.variantData()) DEAD.put(part, dead = new Dead(part.variantData(), create.get()));
        return dead.mob();
    }

    public static void forgetAll() {
        DEAD.clear();
    }
}
