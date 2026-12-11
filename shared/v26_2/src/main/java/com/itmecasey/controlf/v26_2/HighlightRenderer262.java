package com.itmecasey.controlf.v26_2;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.client.HighlightGeometry;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.highlight.HighlightColorMath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3fc;

import java.util.List;

/**
 * 3D block outline renderer for Minecraft 26.2 and 26.3 using vanilla {@link Gizmos}.
 */
public final class HighlightRenderer262 {

    private HighlightRenderer262() {}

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
        double timeSec = System.currentTimeMillis() / 1000.0;
        double maxDist = Math.max(1.0, cfg.searchRadius());
        float lineWidth = HighlightColorMath.computeLineWidth(
                cfg.highlightStyle(), cfg.lineThickness(), timeSec, cfg.pulseSpeed());
        boolean throughWalls = cfg.renderThroughWalls();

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

            if (cfg.highlightStyle() == HighlightStyle.FILL_AND_OUTLINE) {
                float[] fc = HighlightColorMath.computeColor(
                        HighlightStyle.FILL_AND_OUTLINE, cfg.highlightColorRgba(), cfg.secondaryColorRgba(),
                        timeSec, normDist, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
                AABB fillAabb = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
                GizmoProperties fillProps = Gizmos.cuboid(fillAabb, GizmoStyle.fill(toArgb(fc[0], fc[1], fc[2], fc[3] * 0.25f)));
                if (throughWalls) {
                    fillProps.setAlwaysOnTop();
                }
            }

            HighlightGeometry.emitOutline(minX, minY, minZ, maxX, maxY, maxZ, cfg, timeSec, normDist,
                    (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) -> {
                        int argb = toArgb(r, g, b, a);
                        GizmoProperties props = Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), argb, lineWidth);
                        if (throughWalls) {
                            props.setAlwaysOnTop();
                        }
                    });
        }

        if (cfg.showTracerLines() && !highlights.isEmpty()) {
            ControlFClient.ActiveHighlight nearest = highlights.get(0);
            Vec3 camPos = camera.position();
            Vector3fc look = camera.forwardVector();
            Vec3 start = camPos.add(look.x() * 1.5, look.y() * 1.5, look.z() * 1.5);
            Vec3 end = new Vec3(nearest.pos().getX() + 0.5, nearest.pos().getY() + 0.5, nearest.pos().getZ() + 0.5);
            float[] c = HighlightColorMath.computeColor(
                    HighlightStyle.SOLID, cfg.highlightColorRgba(), cfg.secondaryColorRgba(),
                    timeSec, 0.0, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
            GizmoProperties props = Gizmos.line(start, end, toArgb(c[0], c[1], c[2], c[3] * 0.7f), lineWidth);
            if (throughWalls) {
                props.setAlwaysOnTop();
            }
        }
    }

    private static int toArgb(float r, float g, float b, float a) {
        int ia = Math.max(0, Math.min(255, Math.round(a * 255f)));
        int ir = Math.max(0, Math.min(255, Math.round(r * 255f)));
        int ig = Math.max(0, Math.min(255, Math.round(g * 255f)));
        int ib = Math.max(0, Math.min(255, Math.round(b * 255f)));
        return (ia << 24) | (ir << 16) | (ig << 8) | ib;
    }
}
