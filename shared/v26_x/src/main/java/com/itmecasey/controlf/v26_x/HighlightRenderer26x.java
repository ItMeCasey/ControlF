package com.itmecasey.controlf.v26_x;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.client.HighlightGeometry;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.highlight.HighlightColorMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

import java.util.List;

/**
 * 3D block outline renderer for Minecraft 26.1.2, 26.2, and 26.3.
 */
public final class HighlightRenderer26x {

    private HighlightRenderer26x() {}

    public static void render(PoseStack poseStack, Camera camera) {
        List<ControlFClient.ActiveHighlight> highlights = ControlFClient.getHighlightsSnapshot();
        if (highlights.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        ControlFConfig cfg = ControlFMod.config();
        Vec3 camPos = camera.position();
        double timeSec = System.currentTimeMillis() / 1000.0;
        double maxDist = Math.max(1.0, cfg.searchRadius());
        float lineWidth = HighlightColorMath.computeLineWidth(
                cfg.highlightStyle(), cfg.lineThickness(), timeSec, cfg.pulseSpeed());

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineBuffer = bufferSource.getBuffer(RenderTypes.lines());

        for (ControlFClient.ActiveHighlight h : highlights) {
            BlockPos pos = h.pos();
            VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
            AABB box = shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds();
            double normDist = Math.min(1.0, Math.sqrt(h.distanceSq()) / maxDist);
            float pad = 0.005f;
            float minX = (float) (pos.getX() + box.minX) - pad;
            float minY = (float) (pos.getY() + box.minY) - pad;
            float minZ = (float) (pos.getZ() + box.minZ) - pad;
            float maxX = (float) (pos.getX() + box.maxX) + pad;
            float maxY = (float) (pos.getY() + box.maxY) + pad;
            float maxZ = (float) (pos.getZ() + box.maxZ) + pad;

            HighlightGeometry.emitOutline(minX, minY, minZ, maxX, maxY, maxZ, cfg, timeSec, normDist,
                    (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) -> {
                        lineBuffer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(lineWidth);
                        lineBuffer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(lineWidth);
                    });
        }

        if (cfg.showTracerLines() && !highlights.isEmpty()) {
            ControlFClient.ActiveHighlight nearest = highlights.get(0);
            Vector3fc look = camera.forwardVector();
            Vec3 start = camPos.add(look.x() * 1.5, look.y() * 1.5, look.z() * 1.5);
            float[] c = HighlightColorMath.computeColor(
                    HighlightStyle.SOLID, cfg.highlightColorRgba(), cfg.secondaryColorRgba(),
                    timeSec, 0.0, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
            lineBuffer.addVertex(mat, (float) start.x, (float) start.y, (float) start.z)
                    .setColor(c[0], c[1], c[2], c[3] * 0.7f).setNormal(0, 1, 0).setLineWidth(lineWidth);
            lineBuffer.addVertex(mat, nearest.pos().getX() + 0.5f, nearest.pos().getY() + 0.5f, nearest.pos().getZ() + 0.5f)
                    .setColor(c[0], c[1], c[2], c[3] * 0.7f).setNormal(0, 1, 0).setLineWidth(lineWidth);
        }

        bufferSource.endBatch(RenderTypes.lines());
        poseStack.popPose();
    }
}
