package dev.serinasya.ragdollmodelcompat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.serinasya.ragdollmodelcompat.compat.FiguraBridge;
import dev.serinasya.ragdollmodelcompat.compat.NoopBuffer;
import dev.serinasya.ragdollmodelcompat.compat.YsmProbe;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;

public final class ProviderDetector {
    private static final int QUICK_RETRY_TICKS = 10;
    private static final int QUICK_RETRIES = 4;

    private record Entry(boolean value, long tick, int noes) {}

    private static final Map<UUID, Entry> YSM_CACHE = new HashMap<>();
    private static final Map<UUID, Provider> LAST_LOGGED = new HashMap<>();

    private ProviderDetector() {}

    public static Provider detect(Minecraft mc, AbstractClientPlayer player, float partialTick, int light) {
        UUID id = player.getUUID();
        Provider result = Provider.NONE;
        if (Installed.YSM && ClientConfig.YSM.get() && ysmActive(mc, player, partialTick, light)) {
            result = Provider.YSM;
        } else if (Installed.FIGURA && ClientConfig.FIGURA.get() && FiguraBridge.hasAvatar(id)) {
            result = Provider.FIGURA;
        }
        if (ClientConfig.DEBUG_LOG.get() && LAST_LOGGED.put(id, result) != result) {
            RagdollModelCompatCommon.LOG.info("{} -> {}", player.getGameProfile().getName(), result);
        }
        return result;
    }

    public static void forget(UUID id) {
        YSM_CACHE.remove(id);
    }

    public static void forgetAll() {
        YSM_CACHE.clear();
        LAST_LOGGED.clear();
    }

    private static boolean ysmActive(Minecraft mc, AbstractClientPlayer player, float partialTick, int light) {
        long now = mc.level.getGameTime();
        Entry e = YSM_CACHE.get(player.getUUID());
        int interval = ClientConfig.PROBE_INTERVAL_TICKS.get();
        if (e != null && !e.value() && e.noes() < QUICK_RETRIES) interval = Math.min(interval, QUICK_RETRY_TICKS);
        if (e != null && now - e.tick() < interval && now >= e.tick()) {
            return e.value();
        }
        boolean value = probe(mc, player, partialTick, light);
        int noes = value ? 0 : e == null || now - e.tick() > 2L * ClientConfig.PROBE_INTERVAL_TICKS.get() || now < e.tick() ? 1 : e.noes() + 1;
        YSM_CACHE.put(player.getUUID(), new Entry(value, now, noes));
        return value;
    }

    private static boolean probe(Minecraft mc, AbstractClientPlayer player, float partialTick, int light) {
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        PoseStack ps = new PoseStack();
        PoseStack.Pose original = ps.last();
        boolean wasInvisible = player.isInvisible();
        boolean hitboxes = d.shouldRenderHitBoxes();
        YsmProbe.vanillaRan = false;
        YsmProbe.takenOver = false;
        WholeBodyRenderer.sableHandlerSkipped = false;
        YsmProbe.probing = true;
        WholeBodyRenderer.drawing = true;
        try {
            player.setInvisible(false);
            d.setRenderShadow(false);
            d.setRenderHitBoxes(false);
            ps.translate(0.0, -4000.0, 0.0);
            ps.scale(0.001f, 0.001f, 0.001f);
            d.render(player, 0.0, 0.0, 0.0, 0.0f, partialTick, ps, NoopBuffer.INSTANCE, light);
            return !YsmProbe.vanillaRan || YsmProbe.takenOver;
        } catch (Throwable t) {
            if (ClientConfig.DEBUG_LOG.get()) {
                RagdollModelCompatCommon.LOG.warn("Could not check the Yes Steve Model character", t);
            }
            return false;
        } finally {
            while (ps.last() != original) ps.popPose();
            YsmProbe.probing = false;
            WholeBodyRenderer.drawing = false;
            player.setInvisible(wasInvisible);
            d.setRenderShadow(true);
            d.setRenderHitBoxes(hitboxes);
        }
    }
}
