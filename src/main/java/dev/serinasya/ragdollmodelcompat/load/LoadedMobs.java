package dev.serinasya.ragdollmodelcompat.load;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;

public final class LoadedMobs {
    private static final Map<ServerLevel, Map<UUID, ?>> READ = new HashMap<>();
    private static int tick = -1;

    private LoadedMobs() {}

    public static Map<UUID, ?> oncePerTick(ServerLevel level, Supplier<Map<UUID, ?>> read) {
        int now = level.getServer().getTickCount();
        if (now != tick) READ.clear();
        tick = now;
        Map<UUID, ?> mobs = READ.get(level);
        if (mobs == null) READ.put(level, mobs = read.get());
        return mobs;
    }

    public static void clear() {
        READ.clear();
        tick = -1;
    }
}
