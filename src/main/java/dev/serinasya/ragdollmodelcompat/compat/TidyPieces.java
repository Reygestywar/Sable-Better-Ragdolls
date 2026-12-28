package dev.serinasya.ragdollmodelcompat.compat;

import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.Box;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.ExtractedPart;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket.Part;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.PufferfishBigModel;
import net.minecraft.client.model.PufferfishMidModel;
import net.minecraft.client.model.PufferfishSmallModel;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.world.phys.AABB;

public final class TidyPieces {
    private static final double SAME_PLACE = 0.1;
    private static final float SAME_SIZE = 2f;
    private static final float SMALL = 0.5f;
    private static final double INSIDE = 0.6;
    private static final int MOST = 12;
    private static final int MAX_PIECES = 64;
    private static final int MAX_NAMES = 64;
    private static EntityModel<?> readModel;
    private static ExtractedMobModel readShape;
    private static boolean warned;

    private TidyPieces() {}

    public static void remember(EntityModel<?> model, ExtractedMobModel shape) {
        readModel = model;
        readShape = shape;
    }

    public static MobRagdollSpawnPacket of(MobRagdollSpawnPacket packet, EntityModel<?> model) {
        try {
            return tidy(packet, model);
        } catch (RuntimeException | LinkageError e) {
            if (!warned) RagdollModelCompatCommon.LOG.warn("The pieces of {} stay as they are", packet.entityType(), e);
            warned = true;
            return packet;
        }
    }

    private static MobRagdollSpawnPacket tidy(MobRagdollSpawnPacket packet, EntityModel<?> model) {
        boolean dressed = model instanceof PlayerModel<?>;
        List<Part> kept = new ArrayList<>(packet.parts());
        boolean breeze = model instanceof BreezeModel<?>;
        kept.removeIf(p -> p.quads().isEmpty() || dressed && p.partName().equals("cloak") || breeze && p.partName().startsWith("wind"));
        if (kept.isEmpty()) return packet;
        for (Part cover : List.copyOf(kept)) {
            if (cover.role() != MobPartRole.OTHER) continue;
            for (int i = 0; i < kept.size(); i++) {
                Part limb = kept.get(i);
                if (limb.role() == MobPartRole.OTHER || !covers(cover, limb)) continue;
                join(kept, cover, i);
                break;
            }
        }
        boolean vanilla = packet.entityType().startsWith("minecraft:");
        if (vanilla && kept.size() > 1 && (puffer(model) || kept.stream().allMatch(p -> p.role() == MobPartRole.OTHER))) kept = whole(kept, model);
        if (readModel == model) {
            Map<String, AABB> boxes = boxes(readShape.parts());
            joinWorn(kept, boxes);
            if (vanilla) joinSmall(kept, boxes);
            boolean fits = kept.size() <= MAX_PIECES;
            if (fits && !vanilla) hangOnHolder(kept);
            if (fits) joinDetails(kept, boxes);
            joinLoose(kept, packet.parts(), readShape.parts(), boxes);
            if (fits && !vanilla) hangOnHolder(kept);
        }
        remember(null, null);
        if (model instanceof WitherBossModel<?>) joinNamed(kept, "tail", "ribcage");
        if (breeze) kept.replaceAll(p -> named(p, List.of(OneBody.DRAW_FACES)));
        if (dressed) giveJacketToBody(kept);
        if (ClientConfig.DEBUG_LOG.get() && kept.size() < packet.parts().size()) {
            RagdollModelCompatCommon.LOG.info("{} falls in {} pieces instead of {}: {}", packet.entityType(), kept.size(),
                    packet.parts().size(), packet.parts().stream().map(p -> p.role() + ":" + p.partName() + "<" + p.parentName() + "/" + (int) volume(p)).toList());
        }
        return new MobRagdollSpawnPacket(packet.entityId(), packet.entityType(), packet.bodyYaw(), kept);
    }

    public static boolean drawFaces(List<String> names) {
        return OneBody.drawFaces(names);
    }

    private static boolean puffer(EntityModel<?> model) {
        return model instanceof PufferfishSmallModel<?> || model instanceof PufferfishMidModel<?> || model instanceof PufferfishBigModel<?>;
    }

    private static boolean covers(Part a, Part b) {
        float scale = Math.max(a.renderScale(), b.renderScale());
        return Math.abs(a.xOffset() - b.xOffset()) < SAME_PLACE * scale && Math.abs(a.yOffset() - b.yOffset()) < SAME_PLACE * scale
                && Math.abs(a.zOffset() - b.zOffset()) < SAME_PLACE * scale && Math.abs(a.xSize() - b.xSize()) < SAME_SIZE * scale
                && Math.abs(a.ySize() - b.ySize()) < SAME_SIZE * scale && Math.abs(a.zSize() - b.zSize()) < SAME_SIZE * scale;
    }

    private static void join(List<Part> kept, Part small, int into) {
        kept.set(into, named(kept.get(into), small.keepPartNames()));
        kept.remove(small);
    }

    private static void joinNamed(List<Part> kept, String small, String into) {
        for (Part p : List.copyOf(kept)) {
            if (!p.partName().equals(small)) continue;
            for (int i = 0; i < kept.size(); i++) {
                if (!kept.get(i).partName().equals(into)) continue;
                join(kept, p, i);
                return;
            }
        }
    }

    private static Part named(Part p, List<String> more) {
        List<String> names = new ArrayList<>(p.keepPartNames());
        more.stream().filter(n -> !names.contains(n)).forEach(names::add);
        return OneBody.with(p, names, p.quads());
    }

    private static List<Part> whole(List<Part> kept, EntityModel<?> model) {
        Part first = kept.getFirst();
        List<Part> one = OneBody.of(model, first.texture(), first.baby(), first.renderScale());
        return one.isEmpty() ? kept : new ArrayList<>(one);
    }

    private static void joinWorn(List<Part> kept, Map<String, AABB> boxes) {
        for (Part worn : List.copyOf(kept)) {
            AABB own = boxes.get(worn.partName());
            if (worn.role() != MobPartRole.OTHER || own == null) continue;
            int into = -1;
            double most = INSIDE;
            for (int i = 0; i < kept.size(); i++) {
                Part p = kept.get(i);
                AABB other = boxes.get(p.partName());
                if (p == worn || other == null || p.role() == MobPartRole.OTHER || size(other) < SMALL * size(own) || !own.intersects(other)) continue;
                double shared = size(own.intersect(other)) / Math.min(size(own), size(other));
                if (shared < most) continue;
                most = shared;
                into = i;
            }
            if (into >= 0) join(kept, worn, into);
        }
    }

    private static double size(AABB box) {
        return box.getXsize() * box.getYsize() * box.getZsize();
    }

    private static void joinSmall(List<Part> kept, Map<String, AABB> boxes) {
        for (Part small : List.copyOf(kept)) {
            AABB own = boxes.get(small.partName());
            if (small.role() != MobPartRole.OTHER && !small.partName().endsWith("_chest") || own == null) continue;
            int into = -1;
            boolean child = kept.stream().anyMatch(p -> p != small && p.partName().equals(small.parentName()));
            for (int i = 0; i < kept.size(); i++) {
                Part p = kept.get(i);
                AABB other = boxes.get(p.partName());
                if (p == small || other == null || volume(small) > SMALL * volume(p)) continue;
                if (child ? !p.partName().equals(small.parentName()) : gap(own, p, boxes) > 1 || longest(own) > longest(other)) continue;
                if (into < 0 || away(own, other) < away(own, boxes.get(kept.get(into).partName()))) into = i;
            }
            if (into >= 0) join(kept, small, into);
        }
    }

    private static void joinDetails(List<Part> kept, Map<String, AABB> boxes) {
        List<Part> left = new ArrayList<>(kept);
        left.sort(Comparator.comparingDouble(TidyPieces::volume));
        for (int i = 0; i < left.size() && kept.size() > MOST; i++) {
            String name = left.get(i).partName();
            Part small = kept.stream().filter(p -> p.partName().equals(name)).findFirst().orElse(null);
            Part into = small == null ? null : host(small, kept, boxes);
            if (into == null) continue;
            kept.remove(small);
            for (int k = 0; k < kept.size(); k++) {
                Part p = kept.get(k);
                boolean below = name.equals(p.parentName());
                if (p == into) {
                    p = named(p, small.keepPartNames());
                    if (below) p = OneBody.hung(p, small.parentName(), small.pivotX(), small.pivotY(), small.pivotZ());
                } else if (below) {
                    p = OneBody.hung(p, into.partName(), p.pivotX(), p.pivotY(), p.pivotZ());
                }
                kept.set(k, p);
            }
        }
    }

    private static Part host(Part small, List<Part> kept, Map<String, AABB> boxes) {
        AABB own = boxes.get(small.partName());
        if (own == null) return null;
        Part best = null;
        for (Part p : kept) {
            if (p == small || !boxes.containsKey(p.partName()) || p.keepPartNames().size() + small.keepPartNames().size() > MAX_NAMES) continue;
            if (small.role() != MobPartRole.OTHER && p.role() != small.role()) continue;
            if (small.role() == MobPartRole.OTHER && holds(p, small.parentName())) return p;
            if (best == null || gap(own, p, boxes) < gap(own, best, boxes)) best = p;
        }
        return best;
    }

    private static void hangOnHolder(List<Part> kept) {
        for (String name : kept.stream().map(Part::partName).toList()) {
            int at = 0;
            while (at < kept.size() && !kept.get(at).partName().equals(name)) at++;
            if (at == kept.size()) continue;
            Part p = kept.get(at);
            if (kept.stream().anyMatch(q -> q.partName().equals(p.parentName()))) continue;
            for (int i = 0; i < kept.size(); i++) {
                Part holder = kept.get(i);
                if (i == at || !holds(holder, p.parentName())) continue;
                if (p.role() == MobPartRole.OTHER && p.keepPartNames().size() + holder.keepPartNames().size() <= MAX_NAMES) join(kept, p, i);
                else kept.set(at, OneBody.hung(p, holder.partName(), p.pivotX(), p.pivotY(), p.pivotZ()));
                break;
            }
        }
    }

    private static boolean holds(Part p, String name) {
        return name != null && p.keepPartNames().contains(name);
    }

    private static float volume(Part p) {
        return p.xSize() * p.ySize() * p.zSize();
    }

    private static double longest(AABB box) {
        return Math.max(box.getXsize(), Math.max(box.getYsize(), box.getZsize()));
    }

    private static double away(AABB a, AABB b) {
        return a.getCenter().distanceToSqr(b.getCenter());
    }

    private static Map<String, AABB> boxes(List<ExtractedPart> shape) {
        Map<String, AABB> boxes = new HashMap<>();
        for (ExtractedPart e : shape) if (!e.boxes().isEmpty()) boxes.put(e.name(), box(e));
        return boxes;
    }

    private static void joinLoose(List<Part> kept, List<Part> sent, List<ExtractedPart> shape, Map<String, AABB> boxes) {
        for (ExtractedPart e : shape) {
            AABB own = boxes.get(e.name());
            if (own == null || !e.attachment()) continue;
            boolean lost = sent.stream().noneMatch(p -> p.keepPartNames().contains(e.name()));
            int owner = -1, best = -1;
            for (int i = 0; i < kept.size(); i++) {
                Part p = kept.get(i);
                if (p.keepPartNames().contains(e.name())) owner = i;
                else if ((lost || p.role().name().equals(e.role().name())) && boxes.containsKey(p.partName())
                        && (best < 0 || gap(own, p, boxes) < gap(own, kept.get(best), boxes))) best = i;
            }
            if (best < 0 || !lost && (owner < 0 || gap(own, kept.get(best), boxes) + 1 > gap(own, kept.get(owner), boxes))) continue;
            if (owner >= 0) {
                List<String> names = new ArrayList<>(kept.get(owner).keepPartNames());
                names.remove(e.name());
                kept.set(owner, OneBody.with(kept.get(owner), names, kept.get(owner).quads()));
            }
            kept.set(best, named(kept.get(best), List.of(e.name())));
        }
    }

    private static AABB box(ExtractedPart e) {
        AABB all = null;
        for (Box b : e.boxes()) {
            AABB one = new AABB(b.x(), b.y(), b.z(), b.x() + b.width(), b.y() + b.height(), b.z() + b.depth());
            all = all == null ? one : all.minmax(one);
        }
        return all;
    }

    private static double gap(AABB a, Part piece, Map<String, AABB> boxes) {
        AABB b = boxes.get(piece.partName());
        if (b == null) return Double.MAX_VALUE;
        double x = Math.max(0, Math.max(a.minX - b.maxX, b.minX - a.maxX)), y = Math.max(0, Math.max(a.minY - b.maxY, b.minY - a.maxY)),
                z = Math.max(0, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
        return Math.sqrt(x * x + y * y + z * z);
    }

    private static void giveJacketToBody(List<Part> parts) {
        if (parts.stream().noneMatch(p -> p.role() == MobPartRole.TORSO)) return;
        for (int i = 0; i < parts.size(); i++) {
            Part p = parts.get(i);
            List<String> names = new ArrayList<>(p.keepPartNames());
            boolean had = names.remove("jacket"), body = p.role() == MobPartRole.TORSO;
            if (body) names.add("jacket");
            if (had != body) parts.set(i, OneBody.with(p, names, p.quads()));
        }
    }
}
