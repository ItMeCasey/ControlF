package com.itmecasey.controlf.core;

import com.itmecasey.controlf.core.cache.ClientInventoryCache;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.config.MassStorageMode;
import com.itmecasey.controlf.core.highlight.HighlightColorMath;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoreTests {

    @Test
    void configRoundTripAndClamping(@TempDir Path tempDir) {
        ControlFConfig cfg = ControlFConfig.loadOrCreate(tempDir);
        assertTrue(Files.exists(tempDir.resolve("controlf.toml")));
        assertEquals(24, cfg.searchRadius());
        assertEquals(HighlightStyle.PULSING, cfg.highlightStyle());
        assertEquals(MassStorageMode.CLOSEST_TERMINAL, cfg.massStorageMode());

        cfg.parseToml("""
                [search]
                searchRadius = 999
                massStorageMode = "BOTH"
                [highlight]
                style = "RAINBOW_RUN"
                color = "#FF00AA80"
                """);
        assertEquals(128, cfg.searchRadius());
        assertEquals(MassStorageMode.BOTH, cfg.massStorageMode());
        assertEquals(HighlightStyle.RAINBOW_RUN, cfg.highlightStyle());
        assertEquals(0xFF00AA80, cfg.highlightColorRgba());
    }

    @Test
    void searchQueryMatching() {
        SearchQuery exact = SearchQuery.exactItem("minecraft:iron_ingot");
        assertTrue(exact.matches("minecraft:iron_ingot", "Iron Ingot", List.of("c:ingots")));
        assertFalse(exact.matches("minecraft:gold_ingot", "Gold Ingot", List.of("c:ingots")));

        SearchQuery byMod = SearchQuery.text("@barelystorage");
        assertTrue(byMod.matches("barelystorage:server_rack", "Server Rack", List.of()));
        assertFalse(byMod.matches("minecraft:chest", "Chest", List.of()));

        SearchQuery byTag = SearchQuery.text("#ingots");
        assertTrue(byTag.matches("minecraft:copper_ingot", "Copper Ingot", List.of("c:ingots/copper")));
        assertFalse(byTag.matches("minecraft:stone", "Stone", List.of("c:stones")));
    }

    @Test
    void clientCacheOrdersByDistanceAndRespectsRadius() {
        ClientInventoryCache cache = new ClientInventoryCache();
        cache.recordContainer("minecraft:overworld", 10, 64, 0, "chest",
                List.of(new ClientInventoryCache.CachedItem("minecraft:diamond", "Diamond", 3, List.of())));
        cache.recordContainer("minecraft:overworld", 2, 64, 0, "barrel",
                List.of(new ClientInventoryCache.CachedItem("minecraft:diamond", "Diamond", 1, List.of())));
        cache.recordContainer("minecraft:overworld", 50, 64, 0, "chest",
                List.of(new ClientInventoryCache.CachedItem("minecraft:diamond", "Diamond", 9, List.of())));

        List<SearchResultEntry> found = cache.search("minecraft:overworld", 0, 64, 0, 16, SearchQuery.text("diamond"));
        assertEquals(2, found.size());
        assertEquals(2, found.get(0).x());
        assertEquals(10, found.get(1).x());
    }

    @Test
    void highlightColorMathCurves() {
        float[] pulseA = HighlightColorMath.computeColor(HighlightStyle.PULSING, 0x00FFAAFF, 0xFF0000FF, 0.0, 0.0, 0.0, 1.0f, 1.0f);
        assertEquals(4, pulseA.length);
        assertTrue(pulseA[3] > 0.0f && pulseA[3] <= 1.0f);

        float[] rainbow = HighlightColorMath.computeColor(HighlightStyle.RAINBOW_RUN, 0xFFFFFFFF, 0xFFFFFFFF, 1.2, 0.5, 0.25, 1.0f, 1.0f);
        assertTrue(rainbow[0] >= 0f && rainbow[1] >= 0f && rainbow[2] >= 0f);
    }
}
