package com.itmecasey.controlf.platform;

import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.List;

/**
 * Loader-specific services implemented by Fabric, Forge, and NeoForge entrypoints.
 */
public interface PlatformBridge {

    Path getConfigDir();

    boolean isModLoaded(String modId);

    void sendSearchRequestToServer(String exactItemId, String textQuery, int radius);

    void sendSearchResultsToPlayer(ServerPlayer player, List<SearchResultEntry> results, String queryLabel);

    /**
     * Scans loader-specific item storage capabilities/APIs at {@code pos}
     * (Fabric ItemStorage.SIDED, ForgeCapabilities.ITEM_HANDLER, NeoForge Capabilities.ItemHandler).
     */
    int countMatchingInLoaderInventory(ServerLevel level, BlockPos pos, SearchQuery query);

    final class Holder {
        private static PlatformBridge instance;

        private Holder() {}

        public static void set(PlatformBridge bridge) {
            instance = bridge;
        }

        public static PlatformBridge get() {
            if (instance == null) {
                throw new IllegalStateException("PlatformBridge has not been initialized");
            }
            return instance;
        }
    }
}
