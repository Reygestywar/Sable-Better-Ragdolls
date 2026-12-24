package dev.serinasya.ragdollmodelcompat;

import dev.serinasya.ragdollmodelcompat.load.LaunchQueue;
import dev.serinasya.ragdollmodelcompat.load.MobLimit;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RagdollModelCompatCommon.MODID)
public class RagdollModelCompatCommon {
    public static final String MODID = "ragdollmodelcompat";
    public static final Logger LOG = LoggerFactory.getLogger("Better Ragdolls");

    public RagdollModelCompatCommon(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> {
            RagdollPieces.newTick();
            LaunchQueue.tick();
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> LaunchQueue.tickEnd());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            LaunchQueue.clear();
            MobLimit.clear();
        });
    }
}
