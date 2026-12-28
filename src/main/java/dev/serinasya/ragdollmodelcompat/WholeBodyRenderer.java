package dev.serinasya.ragdollmodelcompat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.serinasya.ragdollmodelcompat.compat.LookHider;
import dev.serinasya.ragdollmodelcompat.compat.YsmPoser;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class WholeBodyRenderer {
    private static final double BODY_SCALE = 0.9375;
    private static final double MODEL_ORIGIN = 1.501;
    private static final double TORSO_NUDGE_PX = -6.5;

    private record Decision(Provider provider, long tick) {}

    public static boolean drawing;
    public static boolean shadowPass;
    public static Entity hideVehicleOf;
    public static boolean sableHandlerSkipped;

    private static final Map<UUID, Decision> MEMO = new HashMap<>();
    private static final Map<UUID, Long> BLOCKED_UNTIL = new HashMap<>();
    private static Object lastLevel;
    private static boolean corpsesUnknown;
    private static boolean limbPoseBroken;

    private WholeBodyRenderer() {}

    public static void forgetAll() {
        lastLevel = null;
        MEMO.clear();
        BLOCKED_UNTIL.clear();
        LimbPose.forgetAll();
        ProviderDetector.forgetAll();
        YsmPoser.forgetAll();
        LookHider.forgetAll();
    }

    public static void handle(RagdollPartBlockEntity be, float partialTick, PoseStack ps,
                              MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (drawing) return;
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer player;
        Provider provider;
        try {
            if (!ClientConfig.ENABLED.get() || mc.level == null || isCorpse(be) || be.skinProfile() == null
                    || be.skinProfile().getId() == null) return;
            if (mc.level != lastLevel) {
                forgetAll();
                lastLevel = mc.level;
            }
            UUID id = be.skinProfile().getId();
            long now = mc.level.getGameTime();
            if (!shadowPass) LimbPose.record(id, be.bodyPart(), ps.last().pose(), now);
            Long until = BLOCKED_UNTIL.get(id);
            if (until != null && now < until) return;
            Player p = mc.level.getPlayerByUUID(id);
            if (!(p instanceof AbstractClientPlayer acp)) return;
            player = acp;
            if (player == mc.player && ClientConfig.KEEP_VANILLA_IN_FIRST_PERSON.get()
                    && mc.options.getCameraType() == CameraType.FIRST_PERSON) return;
            Decision d = MEMO.get(id);
            if (shadowPass && d == null) return;
            if (!shadowPass && (d == null || d.tick() != now)) {
                d = new Decision(ProviderDetector.detect(mc, player, partialTick, light), now);
                MEMO.put(id, d);
            }
            provider = d.provider();
        } catch (Throwable t) {
            RagdollModelCompatCommon.LOG.warn("Could not decide, using vanilla ragdoll", t);
            return;
        }
        if (provider == Provider.NONE) return;

        ci.cancel();
        if (be.bodyPart() != RagdollPartBlockEntity.BodyPart.TORSO) return;
        try {
            drawWholeBody(mc, player, provider, partialTick, ps, buffer, light);
        } catch (Throwable t) {
            if (shadowPass) throw t;
            RagdollModelCompatCommon.LOG.error("Whole-body draw failed for {}, back to the vanilla ragdoll for 20 seconds",
                    player.getGameProfile().getName(), t);
            BLOCKED_UNTIL.put(player.getUUID(), mc.level.getGameTime() + 400L);
            MEMO.remove(player.getUUID());
            ProviderDetector.forget(player.getUUID());
        }
    }

    private static boolean isCorpse(RagdollPartBlockEntity be) {
        if (corpsesUnknown) return false;
        try {
            return be.isCorpse();
        } catch (NoSuchMethodError e) {
            corpsesUnknown = true;
            return false;
        }
    }

    private static void drawWholeBody(Minecraft mc, AbstractClientPlayer player, Provider provider, float partialTick,
                                      PoseStack ps, MultiBufferSource buffer, int light) {
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        PoseStack.Pose original = ps.last();
        boolean wasInvisible = player.isInvisible();
        boolean hitboxes = d.shouldRenderHitBoxes();
        long now = mc.level.getGameTime();
        LimbPose.Bends limbs = null;
        LookHider.Look look = null;
        drawing = true;
        sableHandlerSkipped = false;
        try {
            player.setInvisible(false);
            if (ClientConfig.STANDING_POSE.get()) hideVehicleOf = player;
            if (ClientConfig.LIMB_POSE.get() && !limbPoseBroken) {
                limbs = shadowPass ? LimbPose.last(player.getUUID(), now) : LimbPose.bends(player.getUUID(), now);
                LimbPose.applying = limbs;
                LimbPose.applyTo = player.getUUID();
                look = LookHider.hide(player);
            }
            MultiBufferSource drawInto = buffer;
            if (provider == Provider.YSM && limbs != null) drawInto = YsmPoser.begin(player, limbs, now, buffer);
            d.setRenderShadow(false);
            d.setRenderHitBoxes(false);
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            double feet = -BODY_SCALE * (MODEL_ORIGIN + TORSO_NUDGE_PX / 16.0);
            ps.translate(0.0, feet + ClientConfig.Y_OFFSET.get(), 0.0);
            float k = ClientConfig.SCALE.get().floatValue();
            if (k != 1.0f) ps.scale(k, k, k);
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            ps.mulPose(Axis.YP.rotationDegrees(bodyYaw));
            float yaw = Mth.rotLerp(partialTick, player.yRotO, player.getYRot());
            d.render(player, 0.0, 0.0, 0.0, yaw, partialTick, ps, drawInto, light);
        } finally {
            YsmPoser.end();
            if (look != null) look.show();
            hideVehicleOf = null;
            LimbPose.applying = null;
            LimbPose.applyTo = null;
            while (ps.last() != original) ps.popPose();
            player.setInvisible(wasInvisible);
            d.setRenderShadow(true);
            d.setRenderHitBoxes(hitboxes);
            drawing = false;
        }
    }

    public static void limbPoseFailed(Throwable t) {
        if (limbPoseBroken) return;
        limbPoseBroken = true;
        RagdollModelCompatCommon.LOG.warn("Limb posing failed, turned off for this session (the model stays stiff)", t);
    }
}
