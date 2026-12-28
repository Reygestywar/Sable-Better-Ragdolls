package dev.serinasya.ragdollmodelcompat.load;

import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.level.ExplosionEvent;

public final class WholeBodies {
    private WholeBodies() {}

    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) event.getAffectedBlocks().removeIf(pos -> isAlive(level, pos));
    }

    private static boolean isAlive(ServerLevel level, BlockPos pos) {
        SubLevel sub = Sable.HELPER.getContaining(level, pos);
        return sub != null && RagdollPieces.isPiece(sub)
                && level.getBlockEntity(sub.getPlot().getCenterBlock()) instanceof MobRagdollPartBlockEntity part
                && part.sourceEntityId() != null
                && level.getEntity(part.sourceEntityId()) instanceof LivingEntity mob && mob.isAlive();
    }
}
