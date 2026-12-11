package com.itmecasey.controlf.client;

import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.highlight.HighlightColorMath;

/**
 * Generates 3D wireframe edge segments (and optional corner brackets) for all
 * {@link HighlightStyle} variations.
 */
public final class HighlightGeometry {

    @FunctionalInterface
    public interface LineConsumer {
        void accept(float x1, float y1, float z1, float x2, float y2, float z2,
                    float nx, float ny, float nz,
                    float r, float g, float b, float a);
    }

    private HighlightGeometry() {}

    public static void emitOutline(
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            ControlFConfig cfg,
            double timeSec,
            double normalizedDist,
            LineConsumer sink
    ) {
        HighlightStyle style = cfg.highlightStyle();
        int baseRgba = cfg.highlightColorRgba();
        int secRgba = cfg.secondaryColorRgba();

        if (style == HighlightStyle.CORNER_BRACKETS) {
            float[] c = HighlightColorMath.computeColor(
                    style, baseRgba, secRgba, timeSec, normalizedDist, 0.0, cfg.pulseSpeed(), cfg.rainbowSpeed());
            emitCornerBrackets(minX, minY, minZ, maxX, maxY, maxZ, c[0], c[1], c[2], c[3], sink);
            return;
        }

        // 12 box edges with distinct edgePhase [0..1) so RAINBOW_RUN flows around the block
        float[][] edges = {
                // Bottom face (y = minY)
                {minX, minY, minZ, maxX, minY, minZ, 1, 0, 0},
                {maxX, minY, minZ, maxX, minY, maxZ, 0, 0, 1},
                {maxX, minY, maxZ, minX, minY, maxZ, -1, 0, 0},
                {minX, minY, maxZ, minX, minY, minZ, 0, 0, -1},
                // Top face (y = maxY)
                {minX, maxY, minZ, maxX, maxY, minZ, 1, 0, 0},
                {maxX, maxY, minZ, maxX, maxY, maxZ, 0, 0, 1},
                {maxX, maxY, maxZ, minX, maxY, maxZ, -1, 0, 0},
                {minX, maxY, maxZ, minX, maxY, minZ, 0, 0, -1},
                // Vertical pillars
                {minX, minY, minZ, minX, maxY, minZ, 0, 1, 0},
                {maxX, minY, minZ, maxX, maxY, minZ, 0, 1, 0},
                {maxX, minY, maxZ, maxX, maxY, maxZ, 0, 1, 0},
                {minX, minY, maxZ, minX, maxY, maxZ, 0, 1, 0}
        };

        for (int i = 0; i < edges.length; i++) {
            double phase = (style == HighlightStyle.RAINBOW_RUN) ? (i / 12.0) : 0.0;
            float[] c = HighlightColorMath.computeColor(
                    style, baseRgba, secRgba, timeSec, normalizedDist, phase, cfg.pulseSpeed(), cfg.rainbowSpeed());
            float[] e = edges[i];
            sink.accept(e[0], e[1], e[2], e[3], e[4], e[5], e[6], e[7], e[8], c[0], c[1], c[2], c[3]);
        }
    }

    private static void emitCornerBrackets(
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float r, float g, float b, float a,
            LineConsumer sink
    ) {
        float lx = Math.min(0.28f, (x1 - x0) * 0.30f);
        float ly = Math.min(0.28f, (y1 - y0) * 0.30f);
        float lz = Math.min(0.28f, (z1 - z0) * 0.30f);

        float[] xs = {x0, x1};
        float[] ys = {y0, y1};
        float[] zs = {z0, z1};

        for (int xi = 0; xi < 2; xi++) {
            float x = xs[xi];
            float dx = xi == 0 ? lx : -lx;
            for (int yi = 0; yi < 2; yi++) {
                float y = ys[yi];
                float dy = yi == 0 ? ly : -ly;
                for (int zi = 0; zi < 2; zi++) {
                    float z = zs[zi];
                    float dz = zi == 0 ? lz : -lz;
                    sink.accept(x, y, z, x + dx, y, z, xi == 0 ? 1 : -1, 0, 0, r, g, b, a);
                    sink.accept(x, y, z, x, y + dy, z, 0, yi == 0 ? 1 : -1, 0, r, g, b, a);
                    sink.accept(x, y, z, x, y, z + dz, 0, 0, zi == 0 ? 1 : -1, r, g, b, a);
                }
            }
        }
    }
}
