package com.itmecasey.controlf.search;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.compat.MassStorageScanner;
import com.itmecasey.controlf.core.config.ControlFConfig;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.platform.PlatformBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Performs a 3D outward-expanding inventory search centered on the player's position.
 * Inspects loaded chunk block entities sorted by Euclidean distance (up, down, left, right),
 * covering vanilla containers, loader item APIs (Sophisticated Storage, Functional Storage, etc.),
 * and mass-storage networks (Barely Storage, AE2, Refined Storage).
 */
public final class OutwardBlockScanner {

    private OutwardBlockScanner() {}

    public static List<SearchResultEntry> scanAroundPlayer(ServerPlayer player, SearchQuery query, int requestedRadius) {
        if (player == null || query == null || query.isEmpty()) {
            return List.of();
        }
        ControlFConfig cfg = ControlFMod.config();
        int radius = Math.max(4, Math.min(requestedRadius, cfg.serverMaxRadius()));
        boolean nested = cfg.searchNestedShulkers();

        ServerLevel level = (ServerLevel) player.level();
        BlockPos origin = player.blockPosition();
        double maxDistSq = (double) radius * (double) radius;

        // Gather all loaded block entities within the bounding box, then sort outward from player
        int minChunkX = (origin.getX() - radius) >> 4;
        int maxChunkX = (origin.getX() + radius) >> 4;
        int minChunkZ = (origin.getZ() - radius) >> 4;
        int maxChunkZ = (origin.getZ() + radius) >> 4;

        List<Candidate> candidates = new ArrayList<>();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    BlockPos pos = entry.getKey();
                    double distSq = pos.distSqr(origin);
                    if (distSq <= maxDistSq) {
                        candidates.add(new Candidate(pos, entry.getValue(), distSq));
                    }
                }
            }
        }

        // Sort strictly outward from player (closest first, across X/Y/Z)
        Collections.sort(candidates);

        Map<BlockPos, SearchResultEntry> resultsByPos = new HashMap<>();
        Set<Object> visitedNetworks = new HashSet<>();

        for (Candidate candidate : candidates) {
            BlockPos pos = candidate.pos();
            BlockEntity be = candidate.be();
            if (be == null || be.isRemoved()) {
                continue;
            }

            // 1. Mass Storage Networks (Barely Storage, AE2, Refined Storage)
            if (MassStorageScanner.tryScanMassStorage(
                    level, origin, pos, be, query, nested, cfg.massStorageMode(), visitedNetworks, resultsByPos)) {
                continue;
            }

            // 2. Standard Vanilla Container (chests, barrels, shulkers, hoppers, furnaces, etc.)
            int count = 0;
            String sourceType = "container";
            if (be instanceof Container container) {
                for (int i = 0; i < container.getContainerSize(); i++) {
                    ItemStack stack = container.getItem(i);
                    count += ItemMatchingHelper.countMatching(stack, query, nested);
                }
            }

            // 3. Loader Item Capabilities / Transfer API (Sophisticated Storage, Functional Storage, etc.)
            if (count == 0) {
                int loaderCount = PlatformBridge.Holder.get().countMatchingInLoaderInventory(level, pos, query);
                if (loaderCount > 0) {
                    count = loaderCount;
                    sourceType = "modded_inventory";
                }
            }

            if (count > 0) {
                resultsByPos.putIfAbsent(pos, new SearchResultEntry(
                        pos.getX(), pos.getY(), pos.getZ(), count, sourceType, candidate.distSq()));
            }
        }

        List<SearchResultEntry> sorted = new ArrayList<>(resultsByPos.values());
        Collections.sort(sorted);
        return sorted;
    }

    private record Candidate(BlockPos pos, BlockEntity be, double distSq) implements Comparable<Candidate> {
        @Override
        public int compareTo(Candidate o) {
            return Double.compare(this.distSq, o.distSq);
        }
    }
}
