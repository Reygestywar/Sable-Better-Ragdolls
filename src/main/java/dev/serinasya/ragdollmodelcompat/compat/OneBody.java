package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket.Part;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket.Quad;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSpawnPacket.Vertex;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.nbt.CompoundTag;
import org.joml.Vector3f;

final class OneBody {
    static final String DRAW_FACES = "#ragdollmodelcompat:faces";
    private static final int MAX_FACES = 128;

    private OneBody() {}

    static boolean drawFaces(List<String> names) {
        return names.contains(DRAW_FACES);
    }

    static Part with(Part p, List<String> names, List<Quad> quads) {
        return new Part(p.role(), p.partName(), names, p.texture(), p.parentName(), p.variantData(), p.baby(), p.renderScale(),
                p.xOffset(), p.yOffset(), p.zOffset(), p.pivotX(), p.pivotY(), p.pivotZ(), p.rotQx(), p.rotQy(), p.rotQz(), p.rotQw(),
                p.renderQx(), p.renderQy(), p.renderQz(), p.renderQw(), p.xSize(), p.ySize(), p.zSize(), quads);
    }

    static Part hung(Part p, String parent, float pivotX, float pivotY, float pivotZ) {
        return new Part(p.role(), p.partName(), p.keepPartNames(), p.texture(), parent, p.variantData(), p.baby(), p.renderScale(),
                p.xOffset(), p.yOffset(), p.zOffset(), pivotX, pivotY, pivotZ, p.rotQx(), p.rotQy(), p.rotQz(), p.rotQw(),
                p.renderQx(), p.renderQy(), p.renderQz(), p.renderQw(), p.xSize(), p.ySize(), p.zSize(), p.quads());
    }

    static List<Part> of(EntityModel<?> model, String texture, boolean baby, float scale) {
        Faces faces = new Faces(scale);
        Set<ModelPart> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ModelPart root : RestShape.roots(model)) collect(root, new PoseStack(), faces, seen);
        if (faces.quads.isEmpty() || faces.quads.size() > MAX_FACES) return List.of();
        Vector3f centre = new Vector3f(faces.min).add(faces.max).mul(0.5f), size = new Vector3f(faces.max).sub(faces.min);
        Vector3f pivot = faces.scaled(0f, 1.5f, 0f);
        return List.of(new Part(MobPartRole.TORSO, "body", List.of("body", DRAW_FACES), texture, "", new CompoundTag(), baby, 1f,
                centre.x / 16f, (24f - centre.y) / 16f, centre.z / 16f, pivot.x / 16f, (24f - pivot.y) / 16f, pivot.z / 16f,
                0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, Math.max(1f, size.x), Math.max(1f, size.y), Math.max(1f, size.z), List.copyOf(faces.quads)));
    }

    private static void collect(ModelPart part, PoseStack pose, Faces faces, Set<ModelPart> seen) {
        if (!part.visible || !seen.add(part)) return;
        pose.pushPose();
        part.translateAndRotate(pose);
        if (!part.skipDraw) for (ModelPart.Cube cube : part.cubes) cube.compile(pose.last(), faces, 0xF000F0, 0, -1);
        for (ModelPart child : part.children.values()) collect(child, pose, faces, seen);
        pose.popPose();
    }

    private static final class Faces implements VertexConsumer {
        private final float scale;
        private final List<Quad> quads = new ArrayList<>();
        private final List<Vertex> corners = new ArrayList<>(4);
        private final Vector3f min = new Vector3f(Float.MAX_VALUE), max = new Vector3f(-Float.MAX_VALUE);
        private Vector3f at;
        private float u, v;

        Faces(float scale) {
            this.scale = scale;
        }

        private Vector3f scaled(float x, float y, float z) {
            return new Vector3f(x * 16f * scale, 24f - (24f - y * 16f) * scale, z * 16f * scale);
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            at = scaled(x, y, z);
            min.min(at);
            max.max(at);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            corners.add(new Vertex(at.x, at.y, at.z, u, v));
            if (corners.size() < 4) return this;
            quads.add(new Quad(List.copyOf(corners), x, y, z));
            corners.clear();
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }
    }
}
