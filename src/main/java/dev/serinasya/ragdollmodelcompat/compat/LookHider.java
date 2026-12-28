package dev.serinasya.ragdollmodelcompat.compat;

import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

public final class LookHider {
    private static final Map<UUID, Float> FACING = new HashMap<>();
    private static final List<Look> HIDDEN = new ArrayList<>();

    private LookHider() {}

    public static void hideAll() {
        showAll();
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !ClientConfig.ENABLED.get() || !ClientConfig.LIMB_POSE.get()) return;
        for (Player player : level.players()) {
            if (player.getVehicle() instanceof RagdollSeatEntity) HIDDEN.add(hide(player));
            else FACING.remove(player.getUUID());
        }
    }

    public static void showAll() {
        for (Look look : HIDDEN) look.show();
        HIDDEN.clear();
    }

    public static Look hide(Player player) {
        Look look = new Look(player, player.getXRot(), player.xRotO, player.getYRot(), player.yRotO,
                player.yHeadRot, player.yHeadRotO, player.yBodyRot, player.yBodyRotO);
        float facing = FACING.computeIfAbsent(player.getUUID(), id -> player.yBodyRot);
        new Look(player, 0f, 0f, facing, facing, facing, facing, facing, facing).show();
        return look;
    }

    public static void forgetAll() {
        showAll();
        FACING.clear();
    }

    public record Look(Player player, float pitch, float oldPitch, float yaw, float oldYaw,
                       float head, float oldHead, float body, float oldBody) {
        public void show() {
            player.setXRot(pitch);
            player.xRotO = oldPitch;
            player.setYRot(yaw);
            player.yRotO = oldYaw;
            player.yHeadRot = head;
            player.yHeadRotO = oldHead;
            player.yBodyRot = body;
            player.yBodyRotO = oldBody;
        }
    }
}
