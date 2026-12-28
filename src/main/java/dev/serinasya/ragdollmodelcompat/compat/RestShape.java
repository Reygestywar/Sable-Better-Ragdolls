package dev.serinasya.ragdollmodelcompat.compat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.EquipmentSlot;

public final class RestShape {
    record Node(ModelPart part, Set<String> names, Node parent) {}
    record Shape(List<Node> nodes, Set<String> names, Map<Wanted, Piece> pieces) {}
    record Wanted(String name, List<String> more) {}
    record Piece(Set<String> known, Set<String> kept, List<Node> shown, Set<ModelPart> elsewhere, Map<Set<String>, Boolean> matches) {}
    private static final Piece NONE = new Piece(Set.of(), Set.of(), List.of(), Set.of(), Map.of());
    private static final float OUT_OF_SIGHT = 100000f;
    private static ModelPart[] held = new ModelPart[64];
    private static float[] poses = new float[64 * 6];
    private static boolean[] flags = new boolean[64 * 2];
    private static int count;
    private static boolean drawing;
    private static boolean foreignLayer;
    private static Piece piece = NONE;

    private RestShape() {}

    public static void hold(EntityModel<?> model, String name, List<String> more) {
        boolean hidden = false;
        Shape shape = FieldCache.shape(model);
        piece = shape.pieces().computeIfAbsent(new Wanted(name, more), w -> piece(shape, w));
        drawing = true;
        for (Node n : shape.nodes()) {
            ModelPart p = n.part();
            keep(p);
            rest(p);
            hidden |= !p.visible || p.skipDraw;
        }
        if (!hidden) return;
        for (Node n : piece.shown()) {
            n.part().skipDraw = false;
            for (Node up = n; up != null; up = up.parent()) up.part().visible = true;
        }
    }

    private static Piece piece(Shape shape, Wanted wanted) {
        Set<String> kept = new HashSet<>(wanted.more());
        kept.add(wanted.name());
        Set<String> known = shape.names().containsAll(kept) ? shape.names() : Set.of();
        List<Node> shown = shape.nodes().stream().filter(n -> !Collections.disjoint(n.names(), kept)).toList();
        return new Piece(known, kept, shown, known.isEmpty() ? Set.of() : elsewhere(shape, shown), new IdentityHashMap<>());
    }

    private static Set<ModelPart> elsewhere(Shape shape, List<Node> shown) {
        Set<ModelPart> own = Collections.newSetFromMap(new IdentityHashMap<>()), above = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Node n : shown) {
            own.add(n.part());
            for (Node up = n; up != null; up = up.parent()) above.add(up.part());
        }
        Set<ModelPart> elsewhere = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Node n : shape.nodes()) {
            if (above.contains(n.part())) continue;
            Node up = n;
            while (up != null && !own.contains(up.part()) && up.part().cubes.isEmpty()) up = up.parent();
            if (up != null && !own.contains(up.part())) elsewhere.add(n.part());
        }
        return elsewhere;
    }

    public static boolean isDrawing() {
        return drawing;
    }

    public static void foreignLayer(boolean on) {
        foreignLayer = on;
    }

    public static boolean belongsElsewhere(ModelPart part) {
        return foreignLayer && piece.elsewhere().contains(part);
    }

    public static boolean wearsElsewhere(EquipmentSlot slot) {
        return drawing && switch (slot) {
            case HEAD -> isElsewhere("head");
            case CHEST -> isElsewhere("body") && isElsewhere("right_arm") && isElsewhere("left_arm");
            case LEGS -> isElsewhere("body") && isElsewhere("right_leg") && isElsewhere("left_leg");
            case FEET -> isElsewhere("right_leg") && isElsewhere("left_leg");
            default -> false;
        };
    }

    public static void cutArmor(HumanoidModel<?> armor) {
        if (!drawing) return;
        cut(armor.head, "head");
        cut(armor.hat, "head");
        cut(armor.body, "body");
        cut(armor.rightArm, "right_arm");
        cut(armor.leftArm, "left_arm");
        cut(armor.rightLeg, "right_leg");
        cut(armor.leftLeg, "left_leg");
    }

    private static void cut(ModelPart part, String name) {
        if (!isElsewhere(name)) return;
        keep(part);
        part.y = OUT_OF_SIGHT;
    }

    private static boolean isElsewhere(String name) {
        return piece.known().contains(name) && !piece.kept().contains(name);
    }

    public static Boolean matches(Set<String> names) {
        if (!drawing) return null;
        Boolean matches = piece.matches().get(names);
        if (matches == null && isOther(names)) return remember(names, false);
        return matches;
    }

    public static boolean remember(Set<String> names, boolean matches) {
        if (drawing) piece.matches().put(names, matches);
        return matches;
    }

    private static boolean isOther(Set<String> names) {
        return Collections.disjoint(names, piece.kept()) && !Collections.disjoint(names, piece.known());
    }

    public static void restLayer(Object layer) {
        if (drawing) FieldCache.layerModels(layer).forEach(RestShape::rest);
    }

    public static void rest(EntityModel<?> model) {
        if (drawing) FieldCache.shape(model).nodes().forEach(n -> rest(n.part()));
    }

    private static void rest(ModelPart p) {
        PartPose pose = p.getInitialPose();
        p.setPos(pose.x, pose.y, pose.z);
        p.setRotation(pose.xRot, pose.yRot, pose.zRot);
    }

    private static void keep(ModelPart p) {
        if (count == held.length) {
            held = Arrays.copyOf(held, count * 2);
            poses = Arrays.copyOf(poses, count * 12);
            flags = Arrays.copyOf(flags, count * 4);
        }
        int at = count * 6;
        poses[at] = p.x;
        poses[at + 1] = p.y;
        poses[at + 2] = p.z;
        poses[at + 3] = p.xRot;
        poses[at + 4] = p.yRot;
        poses[at + 5] = p.zRot;
        flags[count * 2] = p.visible;
        flags[count * 2 + 1] = p.skipDraw;
        held[count++] = p;
    }

    public static void release() {
        for (int i = 0; i < count; i++) {
            ModelPart p = held[i];
            p.setPos(poses[i * 6], poses[i * 6 + 1], poses[i * 6 + 2]);
            p.setRotation(poses[i * 6 + 3], poses[i * 6 + 4], poses[i * 6 + 5]);
            p.visible = flags[i * 2];
            p.skipDraw = flags[i * 2 + 1];
            held[i] = null;
        }
        count = 0;
        drawing = false;
        foreignLayer = false;
        piece = NONE;
    }

    static List<ModelPart> roots(EntityModel<?> model) {
        return FieldCache.shape(model).nodes().stream().filter(n -> n.parent() == null).map(Node::part).toList();
    }

    static Shape shape(Map<String, ModelPart> fields) {
        Map<ModelPart, String> childNames = new IdentityHashMap<>();
        Map<ModelPart, ModelPart> parents = new IdentityHashMap<>();
        fields.values().forEach(p -> below(p, childNames, parents));
        Map<ModelPart, Node> nodes = new IdentityHashMap<>();
        childNames.keySet().forEach(p -> node(p, childNames, parents, fields, nodes));
        fields.values().forEach(p -> node(p, childNames, parents, fields, nodes));
        Set<String> names = new HashSet<>();
        nodes.values().forEach(n -> names.addAll(n.names()));
        return new Shape(new ArrayList<>(nodes.values()), names, new HashMap<>());
    }

    private static void below(ModelPart part, Map<ModelPart, String> names, Map<ModelPart, ModelPart> parents) {
        part.children.forEach((name, child) -> {
            if (names.put(child, name) != null) return;
            parents.put(child, part);
            below(child, names, parents);
        });
    }

    private static Node node(ModelPart part, Map<ModelPart, String> childNames, Map<ModelPart, ModelPart> parents, Map<String, ModelPart> fields,
                             Map<ModelPart, Node> nodes) {
        Node known = nodes.get(part);
        if (known != null) return known;
        ModelPart up = parents.get(part);
        Set<String> names = new HashSet<>();
        if (childNames.containsKey(part)) names.add(childNames.get(part));
        fields.forEach((name, p) -> {
            if (p == part) names.add(name);
        });
        Node made = new Node(part, names, up == null ? null : node(up, childNames, parents, fields, nodes));
        nodes.put(part, made);
        return made;
    }
}
