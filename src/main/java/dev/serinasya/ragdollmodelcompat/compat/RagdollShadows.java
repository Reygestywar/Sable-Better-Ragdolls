package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.dispatcher.SubLevelRenderDispatcher;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import dev.serinasya.ragdollmodelcompat.WholeBodyRenderer;
import dev.serinasya.ragdollmodelcompat.load.RagdollPieces;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class RagdollShadows {
    private static boolean broken;

    private RagdollShadows() {}

    public static void draw(PoseStack pose, MultiBufferSource buffer, float partialTick, double x, double y, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (broken || level == null || !ClientConfig.ENABLED.get() || !ClientConfig.SHADOWS.get()) return;
        PoseStack.Pose before = pose.last();
        WholeBodyRenderer.shadowPass = true;
        try {
            Pieces.draw(level, pose, buffer, partialTick, x, y, z);
        } catch (RuntimeException | LinkageError e) {
            broken = true;
            RagdollModelCompatCommon.LOG.warn("Ragdolled players have no shadow for this session", e);
        } finally {
            while (pose.last() != before) pose.popPose();
            WholeBodyRenderer.shadowPass = false;
        }
    }

    private record Pieces(PoseStack pose, MultiBufferSource buffer) implements SubLevelRenderDispatcher.BlockEntityRenderer {
        static void draw(ClientLevel level, PoseStack pose, MultiBufferSource buffer, float partialTick, double x, double y, double z) {
            ClientSubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container == null) return;
            List<ClientSubLevel> pieces = new ArrayList<>();
            for (ClientSubLevel sub : container.getAllSubLevels()) if (RagdollPieces.isPiece(sub)) pieces.add(sub);
            if (pieces.isEmpty()) return;
            SubLevelRenderDispatcher.get().renderBlockEntities(pieces, new Pieces(pose, buffer), x, y, z, partialTick);
        }

        @Override
        public void renderSingleBE(BlockEntity piece, PoseStack place, float partialTick, double x, double y, double z) {
            if (!(piece instanceof RagdollPartBlockEntity)) return;
            BlockPos at = piece.getBlockPos();
            pose.pushPose();
            pose.mulPose(place.last().pose());
            pose.translate(at.getX() - x, at.getY() - y, at.getZ() - z);
            getBlockEntityRenderDispatcher().render(piece, partialTick, pose, buffer);
            pose.popPose();
        }

        @Override
        public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
            return Minecraft.getInstance().getBlockEntityRenderDispatcher();
        }
    }
}
