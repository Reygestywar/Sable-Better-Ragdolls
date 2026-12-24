package dev.serinasya.ragdollmodelcompat.load;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.serinasya.ragdollmodelcompat.CommonConfig;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3dc;

public final class RagdollPieces {
    public interface Mark {
        int rmc$mark();
        void rmc$mark(int value);
        long rmc$asked();
        void rmc$asked(long tick);
    }

    public record Worth(long tick, int count, long nanos, List<SubLevel> subLevels) {}

    public interface Holder {
        Worth rmc$worth();
        void rmc$worth(Worth value);
    }

    private static final int UNKNOWN_LIMIT = -200;
    private static final long WORTH_NANOS = 50_000_000L;
    private static final ThreadLocal<int[]> PATHING = ThreadLocal.withInitial(() -> new int[1]);

    private static final ThreadLocal<Through> THROUGH = ThreadLocal.withInitial(Through::new);

    private static final class Through {
        int depth;
        Level level;
        long tick;
        final List<SubLevel> contraptions = new ArrayList<>();
    }

    private static long collideNanos;
    private static long collideStart;

    private RagdollPieces() {}

    public static boolean isPiece(SubLevel sub) {
        if (!(sub instanceof Mark m)) return false;
        int mark = m.rmc$mark();
        if (mark == 1) return true;
        if (mark == -1) return false;
        long now = sub.getLevel().getGameTime();
        if (mark != 0 && m.rmc$asked() == now) return false;
        m.rmc$asked(now);
        BlockState state = sub.getLevel().getBlockState(sub.getPlot().getCenterBlock());
        if (state.isAir()) {
            m.rmc$mark(mark == 0 ? -2 : mark <= UNKNOWN_LIMIT ? -1 : mark - 1);
            return false;
        }
        boolean piece = state.getBlock().getClass().getName().startsWith("dev.leo.sableplayerragdoll.");
        m.rmc$mark(piece ? 1 : -1);
        return piece;
    }

    public static void beginPath() {
        PATHING.get()[0]++;
    }

    public static void endPath() {
        PATHING.get()[0]--;
    }

    public static SubLevel forPath(SubLevel sub) {
        return sub != null && PATHING.get()[0] > 0 && isPiece(sub) ? null : sub;
    }

    public static void beginThrough() {
        THROUGH.get().depth++;
    }

    public static void endThrough() {
        THROUGH.get().depth--;
    }

    public static void forgetLevel() {
        THROUGH.remove();
    }

    public static Iterable<SubLevel> through(Iterable<SubLevel> all, Level level, BoundingBox3dc bounds) {
        Through p = THROUGH.get();
        if (p.depth <= 0) return all;
        if (p.level != level || p.tick != level.getGameTime()) {
            p.level = level;
            p.tick = level.getGameTime();
            p.contraptions.clear();
            SubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container != null) for (SubLevel sub : container.getAllSubLevels()) if (!isPiece(sub)) p.contraptions.add(sub);
        }
        return inside(p.contraptions, bounds);
    }

    public static List<SubLevel> worthSearching(Level level, LevelEntityGetter<? extends EntityAccess> entities) {
        SubLevelContainer container = SubLevelContainer.getContainer(level);
        if (container == null) return List.of();
        List<? extends SubLevel> all = container.getAllSubLevels();
        if (all.isEmpty()) return List.of();
        Holder holder = (Object) container instanceof Holder h ? h : null;
        Worth last = holder == null ? null : holder.rmc$worth();
        long tick = level.getGameTime();
        long now = System.nanoTime();
        if (last != null && last.tick == tick && last.count == all.size() && now - last.nanos < WORTH_NANOS) return last.subLevels;
        Set<SubLevel> found = new LinkedHashSet<>();
        for (SubLevel sub : all) if (!isPiece(sub)) found.add(sub);
        for (EntityAccess e : entities.getAll()) {
            if (e == null) continue;
            SubLevel in = Sable.HELPER.getContaining(level, e.blockPosition());
            if (in != null) found.add(in);
        }
        List<SubLevel> worth = List.copyOf(found);
        if (holder != null) holder.rmc$worth(new Worth(tick, all.size(), now, worth));
        return worth;
    }

    public static Iterable<SubLevel> inside(List<SubLevel> some, BoundingBox3dc bounds) {
        List<SubLevel> near = null;
        for (SubLevel sub : some) {
            if (sub.isRemoved() || !sub.boundingBox().intersects(bounds)) continue;
            if (near == null) near = new ArrayList<>();
            near.add(sub);
        }
        return near == null ? List.of() : near;
    }

    public static Iterable<SubLevel> nearest(Iterable<SubLevel> all, Entity entity, Vec3 motion, Vec3 inherited) {
        if (!CommonConfig.smooth()) return all;
        AABB box = entity.getBoundingBox().expandTowards(motion.add(inherited)).inflate(0.1);
        Vec3 c = box.getCenter();
        boolean player = entity instanceof Player;
        int max = player ? 64 : CommonConfig.PIECES_PER_MOB.get();
        if (entity.isPassenger() || !player && collideNanos > CommonConfig.COLLIDE_MILLIS.get() * 1_000_000) max = 0;
        List<SubLevel> keep = new ArrayList<>();
        SubLevel[] near = null;
        double[] dist = null;
        int n = 0;
        for (SubLevel sub : all) {
            if (!isPiece(sub)) {
                keep.add(sub);
                continue;
            }
            if (max == 0) continue;
            BoundingBox3dc b = sub.boundingBox();
            Vector3dc now = sub.logicalPose().position(), last = sub.lastPose().position();
            double dx = last.x() - now.x(), dy = last.y() - now.y(), dz = last.z() - now.z();
            if (b.minX() + Math.min(0, dx) > box.maxX || b.maxX() + Math.max(0, dx) < box.minX
                    || b.minY() + Math.min(0, dy) > box.maxY || b.maxY() + Math.max(0, dy) < box.minY
                    || b.minZ() + Math.min(0, dz) > box.maxZ || b.maxZ() + Math.max(0, dz) < box.minZ) continue;
            double x = (b.minX() + b.maxX()) / 2 - c.x, y = (b.minY() + b.maxY()) / 2 - c.y, z = (b.minZ() + b.maxZ()) / 2 - c.z;
            double d = x * x + y * y + z * z;
            if (near == null) {
                near = new SubLevel[max];
                dist = new double[max];
            }
            if (n == max && d >= dist[n - 1]) continue;
            int i = n < max ? n++ : n - 1;
            for (; i > 0 && dist[i - 1] > d; i--) {
                near[i] = near[i - 1];
                dist[i] = dist[i - 1];
            }
            near[i] = sub;
            dist[i] = d;
        }
        for (int i = 0; i < n; i++) keep.add(near[i]);
        return keep;
    }

    public static void collideStart() {
        collideStart = System.nanoTime();
    }

    public static void collideEnd() {
        collideNanos += System.nanoTime() - collideStart;
    }

    public static void newTick() {
        collideNanos = 0;
    }
}
