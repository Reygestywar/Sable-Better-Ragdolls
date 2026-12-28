package dev.serinasya.ragdollmodelcompat;

import dev.serinasya.ragdollmodelcompat.compat.DeadMobs;
import dev.serinasya.ragdollmodelcompat.compat.FieldCache;
import dev.serinasya.ragdollmodelcompat.compat.PlainMobModels;
import dev.serinasya.ragdollmodelcompat.compat.YsmPoser;
import dev.serinasya.ragdollmodelcompat.compat.YsmProbe;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = RagdollModelCompatCommon.MODID, dist = Dist.CLIENT)
public class RagdollModelCompat {
    private static Boolean sableHook;

    public RagdollModelCompat(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        if (Installed.YSM) modBus.addListener((FMLLoadCompleteEvent event) -> YsmPoser.prepare());
        if (Installed.EMF) {
            modBus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener(
                    (ResourceManagerReloadListener) manager -> PlainMobModels.forgetAll()));
        }
        if (Installed.PLAYER_MODELS) {
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderPlayerEvent.Pre.class, event -> {
                if (!WholeBodyRenderer.drawing || !event.isCanceled()) return;
                if (WholeBodyRenderer.sableHandlerSkipped || sableHookInstalled()) {
                    YsmProbe.takenOver = true;
                } else {
                    event.setCanceled(false);
                }
            });
        }
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre event) -> FieldCache.newFrame());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> leaveWorld());
        List<String> found = new ArrayList<>();
        if (Installed.YSM) found.add("Yes Steve Model");
        if (Installed.FIGURA) found.add("Figura");
        if (Installed.PLAYER_MODELS && Installed.EPIC_FIGHT) found.add("Epic Fight");
        if (Installed.EMF) found.add("Entity Model Features");
        RagdollModelCompatCommon.LOG.info("Loaded. Extra support for: {}", found.isEmpty() ? "nothing" : String.join(", ", found));
    }

    private static void leaveWorld() {
        if (Installed.PLAYER_MODELS) WholeBodyRenderer.forgetAll();
        if (Installed.MOB_RAGDOLLS) DeadMobs.forgetAll();
        RagdollPieces.forgetLevel();
    }

    private static boolean sableHookInstalled() {
        if (sableHook == null) {
            boolean found = false;
            try {
                for (Method m : Class.forName("dev.leo.sableplayerragdoll.neoforge.client.RagdollCameraHelper",
                        false, RagdollModelCompat.class.getClassLoader()).getDeclaredMethods()) {
                    if (m.getName().contains("rmc$skipDuringOwnDraw")) found = true;
                }
            } catch (Throwable t) {
                RagdollModelCompatCommon.LOG.debug("Could not inspect Sable Ragdolls' render handler", t);
            }
            sableHook = found;
        }
        return sableHook;
    }
}
