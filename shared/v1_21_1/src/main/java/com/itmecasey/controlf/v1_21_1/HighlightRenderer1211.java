package com.itmecasey.controlf.v1_21_1;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.client.HighlightGeometry;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.highlight.HighlightColorMath;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

/**
 * 3D block outline renderer for Minecraft 1.21.1.
 */
public final class HighlightRenderer1211 {

    private HighlightRenderer1211() {}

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
        Vec3 camPos = camera.getPosition();
        double timeSec = System.currentTimeMillis() / 1000.0;
        double maxDist = Math.max(1.0, cfg.searchRadius());

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();

        if (cfg.renderThroughWalls()) {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.lineWidth(HighlightColorMath.computeLineWidth(
                cfg.highlightStyle(), cfg.lineThickness(), timeSec, cfg.pulseSpeed()));

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        if (cfg.highlightStyle() == HighlightStyle.FILL_AND_OUTLINE) {
            VertexConsumer fillBuffer = bufferSource.getBuffer(RenderType.debugFilledBox());
            for (ControlFClient.ActiveHighlight h : highlights) {
                BlockPos pos = h.pos();
                double normDist = Math.min(1.0, Math.sqrt(h.distanceSq()) / maxDist);
                float[] c = HighlightColorMath.computeColor(
                        HighlightStyle.FILL_AND_OUTLINE, cfg.highlightColorRgba(), cfg.secondaryColorRgba(),
                        timeSec, normDist, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
                float pad = 0.001f;
                emitFilledBox(fillBuffer, mat,
                        pos.getX() - pad, pos.getY() - pad, pos.getZ() - pad,
                        pos.getX() + 1.0f + pad, pos.getY() + 1.0f + pad, pos.getZ() + 1.0f + pad,
                        c[0], c[1], c[2], c[3] * 0.25f);
            }
            bufferSource.endBatch(RenderType.debugFilledBox());
        }

        VertexConsumer lineBuffer = bufferSource.getBuffer(RenderType.lines());

        for (ControlFClient.ActiveHighlight h : highlights) {
            BlockPos pos = h.pos();
            double normDist = Math.min(1.0, Math.sqrt(h.distanceSq()) / maxDist);
            float pad = 0.002f;
            float minX = pos.getX() - pad;
            float minY = pos.getY() - pad;
            float minZ = pos.getZ() - pad;
            float maxX = pos.getX() + 1.0f + pad;
            float maxY = pos.getY() + 1.0f + pad;
            float maxZ = pos.getZ() + 1.0f + pad;

            HighlightGeometry.emitOutline(minX, minY, minZ, maxX, maxY, maxZ, cfg, timeSec, normDist,
                    (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) -> {
                        lineBuffer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz);
                        lineBuffer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setNormal(nx, ny, nz);
                    });
        }

        if (cfg.showTracerLines() && !highlights.isEmpty()) {
            ControlFClient.ActiveHighlight nearest = highlights.get(0);
            Vec3 look = camera.getLookVector().x == 0 && camera.getLookVector().y == 0 && camera.getLookVector().z == 0
                    ? new Vec3(0, 0, 1)
                    : new Vec3(camera.getLookVector().x, camera.getLookVector().y, camera.getLookVector().z);
            Vec3 start = camPos.add(look.scale(1.5));
            float[] c = HighlightColorMath.computeColor(
                    HighlightStyle.SOLID, cfg.highlightColorRgba(), cfg.secondaryColorRgba(),
                    timeSec, 0.0, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
            lineBuffer.addVertex(mat, (float) start.x, (float) start.y, (float) start.z)
                    .setColor(c[0], c[1], c[2], c[3] * 0.7f).setNormal(0, 1, 0);
            lineBuffer.addVertex(mat, nearest.pos().getX() + 0.5f, nearest.pos().getY() + 0.5f, nearest.pos().getZ() + 0.5f)
                    .setColor(c[0], c[1], c[2], c[3] * 0.7f).setNormal(0, 1, 0);
        }

        bufferSource.endBatch(RenderType.lines());

        if (cfg.renderThroughWalls()) {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.lineWidth(1.0f);
        poseStack.popPose();
    }

    private static void emitFilledBox(
            VertexConsumer buf, Matrix4f mat,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        // Bottom (y0)
        buf.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y0, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y0, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y0, z1).setColor(r, g, b, a);
        // Top (y1)
        buf.addVertex(mat, x0, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y1, z0).setColor(r, g, b, a);
        // North (z0)
        buf.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y1, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y0, z0).setColor(r, g, b, a);
        // South (z1)
        buf.addVertex(mat, x1, y0, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y0, z1).setColor(r, g, b, a);
        // West (x0)
        buf.addVertex(mat, x0, y0, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y1, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        // East (x1)
        buf.addVertex(mat, x1, y0, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z0).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x1, y0, z1).setColor(r, g, b, a);
    }
}
