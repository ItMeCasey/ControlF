package com.itmecasey.controlf.fabric;

import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.platform.PlatformBridge;
import com.itmecasey.controlf.search.ItemMatchingHelper;
import com.itmecasey.controlf.search.OutwardBlockScanner;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.List;

public final class ControlFFabric implements ModInitializer, PlatformBridge {

    @Override
    public void onInitialize() {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(this);
        ControlFMod.init(getConfigDir());

        FabricHooks.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(ControlFPayloads.SearchRequestPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                SearchQuery q = SearchQuery.of(payload.exactItemId(), payload.textQuery());
                List<SearchResultEntry> results = OutwardBlockScanner.scanAroundPlayer(player, q, payload.radius());
                sendSearchResultsToPlayer(player, results, q.displayLabel());
            });
        });
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public void sendSearchRequestToServer(String exactItemId, String textQuery, int radius) {
        if (ClientPlayNetworking.canSend(ControlFPayloads.SearchRequestPayload.TYPE)) {
            ClientPlayNetworking.send(new ControlFPayloads.SearchRequestPayload(exactItemId, textQuery, radius));
        }
    }

    @Override
    public void sendSearchResultsToPlayer(ServerPlayer player, List<SearchResultEntry> results, String queryLabel) {
        if (ServerPlayNetworking.canSend(player, ControlFPayloads.SearchResultPayload.TYPE)) {
            ServerPlayNetworking.send(player, new ControlFPayloads.SearchResultPayload(queryLabel, results));
        }
    }

    @Override
    public int countMatchingInLoaderInventory(ServerLevel level, BlockPos pos, SearchQuery query) {
        boolean nested = ControlFMod.config().searchNestedShulkers();
        int total = 0;
        Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, null);
        if (storage == null) {
            for (Direction dir : Direction.values()) {
                storage = ItemStorage.SIDED.find(level, pos, dir);
                if (storage != null) break;
            }
        }
        if (storage != null) {
            for (StorageView<ItemVariant> view : storage) {
                if (view.isResourceBlank() || view.getAmount() <= 0) continue;
                ItemStack stack = view.getResource().toStack((int) Math.min(Integer.MAX_VALUE, view.getAmount()));
                total += ItemMatchingHelper.countMatching(stack, query, nested);
            }
        }
        return total;
    }
}
