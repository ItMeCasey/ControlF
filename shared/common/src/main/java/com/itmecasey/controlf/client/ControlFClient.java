package com.itmecasey.controlf.client;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.compat.HoverItemDetector;
import com.itmecasey.controlf.core.cache.ClientInventoryCache;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.platform.PlatformBridge;
import com.itmecasey.controlf.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Central client-side state & controller for Control+F:
 * - Handles Ctrl+F trigger (hover search vs Search Modal)
 * - Manages active 3D block highlights and expiration
 * - Plays spatial 3D "ding" sounds from matched blocks
 * - Records opened containers into {@link ClientInventoryCache} for unmodded servers
 */
public final class ControlFClient {

    public record ActiveHighlight(BlockPos pos, int count, String sourceType, double distanceSq, long createdAtMs) {}

    private static final List<ActiveHighlight> ACTIVE_HIGHLIGHTS = new ArrayList<>();
    private static final Deque<String> RECENT_SEARCHES = new ArrayDeque<>();
    private static volatile boolean awaitingServerResponse = false;
    private static volatile long serverRequestTimestampMs = 0L;
    private static volatile SearchQuery pendingFallbackQuery = null;
    private static volatile BlockPos lastInteractedBlockPos = null;

    private ControlFClient() {}

    public static void onCtrlFPressed(Screen currentScreen, double mouseX, double mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (currentScreen instanceof AbstractContainerScreen<?> acs) {
            ItemStack hovered = HoverItemDetector.detect(acs, mouseX, mouseY);
            if (!hovered.isEmpty()) {
                String itemId = VersionBridge.Holder.get().getItemId(hovered.getItem());
                dispatchSearch(SearchQuery.exactItem(itemId), hovered.getHoverName().getString());
                return;
            }
        }
        if (currentScreen != null && currentScreen.getClass().getSimpleName().startsWith("SearchModalScreen")) {
            VersionBridge.Holder.get().setScreen(mc, null);
            return;
        }
        VersionBridge.Holder.get().setScreen(mc, VersionBridge.Holder.get().createSearchModal(currentScreen));
    }

    public static void dispatchSearch(SearchQuery query, String displayLabel) {
        if (query == null || query.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        recordRecentSearch(displayLabel != null && !displayLabel.isBlank() ? displayLabel : query.displayLabel());

        ControlFConfig cfg = ControlFMod.config();
        pendingFallbackQuery = query;
        serverRequestTimestampMs = System.currentTimeMillis();
        awaitingServerResponse = true;

        PlatformBridge.Holder.get().sendSearchRequestToServer(
                query.exactItemId(),
                query.textQuery(),
                cfg.searchRadius()
        );
    }

    public static void onSearchResultsReceived(List<SearchResultEntry> results, String queryLabel) {
        awaitingServerResponse = false;
        pendingFallbackQuery = null;
        applyResults(results, queryLabel, false);
    }

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            ACTIVE_HIGHLIGHTS.clear();
            return;
        }

        ControlFConfig cfg = ControlFMod.config();

        // Fallback to client-side session cache if server didn't respond within 250ms (e.g., vanilla server)
        if (awaitingServerResponse && pendingFallbackQuery != null
                && (System.currentTimeMillis() - serverRequestTimestampMs) > 250L) {
            awaitingServerResponse = false;
            SearchQuery q = pendingFallbackQuery;
            pendingFallbackQuery = null;
            if (cfg.enableClientCache()) {
                String dim = VersionBridge.Holder.get().getDimensionId(mc.level);
                BlockPos p = mc.player.blockPosition();
                List<SearchResultEntry> cached = ControlFMod.clientCache()
                        .search(dim, p.getX(), p.getY(), p.getZ(), cfg.searchRadius(), q);
                applyResults(cached, q.displayLabel(), true);
            }
        }

        // Expire highlights after configured duration
        int durationSec = cfg.durationSeconds();
        if (durationSec > 0 && !ACTIVE_HIGHLIGHTS.isEmpty()) {
            long cutoff = System.currentTimeMillis() - (durationSec * 1000L);
            synchronized (ACTIVE_HIGHLIGHTS) {
                ACTIVE_HIGHLIGHTS.removeIf(h -> h.createdAtMs() < cutoff);
            }
        }
    }

    private static void applyResults(List<SearchResultEntry> results, String queryLabel, boolean fromCache) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        long now = System.currentTimeMillis();
        synchronized (ACTIVE_HIGHLIGHTS) {
            ACTIVE_HIGHLIGHTS.clear();
            for (SearchResultEntry e : results) {
                ACTIVE_HIGHLIGHTS.add(new ActiveHighlight(
                        new BlockPos(e.x(), e.y(), e.z()),
                        e.count(),
                        e.sourceType(),
                        e.distanceSq(),
                        now
                ));
            }
        }

        if (results.isEmpty()) {
            VersionBridge.Holder.get().showActionBar(
                    mc.player,
                    Component.literal("Control+F: No nearby matches for \"" + queryLabel + "\""
                            + (fromCache ? " (cached)" : ""))
            );
            return;
        }

        int totalItems = 0;
        for (SearchResultEntry e : results) {
            totalItems += e.count();
        }
        VersionBridge.Holder.get().showActionBar(
                mc.player,
                Component.literal("Control+F: Found " + totalItems + "x \"" + queryLabel + "\" in "
                        + results.size() + (results.size() == 1 ? " location" : " locations")
                        + (fromCache ? " (cached)" : ""))
        );

        // Play spatial 3D ding sound from the nearest matched block(s)
        ControlFConfig cfg = ControlFMod.config();
        if (cfg.playDingSound() && mc.level instanceof ClientLevel clientLevel) {
            int limit = Math.min(cfg.dingMaxBlocks(), results.size());
            VersionBridge vb = VersionBridge.Holder.get();
            for (int i = 0; i < limit; i++) {
                SearchResultEntry e = results.get(i);
                float pitch = 1.15f - (i * 0.08f);
                vb.playSpatialDing(clientLevel, e.x() + 0.5, e.y() + 0.5, e.z() + 0.5, cfg.dingVolume(), pitch);
            }
        }
    }

    public static void recordLastRightClickedBlock(BlockPos pos) {
        lastInteractedBlockPos = pos != null ? pos.immutable() : null;
    }

    public static void onContainerScreenOpened(AbstractContainerScreen<?> screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        BlockPos pos = lastInteractedBlockPos;
        if (pos == null && mc.hitResult instanceof BlockHitResult bhr && mc.hitResult.getType() == HitResult.Type.BLOCK) {
            pos = bhr.getBlockPos();
        }
        if (pos == null) {
            return;
        }

        if (ControlFMod.config().clearOnContainerOpen()) {
            BlockPos target = pos;
            synchronized (ACTIVE_HIGHLIGHTS) {
                Iterator<ActiveHighlight> it = ACTIVE_HIGHLIGHTS.iterator();
                while (it.hasNext()) {
                    if (it.next().pos().equals(target)) {
                        it.remove();
                    }
                }
            }
        }

        captureMenuIntoCache(mc.level, pos, screen.getMenu());
    }

    public static void onContainerScreenClosed(AbstractContainerScreen<?> screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || lastInteractedBlockPos == null) {
            return;
        }
        captureMenuIntoCache(mc.level, lastInteractedBlockPos, screen.getMenu());
    }

    private static void captureMenuIntoCache(ClientLevel level, BlockPos pos, AbstractContainerMenu menu) {
        if (!ControlFMod.config().enableClientCache() || menu == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        VersionBridge vb = VersionBridge.Holder.get();
        List<ClientInventoryCache.CachedItem> items = new ArrayList<>();
        for (Slot slot : menu.slots) {
            if (slot.container == mc.player.getInventory()) {
                continue;
            }
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
                items.add(new ClientInventoryCache.CachedItem(
                        vb.getItemId(stack.getItem()),
                        stack.getHoverName().getString(),
                        stack.getCount(),
                        vb.getItemTags(stack)
                ));
            }
        }
        String dim = vb.getDimensionId(level);
        ControlFMod.clientCache().recordContainer(dim, pos.getX(), pos.getY(), pos.getZ(), "cached", items);
    }

    public static List<ActiveHighlight> getHighlightsSnapshot() {
        synchronized (ACTIVE_HIGHLIGHTS) {
            return List.copyOf(ACTIVE_HIGHLIGHTS);
        }
    }

    public static void clearHighlights() {
        synchronized (ACTIVE_HIGHLIGHTS) {
            ACTIVE_HIGHLIGHTS.clear();
        }
    }

    public static List<String> getRecentSearches() {
        return List.copyOf(RECENT_SEARCHES);
    }

    private static void recordRecentSearch(String label) {
        if (label == null || label.isBlank()) return;
        RECENT_SEARCHES.remove(label);
        RECENT_SEARCHES.addFirst(label);
        while (RECENT_SEARCHES.size() > 8) {
            RECENT_SEARCHES.removeLast();
        }
    }
}
