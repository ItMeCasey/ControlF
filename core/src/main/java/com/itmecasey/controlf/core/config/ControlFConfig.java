package com.itmecasey.controlf.core.config;

import com.itmecasey.controlf.core.highlight.HighlightColorMath;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Standard TOML configuration for Control+F (shared client + server/common settings).
 * Stored at {@code config/controlf.toml}.
 */
public final class ControlFConfig {

    // [search]
    private int searchRadius = 24;
    private int serverMaxRadius = 48;
    private boolean searchNestedShulkers = true;
    private MassStorageMode massStorageMode = MassStorageMode.CLOSEST_TERMINAL;
    private boolean enableClientCache = true;
    private int maxCacheEntries = 512;

    // [highlight]
    private HighlightStyle highlightStyle = HighlightStyle.PULSING;
    private String highlightColor = "#00FFAAFF";
    private String secondaryColor = "#FF5500FF";
    private float lineThickness = 2.5f;
    private boolean renderThroughWalls = true;
    private int durationSeconds = 15;
    private boolean clearOnContainerOpen = true;
    private boolean showTracerLines = false;
    private boolean showCountLabels = true;
    private float pulseSpeed = 1.0f;
    private float rainbowSpeed = 1.0f;

    // [sound]
    private boolean playDingSound = true;
    private float dingVolume = 0.85f;
    private int dingMaxBlocks = 3;

    public int searchRadius() { return searchRadius; }
    public int serverMaxRadius() { return serverMaxRadius; }
    public boolean searchNestedShulkers() { return searchNestedShulkers; }
    public MassStorageMode massStorageMode() { return massStorageMode; }
    public boolean enableClientCache() { return enableClientCache; }
    public int maxCacheEntries() { return maxCacheEntries; }

    public HighlightStyle highlightStyle() { return highlightStyle; }
    public String highlightColorHex() { return highlightColor; }
    public int highlightColorRgba() { return HighlightColorMath.parseHexRgba(highlightColor, 0x00FFAAFF); }
    public String secondaryColorHex() { return secondaryColor; }
    public int secondaryColorRgba() { return HighlightColorMath.parseHexRgba(secondaryColor, 0xFF5500FF); }
    public float lineThickness() { return lineThickness; }
    public boolean renderThroughWalls() { return renderThroughWalls; }
    public int durationSeconds() { return durationSeconds; }
    public boolean clearOnContainerOpen() { return clearOnContainerOpen; }
    public boolean showTracerLines() { return showTracerLines; }
    public boolean showCountLabels() { return showCountLabels; }
    public float pulseSpeed() { return pulseSpeed; }
    public float rainbowSpeed() { return rainbowSpeed; }
    public boolean playDingSound() { return playDingSound; }
    public float dingVolume() { return dingVolume; }
    public int dingMaxBlocks() { return dingMaxBlocks; }

    public void setSearchRadius(int radius) {
        this.searchRadius = clamp(radius, 4, 128);
    }

    public void setHighlightStyle(HighlightStyle style) {
        if (style != null) {
            this.highlightStyle = style;
        }
    }

    public static ControlFConfig loadOrCreate(Path configDir) {
        ControlFConfig cfg = new ControlFConfig();
        Path file = configDir.resolve("controlf.toml");
        if (Files.exists(file)) {
            try {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                cfg.parseToml(content);
            } catch (IOException ignored) {
                // Fall back to defaults if unreadable
            }
        }
        cfg.save(file);
        return cfg;
    }

    public void parseToml(String content) {
        String section = "";
        Map<String, String> flat = new LinkedHashMap<>();
        for (String rawLine : content.split("\\R")) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim().toLowerCase();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String val = unquote(line.substring(eq + 1).trim());
            flat.put(section.isEmpty() ? key : section + "." + key, val);
        }

        searchRadius = clamp(parseInt(flat.get("search.searchRadius"), searchRadius), 4, 128);
        serverMaxRadius = clamp(parseInt(flat.get("search.serverMaxRadius"), serverMaxRadius), 4, 128);
        searchNestedShulkers = parseBool(flat.get("search.searchNestedShulkers"), searchNestedShulkers);
        massStorageMode = MassStorageMode.fromString(flat.get("search.massStorageMode"), massStorageMode);
        enableClientCache = parseBool(flat.get("search.enableClientCache"), enableClientCache);
        maxCacheEntries = clamp(parseInt(flat.get("search.maxCacheEntries"), maxCacheEntries), 32, 4096);

        highlightStyle = HighlightStyle.fromString(flat.get("highlight.style"), highlightStyle);
        if (flat.containsKey("highlight.color")) {
            highlightColor = flat.get("highlight.color");
        }
        if (flat.containsKey("highlight.secondaryColor")) {
            secondaryColor = flat.get("highlight.secondaryColor");
        }
        lineThickness = clampFloat(parseFloat(flat.get("highlight.lineThickness"), lineThickness), 0.5f, 10.0f);
        renderThroughWalls = parseBool(flat.get("highlight.renderThroughWalls"), renderThroughWalls);
        durationSeconds = clamp(parseInt(flat.get("highlight.durationSeconds"), durationSeconds), 0, 600);
        clearOnContainerOpen = parseBool(flat.get("highlight.clearOnContainerOpen"), clearOnContainerOpen);
        showTracerLines = parseBool(flat.get("highlight.showTracerLines"), showTracerLines);
        showCountLabels = parseBool(flat.get("highlight.showCountLabels"), showCountLabels);
        pulseSpeed = clampFloat(parseFloat(flat.get("highlight.pulseSpeed"), pulseSpeed), 0.1f, 5.0f);
        rainbowSpeed = clampFloat(parseFloat(flat.get("highlight.rainbowSpeed"), rainbowSpeed), 0.1f, 5.0f);

        playDingSound = parseBool(flat.get("sound.playDingSound"), playDingSound);
        dingVolume = clampFloat(parseFloat(flat.get("sound.dingVolume"), dingVolume), 0.0f, 2.0f);
        dingMaxBlocks = clamp(parseInt(flat.get("sound.dingMaxBlocks"), dingMaxBlocks), 1, 16);
    }

    public void save(Path file) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Control+F Configuration (config/controlf.toml)\n");
        sb.append("# Changes are loaded on startup.\n\n");

        sb.append("[search]\n");
        sb.append("# How far (in blocks) to search outward from the player on X, Y, and Z.\n");
        sb.append("# Integer range: 4 - 128\n");
        sb.append("searchRadius = ").append(searchRadius).append('\n');
        sb.append("# Maximum search radius allowed by the server (caps client requests).\n");
        sb.append("# Integer range: 4 - 128\n");
        sb.append("serverMaxRadius = ").append(serverMaxRadius).append('\n');
        sb.append("# Whether to also inspect Shulker Boxes and container items nested inside chests.\n");
        sb.append("# Available values: true, false\n");
        sb.append("searchNestedShulkers = ").append(searchNestedShulkers).append('\n');
        sb.append("# Which block(s) to highlight when a match is found inside a mass-storage network\n");
        sb.append("# (Barely Storage, Applied Energistics 2, Refined Storage).\n");
        sb.append("# Available text values:\n");
        sb.append("#   \"CLOSEST_TERMINAL\" - Highlight only the closest connected terminal (falls back to storage block if none)\n");
        sb.append("#   \"STORAGE_BLOCKS\"   - Highlight the drives/racks/storage blocks holding the item\n");
        sb.append("#   \"BOTH\"             - Highlight both the closest terminal and the storage blocks\n");
        sb.append("massStorageMode = \"").append(massStorageMode.name()).append("\"\n");
        sb.append("# Cache containers you open during your session so Ctrl+F works on vanilla/unmodded servers.\n");
        sb.append("# Available values: true, false\n");
        sb.append("enableClientCache = ").append(enableClientCache).append('\n');
        sb.append("# Maximum number of containers kept in the client session cache.\n");
        sb.append("# Integer range: 32 - 4096\n");
        sb.append("maxCacheEntries = ").append(maxCacheEntries).append('\n');
        sb.append('\n');

        sb.append("[highlight]\n");
        sb.append("# Visual outline style drawn around matched blocks.\n");
        sb.append("# Available text values:\n");
        sb.append("#   \"SOLID\"             - Crisp constant wireframe outline in primary color\n");
        sb.append("#   \"PULSING\"           - Smoothly pulses opacity and line thickness over time\n");
        sb.append("#   \"RAINBOW_RUN\"       - Animated rainbow spectrum flowing around the block edges\n");
        sb.append("#   \"DISTANCE_GRADIENT\" - Blends from primary color (near) to secondaryColor (far)\n");
        sb.append("#   \"CORNER_BRACKETS\"   - Minimalist 3D corner ticks on the 8 corners of the bounding box\n");
        sb.append("#   \"FILL_AND_OUTLINE\"  - Translucent box fill paired with a crisp wireframe outline\n");
        sb.append("style = \"").append(highlightStyle.name()).append("\"\n");
        sb.append("# Primary highlight color as a hex string: \"#RRGGBBAA\" (or \"#RRGGBB\").\n");
        sb.append("# Examples: \"#00FFAAFF\" (mint), \"#FFCC00FF\" (gold), \"#33AAFFFF\" (sky blue), \"#FF4455FF\" (red)\n");
        sb.append("color = \"").append(highlightColor).append("\"\n");
        sb.append("# Secondary highlight color as a hex string: \"#RRGGBBAA\" (or \"#RRGGBB\").\n");
        sb.append("# Used as the far-distance color for DISTANCE_GRADIENT and tint for FILL_AND_OUTLINE.\n");
        sb.append("# Examples: \"#FF5500FF\" (orange), \"#AA44FFFF\" (purple), \"#0066FFFF\" (deep blue)\n");
        sb.append("secondaryColor = \"").append(secondaryColor).append("\"\n");
        sb.append("# Wireframe outline thickness in pixels.\n");
        sb.append("# Float range: 0.5 - 10.0\n");
        sb.append("lineThickness = ").append(lineThickness).append('\n');
        sb.append("# Render highlights through walls and solid blocks (X-ray mode).\n");
        sb.append("# Available values: true, false\n");
        sb.append("renderThroughWalls = ").append(renderThroughWalls).append('\n');
        sb.append("# How many seconds highlights remain visible before auto-fading (0 = stay until cleared).\n");
        sb.append("# Integer range: 0 - 600\n");
        sb.append("durationSeconds = ").append(durationSeconds).append('\n');
        sb.append("# Automatically remove the highlight from a container once you open it.\n");
        sb.append("# Available values: true, false\n");
        sb.append("clearOnContainerOpen = ").append(clearOnContainerOpen).append('\n');
        sb.append("# Draw a subtle tracer line from your crosshair to the nearest matched block.\n");
        sb.append("# Available values: true, false\n");
        sb.append("showTracerLines = ").append(showTracerLines).append('\n');
        sb.append("# Show floating item count badges on highlighted blocks.\n");
        sb.append("# Available values: true, false\n");
        sb.append("showCountLabels = ").append(showCountLabels).append('\n');
        sb.append("# Animation speed multiplier for the PULSING style.\n");
        sb.append("# Float range: 0.1 - 5.0\n");
        sb.append("pulseSpeed = ").append(pulseSpeed).append('\n');
        sb.append("# Animation speed multiplier for the RAINBOW_RUN style.\n");
        sb.append("# Float range: 0.1 - 5.0\n");
        sb.append("rainbowSpeed = ").append(rainbowSpeed).append('\n');
        sb.append('\n');

        sb.append("[sound]\n");
        sb.append("# Play a spatialized 3D bell \"ding\" sound from matched inventory blocks.\n");
        sb.append("# Available values: true, false\n");
        sb.append("playDingSound = ").append(playDingSound).append('\n');
        sb.append("# Volume of the spatialized ding sound.\n");
        sb.append("# Float range: 0.0 - 2.0\n");
        sb.append("dingVolume = ").append(dingVolume).append('\n');
        sb.append("# Maximum number of nearest matched blocks that emit the ding sound per search.\n");
        sb.append("# Integer range: 1 - 16\n");
        sb.append("dingMaxBlocks = ").append(dingMaxBlocks).append('\n');

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private static String stripComment(String line) {
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == '#' && !inQuotes) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static String unquote(String val) {
        if (val.length() >= 2 && val.startsWith("\"") && val.endsWith("\"")) {
            return val.substring(1, val.length() - 1);
        }
        return val;
    }

    private static int parseInt(String s, int fallback) {
        if (s == null) return fallback;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return fallback; }
    }

    private static float parseFloat(String s, float fallback) {
        if (s == null) return fallback;
        try { return Float.parseFloat(s.trim()); } catch (NumberFormatException e) { return fallback; }
    }

    private static boolean parseBool(String s, boolean fallback) {
        if (s == null) return fallback;
        if ("true".equalsIgnoreCase(s.trim())) return true;
        if ("false".equalsIgnoreCase(s.trim())) return false;
        return fallback;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clampFloat(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
