package com.itmecasey.controlf.core.highlight;

import com.itmecasey.controlf.core.config.HighlightStyle;

/**
 * Pure-math color and animation helpers for 3D block outline rendering.
 */
public final class HighlightColorMath {

    private HighlightColorMath() {}

    public static int parseHexRgba(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        String s = hex.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        try {
            if (s.length() == 6) {
                int rgb = Integer.parseUnsignedInt(s, 16);
                return (rgb << 8) | 0xFF;
            }
            if (s.length() == 8) {
                return (int) Long.parseLong(s, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }

    /**
     * Computes RGBA floats [0..1] for the given highlight style, time, distance, and edge phase.
     *
     * @param style          highlight style
     * @param baseRgba       primary color (0xRRGGBBAA)
     * @param secondaryRgba  secondary color (0xRRGGBBAA)
     * @param timeSec        elapsed time in seconds
     * @param normalizedDist 0.0 (at player) to 1.0 (at max radius)
     * @param edgePhase      0.0..1.0 offset along block edges (used by RAINBOW_RUN)
     * @param pulseSpeed     pulse speed multiplier
     * @param rainbowSpeed   rainbow cycle speed multiplier
     * @return float[4] {r, g, b, a}
     */
    public static float[] computeColor(
            HighlightStyle style,
            int baseRgba,
            int secondaryRgba,
            double timeSec,
            double normalizedDist,
            double edgePhase,
            float pulseSpeed,
            float rainbowSpeed
    ) {
        float r1 = ((baseRgba >>> 24) & 0xFF) / 255.0f;
        float g1 = ((baseRgba >>> 16) & 0xFF) / 255.0f;
        float b1 = ((baseRgba >>> 8) & 0xFF) / 255.0f;
        float a1 = (baseRgba & 0xFF) / 255.0f;

        switch (style) {
            case PULSING -> {
                double wave = 0.5 + 0.5 * Math.sin(timeSec * 4.0 * pulseSpeed);
                float alpha = (float) (a1 * (0.30 + 0.70 * wave));
                return new float[]{r1, g1, b1, alpha};
            }
            case RAINBOW_RUN -> {
                float hue = (float) ((timeSec * 0.45 * rainbowSpeed + edgePhase) % 1.0);
                if (hue < 0) hue += 1.0f;
                float[] rgb = hsvToRgb(hue, 0.90f, 1.0f);
                return new float[]{rgb[0], rgb[1], rgb[2], a1};
            }
            case DISTANCE_GRADIENT -> {
                float r2 = ((secondaryRgba >>> 24) & 0xFF) / 255.0f;
                float g2 = ((secondaryRgba >>> 16) & 0xFF) / 255.0f;
                float b2 = ((secondaryRgba >>> 8) & 0xFF) / 255.0f;
                float a2 = (secondaryRgba & 0xFF) / 255.0f;
                float t = (float) Math.max(0.0, Math.min(1.0, normalizedDist));
                return new float[]{
                        r1 + (r2 - r1) * t,
                        g1 + (g2 - g1) * t,
                        b1 + (b2 - b1) * t,
                        a1 + (a2 - a1) * t
                };
            }
            case SOLID, CORNER_BRACKETS, FILL_AND_OUTLINE -> {
                return new float[]{r1, g1, b1, a1};
            }
        }
        return new float[]{r1, g1, b1, a1};
    }

    public static float computeLineWidth(HighlightStyle style, float baseWidth, double timeSec, float pulseSpeed) {
        if (style == HighlightStyle.PULSING) {
            double wave = 0.5 + 0.5 * Math.sin(timeSec * 4.0 * pulseSpeed);
            return (float) (baseWidth * (0.85 + 0.45 * wave));
        }
        return baseWidth;
    }

    public static float[] hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float hPrime = (h % 1.0f) * 6.0f;
        float x = c * (1.0f - Math.abs(hPrime % 2.0f - 1.0f));
        float m = v - c;
        float r = 0, g = 0, b = 0;
        if (hPrime < 1) { r = c; g = x; }
        else if (hPrime < 2) { r = x; g = c; }
        else if (hPrime < 3) { g = c; b = x; }
        else if (hPrime < 4) { g = x; b = c; }
        else if (hPrime < 5) { r = x; b = c; }
        else { r = c; b = x; }
        return new float[]{r + m, g + m, b + m};
    }
}
