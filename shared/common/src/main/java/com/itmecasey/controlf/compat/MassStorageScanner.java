package com.itmecasey.controlf.compat;

import com.itmecasey.controlf.core.config.MassStorageMode;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.platform.PlatformBridge;
import com.itmecasey.controlf.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reflection-based soft compatibility for mass-storage networks:
 * - Barely Storage (Server Racks, Storage Pool, Storage/Crafting Terminals)
 * - Applied Energistics 2 (ME Drive, ME Chest, ME Storage Bus, ME Terminals)
 * - Refined Storage (Disk Drive, Storage Blocks, Grids)
 *
 * By default ({@link MassStorageMode#CLOSEST_TERMINAL}), highlights only the closest
 * connected terminal on the network holding the matched item (with fallback to the
 * storage block if no terminal is present).
 */
public final class MassStorageScanner {

    private MassStorageScanner() {}

    public static boolean tryScanMassStorage(
            ServerLevel level,
            BlockPos playerOrigin,
            BlockPos pos,
            BlockEntity be,
            SearchQuery query,
            boolean searchNested,
            MassStorageMode mode,
            Set<Object> visitedNetworks,
            Map<BlockPos, SearchResultEntry> resultsByPos
    ) {
        String className = be.getClass().getName();

        if (className.startsWith("com.itmecasey.barelystorage.") && PlatformBridge.Holder.get().isModLoaded("barelystorage")) {
            return scanBarelyStorage(level, playerOrigin, pos, be, query, mode, visitedNetworks, resultsByPos);
        }

        if (className.startsWith("appeng.") && PlatformBridge.Holder.get().isModLoaded("ae2")) {
            return scanAe2(level, playerOrigin, pos, be, query, mode, visitedNetworks, resultsByPos);
        }

        if (className.startsWith("com.refinedmods.refinedstorage.") && PlatformBridge.Holder.get().isModLoaded("refinedstorage")) {
            return scanRefinedStorage(level, playerOrigin, pos, be, query, mode, visitedNetworks, resultsByPos);
        }

        return false;
    }

    // -------------------------------------------------------------------------
    // Barely Storage
    // -------------------------------------------------------------------------

    private static boolean scanBarelyStorage(
            ServerLevel level,
            BlockPos playerOrigin,
            BlockPos pos,
            BlockEntity be,
            SearchQuery query,
            MassStorageMode mode,
            Set<Object> visitedNetworks,
            Map<BlockPos, SearchResultEntry> resultsByPos
    ) {
        try {
            Class<?> rackClass = Class.forName("com.itmecasey.barelystorage.block.RackBlockEntity");
            if (!rackClass.isInstance(be)) {
                return false;
            }
            Class<?> netClass = Class.forName("com.itmecasey.barelystorage.StorageNetwork");
            Method findMethod = netClass.getMethod("find", Level.class, BlockPos.class);
            Object network = findMethod.invoke(null, level, pos);
            if (network == null) {
                return false;
            }

            // Deduplicate by the network's rack list identity so each connected network is queried once
            Field racksField = netClass.getField("racks");
            @SuppressWarnings("unchecked")
            List<BlockEntity> racks = (List<BlockEntity>) racksField.get(network);
            if (racks.isEmpty()) {
                return true;
            }
            String netKey = "bs:" + racks.get(0).getBlockPos().asLong();
            if (!visitedNetworks.add(netKey)) {
                return true;
            }

            Method poolMethod = netClass.getMethod("pool");
            Object pool = poolMethod.invoke(network);
            Method viewMethod = pool.getClass().getMethod("view");
            @SuppressWarnings("unchecked")
            Map<Object, Long> view = (Map<Object, Long>) viewMethod.invoke(pool);

            long matchedCount = 0;
            VersionBridge vb = VersionBridge.Holder.get();
            for (Map.Entry<Object, Long> entry : view.entrySet()) {
                Object itemKey = entry.getKey();
                Method idMethod = itemKey.getClass().getMethod("id");
                String itemId = String.valueOf(idMethod.invoke(itemKey));
                Item item = vb.getItemById(itemId);
                String displayName = (item != null && item != Items.AIR) ? new ItemStack(item).getHoverName().getString() : itemId;
                List<String> tags = (item != null && item != Items.AIR && query.textQuery() != null && query.textQuery().startsWith("#"))
                        ? vb.getItemTags(new ItemStack(item))
                        : List.of();
                if (query.matches(itemId, displayName, tags)) {
                    matchedCount += entry.getValue();
                }
            }

            if (matchedCount <= 0) {
                return true;
            }

            int clampedCount = (int) Math.min(Integer.MAX_VALUE, matchedCount);
            BlockPos closestTerminal = findClosestBarelyStorageTerminal(level, playerOrigin, racks.get(0).getBlockPos());

            addMassStorageMatches(playerOrigin, pos, closestTerminal, clampedCount, "barelystorage", mode, racks, resultsByPos);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static BlockPos findClosestBarelyStorageTerminal(ServerLevel level, BlockPos playerOrigin, BlockPos networkSeed) {
        try {
            Class<?> terminalBlockClass = Class.forName("com.itmecasey.barelystorage.block.TerminalBlock");
            Class<?> netGraphClass = Class.forName("com.itmecasey.barelystorage.NetGraph");
            Class<?> netClass = Class.forName("com.itmecasey.barelystorage.StorageNetwork");

            // Use StorageNetwork.CACHE or scan nearby around player/networkSeed for TerminalBlock belonging to same network
            BlockPos best = null;
            double bestDistSq = Double.MAX_VALUE;
            int searchR = 32;
            BlockPos min = playerOrigin.offset(-searchR, -searchR, -searchR);
            BlockPos max = playerOrigin.offset(searchR, searchR, searchR);
            for (BlockPos p : BlockPos.betweenClosed(min, max)) {
                Block block = level.getBlockState(p).getBlock();
                if (terminalBlockClass.isInstance(block)) {
                    double d = p.distSqr(playerOrigin);
                    if (d < bestDistSq) {
                        // Verify same network if possible
                        Method findMethod = netClass.getMethod("find", Level.class, BlockPos.class);
                        Object net = findMethod.invoke(null, level, p.immutable());
                        if (net != null) {
                            @SuppressWarnings("unchecked")
                            List<BlockEntity> termRacks = (List<BlockEntity>) netClass.getField("racks").get(net);
                            if (!termRacks.isEmpty() && termRacks.get(0).getBlockPos().equals(networkSeed)) {
                                bestDistSq = d;
                                best = p.immutable();
                            }
                        }
                    }
                }
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Applied Energistics 2 (AE2)
    // -------------------------------------------------------------------------

    private static boolean scanAe2(
            ServerLevel level,
            BlockPos playerOrigin,
            BlockPos pos,
            BlockEntity be,
            SearchQuery query,
            MassStorageMode mode,
            Set<Object> visitedNetworks,
            Map<BlockPos, SearchResultEntry> resultsByPos
    ) {
        try {
            Class<?> hostClass = Class.forName("appeng.api.networking.IInWorldGridNodeHost");
            if (!hostClass.isInstance(be)) {
                return false;
            }
            Method getGridNode = be.getClass().getMethod("getGridNode", net.minecraft.core.Direction.class);
            Object node = getGridNode.invoke(be, net.minecraft.core.Direction.UP);
            if (node == null) {
                for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                    node = getGridNode.invoke(be, dir);
                    if (node != null) break;
                }
            }
            if (node == null) return false;

            Object grid = node.getClass().getMethod("getGrid").invoke(node);
            if (grid == null || !visitedNetworks.add(grid)) {
                return true;
            }

            Object storageService = grid.getClass().getMethod("getStorageService").invoke(grid);
            Object inventory = storageService.getClass().getMethod("getInventory").invoke(storageService);
            Object availableStacks = inventory.getClass().getMethod("getAvailableStacks").invoke(inventory);

            long matchedCount = 0;
            VersionBridge vb = VersionBridge.Holder.get();
            Class<?> aeItemKeyClass = Class.forName("appeng.api.stacks.AEItemKey");

            // KeyCounter implements Iterable<Object2LongMap.Entry<AEKey>>
            for (Object entry : (Iterable<?>) availableStacks) {
                Object key = entry.getClass().getMethod("getKey").invoke(entry);
                if (!aeItemKeyClass.isInstance(key)) continue;
                long amount = (long) entry.getClass().getMethod("getLongValue").invoke(entry);
                ItemStack stack = (ItemStack) aeItemKeyClass.getMethod("toStack").invoke(key);
                String itemId = vb.getItemId(stack.getItem());
                List<String> tags = (query.textQuery() != null && query.textQuery().startsWith("#"))
                        ? vb.getItemTags(stack)
                        : List.of();
                if (query.matches(itemId, stack.getHoverName().getString(), tags)) {
                    matchedCount += amount;
                }
            }

            if (matchedCount <= 0) {
                return true;
            }

            int clampedCount = (int) Math.min(Integer.MAX_VALUE, matchedCount);
            BlockPos closestTerminal = findClosestAe2Terminal(grid, playerOrigin);
            addMassStorageMatches(playerOrigin, pos, closestTerminal, clampedCount, "ae2", mode, List.of(be), resultsByPos);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static BlockPos findClosestAe2Terminal(Object grid, BlockPos playerOrigin) {
        try {
            Method getMachines = grid.getClass().getMethod("getMachines", Class.class);
            // Check common AE2 terminal part/block classes
            String[] terminalClasses = {
                    "appeng.parts.reporting.CraftingTerminalPart",
                    "appeng.parts.reporting.TerminalPart",
                    "appeng.parts.reporting.PatternEncodingTerminalPart",
                    "appeng.blockentity.storage.MEChestBlockEntity"
            };
            BlockPos best = null;
            double bestDistSq = Double.MAX_VALUE;
            for (String clsName : terminalClasses) {
                try {
                    Class<?> cls = Class.forName(clsName);
                    @SuppressWarnings("unchecked")
                    Iterable<Object> nodes = (Iterable<Object>) grid.getClass().getMethod("getMachineNodes", Class.class).invoke(grid, cls);
                    for (Object n : nodes) {
                        Object owner = n.getClass().getMethod("getOwner").invoke(n);
                        BlockPos termPos = extractBlockPos(owner);
                        if (termPos != null) {
                            double d = termPos.distSqr(playerOrigin);
                            if (d < bestDistSq) {
                                bestDistSq = d;
                                best = termPos;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Refined Storage (RS / RS2)
    // -------------------------------------------------------------------------

    private static boolean scanRefinedStorage(
            ServerLevel level,
            BlockPos playerOrigin,
            BlockPos pos,
            BlockEntity be,
            SearchQuery query,
            MassStorageMode mode,
            Set<Object> visitedNetworks,
            Map<BlockPos, SearchResultEntry> resultsByPos
    ) {
        try {
            Method getNetwork = null;
            for (String name : new String[]{"getNetwork", "getNetworkForNode"}) {
                try {
                    getNetwork = be.getClass().getMethod(name);
                    break;
                } catch (NoSuchMethodException ignored) {}
            }
            Object network = getNetwork != null ? getNetwork.invoke(be) : null;
            if (network == null || !visitedNetworks.add(network)) {
                return network != null;
            }

            // RS2 StorageNetworkComponent or RS1 ItemStorageCache
            long matchedCount = 0;
            VersionBridge vb = VersionBridge.Holder.get();
            try {
                Class<?> storageCompClass = Class.forName("com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent");
                Object comp = network.getClass().getMethod("getComponent", Class.class).invoke(network, storageCompClass);
                Collection<?> all = (Collection<?>) storageCompClass.getMethod("getAll").invoke(comp);
                for (Object resourceAmount : all) {
                    Object resource = resourceAmount.getClass().getMethod("resource").invoke(resourceAmount);
                    long amount = (long) resourceAmount.getClass().getMethod("amount").invoke(resourceAmount);
                    if (resource.getClass().getSimpleName().contains("ItemResource")) {
                        Item item = (Item) resource.getClass().getMethod("item").invoke(resource);
                        ItemStack stack = new ItemStack(item);
                        String itemId = vb.getItemId(item);
                        List<String> tags = (query.textQuery() != null && query.textQuery().startsWith("#"))
                                ? vb.getItemTags(stack) : List.of();
                        if (query.matches(itemId, stack.getHoverName().getString(), tags)) {
                            matchedCount += amount;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (matchedCount <= 0) {
                return true;
            }
            int clampedCount = (int) Math.min(Integer.MAX_VALUE, matchedCount);
            addMassStorageMatches(playerOrigin, pos, null, clampedCount, "refinedstorage", mode, List.of(be), resultsByPos);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void addMassStorageMatches(
            BlockPos playerOrigin,
            BlockPos storagePos,
            BlockPos closestTerminal,
            int count,
            String sourceType,
            MassStorageMode mode,
            List<BlockEntity> storageBlocks,
            Map<BlockPos, SearchResultEntry> resultsByPos
    ) {
        if (mode == MassStorageMode.CLOSEST_TERMINAL) {
            BlockPos target = closestTerminal != null ? closestTerminal : storagePos;
            resultsByPos.putIfAbsent(target, new SearchResultEntry(
                    target.getX(), target.getY(), target.getZ(), count, sourceType + "_terminal", target.distSqr(playerOrigin)));
            return;
        }

        if (mode == MassStorageMode.BOTH && closestTerminal != null) {
            resultsByPos.putIfAbsent(closestTerminal, new SearchResultEntry(
                    closestTerminal.getX(), closestTerminal.getY(), closestTerminal.getZ(), count, sourceType + "_terminal", closestTerminal.distSqr(playerOrigin)));
        }

        for (BlockEntity rack : storageBlocks) {
            BlockPos rp = rack.getBlockPos();
            resultsByPos.putIfAbsent(rp, new SearchResultEntry(
                    rp.getX(), rp.getY(), rp.getZ(), count, sourceType + "_storage", rp.distSqr(playerOrigin)));
        }
    }

    private static BlockPos extractBlockPos(Object owner) {
        if (owner instanceof BlockEntity be) {
            return be.getBlockPos();
        }
        try {
            Object host = owner.getClass().getMethod("getHost").invoke(owner);
            if (host != null) {
                Object be = host.getClass().getMethod("getBlockEntity").invoke(host);
                if (be instanceof BlockEntity blockEntity) {
                    return blockEntity.getBlockPos();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
