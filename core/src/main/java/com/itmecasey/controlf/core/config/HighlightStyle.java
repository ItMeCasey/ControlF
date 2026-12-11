package com.itmecasey.controlf.core.config;

/**
 * Available 3D block outline highlight styles.
 */
public enum HighlightStyle {
    SOLID,
    PULSING,
    RAINBOW_RUN,
    DISTANCE_GRADIENT,
    CORNER_BRACKETS,
    FILL_AND_OUTLINE;

    public static HighlightStyle fromString(String value, HighlightStyle fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String norm = value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        for (HighlightStyle style : values()) {
            if (style.name().equals(norm)) {
                return style;
            }
        }
        return fallback;
    }
}
