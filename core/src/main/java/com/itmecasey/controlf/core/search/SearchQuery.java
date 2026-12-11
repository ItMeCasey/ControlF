package com.itmecasey.controlf.core.search;

import java.util.Locale;

/**
 * Represents either an exact item search (from hovering an item/ghost item)
 * or a text query (from the Ctrl+F Search Modal).
 */
public final class SearchQuery {

    private final String exactItemId;
    private final String textQuery;

    private SearchQuery(String exactItemId, String textQuery) {
        this.exactItemId = exactItemId == null || exactItemId.isBlank() ? null : exactItemId.trim().toLowerCase(Locale.ROOT);
        this.textQuery = textQuery == null || textQuery.isBlank() ? null : textQuery.trim().toLowerCase(Locale.ROOT);
    }

    public static SearchQuery exactItem(String itemId) {
        return new SearchQuery(itemId, null);
    }

    public static SearchQuery text(String query) {
        return new SearchQuery(null, query);
    }

    public static SearchQuery of(String exactItemId, String textQuery) {
        return new SearchQuery(exactItemId, textQuery);
    }

    public String exactItemId() { return exactItemId; }
    public String textQuery() { return textQuery; }
    public boolean isExact() { return exactItemId != null; }
    public boolean isEmpty() { return exactItemId == null && textQuery == null; }

    public String displayLabel() {
        return exactItemId != null ? exactItemId : (textQuery != null ? textQuery : "");
    }

    /**
     * Checks whether a candidate item matches this query.
     * Supports:
     * - Exact registry ID match when {@code exactItemId != null}
     * - {@code @modid} prefix for mod namespace
     * - {@code #tag} prefix for item tags
     * - Substring match against display name or registry ID
     */
    public boolean matches(String candidateItemId, String candidateDisplayName, Iterable<String> candidateTags) {
        if (candidateItemId == null) {
            return false;
        }
        String normId = candidateItemId.toLowerCase(Locale.ROOT);
        if (exactItemId != null) {
            return normId.equals(exactItemId);
        }
        if (textQuery == null) {
            return false;
        }

        if (textQuery.startsWith("@")) {
            String modNeedle = textQuery.substring(1);
            int colon = normId.indexOf(':');
            String ns = colon > 0 ? normId.substring(0, colon) : "minecraft";
            return ns.contains(modNeedle);
        }

        if (textQuery.startsWith("#")) {
            String tagNeedle = textQuery.substring(1);
            if (candidateTags != null) {
                for (String tag : candidateTags) {
                    if (tag != null && tag.toLowerCase(Locale.ROOT).contains(tagNeedle)) {
                        return true;
                    }
                }
            }
            return false;
        }

        if (normId.contains(textQuery)) {
            return true;
        }
        return candidateDisplayName != null && candidateDisplayName.toLowerCase(Locale.ROOT).contains(textQuery);
    }
}
