package dev.serinasya.ragdollmodelcompat.compat;

import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class SeatHider {
    private static final ThreadLocal<Boolean> YSM_THREAD =
            ThreadLocal.withInitial(() -> Thread.currentThread().getName().startsWith("YSM"));

    public static boolean epicFightMotion;

    private SeatHider() {}

    public static boolean shouldHide(Entity self, Entity vehicle) {
        if (WholeBodyRenderer.hideVehicleOf == self) return true;
        if (!(vehicle instanceof RagdollSeatEntity) || !(self instanceof Player)) return false;
        boolean ysm = YSM_THREAD.get();
        if (!ysm && !epicFightMotion || !self.level().isClientSide()) return false;
        return ClientConfig.SPEC.isLoaded() && ClientConfig.ENABLED.get() && ClientConfig.STANDING_POSE.get()
                && (!ysm || ClientConfig.YSM.get());
    }
}
