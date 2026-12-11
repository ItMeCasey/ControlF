package com.itmecasey.controlf.core.cache;

import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side session cache of opened containers so Control+F works seamlessly
 * even on vanilla or unmodded servers.
 */
public final class ClientInventoryCache {

    public record CachedItem(String itemId, String displayName, int count, List<String> tags) {}

    public record CachedContainer(String dimension, int x, int y, int z, String sourceType, List<CachedItem> items) {}

    private final Map<String, CachedContainer> entries = new LinkedHashMap<>(64, 0.75f, true);
    private int maxEntries = 512;

    public synchronized void setMaxEntries(int maxEntries) {
        this.maxEntries = Math.max(32, maxEntries);
        trimToMax();
    }

    public synchronized void recordContainer(String dimension, int x, int y, int z, String sourceType, List<CachedItem> items) {
        if (dimension == null || items == null) {
            return;
        }
        String key = key(dimension, x, y, z);
        entries.put(key, new CachedContainer(dimension, x, y, z, sourceType == null ? "cached" : sourceType, List.copyOf(items)));
        trimToMax();
    }

    public synchronized void invalidate(String dimension, int x, int y, int z) {
        if (dimension != null) {
            entries.remove(key(dimension, x, y, z));
        }
    }

    public synchronized void clear() {
        entries.clear();
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized List<SearchResultEntry> search(String dimension, int px, int py, int pz, int radius, SearchQuery query) {
        if (dimension == null || query == null || query.isEmpty()) {
            return List.of();
        }
        long maxDistSq = (long) radius * (long) radius;
        List<SearchResultEntry> results = new ArrayList<>();
        for (CachedContainer c : entries.values()) {
            if (!dimension.equals(c.dimension())) {
                continue;
            }
            long dx = c.x() - px;
            long dy = c.y() - py;
            long dz = c.z() - pz;
            long distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > maxDistSq) {
                continue;
            }
            int matchedCount = 0;
            for (CachedItem item : c.items()) {
                if (query.matches(item.itemId(), item.displayName(), item.tags())) {
                    matchedCount += item.count();
                }
            }
            if (matchedCount > 0) {
                results.add(new SearchResultEntry(c.x(), c.y(), c.z(), matchedCount, c.sourceType(), distSq));
            }
        }
        Collections.sort(results);
        return results;
    }

    private void trimToMax() {
        Iterator<Map.Entry<String, CachedContainer>> it = entries.entrySet().iterator();
        while (entries.size() > maxEntries && it.hasNext()) {
            it.next();
            it.remove();
        }
    }

    private static String key(String dimension, int x, int y, int z) {
        return dimension + ":" + x + "," + y + "," + z;
    }
}
