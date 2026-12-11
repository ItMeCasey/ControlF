package com.itmecasey.controlf.core.config;

/**
 * Controls which blocks are highlighted when a match is found inside a mass-storage network
 * (Barely Storage, AE2, Refined Storage).
 */
public enum MassStorageMode {
    /** Highlight only the closest connected terminal (falls back to storage block if no terminal exists). */
    CLOSEST_TERMINAL,
    /** Highlight the drive/rack/storage blocks holding the item. */
    STORAGE_BLOCKS,
    /** Highlight both the closest terminal and the storage blocks. */
    BOTH;

    public static MassStorageMode fromString(String value, MassStorageMode fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String norm = value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        for (MassStorageMode mode : values()) {
            if (mode.name().equals(norm)) {
                return mode;
            }
        }
        return fallback;
    }
}
