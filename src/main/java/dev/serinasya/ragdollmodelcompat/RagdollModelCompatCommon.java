package dev.serinasya.ragdollmodelcompat;

import dev.serinasya.ragdollmodelcompat.load.GetUp;
import dev.serinasya.ragdollmodelcompat.load.LaunchQueue;
import dev.serinasya.ragdollmodelcompat.load.LoadedMobs;
import dev.serinasya.ragdollmodelcompat.load.LostMobs;
import dev.serinasya.ragdollmodelcompat.load.LostPlayers;
import dev.serinasya.ragdollmodelcompat.load.MobLimit;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import dev.serinasya.ragdollmodelcompat.load.WholeBodies;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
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
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> LostPlayers.tick(e.getServer()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LostPlayers::beforeTravel);
        if (Installed.MOB_RAGDOLLS) {
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> LostMobs.tick(e.getServer().getTickCount()));
            NeoForge.EVENT_BUS.addListener(WholeBodies::onExplosion);
            NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent e) -> {
                if (e.loadedFromDisk() && !e.getLevel().isClientSide()) LostMobs.loaded(e.getEntity());
            });
        }
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            LaunchQueue.clear();
            MobLimit.clear();
            GetUp.clear();
            LoadedMobs.clear();
            LostMobs.clear();
            LostPlayers.clear();
        });
    }
}
