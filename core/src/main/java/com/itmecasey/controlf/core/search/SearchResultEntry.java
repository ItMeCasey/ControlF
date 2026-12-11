package com.itmecasey.controlf.core.search;

/**
 * Single matched container or terminal position returned by a search.
 */
public record SearchResultEntry(
        int x,
        int y,
        int z,
        int count,
        String sourceType,
        double distanceSq
) implements Comparable<SearchResultEntry> {

    @Override
    public int compareTo(SearchResultEntry other) {
        return Double.compare(this.distanceSq, other.distanceSq);
    }
}
