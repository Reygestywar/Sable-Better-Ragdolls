package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public final class NoopBuffer implements MultiBufferSource, VertexConsumer {
    public static final NoopBuffer INSTANCE = new NoopBuffer();

    private NoopBuffer() {}

    @Override public VertexConsumer getBuffer(RenderType type) { return this; }
    @Override public VertexConsumer addVertex(float x, float y, float z) { return this; }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
    @Override public VertexConsumer setUv(float u, float v) { return this; }
    @Override public VertexConsumer setUv1(int u, int v) { return this; }
    @Override public VertexConsumer setUv2(int u, int v) { return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
}
