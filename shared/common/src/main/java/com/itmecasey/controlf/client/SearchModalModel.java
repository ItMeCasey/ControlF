package com.itmecasey.controlf.client;

import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.platform.VersionBridge;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared item-filtering and search-submission logic for {@code SearchModalScreen}
 * across MC 1.21.1 and 26.x.
 */
public final class SearchModalModel {

    private final List<ItemStack> allItems = new ArrayList<>();
    private final List<ItemStack> filtered = new ArrayList<>();

    public SearchModalModel() {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) {
                allItems.add(new ItemStack(item));
            }
        }
        updateFilter("");
    }

    public void updateFilter(String text) {
        filtered.clear();
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            int limit = Math.min(45, allItems.size());
            for (int i = 0; i < limit; i++) {
                filtered.add(allItems.get(i));
            }
            return;
        }
        SearchQuery q = SearchQuery.text(trimmed);
        VersionBridge vb = VersionBridge.Holder.get();
        boolean checkTags = trimmed.startsWith("#");
        for (ItemStack stack : allItems) {
            String id = vb.getItemId(stack.getItem());
            String name = stack.getHoverName().getString();
            List<String> tags = checkTags ? vb.getItemTags(stack) : List.of();
            if (q.matches(id, name, tags)) {
                filtered.add(stack);
                if (filtered.size() >= 45) {
                    break;
                }
            }
        }
    }

    public List<ItemStack> filteredItems() {
        return filtered;
    }

    public void submitText(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (!trimmed.isEmpty()) {
            ControlFClient.dispatchSearch(SearchQuery.text(trimmed), trimmed);
        }
    }

    public void submitItem(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String itemId = VersionBridge.Holder.get().getItemId(stack.getItem());
            ControlFClient.dispatchSearch(SearchQuery.exactItem(itemId), stack.getHoverName().getString());
        }
    }
}
