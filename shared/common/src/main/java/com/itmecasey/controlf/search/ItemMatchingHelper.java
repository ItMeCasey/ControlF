package com.itmecasey.controlf.search;

import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.platform.VersionBridge;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

/**
 * Matches ItemStacks (and nested container contents such as Shulker Boxes) against a {@link SearchQuery}.
 */
public final class ItemMatchingHelper {

    private ItemMatchingHelper() {}

    public static int countMatching(ItemStack stack, SearchQuery query, boolean searchNested) {
        if (stack == null || stack.isEmpty() || query == null || query.isEmpty()) {
            return 0;
        }
        int total = 0;
        if (matchesDirect(stack, query)) {
            total += stack.getCount();
        }
        if (searchNested) {
            ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
            if (contents != null) {
                for (ItemStack nested : VersionBridge.Holder.get().getNestedContainerItems(contents)) {
                    if (!nested.isEmpty() && matchesDirect(nested, query)) {
                        total += nested.getCount();
                    }
                }
            }
        }
        return total;
    }

    public static boolean matchesDirect(ItemStack stack, SearchQuery query) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        VersionBridge bridge = VersionBridge.Holder.get();
        String itemId = bridge.getItemId(stack.getItem());
        String displayName = stack.getHoverName().getString();
        List<String> tags = query.textQuery() != null && query.textQuery().startsWith("#")
                ? bridge.getItemTags(stack)
                : List.of();
        return query.matches(itemId, displayName, tags);
    }
}
